package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.util.Formatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal

data class CalculatorState(
    val ingredientText: String = "12.00",
    val packagingText: String = "2.50",
    val deliveryText: String = "5.00",
    val extraText: String = "0.00",
    val priceText: String = "25.00",
    val qtyText: String = "10",
    val discountText: String = "0.00"
) {
    val breakdown: MoneyMath.CostBreakdown
        get() = MoneyMath.calculate(
            ingredientPerUnit = MoneyMath.bd(ingredientText),
            packagingPerUnit = MoneyMath.bd(packagingText),
            deliveryPerOrder = MoneyMath.bd(deliveryText),
            extraFixedCost = MoneyMath.bd(extraText),
            sellingPricePerUnit = MoneyMath.bd(priceText),
            quantity = MoneyMath.bd(qtyText),
            discountAmount = MoneyMath.bd(discountText)
        )

    val coach: QuickCoachResult
        get() = evaluateQuickCoach(
            cost = MoneyMath.toDouble(MoneyMath.bd(ingredientText) + MoneyMath.bd(packagingText)),
            price = MoneyMath.toDouble(MoneyMath.bd(priceText)),
            quantity = MoneyMath.toDouble(MoneyMath.bd(qtyText)),
            extra = MoneyMath.toDouble(MoneyMath.bd(deliveryText) + MoneyMath.bd(extraText))
        )
}

data class AnalyticsSnapshot(
    val totalSalesPaid: Double,
    val outstandingBalance: Double,
    val totalExpenses: Double,
    val grossProfitEstimate: Double,
    val completedOrders: Int,
    val totalOrders: Int,
    val repeatCustomers: Int,
    val topProducts: List<Pair<String, Double>>,
    val recentDocAmounts: List<Pair<String, Double>>
)

