package io.appfactory.debtthaw.ui.state

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.appfactory.debtthaw.AppContainer
import io.appfactory.debtthaw.data.preferences.UserPreferences
import io.appfactory.debtthaw.data.repository.restoreEncryptedBackup
import io.appfactory.debtthaw.domain.engine.AmortizationEngine
import io.appfactory.debtthaw.domain.engine.CurrencyFormat
import io.appfactory.debtthaw.domain.engine.MilestoneEngine
import io.appfactory.debtthaw.domain.engine.RefinanceAnalyzer
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.PaymentRecord
import io.appfactory.debtthaw.domain.model.PayoffStrategy
import io.appfactory.debtthaw.domain.model.RefinanceInput
import io.appfactory.debtthaw.domain.model.SimulationConfig
import io.appfactory.debtthaw.domain.model.ThemeMode
import io.appfactory.debtthaw.domain.model.WindfallEvent
import io.appfactory.debtthaw.platform.AccountState
import io.appfactory.debtthaw.platform.AppTier
import io.appfactory.debtthaw.platform.BillingPlanOption
import io.appfactory.debtthaw.platform.CloudSyncStatus
import io.appfactory.debtthaw.platform.EntitlementSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DebtThawAction {
    data class UpsertDebt(val debt: DebtItem) : DebtThawAction

    data class DeleteDebt(val debtId: Long) : DebtThawAction

    data class LogPayment(val debtId: Long, val amountCents: Long, val isExtra: Boolean, val note: String) :
        DebtThawAction

    data class MoveDebtOrder(val debtId: Long, val moveUp: Boolean) : DebtThawAction

    data object LoadSamplePortfolio : DebtThawAction

    data class SelectStrategy(val strategy: PayoffStrategy) : DebtThawAction

    data class SetExtraMonthly(val cents: Long) : DebtThawAction

    data class SetBiweeklyBoost(val enabled: Boolean) : DebtThawAction

    data class AddWindfall(val windfall: WindfallEvent) : DebtThawAction

    data class DeleteWindfall(val windfallId: Long) : DebtThawAction

    data class UpdateRefinance(val input: RefinanceInput) : DebtThawAction

    data object GenerateAiPlan : DebtThawAction

    data object ExportPdf : DebtThawAction

    data object ExportCsv : DebtThawAction

    data class ExportEncryptedBackup(val passphrase: String) : DebtThawAction

    data class RestoreEncryptedBackup(val envelope: String, val passphrase: String) : DebtThawAction

    data class SetPreviewTier(val tier: AppTier) : DebtThawAction

    data class SelectBillingPlan(val plan: BillingPlanOption) : DebtThawAction

    data class UpgradePlan(val plan: BillingPlanOption) : DebtThawAction

    data object RestorePurchases : DebtThawAction

    data class SetThemeMode(val mode: ThemeMode) : DebtThawAction

    data class SetDynamicColor(val enabled: Boolean) : DebtThawAction

    data class SetHapticsEnabled(val enabled: Boolean) : DebtThawAction

    data object CompleteOnboarding : DebtThawAction

    data class SignInWithGoogle(val activity: Activity?) : DebtThawAction

    data class SignInWithEmail(val email: String, val password: String) : DebtThawAction

    data class CreateAccountWithEmail(val displayName: String, val email: String, val password: String) :
        DebtThawAction

    data class SendPasswordReset(val email: String) : DebtThawAction

    data object ClearAuthFeedback : DebtThawAction

    data object SignOut : DebtThawAction

    data object SyncCloudNow : DebtThawAction

    data object RestoreFromCloud : DebtThawAction

    data object RequestDeleteAccount : DebtThawAction

    data class ReauthenticateGoogleAndDelete(val activity: Activity?) : DebtThawAction

    data class ReauthenticateEmailAndDelete(val password: String) : DebtThawAction

    data object CancelAccountDeletionReauth : DebtThawAction

    data object ClearExportCache : DebtThawAction

    data object ClearAllLocalData : DebtThawAction

    data object ClearStatus : DebtThawAction
}

private data class CoreBundle(
    val debts: List<DebtItem>,
    val payments: List<PaymentRecord>,
    val windfalls: List<WindfallEvent>,
    val prefs: UserPreferences,
)

private data class PlatformBundle(
    val tier: AppTier,
    val source: EntitlementSource,
    val selectedPlan: BillingPlanOption,
    val account: AccountState,
    val syncStatus: CloudSyncStatus,
)

