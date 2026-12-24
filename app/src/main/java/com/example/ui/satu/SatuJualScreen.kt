package com.example.ui.satu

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
    val orderQty = MoneyMath.orderQuantity(oQty)
    val orderPrice = MoneyMath.nonNegativeAmount(oPrice)
    val productPrice = MoneyMath.nonNegativeAmount(pPrice)
    val productCost = MoneyMath.nonNegativeAmount(pCost)
    val productStock = MoneyMath.stockQuantity(pStock)

    pendingStatusChange?.let { (order, newStatus) ->
        AlertDialog(
            onDismissRequest = { pendingStatusChange = null },
            title = { SatuText(SatuStrings.get("jual_status_confirm_title", language)) },
            text = { SatuText("#${order.id} (${order.customerName}) → ${newStatus.label(language)}") },
            confirmButton = {
                TextButton(
                    onClick = { onUpdateOrderStatus(order.id, newStatus); pendingStatusChange = null },
                    modifier = Modifier.testTag("confirm_order_status_button")
                ) { SatuText(SatuStrings.get("action_confirm", language)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingStatusChange = null }) { SatuText(SatuStrings.get("action_cancel", language)) }
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(cs.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenTitle(
                title = SatuStrings.get("nav_jual", language),
                subtitle = SatuStrings.get("jual_subtitle", language)
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val tabs = listOf(
                    "${SatuStrings.get("jual_tab_orders", language)} (${orders.size})",
                    "${SatuStrings.get("jual_tab_customers", language)} (${customers.size})",
                    "${SatuStrings.get("jual_tab_products", language)} (${products.size})"
                )
                tabs.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = tab == idx,
                        onClick = { tab = idx },
                        shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("jual_tab_$idx")
                    ) { SatuText(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                }
            }
        }

        when (tab) {
            0 -> {
                item {
                    SatuCard {
                        SatuText(SatuStrings.get("jual_new_order", language), style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SatuField(SatuStrings.get("docs_customer", language), oCust, { oCust = it }, modifier = Modifier.weight(1f))
                            SatuField(SatuStrings.get("notes_phone_field", language), oPhone, { oPhone = it }, keyboardType = KeyboardType.Phone, modifier = Modifier.weight(1f))
                        }
                        SatuField(SatuStrings.get("docs_item", language), oItem, { oItem = it })
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SatuField(SatuStrings.get("docs_qty", language), oQty, { oQty = it }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                            SatuField(SatuStrings.get("docs_price", language), oPrice, { oPrice = it }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                        }
                        SatuField(SatuStrings.get("jual_delivery_note", language), oNote, { oNote = it })
                        if ((oQty.isNotBlank() && orderQty == null) || (oPrice.isNotBlank() && orderPrice == null)) {
                            SatuText(SatuStrings.get("entry_invalid_values", language), style = MaterialTheme.typography.bodySmall.copy(color = cs.error))
                        }
                        SatuPrimaryButton(
                            SatuStrings.get("jual_save_order", language),
                            icon = Icons.Default.AddShoppingCart,
                            enabled = orderQty != null && orderPrice != null,
                            onClick = {
                                if (orderQty != null && orderPrice != null) {
                                    onAddOrder(oCust, oPhone, oItem, MoneyMath.toDouble(orderQty), MoneyMath.toDouble(orderPrice), oNote)
                                    oCust = ""; oPhone = ""; oItem = ""; oQty = "1"; oPrice = ""; oNote = ""
                                }
                            },
                            modifier = Modifier.testTag("add_order_button")
                        )
                    }
                }
                if (orders.isEmpty()) item { SatuCard { SatuText(SatuStrings.get("jual_empty_orders", language), style = MaterialTheme.typography.bodyMedium.copy(color = cs.onSurfaceVariant)) } }
                items(orders, key = { it.id }) { order ->
                    SatuCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                SatuText("#${order.id} · ${order.customerName}", style = MaterialTheme.typography.titleMedium)
                                if (order.deliveryNote.isNotBlank()) SatuText(order.deliveryNote, style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant))
                            }
                            StatusPill(
                                order.status.label(language),
                                containerColor = when (order.status) { OrderStatus.COMPLETED -> cs.primaryContainer; OrderStatus.CANCELLED -> DangerSoft; else -> GoldSoft },
                                contentColor = when (order.status) { OrderStatus.COMPLETED -> cs.primary; OrderStatus.CANCELLED -> DangerRed; else -> GoldText }
                            )
                        }
                        order.items.forEach { it -> SatuText("• ${it.description} (${it.qty.toInt()} × ${Formatters.money(it.unitPrice)})", style = MaterialTheme.typography.bodySmall) }
                        SatuText(Formatters.money(order.totalAmount), style = MaterialTheme.typography.titleLarge.copy(color = cs.primary, fontWeight = FontWeight.Bold))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(OrderStatus.entries) { st ->
                                FilterChip(
                                    selected = order.status == st,
                                    onClick = { if (order.status != st) pendingStatusChange = order to st },
                                    label = { SatuText(st.label(language)) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            SatuSecondaryButton(SatuStrings.get("notes_to_invoice", language), icon = Icons.Default.Receipt, onClick = { onConvertOrderToInvoice(order) }, modifier = Modifier.weight(1f).testTag("order_to_inv_${order.id}"))
                            IconButton(onClick = {
                                DocumentExporter.shareViaWhatsApp(context, "#${order.id} ${order.customerName} (${Formatters.money(order.totalAmount)}) — ${order.status.label(language)}", order.customerPhone)
                            }) { Icon(androidx.compose.material.icons.Icons.AutoMirrored.Filled.Chat, contentDescription = SatuStrings.get("action_whatsapp", language), tint = cs.primary) }
                            IconButton(onClick = { onDeleteOrder(order.id) }) { Icon(Icons.Default.DeleteOutline, contentDescription = SatuStrings.get("action_delete", language), tint = DangerRed) }
                        }
                    }
                }
            }
            1 -> {
                item {
                    SatuCard {
                        SatuText(SatuStrings.get("jual_new_customer", language), style = MaterialTheme.typography.titleMedium)
                        SatuField(SatuStrings.get("jual_name", language), cName, { cName = it })
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SatuField(SatuStrings.get("notes_phone_field", language), cPhone, { cPhone = it }, keyboardType = KeyboardType.Phone, modifier = Modifier.weight(1f))
                            SatuField(SatuStrings.get("jual_repeat_remind", language), cRemind, { cRemind = it }, modifier = Modifier.weight(1f))
                        }
                        SatuField(SatuStrings.get("jual_address", language), cAddr, { cAddr = it })
                        SatuPrimaryButton(
                            SatuStrings.get("jual_save_customer", language),
                            icon = Icons.Default.PersonAdd,
                            onClick = { onAddCustomer(cName, cPhone, cAddr, cRemind); cName = ""; cPhone = ""; cAddr = ""; cRemind = "" },
                            modifier = Modifier.testTag("add_customer_button")
                        )
                    }
                }
                items(customers, key = { it.id }) { cust ->
                    val historyCount = orders.count { it.customerName.equals(cust.name, true) }
                    SatuCard {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                SatuText(cust.name, style = MaterialTheme.typography.titleMedium)
                                if (cust.phone.isNotBlank()) SatuText(cust.phone, style = MaterialTheme.typography.bodySmall)
                                if (cust.address.isNotBlank()) SatuText(cust.address, style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant))
                                if (cust.repeatReminder.isNotBlank()) SatuText(cust.repeatReminder, style = MaterialTheme.typography.labelSmall.copy(color = GoldAccent))
                                SatuText("${SatuStrings.get("jual_order_history", language)}: $historyCount", style = MaterialTheme.typography.labelSmall.copy(color = cs.primary))
                            }
                            if (cust.phone.isNotBlank()) {
                                IconButton(onClick = { DocumentExporter.shareViaWhatsApp(context, "Hi ${cust.name}!", cust.phone) }) {
                                    Icon(androidx.compose.material.icons.Icons.AutoMirrored.Filled.Chat, contentDescription = SatuStrings.get("action_whatsapp", language), tint = cs.primary)
                                }
                            }
                            IconButton(onClick = { onDeleteCustomer(cust.id) }) { Icon(Icons.Default.DeleteOutline, contentDescription = SatuStrings.get("action_delete", language), tint = DangerRed) }
                        }
                    }
                }
            }
            2 -> {
                item {
                    SatuCard {
                        SatuText(SatuStrings.get("jual_new_product", language), style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SatuField(SatuStrings.get("jual_product_name", language), pName, { pName = it }, modifier = Modifier.weight(1f))
                            SatuField(SatuStrings.get("jual_variant", language), pVariant, { pVariant = it }, modifier = Modifier.weight(0.8f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SatuField(SatuStrings.get("docs_price", language), pPrice, { pPrice = it }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                            SatuField(SatuStrings.get("jual_cost", language), pCost, { pCost = it }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                            SatuField(SatuStrings.get("jual_stock", language), pStock, { pStock = it }, keyboardType = KeyboardType.Number, modifier = Modifier.weight(0.7f))
                        }
                        if ((pPrice.isNotBlank() && productPrice == null) || (pCost.isNotBlank() && productCost == null) || (pStock.isNotBlank() && productStock == null)) {
                            SatuText(SatuStrings.get("entry_invalid_values", language), style = MaterialTheme.typography.bodySmall.copy(color = cs.error))
                        }
                        SatuPrimaryButton(
                            SatuStrings.get("jual_save_product", language),
                            icon = Icons.Default.AddBox,
                            enabled = pName.isNotBlank() && productPrice != null && productCost != null && productStock != null,
                            onClick = {
                                if (pName.isNotBlank() && productPrice != null && productCost != null && productStock != null) {
                                    onAddProduct(pName, pVariant, MoneyMath.toDouble(productPrice), MoneyMath.toDouble(productCost), productStock)
                                    pName = ""; pVariant = ""; pPrice = ""; pCost = ""; pStock = "10"
                                }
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
                                    SatuText(prod.name, style = MaterialTheme.typography.titleMedium)
                                    if (prod.isLowStock) StatusPill(SatuStrings.get("jual_low_stock", language), DangerSoft, DangerRed)
                                }
                                if (prod.variant.isNotBlank()) SatuText(prod.variant, style = MaterialTheme.typography.bodySmall)
                                SatuText("${Formatters.money(prod.unitPrice)} · ${SatuStrings.get("jual_cost", language)} ${Formatters.money(prod.unitCost)}", style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onAdjustStock(prod.id, -1) }, modifier = Modifier.testTag("stock_minus_${prod.id}")) { Icon(Icons.Default.RemoveCircleOutline, contentDescription = "-") }
                                SatuText("${prod.stockQty}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                IconButton(onClick = { onAdjustStock(prod.id, 1) }, modifier = Modifier.testTag("stock_plus_${prod.id}")) { Icon(Icons.Default.AddCircleOutline, contentDescription = "+") }
                                IconButton(onClick = { onDeleteProduct(prod.id) }) { Icon(Icons.Default.DeleteOutline, contentDescription = SatuStrings.get("action_delete", language), tint = DangerRed) }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
