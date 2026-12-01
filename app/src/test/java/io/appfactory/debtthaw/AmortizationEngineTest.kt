package io.appfactory.debtthaw

import io.appfactory.debtthaw.domain.engine.AmortizationEngine
import io.appfactory.debtthaw.domain.engine.CurrencyFormat
import io.appfactory.debtthaw.domain.model.DebtCategory
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.PayoffStrategy
import io.appfactory.debtthaw.domain.model.SimulationConfig
import io.appfactory.debtthaw.domain.model.WindfallEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class AmortizationEngineTest {
    private val fixedStart = YearMonth.of(2026, 1)

    @Test
    fun simulate_emptyDebts_returnsZeroMonthsAndZeroInterest() {
        val schedule =
            AmortizationEngine.simulate(
                debts = emptyList(),
                config = SimulationConfig(startYearMonth = fixedStart),
            )

        assertEquals(0, schedule.monthsToPayoff)
        assertEquals(0L, schedule.totalInterestCents)
        assertEquals(0L, schedule.totalPaidCents)
        assertEquals(0L, schedule.startingBalanceCents)
        assertEquals(fixedStart, schedule.debtFreeDate)
        assertTrue(schedule.monthlyRows.isEmpty())
        assertFalse(schedule.cappedAtMaxMonths)
    }

    @Test
    fun compareStrategies_avalancheSavesMoreInterestWhenHighAprHasLargerBalance() {
        val debts =
            listOf(
                sampleDebt(
                    id = 1L,
                    name = "Auto Loan",
                    category = DebtCategory.AUTO_LOAN,
                    balanceCents = 100_000L,
                    aprBasisPoints = 500,
                    minPaymentCents = 5_000L,
                ),
                sampleDebt(
                    id = 2L,
                    name = "Rewards Card",
                    category = DebtCategory.CREDIT_CARD,
                    balanceCents = 1_000_000L,
                    aprBasisPoints = 2400,
                    minPaymentCents = 25_000L,
                ),
            )
        val config =
            SimulationConfig(
                strategy = PayoffStrategy.AVALANCHE,
                extraMonthlyCents = 20_000L,
                startYearMonth = fixedStart,
            )

        val comparison = AmortizationEngine.compareStrategies(debts, config)

        assertTrue(
            comparison.avalancheSchedule.totalInterestCents < comparison.snowballSchedule.totalInterestCents,
        )
        assertTrue(comparison.avalancheVsSnowballInterestDeltaCents > 0L)
    }

    @Test
    fun simulate_extraMonthlyPayment_shavesMonthsAndInterestVsBaseline() {
        val debts =
            listOf(
                sampleDebt(
                    id = 1L,
                    name = "Personal Loan",
                    category = DebtCategory.PERSONAL_LOAN,
                    balanceCents = 500_000L,
                    aprBasisPoints = 1500,
                    minPaymentCents = 15_000L,
                ),
            )
        val baseline =
            AmortizationEngine.simulateBaseline(
                debts = debts,
                config = SimulationConfig(startYearMonth = fixedStart),
            )
        val accelerated =
            AmortizationEngine.simulate(
                debts = debts,
                config = SimulationConfig(extraMonthlyCents = 25_000L, startYearMonth = fixedStart),
            )

        assertTrue(accelerated.monthsToPayoff < baseline.monthsToPayoff)
        assertTrue(accelerated.totalInterestCents < baseline.totalInterestCents)
    }

    @Test
    fun simulate_datedWindfall_reducesPayoffHorizonAndInterest() {
        val debts =
            listOf(
                sampleDebt(
                    id = 1L,
                    name = "Student Loan",
                    category = DebtCategory.STUDENT_LOAN,
                    balanceCents = 800_000L,
                    aprBasisPoints = 900,
                    minPaymentCents = 20_000L,
                ),
            )
        val baseline =
            AmortizationEngine.simulate(
                debts = debts,
                config = SimulationConfig(startYearMonth = fixedStart),
            )
        val withWindfall =
            AmortizationEngine.simulate(
                debts = debts,
                config =
                    SimulationConfig(
                        windfalls =
                            listOf(
                                WindfallEvent(
                                    id = 1L,
                                    label = "Tax Refund",
                                    amountCents = 300_000L,
                                    monthOffset = 3,
                                    targetDebtId = 1L,
                                ),
                            ),
                        startYearMonth = fixedStart,
                    ),
            )

        assertTrue(withWindfall.monthsToPayoff < baseline.monthsToPayoff)
        assertTrue(withWindfall.totalInterestCents < baseline.totalInterestCents)
    }

    @Test
    fun simulate_biweeklyMortgageAccelerator_reducesMonthsAndInterest() {
        val mortgage =
            listOf(
                sampleDebt(
                    id = 1L,
                    name = "Home Mortgage",
                    category = DebtCategory.MORTGAGE,
                    balanceCents = 20_000_000L,
                    aprBasisPoints = 650,
                    minPaymentCents = 130_000L,
                ),
            )
        val standard =
            AmortizationEngine.simulate(
                debts = mortgage,
                config = SimulationConfig(biweeklyBoostEnabled = false, startYearMonth = fixedStart),
            )
        val biweekly =
            AmortizationEngine.simulate(
                debts = mortgage,
                config = SimulationConfig(biweeklyBoostEnabled = true, startYearMonth = fixedStart),
            )

        assertTrue(biweekly.monthsToPayoff < standard.monthsToPayoff)
        assertTrue(biweekly.totalInterestCents < standard.totalInterestCents)
    }

    @Test
    fun simulate_zeroPercentAprLoan_paysOffWithZeroInterest() {
        val zeroAprDebt =
            listOf(
                sampleDebt(
                    id = 1L,
                    name = "0% Promo Plan",
                    category = DebtCategory.OTHER,
                    balanceCents = 120_000L,
                    aprBasisPoints = 0,
                    minPaymentCents = 10_000L,
                ),
            )

        val schedule =
            AmortizationEngine.simulate(
                debts = zeroAprDebt,
                config = SimulationConfig(startYearMonth = fixedStart),
            )

        assertEquals(12, schedule.monthsToPayoff)
        assertEquals(0L, schedule.totalInterestCents)
        assertEquals(120_000L, schedule.totalPaidCents)
        assertFalse(schedule.cappedAtMaxMonths)
    }

    @Test
    fun simulate_minimumPaymentBelowMonthlyInterest_capsAtMaxMonths() {
        val underwaterDebt =
            listOf(
                sampleDebt(
                    id = 1L,
                    name = "Underwater Card",
                    category = DebtCategory.CREDIT_CARD,
                    balanceCents = 10_000_000L,
                    aprBasisPoints = 2400,
                    minPaymentCents = 5_000L,
                ),
            )

        val schedule =
            AmortizationEngine.simulate(
                debts = underwaterDebt,
                config = SimulationConfig(startYearMonth = fixedStart),
            )

        assertEquals(AmortizationEngine.MAX_MONTHS, schedule.monthsToPayoff)
        assertTrue(schedule.cappedAtMaxMonths)
    }

    @Test
    fun currencyFormat_parseDollarsAndApr_handleValidAndInvalidInputsSafely() {
        assertEquals(123_456L, CurrencyFormat.parseDollarsToCents("$1,234.56"))
        assertEquals(0L, CurrencyFormat.parseDollarsToCents("0"))
        assertNull(CurrencyFormat.parseDollarsToCents(""))
        assertNull(CurrencyFormat.parseDollarsToCents("-50.00"))
        assertNull(CurrencyFormat.parseDollarsToCents("not-a-number"))

        assertEquals(1899, CurrencyFormat.parseAprToBasisPoints("18.99%"))
        assertEquals(0, CurrencyFormat.parseAprToBasisPoints("0"))
        assertNull(CurrencyFormat.parseAprToBasisPoints(""))
        assertNull(CurrencyFormat.parseAprToBasisPoints("-1.5"))
        assertNull(CurrencyFormat.parseAprToBasisPoints("105"))
        assertNull(CurrencyFormat.parseAprToBasisPoints("abc"))
    }

    @Suppress("LongParameterList")
    private fun sampleDebt(
        id: Long,
        name: String,
        category: DebtCategory,
        balanceCents: Long,
        aprBasisPoints: Int,
        minPaymentCents: Long,
    ): DebtItem =
        DebtItem(
            id = id,
            name = name,
            category = category,
            originalBalanceCents = balanceCents,
            currentBalanceCents = balanceCents,
            aprBasisPoints = aprBasisPoints,
            minimumPaymentCents = minPaymentCents,
        )
}