class DebtThawViewModel(private val container: AppContainer) : ViewModel() {
    private val localState = MutableStateFlow(LocalTransientState())
    private val effects = DebtThawSideEffects(container, localState, viewModelScope)

    private val coreDataFlow =
        combine(
            container.repository.debts,
            container.repository.payments,
            container.repository.windfalls,
            container.preferencesRepository.preferences,
        ) { debts, payments, windfalls, prefs -> CoreBundle(debts, payments, windfalls, prefs) }

    private val platformFlow =
        combine(
            container.entitlementRepository.tier,
            container.entitlementRepository.source,
            container.entitlementRepository.selectedPlan,
            container.accountAuthRepository.accountState,
            container.cloudSyncRepository.syncStatus,
        ) { tier, source, plan, account, syncStatus -> PlatformBundle(tier, source, plan, account, syncStatus) }

    val uiState: StateFlow<DebtThawUiState> =
        combine(coreDataFlow, platformFlow, localState) { core, platform, transient ->
            buildUiState(core, platform, transient)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue =
            DebtThawUiState(
                authCapabilities = container.accountAuthRepository.capabilities,
                isBillingLive = container.entitlementRepository.isBillingLive,
                advisorEngineDescription = container.aiAdvisorRepository.engineDescription,
            ),
        )

    private fun buildUiState(
        core: CoreBundle,
        platform: PlatformBundle,
        transient: LocalTransientState,
    ): DebtThawUiState {
        val isPro = platform.tier == AppTier.PRO
        val effectiveStrategy =
            if (!isPro && core.prefs.selectedStrategy == PayoffStrategy.CUSTOM) {
                PayoffStrategy.AVALANCHE
            } else {
                core.prefs.selectedStrategy
            }
        val effectiveExtra = if (isPro) core.prefs.extraMonthlyCents else 0L
        val effectiveBiweekly = isPro && core.prefs.biweeklyBoostEnabled
        val effectiveWindfalls = if (isPro) core.windfalls else emptyList()

        val comparison =
            AmortizationEngine.compareStrategies(
                debts = core.debts,
                config =
                SimulationConfig(
                    strategy = effectiveStrategy,
                    extraMonthlyCents = effectiveExtra,
                    windfalls = effectiveWindfalls,
                    biweeklyBoostEnabled = effectiveBiweekly,
                ),
            )
        val thawedFraction = MilestoneEngine.computeThawedFraction(core.debts)
        val totalCurrent = core.debts.sumOf { it.currentBalanceCents }
        val totalOriginal = core.debts.sumOf { it.originalBalanceCents.coerceAtLeast(it.currentBalanceCents) }
        val totalMin = core.debts.filter { !it.isPaidOff }.sumOf { it.minimumPaymentCents }

        viewModelScope.launch {
            refreshWidgetSnapshot(
                container = container,
                input =
                WidgetSnapshotInput(
                    debts = core.debts,
                    thawedFraction = thawedFraction,
                    totalCurrent = totalCurrent,
                    effectiveStrategy = effectiveStrategy,
                    debtFreeDate = comparison.activeSchedule.debtFreeDate,
                ),
            )
        }

        return DebtThawUiState(
            debts = core.debts,
            payments = core.payments,
            windfalls = core.windfalls,
            preferences = core.prefs,
            tier = platform.tier,
            entitlementSource = platform.source,
            selectedBillingPlan = platform.selectedPlan,
            isBillingLive = container.entitlementRepository.isBillingLive,
            accountState = platform.account,
            authCapabilities = container.accountAuthRepository.capabilities,
            cloudSyncStatus = platform.syncStatus,
            isAuthBusy = transient.isAuthBusy,
            authErrorMessage = transient.authErrorMessage,
            authSuccessTick = transient.authSuccessTick,
            passwordResetMessage = transient.passwordResetMessage,
            reauthPrompt = transient.reauthPrompt,
            comparison = comparison,
            milestones = MilestoneEngine.computeMilestones(core.debts, core.payments),
            totalOriginalCents = totalOriginal,
            totalCurrentCents = totalCurrent,
            totalMinimumCents = totalMin,
            thawedFraction = thawedFraction,
            effectiveStrategy = effectiveStrategy,
            effectiveExtraMonthlyCents = effectiveExtra,
            effectiveBiweeklyBoost = effectiveBiweekly,
            advisorPlan = if (isPro) transient.advisorPlan else null,
            isAdvisorLoading = transient.isAdvisorLoading,
            advisorEngineDescription = container.aiAdvisorRepository.engineDescription,
            refinanceInput = transient.refinanceInput,
            refinanceAnalysis = RefinanceAnalyzer.analyze(transient.refinanceInput),
            lastEncryptedBackup = transient.lastEncryptedBackup,
            statusMessage = transient.statusMessage,
        )
    }

