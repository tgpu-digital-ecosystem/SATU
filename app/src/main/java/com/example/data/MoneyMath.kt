package com.example.data

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Deterministic, decimal-safe monetary calculator for SATU 2.0.
 * All business arithmetic uses BigDecimal (HALF_UP) so AI never performs final math.
 */
object MoneyMath {
    private val TWO_DP = 2
    private val HUNDRED = BigDecimal("100")

    /** Parses MYR input without silently interpreting malformed text as a different amount. */
    fun parseAmount(value: String?): BigDecimal? {
        val text = value?.trim()?.map { ch ->
            when (ch) {
                '٫' -> '.'
                '٬' -> ','
                else -> ch.digitToIntOrNull()?.digitToChar() ?: ch
            }
        }?.joinToString("") ?: return null
        if (text.length !in 1..32) return null
        if (!Regex("[+-]?(?:[0-9]{1,3}(?:,[0-9]{3})+|[0-9]+)(?:\\.[0-9]+)?").matches(text)) return null
        return text.replace(",", "").toBigDecimalOrNull()?.setScale(TWO_DP, RoundingMode.HALF_UP)
    }

    /** Strict input for persisted values; malformed, negative, and blank are not zero. */
    fun nonNegativeAmount(value: String?): BigDecimal? =
        parseAmount(value)?.takeIf { it >= BigDecimal.ZERO && value?.trim()?.startsWith("-") == false }

    fun positiveAmount(value: String?): BigDecimal? =
        nonNegativeAmount(value)?.takeIf { it > BigDecimal.ZERO }

    fun orderQuantity(value: String?): BigDecimal? =
        nonNegativeAmount(value)?.takeIf { it >= BigDecimal.ONE }

    /** Inventory counts must be whole, nonnegative integers, including native-script digits. */
    fun stockQuantity(value: String?): Int? {
        val normalized = value?.trim()?.map { it.digitToIntOrNull()?.digitToChar() ?: it }?.joinToString("") ?: return null
        if (!Regex("[0-9]+").matches(normalized)) return null
        return normalized.toIntOrNull()
    }

    fun bd(value: String?): BigDecimal = parseAmount(value) ?: BigDecimal.ZERO

    fun bd(value: Double): BigDecimal {
        if (!value.isFinite()) return BigDecimal.ZERO
        return BigDecimal.valueOf(value).setScale(TWO_DP, RoundingMode.HALF_UP)
    }

    fun round2(value: BigDecimal): BigDecimal = value.setScale(TWO_DP, RoundingMode.HALF_UP)

    fun toDouble(value: BigDecimal): Double = round2(value).toDouble()

    data class CostBreakdown(
        val ingredientPerUnit: BigDecimal,
        val packagingPerUnit: BigDecimal,
        val deliveryPerOrder: BigDecimal,
        val extraFixedCost: BigDecimal,
        val sellingPricePerUnit: BigDecimal,
        val quantity: BigDecimal,
        val discountAmount: BigDecimal,
        val directCostPerUnit: BigDecimal,
        val totalDirectCost: BigDecimal,
        val grossRevenue: BigDecimal,
        val netRevenue: BigDecimal,
        val grossProfit: BigDecimal,
        val netProfitEstimate: BigDecimal,
        val grossMarginPercent: BigDecimal,
        val markupPercent: BigDecimal,
        val breakEvenUnits: Int,
        val unitContribution: BigDecimal,
        val isValid: Boolean
    )

