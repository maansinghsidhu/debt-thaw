package io.appfactory.debtthaw.ui.state

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import io.appfactory.debtthaw.AppContainer
import io.appfactory.debtthaw.R
import io.appfactory.debtthaw.data.preferences.UserPreferences
import io.appfactory.debtthaw.data.repository.exportEncryptedBackup
import io.appfactory.debtthaw.domain.engine.CurrencyFormat
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.PayoffSchedule
import io.appfactory.debtthaw.domain.model.PayoffStrategy
import io.appfactory.debtthaw.domain.model.RefinanceInput
import io.appfactory.debtthaw.platform.AccountState
import io.appfactory.debtthaw.platform.AdvisorPlan
import io.appfactory.debtthaw.platform.AppLocaleManager
import io.appfactory.debtthaw.platform.DeleteAccountResult
import io.appfactory.debtthaw.platform.WidgetSnapshot
import io.appfactory.debtthaw.platform.WidgetSnapshotStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.time.YearMonth

private const val KEY_REFINANCE_INPUT = "state_refinance_input"
private const val KEY_REAUTH_PROMPT = "state_reauth_prompt"
private val savedStateJson = Json { ignoreUnknownKeys = true }

internal fun restoreRefinanceInput(savedStateHandle: SavedStateHandle): RefinanceInput {
    val raw = savedStateHandle.get<String>(KEY_REFINANCE_INPUT) ?: return defaultRefinanceInput()
    return runCatching { savedStateJson.decodeFromString<RefinanceInput>(raw) }.getOrElse { defaultRefinanceInput() }
}

internal fun persistRefinanceInput(savedStateHandle: SavedStateHandle, input: RefinanceInput) {
    runCatching { savedStateJson.encodeToString(input) }.onSuccess { savedStateHandle[KEY_REFINANCE_INPUT] = it }
}

internal fun restoreReauthPrompt(savedStateHandle: SavedStateHandle): ReauthPromptState? {
    val raw = savedStateHandle.get<String>(KEY_REAUTH_PROMPT) ?: return null
    return runCatching { savedStateJson.decodeFromString<ReauthPromptState>(raw) }.getOrNull()
}

internal fun persistReauthPrompt(savedStateHandle: SavedStateHandle, prompt: ReauthPromptState?) {
    if (prompt == null) {
        savedStateHandle.remove<String>(KEY_REAUTH_PROMPT)
    } else {
        runCatching { savedStateJson.encodeToString(prompt) }.onSuccess { savedStateHandle[KEY_REAUTH_PROMPT] = it }
    }
}

