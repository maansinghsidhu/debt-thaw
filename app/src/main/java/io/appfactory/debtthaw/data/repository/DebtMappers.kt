package io.appfactory.debtthaw.data.repository

import io.appfactory.debtthaw.data.local.DebtEntity
import io.appfactory.debtthaw.data.local.PaymentEntity
import io.appfactory.debtthaw.data.local.WindfallEntity
import io.appfactory.debtthaw.domain.model.DebtCategory
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.PaymentRecord
import io.appfactory.debtthaw.domain.model.WindfallEvent

internal fun DebtEntity.toDomain(): DebtItem =
    DebtItem(
        id = id,
        name = name,
        category = runCatching { DebtCategory.valueOf(category) }.getOrDefault(DebtCategory.OTHER),
        originalBalanceCents = originalBalanceCents,
        currentBalanceCents = currentBalanceCents,
        aprBasisPoints = aprBasisPoints,
        minimumPaymentCents = minimumPaymentCents,
        dueDayOfMonth = dueDayOfMonth,
        customOrder = customOrder,
        biweeklyEnabled = biweeklyEnabled,
        notes = notes,
        createdAtEpochMillis = createdAtEpochMillis,
    )

internal fun DebtItem.toEntity(): DebtEntity =
    DebtEntity(
        id = id,
        name = name.trim(),
        category = category.name,
        originalBalanceCents = originalBalanceCents.coerceAtLeast(currentBalanceCents),
        currentBalanceCents = currentBalanceCents.coerceAtLeast(0L),
        aprBasisPoints = aprBasisPoints.coerceIn(0, 10_000),
        minimumPaymentCents = minimumPaymentCents.coerceAtLeast(0L),
        dueDayOfMonth = dueDayOfMonth.coerceIn(1, 28),
        customOrder = customOrder,
        biweeklyEnabled = biweeklyEnabled,
        notes = notes.trim(),
        createdAtEpochMillis = if (createdAtEpochMillis > 0L) createdAtEpochMillis else System.currentTimeMillis(),
    )

internal fun PaymentEntity.toDomain(): PaymentRecord =
    PaymentRecord(
        id = id,
        debtId = debtId,
        amountCents = amountCents,
        isExtraPayment = isExtraPayment,
        paidAtEpochDay = paidAtEpochDay,
        note = note,
    )

internal fun PaymentRecord.toEntity(): PaymentEntity =
    PaymentEntity(
        id = id,
        debtId = debtId,
        amountCents = amountCents,
        isExtraPayment = isExtraPayment,
        paidAtEpochDay = paidAtEpochDay,
        note = note,
    )

internal fun WindfallEntity.toDomain(): WindfallEvent =
    WindfallEvent(
        id = id,
        label = label,
        amountCents = amountCents,
        monthOffset = monthOffset,
        targetDebtId = targetDebtId,
    )

internal fun WindfallEvent.toEntity(): WindfallEntity =
    WindfallEntity(
        id = id,
        label = label.trim(),
        amountCents = amountCents.coerceAtLeast(0L),
        monthOffset = monthOffset.coerceIn(1, 600),
        targetDebtId = targetDebtId,
    )
