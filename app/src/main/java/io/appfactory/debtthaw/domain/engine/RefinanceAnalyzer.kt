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
        val balance = input.currentBalanceCents.coerceIn(0L, AmortizationEngine.MAX_BALANCE_CENTS)
        val currentApr = input.currentAprBasisPoints.coerceIn(0, AmortizationEngine.MAX_APR_BASIS_POINTS)
        val newApr = input.newAprBasisPoints.coerceIn(0, AmortizationEngine.MAX_APR_BASIS_POINTS)
        val currentMonths = input.remainingMonths.coerceIn(1, AmortizationEngine.MAX_MONTHS)
        val newMonths = input.newTermMonths.coerceIn(1, AmortizationEngine.MAX_MONTHS)
        val closingCosts = input.closingCostsCents.coerceIn(0L, AmortizationEngine.MAX_BALANCE_CENTS)

        val currentMonthly = calculateMonthlyPaymentCents(balance, currentApr, currentMonths)
        val newMonthly = calculateMonthlyPaymentCents(balance, newApr, newMonths)
        val monthlySavings = AmortizationEngine.safeSubtract(currentMonthly, newMonthly)

        val currentTotalPaid = currentMonthly * currentMonths.toLong()
        val newTotalPaid = newMonthly * newMonths.toLong()
        val currentInterest = AmortizationEngine.safeSubtract(currentTotalPaid, balance).coerceAtLeast(0L)
        val newInterest = AmortizationEngine.safeSubtract(newTotalPaid, balance).coerceAtLeast(0L)

        val lifetimeNetSavings =
            AmortizationEngine.safeSubtract(
                AmortizationEngine.safeSubtract(currentInterest, newInterest),
                closingCosts,
            )
        val breakevenMonths =
            when {
                closingCosts == 0L && monthlySavings > 0L -> 0
                monthlySavings <= 0L -> null
                else ->
                    ceil(closingCosts.toDouble() / monthlySavings.toDouble())
                        .coerceAtMost(Int.MAX_VALUE.toDouble())
                        .toInt()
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

    fun calculateMonthlyPaymentCents(principalCents: Long, aprBasisPoints: Int, termMonths: Int): Long {
        val safePrincipal = principalCents.coerceIn(0L, AmortizationEngine.MAX_BALANCE_CENTS)
        val safeApr = aprBasisPoints.coerceIn(0, AmortizationEngine.MAX_APR_BASIS_POINTS)
        val safeTerm = termMonths.coerceAtMost(AmortizationEngine.MAX_MONTHS)
        return when {
            safePrincipal <= 0L || safeTerm <= 0 -> 0L
            safeApr <= 0 ->
                BigDecimal(safePrincipal)
                    .divide(BigDecimal(safeTerm), 0, RoundingMode.HALF_EVEN)
                    .longValueExact()
            else -> {
                val principal = BigDecimal(safePrincipal)
                val r = BigDecimal(safeApr).divide(basisDivisor, mathContext)
                val factor = BigDecimal.ONE.add(r, mathContext).pow(safeTerm, mathContext)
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
}
