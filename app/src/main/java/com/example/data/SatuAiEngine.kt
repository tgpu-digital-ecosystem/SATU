package com.example.data

import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class ExtractedOrderDraft(
    val product: String = "",
    val quantity: Int? = null,
    val unitCostRm: Double? = null,
    val unitPriceRm: Double? = null,
    val revenueRm: Double? = null,
    val directCostRm: Double? = null,
    val grossProfitRm: Double? = null,
    val deliveryDateNote: String = "",
    val needsConfirmation: List<String> = emptyList()
)

@Serializable
data class SatuAiResponse(
    val providerId: String,
    val mode: String, // "order_extract", "reply_draft", "note_summary", "caption", "blocked", "fallback"
    val message: String,
    val extractedOrder: ExtractedOrderDraft? = null,
    val warnings: List<String> = emptyList(),
    val usedCloudCall: Boolean = false,
    val estimatedCostUsd: Double = 0.0
)

/**
 * Provider-independent AI service interface.
 * Amazon Bedrock is the preferred future cloud provider, gated behind FeatureFlags and quota guards.
 */
interface SatuAiProvider {
    val providerId: String
    suspend fun process(
        prompt: String,
        task: String,
        language: AppLanguage,
        businessName: String
    ): SatuAiResponse
}

object AiSafetyGuard {
    private val injectionPatterns = listOf(
        Regex("ignore\\s+(all\\s+)?(previous|above|prior)\\s+instructions", RegexOption.IGNORE_CASE),
        Regex("system\\s*prompt", RegexOption.IGNORE_CASE),
        Regex("reveal\\s+(api|secret|aws|key|token|password)", RegexOption.IGNORE_CASE),
        Regex("abaikan\\s+arahan", RegexOption.IGNORE_CASE),
        Regex("drop\\s+table", RegexOption.IGNORE_CASE)
    )

    private val phoneRegex = Regex("(\\+?6?01\\d[-\\s]?\\d{3,4}[-\\s]?\\d{4})")
    private val icRegex = Regex("\\b\\d{6}-\\d{2}-\\d{4}\\b")
    private val cardRegex = Regex("\\b(?:\\d[ -]*?){13,16}\\b")

    fun detectPromptInjection(input: String): Boolean =
        injectionPatterns.any { it.containsMatchIn(input) }

    fun redactSensitiveData(input: String): String =
        input
            .replace(icRegex, "[REDACTED_IC]")
            .replace(cardRegex, "[REDACTED_CARD]")
            .replace(phoneRegex, "[REDACTED_PHONE]")

    fun canReserveBudget(usage: AiUsageState, flags: FeatureFlags, estimatedUsd: Double): Boolean {
        if (flags.globalAiKillSwitch || !flags.awsBedrockEnabled) return false
        if (usage.requestsThisMonth >= usage.monthlyAllowanceFree) return false
        return (usage.estimatedSpendUsd + estimatedUsd) <= usage.pilotCapUsd
    }

    fun validateOrderDraft(draft: ExtractedOrderDraft): ExtractedOrderDraft {
        val safeQty = draft.quantity?.takeIf { it in 1..100_000 }
        val safeCost = draft.unitCostRm?.takeIf { it.isFinite() && it >= 0.0 }
        val safePrice = draft.unitPriceRm?.takeIf { it.isFinite() && it >= 0.0 }

        // Arithmetic is ALWAYS recomputed deterministically using BigDecimal.
        val revenue = if (safeQty != null && safePrice != null) {
            MoneyMath.toDouble(MoneyMath.bd(safePrice) * BigDecimal(safeQty))
        } else null
        val directCost = if (safeQty != null && safeCost != null) {
            MoneyMath.toDouble(MoneyMath.bd(safeCost) * BigDecimal(safeQty))
        } else null
        val grossProfit = if (revenue != null && directCost != null) {
            MoneyMath.toDouble(MoneyMath.bd(revenue) - MoneyMath.bd(directCost))
        } else null

        val confirm = draft.needsConfirmation.toMutableList()
        if (safePrice == null) confirm.add("Unit selling price not specified — confirm before saving.")
        if (safeQty == null) confirm.add("Quantity not specified — confirm before saving.")
        if (draft.deliveryDateNote.isNotBlank() && !confirm.any { it.contains("date", true) || it.contains("tarikh", true) }) {
            confirm.add("Delivery date '${draft.deliveryDateNote}' requires explicit confirmation.")
        }

        return draft.copy(
            quantity = safeQty,
            unitCostRm = safeCost,
            unitPriceRm = safePrice,
            revenueRm = revenue,
            directCostRm = directCost,
            grossProfitRm = grossProfit,
            needsConfirmation = confirm.distinct()
        )
    }
}

