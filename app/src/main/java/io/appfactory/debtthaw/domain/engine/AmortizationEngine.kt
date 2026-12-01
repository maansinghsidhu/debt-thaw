package io.appfactory.debtthaw.domain.engine

import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.MonthlyAmortizationRow
import io.appfactory.debtthaw.domain.model.PayoffSchedule
import io.appfactory.debtthaw.domain.model.PayoffStrategy
import io.appfactory.debtthaw.domain.model.SimulationConfig
import io.appfactory.debtthaw.domain.model.StrategyComparison
import io.appfactory.debtthaw.domain.model.WindfallEvent
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * Pure-Kotlin BigDecimal multi-debt amortization engine.
 * Computes exact penny-accurate monthly compounding, Snowball/Avalanche/Custom rollover,
 * recurring extra monthly payments, dated lump-sum windfalls, and bi-weekly acceleration.
 */
object AmortizationEngine {
    const val MAX_MONTHS: Int = 600
    private val BASIS_DIVISOR = BigDecimal(120_000)
    private val TWELVE = BigDecimal(12)
    private val MATH_CONTEXT = MathContext.DECIMAL128

    private data class MutableDebtState(
        val item: DebtItem,
        var balanceCents: Long,
        var paidOff: Boolean = false,
    )

    fun compareStrategies(
        debts: List<DebtItem>,
        config: SimulationConfig,
    ): StrategyComparison {
        val baselineConfig =
            SimulationConfig(
                strategy = PayoffStrategy.AVALANCHE,
                extraMonthlyCents = 0L,
                windfalls = emptyList(),
                biweeklyBoostEnabled = false,
                startYearMonth = config.startYearMonth,
            )
        val baseline = simulateBaseline(debts, baselineConfig)
        val snowball = simulate(debts, config.copy(strategy = PayoffStrategy.SNOWBALL))
        val avalanche = simulate(debts, config.copy(strategy = PayoffStrategy.AVALANCHE))
        val custom = simulate(debts, config.copy(strategy = PayoffStrategy.CUSTOM))
        val active =
            when (config.strategy) {
                PayoffStrategy.SNOWBALL -> snowball
                PayoffStrategy.AVALANCHE -> avalanche
                PayoffStrategy.CUSTOM -> custom
            }
        val interestSaved = (baseline.totalInterestCents - active.totalInterestCents).coerceAtLeast(0L)
        val monthsShaved = (baseline.monthsToPayoff - active.monthsToPayoff).coerceAtLeast(0)
        val avVsSnowInterest = snowball.totalInterestCents - avalanche.totalInterestCents
        val avVsSnowMonths = snowball.monthsToPayoff - avalanche.monthsToPayoff

        return StrategyComparison(
            baselineSchedule = baseline,
            snowballSchedule = snowball,
            avalancheSchedule = avalanche,
            customSchedule = custom,
            activeSchedule = active,
            interestSavedVsBaselineCents = interestSaved,
            monthsShavedVsBaseline = monthsShaved,
            avalancheVsSnowballInterestDeltaCents = avVsSnowInterest,
            avalancheVsSnowballMonthsDelta = avVsSnowMonths,
        )
    }

    /**
     * Baseline: minimum payments only with NO rollover when a debt finishes.
     * Represents paying each debt's minimum independently without DebtThaw acceleration.
     */
    fun simulateBaseline(
        debts: List<DebtItem>,
        config: SimulationConfig,
    ): PayoffSchedule = runSimulation(debts = debts, config = config, enableRollover = false)

    /**
     * Accelerated payoff with full rollover of freed minimum payments + extra monthly + windfalls.
     */
    fun simulate(
        debts: List<DebtItem>,
        config: SimulationConfig,
    ): PayoffSchedule = runSimulation(debts = debts, config = config, enableRollover = true)

    private fun runSimulation(
        debts: List<DebtItem>,
        config: SimulationConfig,
        enableRollover: Boolean,
    ): PayoffSchedule {
        val activeDebts = debts.filter { it.currentBalanceCents > 0L }
        val startingBalance = activeDebts.sumOf { it.currentBalanceCents }
        if (activeDebts.isEmpty()) {
            return PayoffSchedule(
                strategy = config.strategy,
                monthsToPayoff = 0,
                debtFreeDate = config.startYearMonth,
                totalInterestCents = 0L,
                totalPaidCents = 0L,
                startingBalanceCents = 0L,
                monthlyRows = emptyList(),
                cappedAtMaxMonths = false,
            )
        }

        val states = activeDebts.map { MutableDebtState(it, it.currentBalanceCents) }
        val rows = ArrayList<MonthlyAmortizationRow>(64)
        var cumulativeInterest = 0L
        var totalPaid = 0L
        var month = 0

        while (month < MAX_MONTHS && states.any { it.balanceCents > 0L }) {
            month++
            val row = simulateSingleMonth(month, states, config, enableRollover, cumulativeInterest)
            cumulativeInterest = row.cumulativeInterestCents
            totalPaid += row.totalPaymentCents
            rows.add(row)
        }

        val capped = states.any { it.balanceCents > 0L }
        return PayoffSchedule(
            strategy = config.strategy,
            monthsToPayoff = month,
            debtFreeDate = config.startYearMonth.plusMonths(month.toLong()),
            totalInterestCents = cumulativeInterest,
            totalPaidCents = totalPaid,
            startingBalanceCents = startingBalance,
            monthlyRows = rows,
            cappedAtMaxMonths = capped,
        )
    }

