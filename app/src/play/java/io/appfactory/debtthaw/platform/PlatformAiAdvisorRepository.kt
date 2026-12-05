package io.appfactory.debtthaw.platform

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import io.appfactory.debtthaw.R
import io.appfactory.debtthaw.domain.engine.CurrencyFormat
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.StrategyComparison
import io.appfactory.debtthaw.domain.model.WindfallEvent

/**
 * Play-flavor AI Debt-Freedom Strategist powered by Firebase AI Logic (Gemini).
 * Automatically falls back to [OfflineDebtStrategist] when `google-services.json` is
 * not provisioned yet or when the device is offline.
 */
class PlatformAiAdvisorRepository(private val context: Context) : AiAdvisorRepository {
    private val isFirebaseReady: Boolean
        get() = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    override val engineDescription: String
        get() {
            val localized = AppLocaleManager.wrapContext(context)
            return if (isFirebaseReady) {
                localized.getString(R.string.ai_engine_play_gemini)
            } else {
                localized.getString(R.string.ai_engine_play_fallback)
            }
        }

    override suspend fun generateStrategyPlan(
        debts: List<DebtItem>,
        comparison: StrategyComparison,
        extraMonthlyCents: Long,
        windfalls: List<WindfallEvent>,
    ): Result<AdvisorPlan> {
        val localized = AppLocaleManager.wrapContext(context)
        val fallbackLabel = localized.getString(R.string.ai_engine_play_fallback)
        val fallback =
            OfflineDebtStrategist.buildPlan(
                StrategistInput(
                    debts = debts,
                    comparison = comparison,
                    extraMonthlyCents = extraMonthlyCents,
                    windfalls = windfalls,
                    engineLabel = fallbackLabel,
                    context = localized,
                ),
            )
        if (!isFirebaseReady || debts.none { !it.isPaidOff }) {
            return Result.success(fallback)
        }

        return runCatching {
            val model = Firebase.ai.generativeModel(MODEL_NAME)
            val prompt = buildPrompt(debts, comparison, extraMonthlyCents, windfalls)
            val response = model.generateContent(prompt)
            val text = response.text?.trim().orEmpty()
            if (text.isBlank()) {
                fallback
            } else {
                val lines =
                    text
                        .lines()
                        .map {
                            it
                                .trim()
                                .removePrefix("-")
                                .removePrefix("*")
                                .trim()
                        }.filter { it.isNotBlank() }
                fallback.copy(
                    headline = lines.firstOrNull()?.take(110) ?: fallback.headline,
                    rationaleBullets = lines.drop(1).take(3).ifEmpty { fallback.rationaleBullets },
                    nextAction = lines.lastOrNull()?.take(140) ?: fallback.nextAction,
                    engineLabel = localized.getString(R.string.ai_engine_play_gemini_model, MODEL_NAME),
                )
            }
        }.recover { fallback }
    }

    private fun buildPrompt(
        debts: List<DebtItem>,
        comparison: StrategyComparison,
        extraMonthlyCents: Long,
        windfalls: List<WindfallEvent>,
    ): String {
        val summary =
            debts.filter { !it.isPaidOff }.joinToString("; ") { d ->
                "${d.name}: bal=${CurrencyFormat.formatCents(d.currentBalanceCents)}, " +
                    "apr=${CurrencyFormat.formatApr(d.aprBasisPoints)}, " +
                    "min=${CurrencyFormat.formatCents(d.minimumPaymentCents)}"
            }
        return "You are a concise personal debt payoff strategist. " +
            "Debts: $summary. Extra monthly budget: ${CurrencyFormat.formatCents(extraMonthlyCents)}. " +
            "Windfalls count: ${windfalls.size}. " +
            "Snowball interest: ${CurrencyFormat.formatCents(comparison.snowballSchedule.totalInterestCents)} " +
            "(${comparison.snowballSchedule.monthsToPayoff}m). " +
            "Avalanche interest: ${CurrencyFormat.formatCents(comparison.avalancheSchedule.totalInterestCents)} " +
            "(${comparison.avalancheSchedule.monthsToPayoff}m). " +
            "Reply in 4 concise bullet lines: headline, Snowball vs Avalanche tradeoff, " +
            "windfall allocation tip, and next step."
    }

    private companion object {
        const val MODEL_NAME = "gemini-3.5-flash-lite"
    }
}
