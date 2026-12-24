package com.example.ui.satu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.CalculatorState
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.Formatters

@Composable
fun SatuCalcScreen(
    language: AppLanguage,
    calc: CalculatorState,
    expenses: List<ExpenseRecord>,
    onUpdateCalc: ((CalculatorState) -> CalculatorState) -> Unit,
    onCreateDoc: (DocumentType) -> Unit,
    onAddExpense: (String, String, Double) -> Unit,
    onDeleteExpense: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val b = calc.breakdown
    val coach = calc.coach

    var expCategory by remember { mutableStateOf("Bahan") }
    var expDesc by remember { mutableStateOf("") }
    var expAmount by remember { mutableStateOf("") }

    val totalExpenses = remember(expenses) { expenses.sumOf { it.amount } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenTitle(
                title = when (language) { AppLanguage.MS -> "Kira"; AppLanguage.EN -> "Calculate"; AppLanguage.AR -> "الحاسبة" },
                subtitle = when (language) {
                    AppLanguage.MS -> "Kiraan BigDecimal tepat: modal, bungkusan, penghantaran, margin vs markup & titik pulang modal."
                    AppLanguage.EN -> "Decimal-safe BigDecimal costing: ingredients, packaging, delivery, margin vs markup & break-even."
                    AppLanguage.AR -> "حساب دقيق للتكلفة والربح والهامش ونقطة التعادل."
                }
            )
        }

        // Inputs Card
        item {
            SatuCard {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    SatuField(
                        label = when (language) { AppLanguage.MS -> "Bahan / unit (RM)"; AppLanguage.EN -> "Ingredient / unit"; AppLanguage.AR -> "المواد / وحدة" },
                        value = calc.ingredientText,
                        onValueChange = { v -> onUpdateCalc { it.copy(ingredientText = v) } },
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f).testTag("calc_ingredient_input")
                    )
                    SatuField(
                        label = when (language) { AppLanguage.MS -> "Bungkusan / unit"; AppLanguage.EN -> "Packaging / unit"; AppLanguage.AR -> "التغليف / وحدة" },
                        value = calc.packagingText,
                        onValueChange = { v -> onUpdateCalc { it.copy(packagingText = v) } },
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f).testTag("calc_packaging_input")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    SatuField(
                        label = when (language) { AppLanguage.MS -> "Harga jual / unit"; AppLanguage.EN -> "Selling price / unit"; AppLanguage.AR -> "سعر البيع" },
                        value = calc.priceText,
                        onValueChange = { v -> onUpdateCalc { it.copy(priceText = v) } },
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f).testTag("calc_price_input")
                    )
                    SatuField(
                        label = when (language) { AppLanguage.MS -> "Kuantiti"; AppLanguage.EN -> "Quantity"; AppLanguage.AR -> "الكمية" },
                        value = calc.qtyText,
                        onValueChange = { v -> onUpdateCalc { it.copy(qtyText = v) } },
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f).testTag("calc_qty_input")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    SatuField(
                        label = when (language) { AppLanguage.MS -> "Penghantaran (RM)"; AppLanguage.EN -> "Delivery (RM)"; AppLanguage.AR -> "التوصيل" },
                        value = calc.deliveryText,
                        onValueChange = { v -> onUpdateCalc { it.copy(deliveryText = v) } },
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f)
                    )
                    SatuField(
                        label = when (language) { AppLanguage.MS -> "Kos tetap lain"; AppLanguage.EN -> "Extra fixed cost"; AppLanguage.AR -> "تكاليف أخرى" },
                        value = calc.extraText,
                        onValueChange = { v -> onUpdateCalc { it.copy(extraText = v) } },
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f)
                    )
                }
                SatuField(
                    label = when (language) { AppLanguage.MS -> "Diskaun keseluruhan (RM)"; AppLanguage.EN -> "Total discount (RM)"; AppLanguage.AR -> "الخصم" },
                    value = calc.discountText,
                    onValueChange = { v -> onUpdateCalc { it.copy(discountText = v) } },
                    keyboardType = KeyboardType.Decimal
                )
            }
        }

        // Breakdown Results Card
        item {
            val isProfit = b.netProfitEstimate.toDouble() >= 0.0
            SatuCard(containerColor = if (isProfit) cs.primaryContainer else cs.errorContainer) {
                ResultRow(
                    when (language) { AppLanguage.MS -> "Jualan bersih"; AppLanguage.EN -> "Net revenue"; AppLanguage.AR -> "صافي المبيعات" },
                    Formatters.money(b.netRevenue.toDouble())
                )
                ResultRow(
                    when (language) { AppLanguage.MS -> "Jumlah kos (termasuk tetap)"; AppLanguage.EN -> "Total cost (incl. fixed)"; AppLanguage.AR -> "إجمالي التكلفة" },
                    Formatters.money(b.totalDirectCost.toDouble())
                )
                ResultRow(
                    when (language) { AppLanguage.MS -> "Untung kasar (sebelum kos tetap)"; AppLanguage.EN -> "Gross profit"; AppLanguage.AR -> "إجمالي الربح" },
                    Formatters.money(b.grossProfit.toDouble())
                )
                HorizontalDivider(color = cs.outline)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        when (language) { AppLanguage.MS -> "Anggaran untung bersih"; AppLanguage.EN -> "Net profit estimate"; AppLanguage.AR -> "صافي الربح التقديري" },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        Formatters.money(b.netProfitEstimate.toDouble()),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = if (isProfit) cs.primary else DangerRed,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatusPill(text = "Margin: ${b.grossMarginPercent}%")
                    StatusPill(text = "Markup: ${b.markupPercent}%", containerColor = GoldAccent.copy(alpha = 0.2f), contentColor = GoldText)
                    if (b.breakEvenUnits > 0) {
                        StatusPill(text = "BEP: ${b.breakEvenUnits} unit")
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    SatuPrimaryButton(
                        text = when (language) { AppLanguage.MS -> "Buat Invoice"; AppLanguage.EN -> "Create Invoice"; AppLanguage.AR -> "إنشاء فاتورة" },
                        icon = Icons.Default.Receipt,
                        onClick = { onCreateDoc(DocumentType.INVOICE) },
                        modifier = Modifier.weight(1f).testTag("calc_create_invoice_button")
                    )
                    SatuSecondaryButton(
                        text = when (language) { AppLanguage.MS -> "Sebut Harga"; AppLanguage.EN -> "Quotation"; AppLanguage.AR -> "عرض سعر" },
                        containerColor = cs.surface,
                        contentColor = cs.primary,
                        onClick = { onCreateDoc(DocumentType.QUOTATION) },
                        modifier = Modifier.weight(1f).testTag("calc_create_qtn_button")
                    )
                }
            }
        }

        // Deterministic Business Coach
        item {
            SatuCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = GoldAccent)
                    Text(
                        when (language) { AppLanguage.MS -> "Panduan Kira Pintar"; AppLanguage.EN -> "Smart Cost Coach"; AppLanguage.AR -> "مرشد التكلفة" },
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Text(
                    when (language) { AppLanguage.MS -> coach.explanationMs; AppLanguage.EN -> coach.explanationEn; AppLanguage.AR -> coach.explanationAr },
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    when (language) { AppLanguage.MS -> coach.cautionMs; AppLanguage.EN -> coach.cautionEn; AppLanguage.AR -> coach.cautionAr },
                    style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant)
                )
            }
        }

        // Expense Ledger & Simple Cash-Flow
        item {
            SatuCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        when (language) { AppLanguage.MS -> "Lejar Perbelanjaan"; AppLanguage.EN -> "Expense Ledger"; AppLanguage.AR -> "سجل المصروفات" },
                        style = MaterialTheme.typography.titleMedium
                    )
                    StatusPill(text = Formatters.money(totalExpenses), containerColor = DangerSoft, contentColor = DangerRed)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SatuField(label = "Kategori", value = expCategory, onValueChange = { expCategory = it }, modifier = Modifier.weight(1f))
                    SatuField(label = "RM", value = expAmount, onValueChange = { expAmount = it }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(0.8f))
                }
                SatuField(label = "Penerangan", value = expDesc, onValueChange = { expDesc = it })
                SatuPrimaryButton(
                    text = when (language) { AppLanguage.MS -> "Tambah Perbelanjaan"; AppLanguage.EN -> "Add Expense"; AppLanguage.AR -> "إضافة مصروف" },
                    icon = Icons.Default.Add,
                    onClick = {
                        val amt = MoneyMath.toDouble(MoneyMath.bd(expAmount))
                        if (amt > 0.0) {
                            onAddExpense(expCategory, expDesc, amt)
                            expDesc = ""; expAmount = ""
                        }
                    },
                    modifier = Modifier.testTag("add_expense_button")
                )
            }
        }

        items(expenses, key = { it.id }) { exp ->
            SatuCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(exp.description.ifBlank { exp.category }, style = MaterialTheme.typography.titleMedium)
                        Text("${exp.category} · ${exp.dateLabel}", style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant))
                    }
                    Text(Formatters.money(exp.amount), style = MaterialTheme.typography.titleMedium.copy(color = DangerRed, fontWeight = FontWeight.Bold))
                    IconButton(onClick = { onDeleteExpense(exp.id) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete expense", tint = DangerRed)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
    }
}
