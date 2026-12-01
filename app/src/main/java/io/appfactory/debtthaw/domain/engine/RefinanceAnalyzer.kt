package io.appfactory.debtthaw.domain.engine

import io.appfactory.debtthaw.domain.model.RefinanceAnalysis
import io.appfactory.debtthaw.domain.model.RefinanceInput
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.ceil

/**
 * Pure-Kotlin BigDecimal Refinance & Balance-Transfer Breakeven Analyzer.
 */
object RefinanceAnalyzer {
    private val BASIS_DIVISOR = BigDecimal(120_000)
    private val MC = MathContext.DECIMAL128

    fun analyze(input: RefinanceInput): RefinanceAnalysis {
        val balance = input.currentBalanceCents.coerceAtLeast(0L)
        val currentMonths = input.remainingMonths.coerceAtLeast(1)
        val newMonths = input.newTermMonths.coerceAtLeast(1)
        val closingCosts = input.closingCostsCents.coerceAtLeast(0L)

        val currentMonthly = calculateMonthlyPaymentCents(balance, input.currentAprBasisPoints, currentMonths)
        val newMonthly = calculateMonthlyPaymentCents(balance, input.newAprBasisPoints, newMonths)
        val monthlySavings = currentMonthly - newMonthly

        val currentTotalPaid = currentMonthly * currentMonths.toLong()
        val newTotalPaid = newMonthly * newMonths.toLong()
        val currentInterest = (currentTotalPaid - balance).coerceAtLeast(0L)
        val newInterest = (newTotalPaid - balance).coerceAtLeast(0L)

        val lifetimeNetSavings = (currentInterest - newInterest) - closingCosts
        val breakevenMonths =
            when {
                closingCosts == 0L && monthlySavings > 0L -> 0
                monthlySavings <= 0L -> null
                else -> ceil(closingCosts.toDouble() / monthlySavings.toDouble()).toInt()
            }

        val worthwhile = lifetimeNetSavings > 0L && (breakevenMonths == null || breakevenMonths < newMonths)

        return RefinanceAnalysis(
            currentMonthlyPaymentCents = currentMonthly,
            newMonthlyPaymentCents = newMonthly,
            monthlySavingsCents = monthlySavings,
            closingCostsCents = closingCosts,
            breakevenMonths = breakevenMonths,
            currentRemainingInterestCents = currentInterest,
            newTotalInterestCents = newInterest,
            lifetimeNetSavingsCents = lifetimeNetSavings,
            isWorthwhile = worthwhile,
        )
    }

    fun calculateMonthlyPaymentCents(
        principalCents: Long,
        aprBasisPoints: Int,
        termMonths: Int,
    ): Long {
        if (principalCents <= 0L || termMonths <= 0) return 0L
        if (aprBasisPoints <= 0) {
            return BigDecimal(principalCents)
                .divide(BigDecimal(termMonths), 0, RoundingMode.HALF_EVEN)
                .longValueExact()
        }
        val principal = BigDecimal(principalCents)
        val r = BigDecimal(aprBasisPoints).divide(BASIS_DIVISOR, MC)
        val onePlusR = BigDecimal.ONE.add(r, MC)
        val factor = onePlusR.pow(termMonths, MC)
        val numerator = principal.multiply(r, MC).multiply(factor, MC)
        val denominator = factor.subtract(BigDecimal.ONE, MC)
        if (denominator.compareTo(BigDecimal.ZERO) == 0) return 0L
        return numerator.divide(denominator, 0, RoundingMode.HALF_EVEN).longValueExact()
    }
}
