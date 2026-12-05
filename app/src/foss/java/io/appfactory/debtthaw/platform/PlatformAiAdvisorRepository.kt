package io.appfactory.debtthaw.platform

import android.content.Context
import io.appfactory.debtthaw.R
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.StrategyComparison
import io.appfactory.debtthaw.domain.model.WindfallEvent

/**
 * 100% offline deterministic Smart Heuristic Debt-Freedom Strategist for FOSS builds.
 * Contains zero Firebase, GMS, or network imports.
 */
class PlatformAiAdvisorRepository(private val context: Context) : AiAdvisorRepository {
    override val engineDescription: String
        get() = AppLocaleManager.wrapContext(context).getString(R.string.ai_engine_foss)

    override suspend fun generateStrategyPlan(
        debts: List<DebtItem>,
        comparison: StrategyComparison,
        extraMonthlyCents: Long,
        windfalls: List<WindfallEvent>,
    ): Result<AdvisorPlan> = Result.success(
        OfflineDebtStrategist.buildPlan(
            StrategistInput(
                debts = debts,
                comparison = comparison,
                extraMonthlyCents = extraMonthlyCents,
                windfalls = windfalls,
                engineLabel = engineDescription,
                context = context,
            ),
        ),
    )
}
