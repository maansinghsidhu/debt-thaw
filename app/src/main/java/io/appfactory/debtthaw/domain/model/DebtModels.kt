package io.appfactory.debtthaw.domain.model

import androidx.annotation.StringRes
import io.appfactory.debtthaw.R
import kotlinx.serialization.Serializable
import java.time.YearMonth

@Serializable
enum class DebtCategory(val displayName: String, val supportsBiweeklyDefault: Boolean = false) {
    MORTGAGE("Mortgage", supportsBiweeklyDefault = true),
    AUTO_LOAN("Auto Loan", supportsBiweeklyDefault = true),
    STUDENT_LOAN("Student Loan"),
    CREDIT_CARD("Credit Card"),
    PERSONAL_LOAN("Personal Loan"),
    MEDICAL("Medical"),
    OTHER("Other"),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                MORTGAGE -> R.string.category_mortgage
                AUTO_LOAN -> R.string.category_auto_loan
                STUDENT_LOAN -> R.string.category_student_loan
                CREDIT_CARD -> R.string.category_credit_card
                PERSONAL_LOAN -> R.string.category_personal_loan
                MEDICAL -> R.string.category_medical
                OTHER -> R.string.category_other
            }
}

@Serializable
enum class PayoffStrategy(val displayName: String, val shortDescription: String) {
    SNOWBALL("Snowball", "Smallest balance first for fast momentum"),
    AVALANCHE("Avalanche", "Highest APR first to minimize total interest"),
    CUSTOM("Custom Order", "Your personal drag-ordered priority list"),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                SNOWBALL -> R.string.strategy_snowball
                AVALANCHE -> R.string.strategy_avalanche
                CUSTOM -> R.string.strategy_custom
            }

    @get:StringRes
    val descriptionRes: Int
        get() =
            when (this) {
                SNOWBALL -> R.string.strategy_snowball_desc
                AVALANCHE -> R.string.strategy_avalanche_desc
                CUSTOM -> R.string.strategy_custom_desc
            }
}

@Serializable
enum class ThemeMode(val displayName: String) {
    SYSTEM("System"),
    LIGHT("Frost Light"),
    DARK("Fjord Dark"),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                SYSTEM -> R.string.theme_system
                LIGHT -> R.string.theme_light
                DARK -> R.string.theme_dark
            }
}

@Serializable
data class DebtItem(
    val id: Long = 0L,
    val name: String,
    val category: DebtCategory,
    val originalBalanceCents: Long,
    val currentBalanceCents: Long,
    val aprBasisPoints: Int,
    val minimumPaymentCents: Long,
    val dueDayOfMonth: Int = 15,
    val customOrder: Int = 0,
    val biweeklyEnabled: Boolean = false,
    val notes: String = "",
    val createdAtEpochMillis: Long = 0L,
) {
    val principalPaidCents: Long
        get() = (originalBalanceCents - currentBalanceCents).coerceAtLeast(0L)

    val thawedFraction: Float
        get() =
            if (originalBalanceCents <= 0L) {
                if (currentBalanceCents <= 0L) 1f else 0f
            } else {
                (principalPaidCents.toDouble() / originalBalanceCents.toDouble()).toFloat().coerceIn(0f, 1f)
            }

    val isPaidOff: Boolean
        get() = currentBalanceCents <= 0L
}

@Serializable
data class PaymentRecord(
    val id: Long = 0L,
    val debtId: Long,
    val amountCents: Long,
    val isExtraPayment: Boolean = false,
    val paidAtEpochDay: Long,
    val note: String = "",
)

@Serializable
data class WindfallEvent(
    val id: Long = 0L,
    val label: String,
    val amountCents: Long,
    val monthOffset: Int,
    val targetDebtId: Long? = null,
)

data class SimulationConfig(
    val strategy: PayoffStrategy = PayoffStrategy.AVALANCHE,
    val extraMonthlyCents: Long = 0L,
    val windfalls: List<WindfallEvent> = emptyList(),
    val biweeklyBoostEnabled: Boolean = false,
    val startYearMonth: YearMonth = YearMonth.now(),
)

data class MonthlyAmortizationRow(
    val monthIndex: Int,
    val yearMonth: YearMonth,
    val totalPaymentCents: Long,
    val principalPaidCents: Long,
    val interestPaidCents: Long,
    val remainingBalanceCents: Long,
    val cumulativeInterestCents: Long,
    val paidOffDebtNames: List<String> = emptyList(),
)

data class PayoffSchedule(
    val strategy: PayoffStrategy,
    val monthsToPayoff: Int,
    val debtFreeDate: YearMonth,
    val totalInterestCents: Long,
    val totalPaidCents: Long,
    val startingBalanceCents: Long,
    val monthlyRows: List<MonthlyAmortizationRow>,
    val cappedAtMaxMonths: Boolean = false,
)

data class StrategyComparison(
    val baselineSchedule: PayoffSchedule,
    val snowballSchedule: PayoffSchedule,
    val avalancheSchedule: PayoffSchedule,
    val customSchedule: PayoffSchedule,
    val activeSchedule: PayoffSchedule,
    val interestSavedVsBaselineCents: Long,
    val monthsShavedVsBaseline: Int,
    val avalancheVsSnowballInterestDeltaCents: Long,
    val avalancheVsSnowballMonthsDelta: Int,
)

@Serializable
data class RefinanceInput(
    val currentBalanceCents: Long,
    val currentAprBasisPoints: Int,
    val remainingMonths: Int,
    val newAprBasisPoints: Int,
    val newTermMonths: Int,
    val closingCostsCents: Long,
)

data class RefinanceAnalysis(
    val currentMonthlyPaymentCents: Long,
    val newMonthlyPaymentCents: Long,
    val monthlySavingsCents: Long,
    val closingCostsCents: Long,
    val breakevenMonths: Int?,
    val currentRemainingInterestCents: Long,
    val newTotalInterestCents: Long,
    val lifetimeNetSavingsCents: Long,
    val isWorthwhile: Boolean,
)

data class MilestoneBadge(
    val id: String,
    val title: String,
    val subtitle: String,
    val unlocked: Boolean,
    val progressFraction: Float,
)

@Serializable
data class DebtThawBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtEpochMillis: Long,
    val debts: List<DebtItem>,
    val payments: List<PaymentRecord>,
    val windfalls: List<WindfallEvent>,
)
