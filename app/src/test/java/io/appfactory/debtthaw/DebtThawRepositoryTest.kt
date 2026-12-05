package io.appfactory.debtthaw

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.appfactory.debtthaw.data.local.DebtThawDatabase
import io.appfactory.debtthaw.data.repository.DebtThawRepository
import io.appfactory.debtthaw.domain.model.DebtCategory
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.DebtThawBackupPayload
import io.appfactory.debtthaw.domain.model.PaymentRecord
import io.appfactory.debtthaw.domain.model.WindfallEvent
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DebtThawRepositoryTest {
    private lateinit var database: DebtThawDatabase
    private lateinit var repository: DebtThawRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database =
            Room
                .inMemoryDatabaseBuilder(context, DebtThawDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        repository = DebtThawRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun upsertDebtAndMoveDebtOrder_preservePaymentHistory() = runBlocking {
        val firstId =
            repository.upsertDebt(
                sampleDebt(name = "Sapphire Card", balanceCents = 250_000L, customOrder = 0),
            )
        val secondId =
            repository.upsertDebt(
                sampleDebt(name = "Auto Loan", balanceCents = 500_000L, customOrder = 1),
            )

        repository.logPayment(
            debtId = firstId,
            amountCents = 50_000L,
            isExtraPayment = true,
            note = "January payoff",
            paidAtEpochDay = 20_500L,
        )

        val updatedFirst =
            requireNotNull(database.debtDao().getById(firstId))
                .let { entity ->
                    sampleDebt(
                        id = entity.id,
                        name = "Sapphire Preferred",
                        balanceCents = entity.currentBalanceCents,
                        customOrder = entity.customOrder,
                    )
                }
        repository.upsertDebt(updatedFirst)
        repository.moveDebtOrder(debtId = secondId, moveUp = true)

        val orderedDebts = database.debtDao().getAll()
        assertEquals(listOf(secondId, firstId), orderedDebts.map { it.id })
        assertEquals("Sapphire Preferred", orderedDebts.last().name)
        assertEquals(200_000L, orderedDebts.last().currentBalanceCents)

        val payments = database.paymentDao().getAll()
        assertEquals(1, payments.size)
        assertEquals(firstId, payments.single().debtId)
        assertEquals(50_000L, payments.single().amountCents)
    }

    @Test
    fun restoreBackupPayload_filtersOrphanPaymentsAndNullsInvalidWindfallTargets() = runBlocking {
        val validDebt = sampleDebt(id = 10L, name = "Student Loan", balanceCents = 400_000L)
        val validPayment =
            PaymentRecord(
                id = 1L,
                debtId = 10L,
                amountCents = 25_000L,
                isExtraPayment = false,
                paidAtEpochDay = 20_501L,
                note = "Monthly",
            )
        val orphanPayment =
            PaymentRecord(
                id = 2L,
                debtId = 999L,
                amountCents = 15_000L,
                isExtraPayment = true,
                paidAtEpochDay = 20_502L,
                note = "Orphan",
            )
        val validWindfall =
            WindfallEvent(
                id = 1L,
                label = "Tax Refund",
                amountCents = 100_000L,
                monthOffset = 3,
                targetDebtId = 10L,
            )
        val invalidTargetWindfall =
            WindfallEvent(
                id = 2L,
                label = "Bonus",
                amountCents = 50_000L,
                monthOffset = 6,
                targetDebtId = 999L,
            )

        val restoredCount =
            repository.restoreBackupPayload(
                DebtThawBackupPayload(
                    schemaVersion = 1,
                    exportedAtEpochMillis = 1_767_225_600_000L,
                    debts = listOf(validDebt),
                    payments = listOf(validPayment, orphanPayment),
                    windfalls = listOf(validWindfall, invalidTargetWindfall),
                ),
            )

        assertEquals(1, restoredCount)
        assertEquals(listOf(10L), database.debtDao().getAll().map { it.id })

        val restoredPayments = database.paymentDao().getAll()
        assertEquals(1, restoredPayments.size)
        assertEquals(10L, restoredPayments.single().debtId)

        val restoredWindfalls = database.windfallDao().getAll().sortedBy { it.monthOffset }
        assertEquals(2, restoredWindfalls.size)
        assertEquals(10L, restoredWindfalls[0].targetDebtId)
        assertNull(restoredWindfalls[1].targetDebtId)
    }

    @Test
    fun restoreBackupPayload_rejectsUnsupportedSchemaVersionWithoutWipingData() = runBlocking {
        val existingId = repository.upsertDebt(sampleDebt(name = "Existing Card", balanceCents = 120_000L))
        val badPayload =
            DebtThawBackupPayload(
                schemaVersion = 2,
                exportedAtEpochMillis = 1_767_225_600_000L,
                debts = emptyList(),
                payments = emptyList(),
                windfalls = emptyList(),
            )

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                repository.restoreBackupPayload(badPayload)
            }
        }

        val remainingDebts = database.debtDao().getAll()
        assertEquals(1, remainingDebts.size)
        assertEquals(existingId, remainingDebts.single().id)
    }

    private fun sampleDebt(
        id: Long = 0L,
        name: String,
        balanceCents: Long,
        customOrder: Int = 0,
    ): DebtItem = DebtItem(
        id = id,
        name = name,
        category = DebtCategory.CREDIT_CARD,
        originalBalanceCents = balanceCents,
        currentBalanceCents = balanceCents,
        aprBasisPoints = 1899,
        minimumPaymentCents = 10_000L,
        customOrder = customOrder,
    )
}