    fun calculate(
        ingredientPerUnit: BigDecimal,
        packagingPerUnit: BigDecimal,
        deliveryPerOrder: BigDecimal,
        extraFixedCost: BigDecimal,
        sellingPricePerUnit: BigDecimal,
        quantity: BigDecimal,
        discountAmount: BigDecimal = BigDecimal.ZERO
    ): CostBreakdown {
        val negCheck = listOf(ingredientPerUnit, packagingPerUnit, deliveryPerOrder, extraFixedCost, sellingPricePerUnit, quantity, discountAmount)
        if (negCheck.any { it < BigDecimal.ZERO } || quantity <= BigDecimal.ZERO) {
            return CostBreakdown(
                ingredientPerUnit, packagingPerUnit, deliveryPerOrder, extraFixedCost,
                sellingPricePerUnit, quantity, discountAmount,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                0, BigDecimal.ZERO, false
            )
        }

        val directPerUnit = round2(ingredientPerUnit + packagingPerUnit)
        val grossRev = round2(sellingPricePerUnit * quantity)
        val safeDiscount = discountAmount.min(grossRev)
        val netRev = round2((grossRev - safeDiscount).max(BigDecimal.ZERO))
        val variableTotal = round2(directPerUnit * quantity)
        val totalCostWithFixed = round2(variableTotal + deliveryPerOrder + extraFixedCost)
        val grossProfit = round2(netRev - variableTotal)
        val netProfit = round2(netRev - totalCostWithFixed)

        val grossMarginPct = if (netRev > BigDecimal.ZERO) {
            grossProfit.multiply(HUNDRED).divide(netRev, 1, RoundingMode.HALF_UP)
        } else BigDecimal.ZERO

        val markupPct = if (variableTotal > BigDecimal.ZERO) {
            grossProfit.multiply(HUNDRED).divide(variableTotal, 1, RoundingMode.HALF_UP)
        } else BigDecimal.ZERO

        val effectivePrice = if (quantity > BigDecimal.ZERO) {
            netRev.divide(quantity, 4, RoundingMode.HALF_UP)
        } else sellingPricePerUnit
        val contribution = round2(effectivePrice - directPerUnit)
        val fixedTotal = deliveryPerOrder + extraFixedCost
        // A fixed order discount is a fixed deduction; do not incorrectly spread it into
        // a rounded per-unit contribution when solving the break-even unit equation.
        val undiscountedContribution = sellingPricePerUnit - directPerUnit
        val fixedAndDiscount = fixedTotal + discountAmount
        val breakEven = if (undiscountedContribution > BigDecimal.ZERO && fixedAndDiscount > BigDecimal.ZERO) {
            fixedAndDiscount.divide(undiscountedContribution, 0, RoundingMode.CEILING)
                .min(BigDecimal(Int.MAX_VALUE)).toInt()
        } else 0

        return CostBreakdown(
            ingredientPerUnit = round2(ingredientPerUnit),
            packagingPerUnit = round2(packagingPerUnit),
            deliveryPerOrder = round2(deliveryPerOrder),
            extraFixedCost = round2(extraFixedCost),
            sellingPricePerUnit = round2(sellingPricePerUnit),
            quantity = quantity,
            discountAmount = round2(safeDiscount),
            directCostPerUnit = directPerUnit,
            totalDirectCost = totalCostWithFixed,
            grossRevenue = grossRev,
            netRevenue = netRev,
            grossProfit = grossProfit,
            netProfitEstimate = netProfit,
            grossMarginPercent = grossMarginPct,
            markupPercent = markupPct,
            breakEvenUnits = breakEven,
            unitContribution = contribution,
            isValid = true
        )
    }

    fun lineTotal(qty: Double, unitPrice: Double): BigDecimal =
        round2(bd(qty.coerceAtLeast(0.0)) * bd(unitPrice.coerceAtLeast(0.0)))

    fun documentSubtotal(items: List<InvoiceLineItem>): BigDecimal =
        round2(items.fold(BigDecimal.ZERO) { acc, item -> acc + lineTotal(item.qty, item.unitPrice) })

    fun documentDiscount(items: List<InvoiceLineItem>, discount: BigDecimal): BigDecimal =
        round2(discount.max(BigDecimal.ZERO).min(documentSubtotal(items)))

    fun calculateDocumentTotal(
        items: List<InvoiceLineItem>,
        discount: BigDecimal,
        delivery: BigDecimal
    ): BigDecimal = round2(
        documentSubtotal(items) - documentDiscount(items, discount) + delivery.max(BigDecimal.ZERO)
    )

    fun balanceDue(total: BigDecimal, paidAmount: BigDecimal): BigDecimal =
        round2((total - paidAmount.max(BigDecimal.ZERO)).max(BigDecimal.ZERO))

    fun applyDiscountPercent(subtotal: BigDecimal, percent: BigDecimal): BigDecimal {
        val clamped = percent.max(BigDecimal.ZERO).min(HUNDRED)
        return round2(subtotal.multiply(clamped).divide(HUNDRED, 2, RoundingMode.HALF_UP))
    }
}
