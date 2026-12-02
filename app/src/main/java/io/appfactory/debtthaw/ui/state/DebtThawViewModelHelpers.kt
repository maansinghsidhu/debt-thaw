package io.appfactory.debtthaw.ui.state

import io.appfactory.debtthaw.AppContainer
import io.appfactory.debtthaw.data.preferences.UserPreferences
import io.appfactory.debtthaw.data.repository.exportEncryptedBackup
import io.appfactory.debtthaw.domain.engine.CurrencyFormat
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.PayoffSchedule
import io.appfactory.debtthaw.domain.model.PayoffStrategy
import io.appfactory.debtthaw.platform.AccountState
import io.appfactory.debtthaw.platform.AdvisorPlan
import io.appfactory.debtthaw.platform.DeleteAccountResult
import io.appfactory.debtthaw.platform.WidgetSnapshot
import io.appfactory.debtthaw.platform.WidgetSnapshotStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.YearMonth

internal data class LocalTransientState(
    val advisorPlan: AdvisorPlan? = null,
    val isAdvisorLoading: Boolean = false,
    val refinanceInput: io.appfactory.debtthaw.domain.model.RefinanceInput = defaultRefinanceInput(),
    val lastEncryptedBackup: String? = null,
    val isAuthBusy: Boolean = false,
    val authErrorMessage: String? = null,
    val authSuccessTick: Int = 0,
    val passwordResetMessage: String? = null,
    val reauthPrompt: ReauthPromptState? = null,
    val statusMessage: String? = null,
)

