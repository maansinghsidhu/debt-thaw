package io.appfactory.debtthaw

import io.appfactory.debtthaw.domain.engine.AmortizationEngine
import io.appfactory.debtthaw.domain.engine.ExportFormatter
import io.appfactory.debtthaw.domain.engine.MilestoneEngine
import io.appfactory.debtthaw.domain.engine.RefinanceAnalyzer
import io.appfactory.debtthaw.domain.engine.VaultCryptoEngine
import io.appfactory.debtthaw.domain.model.DebtCategory
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.DebtThawBackupPayload
import io.appfactory.debtthaw.domain.model.PaymentRecord
import io.appfactory.debtthaw.domain.model.PayoffStrategy
import io.appfactory.debtthaw.domain.model.RefinanceInput
import io.appfactory.debtthaw.domain.model.SimulationConfig
import io.appfactory.debtthaw.domain.model.WindfallEvent
import io.appfactory.debtthaw.platform.OfflineDebtStrategist
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class RefinanceMilestoneVaultTest {
    @Test
    fun refinanceAnalyzer_lowerApr_returnsPositiveSavingsBreakevenAndWorthwhile() {
        val input =
            RefinanceInput(
                currentBalanceCents = 25_000_000L,
                currentAprBasisPoints = 750,
                remainingMonths = 300,
                newAprBasisPoints = 550,
                newTermMonths = 300,
                closingCostsCents = 300_000L,
            )

        val analysis = RefinanceAnalyzer.analyze(input)

        assertTrue(analysis.monthlySavingsCents > 0L)
        assertNotNull(analysis.breakevenMonths)
        assertTrue((analysis.breakevenMonths ?: 0) > 0)
        assertTrue(analysis.lifetimeNetSavingsCents > 0L)
        assertTrue(analysis.isWorthwhile)
    }

    @Test
    fun refinanceAnalyzer_higherNewApr_isNotWorthwhileAndHasNullBreakeven() {
        val input =
            RefinanceInput(
                currentBalanceCents = 10_000_000L,
                currentAprBasisPoints = 450,
                remainingMonths = 120,
                newAprBasisPoints = 850,
                newTermMonths = 120,
                closingCostsCents = 200_000L,
            )

        val analysis = RefinanceAnalyzer.analyze(input)

        assertTrue(analysis.monthlySavingsCents <= 0L)
        assertNull(analysis.breakevenMonths)
        assertFalse(analysis.isWorthwhile)
    }

    @Test
    fun milestoneEngine_computesThawedFractionAndUnlockStates() {
        assertEquals(0f, MilestoneEngine.computeThawedFraction(emptyList()), 0.0001f)

        val debts =
            listOf(
                DebtItem(
                    id = 1L,
                    name = "Card A",
                    category = DebtCategory.CREDIT_CARD,
                    originalBalanceCents = 100_000L,
                    currentBalanceCents = 0L,
                    aprBasisPoints = 1999,
                    minimumPaymentCents = 5_000L,
                ),
                DebtItem(
                    id = 2L,
                    name = "Auto Loan",
                    category = DebtCategory.AUTO_LOAN,
                    originalBalanceCents = 100_000L,
                    currentBalanceCents = 40_000L,
                    aprBasisPoints = 550,
                    minimumPaymentCents = 25_000L,
                ),
            )
        val payments =
            listOf(
                PaymentRecord(
                    id = 1L,
                    debtId = 1L,
                    amountCents = 100_000L,
                    paidAtEpochDay = 20_500L,
                ),
            )

        val thawed = MilestoneEngine.computeThawedFraction(debts)
        val milestones = MilestoneEngine.computeMilestones(debts, payments).associateBy { it.id }

        assertEquals(0.80f, thawed, 0.001f)
        assertTrue(milestones.getValue("first_payment").unlocked)
        assertTrue(milestones.getValue("ten_percent").unlocked)
        assertTrue(milestones.getValue("quarter_thaw").unlocked)
        assertTrue(milestones.getValue("first_cleared").unlocked)
        assertTrue(milestones.getValue("halfway").unlocked)
        assertFalse(milestones.getValue("debt_free").unlocked)
    }

    @Test
    fun vaultCryptoEngine_encryptDecryptRoundtripAndRejectsShortPassphrase() {
        val plaintext = """{"debts":[{"name":"Visa","balance":420000}]}"""
        val passphrase = "glacier-vault-pass"

        val envelope = VaultCryptoEngine.encrypt(plaintext, passphrase)
        assertTrue(envelope.startsWith("DT1:"))
        assertEquals(plaintext, VaultCryptoEngine.decrypt(envelope, passphrase))

        assertThrows(IllegalArgumentException::class.java) {
            VaultCryptoEngine.encrypt(plaintext, "short")
        }
    }

    @Test
    fun vaultCryptoEngine_wrongPassphraseAndTamperedEnvelopeFail() {
        val envelope = VaultCryptoEngine.encrypt("sensitive-payload", "correct-pass-99")

        assertThrows(Exception::class.java) {
            VaultCryptoEngine.decrypt(envelope, "wrong-pass-99")
        }

        val parts = envelope.split(":")
        val tamperedCiphertext = parts[3].dropLast(2) + "AA"
        val tamperedEnvelope = listOf(parts[0], parts[1], parts[2], tamperedCiphertext).joinToString(":")

        assertThrows(Exception::class.java) {
            VaultCryptoEngine.decrypt(tamperedEnvelope, "correct-pass-99")
        }
        assertThrows(IllegalArgumentException::class.java) {
            VaultCryptoEngine.decrypt("BAD:Zm9v:YmFy:YmF6", "correct-pass-99")
        }
    }

    @Test
    fun exportFormatter_scheduleToCsvAndBackupJsonRoundtrip() {
        val debt =
            DebtItem(
                id = 1L,
                name = "Laptop Plan",
                category = DebtCategory.OTHER,
                originalBalanceCents = 20_000L,
                currentBalanceCents = 20_000L,
                aprBasisPoints = 0,
                minimumPaymentCents = 10_000L,
            )
        val schedule =
            AmortizationEngine.simulate(
                debts = listOf(debt),
                config = SimulationConfig(startYearMonth = YearMonth.of(2026, 2)),
            )

        val csv = ExportFormatter.scheduleToCsv(schedule)
        val lines = csv.trim().lines()
        assertEquals(
            "Month,Date,TotalPayment,PrincipalPaid,InterestPaid,RemainingBalance,CumulativeInterest,PaidOffDebts",
            lines.first(),
        )
        assertEquals(3, lines.size)
        assertTrue(lines.last().contains("Laptop Plan"))

        val payload =
            DebtThawBackupPayload(
                schemaVersion = 1,
                exportedAtEpochMillis = 1_767_225_600_000L,
                debts = listOf(debt),
                payments =
                    listOf(
                        PaymentRecord(
                            id = 7L,
                            debtId = 1L,
                            amountCents = 5_000L,
                            isExtraPayment = true,
                            paidAtEpochDay = 20_454L,
                            note = "Bonus",
                        ),
                    ),
                windfalls =
                    listOf(
                        WindfallEvent(
                            id = 3L,
                            label = "Tax Refund",
                            amountCents = 10_000L,
                            monthOffset = 1,
                            targetDebtId = 1L,
                        ),
                    ),
            )

        val encoded = ExportFormatter.encodeBackupJson(payload)
        val decoded = ExportFormatter.decodeBackupJson(encoded)
        assertEquals(payload, decoded)
    }

    @Test
    fun offlineDebtStrategist_buildPlan_recommendsAvalancheWhenAprSpreadIsHigh() {
        val avalancheDebts =
            listOf(
                DebtItem(
                    id = 1L,
                    name = "Small Auto",
                    category = DebtCategory.AUTO_LOAN,
                    originalBalanceCents = 120_000L,
                    currentBalanceCents = 100_000L,
                    aprBasisPoints = 450,
                    minimumPaymentCents = 10_000L,
                ),
                DebtItem(
                    id = 2L,
                    name = "High APR Card",
                    category = DebtCategory.CREDIT_CARD,
                    originalBalanceCents = 900_000L,
                    currentBalanceCents = 850_000L,
                    aprBasisPoints = 2499,
                    minimumPaymentCents = 25_000L,
                ),
            )
        val avComparison =
            AmortizationEngine.compareStrategies(
                debts = avalancheDebts,
                config =
                    SimulationConfig(
                        strategy = PayoffStrategy.AVALANCHE,
                        extraMonthlyCents = 15_000L,
                        startYearMonth = YearMonth.of(2026, 1),
                    ),
            )

        val avalanchePlan =
            OfflineDebtStrategist.buildPlan(
                debts = avalancheDebts,
                comparison = avComparison,
                extraMonthlyCents = 15_000L,
                windfalls = emptyList(),
                engineLabel = "Offline Heuristic",
            )
        assertEquals(PayoffStrategy.AVALANCHE, avalanchePlan.recommendedStrategy)
        assertEquals("Offline Heuristic", avalanchePlan.engineLabel)
        assertTrue(avalanchePlan.headline.isNotBlank())
        assertTrue(avalanchePlan.rationaleBullets.isNotEmpty())
        assertTrue(avalanchePlan.windfallAllocationTips.isNotEmpty())
        assertTrue(avalanchePlan.nextAction.contains("High APR Card"))
    }

    @Test
    fun offlineDebtStrategist_buildPlan_recommendsSnowballWhenAprSpreadIsNarrow() {
        val snowballDebts =
            listOf(
                DebtItem(
                    id = 1L,
                    name = "Medical Bill",
                    category = DebtCategory.MEDICAL,
                    originalBalanceCents = 40_000L,
                    currentBalanceCents = 40_000L,
                    aprBasisPoints = 400,
                    minimumPaymentCents = 5_000L,
                ),
                DebtItem(
                    id = 2L,
                    name = "Federal Student",
                    category = DebtCategory.STUDENT_LOAN,
                    originalBalanceCents = 250_000L,
                    currentBalanceCents = 200_000L,
                    aprBasisPoints = 500,
                    minimumPaymentCents = 15_000L,
                ),
            )
        val snowComparison =
            AmortizationEngine.compareStrategies(
                debts = snowballDebts,
                config =
                    SimulationConfig(
                        strategy = PayoffStrategy.SNOWBALL,
                        extraMonthlyCents = 10_000L,
                        startYearMonth = YearMonth.of(2026, 1),
                    ),
            )

        val snowballPlan =
            OfflineDebtStrategist.buildPlan(
                debts = snowballDebts,
                comparison = snowComparison,
                extraMonthlyCents = 10_000L,
                windfalls = emptyList(),
                engineLabel = "Offline Heuristic",
            )
        assertEquals(PayoffStrategy.SNOWBALL, snowballPlan.recommendedStrategy)
        assertTrue(snowballPlan.nextAction.contains("Medical Bill"))
    }
}
