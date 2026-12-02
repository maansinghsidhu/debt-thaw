package io.appfactory.debtthaw.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.debtthaw.BuildConfig
import io.appfactory.debtthaw.domain.model.PayoffStrategy
import io.appfactory.debtthaw.domain.model.ThemeMode
import io.appfactory.debtthaw.platform.AccountState
import io.appfactory.debtthaw.platform.AppTier
import io.appfactory.debtthaw.platform.DistributionInfo
import io.appfactory.debtthaw.ui.sheets.ConfirmDestructiveActionDialog
import io.appfactory.debtthaw.ui.sheets.DeleteAccountStepOneDialog
import io.appfactory.debtthaw.ui.sheets.DeleteAccountStepTwoDialog
import io.appfactory.debtthaw.ui.sheets.LegalSheetType
import io.appfactory.debtthaw.ui.sheets.LogoutConfirmationDialog
import io.appfactory.debtthaw.ui.sheets.ReauthenticateForDeletionDialog
import io.appfactory.debtthaw.ui.state.DebtThawUiState

@Composable
fun SettingsScreen(
    uiState: DebtThawUiState,
    onSetPreviewTier: (AppTier) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSelectStrategy: (PayoffStrategy) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onExportEncryptedBackup: (String) -> Unit,
    onRestoreEncryptedBackup: (String, String) -> Unit,
    onOpenAuth: () -> Unit,
    onOpenSubscription: () -> Unit,
    onSyncNow: () -> Unit,
    onRestoreCloud: () -> Unit,
    onSignOut: () -> Unit,
    onRequestDeleteAccount: () -> Unit,
    onReauthGoogleAndDelete: () -> Unit,
    onReauthEmailAndDelete: (String) -> Unit,
    onCancelReauthDelete: () -> Unit,
    onClearExportCache: () -> Unit,
    onClearAllLocalData: () -> Unit,
    onOpenLegalSheet: (LegalSheetType) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    var deleteAccountStep by rememberSaveable { mutableStateOf(0) }
    var showClearCacheDialog by rememberSaveable { mutableStateOf(false) }
    var showClearLocalDialog by rememberSaveable { mutableStateOf(false) }
    var devSectionExpanded by rememberSaveable { mutableStateOf(false) }

    SettingsLazyList(
        uiState = uiState,
        context = context,
        devSectionExpanded = devSectionExpanded,
        onToggleDevSection = { devSectionExpanded = !devSectionExpanded },
        onSetPreviewTier = onSetPreviewTier,
        onSetThemeMode = onSetThemeMode,
        onSetDynamicColor = onSetDynamicColor,
        onSelectStrategy = onSelectStrategy,
        onSetHapticsEnabled = onSetHapticsEnabled,
        onExportEncryptedBackup = onExportEncryptedBackup,
        onRestoreEncryptedBackup = onRestoreEncryptedBackup,
        onOpenAuth = onOpenAuth,
        onOpenSubscription = onOpenSubscription,
        onSyncNow = onSyncNow,
        onRestoreCloud = onRestoreCloud,
        onRequestLogout = { showLogoutDialog = true },
        onRequestDeleteAccount = { deleteAccountStep = 1 },
        onRequestClearCache = { showClearCacheDialog = true },
        onRequestClearLocalData = { showClearLocalDialog = true },
        onOpenLegalSheet = onOpenLegalSheet,
        onNotify = onNotify,
        modifier = modifier,
    )

    SettingsDialogsHost(
        uiState = uiState,
        showLogoutDialog = showLogoutDialog,
        deleteAccountStep = deleteAccountStep,
        showClearCacheDialog = showClearCacheDialog,
        showClearLocalDialog = showClearLocalDialog,
        onDismissLogout = { showLogoutDialog = false },
        onConfirmLogout = {
            showLogoutDialog = false
            onSignOut()
        },
        onChangeDeleteStep = { deleteAccountStep = it },
        onRequestDeleteAccount = onRequestDeleteAccount,
        onReauthGoogleAndDelete = onReauthGoogleAndDelete,
        onReauthEmailAndDelete = onReauthEmailAndDelete,
        onCancelReauthDelete = onCancelReauthDelete,
        onDismissClearCache = { showClearCacheDialog = false },
        onConfirmClearCache = {
            showClearCacheDialog = false
            onClearExportCache()
        },
        onDismissClearLocal = { showClearLocalDialog = false },
        onConfirmClearLocal = {
            showClearLocalDialog = false
            onClearAllLocalData()
        },
    )
}

