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

private data class MutableDebtState(val item: DebtItem, var balanceCents: Long, var paidOff: Boolean = false)

/**
 * Pure-Kotlin BigDecimal multi-debt amortization engine.
 * Computes exact penny-accurate monthly compounding, Snowball/Avalanche/Custom rollover,
 * recurring extra monthly payments, dated lump-sum windfalls, and bi-weekly acceleration.
 */
object AmortizationEngine {
    const val MAX_MONTHS: Int = 600
    const val MAX_BALANCE_CENTS: Long = 100_000_000_000_00L
    const val MAX_APR_BASIS_POINTS: Int = 10_000
    private val basisDivisor = BigDecimal(120_000)
    private val mathContext = MathContext.DECIMAL128

    fun safeAdd(a: Long, b: Long): Long {
        if (b > 0L && a > Long.MAX_VALUE - b) return Long.MAX_VALUE
        if (b < 0L && a < Long.MIN_VALUE - b) return Long.MIN_VALUE
        return a + b
    }

    fun safeSubtract(a: Long, b: Long): Long {
        if (b < 0L && a > Long.MAX_VALUE + b) return Long.MAX_VALUE
        if (b > 0L && a < Long.MIN_VALUE + b) return Long.MIN_VALUE
        return a - b
    }

    private data class MonthAccumulator(
        var interest: Long = 0L,
        var payment: Long = 0L,
        var freedMinimumPool: Long = 0L,
        var untargetedWindfallPool: Long = 0L,
        val newlyPaidOff: MutableList<String> = mutableListOf(),
    )

