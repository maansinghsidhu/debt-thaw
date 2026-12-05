package io.appfactory.debtthaw.platform

import android.content.Context
import androidx.annotation.StringRes
import io.appfactory.debtthaw.R
import io.appfactory.debtthaw.domain.engine.CurrencyFormat
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.PayoffStrategy
import io.appfactory.debtthaw.domain.model.StrategyComparison
import io.appfactory.debtthaw.domain.model.WindfallEvent

data class AdvisorPlan(
    val headline: String,
    val recommendedStrategy: PayoffStrategy,
    val rationaleBullets: List<String>,
    val windfallAllocationTips: List<String>,
    val nextAction: String,
    val engineLabel: String,
)

/**
 * Pro-tier AI Debt-Freedom Strategist abstraction.
 * - `src/play/`: Firebase AI Logic (Gemini) with automatic deterministic local preview fallback
 *   when `google-services.json` is unprovisioned or offline.
 * - `src/foss/`: 100% offline deterministic rule-based Smart Heuristic Engine (zero GMS/Firebase).
 */
interface AiAdvisorRepository {
    val engineDescription: String

    suspend fun generateStrategyPlan(
        debts: List<DebtItem>,
        comparison: StrategyComparison,
        extraMonthlyCents: Long,
        windfalls: List<WindfallEvent>,
    ): Result<AdvisorPlan>
}

data class StrategistInput(
    val debts: List<DebtItem>,
    val comparison: StrategyComparison,
    val extraMonthlyCents: Long,
    val windfalls: List<WindfallEvent>,
    val engineLabel: String,
    val context: Context? = null,
)

/**
 * Deterministic 100% offline rule-based strategist used directly in FOSS builds
 * and as an instant offline/unprovisioned fallback in Play builds.
 */
object OfflineDebtStrategist {
    fun buildPlan(
        debts: List<DebtItem>,
        comparison: StrategyComparison,
        extraMonthlyCents: Long,
        windfalls: List<WindfallEvent>,
        engineLabel: String,
    ): AdvisorPlan = buildPlan(
        StrategistInput(
            debts = debts,
            comparison = comparison,
            extraMonthlyCents = extraMonthlyCents,
            windfalls = windfalls,
            engineLabel = engineLabel,
        ),
    )

    fun buildPlan(input: StrategistInput): AdvisorPlan {
        val localized = input.context?.let { AppLocaleManager.wrapContext(it) }
        val active = input.debts.filter { !it.isPaidOff }
        if (active.isEmpty()) {
            return buildEmptyPlan(localized, input.engineLabel)
        }

        val highestApr = active.maxBy { it.aprBasisPoints }
        val smallestBalance = active.minBy { it.currentBalanceCents }
        val avDeltaCents = input.comparison.avalancheVsSnowballInterestDeltaCents
        val recommendAvalanche = avDeltaCents >= 15_000L || highestApr.aprBasisPoints >= 1500
        val recommended = if (recommendAvalanche) PayoffStrategy.AVALANCHE else PayoffStrategy.SNOWBALL

        val headline =
            if (recommendAvalanche) {
                str(
                    localized,
                    R.string.ai_plan_headline_avalanche,
                    "Avalanche saves %1\$s vs. Snowball",
                    CurrencyFormat.formatCents(avDeltaCents.coerceAtLeast(0L)),
                )
            } else {
                str(
                    localized,
                    R.string.ai_plan_headline_snowball,
                    "Snowball clears %1\$s fast with minimal interest tradeoff",
                    smallestBalance.name,
                )
            }
        val nextAction =
            if (recommendAvalanche) {
                str(
                    localized,
                    R.string.ai_plan_next_avalanche,
                    "Route extra payments to %1\$s first, then roll its %2\$s minimum forward.",
                    highestApr.name,
                    CurrencyFormat.formatCents(highestApr.minimumPaymentCents),
                )
            } else {
                str(
                    localized,
                    R.string.ai_plan_next_snowball,
                    "Clear %1\$s first to unlock %2\$s/mo of snowball momentum.",
                    smallestBalance.name,
                    CurrencyFormat.formatCents(smallestBalance.minimumPaymentCents),
                )
            }

        return AdvisorPlan(
            headline = headline,
            recommendedStrategy = recommended,
            rationaleBullets = buildRationaleBullets(
                localized = localized,
                highestApr = highestApr,
                smallestBalance = smallestBalance,
                comparison = input.comparison,
                extraMonthlyCents = input.extraMonthlyCents,
            ),
            windfallAllocationTips = buildWindfallTips(localized, active, highestApr, input.windfalls),
            nextAction = nextAction,
            engineLabel = input.engineLabel,
        )
    }