internal class DebtThawSideEffects(
    private val container: AppContainer,
    private val localState: MutableStateFlow<LocalTransientState>,
    private val scope: CoroutineScope,
) {
    fun launchAuth(block: suspend () -> Result<AccountState.SignedIn>) {
        scope.launch {
            localState.value =
                localState.value.copy(isAuthBusy = true, authErrorMessage = null, passwordResetMessage = null)
            block()
                .onSuccess { account ->
                    localState.value =
                        localState.value.copy(
                            isAuthBusy = false,
                            authErrorMessage = null,
                            authSuccessTick = localState.value.authSuccessTick + 1,
                            statusMessage = "Signed in as ${account.displayName}",
                        )
                }.onFailure { err ->
                    localState.value =
                        localState.value.copy(
                            isAuthBusy = false,
                            authErrorMessage = err.message ?: "Unable to sign in right now.",
                        )
                }
        }
    }

    fun sendPasswordReset(email: String) {
        scope.launch {
            localState.value =
                localState.value.copy(isAuthBusy = true, authErrorMessage = null, passwordResetMessage = null)
            container.accountAuthRepository
                .sendPasswordReset(email)
                .onSuccess {
                    localState.value =
                        localState.value.copy(
                            isAuthBusy = false,
                            passwordResetMessage = "If an account exists for $email, a reset link has been sent.",
                        )
                }.onFailure { err ->
                    localState.value =
                        localState.value.copy(
                            isAuthBusy = false,
                            authErrorMessage = err.message ?: "Could not send password reset email.",
                        )
                }
        }
    }

    fun syncCloudNow(accountState: AccountState, prefs: UserPreferences) {
        val signedIn = accountState as? AccountState.SignedIn
        if (signedIn == null) {
            postStatus("Sign in to sync your encrypted ledger to the cloud.")
            return
        }
        scope.launch(Dispatchers.IO) {
            val payload = container.repository.buildBackupPayload()
            container.cloudSyncRepository
                .syncNow(signedIn.uid, payload, prefs)
                .onSuccess { res -> postStatus("Synced ${res.itemCount} debt(s) to cloud") }
                .onFailure { err -> postStatus(err.message ?: "Cloud sync failed") }
        }
    }

    fun restoreFromCloud(accountState: AccountState) {
        val signedIn = accountState as? AccountState.SignedIn ?: return
        scope.launch(Dispatchers.IO) {
            container.cloudSyncRepository
                .restoreLatest(signedIn.uid)
                .onSuccess { payload ->
                    if (payload == null) {
                        postStatus("No cloud backup found for this account yet.")
                    } else {
                        val count = container.repository.restoreBackupPayload(payload)
                        postStatus("Restored $count debt(s) from cloud backup")
                    }
                }.onFailure { err -> postStatus(err.message ?: "Unable to restore cloud backup") }
        }
    }

    fun performDeleteAccount() {
        scope.launch {
            localState.value = localState.value.copy(isAuthBusy = true, authErrorMessage = null)
            val result =
                withContext(Dispatchers.IO) {
                    container.accountAuthRepository.deleteAccount { uid ->
                        container.cloudSyncRepository.deleteCloudUserData(uid)
                    }
                }
            when (result) {
                DeleteAccountResult.Success -> {
                    container.cloudSyncRepository.resetLocalSyncState()
                    localState.value =
                        localState.value.copy(
                            isAuthBusy = false,
                            reauthPrompt = null,
                            statusMessage = "Cloud account and synced data deleted. Local device data kept.",
                        )
                }
                is DeleteAccountResult.RequiresRecentLogin ->
                    localState.value =
                        localState.value.copy(
                            isAuthBusy = false,
                            reauthPrompt = ReauthPromptState(result.providerKind, result.email, result.message),
                        )
                is DeleteAccountResult.Failure ->
                    localState.value = localState.value.copy(isAuthBusy = false, statusMessage = result.message)
            }
        }
    }

    fun reauthAndDelete(reauthBlock: suspend () -> Result<Unit>) {
        scope.launch {
            localState.value = localState.value.copy(isAuthBusy = true, authErrorMessage = null)
            reauthBlock()
                .onSuccess {
                    localState.value = localState.value.copy(reauthPrompt = null)
                    performDeleteAccount()
                }.onFailure { err ->
                    localState.value =
                        localState.value.copy(
                            isAuthBusy = false,
                            authErrorMessage = err.message ?: "Verification failed. Please try again.",
                        )
                }
        }
    }

    fun generateAiPlan(snapshot: DebtThawUiState) {
        if (!snapshot.isPro) {
            postStatus("Unlock DebtThaw Pro to run AI Debt-Freedom Strategist")
            return
        }
        scope.launch {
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

    fun postStatus(message: String) {
        localState.value = localState.value.copy(statusMessage = message)
    }
}

internal data class WidgetSnapshotInput(
    val debts: List<DebtItem>,
    val thawedFraction: Float,
    val totalCurrent: Long,
    val effectiveStrategy: PayoffStrategy,
    val debtFreeDate: YearMonth,
)

internal suspend fun refreshWidgetSnapshot(container: AppContainer, input: WidgetSnapshotInput) {
    val snapshot =
        if (input.debts.isEmpty()) {
            WidgetSnapshot()
        } else {
            val dateLabel =
                if (input.debts.all { it.isPaidOff }) {
                    "Debt-Free!"
                } else {
                    CurrencyFormat.formatYearMonth(input.debtFreeDate)
                }
            WidgetSnapshot(
                debtFreeDateLabel = dateLabel,
                thawedPercent = (input.thawedFraction * 100f).toInt(),
                remainingBalanceLabel = CurrencyFormat.formatCents(input.totalCurrent, false),
                strategyLabel = input.effectiveStrategy.displayName,
            )
        }
    WidgetSnapshotStore.save(container.appContext, snapshot)
    withContext(Dispatchers.IO) { WidgetSnapshotStore.refreshWidgets(container.appContext) }
}

internal suspend fun exportAndShareSchedule(
    container: AppContainer,
    schedule: PayoffSchedule,
    asPdf: Boolean,
): Result<String> = withContext(Dispatchers.IO) {
    val res =
        if (asPdf) {
            container.pdfScheduleExporter.exportSchedulePdf(schedule)
        } else {
            container.pdfScheduleExporter.exportScheduleCsv(schedule)
        }
    res.map { file ->
        val mime = if (asPdf) "application/pdf" else "text/csv"
        val title = if (asPdf) "Share Amortization PDF" else "Share Amortization CSV"
        withContext(Dispatchers.Main) { container.pdfScheduleExporter.shareFile(file, mime, title) }
        if (asPdf) "Exported Printable PDF" else "Exported CSV Schedule"
    }
}

internal suspend fun exportAndShareVault(container: AppContainer, passphrase: String): Result<String> =
    withContext(Dispatchers.IO) {
        container.repository.exportEncryptedBackup(passphrase).onSuccess { envelope ->
            container.pdfScheduleExporter.exportEncryptedBackupFile(envelope).onSuccess { file ->
                withContext(Dispatchers.Main) {
                    container.pdfScheduleExporter.shareFile(
                        file,
                        "application/octet-stream",
                        "Save Encrypted Vault",
                    )
                }
            }
        }
    }

internal suspend fun clearExportCacheFiles(container: AppContainer): Boolean = withContext(Dispatchers.IO) {
    val exportDir = File(container.appContext.cacheDir, "exports")
    if (exportDir.exists()) exportDir.deleteRecursively() else true
}