@Composable
private fun SettingsLazyList(
    uiState: DebtThawUiState,
    context: Context,
    devSectionExpanded: Boolean,
    onToggleDevSection: () -> Unit,
    onSetPreviewTier: (AppTier) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSelectStrategy: (PayoffStrategy) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onExportEncryptedBackup: (String) -> Unit,
    onRestoreEncryptedBackup: (String, String) -> Unit,
    onOpenAuth: () -> Unit,
    onOpenSubscription: () -> Unit,
    onSyncNow: () -> Unit,
    onRestoreCloud: () -> Unit,
    onRequestLogout: () -> Unit,
    onRequestDeleteAccount: () -> Unit,
    onRequestClearCache: () -> Unit,
    onRequestClearLocalData: () -> Unit,
    onOpenLegalSheet: (LegalSheetType) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("screen_settings"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "account_card") {
            AccountCloudCard(
                accountState = uiState.accountState,
                capabilities = uiState.authCapabilities,
                syncStatus = uiState.cloudSyncStatus,
                onOpenAuth = onOpenAuth,
                onSyncNow = onSyncNow,
                onRestoreCloud = onRestoreCloud,
                onRequestLogout = onRequestLogout,
                onRequestDeleteAccount = onRequestDeleteAccount,
            )
        }
        item(key = "plan_card") {
            PlanManagementCard(tier = uiState.tier, onOpenSubscription = onOpenSubscription)
        }
        item(key = "preferences_card") {
            PreferencesCard(
                themeMode = uiState.preferences.themeMode,
                dynamicColor = uiState.preferences.dynamicColorEnabled,
                defaultStrategy = uiState.effectiveStrategy,
                isPro = uiState.isPro,
                hapticsEnabled = uiState.preferences.hapticsEnabled,
                onSelectTheme = onSetThemeMode,
                onToggleDynamicColor = onSetDynamicColor,
                onSelectStrategy = onSelectStrategy,
                onToggleHaptics = onSetHapticsEnabled,
                onOpenSubscription = onOpenSubscription,
            )
        }
        item(key = "data_privacy_card") {
            DataPrivacyCard(
                isPro = uiState.isPro,
                lastBackup = uiState.lastEncryptedBackup,
                onExport = onExportEncryptedBackup,
                onRestore = onRestoreEncryptedBackup,
                onOpenSubscription = onOpenSubscription,
                onRequestClearCache = onRequestClearCache,
                onRequestClearLocalData = onRequestClearLocalData,
                onOpenPrivacyPolicy = { onOpenLegalSheet(LegalSheetType.PRIVACY_POLICY) },
                onOpenTerms = { onOpenLegalSheet(LegalSheetType.TERMS_OF_SERVICE) },
            )
        }
        item(key = "about_card") {
            AboutGrowthCard(
                onRateApp = { openRateApp(context, onNotify) },
                onShareApp = { shareDebtThaw(context) },
                onSendFeedback = { openFeedbackEmail(context, onNotify) },
                onOpenLicenses = { onOpenLegalSheet(LegalSheetType.OPEN_SOURCE_LICENSES) },
            )
        }
        item(key = "developer_preview_card") {
            CollapsibleDeveloperSection(
                expanded = devSectionExpanded,
                tier = uiState.tier,
                onToggleExpanded = onToggleDevSection,
                onToggleProPreview = { enabled -> onSetPreviewTier(if (enabled) AppTier.PRO else AppTier.FREE) },
            )
        }
    }
}

@Composable
private fun SettingsDialogsHost(
    uiState: DebtThawUiState,
    showLogoutDialog: Boolean,
    deleteAccountStep: Int,
    showClearCacheDialog: Boolean,
    showClearLocalDialog: Boolean,
    onDismissLogout: () -> Unit,
    onConfirmLogout: () -> Unit,
    onChangeDeleteStep: (Int) -> Unit,
    onRequestDeleteAccount: () -> Unit,
    onReauthGoogleAndDelete: () -> Unit,
    onReauthEmailAndDelete: (String) -> Unit,
    onCancelReauthDelete: () -> Unit,
    onDismissClearCache: () -> Unit,
    onConfirmClearCache: () -> Unit,
    onDismissClearLocal: () -> Unit,
    onConfirmClearLocal: () -> Unit,
) {
    if (showLogoutDialog) {
        LogoutConfirmationDialog(onDismiss = onDismissLogout, onConfirmLogout = onConfirmLogout)
    }

    val signedInEmail = (uiState.accountState as? AccountState.SignedIn)?.email.orEmpty()
    if (deleteAccountStep == 1) {
        DeleteAccountStepOneDialog(
            email = signedInEmail.ifBlank { "signed-in account" },
            onDismiss = { onChangeDeleteStep(0) },
            onProceedToFinalStep = { onChangeDeleteStep(2) },
        )
    } else if (deleteAccountStep == 2) {
        DeleteAccountStepTwoDialog(
            isBusy = uiState.isAuthBusy,
            onDismiss = { onChangeDeleteStep(0) },
            onConfirmPermanentDelete = {
                onChangeDeleteStep(0)
                onRequestDeleteAccount()
            },
        )
    }

    uiState.reauthPrompt?.let { prompt ->
        ReauthenticateForDeletionDialog(
            prompt = prompt,
            isBusy = uiState.isAuthBusy,
            errorMessage = uiState.authErrorMessage,
            onReauthGoogle = onReauthGoogleAndDelete,
            onReauthEmail = onReauthEmailAndDelete,
            onDismiss = onCancelReauthDelete,
        )
    }

    if (showClearCacheDialog) {
        ConfirmDestructiveActionDialog(
            title = "Clear Export Cache?",
            body = "Removes temporary exported PDF, CSV, and vault files from app cache. " +
                "Your debt ledger is untouched.",
            confirmLabel = "Clear Cache",
            onDismiss = onDismissClearCache,
            onConfirm = onConfirmClearCache,
        )
    }

    if (showClearLocalDialog) {
        ConfirmDestructiveActionDialog(
            title = "Clear All Local Debts?",
            body = "Permanently erases all debts, payment records, and windfalls stored on this device.",
            confirmLabel = "Erase Local Data",
            onDismiss = onDismissClearLocal,
            onConfirm = onConfirmClearLocal,
        )
    }
}

