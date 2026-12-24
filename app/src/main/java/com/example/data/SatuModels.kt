package com.example.data

import kotlinx.serialization.Serializable

@Serializable
enum class AppLanguage(
    val code: String,
    val shortLabel: String,
    val displayName: String,
    val bcp47: String
) {
    MS("ms", "BM", "Bahasa Melayu", "ms-MY"),
    EN("en", "EN", "English", "en-MY"),
    AR("ar", "العربية", "العربية", "ar"),
    ZH("zh", "中文", "简体中文", "zh-Hans"),
    TA("ta", "தமிழ்", "தமிழ்", "ta-MY"),
    ID("id", "ID", "Bahasa Indonesia", "id-ID");

    val isRtl: Boolean get() = this == AR

    companion object {
        val supportedCodes: Set<String> = entries.map { it.code }.toSet()
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code?.lowercase() } ?: MS
    }
}

@Serializable
enum class ThemeMode { SYSTEM, LIGHT, DARK }

@Serializable
data class BusinessProfile(
    val business: String = "",
    val owner: String = "",
    val phone: String = "",
    val payment: String = "",
    val ssmNumber: String = "",
    val address: String = ""
)

@Serializable
enum class NoteCategory(val key: String) {
    BUSINESS("cat_business"),
    CUSTOMER("cat_customer"),
    PRODUCT_IDEA("cat_product_idea"),
    TASK("cat_task"),
    CHECKLIST("cat_checklist"),
    ORDER("cat_order");

    fun label(lang: AppLanguage): String = SatuStrings.get(key, lang)
}

@Serializable
data class ChecklistEntry(
    val id: Long,
    val text: String,
    val done: Boolean = false
)

