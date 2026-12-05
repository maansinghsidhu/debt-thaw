package io.appfactory.debtthaw.data.repository

import io.appfactory.debtthaw.data.local.DebtEntity
import io.appfactory.debtthaw.data.local.PaymentEntity
import io.appfactory.debtthaw.data.local.WindfallEntity
import io.appfactory.debtthaw.domain.engine.AmortizationEngine
import io.appfactory.debtthaw.domain.model.DebtCategory
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.PaymentRecord
import io.appfactory.debtthaw.domain.model.WindfallEvent

internal fun DebtEntity.toDomain(): DebtItem {
    val clampedCurrent = currentBalanceCents.coerceIn(0L, AmortizationEngine.MAX_BALANCE_CENTS)
    val clampedOriginal = originalBalanceCents.coerceIn(clampedCurrent, AmortizationEngine.MAX_BALANCE_CENTS)
    return DebtItem(
        id = id,
        name = name,
        category = runCatching { DebtCategory.valueOf(category) }.getOrDefault(DebtCategory.OTHER),
        originalBalanceCents = clampedOriginal,
        currentBalanceCents = clampedCurrent,
        aprBasisPoints = aprBasisPoints.coerceIn(0, AmortizationEngine.MAX_APR_BASIS_POINTS),
        minimumPaymentCents = minimumPaymentCents.coerceIn(0L, AmortizationEngine.MAX_BALANCE_CENTS),
        dueDayOfMonth = dueDayOfMonth.coerceIn(1, 28),
        customOrder = customOrder,
        biweeklyEnabled = biweeklyEnabled,
        notes = notes,
        createdAtEpochMillis = createdAtEpochMillis,
    )
}

internal fun DebtItem.toEntity(): DebtEntity {
    val clampedCurrent = currentBalanceCents.coerceIn(0L, AmortizationEngine.MAX_BALANCE_CENTS)
    val clampedOriginal = originalBalanceCents.coerceIn(clampedCurrent, AmortizationEngine.MAX_BALANCE_CENTS)
    return DebtEntity(
        id = id.coerceAtLeast(0L),
        name = name.trim(),
        category = category.name,
        originalBalanceCents = clampedOriginal,
        currentBalanceCents = clampedCurrent,
        aprBasisPoints = aprBasisPoints.coerceIn(0, AmortizationEngine.MAX_APR_BASIS_POINTS),
        minimumPaymentCents = minimumPaymentCents.coerceIn(0L, AmortizationEngine.MAX_BALANCE_CENTS),
        dueDayOfMonth = dueDayOfMonth.coerceIn(1, 28),
        customOrder = customOrder,
        biweeklyEnabled = biweeklyEnabled,
        notes = notes.trim(),
        createdAtEpochMillis = if (createdAtEpochMillis > 0L) createdAtEpochMillis else System.currentTimeMillis(),
    )
}

internal fun PaymentEntity.toDomain(): PaymentRecord = PaymentRecord(
    id = id,
    debtId = debtId,
    amountCents = amountCents.coerceIn(0L, AmortizationEngine.MAX_BALANCE_CENTS),
    isExtraPayment = isExtraPayment,
    paidAtEpochDay = paidAtEpochDay,
    note = note,
)

internal fun PaymentRecord.toEntity(): PaymentEntity = PaymentEntity(
    id = id.coerceAtLeast(0L),
    debtId = debtId.coerceAtLeast(0L),
    amountCents = amountCents.coerceIn(0L, AmortizationEngine.MAX_BALANCE_CENTS),
    isExtraPayment = isExtraPayment,
    paidAtEpochDay = paidAtEpochDay,
    note = note.trim(),
)

internal fun WindfallEntity.toDomain(): WindfallEvent = WindfallEvent(
    id = id,
    label = label,
    amountCents = amountCents.coerceIn(0L, AmortizationEngine.MAX_BALANCE_CENTS),
    monthOffset = monthOffset.coerceIn(1, AmortizationEngine.MAX_MONTHS),
    targetDebtId = targetDebtId,
)

internal fun WindfallEvent.toEntity(): WindfallEntity = WindfallEntity(
    id = id.coerceAtLeast(0L),
    label = label.trim(),
    amountCents = amountCents.coerceIn(0L, AmortizationEngine.MAX_BALANCE_CENTS),
    monthOffset = monthOffset.coerceIn(1, AmortizationEngine.MAX_MONTHS),
    targetDebtId = targetDebtId?.takeIf { it > 0L },
)
