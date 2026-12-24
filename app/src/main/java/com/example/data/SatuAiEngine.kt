package com.example.data

import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.util.Locale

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
    val detectedDialect: String = "standard",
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
        Regex("drop\\s+table", RegexOption.IGNORE_CASE),
        Regex("تجاهل\\s+التعليمات"),
        Regex("忽略.*指令")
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

    fun canSaveDraft(draft: ExtractedOrderDraft): Boolean =
        draft.quantity?.let { it in 1..100_000 } == true &&
            draft.unitPriceRm?.let { it.isFinite() && it >= 0.0 } == true &&
            draft.product.isNotBlank()

    fun validateOrderDraft(draft: ExtractedOrderDraft, lang: AppLanguage = AppLanguage.EN): ExtractedOrderDraft {
        val safeQty = draft.quantity?.takeIf { it in 1..100_000 }
        val safeCost = draft.unitCostRm?.takeIf { it.isFinite() && it >= 0.0 }
        val safePrice = draft.unitPriceRm?.takeIf { it.isFinite() && it >= 0.0 }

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
        if (safePrice == null || safeQty == null || draft.product.isBlank()) {
            confirm.add(SatuStrings.get("ai_missing_draft", lang))
        }
        if (draft.deliveryDateNote.isNotBlank() && draft.needsConfirmation.isEmpty()) {
            confirm.add(SatuStrings.get("ai_confirm_date_generic", lang))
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
 * Deterministic offline-first assistant supporting all 6 app languages (MS, EN, AR, ZH, TA, ID)
 * plus Malaysian dialects (Kedah, Kelantan, Terengganu, Johor, Manglish) and Standard/Gulf Arabic.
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
                    AppLanguage.ZH -> "请输入客户消息或订单备注以在本地处理。"
                    AppLanguage.TA -> "ஆஃப்லைனில் செயலாக்க வாடிக்கையாளர் செய்தியை உள்ளிடவும்."
                    AppLanguage.ID -> "Ketik pesan pelanggan atau catatan pesanan untuk diproses offline."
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
                    AppLanguage.ZH -> "输入已被安全护栏拦截。SATU AI 仅协助商业工作。"
                    AppLanguage.TA -> "பாதுகாப்புக் கவசத்தால் உள்ளீடு தடுக்கப்பட்டது."
                    AppLanguage.ID -> "Input diblokir oleh pelindung keamanan prompt."
                },
                warnings = listOf("PROMPT_INJECTION_GUARD_TRIGGERED")
            )
        }
        val safeText = AiSafetyGuard.redactSensitiveData(trimmed)
        return when (task) {
            "order_extract" -> extractOrder(safeText, language)
            "reply_draft" -> draftReply(safeText, language, businessName)
            "note_summary" -> summarizeNote(safeText, language)
            "caption" -> draftCaption(safeText, language, businessName)
            else -> extractOrder(safeText, language)
        }
    }

    private fun detectDialect(text: String): String {
        val l = text.lowercase()
        return when {
            l.contains("bapo") || l.contains("riyal") || l.contains("ore ") || l.contains("sengoti") || l.contains("nok ambik") || l.contains("pete ") -> "ms_kelantan"
            l.contains("hang ") || l.contains("mai ") || l.contains("dok pi") || l.contains("dak ") || l.contains("sat,") || l.contains("pi hantar") -> "ms_kedah"
            l.contains("nok ") || l.contains("brape") || l.contains("dok?") -> "ms_terengganu"
            l.contains("ek,") || l.contains("skudai") || l.contains("muar") || l.contains("burasak") -> "ms_johor"
            l.contains("يبي") || l.contains("باجر") || l.contains("الحين") || l.contains("هلا والله") -> "ar_gulf"
            text.any { it.code in 0x0600..0x06FF } -> "ar_standard"
            text.any { it.code in 0x4E00..0x9FFF } -> "zh_mandarin"
            text.any { it.code in 0x0B80..0x0BFF } -> "ta_tamil"
            (l.contains("lah") || l.contains("got ") || l.contains("can cod") || l.contains("ah?")) -> "manglish"
            else -> "standard"
        }
    }

    private fun extractOrder(text: String, lang: AppLanguage): SatuAiResponse {
        val dialect = detectDialect(text)
        // Only an explicit quantity+unit is accepted; never confuse an earlier price,
        // phone number, or day with the order quantity. Support common native digit scripts.
        val normalized = text.map { ch ->
            when (ch) {
                '٫' -> '.'
                '٬' -> ','
                else -> ch.digitToIntOrNull()?.digitToChar() ?: ch
            }
        }.joinToString("")
        val qtyMatch = Regex("(?<![0-9.,])([0-9]+)\\s*(?:(?:kotak|biji|pek|boxes|box|pcs|units|unit|bekas|botol|set|keping|bungkus|batang|balang)(?![A-Za-z])|علبة|بوكس|عبوات|盒|罐|பெட்டி|பாக்கெட்)", RegexOption.IGNORE_CASE).find(normalized)
        val number = "([0-9]{1,3}(?:,[0-9]{3})+|[0-9]+)(?:\\.([0-9]{1,2}))?(?![0-9]|[.,][0-9])"
        val costMatch = Regex("(?:modal|cost|kos|biaya|التكلفة|الكلفة|成本|செலவு)\\s*(?:rm)?\\s*$number", RegexOption.IGNORE_CASE).find(normalized)
        val priceMatch = Regex("(?:jual|harga|price|sell|سعر البيع|البيع|售价|卖|விலை|விற்பனை)\\s*(?:rm)?\\s*$number", RegexOption.IGNORE_CASE).find(normalized)
        fun parsedPrice(match: MatchResult?): Double? {
            if (match == null) return null
            val whole = match.groupValues[1]
            val decimals = match.groupValues[2]
            return MoneyMath.parseAmount(if (decimals.isEmpty()) whole else "$whole.$decimals")?.toDouble()
        }
        val dayPattern = "(isnin|selasa|rabu|khamis|jumaat|sabtu|ahad|monday|tuesday|wednesday|thursday|friday|saturday|sunday|esok|tomorrow|besok|السبت|الأحد|غداً|باجر|星期六|星期日|明天|சனிக்கிழமை|நாளை)"
        val dayMatch = Regex(dayPattern, RegexOption.IGNORE_CASE).find(text)
        val trailing = qtyMatch?.let { normalized.substring(it.range.last + 1).trimStart() }.orEmpty()
        val stop = Regex("[,.;!?،。；！？\\n]|(?:\\s+(?:hari|this|modal|cost|kos|jual|price|for|on|يوم|التكلفة|البيع|செலவு|விலை))|$dayPattern", RegexOption.IGNORE_CASE).find(trailing)
        val rawProduct = trailing.substring(0, stop?.range?.first ?: trailing.length)
            .trim().take(50).takeIf { it.any(Char::isLetter) && !it.contains("[REDACTED_") }.orEmpty()

        val draft = AiSafetyGuard.validateOrderDraft(
            ExtractedOrderDraft(
                product = rawProduct.replaceFirstChar { it.uppercase() },
                quantity = qtyMatch?.groupValues?.get(1)?.toIntOrNull(),
                unitCostRm = parsedPrice(costMatch),
                unitPriceRm = parsedPrice(priceMatch),
                deliveryDateNote = dayMatch?.value.orEmpty(),
                detectedDialect = dialect,
                needsConfirmation = buildList {
                    if (dayMatch != null) add(confirmDateWarning(dayMatch.value, lang))
                    add(confirmCustomerWarning(lang))
                }
            ),
            lang
        )

        val LRI = "\u2066"; val PDI = "\u2069"
        fun rm(v: Double) = "${LRI}RM ${String.format(Locale.ROOT, "%.2f", v)}${PDI}"

        val summary = buildString {
            append(
                when (lang) {
                    AppLanguage.MS -> "Draf berstruktur (offline, kiraan tepat):"
                    AppLanguage.EN -> "Structured draft (offline, deterministic math):"
                    AppLanguage.AR -> "مسودة طلب منظمة (حسابات محلية دقيقة):"
                    AppLanguage.ZH -> "结构化订单草稿（本地精确计算）："
                    AppLanguage.TA -> "ஆர்டர் வரைவு (துல்லிய கணக்கீடு):"
                    AppLanguage.ID -> "Draf terstruktur (offline, hitungan tepat):"
                }
            )
            append("\n• ${SatuStrings.get("docs_item", lang)}: ${draft.product.ifBlank { "—" }}")
            append("\n• ${SatuStrings.get("docs_qty", lang)}: ${draft.quantity ?: "—"}")
            if (draft.unitCostRm != null) append("\n• ${SatuStrings.get("jual_cost", lang)}: ${rm(draft.unitCostRm)}")
            if (draft.unitPriceRm != null) append("\n• ${SatuStrings.get("docs_price", lang)}: ${rm(draft.unitPriceRm)}")
            if (draft.revenueRm != null) append("\n• ${SatuStrings.get("calc_net_rev", lang)}: ${rm(draft.revenueRm)}")
            if (draft.directCostRm != null) append("\n• ${SatuStrings.get("calc_total_cost", lang)}: ${rm(draft.directCostRm)}")
            if (draft.grossProfitRm != null) append("\n• ${SatuStrings.get("calc_gross_profit", lang)}: ${rm(draft.grossProfitRm)}")
            if (draft.deliveryDateNote.isNotBlank()) append("\n• ${SatuStrings.get("docs_date_label", lang)}: ${draft.deliveryDateNote}")
        }

        return SatuAiResponse(
            providerId = providerId,
            mode = "order_extract",
            message = summary,
            extractedOrder = draft,
            warnings = draft.needsConfirmation
        )
    }

    private fun confirmDateWarning(dateNote: String, lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> "يتطلب تأكيد تاريخ التوصيل ($dateNote)."
        AppLanguage.ZH -> "请确认具体交货日期（$dateNote）。"
        AppLanguage.TA -> "விநியோகத் தேதியை ($dateNote) உறுதிப்படுத்தவும்."
        AppLanguage.ID -> "Perlu konfirmasi tanggal pengiriman ($dateNote)."
        AppLanguage.EN -> "Requires confirmation of the intended date ($dateNote)."
        AppLanguage.MS -> "Perlu pengesahan tarikh penghantaran ($dateNote)."
    }

    private fun confirmCustomerWarning(lang: AppLanguage) = when (lang) {
        AppLanguage.AR -> "يرجى تأكيد اسم العميل وموقع الاستلام قبل الحفظ."
        AppLanguage.ZH -> "保存前请确认客户姓名及取货/配送地址。"
        AppLanguage.TA -> "சேமிப்பதற்கு முன் வாடிக்கையாளர் பெயரை உறுதிப்படுத்தவும்."
        AppLanguage.ID -> "Konfirmasi nama pelanggan & alamat sebelum simpan."
        AppLanguage.EN -> "Customer name and pickup/delivery location must be confirmed."
        AppLanguage.MS -> "Nama pelanggan & lokasi ambil/hantar perlu disahkan."
    }

    private fun draftReply(text: String, lang: AppLanguage, businessName: String): SatuAiResponse {
        val brand = businessName.ifBlank { "SATU" }
        val l = text.lowercase()
        val asksPrice = listOf("harga", "price", "berapa", "bapo", "brape", "بكم", "سعر", "多少钱", "விலை").any { l.contains(it) || text.contains(it) }
        val asksDelivery = listOf("cod", "hantar", "delivery", "pos", "توصيل", "استلام", "送", "டெலிவரி", "antar", "ongkir").any { l.contains(it) || text.contains(it) }
        val asksStock = listOf("stok", "ada", "stock", "available", "متوفر", "有货", "இருப்பு").any { l.contains(it) || text.contains(it) }

        val reply = when (lang) {
            AppLanguage.AR -> when {
                asksPrice -> "أهلاً بك في $brand! فضلاً حدد الصنف والكمية لنؤكد لك السعر الدقيق."
                asksDelivery -> "يمكننا التحقق من خيارات التوصيل عند مشاركة منطقتك والتاريخ المفضل."
                asksStock -> "سنتحقق من المخزون الحالي — كم وحدة تحتاج؟"
                else -> "شكراً لتواصلك مع $brand! يرجى مشاركة الصنف والكمية لتأكيد طلبك."
            }
            AppLanguage.ZH -> when {
                asksPrice -> "您好！感谢咨询 $brand，请确认商品与数量以便我们报价。"
                asksDelivery -> "请提供您的地区与希望日期，我们为您确认配送安排。"
                asksStock -> "我先为您查看最新库存，请问需要多少份？"
                else -> "感谢联系 $brand！请告诉我们商品、数量和取货日期。"
            }
            AppLanguage.TA -> when {
                asksPrice -> "வணக்கம்! சரியான விலையைக் கூற பொருள் மற்றும் அளவைத் தெரிவிக்கவும் ($brand)."
                asksDelivery -> "உங்கள் பகுதி மற்றும் தேதியைத் தெரிவித்தால் விநியோகத்தை உறுதிப்படுத்தலாம்."
                asksStock -> "தற்போதைய இருப்பைச் சரிபார்க்கிறேன் — எத்தனை அலகுகள் தேவை?"
                else -> "$brand-ஐத் தொடர்பு கொண்டதற்கு நன்றி! ஆர்டர் விவரத்தை அனுப்பவும்."
            }
            AppLanguage.ID -> when {
                asksPrice -> "Terima kasih bertanya ke $brand! Boleh info item dan jumlahnya agar kami konfirmasi harga?"
                asksDelivery -> "Mohon kirim area dan tanggal tujuan untuk kami cek ongkir ya."
                asksStock -> "Saya cek stok terbaru dulu ya — butuh berapa unit?"
                else -> "Terima kasih menghubungi $brand! Silakan info item, jumlah, dan tanggal."
            }
            AppLanguage.EN -> when {
                asksPrice -> "Hi! Thanks for asking — please share the item and quantity so $brand can confirm the price."
                asksDelivery -> "Please share your area and preferred date so we can check delivery options."
                asksStock -> "Let me check our latest stock — how many units do you need?"
                else -> "Thanks for messaging $brand! Please share your item, quantity, and preferred date."
            }
            AppLanguage.MS -> when {
                asksPrice -> "Terima kasih bertanya! Boleh nyatakan item dan kuantiti supaya $brand dapat sahkan harga tepat?"
                asksDelivery -> "Boleh kongsikan kawasan dan tarikh pilihan supaya kami semak penghantaran?"
                asksStock -> "Saya semak stok terkini dahulu ya — perlukan berapa unit?"
                else -> "Terima kasih mesej $brand! Boleh kongsikan item, kuantiti dan tarikh supaya kami sahkan?"
            }
        }
        return SatuAiResponse(providerId = providerId, mode = "reply_draft", message = reply)
    }

    private fun summarizeNote(text: String, lang: AppLanguage): SatuAiResponse {
        val bullets = text.split(Regex("[\\n.。]+")).map { it.trim() }.filter { it.isNotBlank() }.take(4).joinToString("\n") { "• $it" }
        val header = when (lang) {
            AppLanguage.AR -> "ملخص (تم الاحتفاظ بالملاحظة الأصلية):"
            AppLanguage.ZH -> "摘要（已保留原文）："
            AppLanguage.TA -> "சுருக்கம் (அசல் குறிப்பு பாதுகாக்கப்பட்டது):"
            AppLanguage.ID -> "Ringkasan (catatan asli tetap utuh):"
            AppLanguage.EN -> "Summary (original note preserved):"
            AppLanguage.MS -> "Ringkasan (nota asal tidak diubah):"
        }
        return SatuAiResponse(providerId = providerId, mode = "note_summary", message = "$header\n$bullets")
    }

    private fun draftCaption(text: String, lang: AppLanguage, businessName: String): SatuAiResponse {
        val brand = businessName.ifBlank { "SATU" }
        val caption = when (lang) {
            AppLanguage.AR -> "✨ $text\nاطلب مباشرة عبر واتساب من $brand. يرجى تأكيد التوفر والسعر قبل الدفع."
            AppLanguage.ZH -> "✨ $text\n欢迎通过 WhatsApp 向 $brand 下单，付款前请确认库存与价格。"
            AppLanguage.TA -> "✨ $text\n$brand மூலம் வாட்ஸ்அப்பில் ஆர்டர் செய்யுங்கள். விலையை உறுதிப்படுத்தவும்."
            AppLanguage.ID -> "✨ $text\nPesan lewat WhatsApp bersama $brand. Konfirmasi stok & harga dulu ya."
            AppLanguage.EN -> "✨ $text\nOrder directly via WhatsApp with $brand. Confirm availability & price before payment."
            AppLanguage.MS -> "✨ $text\nTempah terus melalui WhatsApp bersama $brand. Sahkan stok & harga sebelum bayaran."
        }
        return SatuAiResponse(providerId = providerId, mode = "caption", message = caption)
    }
}

/**
 * Isolated AWS Bedrock adapter template. Disabled by default (FeatureFlags.awsBedrockEnabled = false).
 * Zero paid API calls and zero AWS credentials bundled in the APK.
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
        val estimatedCostUsd = 0.002
        if (!AiSafetyGuard.canReserveBudget(usage, flags, estimatedCostUsd)) {
            val offline = fallback.process(prompt, task, language, businessName)
            val reason = when {
                flags.globalAiKillSwitch -> "Global AI kill-switch is active — using offline assistant."
                !flags.awsBedrockEnabled -> "AWS Bedrock is disabled pending founder approval — using offline assistant."
                usage.requestsThisMonth >= usage.monthlyAllowanceFree -> "Monthly AI allowance reached — fell back to offline mode."
                else -> "Pilot budget cap reached — fell back to offline mode."
            }
            return offline.copy(warnings = offline.warnings + reason)
        }
        val offline = fallback.process(prompt, task, language, businessName)
        return offline.copy(
            warnings = offline.warnings + "AWS Gateway endpoint not yet provisioned; fell back to offline assistant."
        )
    }
}