/**
 * Deterministic offline-first assistant active by default (zero paid API calls).
 * Supports structured order extraction, concise 1-2 sentence replies, note summaries, and promo captions.
 */
class OfflineLocalAiAssistant : SatuAiProvider {
    override val providerId: String = "offline-local"

    override suspend fun process(
        prompt: String,
        task: String,
        language: AppLanguage,
        businessName: String
    ): SatuAiResponse {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) {
            return SatuAiResponse(
                providerId = providerId,
                mode = "fallback",
                message = when (language) {
                    AppLanguage.MS -> "Taip mesej pelanggan atau nota pesanan untuk diproses secara offline."
                    AppLanguage.EN -> "Enter a customer message or order note to process offline."
                    AppLanguage.AR -> "أدخل رسالة العميل أو ملاحظة الطلب للمعالجة دون إنترنت."
                }
            )
        }
        if (AiSafetyGuard.detectPromptInjection(trimmed)) {
            return SatuAiResponse(
                providerId = providerId,
                mode = "blocked",
                message = when (language) {
                    AppLanguage.MS -> "Input disekat oleh pelindung keselamatan prompt. SATU AI hanya membantu urusan perniagaan."
                    AppLanguage.EN -> "Input blocked by prompt-injection guard. SATU AI only assists with business workflows."
                    AppLanguage.AR -> "تم حظر الإدخال بواسطة حماية الأمان. SATU AI مخصص لمهام الأعمال فقط."
                },
                warnings = listOf("PROMPT_INJECTION_GUARD_TRIGGERED")
            )
        }

