package io.appfactory.debtthaw.ui.state

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.appfactory.debtthaw.AppContainer
import io.appfactory.debtthaw.data.preferences.UserPreferences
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
import io.appfactory.debtthaw.platform.AdvisorPlan
import io.appfactory.debtthaw.platform.AppTier
import io.appfactory.debtthaw.platform.EntitlementSource
import io.appfactory.debtthaw.platform.WidgetSnapshot
import io.appfactory.debtthaw.platform.WidgetSnapshotStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface DebtThawAction {
    data class UpsertDebt(
        val debt: DebtItem,
    ) : DebtThawAction

    data class DeleteDebt(
        val debtId: Long,
    ) : DebtThawAction

    data class LogPayment(
        val debtId: Long,
        val amountCents: Long,
        val isExtra: Boolean,
        val note: String,
    ) : DebtThawAction

    data class MoveDebtOrder(
        val debtId: Long,
        val moveUp: Boolean,
    ) : DebtThawAction

    data object LoadSamplePortfolio : DebtThawAction

    data class SelectStrategy(
        val strategy: PayoffStrategy,
    ) : DebtThawAction

    data class SetExtraMonthly(
        val cents: Long,
    ) : DebtThawAction

    data class SetBiweeklyBoost(
        val enabled: Boolean,
    ) : DebtThawAction

    data class AddWindfall(
        val windfall: WindfallEvent,
    ) : DebtThawAction

    data class DeleteWindfall(
        val windfallId: Long,
    ) : DebtThawAction

    data class UpdateRefinance(
        val input: RefinanceInput,
    ) : DebtThawAction

    data object GenerateAiPlan : DebtThawAction

    data object ExportPdf : DebtThawAction

    data object ExportCsv : DebtThawAction

    data class ExportEncryptedBackup(
        val passphrase: String,
    ) : DebtThawAction

    data class RestoreEncryptedBackup(
        val envelope: String,
        val passphrase: String,
    ) : DebtThawAction

    data class SetPreviewTier(
        val tier: AppTier,
    ) : DebtThawAction

    data class SetThemeMode(
        val mode: ThemeMode,
    ) : DebtThawAction

    data class SetDynamicColor(
        val enabled: Boolean,
    ) : DebtThawAction

    data object CompleteOnboarding : DebtThawAction

    data class SignIn(
        val activity: Activity?,
    ) : DebtThawAction

    data object SignOut : DebtThawAction

    data object ClearStatus : DebtThawAction
}

private data class LocalTransientState(
    val advisorPlan: AdvisorPlan? = null,
    val isAdvisorLoading: Boolean = false,
    val refinanceInput: RefinanceInput = defaultRefinanceInput(),
    val lastEncryptedBackup: String? = null,
    val statusMessage: String? = null,
)

