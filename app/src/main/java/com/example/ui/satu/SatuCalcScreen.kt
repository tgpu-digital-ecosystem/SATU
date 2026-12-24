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

    var expCategory by remember { mutableStateOf("") }
    var expDesc by remember { mutableStateOf("") }
    var expAmount by remember { mutableStateOf("") }
    val totalExpenses = remember(expenses) { expenses.sumOf { it.amount } }
    val parsedExpense = MoneyMath.positiveAmount(expAmount)

    LazyColumn(
        modifier = modifier.fillMaxSize().background(cs.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenTitle(
                title = SatuStrings.get("nav_calc", language),
                subtitle = SatuStrings.get("calc_subtitle", language)
            )
        }

        item {
            SatuCard {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    SatuField(SatuStrings.get("calc_ingredient", language), calc.ingredientText, { v -> onUpdateCalc { it.copy(ingredientText = v) } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f).testTag("calc_ingredient_input"))
                    SatuField(SatuStrings.get("calc_packaging", language), calc.packagingText, { v -> onUpdateCalc { it.copy(packagingText = v) } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f).testTag("calc_packaging_input"))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    SatuField(SatuStrings.get("calc_price", language), calc.priceText, { v -> onUpdateCalc { it.copy(priceText = v) } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f).testTag("calc_price_input"))
                    SatuField(SatuStrings.get("calc_qty", language), calc.qtyText, { v -> onUpdateCalc { it.copy(qtyText = v) } }, keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f).testTag("calc_qty_input"))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    SatuField(SatuStrings.get("calc_delivery", language), calc.deliveryText, { v -> onUpdateCalc { it.copy(deliveryText = v) } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                    SatuField(SatuStrings.get("calc_extra", language), calc.extraText, { v -> onUpdateCalc { it.copy(extraText = v) } }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                }
                SatuField(SatuStrings.get("calc_discount", language), calc.discountText, { v -> onUpdateCalc { it.copy(discountText = v) } }, keyboardType = KeyboardType.Decimal)
            }
        }

        item {
            val isProfit = b.netProfitEstimate.toDouble() >= 0.0
            SatuCard(containerColor = if (isProfit) cs.primaryContainer else cs.errorContainer) {
                CalcResultRow(SatuStrings.get("calc_net_rev", language), Formatters.money(b.netRevenue.toDouble()))
                CalcResultRow(SatuStrings.get("calc_total_cost", language), Formatters.money(b.totalDirectCost.toDouble()))
                CalcResultRow(SatuStrings.get("calc_gross_profit", language), Formatters.money(b.grossProfit.toDouble()))
                HorizontalDivider(color = cs.outline)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    SatuText(SatuStrings.get("calc_net_profit", language), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                    SatuText(Formatters.money(b.netProfitEstimate.toDouble()), style = MaterialTheme.typography.headlineSmall.copy(color = if (isProfit) cs.primary else DangerRed, fontWeight = FontWeight.Bold))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill("${SatuStrings.get("calc_margin", language)}: ${b.grossMarginPercent}%")
                    StatusPill("${SatuStrings.get("calc_markup", language)}: ${b.markupPercent}%", GoldSoft, GoldText)
                    if (b.breakEvenUnits > 0) StatusPill("${SatuStrings.get("calc_bep", language)}: ${b.breakEvenUnits}")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    SatuPrimaryButton(SatuStrings.get("calc_create_inv", language), icon = Icons.Default.Receipt, onClick = { onCreateDoc(DocumentType.INVOICE) }, enabled = b.isValid && b.quantity >= java.math.BigDecimal.ONE, modifier = Modifier.weight(1f).testTag("calc_create_invoice_button"))
                    SatuSecondaryButton(SatuStrings.get("calc_create_qtn", language), containerColor = cs.surface, contentColor = cs.primary, onClick = { onCreateDoc(DocumentType.QUOTATION) }, enabled = b.isValid && b.quantity >= java.math.BigDecimal.ONE, modifier = Modifier.weight(1f).testTag("calc_create_qtn_button"))
                }
            }
        }

        item {
            SatuCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = GoldAccent)
                    SatuText(SatuStrings.get("calc_coach_title", language), style = MaterialTheme.typography.titleMedium)
                }
                SatuText(coach.explanation(language), style = MaterialTheme.typography.bodyMedium)
                SatuText(coach.caution(language), style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant))
            }
        }

        item {
            SatuCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    SatuText(SatuStrings.get("calc_expense_title", language), style = MaterialTheme.typography.titleMedium)
                    StatusPill(Formatters.money(totalExpenses), DangerSoft, DangerRed)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SatuField(SatuStrings.get("calc_expense_cat", language), expCategory, { expCategory = it }, modifier = Modifier.weight(1f))
                    SatuField("RM", expAmount, { expAmount = it }, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(0.8f))
                }
                SatuField(SatuStrings.get("calc_expense_desc", language), expDesc, { expDesc = it })
                if (expAmount.isNotBlank() && parsedExpense == null) {
                    SatuText(SatuStrings.get("entry_invalid_values", language), style = MaterialTheme.typography.bodySmall.copy(color = cs.error))
                }
                SatuPrimaryButton(
                    text = SatuStrings.get("calc_expense_add", language),
                    icon = Icons.Default.Add,
                    enabled = parsedExpense != null,
                    onClick = {
                        parsedExpense?.let {
                            onAddExpense(expCategory, expDesc, MoneyMath.toDouble(it))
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
                        SatuText(exp.description.ifBlank { exp.category }, style = MaterialTheme.typography.titleMedium)
                        SatuText("${exp.category} · ${exp.dateLabel}", style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant))
                    }
                    SatuText(Formatters.money(exp.amount), style = MaterialTheme.typography.titleMedium.copy(color = DangerRed, fontWeight = FontWeight.Bold))
                    IconButton(onClick = { onDeleteExpense(exp.id) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = SatuStrings.get("action_delete", language), tint = DangerRed)
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun CalcResultRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        SatuText(label, style = MaterialTheme.typography.bodyMedium)
        SatuText(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
    }
}