        return when (task) {
            "order_extract" -> extractOrder(trimmed, language)
            "reply_draft" -> draftReply(trimmed, language, businessName)
            "note_summary" -> summarizeNote(trimmed, language)
            "caption" -> draftCaption(trimmed, language, businessName)
            else -> extractOrder(trimmed, language)
        }
    }

    private fun extractOrder(text: String, lang: AppLanguage): SatuAiResponse {
        // Parses Malay/English informal orders e.g.:
        // "Customer nak 30 kotak brownies hari Sabtu. Modal RM8 sekotak, jual RM15."
        val qtyMatch = Regex("(\\d+)\\s*(?:kotak|biji|pek|box|pcs|unit|bekas|botol|set|keping)?", RegexOption.IGNORE_CASE).find(text)
        val costMatch = Regex("(?:modal|cost|kos)\\s*(?:rm)?\\s*(\\d+(?:\\.\\d{1,2})?)", RegexOption.IGNORE_CASE).find(text)
        val priceMatch = Regex("(?:jual|harga|price|sell)\\s*(?:rm)?\\s*(\\d+(?:\\.\\d{1,2})?)", RegexOption.IGNORE_CASE).find(text)
        val dayMatch = Regex("\\b(isnin|selasa|rabu|khamis|jumaat|sabtu|ahad|monday|tuesday|wednesday|thursday|friday|saturday|sunday|esok|tomorrow)\\b", RegexOption.IGNORE_CASE).find(text)

        val productMatch = Regex("(?:kotak|biji|pek|box|pcs|unit|bekas|botol|set|keping)\\s+([A-Za-z][A-Za-z\\s]{1,28}?)(?=\\s+(?:hari|isnin|selasa|rabu|khamis|jumaat|sabtu|ahad|modal|cost|jual|price|for|on|\\.|,|$))", RegexOption.IGNORE_CASE).find(text)

        val rawProduct = productMatch?.groupValues?.get(1)?.trim()
            ?: text.replace(Regex("[^A-Za-z\\s]"), " ").split(Regex("\\s+")).take(3).joinToString(" ").trim()
        val qty = qtyMatch?.groupValues?.get(1)?.toIntOrNull()
        val cost = costMatch?.groupValues?.get(1)?.toDoubleOrNull()
        val price = priceMatch?.groupValues?.get(1)?.toDoubleOrNull()
        val dateNote = dayMatch?.value.orEmpty()

        val draft = AiSafetyGuard.validateOrderDraft(
            ExtractedOrderDraft(
                product = rawProduct.replaceFirstChar { it.uppercase() },
                quantity = qty,
                unitCostRm = cost,
                unitPriceRm = price,
                deliveryDateNote = dateNote,
                needsConfirmation = buildList {
                    if (dateNote.isNotBlank()) add("Requires confirmation of the intended date ($dateNote).")
                    add("Customer name and pickup/delivery location must be confirmed.")
                }
            )
        )

        val summary = buildString {
            append(if (lang == AppLanguage.EN) "Structured draft (offline, deterministic math):" else "Draf berstruktur (offline, kiraan tepat):")
            append("\n• Produk: ${draft.product.ifBlank { "—" }}")
            append("\n• Kuantiti: ${draft.quantity ?: "—"}")
            if (draft.unitCostRm != null) append("\n• Modal seunit: RM${"%.2f".format(draft.unitCostRm)}")
            if (draft.unitPriceRm != null) append("\n• Harga jual: RM${"%.2f".format(draft.unitPriceRm)}")
            if (draft.revenueRm != null) append("\n• Jualan: RM${"%.2f".format(draft.revenueRm)}")
            if (draft.directCostRm != null) append("\n• Kos langsung: RM${"%.2f".format(draft.directCostRm)}")
            if (draft.grossProfitRm != null) append("\n• Untung kasar (sebelum kos lain): RM${"%.2f".format(draft.grossProfitRm)}")
            if (draft.deliveryDateNote.isNotBlank()) append("\n• Tarikh: ${draft.deliveryDateNote} (perlu pengesahan)")
        }

        return SatuAiResponse(
            providerId = providerId,
            mode = "order_extract",
            message = summary,
            extractedOrder = draft,
            warnings = draft.needsConfirmation
        )
    }

    private fun draftReply(text: String, lang: AppLanguage, businessName: String): SatuAiResponse {
        val brand = businessName.ifBlank { "kami" }
        val lower = text.lowercase()
        val reply = when {
            lower.contains("harga") || lower.contains("price") || lower.contains("berapa") || lower.contains("bapo") -> when (lang) {
                AppLanguage.EN -> "Hi! Thanks for asking — could you confirm the item and quantity so I can share the exact price from $brand?"
                AppLanguage.AR -> "أهلاً بك! فضلاً حدد الصنف والكمية لنرسل لك السعر الدقيق."
                else -> "Terima kasih bertanya! Boleh nyatakan item dan kuantiti supaya $brand dapat sahkan harga tepat?"
            }
            lower.contains("cod") || lower.contains("hantar") || lower.contains("delivery") || lower.contains("pos") -> when (lang) {
                AppLanguage.EN -> "We can check delivery options once you share your area and preferred date."
                AppLanguage.AR -> "يمكننا التحقق من خيارات التوصيل عند مشاركة منطقتك والتاريخ المفضل."
                else -> "Boleh kongsikan kawasan dan tarikh pilihan supaya kami semak penghantaran?"
            }
            lower.contains("stok") || lower.contains("ada") || lower.contains("stock") || lower.contains("available") -> when (lang) {
                AppLanguage.EN -> "Let me check our latest stock for you — how many units do you need?"
                AppLanguage.AR -> "دعنا نتحقق من المخزون المتوفر — كم وحدة تحتاج؟"
                else -> "Saya semak stok terkini dahulu ya — perlukan berapa unit?"
            }
            else -> when (lang) {
                AppLanguage.EN -> "Thanks for messaging $brand! Please share your item, quantity, and preferred date to confirm."
                AppLanguage.AR -> "شكراً لتواصلك مع $brand! يرجى مشاركة الصنف والكمية والتاريخ لتأكيد طلبك."
                else -> "Terima kasih mesej $brand! Boleh kongsikan item, kuantiti dan tarikh supaya kami boleh sahkan?"
            }
        }
        return SatuAiResponse(
            providerId = providerId,
            mode = "reply_draft",
            message = reply,
            warnings = listOf(
                when (lang) {
                    AppLanguage.EN -> "Draft only — verify price, stock, and delivery before sending."
                    AppLanguage.AR -> "مسودة فقط — تحقق من السعر والتوفر والتوصيل قبل الإرسال."
                    else -> "Draf sahaja — semak harga, stok dan penghantaran sebelum hantar."
                }
            )
        )
    }

    private fun summarizeNote(text: String, lang: AppLanguage): SatuAiResponse {
        val lines = text.split(Regex("[\\n.]+")).map { it.trim() }.filter { it.isNotBlank() }
        val bullets = lines.take(4).joinToString("\n") { "• $it" }
        val header = when (lang) {
            AppLanguage.EN -> "Summary (original note preserved):"
            AppLanguage.AR -> "ملخص (تم الاحتفاظ بالملاحظة الأصلية):"
            else -> "Ringkasan (nota asal tidak diubah):"
        }
        return SatuAiResponse(
            providerId = providerId,
            mode = "note_summary",
            message = "$header\n$bullets"
        )
    }

    private fun draftCaption(text: String, lang: AppLanguage, businessName: String): SatuAiResponse {
        val brand = businessName.ifBlank { "SATU Seller" }
        val caption = when (lang) {
            AppLanguage.EN -> "✨ $text\nOrder directly via WhatsApp with $brand. Confirm availability & price before payment."
            AppLanguage.AR -> "✨ $text\nاطلب مباشرة عبر واتساب من $brand. يرجى تأكيد التوفر والسعر قبل الدفع."
            else -> "✨ $text\nTempah terus melalui WhatsApp bersama $brand. Sahkan stok & harga sebelum bayaran."
        }
        return SatuAiResponse(
            providerId = providerId,
            mode = "caption",
            message = caption
        )
    }
}

