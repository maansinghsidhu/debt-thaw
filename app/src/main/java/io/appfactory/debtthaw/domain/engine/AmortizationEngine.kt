package io.appfactory.debtthaw.domain.engine

import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.MonthlyAmortizationRow
import io.appfactory.debtthaw.domain.model.PayoffSchedule
import io.appfactory.debtthaw.domain.model.PayoffStrategy
import io.appfactory.debtthaw.domain.model.SimulationConfig
import io.appfactory.debtthaw.domain.model.StrategyComparison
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
    private val basisDivisor = BigDecimal(120_000)
    private val mathContext = MathContext.DECIMAL128

    private data class MutableDebtState(
        val item: DebtItem,
        var balanceCents: Long,
        var paidOff: Boolean = false,
    )

    private data class MonthAccumulator(
        var interest: Long = 0L,
        var payment: Long = 0L,
        var freedMinimumPool: Long = 0L,
        var untargetedWindfallPool: Long = 0L,
        val newlyPaidOff: MutableList<String> = mutableListOf(),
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
        return StrategyComparison(
            baselineSchedule = baseline,
            snowballSchedule = snowball,
            avalancheSchedule = avalanche,
            customSchedule = custom,
            activeSchedule = active,
            interestSavedVsBaselineCents = (baseline.totalInterestCents - active.totalInterestCents).coerceAtLeast(0L),
            monthsShavedVsBaseline = (baseline.monthsToPayoff - active.monthsToPayoff).coerceAtLeast(0),
            avalancheVsSnowballInterestDeltaCents = snowball.totalInterestCents - avalanche.totalInterestCents,
            avalancheVsSnowballMonthsDelta = snowball.monthsToPayoff - avalanche.monthsToPayoff,
        )
    }

    fun simulateBaseline(
        debts: List<DebtItem>,
        config: SimulationConfig,
    ): PayoffSchedule = runSimulation(debts = debts, config = config, enableRollover = false)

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

        return PayoffSchedule(
            strategy = config.strategy,
            monthsToPayoff = month,
            debtFreeDate = config.startYearMonth.plusMonths(month.toLong()),
            totalInterestCents = cumulativeInterest,
            totalPaidCents = totalPaid,
            startingBalanceCents = startingBalance,
            monthlyRows = rows,
            cappedAtMaxMonths = states.any { it.balanceCents > 0L },
        )
    }

    private fun simulateSingleMonth(
        month: Int,
        states: List<MutableDebtState>,
        config: SimulationConfig,
        enableRollover: Boolean,
        priorCumulativeInterest: Long,
    ): MonthlyAmortizationRow {
        val acc = MonthAccumulator()
        accrueMonthlyInterest(states, config.biweeklyBoostEnabled, enableRollover, acc)
        payMinimums(states, config.biweeklyBoostEnabled, enableRollover, acc)
        applyWindfalls(month, states, config, acc)
        val extraPool =
            (if (enableRollover) acc.freedMinimumPool else 0L) +
                config.extraMonthlyCents.coerceAtLeast(0L) +
                acc.untargetedWindfallPool
        allocateExtraPool(states, config.strategy, extraPool, acc)

        val remainingTotal = states.sumOf { it.balanceCents }
        val principalPaid = (acc.payment - acc.interest).coerceAtLeast(0L)
        return MonthlyAmortizationRow(
            monthIndex = month,
            yearMonth = config.startYearMonth.plusMonths(month.toLong()),
            totalPaymentCents = acc.payment,
            principalPaidCents = principalPaid,
            interestPaidCents = acc.interest,
            remainingBalanceCents = remainingTotal,
            cumulativeInterestCents = priorCumulativeInterest + acc.interest,
            paidOffDebtNames = acc.newlyPaidOff,
        )
    }

    private fun accrueMonthlyInterest(
        states: List<MutableDebtState>,
        biweeklyBoost: Boolean,
        enableRollover: Boolean,
        acc: MonthAccumulator,
    ) {
        for (state in states) {
            if (state.balanceCents <= 0L) {
                if (enableRollover) {
                    acc.freedMinimumPool += effectiveMinimumCents(state.item, biweeklyBoost)
                }
            } else {
                val interest = computeMonthlyInterestCents(state.balanceCents, state.item.aprBasisPoints)
                state.balanceCents += interest
                acc.interest += interest
            }
        }
    }

    private fun payMinimums(
        states: List<MutableDebtState>,
        biweeklyBoost: Boolean,
        enableRollover: Boolean,
        acc: MonthAccumulator,
    ) {
        for (state in states) {
            if (state.balanceCents <= 0L) continue
            val minDue = effectiveMinimumCents(state.item, biweeklyBoost)
            val paid = minOf(state.balanceCents, minDue)
            state.balanceCents -= paid
            acc.payment += paid
            if (enableRollover && paid < minDue) {
                acc.freedMinimumPool += (minDue - paid)
            }
            if (state.balanceCents == 0L && !state.paidOff) {
                state.paidOff = true
                acc.newlyPaidOff.add(state.item.name)
            }
        }
    }

    private fun applyWindfalls(
        month: Int,
        states: List<MutableDebtState>,
        config: SimulationConfig,
        acc: MonthAccumulator,
    ) {
        val monthWindfalls = config.windfalls.filter { it.monthOffset == month && it.amountCents > 0L }
        for (wf in monthWindfalls) {
            val target =
                wf.targetDebtId?.let { id -> states.firstOrNull { it.item.id == id && it.balanceCents > 0L } }
            if (target != null) {
                val paid = minOf(target.balanceCents, wf.amountCents)
                target.balanceCents -= paid
                acc.payment += paid
                acc.untargetedWindfallPool += (wf.amountCents - paid)
                if (target.balanceCents == 0L && !target.paidOff) {
                    target.paidOff = true
                    acc.newlyPaidOff.add(target.item.name)
                }
            } else {
                acc.untargetedWindfallPool += wf.amountCents
            }
        }
    }

    private fun allocateExtraPool(
        states: List<MutableDebtState>,
        strategy: PayoffStrategy,
        initialExtraPool: Long,
        acc: MonthAccumulator,
    ) {
        var extraPool = initialExtraPool
        if (extraPool <= 0L) return
        val ordered = orderByStrategy(states.filter { it.balanceCents > 0L }, strategy)
        for (state in ordered) {
            if (extraPool <= 0L) break
            val paid = minOf(state.balanceCents, extraPool)
            state.balanceCents -= paid
            extraPool -= paid
            acc.payment += paid
            if (state.balanceCents == 0L && !state.paidOff) {
                state.paidOff = true
                acc.newlyPaidOff.add(state.item.name)
            }
        }
    }

    fun computeMonthlyInterestCents(balanceCents: Long, aprBasisPoints: Int): Long {
        if (balanceCents <= 0L || aprBasisPoints <= 0) return 0L
        return BigDecimal(balanceCents)
            .multiply(BigDecimal(aprBasisPoints), mathContext)
            .divide(basisDivisor, 0, RoundingMode.HALF_EVEN)
            .longValueExact()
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
}

private fun effectiveMinimumCents(item: DebtItem, globalBiweeklyBoost: Boolean): Long {
    val baseMin = item.minimumPaymentCents.coerceAtLeast(0L)
    val applyBiweekly = (globalBiweeklyBoost && item.category.supportsBiweeklyDefault) || item.biweeklyEnabled
    return if (!applyBiweekly || baseMin == 0L) {
        baseMin
    } else {
        val boost = BigDecimal(baseMin).divide(BigDecimal(12), 0, RoundingMode.HALF_EVEN).longValueExact()
        baseMin + boost
    }
}