data class SatuUiState(
    val language: AppLanguage = AppLanguage.MS,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val profile: BusinessProfile = BusinessProfile(),
    val notes: List<OrderNote> = emptyList(),
    val invoices: List<Invoice> = emptyList(),
    val customers: List<Customer> = emptyList(),
    val products: List<Product> = emptyList(),
    val orders: List<SalesOrder> = emptyList(),
    val expenses: List<ExpenseRecord> = emptyList(),
    val calculator: CalculatorState = CalculatorState(),
    val flags: FeatureFlags = FeatureFlags(),
    val aiUsage: AiUsageState = AiUsageState(),
    val lastAiResponse: SatuAiResponse? = null,
    val aiBusy: Boolean = false,
    val statusBanner: String? = null
) {
    /** Strictly derived from real local business records (zero fabricated revenue). */
    val analytics: AnalyticsSnapshot
        get() {
            val paid = invoices.filter { it.isPaid && it.documentType != DocumentType.QUOTATION }
                .fold(BigDecimal.ZERO) { acc, i -> acc + MoneyMath.bd(i.amount) }
            val outstanding = invoices.filter { !it.isPaid && it.documentType != DocumentType.QUOTATION }
                .fold(BigDecimal.ZERO) { acc, i -> acc + MoneyMath.bd(i.balanceDue) }
            val expTotal = expenses.fold(BigDecimal.ZERO) { acc, e -> acc + MoneyMath.bd(e.amount) }
            val grossEst = paid - expTotal

            val orderCountByCustomer = orders.groupingBy { it.customerName.trim().lowercase() }.eachCount()
            val repeatCount = orderCountByCustomer.count { it.key.isNotBlank() && it.value >= 2 }

            val productTotals = mutableMapOf<String, Double>()
            invoices.filter { it.documentType != DocumentType.QUOTATION }.forEach { inv ->
                inv.resolvedItems().forEach { item ->
                    val name = item.description.ifBlank { "Item" }
                    productTotals[name] = (productTotals[name] ?: 0.0) + (item.qty * item.unitPrice)
                }
            }
            val top = productTotals.entries.sortedByDescending { it.value }.take(4).map { it.key to it.value }
            val trend = invoices.filter { it.documentType != DocumentType.QUOTATION }.takeLast(6).map { it.displayCode() to it.amount }

            return AnalyticsSnapshot(
                totalSalesPaid = MoneyMath.toDouble(paid),
                outstandingBalance = MoneyMath.toDouble(outstanding),
                totalExpenses = MoneyMath.toDouble(expTotal),
                grossProfitEstimate = MoneyMath.toDouble(grossEst),
                completedOrders = orders.count { it.status == OrderStatus.COMPLETED },
                totalOrders = orders.size,
                repeatCustomers = repeatCount,
                topProducts = top,
                recentDocAmounts = trend
            )
        }
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = SatuRepository(application.applicationContext)
    private val _state = MutableStateFlow(loadInitial())
    val state: StateFlow<SatuUiState> = _state.asStateFlow()

    private fun loadInitial(): SatuUiState {
        val backup = repo.loadSatuBackup()
        val flags = repo.loadFlags()
        return SatuUiState(
            language = AppLanguage.fromCode(backup.lang),
            themeMode = backup.themeMode,
            profile = backup.profile,
            notes = backup.notes,
            invoices = backup.invoices,
            customers = backup.customers,
            products = backup.products,
            orders = backup.orders,
            expenses = backup.expenses,
            flags = flags
        )
    }

    private fun persist(next: SatuUiState) {
        repo.saveSatuBackup(
            BackupPayload(
                version = 3,
                profile = next.profile,
                notes = next.notes,
                invoices = next.invoices,
                customers = next.customers,
                products = next.products,
                orders = next.orders,
                expenses = next.expenses,
                lang = next.language.code,
                themeMode = next.themeMode
            )
        )
    }

    fun clearBanner() = _state.update { it.copy(statusBanner = null) }
    fun setBanner(msg: String) = _state.update { it.copy(statusBanner = msg) }

    fun setLanguage(lang: AppLanguage) {
        _state.update { val n = it.copy(language = lang); persist(n); n }
    }

    fun setThemeMode(mode: ThemeMode) {
        _state.update { val n = it.copy(themeMode = mode); persist(n); n }
    }

    fun updateFlags(transform: (FeatureFlags) -> FeatureFlags) {
        _state.update {
            val f = transform(it.flags)
            repo.saveFlags(f)
            it.copy(flags = f)
        }
    }

    fun updateProfile(transform: (BusinessProfile) -> BusinessProfile) {
        _state.update { val n = it.copy(profile = transform(it.profile)); persist(n); n }
    }

    // --- NOTA ---
    fun addNote(category: NoteCategory = NoteCategory.ORDER) {
        val lang = _state.value.language
        val note = OrderNote(
            id = System.currentTimeMillis(),
            name = SatuStrings.get("notes_new", lang),
            detail = "",
            category = category
        )
        _state.update { val n = it.copy(notes = listOf(note) + it.notes); persist(n); n }
    }

    fun updateNote(id: Long, transform: (OrderNote) -> OrderNote) {
        _state.update { cur ->
            val updated = cur.notes.map { if (it.id == id) transform(it).copy(amount = transform(it).amount.coerceAtLeast(0.0)) else it }
            val n = cur.copy(notes = updated); persist(n); n
        }
    }

    fun deleteNote(id: Long) {
        _state.update { val n = it.copy(notes = it.notes.filterNot { x -> x.id == id }); persist(n); n }
    }

    fun createInvoiceFromNote(note: OrderNote): Long {
        val nextId = (_state.value.invoices.maxOfOrNull { it.id } ?: 0L) + 1L
        val inv = Invoice(
            id = nextId,
            customer = note.name,
            phone = note.phone,
            description = note.detail,
            items = listOf(InvoiceLineItem(1L, note.detail.ifBlank { "Pesanan" }, 1.0, note.amount.coerceAtLeast(0.0))),
            amount = note.amount.coerceAtLeast(0.0),
            documentType = DocumentType.INVOICE,
            date = Formatters.todayLabel()
        )
        _state.update { val n = it.copy(invoices = it.invoices + inv); persist(n); n }
        return nextId
    }

    // --- KIRA & EXPENSES ---
    fun updateCalculator(transform: (CalculatorState) -> CalculatorState) {
        _state.update { it.copy(calculator = transform(it.calculator)) }
    }

    fun createDocumentFromCalculator(type: DocumentType = DocumentType.INVOICE): Long {
        val lang = _state.value.language
        val b = _state.value.calculator.breakdown
        val nextId = (_state.value.invoices.maxOfOrNull { it.id } ?: 0L) + 1L
        val qty = MoneyMath.toDouble(b.quantity).coerceAtLeast(1.0)
        val price = MoneyMath.toDouble(b.sellingPricePerUnit)
        val inv = Invoice(
            id = nextId,
            customer = SatuStrings.get("docs_customer", lang),
            qty = qty,
            unitPrice = price,
            items = listOf(InvoiceLineItem(1L, SatuStrings.get("docs_item", lang), qty, price)),
            discount = MoneyMath.toDouble(b.discountAmount),
            delivery = MoneyMath.toDouble(b.deliveryPerOrder),
            amount = MoneyMath.toDouble(b.netRevenue + b.deliveryPerOrder),
            documentType = type,
            date = Formatters.todayLabel(lang)
        )
        _state.update { val n = it.copy(invoices = it.invoices + inv); persist(n); n }
        return nextId
    }

    fun addExpense(category: String, description: String, amount: Double) {
        val exp = ExpenseRecord(
            id = System.currentTimeMillis(),
            category = category.ifBlank { "Operasi" },
            description = description.ifBlank { "Perbelanjaan" },
            amount = amount.coerceAtLeast(0.0),
            dateLabel = Formatters.todayLabel()
        )
        _state.update { val n = it.copy(expenses = listOf(exp) + it.expenses); persist(n); n }
    }

    fun deleteExpense(id: Long) {
        _state.update { val n = it.copy(expenses = it.expenses.filterNot { e -> e.id == id }); persist(n); n }
    }

    // --- DOCUMENTS (QTN / INV / RCP) ---
    fun addDocument(type: DocumentType) {
        val lang = _state.value.language
        val nextId = (_state.value.invoices.maxOfOrNull { it.id } ?: 0L) + 1L
        val inv = Invoice(
            id = nextId,
            customer = SatuStrings.get("docs_customer", lang),
            items = listOf(InvoiceLineItem(1L, "", 1.0, 0.0)),
            documentType = type,
            date = Formatters.todayLabel(lang)
        )
        _state.update { val n = it.copy(invoices = it.invoices + inv); persist(n); n }
    }

    private fun recalcDoc(inv: Invoice): Invoice {
        val items = inv.resolvedItems()
        val total = MoneyMath.calculateDocumentTotal(items, MoneyMath.bd(inv.discount), MoneyMath.bd(inv.delivery))
        return inv.copy(items = items, amount = MoneyMath.toDouble(total))
    }

    fun updateInvoice(id: Long, transform: (Invoice) -> Invoice) {
        _state.update { cur ->
            val updated = cur.invoices.map { if (it.id == id) recalcDoc(transform(it)) else it }
            val n = cur.copy(invoices = updated); persist(n); n
        }
    }

    fun addLineItem(invoiceId: Long) = updateInvoice(invoiceId) { inv ->
        val existing = inv.resolvedItems()
        val nextItemId = (existing.maxOfOrNull { it.id } ?: 0L) + 1L
        inv.copy(items = existing + InvoiceLineItem(nextItemId, "", 1.0, 0.0))
    }

    fun updateLineItem(invoiceId: Long, itemId: Long, transform: (InvoiceLineItem) -> InvoiceLineItem) =
        updateInvoice(invoiceId) { inv ->
            inv.copy(items = inv.resolvedItems().map { if (it.id == itemId) transform(it) else it })
        }

    fun removeLineItem(invoiceId: Long, itemId: Long) = updateInvoice(invoiceId) { inv ->
        val cur = inv.resolvedItems()
        if (cur.size <= 1) inv else inv.copy(items = cur.filterNot { it.id == itemId })
    }

    fun convertQuotationToInvoice(id: Long) {
        updateInvoice(id) { it.copy(documentType = DocumentType.INVOICE, referenceCode = "INV-${it.id.toString().padStart(4, '0')}") }
        setBanner(SatuStrings.get("docs_converted_banner", _state.value.language))
    }

    fun markInvoicePaid(id: Long) {
        _state.update { cur ->
            val updated = cur.invoices.map {
                if (it.id == id) it.copy(
                    status = "Paid",
                    paidAmount = it.amount,
                    documentType = DocumentType.RECEIPT,
                    finalized = true,
                    referenceCode = "RCP-${it.id.toString().padStart(4, '0')}",
                    paidDate = Formatters.todayLabel()
                ) else it
            }
            val n = cur.copy(invoices = updated); persist(n); n
        }
    }

    fun deleteInvoice(id: Long) {
        _state.update { val n = it.copy(invoices = it.invoices.filterNot { i -> i.id == id }); persist(n); n }
    }

    // --- JUAL (CUSTOMERS, PRODUCTS, ORDERS) ---
    fun addCustomer(name: String, phone: String, address: String, repeatReminder: String = "") {
        if (name.isBlank()) return
        val c = Customer(System.currentTimeMillis(), name.trim(), phone.trim(), address.trim(), repeatReminder = repeatReminder.trim())
        _state.update { val n = it.copy(customers = listOf(c) + it.customers); persist(n); n }
    }

    fun deleteCustomer(id: Long) {
        _state.update { val n = it.copy(customers = it.customers.filterNot { c -> c.id == id }); persist(n); n }
    }

    fun addProduct(name: String, variant: String, price: Double, cost: Double, stock: Int) {
        if (name.isBlank()) return
        val p = Product(System.currentTimeMillis(), name.trim(), variant.trim(), price.coerceAtLeast(0.0), cost.coerceAtLeast(0.0), stock.coerceAtLeast(0))
        _state.update { val n = it.copy(products = listOf(p) + it.products); persist(n); n }
    }

    fun adjustProductStock(id: Long, delta: Int) {
        _state.update { cur ->
            val updated = cur.products.map { if (it.id == id) it.copy(stockQty = (it.stockQty + delta).coerceAtLeast(0)) else it }
            val n = cur.copy(products = updated); persist(n); n
        }
    }

    fun deleteProduct(id: Long) {
        _state.update { val n = it.copy(products = it.products.filterNot { p -> p.id == id }); persist(n); n }
    }

    fun addSalesOrder(customerName: String, customerPhone: String, itemName: String, qty: Double, unitPrice: Double, deliveryNote: String) {
        val safeQty = qty.coerceAtLeast(1.0)
        val safePrice = unitPrice.coerceAtLeast(0.0)
        val total = MoneyMath.toDouble(MoneyMath.bd(safeQty) * MoneyMath.bd(safePrice))
        val order = SalesOrder(
            id = (_state.value.orders.maxOfOrNull { it.id } ?: 0L) + 1L,
            customerName = customerName.ifBlank { "Pelanggan" },
            customerPhone = customerPhone.trim(),
            items = listOf(InvoiceLineItem(1L, itemName.ifBlank { "Pesanan" }, safeQty, safePrice)),
            totalAmount = total,
            status = OrderStatus.DRAFT,
            deliveryNote = deliveryNote.trim()
        )
        _state.update { val n = it.copy(orders = listOf(order) + it.orders); persist(n); n }
    }

    fun updateOrderStatus(orderId: Long, status: OrderStatus) {
        _state.update { cur ->
            val updated = cur.orders.map { if (it.id == orderId) it.copy(status = status) else it }
            val n = cur.copy(orders = updated); persist(n); n
        }
    }

    fun convertOrderToInvoice(order: SalesOrder): Long {
        val nextId = (_state.value.invoices.maxOfOrNull { it.id } ?: 0L) + 1L
        val inv = Invoice(
            id = nextId,
            customer = order.customerName,
            phone = order.customerPhone,
            items = order.items,
            amount = order.totalAmount,
            documentType = DocumentType.INVOICE,
            date = Formatters.todayLabel()
        )
        _state.update { cur ->
            val updatedOrders = cur.orders.map { if (it.id == order.id) it.copy(linkedInvoiceId = nextId) else it }
            val n = cur.copy(invoices = cur.invoices + inv, orders = updatedOrders); persist(n); n
        }
        return nextId
    }

    fun deleteOrder(id: Long) {
        _state.update { val n = it.copy(orders = it.orders.filterNot { o -> o.id == id }); persist(n); n }
    }

    // --- SATU AI ---
    fun runAiAssistant(prompt: String, task: String) {
        val cur = _state.value
        val provider: SatuAiProvider = BedrockGatewayProvider(cur.flags, cur.aiUsage)
        viewModelScope.launch {
            _state.update { it.copy(aiBusy = true) }
            val response = provider.process(prompt, task, cur.language, cur.profile.business)
            _state.update {
                it.copy(
                    aiBusy = false,
                    lastAiResponse = response,
                    aiUsage = it.aiUsage.copy(
                        requestsThisMonth = it.aiUsage.requestsThisMonth + if (response.usedCloudCall) 1 else 0,
                        lastProviderUsed = response.providerId
                    )
                )
            }
        }
    }

    fun saveExtractedOrderDraft(draft: ExtractedOrderDraft) {
        val lang = _state.value.language
        val qty = (draft.quantity ?: 1).toDouble()
        val price = draft.unitPriceRm ?: 0.0
        addSalesOrder(
            customerName = SatuStrings.get("status_draft", lang),
            customerPhone = "",
            itemName = draft.product.ifBlank { SatuStrings.get("docs_item", lang) },
            qty = qty,
            unitPrice = price,
            deliveryNote = draft.deliveryDateNote
        )
        setBanner(SatuStrings.get("ai_draft_saved_banner", lang))
    }

    // --- BACKUP / EXPORT / RESET ---
    fun buildBackupJson(): Result<String> {
        val s = _state.value
        return repo.exportBackupJson(
            BackupPayload(
                version = 3, profile = s.profile, notes = s.notes, invoices = s.invoices,
                customers = s.customers, products = s.products, orders = s.orders,
                expenses = s.expenses, lang = s.language.code, themeMode = s.themeMode
            )
        )
    }

    fun buildSalesCsv(): String {
        val s = _state.value
        return repo.exportSalesCsv(
            BackupPayload(invoices = s.invoices, customers = s.customers, orders = s.orders)
        )
    }

    fun restoreBackupJson(raw: String): Result<Unit> =
        repo.importBackupJson(raw).map { d ->
            _state.update {
                it.copy(
                    language = AppLanguage.fromCode(d.lang),
                    themeMode = d.themeMode,
                    profile = d.profile,
                    notes = d.notes,
                    invoices = d.invoices,
                    customers = d.customers,
                    products = d.products,
                    orders = d.orders,
                    expenses = d.expenses
                )
            }
        }

    fun wipeSatuLocalDataOnly() {
        val lang = _state.value.language
        repo.clearSatuLocalDataOnly()
        _state.update {
            SatuUiState(language = it.language, themeMode = it.themeMode, flags = it.flags)
        }
        setBanner(SatuStrings.get("banner_wiped", lang))
    }
}
