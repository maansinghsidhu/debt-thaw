package io.appfactory.debtthaw.domain.engine

import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.MilestoneBadge
import io.appfactory.debtthaw.domain.model.PaymentRecord

object MilestoneEngine {
    fun computeThawedFraction(debts: List<DebtItem>): Float {
        val totalOriginal =
            debts.fold(0L) { sum, item ->
                val clampedCurrent = item.currentBalanceCents.coerceIn(0L, AmortizationEngine.MAX_BALANCE_CENTS)
                val clampedOriginal =
                    item.originalBalanceCents.coerceIn(clampedCurrent, AmortizationEngine.MAX_BALANCE_CENTS)
                AmortizationEngine.safeAdd(sum, clampedOriginal)
            }
        val totalCurrent =
            debts.fold(0L) { sum, item ->
                AmortizationEngine.safeAdd(
                    sum,
                    item.currentBalanceCents.coerceIn(0L, AmortizationEngine.MAX_BALANCE_CENTS),
                )
            }
        if (totalOriginal <= 0L) return 0f
        val paid = AmortizationEngine.safeSubtract(totalOriginal, totalCurrent).coerceAtLeast(0L)
        return (paid.toDouble() / totalOriginal.toDouble()).toFloat().coerceIn(0f, 1f)
    }

    fun computeMilestones(debts: List<DebtItem>, payments: List<PaymentRecord>): List<MilestoneBadge> {
        val thawed = computeThawedFraction(debts)
        val paidOffCount = debts.count { it.isPaidOff }
        val allPaidOff = debts.isNotEmpty() && debts.all { it.isPaidOff }

        return listOf(
            MilestoneBadge(
                id = "first_payment",
                title = "First Thaw",
                subtitle = "Log your first payment",
                unlocked = payments.isNotEmpty(),
                progressFraction = if (payments.isNotEmpty()) 1f else 0f,
            ),
            MilestoneBadge(
                id = "ten_percent",
                title = "10% Melted",
                subtitle = "Clear 10% of total principal",
                unlocked = thawed >= 0.10f,
                progressFraction = (thawed / 0.10f).coerceIn(0f, 1f),
            ),
            MilestoneBadge(
                id = "quarter_thaw",
                title = "Quarter Summit",
                subtitle = "Clear 25% of total principal",
                unlocked = thawed >= 0.25f,
                progressFraction = (thawed / 0.25f).coerceIn(0f, 1f),
            ),
            MilestoneBadge(
                id = "first_cleared",
                title = "First Account Zeroed",
                subtitle = "Pay off 1 complete debt",
                unlocked = paidOffCount >= 1,
                progressFraction = if (paidOffCount >= 1) 1f else thawed,
            ),
            MilestoneBadge(
                id = "halfway",
                title = "Halfway Horizon",
                subtitle = "Clear 50% of total principal",
                unlocked = thawed >= 0.50f,
                progressFraction = (thawed / 0.50f).coerceIn(0f, 1f),
            ),
            MilestoneBadge(
                id = "debt_free",
                title = "Glacier Clear",
                subtitle = "Reach $0.00 across all debts",
                unlocked = allPaidOff,
                progressFraction = if (allPaidOff) 1f else thawed,
            ),
        )
    }
}
