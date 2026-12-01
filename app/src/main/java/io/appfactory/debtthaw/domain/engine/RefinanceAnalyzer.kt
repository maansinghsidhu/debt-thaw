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
    private val basisDivisor = BigDecimal(120_000)
    private val mathContext = MathContext.DECIMAL128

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
    ): Long =
        when {
            principalCents <= 0L || termMonths <= 0 -> 0L
            aprBasisPoints <= 0 ->
                BigDecimal(principalCents)
                    .divide(BigDecimal(termMonths), 0, RoundingMode.HALF_EVEN)
                    .longValueExact()
            else -> {
                val principal = BigDecimal(principalCents)
                val r = BigDecimal(aprBasisPoints).divide(basisDivisor, mathContext)
                val factor = BigDecimal.ONE.add(r, mathContext).pow(termMonths, mathContext)
                val denominator = factor.subtract(BigDecimal.ONE, mathContext)
                if (denominator.compareTo(BigDecimal.ZERO) == 0) {
                    0L
                } else {
                    principal
                        .multiply(r, mathContext)
                        .multiply(factor, mathContext)
                        .divide(denominator, 0, RoundingMode.HALF_EVEN)
                        .longValueExact()
                }
            }
        }
}