@Composable
private fun DataPrivacyCard(
    isPro: Boolean,
    lastBackup: String?,
    onExport: (String) -> Unit,
    onRestore: (String, String) -> Unit,
    onOpenSubscription: () -> Unit,
    onRequestClearCache: () -> Unit,
    onRequestClearLocalData: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTerms: () -> Unit,
) {
    var passphrase by rememberSaveable { mutableStateOf("") }
    var restorePayload by rememberSaveable { mutableStateOf("") }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("card_encrypted_vault"),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Data & Privacy", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "AES-256-GCM Encrypted Local Backup (PBKDF2-HMAC-SHA256).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = passphrase,
                onValueChange = { passphrase = it },
                label = { Text("Vault Passphrase (min 6 chars)") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                enabled = isPro,
                modifier = Modifier.fillMaxWidth().testTag("input_vault_passphrase"),
            )
            VaultActionButtonsRow(
                isPro = isPro,
                passphrase = passphrase,
                restorePayload = restorePayload,
                lastBackup = lastBackup,
                onExport = onExport,
                onRestore = onRestore,
                onOpenSubscription = onOpenSubscription,
            )
            if (isPro) {
                OutlinedTextField(
                    value = restorePayload,
                    onValueChange = { restorePayload = it },
                    label = { Text("Paste DT1:... backup envelope to restore") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            HorizontalDivider()
            LocalMaintenanceRow(
                onRequestClearCache = onRequestClearCache,
                onRequestClearLocalData = onRequestClearLocalData,
            )
            LegalLinksRow(onOpenPrivacyPolicy = onOpenPrivacyPolicy, onOpenTerms = onOpenTerms)
        }
    }
}

@Composable
private fun VaultActionButtonsRow(
    isPro: Boolean,
    passphrase: String,
    restorePayload: String,
    lastBackup: String?,
    onExport: (String) -> Unit,
    onRestore: (String, String) -> Unit,
    onOpenSubscription: () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = { if (isPro) onExport(passphrase) else onOpenSubscription() },
            enabled = !isPro || passphrase.length >= 6,
            modifier = Modifier.weight(1f).testTag("btn_encrypted_backup"),
        ) {
            Text(
                text = if (isPro) "Encrypt & Export" else "Unlock Pro",
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val hasBackupSource = restorePayload.isNotBlank() || !lastBackup.isNullOrBlank()
        OutlinedButton(
            onClick = {
                val source = restorePayload.ifBlank { lastBackup.orEmpty() }
                if (source.isNotBlank()) onRestore(source, passphrase)
            },
            enabled = isPro && passphrase.length >= 6 && hasBackupSource,
            modifier = Modifier.weight(1f).testTag("btn_encrypted_restore"),
        ) {
            Text("Restore", maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun LocalMaintenanceRow(
    onRequestClearCache: () -> Unit,
    onRequestClearLocalData: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = onRequestClearCache,
            modifier = Modifier.weight(1f).testTag("btn_clear_cache"),
        ) {
            Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Clear Cache", maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
            onClick = onRequestClearLocalData,
            modifier = Modifier.weight(1f).testTag("btn_clear_local_data"),
        ) {
            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Erase Local", maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

private fun openRateApp(context: Context, onNotify: (String) -> Unit) {
    val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${context.packageName}"))
    val webIntent =
        Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}"),
        )
    runCatching { context.startActivity(marketIntent) }
        .recoverCatching { context.startActivity(webIntent) }
        .onFailure { onNotify("No store app available on this device.") }
}

private fun shareDebtThaw(context: Context) {
    val shareText =
        "Plan your debt-free date privately with DebtThaw — offline Snowball & Avalanche payoff calculator " +
            "with zero bank logins: https://github.com/maansinghsidhu/debt-thaw"
    val intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "DebtThaw — Offline Debt Payoff Planner")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
    runCatching { context.startActivity(Intent.createChooser(intent, "Share DebtThaw")) }
}

private fun openFeedbackEmail(context: Context, onNotify: (String) -> Unit) {
    val subject = Uri.encode("DebtThaw v${BuildConfig.VERSION_NAME} (${DistributionInfo.CHANNEL}) Feedback")
    val intent =
        Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:support@appfactory.io?subject=$subject")
        }
    runCatching { context.startActivity(intent) }
        .onFailure { onNotify("No email app found. Reach out via GitHub Issues.") }
}
