package com.example.data

import kotlinx.serialization.Serializable

@Serializable
enum class AppLanguage(val code: String, val shortLabel: String, val displayName: String, val ready: Boolean = true) {
    MS("ms", "BM", "Bahasa Melayu", true),
    EN("en", "EN", "English", true),
    AR("ar", "العربية", "العربية", true);

    val isRtl: Boolean get() = this == AR

    companion object {
        val plannedLanguages = listOf("中文 (Mandarin) — Planned", "தமிழ் (Tamil) — Planned", "Bahasa Indonesia — Planned")
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: MS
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
enum class NoteCategory(val labelMs: String, val labelEn: String, val labelAr: String) {
    BUSINESS("Perniagaan", "Business", "الأعمال"),
    CUSTOMER("Pelanggan", "Customer", "العميل"),
    PRODUCT_IDEA("Idea Produk", "Product Idea", "فكرة منتج"),
    TASK("Tugasan", "Task", "مهمة"),
    CHECKLIST("Senarai Semak", "Checklist", "قائمة تحقق"),
    ORDER("Pesanan", "Order", "طلب");

    fun label(lang: AppLanguage) = when (lang) {
        AppLanguage.MS -> labelMs
        AppLanguage.EN -> labelEn
        AppLanguage.AR -> labelAr
    }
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
enum class DocumentType(val prefix: String, val labelMs: String, val labelEn: String, val labelAr: String) {
    QUOTATION("QTN", "SEBUT HARGA", "QUOTATION", "عرض سعر"),
    INVOICE("INV", "INVOICE", "INVOICE", "فاتورة"),
    RECEIPT("RCP", "RESIT", "RECEIPT", "إيصال");

    fun label(lang: AppLanguage) = when (lang) {
        AppLanguage.MS -> labelMs
        AppLanguage.EN -> labelEn
        AppLanguage.AR -> labelAr
    }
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
                description = description.ifBlank { "Pesanan pelanggan" },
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
enum class OrderStatus(val labelMs: String, val labelEn: String, val labelAr: String) {
    DRAFT("Draf", "Draft", "مسودة"),
    CONFIRMED("Disahkan", "Confirmed", "مؤكد"),
    PREPARING("Disediakan", "Preparing", "قيد التجهيز"),
    READY("Sedia", "Ready", "جاهز"),
    DELIVERED("Dihantar", "Delivered", "تم التوصيل"),
    COMPLETED("Selesai", "Completed", "مكتمل"),
    CANCELLED("Dibatalkan", "Cancelled", "ملغى");

    fun label(lang: AppLanguage) = when (lang) {
        AppLanguage.MS -> labelMs
        AppLanguage.EN -> labelEn
        AppLanguage.AR -> labelAr
    }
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

// Calculator Coach (deterministic rule-based helper)
enum class CoachStatus { REVIEW, LOSS, BREAK_EVEN, PROFIT }

data class QuickCoachResult(
    val status: CoachStatus,
    val breakEvenPerUnit: Double,
    val extraPerUnit: Double,
    val afterCostPerUnit: Double,
    val explanationMs: String,
    val explanationEn: String,
    val explanationAr: String,
    val cautionMs: String,
    val cautionEn: String,
    val cautionAr: String
)

fun evaluateQuickCoach(cost: Double, price: Double, quantity: Double, extra: Double): QuickCoachResult {
    val nums = listOf(cost, price, quantity, extra)
    if (nums.any { !it.isFinite() || it < 0.0 } || quantity <= 0.0) {
        return QuickCoachResult(
            status = CoachStatus.REVIEW,
            breakEvenPerUnit = 0.0,
            extraPerUnit = 0.0,
            afterCostPerUnit = 0.0,
            explanationMs = "Masukkan kos, harga, kuantiti dan kos tambahan yang sah. Kuantiti mesti lebih daripada sifar.",
            explanationEn = "Enter valid non-negative costs and prices, with a quantity above zero.",
            explanationAr = "أدخل تكلفة وسعراً وكمية صالحة. يجب أن تكون الكمية أكبر من صفر.",
            cautionMs = "Kiraan ini panduan kasar. Semak semua kos sebenar dahulu.",
            cautionEn = "These are rough estimates. Confirm all actual costs first.",
            cautionAr = "إرشادات آلية مبنية على الأرقام المدخلة فقط؛ وليست نصيحة مالية أو ضريبية أو محاسبية."
        )
    }
    val calc = MoneyMath.calculate(
        ingredientPerUnit = MoneyMath.bd(cost),
        packagingPerUnit = MoneyMath.bd(0.0),
        deliveryPerOrder = MoneyMath.bd(0.0),
        extraFixedCost = MoneyMath.bd(extra),
        sellingPricePerUnit = MoneyMath.bd(price),
        quantity = MoneyMath.bd(quantity)
    )
    val extraPerUnit = if (quantity > 0) extra / quantity else 0.0
    val breakEvenPerUnit = cost + extraPerUnit
    val afterCostPerUnit = price - breakEvenPerUnit
    val total = calc.netProfitEstimate.toDouble()
    val status = when {
        kotlin.math.abs(total) < 0.005 -> CoachStatus.BREAK_EVEN
        total < 0.0 -> CoachStatus.LOSS
        else -> CoachStatus.PROFIT
    }
    val explanationMs = when (status) {
        CoachStatus.LOSS -> "Anggaran jualan belum menampung modal dan kos tambahan. Semak kos dan harga sebelum keluarkan dokumen."
        CoachStatus.BREAK_EVEN -> "Anggaran jualan hampir pada titik pulang modal; belum mengambil kira kos yang tidak dimasukkan."
        else -> "Anggaran jualan melebihi kos yang diisi. Asingkan juga wang untuk kos yang belum direkodkan."
    }
    val explanationEn = when (status) {
        CoachStatus.LOSS -> "The estimated sale does not cover entered costs. Review pricing and costs before preparing documents."
        CoachStatus.BREAK_EVEN -> "The estimate is near break-even; unentered expenses are not included."
        else -> "The estimated sale covers the entered costs. Allow for other expenses not recorded."
    }
    val explanationAr = when (status) {
        CoachStatus.LOSS -> "المبيعات المقدّرة لا تغطي التكاليف المدخلة. راجع الأسعار والتكاليف قبل إعداد المستندات."
        CoachStatus.BREAK_EVEN -> "التقدير قريب من نقطة التعادل، ولا يشمل النفقات غير المدخلة."
        else -> "المبيعات المقدّرة تغطي التكاليف المدخلة. ضع في الحسبان النفقات الأخرى غير المسجلة."
    }
    return QuickCoachResult(
        status = status,
        breakEvenPerUnit = MoneyMath.toDouble(MoneyMath.bd(breakEvenPerUnit)),
        extraPerUnit = MoneyMath.toDouble(MoneyMath.bd(extraPerUnit)),
        afterCostPerUnit = MoneyMath.toDouble(MoneyMath.bd(afterCostPerUnit)),
        explanationMs = explanationMs,
        explanationEn = explanationEn,
        explanationAr = explanationAr,
        cautionMs = "Panduan automatik berdasarkan angka di atas sahaja; bukan nasihat kewangan, cukai atau perakaunan. Tiada data pelanggan dihantar.",
        cautionEn = "Automatic guidance based only on the numbers above; not financial, tax or accounting advice. No customer details are transmitted.",
        cautionAr = "إرشادات آلية مبنية على الأرقام المدخلة فقط؛ وليست نصيحة مالية أو ضريبية أو محاسبية. لا تُرسل بيانات العملاء."
    )
}