class DebtThawViewModel(
    private val container: AppContainer,
) : ViewModel() {
    private val localState = MutableStateFlow(LocalTransientState())

    private val coreDataFlow =
        combine(
            container.repository.debts,
            container.repository.payments,
            container.repository.windfalls,
            container.preferencesRepository.preferences,
        ) { debts, payments, windfalls, prefs ->
            CoreBundle(debts, payments, windfalls, prefs)
        }

    val uiState: StateFlow<DebtThawUiState> =
        combine(
            coreDataFlow,
            container.entitlementRepository.tier,
            container.entitlementRepository.source,
            container.accountAuthRepository.accountState,
            localState,
        ) { core, tier, source, account, transient ->
            buildUiState(core, tier, source, account, transient)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = DebtThawUiState(advisorEngineDescription = container.aiAdvisorRepository.engineDescription),
        )

    private fun buildUiState(
        core: CoreBundle,
        tier: AppTier,
        source: EntitlementSource,
        account: AccountState,
        transient: LocalTransientState,
    ): DebtThawUiState {
        val isPro = tier == AppTier.PRO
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

        if (core.debts.isNotEmpty()) {
            val dateLabel =
                if (core.debts.all { it.isPaidOff }) {
                    "Debt-Free!"
                } else {
                    CurrencyFormat.formatYearMonth(comparison.activeSchedule.debtFreeDate)
                }
            WidgetSnapshotStore.save(
                container.appContext,
                WidgetSnapshot(
                    debtFreeDateLabel = dateLabel,
                    thawedPercent = (thawedFraction * 100f).toInt(),
                    remainingBalanceLabel = CurrencyFormat.formatCents(totalCurrent, false),
                    strategyLabel = effectiveStrategy.displayName,
                ),
            )
            viewModelScope.launch(Dispatchers.IO) { WidgetSnapshotStore.refreshWidgets(container.appContext) }
        }

        return DebtThawUiState(
            debts = core.debts,
            payments = core.payments,
            windfalls = core.windfalls,
            preferences = core.prefs,
            tier = tier,
            entitlementSource = source,
            accountState = account,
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
        if (handleLedgerAction(action)) return
        if (handleSimAndExportAction(action)) return
        handleSettingsAction(action)
    }

    private fun handleLedgerAction(action: DebtThawAction): Boolean =
        when (action) {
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

    private fun handleSimAndExportAction(action: DebtThawAction): Boolean =
        when (action) {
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
                generateAiStrategyPlan()
                true
            }
            DebtThawAction.ExportPdf -> {
                exportSchedule(asPdf = true)
                true
            }
            DebtThawAction.ExportCsv -> {
                exportSchedule(asPdf = false)
                true
            }
            else -> false
        }

    private fun handleSettingsAction(action: DebtThawAction) {
        when (action) {
            is DebtThawAction.ExportEncryptedBackup -> exportBackup(action.passphrase)
            is DebtThawAction.RestoreEncryptedBackup ->
                viewModelScope.launch(Dispatchers.IO) {
                    container.repository
                        .restoreEncryptedBackup(action.envelope, action.passphrase)
                        .onSuccess { count -> postStatus("Restored $count debt account(s)") }
                        .onFailure { postStatus("Restore failed: wrong passphrase or invalid vault") }
                }
            is DebtThawAction.SetPreviewTier ->
                runIo(if (action.tier == AppTier.PRO) "Pro Preview unlocked" else "Switched to Free tier") {
                    container.entitlementRepository.setPreviewTier(action.tier)
                }
            is DebtThawAction.SetThemeMode ->
                runIo(null) { container.preferencesRepository.setThemeMode(action.mode) }
            is DebtThawAction.SetDynamicColor ->
                runIo(null) { container.preferencesRepository.setDynamicColorEnabled(action.enabled) }
            DebtThawAction.CompleteOnboarding ->
                runIo(null) { container.preferencesRepository.setOnboardingCompleted(true) }
            is DebtThawAction.SignIn ->
                viewModelScope.launch {
                    container.accountAuthRepository
                        .signIn(action.activity)
                        .onSuccess { postStatus("Signed in as ${it.displayName}") }
                        .onFailure { postStatus(it.message ?: "Sign-in cancelled") }
                }
            DebtThawAction.SignOut -> runIo("Signed out") { container.accountAuthRepository.signOut() }
            DebtThawAction.ClearStatus -> localState.value = localState.value.copy(statusMessage = null)
            else -> Unit
        }
    }

    private fun runIo(
        successMsg: String?,
        block: suspend () -> Unit,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            block()
            if (successMsg != null) postStatus(successMsg)
        }
    }

    private fun generateAiStrategyPlan() {
        val snapshot = uiState.value
        if (!snapshot.isPro) {
            postStatus("Enable Pro Preview to run AI Debt-Freedom Strategist")
            return
        }
        viewModelScope.launch {
            localState.value = localState.value.copy(isAdvisorLoading = true)
            val result =
                withContext(Dispatchers.IO) {
                    container.aiAdvisorRepository.generateStrategyPlan(
                        debts = snapshot.debts,
                        comparison = snapshot.comparison,
                        extraMonthlyCents = snapshot.effectiveExtraMonthlyCents,
                        windfalls = snapshot.windfalls,
                    )
                }
            result
                .onSuccess { plan ->
                    localState.value = localState.value.copy(advisorPlan = plan, isAdvisorLoading = false)
                }.onFailure { err ->
                    localState.value =
                        localState.value.copy(
                            isAdvisorLoading = false,
                            statusMessage = err.message ?: "Unable to generate plan",
                        )
                }
        }
    }

    private fun exportSchedule(asPdf: Boolean) {
        val schedule = uiState.value.comparison.activeSchedule
        viewModelScope.launch(Dispatchers.IO) {
            val res =
                if (asPdf) {
                    container.pdfScheduleExporter.exportSchedulePdf(schedule)
                } else {
                    container.pdfScheduleExporter.exportScheduleCsv(schedule)
                }
            res
                .onSuccess { file ->
                    val mime = if (asPdf) "application/pdf" else "text/csv"
                    val title = if (asPdf) "Share Amortization PDF" else "Share Amortization CSV"
                    withContext(Dispatchers.Main) { container.pdfScheduleExporter.shareFile(file, mime, title) }
                    postStatus(if (asPdf) "Exported Printable PDF" else "Exported CSV Schedule")
                }.onFailure { postStatus("Export failed: ${it.message}") }
        }
    }

    private fun exportBackup(passphrase: String) {
        viewModelScope.launch(Dispatchers.IO) {
            container.repository
                .exportEncryptedBackup(passphrase)
                .onSuccess { envelope ->
                    localState.value = localState.value.copy(lastEncryptedBackup = envelope)
                    container.pdfScheduleExporter.exportEncryptedBackupFile(envelope).onSuccess { file ->
                        withContext(Dispatchers.Main) {
                            container.pdfScheduleExporter.shareFile(
                                file,
                                "application/octet-stream",
                                "Save Encrypted Vault",
                            )
                        }
                    }
                    postStatus("AES-256-GCM encrypted backup ready")
                }.onFailure { postStatus(it.message ?: "Backup encryption failed") }
        }
    }

    private fun postStatus(message: String) {
        localState.value = localState.value.copy(statusMessage = message)
    }

    private data class CoreBundle(
        val debts: List<DebtItem>,
        val payments: List<PaymentRecord>,
        val windfalls: List<WindfallEvent>,
        val prefs: UserPreferences,
    )

    class Factory(
        private val container: AppContainer,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = DebtThawViewModel(container) as T
    }
}
