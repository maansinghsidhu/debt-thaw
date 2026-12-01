package io.appfactory.debtthaw.platform

import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.StrategyComparison
import io.appfactory.debtthaw.domain.model.WindfallEvent

/**
 * 100% offline deterministic Smart Heuristic Debt-Freedom Strategist for FOSS builds.
 * Contains zero Firebase, GMS, or network imports.
 */
class PlatformAiAdvisorRepository : AiAdvisorRepository {
    override val engineDescription: String = "Offline Smart Heuristic Engine (FOSS)"

    override suspend fun generateStrategyPlan(
        debts: List<DebtItem>,
        comparison: StrategyComparison,
        extraMonthlyCents: Long,
        windfalls: List<WindfallEvent>,
    ): Result<AdvisorPlan> =
        Result.success(
            OfflineDebtStrategist.buildPlan(
                debts = debts,
                comparison = comparison,
                extraMonthlyCents = extraMonthlyCents,
                windfalls = windfalls,
                engineLabel = engineDescription,
            ),
        )
}
