package io.appfactory.debtthaw.ui.sheets

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.debtthaw.BuildConfig
import io.appfactory.debtthaw.R
import io.appfactory.debtthaw.platform.AuthProviderKind
import io.appfactory.debtthaw.platform.DistributionInfo
import io.appfactory.debtthaw.ui.state.ReauthPromptState

@Composable
fun LogoutConfirmationDialog(onDismiss: () -> Unit, onConfirmLogout: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_logout_title)) },
        text = { Text(stringResource(R.string.dialog_logout_body)) },
        confirmButton = {
            Button(
                onClick = onConfirmLogout,
                modifier = Modifier.testTag("btn_confirm_logout"),
            ) {
                Text(stringResource(R.string.action_log_out))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
fun DeleteAccountStepOneDialog(email: String, onDismiss: () -> Unit, onProceedToFinalStep: () -> Unit) {
    val context = LocalContext.current
    val deletionPortalUrl = stringResource(R.string.url_delete_account)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_delete_step1_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.dialog_delete_step1_body, email))
                Text(
                    stringResource(R.string.dialog_delete_step1_local_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!DistributionInfo.IS_FOSS) {
                    TextButton(
                        onClick = { openExternalUrl(context, deletionPortalUrl) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("btn_account_deletion_portal_dialog"),
                    ) {
                        Text(
                            text = stringResource(R.string.action_account_deletion_portal),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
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
                Text(stringResource(R.string.action_continue))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_keep_account)) }
        },
    )
}

@Composable
fun DeleteAccountStepTwoDialog(isBusy: Boolean, onDismiss: () -> Unit, onConfirmPermanentDelete: () -> Unit) {
    var confirmText by rememberSaveable { mutableStateOf("") }
    val confirmed = confirmText.trim().equals("DELETE", ignoreCase = true)

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        title = { Text(stringResource(R.string.dialog_delete_step2_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.dialog_delete_step2_body))
                OutlinedTextField(
                    value = confirmText,
                    onValueChange = { confirmText = it },
                    label = { Text(stringResource(R.string.label_type_delete)) },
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
                Text(stringResource(if (isBusy) R.string.action_deleting else R.string.action_delete_forever))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) { Text(stringResource(R.string.action_cancel)) }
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
        title = { Text(stringResource(R.string.dialog_reauth_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(prompt.message)
                if (prompt.providerKind == AuthProviderKind.EMAIL) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(stringResource(R.string.label_current_password)) },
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
                val labelRes =
                    when {
                        isBusy -> R.string.action_verifying
                        prompt.providerKind == AuthProviderKind.GOOGLE -> R.string.action_verify_google
                        else -> R.string.action_verify_delete
                    }
                Text(stringResource(labelRes))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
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
        modifier = Modifier.semantics { testTagsAsResourceId = true }.testTag("dialog_confirm_destructive"),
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
                modifier = Modifier.testTag("btn_confirm_destructive"),
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("btn_cancel_destructive")) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

enum class LegalSheetType {
    PRIVACY_POLICY,
    TERMS_OF_SERVICE,
    OPEN_SOURCE_LICENSES,
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun LegalDocumentSheet(type: LegalSheetType, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val title =
        when (type) {
            LegalSheetType.PRIVACY_POLICY -> stringResource(R.string.legal_privacy_policy)
            LegalSheetType.TERMS_OF_SERVICE -> stringResource(R.string.legal_terms_of_service)
            LegalSheetType.OPEN_SOURCE_LICENSES -> stringResource(R.string.legal_open_source_licenses)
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
                .semantics { testTagsAsResourceId = true }
                .testTag("sheet_legal_document")
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.headlineSmall)
            Text(
                text =
                stringResource(
                    R.string.about_version_channel,
                    BuildConfig.VERSION_NAME,
                    DistributionInfo.CHANNEL,
                ),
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
            if (type == LegalSheetType.PRIVACY_POLICY) {
                PrivacyPolicyExternalLinks()
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().testTag("btn_close_legal_sheet"),
                ) {
                    Text(stringResource(R.string.action_close))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PrivacyPolicyExternalLinks() {
    val context = LocalContext.current
    val privacyUrl = stringResource(R.string.url_privacy_policy)
    val deletionUrl = stringResource(R.string.url_delete_account)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        TextButton(
            onClick = { openExternalUrl(context, privacyUrl) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_open_privacy_policy_web"),
        ) {
            Text(
                text = stringResource(R.string.action_open_privacy_policy_web),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        TextButton(
            onClick = { openExternalUrl(context, deletionUrl) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_open_deletion_portal_privacy"),
        ) {
            Text(
                text = stringResource(R.string.action_account_deletion_portal),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun openExternalUrl(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    runCatching { context.startActivity(intent) }
}

@Composable
private fun privacyPolicySections(): List<Pair<String, String>> = listOf(
    stringResource(R.string.privacy_h1) to stringResource(R.string.privacy_b1),
    stringResource(R.string.privacy_h2) to stringResource(R.string.privacy_b2),
    stringResource(R.string.privacy_h3) to stringResource(R.string.privacy_b3),
    stringResource(R.string.privacy_h4) to stringResource(R.string.privacy_b4),
)

@Composable
private fun termsOfServiceSections(): List<Pair<String, String>> = listOf(
    stringResource(R.string.terms_h1) to stringResource(R.string.terms_b1),
    stringResource(R.string.terms_h2) to stringResource(R.string.terms_b2),
    stringResource(R.string.terms_h3) to stringResource(R.string.terms_b3),
    stringResource(R.string.terms_h4) to stringResource(R.string.terms_b4),
)

@Composable
private fun openSourceLicenseSections(): List<Pair<String, String>> = listOf(
    stringResource(R.string.app_name) to stringResource(R.string.license_debtthaw_body),
    stringResource(R.string.license_jetpack_title) to stringResource(R.string.license_jetpack_body),
    stringResource(R.string.license_kotlin_title) to stringResource(R.string.license_kotlin_body),
    stringResource(R.string.license_fonts_title) to stringResource(R.string.license_fonts_body),
)
