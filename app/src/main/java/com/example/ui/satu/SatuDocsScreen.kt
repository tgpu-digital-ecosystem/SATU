package com.example.ui.satu

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.DocumentExporter
import com.example.util.Formatters

@Composable
fun SatuDocsScreen(
    language: AppLanguage,
    profile: BusinessProfile,
    invoices: List<Invoice>,
    onAddDocument: (DocumentType) -> Unit,
    onUpdateInvoice: (Long, (Invoice) -> Invoice) -> Unit,
    onAddLineItem: (Long) -> Unit,
    onUpdateLineItem: (Long, Long, (InvoiceLineItem) -> InvoiceLineItem) -> Unit,
    onRemoveLineItem: (Long, Long) -> Unit,
    onConvertQuotation: (Long) -> Unit,
    onMarkPaid: (Long) -> Unit,
    onDeleteInvoice: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    var filterType by remember { mutableStateOf<DocumentType?>(null) }

    val visibleDocs = remember(invoices, filterType) {
        invoices.filter { filterType == null || it.documentType == filterType }.sortedByDescending { it.id }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(cs.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenTitle(
                title = SatuStrings.get("nav_docs", language),
                subtitle = SatuStrings.get("docs_subtitle", language)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SatuPrimaryButton("+ QTN", onClick = { onAddDocument(DocumentType.QUOTATION) }, modifier = Modifier.weight(1f).testTag("add_qtn_button"))
                SatuPrimaryButton("+ INV", onClick = { onAddDocument(DocumentType.INVOICE) }, modifier = Modifier.weight(1f).testTag("add_inv_button"))
            }
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filterType == null,
                        onClick = { filterType = null },
                        label = { SatuText("${SatuStrings.get("action_all", language)} (${invoices.size})") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
                items(DocumentType.entries) { dt ->
                    FilterChip(
                        selected = filterType == dt,
                        onClick = { filterType = dt },
                        label = { SatuText("${dt.prefix} (${invoices.count { it.documentType == dt }})") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        if (visibleDocs.isEmpty()) {
            item {
                SatuCard {
                    SatuText(SatuStrings.get("docs_empty", language), style = MaterialTheme.typography.bodyMedium.copy(color = cs.onSurfaceVariant))
                }
            }
        }

        items(visibleDocs, key = { it.id }) { doc ->
            DocumentCard(
                invoice = doc,
                language = language,
                onUpdate = { fn -> onUpdateInvoice(doc.id, fn) },
                onAddItem = { onAddLineItem(doc.id) },
                onUpdateItem = { itemId, fn -> onUpdateLineItem(doc.id, itemId, fn) },
                onRemoveItem = { itemId -> onRemoveLineItem(doc.id, itemId) },
                onConvertQtn = { onConvertQuotation(doc.id) },
                onMarkPaid = { onMarkPaid(doc.id) },
                onDelete = { onDeleteInvoice(doc.id) },
                onShareText = { DocumentExporter.shareText(context, doc.displayCode(), DocumentExporter.buildShareText(doc, profile, language)) },
                onShareWhatsApp = { DocumentExporter.shareViaWhatsApp(context, DocumentExporter.buildShareText(doc, profile, language), doc.phone) },
                onExportPdf = {
                    runCatching { DocumentExporter.sharePdf(context, DocumentExporter.createInvoicePdf(context, doc, profile, language)) }
                        .onFailure { Toast.makeText(context, SatuStrings.get("docs_pdf_failed", language), Toast.LENGTH_LONG).show() }
                },
                onPrintPdf = {
                    runCatching { DocumentExporter.printPdf(context, DocumentExporter.createInvoicePdf(context, doc, profile, language)) }
                        .onFailure { Toast.makeText(context, SatuStrings.get("docs_pdf_failed", language), Toast.LENGTH_LONG).show() }
                }
            )
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun DocumentCard(
    invoice: Invoice,
    language: AppLanguage,
    onUpdate: ((Invoice) -> Invoice) -> Unit,
    onAddItem: () -> Unit,
    onUpdateItem: (Long, (InvoiceLineItem) -> InvoiceLineItem) -> Unit,
    onRemoveItem: (Long) -> Unit,
    onConvertQtn: () -> Unit,
    onMarkPaid: () -> Unit,
    onDelete: () -> Unit,
    onShareText: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onExportPdf: () -> Unit,
    onPrintPdf: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var expanded by remember(invoice.id) { mutableStateOf(false) }
    var paidInput by remember(invoice.id, invoice.paidAmount) { mutableStateOf(if (invoice.paidAmount > 0) invoice.paidAmount.toString() else "") }
    var discountInput by remember(invoice.id, invoice.discount) { mutableStateOf(if (invoice.discount > 0) invoice.discount.toString() else "") }
    var deliveryInput by remember(invoice.id, invoice.delivery) { mutableStateOf(if (invoice.delivery > 0) invoice.delivery.toString() else "") }

    SatuCard(
        borderColor = when (invoice.documentType) {
            DocumentType.RECEIPT -> SuccessGreen.copy(alpha = 0.5f)
            DocumentType.QUOTATION -> GoldAccent
            DocumentType.INVOICE -> cs.outline
        }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                StatusPill(invoice.displayCode(), if (invoice.isPaid) cs.primaryContainer else GoldSoft, if (invoice.isPaid) cs.primary else GoldText)
                SatuText(invoice.documentType.label(language), style = MaterialTheme.typography.labelSmall.copy(color = cs.onSurfaceVariant))
            }
            IconButton(onClick = { expanded = !expanded }) {
                Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                SatuText(invoice.customer.ifBlank { SatuStrings.get("docs_customer", language) }, style = MaterialTheme.typography.titleMedium)
                SatuText(invoice.date, style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant))
            }
            Column(horizontalAlignment = Alignment.End) {
                SatuText(Formatters.money(invoice.amount), style = MaterialTheme.typography.titleLarge.copy(color = cs.primary, fontWeight = FontWeight.Bold))
                if (!invoice.isPaid && invoice.paidAmount > 0) {
                    SatuText("${SatuStrings.get("docs_balance", language)}: ${Formatters.money(invoice.balanceDue)}", style = MaterialTheme.typography.labelSmall.copy(color = WarningAmber))
                }
            }
        }

        if (expanded && !invoice.finalized) {
            SatuField(SatuStrings.get("docs_customer", language), invoice.customer, { v -> onUpdate { it.copy(customer = v) } })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SatuField(SatuStrings.get("notes_phone_field", language), invoice.phone, { v -> onUpdate { it.copy(phone = v) } }, modifier = Modifier.weight(1f), keyboardType = KeyboardType.Phone)
                SatuField(SatuStrings.get("docs_due_date", language), invoice.dueDate, { v -> onUpdate { it.copy(dueDate = v) } }, modifier = Modifier.weight(1f))
            }
            invoice.resolvedItems().forEach { item ->
                var qtyStr by remember(item.id, item.qty) { mutableStateOf(item.qty.toString()) }
                var priceStr by remember(item.id, item.unitPrice) { mutableStateOf(item.unitPrice.toString()) }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SatuField(SatuStrings.get("docs_item", language), item.description, { v -> onUpdateItem(item.id) { it.copy(description = v) } })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        SatuField(SatuStrings.get("docs_qty", language), qtyStr, { v -> qtyStr = v; MoneyMath.parseAmount(v)?.takeIf { it >= java.math.BigDecimal.ONE }?.let { q -> onUpdateItem(item.id) { it.copy(qty = MoneyMath.toDouble(q)) } } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                        SatuField(SatuStrings.get("docs_price", language), priceStr, { v -> priceStr = v; MoneyMath.parseAmount(v)?.takeIf { it >= java.math.BigDecimal.ZERO }?.let { p -> onUpdateItem(item.id) { it.copy(unitPrice = MoneyMath.toDouble(p)) } } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                        IconButton(onClick = { onRemoveItem(item.id) }) { Icon(Icons.Default.Close, contentDescription = SatuStrings.get("action_delete", language)) }
                    }
                }
            }
            OutlinedButton(onClick = onAddItem, modifier = Modifier.heightIn(min = 48.dp)) { SatuText(SatuStrings.get("docs_add_item", language)) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SatuField(SatuStrings.get("docs_discount", language), discountInput, { v -> discountInput = v; MoneyMath.parseAmount(v)?.takeIf { it >= java.math.BigDecimal.ZERO }?.let { amount -> onUpdate { it.copy(discount = MoneyMath.toDouble(amount)) } } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                SatuField(SatuStrings.get("docs_delivery", language), deliveryInput, { v -> deliveryInput = v; MoneyMath.parseAmount(v)?.takeIf { it >= java.math.BigDecimal.ZERO }?.let { amount -> onUpdate { it.copy(delivery = MoneyMath.toDouble(amount)) } } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SatuField(SatuStrings.get("docs_paid_received", language), paidInput, { v -> paidInput = v; MoneyMath.parseAmount(v)?.takeIf { it >= java.math.BigDecimal.ZERO }?.let { amount -> onUpdate { it.copy(paidAmount = MoneyMath.toDouble(amount)) } } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                SatuField(SatuStrings.get("docs_pay_method", language), invoice.paymentMethod, { v -> onUpdate { it.copy(paymentMethod = v) } }, modifier = Modifier.weight(1f))
            }
        }

        if (invoice.documentType == DocumentType.QUOTATION) {
            SatuPrimaryButton("→ INV", onClick = onConvertQtn, modifier = Modifier.testTag("convert_qtn_${invoice.id}"))
        } else if (!invoice.isPaid) {
            SatuPrimaryButton(SatuStrings.get("docs_mark_paid", language), icon = Icons.Default.CheckCircle, onClick = onMarkPaid, modifier = Modifier.testTag("mark_paid_${invoice.id}"))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onShareWhatsApp, modifier = Modifier.testTag("doc_wa_${invoice.id}")) { Icon(androidx.compose.material.icons.Icons.AutoMirrored.Filled.Chat, contentDescription = SatuStrings.get("action_whatsapp", language), tint = cs.primary) }
            IconButton(onClick = onShareText) { Icon(Icons.Default.Share, contentDescription = SatuStrings.get("action_share", language), tint = cs.primary) }
            IconButton(onClick = onExportPdf, modifier = Modifier.testTag("doc_pdf_${invoice.id}")) { Icon(Icons.Default.PictureAsPdf, contentDescription = SatuStrings.get("action_pdf", language), tint = cs.primary) }
            IconButton(onClick = onPrintPdf) { Icon(Icons.Default.Print, contentDescription = SatuStrings.get("action_print", language), tint = cs.primary) }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_doc_${invoice.id}")) { Icon(Icons.Default.DeleteOutline, contentDescription = SatuStrings.get("action_delete", language), tint = DangerRed) }
        }
    }
}
