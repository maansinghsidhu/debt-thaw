package io.appfactory.debtthaw.data.repository

import androidx.room.withTransaction
import io.appfactory.debtthaw.data.local.DebtThawDatabase
import io.appfactory.debtthaw.data.local.PaymentEntity
import io.appfactory.debtthaw.domain.engine.AmortizationEngine
import io.appfactory.debtthaw.domain.engine.ExportFormatter
import io.appfactory.debtthaw.domain.engine.VaultCryptoEngine
import io.appfactory.debtthaw.domain.model.DebtCategory
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.DebtThawBackupPayload
import io.appfactory.debtthaw.domain.model.PaymentRecord
import io.appfactory.debtthaw.domain.model.WindfallEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class DebtThawRepository(private val database: DebtThawDatabase) {
    private val debtDao = database.debtDao()
    private val paymentDao = database.paymentDao()
    private val windfallDao = database.windfallDao()

    val debts: Flow<List<DebtItem>> = debtDao.observeAll().map { list -> list.map { it.toDomain() } }
    val payments: Flow<List<PaymentRecord>> = paymentDao.observeAll().map { list -> list.map { it.toDomain() } }
    val windfalls: Flow<List<WindfallEvent>> = windfallDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun upsertDebt(debt: DebtItem): Long = debtDao.upsert(debt.toEntity())

    suspend fun deleteDebt(debtId: Long) {
        debtDao.deleteById(debtId)
    }

    suspend fun logPayment(
        debtId: Long,
        amountCents: Long,
        isExtraPayment: Boolean,
        note: String = "",
        paidAtEpochDay: Long = LocalDate.now().toEpochDay(),
    ) {
        val safeAmount = amountCents.coerceIn(0L, AmortizationEngine.MAX_BALANCE_CENTS)
        if (safeAmount == 0L) return
        database.withTransaction {
            val existing = debtDao.getById(debtId) ?: return@withTransaction
            paymentDao.insert(
                PaymentEntity(
                    debtId = debtId,
                    amountCents = safeAmount,
                    isExtraPayment = isExtraPayment,
                    paidAtEpochDay = paidAtEpochDay,
                    note = note.trim(),
                ),
            )
            val updatedBalance = (existing.currentBalanceCents - safeAmount).coerceAtLeast(0L)
            debtDao.update(existing.copy(currentBalanceCents = updatedBalance))
        }
    }

    suspend fun upsertWindfall(windfall: WindfallEvent): Long = windfallDao.upsert(windfall.toEntity())

    suspend fun deleteWindfall(windfallId: Long) {
        windfallDao.deleteById(windfallId)
    }

    suspend fun moveDebtOrder(debtId: Long, moveUp: Boolean) {
        database.withTransaction {
            val current = debtDao.getAll().toMutableList()
            val index = current.indexOfFirst { it.id == debtId }
            if (index == -1) return@withTransaction
            val targetIndex = if (moveUp) index - 1 else index + 1
            if (targetIndex !in current.indices) return@withTransaction
            val moved = current.removeAt(index)
            current.add(targetIndex, moved)
            debtDao.upsertAll(current.mapIndexed { idx, entity -> entity.copy(customOrder = idx) })
        }
    }

    suspend fun loadSamplePortfolio() {
        val now = System.currentTimeMillis()
        val samples =
            listOf(
                DebtItem(
                    name = "Sapphire Rewards Card",
                    category = DebtCategory.CREDIT_CARD,
                    originalBalanceCents = 420_000L,
                    currentBalanceCents = 345_000L,
                    aprBasisPoints = 2299,
                    minimumPaymentCents = 11_500L,
                    dueDayOfMonth = 12,
                    customOrder = 0,
                    notes = "High-APR revolving card",
                    createdAtEpochMillis = now,
                ),
                DebtItem(
                    name = "Federal Student Loan",
                    category = DebtCategory.STUDENT_LOAN,
                    originalBalanceCents = 1_450_000L,
                    currentBalanceCents = 1_120_000L,
                    aprBasisPoints = 545,
                    minimumPaymentCents = 16_500L,
                    dueDayOfMonth = 18,
                    customOrder = 1,
                    notes = "Fixed-rate unsubsidized",
                    createdAtEpochMillis = now,
                ),
                DebtItem(
                    name = "Compact Hybrid Auto",
                    category = DebtCategory.AUTO_LOAN,
                    originalBalanceCents = 2_100_000L,
                    currentBalanceCents = 1_480_000L,
                    aprBasisPoints = 690,
                    minimumPaymentCents = 38_500L,
                    dueDayOfMonth = 24,
                    customOrder = 2,
                    biweeklyEnabled = true,
                    notes = "60-month dealer note",
                    createdAtEpochMillis = now,
                ),
            )
        debtDao.upsertAll(samples.map { it.toEntity() })
    }

    suspend fun buildBackupPayload(): DebtThawBackupPayload = DebtThawBackupPayload(
        schemaVersion = 1,
        exportedAtEpochMillis = System.currentTimeMillis(),
        debts = debtDao.getAll().map { it.toDomain() },
        payments = paymentDao.getAll().map { it.toDomain() },
        windfalls = windfallDao.getAll().map { it.toDomain() },
    )

    suspend fun restoreBackupPayload(payload: DebtThawBackupPayload): Int {
        require(payload.schemaVersion == 1) {
            "Unsupported backup schema version: ${payload.schemaVersion}"
        }
        database.withTransaction {
            paymentDao.deleteAll()
            windfallDao.deleteAll()
            debtDao.deleteAll()
            val idMap = mutableMapOf<Long, Long>()
            val validDebtIds = mutableSetOf<Long>()
            for (debt in payload.debts) {
                val originalId = debt.id
                val entity = debt.toEntity()
                val insertedId = debtDao.upsert(entity)
                val resolvedId = if (insertedId > 0L) insertedId else entity.id
                if (resolvedId > 0L) {
                    validDebtIds.add(resolvedId)
                    if (originalId > 0L) {
                        idMap[originalId] = resolvedId
                    }
                }
            }
            val validPayments =
                payload.payments.mapNotNull { payment ->
                    val mappedDebtId = idMap[payment.debtId] ?: payment.debtId.takeIf { it in validDebtIds }
                    if (mappedDebtId == null || mappedDebtId !in validDebtIds) {
                        null
                    } else {
                        payment.copy(id = payment.id.coerceAtLeast(0L), debtId = mappedDebtId).toEntity()
                    }
                }
            if (validPayments.isNotEmpty()) {
                paymentDao.insertAll(validPayments)
            }
            val sanitizedWindfalls =
                payload.windfalls.map { wf ->
                    val mappedTarget =
                        wf.targetDebtId?.let { target ->
                            idMap[target] ?: target.takeIf { it in validDebtIds }
                        }
                    wf.copy(id = wf.id.coerceAtLeast(0L), targetDebtId = mappedTarget).toEntity()
                }
            if (sanitizedWindfalls.isNotEmpty()) {
                windfallDao.upsertAll(sanitizedWindfalls)
            }
        }
        return payload.debts.size
    }

    suspend fun clearAllLocalData() {
        database.withTransaction {
            paymentDao.deleteAll()
            windfallDao.deleteAll()
            debtDao.deleteAll()
        }
    }
}

suspend fun DebtThawRepository.exportEncryptedBackup(passphrase: String): Result<String> = runCatching {
    val payload = buildBackupPayload()
    VaultCryptoEngine.encrypt(ExportFormatter.encodeBackupJson(payload), passphrase)
}

suspend fun DebtThawRepository.restoreEncryptedBackup(envelope: String, passphrase: String): Result<Int> = runCatching {
    val decrypted = VaultCryptoEngine.decrypt(envelope, passphrase)
    val payload = ExportFormatter.decodeBackupJson(decrypted)
    restoreBackupPayload(payload)
}