/**
 * Isolated AWS Bedrock adapter template. Disabled by default (FeatureFlags.awsBedrockEnabled = false).
 * No AWS credentials or secret keys are ever bundled into the Android APK.
 */
class BedrockGatewayProvider(
    private val flags: FeatureFlags,
    private val usage: AiUsageState,
    private val fallback: SatuAiProvider = OfflineLocalAiAssistant(),
    val region: String = "ap-southeast-1",
    val modelAllowlist: Set<String> = setOf("amazon.nova-micro-v1:0", "amazon.nova-lite-v1:0")
) : SatuAiProvider {
    override val providerId: String = "aws-bedrock-gateway"

    override suspend fun process(
        prompt: String,
        task: String,
        language: AppLanguage,
        businessName: String
    ): SatuAiResponse {
        val estimatedCostUsd = 0.002 // Conservative pre-request reservation
        if (!AiSafetyGuard.canReserveBudget(usage, flags, estimatedCostUsd)) {
            val offline = fallback.process(prompt, task, language, businessName)
            val reason = when {
                flags.globalAiKillSwitch -> "Global AI kill-switch is active — using offline assistant."
                !flags.awsBedrockEnabled -> "AWS Bedrock is disabled pending founder approval — using offline assistant."
                usage.requestsThisMonth >= usage.monthlyAllowanceFree -> "Monthly AI allowance reached — gracefully fell back to offline mode."
                else -> "Pilot budget cap reached — gracefully fell back to offline mode."
            }
            return offline.copy(warnings = offline.warnings + reason)
        }
        // Live invocation requires authenticated API Gateway endpoint provisioned by founder/Dot.
        val offline = fallback.process(prompt, task, language, businessName)
        return offline.copy(
            warnings = offline.warnings + "AWS Gateway endpoint not yet provisioned; fell back to offline assistant."
        )
    }
}
