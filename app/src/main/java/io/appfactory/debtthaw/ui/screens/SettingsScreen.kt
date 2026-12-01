package io.appfactory.debtthaw.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.debtthaw.BuildConfig
import io.appfactory.debtthaw.domain.model.ThemeMode
import io.appfactory.debtthaw.platform.AccountState
import io.appfactory.debtthaw.platform.AppTier
import io.appfactory.debtthaw.platform.DistributionInfo
import io.appfactory.debtthaw.ui.state.DebtThawUiState

@Composable
fun SettingsScreen(
    uiState: DebtThawUiState,
    onSetPreviewTier: (AppTier) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onExportEncryptedBackup: (String) -> Unit,
    onRestoreEncryptedBackup: (String, String) -> Unit,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("screen_settings"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "tier_card") {
            TierPreviewCard(
                tier = uiState.tier,
                onTogglePro = { enabled -> onSetPreviewTier(if (enabled) AppTier.PRO else AppTier.FREE) },
            )
        }

        item(key = "appearance_card") {
            AppearanceCard(
                themeMode = uiState.preferences.themeMode,
                dynamicColor = uiState.preferences.dynamicColorEnabled,
                onSelectTheme = onSetThemeMode,
                onToggleDynamicColor = onSetDynamicColor,
            )
        }

        item(key = "vault_backup_card") {
            EncryptedVaultCard(
                isPro = uiState.isPro,
                lastBackup = uiState.lastEncryptedBackup,
                onExport = onExportEncryptedBackup,
                onRestore = onRestoreEncryptedBackup,
                onUnlockPro = { onSetPreviewTier(AppTier.PRO) },
            )
        }

        item(key = "account_card") {
            AccountSyncCard(
                accountState = uiState.accountState,
                onSignIn = onSignInClick,
                onSignOut = onSignOutClick,
            )
        }

        item(key = "about_card") {
            AboutPrivacyCard()
        }
    }
}

@Composable
private fun TierPreviewCard(tier: AppTier, onTogglePro: (Boolean) -> Unit) {
    val isPro = tier == AppTier.PRO
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("card_tier_switcher"),
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isPro) "Pro Preview Active" else "Free Tier Active",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isPro) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("txt_tier_status"),
                )
                Text(
                    text = "Toggle Free <-> Pro Preview at runtime (Play Billing disabled).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = isPro,
                onCheckedChange = onTogglePro,
                modifier = Modifier.testTag("switch_pro_preview"),
            )
        }
    }
}

@Composable
private fun AppearanceCard(
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    onSelectTheme: (ThemeMode) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Appearance", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = themeMode == mode,
                        onClick = { onSelectTheme(mode) },
                        label = { Text(mode.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Material You Dynamic Color", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Off by default to preserve Nordic Ledger palette.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = dynamicColor,
                    onCheckedChange = onToggleDynamicColor,
                    modifier = Modifier.testTag("switch_dynamic_color"),
                )
            }
        }
    }
}

@Composable
private fun EncryptedVaultCard(
    isPro: Boolean,
    lastBackup: String?,
    onExport: (String) -> Unit,
    onRestore: (String, String) -> Unit,
    onUnlockPro: () -> Unit,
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
            Text("AES-256-GCM Encrypted Local Backup", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Encrypt your entire debt ledger with a local passphrase (PBKDF2-HMAC-SHA256).",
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { if (isPro) onExport(passphrase) else onUnlockPro() },
                    enabled = !isPro || passphrase.length >= 6,
                    modifier = Modifier.weight(1f).testTag("btn_encrypted_backup"),
                ) {
                    Text(
                        text = if (isPro) "Encrypt & Export" else "Unlock Pro",
                        maxLines = 1,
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
                    Text("Restore", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (isPro) {
                OutlinedTextField(
                    value = restorePayload,
                    onValueChange = { restorePayload = it },
                    label = { Text("Paste DT1:... backup envelope to restore") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun AccountSyncCard(accountState: AccountState, onSignIn: () -> Unit, onSignOut: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Optional Profile", style = MaterialTheme.typography.titleMedium)
            when (accountState) {
                AccountState.SignedOut -> {
                    Text(
                        text = "Running 100% offline. Account sign-in is completely optional.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(onClick = onSignIn) {
                        Text("Sign In (Optional)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                is AccountState.SignedIn -> {
                    Text(
                        text = "${accountState.displayName} (${accountState.provider})",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedButton(onClick = onSignOut) {
                        Text("Sign Out", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutPrivacyCard() {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("DebtThaw v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleSmall)
            Text(
                text = "Channel: ${DistributionInfo.CHANNEL}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Zero bank logins, zero ads, zero telemetry. Open-source under Apache-2.0.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