    private fun buildEmptyPlan(localized: Context?, engineLabel: String): AdvisorPlan = AdvisorPlan(
        headline = str(
            localized,
            R.string.ai_plan_empty_headline,
            "Zero active balances — your ledger is clear.",
        ),
        recommendedStrategy = PayoffStrategy.AVALANCHE,
        rationaleBullets =
        listOf(
            str(
                localized,
                R.string.ai_plan_empty_bullet,
                "Add a mortgage, auto loan, student loan, or credit card to generate a plan.",
            ),
        ),
        windfallAllocationTips =
        listOf(
            str(
                localized,
                R.string.ai_plan_empty_tip,
                "Keep emergency reserves liquid before making extra principal prepayments.",
            ),
        ),
        nextAction = str(
            localized,
            R.string.ai_plan_empty_next,
            "Add your first debt account from the Ledger tab.",
        ),
        engineLabel = engineLabel,
    )

    private fun buildRationaleBullets(
        localized: Context?,
        highestApr: DebtItem,
        smallestBalance: DebtItem,
        comparison: StrategyComparison,
        extraMonthlyCents: Long,
    ): List<String> = buildList {
        add(
            str(
                localized,
                R.string.ai_plan_bullet_highest_apr,
                "Highest APR target: %1\$s at %2\$s (%3\$s remaining).",
                highestApr.name,
                CurrencyFormat.formatApr(highestApr.aprBasisPoints),
                CurrencyFormat.formatCents(highestApr.currentBalanceCents),
            ),
        )
        add(
            str(
                localized,
                R.string.ai_plan_bullet_quick_win,
                "Fastest quick win: %1\$s with %2\$s left.",
                smallestBalance.name,
                CurrencyFormat.formatCents(smallestBalance.currentBalanceCents),
            ),
        )
        if (comparison.interestSavedVsBaselineCents > 0L) {
            add(
                str(
                    localized,
                    R.string.ai_plan_bullet_shaves,
                    "Active plan shaves %1\$s and %2\$s in interest.",
                    localizedDuration(localized, comparison.monthsShavedVsBaseline),
                    CurrencyFormat.formatCents(comparison.interestSavedVsBaselineCents),
                ),
            )
        }
        if (extraMonthlyCents == 0L) {
            add(
                str(
                    localized,
                    R.string.ai_plan_bullet_extra_hint,
                    "Even +\$100/mo in extra rollover accelerates principal thaw meaningfully in year one.",
                ),
            )
        }
    }

    private fun buildWindfallTips(
        localized: Context?,
        active: List<DebtItem>,
        highestApr: DebtItem,
        windfalls: List<WindfallEvent>,
    ): List<String> = buildList {
        if (windfalls.isEmpty()) {
            add(
                str(
                    localized,
                    R.string.ai_plan_tip_windfall_empty,
                    "Direct tax refunds or bonuses to %1\$s (%2\$s) for guaranteed risk-free return.",
                    highestApr.name,
                    CurrencyFormat.formatApr(highestApr.aprBasisPoints),
                ),
            )
        } else {
            val totalWf = windfalls.sumOf { it.amountCents }
            add(
                str(
                    localized,
                    R.string.ai_plan_tip_windfall_scheduled,
                    "%1\$d scheduled windfall(s) totaling %2\$s are compounding into your payoff horizon.",
                    windfalls.size,
                    CurrencyFormat.formatCents(totalWf),
                ),
            )
        }
        active.firstOrNull { it.category.supportsBiweeklyDefault }?.let { loan ->
            add(
                str(
                    localized,
                    R.string.ai_plan_tip_biweekly,
                    "Bi-weekly acceleration on %1\$s adds one full extra principal payment per year.",
                    loan.name,
                ),
            )
        }
    }

    private fun localizedDuration(localized: Context?, months: Int): String {
        if (localized == null) return CurrencyFormat.formatMonthsDuration(months)
        if (months <= 0) return localized.getString(R.string.duration_debt_free)
        val years = months / 12
        val remMonths = months % 12
        return when {
            years > 0 && remMonths > 0 -> localized.getString(R.string.duration_years_months, years, remMonths)
            years > 0 -> localized.getString(R.string.duration_years, years)
            else -> localized.getString(R.string.duration_months, remMonths)
        }
    }

    private fun str(context: Context?, @StringRes resId: Int, fallback: String, vararg args: Any): String =
        context?.getString(resId, *args) ?: fallback.format(java.util.Locale.US, *args)
}