    fun onAction(action: DebtThawAction) {
        val handled =
            handleLedgerAction(action) ||
                handleSimAndExportAction(action) ||
                handleAuthAndSyncAction(action) ||
                handleBackupAndPlanAction(action)
        if (!handled) handlePreferenceAndDataAction(action)
    }

    private fun handleLedgerAction(action: DebtThawAction): Boolean = when (action) {
        is DebtThawAction.UpsertDebt -> {
            runIo("Saved ${action.debt.name}") { container.repository.upsertDebt(action.debt) }
            true
        }
        is DebtThawAction.DeleteDebt -> {
            runIo("Debt removed") { container.repository.deleteDebt(action.debtId) }
            true
        }
        is DebtThawAction.LogPayment -> {
            runIo("Logged ${CurrencyFormat.formatCents(action.amountCents)} payment") {
                container.repository.logPayment(action.debtId, action.amountCents, action.isExtra, action.note)
            }
            true
        }
        is DebtThawAction.MoveDebtOrder -> {
            runIo(null) { container.repository.moveDebtOrder(action.debtId, action.moveUp) }
            true
        }
        DebtThawAction.LoadSamplePortfolio -> {
            runIo("Loaded 3 sample debts offline") {
                container.repository.loadSamplePortfolio()
                container.preferencesRepository.setOnboardingCompleted(true)
            }
            true
        }
        else -> false
    }

    private fun handleSimAndExportAction(action: DebtThawAction): Boolean = when (action) {
        is DebtThawAction.SelectStrategy -> {
            runIo(null) { container.preferencesRepository.setStrategy(action.strategy) }
            true
        }
        is DebtThawAction.SetExtraMonthly -> {
            runIo(null) { container.preferencesRepository.setExtraMonthlyCents(action.cents) }
            true
        }
        is DebtThawAction.SetBiweeklyBoost -> {
            runIo(null) { container.preferencesRepository.setBiweeklyBoostEnabled(action.enabled) }
            true
        }
        is DebtThawAction.AddWindfall -> {
            runIo("Added ${action.windfall.label} windfall") {
                container.repository.upsertWindfall(action.windfall)
            }
            true
        }
        is DebtThawAction.DeleteWindfall -> {
            runIo(null) { container.repository.deleteWindfall(action.windfallId) }
            true
        }
        is DebtThawAction.UpdateRefinance -> {
            localState.value = localState.value.copy(refinanceInput = action.input)
            true
        }
        DebtThawAction.GenerateAiPlan -> {
            effects.generateAiPlan(uiState.value)
            true
        }
        DebtThawAction.ExportPdf, DebtThawAction.ExportCsv -> {
            val asPdf = action == DebtThawAction.ExportPdf
            viewModelScope.launch {
                exportAndShareSchedule(container, uiState.value.comparison.activeSchedule, asPdf)
                    .onSuccess { effects.postStatus(it) }
                    .onFailure { effects.postStatus("Export failed: ${it.message}") }
            }
            true
        }
        else -> false
    }

    private fun handleAuthAndSyncAction(action: DebtThawAction): Boolean = when (action) {
        is DebtThawAction.SignInWithGoogle -> {
            effects.launchAuth { container.accountAuthRepository.signInWithGoogle(action.activity) }
            true
        }
        is DebtThawAction.SignInWithEmail -> {
            effects.launchAuth { container.accountAuthRepository.signInWithEmail(action.email, action.password) }
            true
        }
        is DebtThawAction.CreateAccountWithEmail -> {
            effects.launchAuth {
                container.accountAuthRepository.createAccountWithEmail(
                    action.displayName,
                    action.email,
                    action.password,
                )
            }
            true
        }
        is DebtThawAction.SendPasswordReset -> {
            effects.sendPasswordReset(action.email)
            true
        }
        DebtThawAction.ClearAuthFeedback -> {
            localState.value = localState.value.copy(authErrorMessage = null, passwordResetMessage = null)
            true
        }
        DebtThawAction.SignOut -> {
            viewModelScope.launch {
                container.accountAuthRepository.signOut()
                container.cloudSyncRepository.resetLocalSyncState()
                effects.postStatus("Signed out. Local debts remain safely on this device.")
            }
            true
        }
        DebtThawAction.SyncCloudNow -> {
            effects.syncCloudNow(uiState.value.accountState, uiState.value.preferences)
            true
        }
        DebtThawAction.RestoreFromCloud -> {
            effects.restoreFromCloud(uiState.value.accountState)
            true
        }
        DebtThawAction.RequestDeleteAccount -> {
            effects.performDeleteAccount()
            true
        }
        is DebtThawAction.ReauthenticateGoogleAndDelete -> {
            effects.reauthAndDelete { container.accountAuthRepository.reauthenticateWithGoogle(action.activity) }
            true
        }
        is DebtThawAction.ReauthenticateEmailAndDelete -> {
            effects.reauthAndDelete { container.accountAuthRepository.reauthenticateWithEmail(action.password) }
            true
        }
        DebtThawAction.CancelAccountDeletionReauth -> {
            localState.value = localState.value.copy(reauthPrompt = null, isAuthBusy = false)
            true
        }
        else -> false
    }