    fun compareStrategies(debts: List<DebtItem>, config: SimulationConfig): StrategyComparison {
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
            interestSavedVsBaselineCents =
            safeSubtract(baseline.totalInterestCents, active.totalInterestCents).coerceAtLeast(0L),
            monthsShavedVsBaseline = (baseline.monthsToPayoff - active.monthsToPayoff).coerceAtLeast(0),
            avalancheVsSnowballInterestDeltaCents =
            safeSubtract(snowball.totalInterestCents, avalanche.totalInterestCents),
            avalancheVsSnowballMonthsDelta = snowball.monthsToPayoff - avalanche.monthsToPayoff,
        )
    }

    fun simulateBaseline(debts: List<DebtItem>, config: SimulationConfig): PayoffSchedule =
        runSimulation(debts = debts, config = config, enableRollover = false)

    fun simulate(debts: List<DebtItem>, config: SimulationConfig): PayoffSchedule =
        runSimulation(debts = debts, config = config, enableRollover = true)

    private fun runSimulation(
        debts: List<DebtItem>,
        config: SimulationConfig,
        enableRollover: Boolean,
    ): PayoffSchedule {
        val activeDebts =
            debts
                .map { debt ->
                    debt.copy(
                        originalBalanceCents = debt.originalBalanceCents.coerceIn(0L, MAX_BALANCE_CENTS),
                        currentBalanceCents = debt.currentBalanceCents.coerceIn(0L, MAX_BALANCE_CENTS),
                        aprBasisPoints = debt.aprBasisPoints.coerceIn(0, MAX_APR_BASIS_POINTS),
                        minimumPaymentCents = debt.minimumPaymentCents.coerceIn(0L, MAX_BALANCE_CENTS),
                    )
                }.filter { it.currentBalanceCents > 0L }
        val startingBalance =
            activeDebts.fold(0L) { sum, item -> safeAdd(sum, item.currentBalanceCents).coerceAtMost(MAX_BALANCE_CENTS) }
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

        val safeConfig =
            config.copy(
                extraMonthlyCents = config.extraMonthlyCents.coerceIn(0L, MAX_BALANCE_CENTS),
                windfalls =
                config.windfalls.map { wf ->
                    wf.copy(amountCents = wf.amountCents.coerceIn(0L, MAX_BALANCE_CENTS))
                },
            )
        val states = activeDebts.map { MutableDebtState(it, it.currentBalanceCents) }
        val rows = ArrayList<MonthlyAmortizationRow>(64)
        var cumulativeInterest = 0L
        var totalPaid = 0L
        var month = 0

        while (month < MAX_MONTHS && states.any { it.balanceCents > 0L }) {
            month++
            val row = simulateSingleMonth(month, states, safeConfig, enableRollover, cumulativeInterest)
            cumulativeInterest = row.cumulativeInterestCents
            totalPaid = safeAdd(totalPaid, row.totalPaymentCents)
            rows.add(row)
        }

        return PayoffSchedule(
            strategy = safeConfig.strategy,
            monthsToPayoff = month,
            debtFreeDate = safeConfig.startYearMonth.plusMonths(month.toLong()),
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
        val rolloverPool = if (enableRollover) acc.freedMinimumPool else 0L
        val extraPool =
            safeAdd(
                safeAdd(rolloverPool, config.extraMonthlyCents.coerceIn(0L, MAX_BALANCE_CENTS)),
                acc.untargetedWindfallPool,
            )
        allocateExtraPool(states, config.strategy, extraPool, acc)

        val remainingTotal = states.fold(0L) { sum, state -> safeAdd(sum, state.balanceCents) }
        val principalPaid = safeSubtract(acc.payment, acc.interest).coerceAtLeast(0L)
        return MonthlyAmortizationRow(
            monthIndex = month,
            yearMonth = config.startYearMonth.plusMonths(month.toLong()),
            totalPaymentCents = acc.payment,
            principalPaidCents = principalPaid,
            interestPaidCents = acc.interest,
            remainingBalanceCents = remainingTotal,
            cumulativeInterestCents = safeAdd(priorCumulativeInterest, acc.interest),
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
                    acc.freedMinimumPool =
                        safeAdd(acc.freedMinimumPool, effectiveMinimumCents(state.item, biweeklyBoost))
                }
            } else {
                val interest = computeMonthlyInterestCents(state.balanceCents, state.item.aprBasisPoints)
                state.balanceCents = safeAdd(state.balanceCents, interest).coerceAtMost(MAX_BALANCE_CENTS)
                acc.interest = safeAdd(acc.interest, interest).coerceAtMost(MAX_BALANCE_CENTS)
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
            acc.payment = safeAdd(acc.payment, paid)
            if (enableRollover && paid < minDue) {
                acc.freedMinimumPool = safeAdd(acc.freedMinimumPool, minDue - paid)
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
            val safeWfAmount = wf.amountCents.coerceIn(0L, MAX_BALANCE_CENTS)
            val target =
                wf.targetDebtId?.let { id -> states.firstOrNull { it.item.id == id && it.balanceCents > 0L } }
            if (target != null) {
                val paid = minOf(target.balanceCents, safeWfAmount)
                target.balanceCents -= paid
                acc.payment = safeAdd(acc.payment, paid)
                acc.untargetedWindfallPool = safeAdd(acc.untargetedWindfallPool, safeWfAmount - paid)
                if (target.balanceCents == 0L && !target.paidOff) {
                    target.paidOff = true
                    acc.newlyPaidOff.add(target.item.name)
                }
            } else {
                acc.untargetedWindfallPool = safeAdd(acc.untargetedWindfallPool, safeWfAmount)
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
            acc.payment = safeAdd(acc.payment, paid)
            if (state.balanceCents == 0L && !state.paidOff) {
                state.paidOff = true
                acc.newlyPaidOff.add(state.item.name)
            }
        }
    }

    fun computeMonthlyInterestCents(balanceCents: Long, aprBasisPoints: Int): Long {
        val safeBalance = balanceCents.coerceIn(0L, MAX_BALANCE_CENTS)
        val safeApr = aprBasisPoints.coerceIn(0, MAX_APR_BASIS_POINTS)
        if (safeBalance <= 0L || safeApr <= 0) return 0L
        return BigDecimal(safeBalance)
            .multiply(BigDecimal(safeApr), mathContext)
            .divide(basisDivisor, 0, RoundingMode.HALF_EVEN)
            .longValueExact()
    }
}

private fun orderByStrategy(activeStates: List<MutableDebtState>, strategy: PayoffStrategy): List<MutableDebtState> =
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

private fun effectiveMinimumCents(item: DebtItem, globalBiweeklyBoost: Boolean): Long {
    val baseMin = item.minimumPaymentCents.coerceIn(0L, AmortizationEngine.MAX_BALANCE_CENTS)
    val applyBiweekly = (globalBiweeklyBoost && item.category.supportsBiweeklyDefault) || item.biweeklyEnabled
    return if (!applyBiweekly || baseMin == 0L) {
        baseMin
    } else {
        val boost = BigDecimal(baseMin).divide(BigDecimal(12), 0, RoundingMode.HALF_EVEN).longValueExact()
        AmortizationEngine.safeAdd(baseMin, boost).coerceAtMost(AmortizationEngine.MAX_BALANCE_CENTS)
    }
}
