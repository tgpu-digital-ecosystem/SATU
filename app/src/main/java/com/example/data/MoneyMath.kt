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

    fun bd(value: String?): BigDecimal {
        val cleaned = value?.trim()?.replace(",", "") ?: return BigDecimal.ZERO
        if (cleaned.isEmpty()) return BigDecimal.ZERO
        return cleaned.toBigDecimalOrNull()?.setScale(TWO_DP, RoundingMode.HALF_UP) ?: BigDecimal.ZERO
    }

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
        val breakEven = if (contribution > BigDecimal.ZERO && fixedTotal > BigDecimal.ZERO) {
            fixedTotal.divide(contribution, 0, RoundingMode.CEILING).toInt()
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

    fun calculateDocumentTotal(
        items: List<InvoiceLineItem>,
        discount: BigDecimal,
        delivery: BigDecimal
    ): BigDecimal {
        val subtotal = items.fold(BigDecimal.ZERO) { acc, item ->
            val q = bd(item.qty.coerceAtLeast(0.0))
            val p = bd(item.unitPrice.coerceAtLeast(0.0))
            acc + (q * p)
        }
        val total = subtotal - discount.max(BigDecimal.ZERO) + delivery.max(BigDecimal.ZERO)
        return round2(total.max(BigDecimal.ZERO))
    }

    fun balanceDue(total: BigDecimal, paidAmount: BigDecimal): BigDecimal =
        round2((total - paidAmount.max(BigDecimal.ZERO)).max(BigDecimal.ZERO))

    fun applyDiscountPercent(subtotal: BigDecimal, percent: BigDecimal): BigDecimal {
        val clamped = percent.max(BigDecimal.ZERO).min(HUNDRED)
        return round2(subtotal.multiply(clamped).divide(HUNDRED, 2, RoundingMode.HALF_UP))
    }
}