internal data class LocalTransientState(
    val advisorPlan: AdvisorPlan? = null,
    val isAdvisorLoading: Boolean = false,
    val refinanceInput: RefinanceInput = defaultRefinanceInput(),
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
    private val savedStateHandle: SavedStateHandle,
    private val scope: CoroutineScope,
) {
    fun launchAuth(block: suspend () -> Result<AccountState.SignedIn>) {
        scope.launch {
            localState.value =
                localState.value.copy(isAuthBusy = true, authErrorMessage = null, passwordResetMessage = null)
            try {
                block()
                    .onSuccess { account ->
                        localState.value =
                            localState.value.copy(
                                isAuthBusy = false,
                                authErrorMessage = null,
                                authSuccessTick = localState.value.authSuccessTick + 1,
                                statusMessage = resString(R.string.msg_signed_in_as, account.displayName),
                            )
                    }.onFailure { err ->
                        localState.value =
                            localState.value.copy(
                                isAuthBusy = false,
                                authErrorMessage = err.message ?: resString(R.string.msg_sign_in_failed),
                            )
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                localState.value =
                    localState.value.copy(
                        isAuthBusy = false,
                        authErrorMessage = e.message ?: resString(R.string.msg_sign_in_failed),
                    )
            }
        }
    }

    fun sendPasswordReset(email: String) {
        scope.launch {
            localState.value =
                localState.value.copy(isAuthBusy = true, authErrorMessage = null, passwordResetMessage = null)
            try {
                container.accountAuthRepository
                    .sendPasswordReset(email)
                    .onSuccess {
                        localState.value =
                            localState.value.copy(
                                isAuthBusy = false,
                                passwordResetMessage = resString(R.string.msg_reset_sent, email),
                            )
                    }.onFailure { err ->
                        localState.value =
                            localState.value.copy(
                                isAuthBusy = false,
                                authErrorMessage = err.message ?: resString(R.string.msg_reset_failed),
                            )
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                localState.value =
                    localState.value.copy(
                        isAuthBusy = false,
                        authErrorMessage = e.message ?: resString(R.string.msg_reset_failed),
                    )
            }
        }
    }

    fun syncCloudNow(accountState: AccountState, prefs: UserPreferences) {
        val signedIn = accountState as? AccountState.SignedIn
        if (signedIn == null) {
            postStatus(resString(R.string.msg_sign_in_to_sync))
            return
        }
        scope.launch(Dispatchers.IO) {
            try {
                val payload = container.repository.buildBackupPayload()
                container.cloudSyncRepository
                    .syncNow(signedIn.uid, payload, prefs)
                    .onSuccess { res -> postStatus(resString(R.string.msg_synced_to_cloud, res.itemCount)) }
                    .onFailure { err -> postStatus(err.message ?: resString(R.string.msg_cloud_sync_failed)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                postStatus(e.message ?: resString(R.string.msg_cloud_sync_failed))
            }
        }
    }

    fun restoreFromCloud(accountState: AccountState) {
        val signedIn = accountState as? AccountState.SignedIn ?: return
        scope.launch(Dispatchers.IO) {
            try {
                container.cloudSyncRepository
                    .restoreLatest(signedIn.uid)
                    .onSuccess { payload ->
                        if (payload == null) {
                            postStatus(resString(R.string.msg_no_cloud_backup))
                        } else {
                            runCatching { container.repository.restoreBackupPayload(payload) }
                                .onSuccess { count ->
                                    postStatus(resString(R.string.msg_restored_from_cloud, count))
                                }.onFailure { err ->
                                    if (err is CancellationException) throw err
                                    postStatus(err.message ?: resString(R.string.msg_cloud_restore_failed))
                                }
                        }
                    }.onFailure { err -> postStatus(err.message ?: resString(R.string.msg_cloud_restore_failed)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                postStatus(e.message ?: resString(R.string.msg_cloud_restore_failed))
            }
        }
    }

    fun performDeleteAccount() {
        scope.launch {
            localState.value = localState.value.copy(isAuthBusy = true, authErrorMessage = null)
            try {
                val result =
                    withContext(Dispatchers.IO) {
                        container.accountAuthRepository.deleteAccount { uid ->
                            container.cloudSyncRepository.deleteCloudUserData(uid)
                        }
                    }
                when (result) {
                    DeleteAccountResult.Success -> {
                        container.cloudSyncRepository.resetLocalSyncState()
                        persistReauthPrompt(savedStateHandle, null)
                        localState.value =
                            localState.value.copy(
                                isAuthBusy = false,
                                reauthPrompt = null,
                                statusMessage = resString(R.string.msg_cloud_account_deleted),
                            )
                    }
                    is DeleteAccountResult.RequiresRecentLogin -> {
                        val prompt = ReauthPromptState(result.providerKind, result.email, result.message)
                        persistReauthPrompt(savedStateHandle, prompt)
                        localState.value = localState.value.copy(isAuthBusy = false, reauthPrompt = prompt)
                    }
                    is DeleteAccountResult.Failure ->
                        localState.value = localState.value.copy(isAuthBusy = false, statusMessage = result.message)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                localState.value =
                    localState.value.copy(
                        isAuthBusy = false,
                        statusMessage = e.message ?: resString(R.string.msg_action_failed),
                    )
            }
        }
    }

    fun reauthAndDelete(reauthBlock: suspend () -> Result<Unit>) {
        scope.launch {
            localState.value = localState.value.copy(isAuthBusy = true, authErrorMessage = null)
            try {
                reauthBlock()
                    .onSuccess {
                        persistReauthPrompt(savedStateHandle, null)
                        localState.value = localState.value.copy(reauthPrompt = null)
                        performDeleteAccount()
                    }.onFailure { err ->
                        localState.value =
                            localState.value.copy(
                                isAuthBusy = false,
                                authErrorMessage = err.message ?: resString(R.string.msg_verification_failed),
                            )
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                localState.value =
                    localState.value.copy(
                        isAuthBusy = false,
                        authErrorMessage = e.message ?: resString(R.string.msg_verification_failed),
                    )
            }
        }
    }

    fun generateAiPlan(snapshot: DebtThawUiState) {
        if (!snapshot.isPro) {
            postStatus(resString(R.string.msg_unlock_pro_ai))
            return
        }
        scope.launch {
            localState.value = localState.value.copy(isAdvisorLoading = true)
            try {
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
                                statusMessage = err.message ?: resString(R.string.msg_generate_plan_failed),
                            )
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                localState.value =
                    localState.value.copy(
                        isAdvisorLoading = false,
                        statusMessage = e.message ?: resString(R.string.msg_generate_plan_failed),
                    )
            }
        }
    }

    fun postStatus(message: String) {
        localState.value = localState.value.copy(statusMessage = message)
    }

    private fun resString(@StringRes resId: Int, vararg args: Any): String =
        AppLocaleManager.wrapContext(container.appContext).getString(resId, *args)
}

internal data class WidgetSnapshotInput(
    val debts: List<DebtItem>,
    val thawedFraction: Float,
    val totalCurrent: Long,
    val effectiveStrategy: PayoffStrategy,
    val debtFreeDate: YearMonth,
)

internal suspend fun refreshWidgetSnapshot(container: AppContainer, input: WidgetSnapshotInput) {
    val localized = AppLocaleManager.wrapContext(container.appContext)
    val snapshot =
        if (input.debts.isEmpty()) {
            WidgetSnapshot(
                debtFreeDateLabel = localized.getString(R.string.widget_add_a_debt),
                strategyLabel = localized.getString(PayoffStrategy.AVALANCHE.labelRes),
            )
        } else {
            val dateLabel =
                if (input.debts.all { it.isPaidOff }) {
                    localized.getString(R.string.ledger_debt_free_bang)
                } else {
                    CurrencyFormat.formatYearMonth(input.debtFreeDate)
                }
            WidgetSnapshot(
                debtFreeDateLabel = dateLabel,
                thawedPercent = (input.thawedFraction * 100f).toInt(),
                remainingBalanceLabel = CurrencyFormat.formatCents(input.totalCurrent, false),
                strategyLabel = localized.getString(input.effectiveStrategy.labelRes),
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
    val localized = AppLocaleManager.wrapContext(container.appContext)
    val res =
        if (asPdf) {
            container.pdfScheduleExporter.exportSchedulePdf(schedule)
        } else {
            container.pdfScheduleExporter.exportScheduleCsv(schedule)
        }
    res.map { file ->
        val mime = if (asPdf) "application/pdf" else "text/csv"
        val title = localized.getString(if (asPdf) R.string.share_pdf_title else R.string.share_csv_title)
        withContext(Dispatchers.Main) { container.pdfScheduleExporter.shareFile(file, mime, title) }
        localized.getString(if (asPdf) R.string.msg_exported_pdf else R.string.msg_exported_csv)
    }
}

internal suspend fun exportAndShareVault(container: AppContainer, passphrase: String): Result<String> =
    withContext(Dispatchers.IO) {
        val localized = AppLocaleManager.wrapContext(container.appContext)
        container.repository.exportEncryptedBackup(passphrase).onSuccess { envelope ->
            container.pdfScheduleExporter.exportEncryptedBackupFile(envelope).onSuccess { file ->
                withContext(Dispatchers.Main) {
                    container.pdfScheduleExporter.shareFile(
                        file,
                        "application/octet-stream",
                        localized.getString(R.string.share_vault_title),
                    )
                }
            }
        }
    }

internal suspend fun clearExportCacheFiles(container: AppContainer): Boolean = withContext(Dispatchers.IO) {
    runCatching {
        val exportDir = File(container.appContext.cacheDir, "exports")
        if (exportDir.exists()) exportDir.deleteRecursively() else true
    }.getOrElse { err ->
        if (err is CancellationException) throw err
        false
    }
}
