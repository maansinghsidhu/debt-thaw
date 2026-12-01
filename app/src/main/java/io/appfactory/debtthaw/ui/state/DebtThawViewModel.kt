package io.appfactory.debtthaw.ui.state

import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.appfactory.debtthaw.data.preferences.UserPreferences
import io.appfactory.debtthaw.data.preferences.UserPreferencesRepository
import io.appfactory.debtthaw.data.repository.DebtThawRepository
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
import io.appfactory.debtthaw.platform.AccountAuthRepository
import io.appfactory.debtthaw.platform.AdvisorPlan
import io.appfactory.debtthaw.platform.AiAdvisorRepository
import io.appfactory.debtthaw.platform.AppTier
import io.appfactory.debtthaw.platform.EntitlementRepository
import io.appfactory.debtthaw.platform.PdfScheduleExporter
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
    data class UpsertDebt(val debt: DebtItem) : DebtThawAction

    data class DeleteDebt(val debtId: Long) : DebtThawAction

    data class LogPayment(
        val debtId: Long,
        val amountCents: Long,
        val isExtra: Boolean,
        val note: String,
    ) : DebtThawAction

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

    data class SetThemeMode(val mode: ThemeMode) : DebtThawAction

    data class SetDynamicColor(val enabled: Boolean) : DebtThawAction

    data object CompleteOnboarding : DebtThawAction

    data class SignIn(val activity: Activity?) : DebtThawAction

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
    private val appContext: Context,
    private val repository: DebtThawRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val entitlementRepository: EntitlementRepository,
    private val accountAuthRepository: AccountAuthRepository,
    private val aiAdvisorRepository: AiAdvisorRepository,
    private val pdfScheduleExporter: PdfScheduleExporter,
) : ViewModel() {
    private val localState = MutableStateFlow(LocalTransientState())

    private val coreDataFlow =
        combine(
            repository.debts,
            repository.payments,
            repository.windfalls,
            preferencesRepository.preferences,
        ) { debts, payments, windfalls, prefs ->
            CoreBundle(debts, payments, windfalls, prefs)
        }

    val uiState: StateFlow<DebtThawUiState> =
        combine(
            coreDataFlow,
            entitlementRepository.tier,
            entitlementRepository.source,
            accountAuthRepository.accountState,
            localState,
        ) { core, tier, source, account, transient ->
            buildUiState(core, tier, source, account, transient)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = DebtThawUiState(advisorEngineDescription = aiAdvisorRepository.engineDescription),
        )

    private fun buildUiState(
        core: CoreBundle,
        tier: AppTier,
        source: io.appfactory.debtthaw.platform.EntitlementSource,
        account: io.appfactory.debtthaw.platform.AccountState,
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
                appContext,
                WidgetSnapshot(
                    debtFreeDateLabel = dateLabel,
                    thawedPercent = (thawedFraction * 100f).toInt(),
                    remainingBalanceLabel = CurrencyFormat.formatCents(totalCurrent, false),
                    strategyLabel = effectiveStrategy.displayName,
                ),
            )
            viewModelScope.launch(Dispatchers.IO) { WidgetSnapshotStore.refreshWidgets(appContext) }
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
            advisorEngineDescription = aiAdvisorRepository.engineDescription,
            refinanceInput = transient.refinanceInput,
            refinanceAnalysis = RefinanceAnalyzer.analyze(transient.refinanceInput),
            lastEncryptedBackup = transient.lastEncryptedBackup,
            statusMessage = transient.statusMessage,
        )
    }

    fun onAction(action: DebtThawAction) {
        when (action) {
            is DebtThawAction.UpsertDebt -> runIo("Saved ${action.debt.name}") { repository.upsertDebt(action.debt) }
            is DebtThawAction.DeleteDebt -> runIo("Debt removed") { repository.deleteDebt(action.debtId) }
            is DebtThawAction.LogPayment ->
                runIo("Logged ${CurrencyFormat.formatCents(action.amountCents)} payment") {
                    repository.logPayment(action.debtId, action.amountCents, action.isExtra, action.note)
                }
            is DebtThawAction.MoveDebtOrder -> runIo(null) { repository.moveDebtOrder(action.debtId, action.moveUp) }
            DebtThawAction.LoadSamplePortfolio ->
                runIo("Loaded 3 sample debts offline") {
                    repository.loadSamplePortfolio()
                    preferencesRepository.setOnboardingCompleted(true)
                }
            is DebtThawAction.SelectStrategy -> runIo(null) { preferencesRepository.setStrategy(action.strategy) }
            is DebtThawAction.SetExtraMonthly -> runIo(null) { preferencesRepository.setExtraMonthlyCents(action.cents) }
            is DebtThawAction.SetBiweeklyBoost ->
                runIo(null) { preferencesRepository.setBiweeklyBoostEnabled(action.enabled) }
            is DebtThawAction.AddWindfall ->
                runIo("Added ${action.windfall.label} windfall") { repository.upsertWindfall(action.windfall) }
            is DebtThawAction.DeleteWindfall -> runIo(null) { repository.deleteWindfall(action.windfallId) }
            is DebtThawAction.UpdateRefinance -> localState.value = localState.value.copy(refinanceInput = action.input)
            DebtThawAction.GenerateAiPlan -> generateAiStrategyPlan()
            DebtThawAction.ExportPdf -> exportSchedule(asPdf = true)
            DebtThawAction.ExportCsv -> exportSchedule(asPdf = false)
            is DebtThawAction.ExportEncryptedBackup -> exportBackup(action.passphrase)
            is DebtThawAction.RestoreEncryptedBackup -> restoreBackup(action.envelope, action.passphrase)
            is DebtThawAction.SetPreviewTier ->
                runIo(if (action.tier == AppTier.PRO) "Pro Preview unlocked" else "Switched to Free tier") {
                    entitlementRepository.setPreviewTier(action.tier)
                }
            is DebtThawAction.SetThemeMode -> runIo(null) { preferencesRepository.setThemeMode(action.mode) }
            is DebtThawAction.SetDynamicColor ->
                runIo(null) { preferencesRepository.setDynamicColorEnabled(action.enabled) }
            DebtThawAction.CompleteOnboarding -> runIo(null) { preferencesRepository.setOnboardingCompleted(true) }
            is DebtThawAction.SignIn -> handleSignIn(action.activity)
            DebtThawAction.SignOut -> runIo("Signed out") { accountAuthRepository.signOut() }
            DebtThawAction.ClearStatus -> localState.value = localState.value.copy(statusMessage = null)
        }
    }

    private fun runIo(successMsg: String?, block: suspend () -> Unit) {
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
                    aiAdvisorRepository.generateStrategyPlan(
                        debts = snapshot.debts,
                        comparison = snapshot.comparison,
                        extraMonthlyCents = snapshot.effectiveExtraMonthlyCents,
                        windfalls = snapshot.windfalls,
                    )
                }
            result
                .onSuccess { plan -> localState.value = localState.value.copy(advisorPlan = plan, isAdvisorLoading = false) }
                .onFailure { err ->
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
                    pdfScheduleExporter.exportSchedulePdf(schedule)
                } else {
                    pdfScheduleExporter.exportScheduleCsv(schedule)
                }
            res
                .onSuccess { file ->
                    val mime = if (asPdf) "application/pdf" else "text/csv"
                    val title = if (asPdf) "Share Amortization PDF" else "Share Amortization CSV"
                    withContext(Dispatchers.Main) { pdfScheduleExporter.shareFile(file, mime, title) }
                    postStatus(if (asPdf) "Exported Printable PDF" else "Exported CSV Schedule")
                }.onFailure { postStatus("Export failed: ${it.message}") }
        }
    }

    private fun exportBackup(passphrase: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository
                .exportEncryptedBackup(passphrase)
                .onSuccess { envelope ->
                    localState.value = localState.value.copy(lastEncryptedBackup = envelope)
                    pdfScheduleExporter.exportEncryptedBackupFile(envelope).onSuccess { file ->
                        withContext(Dispatchers.Main) {
                            pdfScheduleExporter.shareFile(file, "application/octet-stream", "Save Encrypted Vault")
                        }
                    }
                    postStatus("AES-256-GCM encrypted backup ready")
                }.onFailure { postStatus(it.message ?: "Backup encryption failed") }
        }
    }

    private fun restoreBackup(envelope: String, passphrase: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository
                .restoreEncryptedBackup(envelope, passphrase)
                .onSuccess { count -> postStatus("Restored $count debt account(s)") }
                .onFailure { postStatus("Restore failed: wrong passphrase or invalid vault") }
        }
    }

    private fun handleSignIn(activity: Activity?) {
        viewModelScope.launch {
            accountAuthRepository
                .signIn(activity)
                .onSuccess { postStatus("Signed in as ${it.displayName}") }
                .onFailure { postStatus(it.message ?: "Sign-in cancelled") }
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
        private val appContext: Context,
        private val repository: DebtThawRepository,
        private val preferencesRepository: UserPreferencesRepository,
        private val entitlementRepository: EntitlementRepository,
        private val accountAuthRepository: AccountAuthRepository,
        private val aiAdvisorRepository: AiAdvisorRepository,
        private val pdfScheduleExporter: PdfScheduleExporter,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            DebtThawViewModel(
                appContext = appContext,
                repository = repository,
                preferencesRepository = preferencesRepository,
                entitlementRepository = entitlementRepository,
                accountAuthRepository = accountAuthRepository,
                aiAdvisorRepository = aiAdvisorRepository,
                pdfScheduleExporter = pdfScheduleExporter,
            ) as T
    }
}