    private fun simulateSingleMonth(
        month: Int,
        states: List<MutableDebtState>,
        config: SimulationConfig,
        enableRollover: Boolean,
        priorCumulativeInterest: Long,
    ): MonthlyAmortizationRow {
        var monthInterest = 0L
        var monthPayment = 0L
        var freedMinimumPool = 0L
        val newlyPaidOff = mutableListOf<String>()

        // Step 1: Accrue monthly interest on each active debt
        for (state in states) {
            if (state.balanceCents <= 0L) {
                if (enableRollover) {
                    freedMinimumPool += effectiveMinimumCents(state.item, config.biweeklyBoostEnabled)
                }
                continue
            }
            val interest = computeMonthlyInterestCents(state.balanceCents, state.item.aprBasisPoints)
            state.balanceCents += interest
            monthInterest += interest
        }

        // Step 2: Pay minimum payments on every active debt
        for (state in states) {
            if (state.balanceCents <= 0L) continue
            val minDue = effectiveMinimumCents(state.item, config.biweeklyBoostEnabled)
            val paid = minOf(state.balanceCents, minDue)
            state.balanceCents -= paid
            monthPayment += paid
            if (enableRollover && paid < minDue) {
                freedMinimumPool += (minDue - paid)
            }
            if (state.balanceCents == 0L && !state.paidOff) {
                state.paidOff = true
                newlyPaidOff.add(state.item.name)
            }
        }

        // Step 3: Apply targeted windfalls for this month
        val monthWindfalls = config.windfalls.filter { it.monthOffset == month && it.amountCents > 0L }
        var untargetedWindfallPool = 0L
        for (wf in monthWindfalls) {
            if (wf.targetDebtId != null) {
                val target = states.firstOrNull { it.item.id == wf.targetDebtId && it.balanceCents > 0L }
                if (target != null) {
                    val paid = minOf(target.balanceCents, wf.amountCents)
                    target.balanceCents -= paid
                    monthPayment += paid
                    untargetedWindfallPool += (wf.amountCents - paid)
                    if (target.balanceCents == 0L && !target.paidOff) {
                        target.paidOff = true
                        newlyPaidOff.add(target.item.name)
                    }
                } else {
                    untargetedWindfallPool += wf.amountCents
                }
            } else {
                untargetedWindfallPool += wf.amountCents
            }
        }

        // Step 4: Allocate rollover + recurring extra + untargeted windfalls in strategy priority order
        var extraPool =
            (if (enableRollover) freedMinimumPool else 0L) +
                config.extraMonthlyCents.coerceAtLeast(0L) +
                untargetedWindfallPool

        if (extraPool > 0L) {
            val ordered = orderByStrategy(states.filter { it.balanceCents > 0L }, config.strategy)
            for (state in ordered) {
                if (extraPool <= 0L) break
                val paid = minOf(state.balanceCents, extraPool)
                state.balanceCents -= paid
                extraPool -= paid
                monthPayment += paid
                if (state.balanceCents == 0L && !state.paidOff) {
                    state.paidOff = true
                    newlyPaidOff.add(state.item.name)
                }
            }
        }

        val remainingTotal = states.sumOf { it.balanceCents }
        val principalPaid = (monthPayment - monthInterest).coerceAtLeast(0L)
        return MonthlyAmortizationRow(
            monthIndex = month,
            yearMonth = config.startYearMonth.plusMonths(month.toLong()),
            totalPaymentCents = monthPayment,
            principalPaidCents = principalPaid,
            interestPaidCents = monthInterest,
            remainingBalanceCents = remainingTotal,
            cumulativeInterestCents = priorCumulativeInterest + monthInterest,
            paidOffDebtNames = newlyPaidOff,
        )
    }

    private fun orderByStrategy(
        activeStates: List<MutableDebtState>,
        strategy: PayoffStrategy,
    ): List<MutableDebtState> =
        when (strategy) {
            PayoffStrategy.SNOWBALL ->
                activeStates.sortedWith(
                    compareBy<MutableDebtState> { it.balanceCents }
                        .thenByDescending { it.item.aprBasisPoints }
                        .thenBy { it.item.id },
                )
            PayoffStrategy.AVALANCHE ->
                activeStates.sortedWith(
                    compareByDescending<MutableDebtState> { it.item.aprBasisPoints }
                        .thenBy { it.balanceCents }
                        .thenBy { it.item.id },
                )
            PayoffStrategy.CUSTOM ->
                activeStates.sortedWith(
                    compareBy<MutableDebtState> { it.item.customOrder }
                        .thenBy { it.item.id },
                )
        }

    fun computeMonthlyInterestCents(balanceCents: Long, aprBasisPoints: Int): Long {
        if (balanceCents <= 0L || aprBasisPoints <= 0) return 0L
        return BigDecimal(balanceCents)
            .multiply(BigDecimal(aprBasisPoints), MATH_CONTEXT)
            .divide(BASIS_DIVISOR, 0, RoundingMode.HALF_EVEN)
            .longValueExact()
    }

    private fun effectiveMinimumCents(item: DebtItem, globalBiweeklyBoost: Boolean): Long {
        val baseMin = item.minimumPaymentCents.coerceAtLeast(0L)
        val applyBiweekly = (globalBiweeklyBoost && item.category.supportsBiweeklyDefault) || item.biweeklyEnabled
        if (!applyBiweekly || baseMin == 0L) return baseMin
        // 26 bi-weekly half-payments = 13 monthly payments/year -> +1/12 extra minimum each month
        val boost =
            BigDecimal(baseMin)
                .divide(TWELVE, 0, RoundingMode.HALF_EVEN)
                .longValueExact()
        return baseMin + boost
    }
}
