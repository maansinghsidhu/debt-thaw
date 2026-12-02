package io.appfactory.debtthaw.ui.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import io.appfactory.debtthaw.BuildConfig
import io.appfactory.debtthaw.platform.AuthProviderKind
import io.appfactory.debtthaw.platform.DistributionInfo
import io.appfactory.debtthaw.ui.state.ReauthPromptState

@Composable
fun LogoutConfirmationDialog(onDismiss: () -> Unit, onConfirmLogout: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Out of Cloud Sync?") },
        text = {
            Text(
                "Your debts, payment history, and local backups stay safely on this device. " +
                    "Cloud sync will pause until you sign in again.",
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmLogout,
                modifier = Modifier.testTag("btn_confirm_logout"),
            ) {
                Text("Log Out")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
fun DeleteAccountStepOneDialog(email: String, onDismiss: () -> Unit, onProceedToFinalStep: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Cloud Account?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "This permanently deletes your DebtThaw cloud account ($email) and removes " +
                        "all synced cloud backups and preferences from our isolated database.",
                )
                Text(
                    "Your local on-device ledger remains intact unless you clear local data separately.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onProceedToFinalStep,
                colors =
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                modifier = Modifier.testTag("btn_delete_account_step1"),
            ) {
                Text("Continue")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Keep Account") }
        },
    )
}

@Composable
fun DeleteAccountStepTwoDialog(isBusy: Boolean, onDismiss: () -> Unit, onConfirmPermanentDelete: () -> Unit) {
    var confirmText by rememberSaveable { mutableStateOf("") }
    val confirmed = confirmText.trim().equals("DELETE", ignoreCase = true)

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        title = { Text("Confirm Permanent Deletion") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "This action cannot be undone. Type DELETE below to permanently erase your cloud account.",
                )
                OutlinedTextField(
                    value = confirmText,
                    onValueChange = { confirmText = it },
                    label = { Text("Type DELETE") },
                    singleLine = true,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth().testTag("input_delete_confirm"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmPermanentDelete,
                enabled = confirmed && !isBusy,
                colors =
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                modifier = Modifier.testTag("btn_confirm_delete_account"),
            ) {
                Text(if (isBusy) "Deleting..." else "Delete Forever")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) { Text("Cancel") }
        },
    )
}

@Composable
fun ReauthenticateForDeletionDialog(
    prompt: ReauthPromptState,
    isBusy: Boolean,
    errorMessage: String?,
    onReauthGoogle: () -> Unit,
    onReauthEmail: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var password by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        title = { Text("Verify Your Sign-In") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(prompt.message)
                if (prompt.providerKind == AuthProviderKind.EMAIL) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Current Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth().testTag("input_reauth_password"),
                    )
                }
                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (prompt.providerKind == AuthProviderKind.GOOGLE) {
                        onReauthGoogle()
                    } else {
                        onReauthEmail(password)
                    }
                },
                enabled = !isBusy && (prompt.providerKind != AuthProviderKind.EMAIL || password.isNotBlank()),
                modifier = Modifier.testTag("btn_confirm_reauth_delete"),
            ) {
                val label =
                    when {
                        isBusy -> "Verifying..."
                        prompt.providerKind == AuthProviderKind.GOOGLE -> "Verify with Google"
                        else -> "Verify & Delete"
                    }
                Text(label)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) { Text("Cancel") }
        },
    )
}

@Composable
fun ConfirmDestructiveActionDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors =
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

enum class LegalSheetType {
    PRIVACY_POLICY,
    TERMS_OF_SERVICE,
    OPEN_SOURCE_LICENSES,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalDocumentSheet(type: LegalSheetType, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val title =
        when (type) {
            LegalSheetType.PRIVACY_POLICY -> "Privacy Policy"
            LegalSheetType.TERMS_OF_SERVICE -> "Terms of Service"
            LegalSheetType.OPEN_SOURCE_LICENSES -> "Open-Source Licenses"
        }
    val sections =
        when (type) {
            LegalSheetType.PRIVACY_POLICY -> privacyPolicySections()
            LegalSheetType.TERMS_OF_SERVICE -> termsOfServiceSections()
            LegalSheetType.OPEN_SOURCE_LICENSES -> openSourceLicenseSections()
        }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier =
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "DebtThaw v${BuildConfig.VERSION_NAME} • ${DistributionInfo.CHANNEL}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            sections.forEach { (heading, body) ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = heading, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Close")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

private fun privacyPolicySections(): List<Pair<String, String>> = listOf(
    "1. Offline-First & Zero Bank Logins" to
        "DebtThaw never asks for bank credentials, account numbers, or third-party aggregator logins. " +
        "All debt entries, payment logs, and windfalls are stored locally on your device in an SQLite database.",
    "2. Zero Ads & Zero Analytics Trackers" to
        "DebtThaw contains no advertising SDKs, no behavioral analytics, and no telemetry. " +
        "The FOSS build has zero network permissions.",
    "3. Optional Cloud Sync (Google Play Build Only)" to
        "If you choose to sign in with Google or Email in the Google Play edition, your account is isolated " +
        "to DebtThaw's dedicated authentication tenant and encrypted ledger snapshots are stored only under " +
        "your user ID in DebtThaw's dedicated Firestore database.",
    "4. Account & Data Deletion" to
        "You can log out at any time (preserving local data) or permanently delete your cloud account and " +
        "all synced cloud records directly from Settings -> Account -> Delete Account.",
)

private fun termsOfServiceSections(): List<Pair<String, String>> = listOf(
    "1. Educational & Planning Purpose" to
        "DebtThaw provides mathematical amortization schedules, snowball/avalanche comparisons, and " +
        "refinance breakeven estimates for personal planning only. " +
        "It does not constitute financial, tax, or legal advice.",
    "2. User Responsibility" to
        "Always verify payoff amounts, APRs, and prepayment terms directly with your lenders before " +
        "making lump-sum payments or refinancing.",
    "3. Subscriptions & Billing" to
        "Optional DebtThaw Pro features are offered via monthly, annual, or lifetime plans managed through " +
        "Google Play. You may restore or cancel subscriptions anytime in Google Play Account Subscriptions.",
    "4. Open-Source License" to
        "DebtThaw is open-source software licensed under the Apache License, Version 2.0.",
)

private fun openSourceLicenseSections(): List<Pair<String, String>> = listOf(
    "DebtThaw" to "Apache License 2.0 — Copyright (c) App Factory Contributors",
    "Jetpack Compose, Room, DataStore & Glance" to "Apache License 2.0 — The Android Open Source Project",
    "Kotlin & kotlinx.coroutines / kotlinx.serialization" to "Apache License 2.0 — JetBrains s.r.o.",
    "Plus Jakarta Sans & JetBrains Mono" to "SIL Open Font License 1.1 (bundled locally)",
)
