package io.appfactory.debtthaw.platform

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
    ): AdvisorPlan {
        val active = debts.filter { !it.isPaidOff }
        if (active.isEmpty()) {
            return AdvisorPlan(
                headline = "Zero active balances — your ledger is clear.",
                recommendedStrategy = PayoffStrategy.AVALANCHE,
                rationaleBullets =
                    listOf(
                        "Add a mortgage, auto loan, student loan, or credit card to generate a tailored plan.",
                    ),
                windfallAllocationTips =
                    listOf("Keep emergency reserves liquid before making extra principal prepayments."),
                nextAction = "Add your first debt account from the Ledger tab.",
                engineLabel = engineLabel,
            )
        }

        val highestApr = active.maxBy { it.aprBasisPoints }
        val smallestBalance = active.minBy { it.currentBalanceCents }
        val avDeltaCents = comparison.avalancheVsSnowballInterestDeltaCents
        val recommendAvalanche = avDeltaCents >= 15_000L || highestApr.aprBasisPoints >= 1500
        val recommended = if (recommendAvalanche) PayoffStrategy.AVALANCHE else PayoffStrategy.SNOWBALL

        val headline =
            if (recommendAvalanche) {
                "Avalanche saves ${CurrencyFormat.formatCents(avDeltaCents.coerceAtLeast(0L))} vs. Snowball"
            } else {
                "Snowball clears ${smallestBalance.name} fast with minimal interest tradeoff"
            }

        val bullets =
            buildList {
                add(
                    "Highest APR target: ${highestApr.name} at ${CurrencyFormat.formatApr(highestApr.aprBasisPoints)}" +
                        " (${CurrencyFormat.formatCents(highestApr.currentBalanceCents)} remaining).",
                )
                add(
                    "Fastest quick win: ${smallestBalance.name} with " +
                        "${CurrencyFormat.formatCents(smallestBalance.currentBalanceCents)} left.",
                )
                if (comparison.interestSavedVsBaselineCents > 0L) {
                    add(
                        "Your active plan already shaves " +
                            "${CurrencyFormat.formatMonthsDuration(comparison.monthsShavedVsBaseline)} and " +
                            "${CurrencyFormat.formatCents(comparison.interestSavedVsBaselineCents)} in interest.",
                    )
                }
                if (extraMonthlyCents == 0L) {
                    add("Even +$100/mo in extra rollover accelerates principal thaw meaningfully in the first year.")
                }
            }

        val windfallTips =
            buildList {
                if (windfalls.isEmpty()) {
                    add(
                        "Direct tax refunds or bonuses straight to ${highestApr.name} " +
                            "(${CurrencyFormat.formatApr(highestApr.aprBasisPoints)}) for guaranteed risk-free return.",
                    )
                } else {
                    val totalWf = windfalls.sumOf { it.amountCents }
                    add(
                        "${windfalls.size} scheduled windfall(s) totaling ${CurrencyFormat.formatCents(totalWf)} " +
                            "are compounding into your payoff horizon.",
                    )
                }
                val mortgages = active.filter { it.category.supportsBiweeklyDefault }
                if (mortgages.isNotEmpty()) {
                    add(
                        "Enabling bi-weekly acceleration on ${mortgages.first().name} adds one full extra " +
                            "principal payment per year automatically.",
                    )
                }
            }

        val nextAction =
            if (recommendAvalanche) {
                "Route extra payments to ${highestApr.name} first, then roll its " +
                    "${CurrencyFormat.formatCents(highestApr.minimumPaymentCents)} minimum forward."
            } else {
                "Clear ${smallestBalance.name} first to unlock " +
                    "${CurrencyFormat.formatCents(smallestBalance.minimumPaymentCents)}/mo of snowball momentum."
            }

        return AdvisorPlan(
            headline = headline,
            recommendedStrategy = recommended,
            rationaleBullets = bullets,
            windfallAllocationTips = windfallTips,
            nextAction = nextAction,
            engineLabel = engineLabel,
        )
    }
}
