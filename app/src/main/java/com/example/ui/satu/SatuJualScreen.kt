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
fun SatuJualScreen(
    language: AppLanguage,
    profile: BusinessProfile,
    customers: List<Customer>,
    products: List<Product>,
    orders: List<SalesOrder>,
    onAddCustomer: (String, String, String, String) -> Unit,
    onDeleteCustomer: (Long) -> Unit,
    onAddProduct: (String, String, Double, Double, Int) -> Unit,
    onAdjustStock: (Long, Int) -> Unit,
    onDeleteProduct: (Long) -> Unit,
    onAddOrder: (String, String, String, Double, Double, String) -> Unit,
    onUpdateOrderStatus: (Long, OrderStatus) -> Unit,
    onConvertOrderToInvoice: (SalesOrder) -> Unit,
    onDeleteOrder: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    var tab by remember { mutableIntStateOf(0) }
    var pendingStatusChange by remember { mutableStateOf<Pair<SalesOrder, OrderStatus>?>(null) }

    // Form state
    var oCust by remember { mutableStateOf("") }
    var oPhone by remember { mutableStateOf("") }
    var oItem by remember { mutableStateOf("") }
    var oQty by remember { mutableStateOf("1") }
    var oPrice by remember { mutableStateOf("") }
    var oNote by remember { mutableStateOf("") }

    var cName by remember { mutableStateOf("") }
    var cPhone by remember { mutableStateOf("") }
    var cAddr by remember { mutableStateOf("") }
    var cRemind by remember { mutableStateOf("") }

    var pName by remember { mutableStateOf("") }
    var pVariant by remember { mutableStateOf("") }
    var pPrice by remember { mutableStateOf("") }
    var pCost by remember { mutableStateOf("") }
    var pStock by remember { mutableStateOf("10") }

    pendingStatusChange?.let { (order, newStatus) ->
        AlertDialog(
            onDismissRequest = { pendingStatusChange = null },
            title = { Text("Sahkan perubahan status?") },
            text = { Text("Tukar pesanan #${order.id} (${order.customerName}) kepada '${newStatus.label(language)}'?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateOrderStatus(order.id, newStatus)
                        pendingStatusChange = null
                    },
                    modifier = Modifier.testTag("confirm_order_status_button")
                ) { Text("Sahkan") }
            },
            dismissButton = {
                TextButton(onClick = { pendingStatusChange = null }) { Text("Batal") }
            }
        )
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
                title = when (language) { AppLanguage.MS -> "Jual"; AppLanguage.EN -> "Sell"; AppLanguage.AR -> "المبيعات" },
                subtitle = when (language) {
                    AppLanguage.MS -> "Urus pesanan (7 status), pelanggan, produk, stok & draf WhatsApp."
                    AppLanguage.EN -> "Manage orders (7 statuses), customers, products, stock & WhatsApp drafts."
                    AppLanguage.AR -> "إدارة الطلبات والعملاء والمنتجات والمخزون."
                }
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val tabs = listOf(
                    "Pesanan (${orders.size})",
                    "Pelanggan (${customers.size})",
                    "Produk (${products.size})"
                )
                tabs.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = tab == idx,
                        onClick = { tab = idx },
                        shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("jual_tab_$idx")
                    ) { Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                }
            }
        }

        when (tab) {
            0 -> { // ORDERS
                item {
                    SatuCard {
                        Text("Pesanan Baharu", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SatuField(label = "Pelanggan", value = oCust, onValueChange = { oCust = it }, modifier = Modifier.weight(1f))
                            SatuField(label = "Telefon", value = oPhone, onValueChange = { oPhone = it }, keyboardType = KeyboardType.Phone, modifier = Modifier.weight(1f))
                        }
                        SatuField(label = "Item", value = oItem, onValueChange = { oItem = it })
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SatuField(label = "Qty", value = oQty, onValueChange = { oQty = it }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                            SatuField(label = "Harga / unit", value = oPrice, onValueChange = { oPrice = it }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                        }
                        SatuField(label = "Nota penghantaran / tarikh", value = oNote, onValueChange = { oNote = it })
                        SatuPrimaryButton(
                            text = "Simpan Pesanan (Draf)",
                            icon = Icons.Default.AddShoppingCart,
                            onClick = {
                                onAddOrder(
                                    oCust, oPhone, oItem,
                                    MoneyMath.toDouble(MoneyMath.bd(oQty)),
                                    MoneyMath.toDouble(MoneyMath.bd(oPrice)),
                                    oNote
                                )
                                oCust = ""; oPhone = ""; oItem = ""; oQty = "1"; oPrice = ""; oNote = ""
                            },
                            modifier = Modifier.testTag("add_order_button")
                        )
                    }
                }
                if (orders.isEmpty()) {
                    item { SatuCard { Text("Belum ada pesanan direkodkan.", color = cs.onSurfaceVariant) } }
                }
                items(orders, key = { it.id }) { order ->
                    SatuCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("#${order.id} · ${order.customerName}", style = MaterialTheme.typography.titleMedium)
                                if (order.deliveryNote.isNotBlank()) {
                                    Text(order.deliveryNote, style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant))
                                }
                            }
                            StatusPill(
                                text = order.status.label(language),
                                containerColor = when (order.status) {
                                    OrderStatus.COMPLETED -> cs.primaryContainer
                                    OrderStatus.CANCELLED -> DangerSoft
                                    else -> GoldSoft
                                },
                                contentColor = when (order.status) {
                                    OrderStatus.COMPLETED -> cs.primary
                                    OrderStatus.CANCELLED -> DangerRed
                                    else -> GoldText
                                }
                            )
                        }
                        order.items.forEach { it ->
                            Text("• ${it.description} (${it.qty.toInt()} × ${Formatters.money(it.unitPrice)})", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(Formatters.money(order.totalAmount), style = MaterialTheme.typography.titleLarge.copy(color = cs.primary, fontWeight = FontWeight.ExtraBold))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(OrderStatus.entries) { st ->
                                FilterChip(
                                    selected = order.status == st,
                                    onClick = { if (order.status != st) pendingStatusChange = order to st },
                                    label = { Text(st.label(language)) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            SatuSecondaryButton(
                                text = "Ke Invoice",
                                icon = Icons.Default.Receipt,
                                onClick = { onConvertOrderToInvoice(order) },
                                modifier = Modifier.weight(1f).testTag("order_to_inv_${order.id}")
                            )
                            IconButton(onClick = {
                                val msg = "Hi ${order.customerName}! Pesanan #${order.id} (${Formatters.money(order.totalAmount)}) — status: ${order.status.label(language)}. Terima kasih daripada ${profile.business.ifBlank { "SATU" }}."
                                DocumentExporter.shareViaWhatsApp(context, msg, order.customerPhone)
                            }) { Icon(Icons.Default.Chat, contentDescription = "WhatsApp draft", tint = cs.primary) }
                            IconButton(onClick = { onDeleteOrder(order.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete order", tint = DangerRed)
                            }
                        }
                    }
                }
            }

            1 -> { // CUSTOMERS
                item {
                    SatuCard {
                        Text("Pelanggan Baharu", style = MaterialTheme.typography.titleMedium)
                        SatuField(label = "Nama", value = cName, onValueChange = { cName = it })
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SatuField(label = "Telefon", value = cPhone, onValueChange = { cPhone = it }, keyboardType = KeyboardType.Phone, modifier = Modifier.weight(1f))
                            SatuField(label = "Peringatan ulang", value = cRemind, onValueChange = { cRemind = it }, placeholder = "Setiap Jumaat", modifier = Modifier.weight(1f))
                        }
                        SatuField(label = "Alamat / kawasan", value = cAddr, onValueChange = { cAddr = it })
                        SatuPrimaryButton(
                            text = "Simpan Pelanggan",
                            icon = Icons.Default.PersonAdd,
                            onClick = {
                                onAddCustomer(cName, cPhone, cAddr, cRemind)
                                cName = ""; cPhone = ""; cAddr = ""; cRemind = ""
                            },
                            modifier = Modifier.testTag("add_customer_button")
                        )
                    }
                }
                items(customers, key = { it.id }) { cust ->
                    val historyCount = orders.count { it.customerName.equals(cust.name, true) }
                    SatuCard {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cust.name, style = MaterialTheme.typography.titleMedium)
                                if (cust.phone.isNotBlank()) Text(cust.phone, style = MaterialTheme.typography.bodySmall)
                                if (cust.address.isNotBlank()) Text(cust.address, style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant))
                                if (cust.repeatReminder.isNotBlank()) Text("Ulang: ${cust.repeatReminder}", style = MaterialTheme.typography.labelSmall.copy(color = GoldAccent))
                                Text("Sejarah pesanan: $historyCount", style = MaterialTheme.typography.labelSmall.copy(color = cs.primary))
                            }
                            if (cust.phone.isNotBlank()) {
                                IconButton(onClick = {
                                    DocumentExporter.shareViaWhatsApp(context, "Hi ${cust.name}! Nak ulang pesanan minggu ini?", cust.phone)
                                }) { Icon(Icons.Default.Chat, contentDescription = "WhatsApp", tint = cs.primary) }
                            }
                            IconButton(onClick = { onDeleteCustomer(cust.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = DangerRed)
                            }
                        }
                    }
                }
            }

            2 -> { // PRODUCTS & STOCK
                item {
                    SatuCard {
                        Text("Produk / Stok Baharu", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SatuField(label = "Nama produk", value = pName, onValueChange = { pName = it }, modifier = Modifier.weight(1f))
                            SatuField(label = "Varian", value = pVariant, onValueChange = { pVariant = it }, modifier = Modifier.weight(0.8f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SatuField(label = "Harga jual", value = pPrice, onValueChange = { pPrice = it }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                            SatuField(label = "Kos", value = pCost, onValueChange = { pCost = it }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                            SatuField(label = "Stok", value = pStock, onValueChange = { pStock = it }, keyboardType = KeyboardType.Number, modifier = Modifier.weight(0.7f))
                        }
                        SatuPrimaryButton(
                            text = "Simpan Produk",
                            icon = Icons.Default.AddBox,
                            onClick = {
                                onAddProduct(
                                    pName, pVariant,
                                    MoneyMath.toDouble(MoneyMath.bd(pPrice)),
                                    MoneyMath.toDouble(MoneyMath.bd(pCost)),
                                    pStock.toIntOrNull() ?: 0
                                )
                                pName = ""; pVariant = ""; pPrice = ""; pCost = ""; pStock = "10"
                            },
                            modifier = Modifier.testTag("add_product_button")
                        )
                    }
                }
                items(products, key = { it.id }) { prod ->
                    SatuCard(borderColor = if (prod.isLowStock) WarningAmber else cs.outline) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(prod.name, style = MaterialTheme.typography.titleMedium)
                                    if (prod.isLowStock) StatusPill("STOK RENDAH", DangerSoft, DangerRed)
                                }
                                if (prod.variant.isNotBlank()) Text(prod.variant, style = MaterialTheme.typography.bodySmall)
                                Text("Jual ${Formatters.money(prod.unitPrice)} · Kos ${Formatters.money(prod.unitCost)}", style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onAdjustStock(prod.id, -1) },
                                    modifier = Modifier.testTag("stock_minus_${prod.id}")
                                ) { Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Decrease stock") }
                                Text("${prod.stockQty}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                IconButton(
                                    onClick = { onAdjustStock(prod.id, 1) },
                                    modifier = Modifier.testTag("stock_plus_${prod.id}")
                                ) { Icon(Icons.Default.AddCircleOutline, contentDescription = "Increase stock") }
                                IconButton(onClick = { onDeleteProduct(prod.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete product", tint = DangerRed)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
