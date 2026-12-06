package io.appfactory.debtthaw.ui.state

import io.appfactory.debtthaw.data.preferences.UserPreferences
import io.appfactory.debtthaw.domain.engine.AmortizationEngine
import io.appfactory.debtthaw.domain.engine.RefinanceAnalyzer
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.MilestoneBadge
import io.appfactory.debtthaw.domain.model.PaymentRecord
import io.appfactory.debtthaw.domain.model.PayoffStrategy
import io.appfactory.debtthaw.domain.model.RefinanceAnalysis
import io.appfactory.debtthaw.domain.model.RefinanceInput
import io.appfactory.debtthaw.domain.model.SimulationConfig
import io.appfactory.debtthaw.domain.model.StrategyComparison
import io.appfactory.debtthaw.domain.model.WindfallEvent
import io.appfactory.debtthaw.platform.AccountState
import io.appfactory.debtthaw.platform.AdvisorPlan
import io.appfactory.debtthaw.platform.AppTier
import io.appfactory.debtthaw.platform.AuthCapabilities
import io.appfactory.debtthaw.platform.AuthProviderKind
import io.appfactory.debtthaw.platform.BillingCatalogState
import io.appfactory.debtthaw.platform.BillingPlanOption
import io.appfactory.debtthaw.platform.CloudSyncStatus
import io.appfactory.debtthaw.platform.EntitlementSource
import kotlinx.serialization.Serializable

@Serializable
data class ReauthPromptState(val providerKind: AuthProviderKind, val email: String, val message: String)

data class DebtThawUiState(
    val debts: List<DebtItem> = emptyList(),
    val payments: List<PaymentRecord> = emptyList(),
    val windfalls: List<WindfallEvent> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val tier: AppTier = AppTier.FREE,
    val entitlementSource: EntitlementSource = EntitlementSource.DEFAULT_FREE,
    val selectedBillingPlan: BillingPlanOption = BillingPlanOption.YEARLY,
    val billingCatalog: BillingCatalogState = BillingCatalogState(),
    val isBillingLive: Boolean = false,
    val accountState: AccountState = AccountState.SignedOut,
    val authCapabilities: AuthCapabilities =
        AuthCapabilities(
            isCloudAuthSupported = false,
            isEmailAuthSupported = false,
            isLiveFirebaseConfigured = false,
            providerLabel = "100% Offline",
        ),
    val cloudSyncStatus: CloudSyncStatus = CloudSyncStatus(),
    val isAuthBusy: Boolean = false,
    val authErrorMessage: String? = null,
    val authSuccessTick: Int = 0,
    val passwordResetMessage: String? = null,
    val reauthPrompt: ReauthPromptState? = null,
    val comparison: StrategyComparison = AmortizationEngine.compareStrategies(emptyList(), SimulationConfig()),
    val milestones: List<MilestoneBadge> = emptyList(),
    val totalOriginalCents: Long = 0L,
    val totalCurrentCents: Long = 0L,
    val totalMinimumCents: Long = 0L,
    val thawedFraction: Float = 0f,
    val effectiveStrategy: PayoffStrategy = PayoffStrategy.AVALANCHE,
    val effectiveExtraMonthlyCents: Long = 0L,
    val effectiveBiweeklyBoost: Boolean = false,
    val advisorPlan: AdvisorPlan? = null,
    val isAdvisorLoading: Boolean = false,
    val advisorEngineDescription: String = "",
    val refinanceInput: RefinanceInput = defaultRefinanceInput(),
    val refinanceAnalysis: RefinanceAnalysis = RefinanceAnalyzer.analyze(defaultRefinanceInput()),
    val lastEncryptedBackup: String? = null,
    val statusMessage: String? = null,
) {
    val isPro: Boolean
        get() = tier == AppTier.PRO
}

fun defaultRefinanceInput(): RefinanceInput = RefinanceInput(
    currentBalanceCents = 25_000_000L,
    currentAprBasisPoints = 725,
    remainingMonths = 300,
    newAprBasisPoints = 585,
    newTermMonths = 300,
    closingCostsCents = 450_000L,
)