    private fun handleBackupAndPlanAction(action: DebtThawAction): Boolean = when (action) {
        is DebtThawAction.ExportEncryptedBackup -> {
            viewModelScope.launch {
                exportAndShareVault(container, action.passphrase)
                    .onSuccess { envelope ->
                        localState.value =
                            localState.value.copy(
                                lastEncryptedBackup = envelope,
                                statusMessage = "AES-256-GCM encrypted backup ready",
                            )
                    }.onFailure { effects.postStatus(it.message ?: "Backup encryption failed") }
            }
            true
        }
        is DebtThawAction.RestoreEncryptedBackup -> {
            viewModelScope.launch(Dispatchers.IO) {
                container.repository
                    .restoreEncryptedBackup(action.envelope, action.passphrase)
                    .onSuccess { count -> effects.postStatus("Restored $count debt account(s)") }
                    .onFailure { effects.postStatus("Restore failed: wrong passphrase or invalid vault") }
            }
            true
        }
        is DebtThawAction.SetPreviewTier -> {
            runIo(if (action.tier == AppTier.PRO) "DebtThaw Pro activated" else "Switched to Free plan") {
                container.entitlementRepository.setPreviewTier(action.tier)
            }
            true
        }
        is DebtThawAction.SelectBillingPlan -> {
            runIo(null) { container.entitlementRepository.selectPlan(action.plan) }
            true
        }
        is DebtThawAction.UpgradePlan -> {
            viewModelScope.launch(Dispatchers.IO) {
                container.entitlementRepository
                    .purchaseOrPreviewUpgrade(action.plan)
                    .onSuccess { effects.postStatus("DebtThaw Pro (${action.plan.title}) unlocked") }
                    .onFailure { effects.postStatus(it.message ?: "Unable to start checkout") }
            }
            true
        }
        DebtThawAction.RestorePurchases -> {
            viewModelScope.launch(Dispatchers.IO) {
                container.entitlementRepository.restorePurchases().onSuccess { tier ->
                    val msg =
                        if (tier == AppTier.PRO) "Pro entitlement restored" else "No active Pro purchase found"
                    effects.postStatus(msg)
                }
            }
            true
        }
        else -> false
    }

    private fun handlePreferenceAndDataAction(action: DebtThawAction) {
        when (action) {
            is DebtThawAction.SetThemeMode -> runIo(null) { container.preferencesRepository.setThemeMode(action.mode) }
            is DebtThawAction.SetDynamicColor ->
                runIo(null) { container.preferencesRepository.setDynamicColorEnabled(action.enabled) }
            is DebtThawAction.SetHapticsEnabled ->
                runIo(null) { container.preferencesRepository.setHapticsEnabled(action.enabled) }
            DebtThawAction.CompleteOnboarding ->
                runIo(null) { container.preferencesRepository.setOnboardingCompleted(true) }
            DebtThawAction.ClearExportCache ->
                viewModelScope.launch {
                    val ok = clearExportCacheFiles(container)
                    effects.postStatus(if (ok) "Cleared temporary export cache" else "Unable to clear export cache")
                }
            DebtThawAction.ClearAllLocalData ->
                runIo("Cleared all local debt accounts") { container.repository.clearAllLocalData() }
            DebtThawAction.ClearStatus -> localState.value = localState.value.copy(statusMessage = null)
            else -> Unit
        }
    }

    private fun runIo(successMsg: String?, block: suspend () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            block()
            if (successMsg != null) effects.postStatus(successMsg)
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = DebtThawViewModel(container) as T
    }
}