@Serializable
data class OrderNote(
    val id: Long,
    val name: String = "",
    val phone: String = "",
    val detail: String = "",
    val amount: Double = 0.0,
    val status: String = "Belum Bayar",
    val category: NoteCategory = NoteCategory.ORDER,
    val tags: List<String> = emptyList(),
    val pinned: Boolean = false,
    val archived: Boolean = false,
    val reminderLabel: String = "",
    val checklist: List<ChecklistEntry> = emptyList(),
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Serializable
data class InvoiceLineItem(
    val id: Long,
    val description: String = "",
    val qty: Double = 1.0,
    val unitPrice: Double = 0.0
)

@Serializable
enum class DocumentType(val prefix: String, val key: String) {
    QUOTATION("QTN", "doc_type_qtn"),
    INVOICE("INV", "doc_type_inv"),
    RECEIPT("RCP", "doc_type_rcp");

    fun label(lang: AppLanguage): String = SatuStrings.get(key, lang)
}

@Serializable
data class Invoice(
    val id: Long,
    val customer: String = "",
    val phone: String = "",
    val description: String = "",
    val qty: Double = 1.0,
    val unitPrice: Double = 0.0,
    val items: List<InvoiceLineItem> = emptyList(),
    val discount: Double = 0.0,
    val delivery: Double = 0.0,
    val paymentMethod: String = "",
    val dueDate: String = "",
    val amount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val status: String = "Unpaid", // "Unpaid" | "Paid"
    val documentType: DocumentType = DocumentType.INVOICE,
    val finalized: Boolean = false,
    val referenceCode: String = "",
    val date: String = "",
    val paidDate: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val isPaid: Boolean get() = status == "Paid" || documentType == DocumentType.RECEIPT
    val balanceDue: Double
        get() = MoneyMath.toDouble(
            MoneyMath.balanceDue(
                MoneyMath.bd(amount),
                MoneyMath.bd(if (isPaid) amount else paidAmount)
            )
        )

    fun resolvedItems(): List<InvoiceLineItem> =
        if (items.isNotEmpty()) items
        else listOf(
            InvoiceLineItem(
                id = 1L,
                description = description.ifBlank { "Item" },
                qty = if (qty > 0) qty else 1.0,
                unitPrice = if (unitPrice > 0) unitPrice else amount
            )
        )

    fun displayCode(): String {
        if (referenceCode.isNotBlank()) return referenceCode
        val pfx = if (isPaid) DocumentType.RECEIPT.prefix else documentType.prefix
        return "$pfx-${id.toString().padStart(4, '0')}"
    }
}

@Serializable
data class Customer(
    val id: Long,
    val name: String,
    val phone: String = "",
    val address: String = "",
    val notes: String = "",
    val repeatReminder: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Serializable
data class Product(
    val id: Long,
    val name: String,
    val variant: String = "",
    val unitPrice: Double = 0.0,
    val unitCost: Double = 0.0,
    val stockQty: Int = 0,
    val lowStockThreshold: Int = 5,
    val active: Boolean = true
) {
    val isLowStock: Boolean get() = stockQty <= lowStockThreshold
}

@Serializable
enum class OrderStatus(val key: String) {
    DRAFT("status_draft"),
    CONFIRMED("status_confirmed"),
    PREPARING("status_preparing"),
    READY("status_ready"),
    DELIVERED("status_delivered"),
    COMPLETED("status_completed"),
    CANCELLED("status_cancelled");

    fun label(lang: AppLanguage): String = SatuStrings.get(key, lang)
}

@Serializable
data class SalesOrder(
    val id: Long,
    val customerName: String,
    val customerPhone: String = "",
    val items: List<InvoiceLineItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val status: OrderStatus = OrderStatus.DRAFT,
    val deliveryNote: String = "",
    val linkedInvoiceId: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Serializable
data class ExpenseRecord(
    val id: Long,
    val category: String = "Bahan",
    val description: String = "",
    val amount: Double = 0.0,
    val dateLabel: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Serializable
data class FeatureFlags(
    val awsBedrockEnabled: Boolean = false,
    val awsImageGenEnabled: Boolean = false,
    val voiceInputEnabled: Boolean = false,
    val myInvoisEnabled: Boolean = false,
    val satuKidsEnabled: Boolean = false,
    val billingEnabled: Boolean = false,
    val globalAiKillSwitch: Boolean = false,
    val reducedMotion: Boolean = false
)

@Serializable
data class AiUsageState(
    val requestsThisMonth: Int = 0,
    val monthlyAllowanceFree: Int = 30,
    val estimatedSpendUsd: Double = 0.0,
    val pilotCapUsd: Double = 500.0,
    val lastProviderUsed: String = "offline-local"
)

@Serializable
data class BackupPayload(
    val version: Int = 3,
    val profile: BusinessProfile = BusinessProfile(),
    val notes: List<OrderNote> = emptyList(),
    val invoices: List<Invoice> = emptyList(),
    val customers: List<Customer> = emptyList(),
    val products: List<Product> = emptyList(),
    val orders: List<SalesOrder> = emptyList(),
    val expenses: List<ExpenseRecord> = emptyList(),
    val lang: String = "ms",
    val themeMode: ThemeMode = ThemeMode.LIGHT
)

// Calculator Coach (deterministic rule-based helper across all 6 languages)
enum class CoachStatus { REVIEW, LOSS, BREAK_EVEN, PROFIT }

data class QuickCoachResult(
    val status: CoachStatus,
    val breakEvenPerUnit: Double,
    val extraPerUnit: Double,
    val afterCostPerUnit: Double,
    val explanationKey: String,
    val cautionKey: String
) {
    fun explanation(lang: AppLanguage): String = SatuStrings.get(explanationKey, lang)
    fun caution(lang: AppLanguage): String = SatuStrings.get(cautionKey, lang)
}

fun evaluateQuickCoach(cost: Double, price: Double, quantity: Double, extra: Double, discount: Double = 0.0): QuickCoachResult {
    val nums = listOf(cost, price, quantity, extra, discount)
    if (nums.any { !it.isFinite() || it < 0.0 } || quantity <= 0.0) {
        return QuickCoachResult(
            status = CoachStatus.REVIEW,
            breakEvenPerUnit = 0.0,
            extraPerUnit = 0.0,
            afterCostPerUnit = 0.0,
            explanationKey = "coach_review",
            cautionKey = "coach_caution"
        )
    }
    val calc = MoneyMath.calculate(
        ingredientPerUnit = MoneyMath.bd(cost),
        packagingPerUnit = MoneyMath.bd(0.0),
        deliveryPerOrder = MoneyMath.bd(0.0),
        extraFixedCost = MoneyMath.bd(extra),
        sellingPricePerUnit = MoneyMath.bd(price),
        quantity = MoneyMath.bd(quantity),
        discountAmount = MoneyMath.bd(discount)
    )
    val extraPerUnit = if (quantity > 0) extra / quantity else 0.0
    val breakEvenPerUnit = cost + extraPerUnit
    val afterCostPerUnit = calc.netProfitEstimate.toDouble() / quantity
    val total = calc.netProfitEstimate.toDouble()
    val status = when {
        kotlin.math.abs(total) < 0.005 -> CoachStatus.BREAK_EVEN
        total < 0.0 -> CoachStatus.LOSS
        else -> CoachStatus.PROFIT
    }
    val explanationKey = when (status) {
        CoachStatus.LOSS -> "coach_loss"
        CoachStatus.BREAK_EVEN -> "coach_breakeven"
        else -> "coach_profit"
    }
    return QuickCoachResult(
        status = status,
        breakEvenPerUnit = MoneyMath.toDouble(MoneyMath.bd(breakEvenPerUnit)),
        extraPerUnit = MoneyMath.toDouble(MoneyMath.bd(extraPerUnit)),
        afterCostPerUnit = MoneyMath.toDouble(MoneyMath.bd(afterCostPerUnit)),
        explanationKey = explanationKey,
        cautionKey = "coach_caution"
    )
}
