package com.example.ui.satu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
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
        invoices.filter { filterType == null || it.documentType == filterType }
            .sortedByDescending { it.id }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenTitle(
                title = when (language) { AppLanguage.MS -> "Dokumen"; AppLanguage.EN -> "Documents"; AppLanguage.AR -> "المستندات" },
                subtitle = when (language) {
                    AppLanguage.MS -> "Sebut Harga (QTN) → Invoice (INV) → Resit (RCP). Dokumen biasa — bukan e-Invois LHDN."
                    AppLanguage.EN -> "Quotation (QTN) → Invoice (INV) → Receipt (RCP). Ordinary records — not LHDN e-Invoices."
                    AppLanguage.AR -> "عرض سعر ← فاتورة ← إيصال. مستندات تجارية عادية."
                }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SatuPrimaryButton(
                    text = "+ QTN",
                    onClick = { onAddDocument(DocumentType.QUOTATION) },
                    modifier = Modifier.weight(1f).testTag("add_qtn_button")
                )
                SatuPrimaryButton(
                    text = "+ INV",
                    onClick = { onAddDocument(DocumentType.INVOICE) },
                    modifier = Modifier.weight(1f).testTag("add_inv_button")
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filterType == null,
                        onClick = { filterType = null },
                        label = { Text("Semua (${invoices.size})") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
                items(DocumentType.entries) { dt ->
                    FilterChip(
                        selected = filterType == dt,
                        onClick = { filterType = dt },
                        label = { Text("${dt.prefix} (${invoices.count { it.documentType == dt }})") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        if (visibleDocs.isEmpty()) {
            item {
                SatuCard {
                    Text(
                        text = when (language) {
                            AppLanguage.MS -> "Tiada dokumen lagi. Cipta Sebut Harga atau Invoice baharu di atas."
                            AppLanguage.EN -> "No documents yet. Create a new Quotation or Invoice above."
                            AppLanguage.AR -> "لا توجد مستندات بعد."
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(color = cs.onSurfaceVariant)
                    )
                }
            }
        }

        items(visibleDocs, key = { it.id }) { doc ->
            DocumentCard(
                invoice = doc,
                profile = profile,
                language = language,
                onUpdate = { fn -> onUpdateInvoice(doc.id, fn) },
                onAddItem = { onAddLineItem(doc.id) },
                onUpdateItem = { itemId, fn -> onUpdateLineItem(doc.id, itemId, fn) },
                onRemoveItem = { itemId -> onRemoveLineItem(doc.id, itemId) },
                onConvertQtn = { onConvertQuotation(doc.id) },
                onMarkPaid = { onMarkPaid(doc.id) },
                onDelete = { onDeleteInvoice(doc.id) },
                onShareText = {
                    DocumentExporter.shareText(context, doc.displayCode(), DocumentExporter.buildShareText(doc, profile, language))
                },
                onShareWhatsApp = {
                    DocumentExporter.shareViaWhatsApp(context, DocumentExporter.buildShareText(doc, profile, language), doc.phone)
                },
                onExportPdf = {
                    val file = DocumentExporter.createInvoicePdf(context, doc, profile, language)
                    DocumentExporter.sharePdf(context, file)
                },
                onPrintPdf = {
                    val file = DocumentExporter.createInvoicePdf(context, doc, profile, language)
                    DocumentExporter.printPdf(context, file)
                }
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun DocumentCard(
    invoice: Invoice,
    profile: BusinessProfile,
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
    var paidInput by remember(invoice.id, invoice.paidAmount) {
        mutableStateOf(if (invoice.paidAmount > 0) invoice.paidAmount.toString() else "")
    }
    var discountInput by remember(invoice.id, invoice.discount) {
        mutableStateOf(if (invoice.discount > 0) invoice.discount.toString() else "")
    }
    var deliveryInput by remember(invoice.id, invoice.delivery) {
        mutableStateOf(if (invoice.delivery > 0) invoice.delivery.toString() else "")
    }

    SatuCard(
        borderColor = when (invoice.documentType) {
            DocumentType.RECEIPT -> SuccessGreen.copy(alpha = 0.5f)
            DocumentType.QUOTATION -> GoldAccent
            DocumentType.INVOICE -> cs.outline
        }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                StatusPill(
                    text = invoice.displayCode(),
                    containerColor = if (invoice.isPaid) cs.primaryContainer else GoldSoft,
                    contentColor = if (invoice.isPaid) cs.primary else GoldText
                )
                Text(invoice.documentType.label(language), style = MaterialTheme.typography.labelSmall.copy(color = cs.onSurfaceVariant))
            }
            IconButton(onClick = { expanded = !expanded }) {
                Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = "Edit")
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                Text(invoice.customer.ifBlank { "Pelanggan" }, style = MaterialTheme.typography.titleMedium)
                Text(invoice.date, style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant))
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(Formatters.money(invoice.amount), style = MaterialTheme.typography.titleLarge.copy(color = cs.primary, fontWeight = FontWeight.ExtraBold))
                if (!invoice.isPaid && invoice.paidAmount > 0) {
                    Text("Baki: ${Formatters.money(invoice.balanceDue)}", style = MaterialTheme.typography.labelSmall.copy(color = WarningAmber))
                }
            }
        }

        if (expanded && !invoice.finalized) {
            SatuField(label = "Pelanggan", value = invoice.customer, onValueChange = { v -> onUpdate { it.copy(customer = v) } })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SatuField(label = "Telefon", value = invoice.phone, onValueChange = { v -> onUpdate { it.copy(phone = v) } }, modifier = Modifier.weight(1f), keyboardType = KeyboardType.Phone)
                SatuField(label = "Tarikh Akhir", value = invoice.dueDate, onValueChange = { v -> onUpdate { it.copy(dueDate = v) } }, modifier = Modifier.weight(1f))
            }
            invoice.resolvedItems().forEach { item ->
                var qtyStr by remember(item.id, item.qty) { mutableStateOf(item.qty.toString()) }
                var priceStr by remember(item.id, item.unitPrice) { mutableStateOf(item.unitPrice.toString()) }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SatuField(
                        label = "Item",
                        value = item.description,
                        onValueChange = { v -> onUpdateItem(item.id) { it.copy(description = v) } }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        SatuField(label = "Qty", value = qtyStr, onValueChange = { v -> qtyStr = v; onUpdateItem(item.id) { it.copy(qty = MoneyMath.toDouble(MoneyMath.bd(v))) } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                        SatuField(label = "Harga", value = priceStr, onValueChange = { v -> priceStr = v; onUpdateItem(item.id) { it.copy(unitPrice = MoneyMath.toDouble(MoneyMath.bd(v))) } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                        IconButton(onClick = { onRemoveItem(item.id) }) { Icon(Icons.Default.Close, contentDescription = "Remove item") }
                    }
                }
            }
            OutlinedButton(onClick = onAddItem, modifier = Modifier.heightIn(min = 48.dp)) { Text("+ Tambah Item") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SatuField(label = "Diskaun (RM)", value = discountInput, onValueChange = { v -> discountInput = v; onUpdate { it.copy(discount = MoneyMath.toDouble(MoneyMath.bd(v))) } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                SatuField(label = "Hantar (RM)", value = deliveryInput, onValueChange = { v -> deliveryInput = v; onUpdate { it.copy(delivery = MoneyMath.toDouble(MoneyMath.bd(v))) } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SatuField(label = "Bayaran Diterima", value = paidInput, onValueChange = { v -> paidInput = v; onUpdate { it.copy(paidAmount = MoneyMath.toDouble(MoneyMath.bd(v))) } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                SatuField(label = "Kaedah Bayar", value = invoice.paymentMethod, onValueChange = { v -> onUpdate { it.copy(paymentMethod = v) } }, placeholder = "DuitNow QR", modifier = Modifier.weight(1f))
            }
        }

        // Workflow Actions
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            if (invoice.documentType == DocumentType.QUOTATION) {
                SatuPrimaryButton(
                    text = "→ INV",
                    onClick = onConvertQtn,
                    modifier = Modifier.weight(1f).testTag("convert_qtn_${invoice.id}")
                )
            } else if (!invoice.isPaid) {
                SatuPrimaryButton(
                    text = when (language) { AppLanguage.MS -> "Tanda Dibayar (RCP)"; AppLanguage.EN -> "Mark Paid (RCP)"; AppLanguage.AR -> "تأكيد الدفع" },
                    icon = Icons.Default.CheckCircle,
                    onClick = onMarkPaid,
                    modifier = Modifier.weight(1f).testTag("mark_paid_${invoice.id}")
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onShareWhatsApp, modifier = Modifier.testTag("doc_wa_${invoice.id}")) {
                Icon(Icons.Default.Chat, contentDescription = "WhatsApp", tint = cs.primary)
            }
            IconButton(onClick = onShareText) {
                Icon(Icons.Default.Share, contentDescription = "Share text", tint = cs.primary)
            }
            IconButton(onClick = onExportPdf, modifier = Modifier.testTag("doc_pdf_${invoice.id}")) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = "Export PDF", tint = cs.primary)
            }
            IconButton(onClick = onPrintPdf) {
                Icon(Icons.Default.Print, contentDescription = "Print", tint = cs.primary)
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_doc_${invoice.id}")) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = DangerRed)
            }
        }
    }
}
