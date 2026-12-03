package io.appfactory.debtthaw.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.debtthaw.R
import io.appfactory.debtthaw.ui.components.GlacierThawHeroCanvas

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun AuthScreen(
    isBusy: Boolean,
    errorMessage: String?,
    passwordResetMessage: String?,
    isCloudAuthSupported: Boolean,
    onGoogleSignIn: () -> Unit,
    onEmailSignIn: (email: String, password: String) -> Unit,
    onEmailCreateAccount: (displayName: String, email: String, password: String) -> Unit,
    onForgotPassword: (email: String) -> Unit,
    onClearFeedback: () -> Unit,
    onContinueOffline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isCreateMode by rememberSaveable { mutableStateOf(false) }
    var displayName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var localValidationError by rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    Scaffold(
        modifier = modifier.fillMaxSize().semantics { testTagsAsResourceId = true }.testTag("screen_auth"),
        topBar = {
            AuthTopBar(isCreateMode = isCreateMode, onContinueOffline = onContinueOffline)
        },
    ) { innerPadding ->
        AuthBodyContent(
            isCreateMode = isCreateMode,
            isBusy = isBusy,
            isCloudAuthSupported = isCloudAuthSupported,
            displayName = displayName,
            email = email,
            password = password,
            passwordVisible = passwordVisible,
            errorText = localValidationError ?: errorMessage,
            resetMessage = passwordResetMessage,
            onGoogleSignIn = onGoogleSignIn,
            onSelectMode = { create ->
                isCreateMode = create
                localValidationError = null
                onClearFeedback()
            },
            onDisplayNameChange = { displayName = it },
            onEmailChange = {
                email = it
                localValidationError = null
                onClearFeedback()
            },
            onPasswordChange = {
                password = it
                localValidationError = null
                onClearFeedback()
            },
            onTogglePasswordVisible = { passwordVisible = !passwordVisible },
            onSubmit = {
                val validation = validateAuthForm(context, email, password, isCreateMode)
                if (validation != null) {
                    localValidationError = validation
                } else if (isCreateMode) {
                    onEmailCreateAccount(displayName, email, password)
                } else {
                    onEmailSignIn(email, password)
                }
            },
            onForgotPassword = {
                if (email.trim().contains("@")) {
                    localValidationError = null
                    onForgotPassword(email)
                } else {
                    localValidationError = context.getString(R.string.auth_error_forgot_email_required)
                }
            },
            onContinueOffline = onContinueOffline,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthTopBar(isCreateMode: Boolean, onContinueOffline: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text =
                stringResource(
                    if (isCreateMode) R.string.auth_title_create_account else R.string.auth_title_sign_in,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            IconButton(onClick = onContinueOffline, modifier = Modifier.testTag("btn_auth_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
            }
        },
        actions = {
            TextButton(onClick = onContinueOffline, modifier = Modifier.testTag("btn_auth_top_skip")) {
                Text(stringResource(R.string.action_offline))
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

@Composable
private fun AuthBodyContent(
    isCreateMode: Boolean,
    isBusy: Boolean,
    isCloudAuthSupported: Boolean,
    displayName: String,
    email: String,
    password: String,
    passwordVisible: Boolean,
    errorText: String?,
    resetMessage: String?,
    onGoogleSignIn: () -> Unit,
    onSelectMode: (Boolean) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onSubmit: () -> Unit,
    onForgotPassword: () -> Unit,
    onContinueOffline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding()
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        AuthHeroCard()
        if (!isCloudAuthSupported) {
            FossOfflineAuthNotice(onContinueOffline = onContinueOffline)
        } else {
            GoogleContinueButton(isBusy = isBusy, onClick = onGoogleSignIn)
            AuthDivider()
            AuthModeToggle(isCreateMode = isCreateMode, onSelectMode = onSelectMode)
            EmailPasswordCard(
                isCreateMode = isCreateMode,
                isBusy = isBusy,
                displayName = displayName,
                email = email,
                password = password,
                passwordVisible = passwordVisible,
                errorText = errorText,
                resetMessage = resetMessage,
                onDisplayNameChange = onDisplayNameChange,
                onEmailChange = onEmailChange,
                onPasswordChange = onPasswordChange,
                onTogglePasswordVisible = onTogglePasswordVisible,
                onSubmit = onSubmit,
                onForgotPassword = onForgotPassword,
            )
            OutlinedButton(
                onClick = onContinueOffline,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().testTag("btn_auth_continue_offline"),
            ) {
                Text(
                    stringResource(R.string.action_continue_without_account),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun AuthHeroCard() {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            GlacierThawHeroCanvas(heightDp = 112, contentLabel = stringResource(R.string.cd_glacier_sync_hero))
            Text(
                text = stringResource(R.string.auth_hero_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = stringResource(R.string.auth_hero_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun GoogleContinueButton(isBusy: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !isBusy,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("btn_auth_google"),
    ) {
        if (isBusy) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Icon(Icons.Rounded.AccountCircle, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.action_continue_with_google), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AuthDivider() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f))
        Text(
            text = stringResource(R.string.auth_divider_or_email),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun AuthModeToggle(isCreateMode: Boolean, onSelectMode: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = !isCreateMode,
            onClick = { onSelectMode(false) },
            label = {
                Text(stringResource(R.string.auth_title_sign_in), maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            modifier = Modifier.weight(1f).testTag("tab_auth_signin"),
        )
        FilterChip(
            selected = isCreateMode,
            onClick = { onSelectMode(true) },
            label = {
                Text(stringResource(R.string.auth_title_create_account), maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            modifier = Modifier.weight(1f).testTag("tab_auth_signup"),
        )
    }
}

@Composable
private fun EmailPasswordCard(
    isCreateMode: Boolean,
    isBusy: Boolean,
    displayName: String,
    email: String,
    password: String,
    passwordVisible: Boolean,
    errorText: String?,
    resetMessage: String?,
    onDisplayNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onSubmit: () -> Unit,
    onForgotPassword: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (isCreateMode) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = onDisplayNameChange,
                    label = { Text(stringResource(R.string.label_name_optional)) },
                    singleLine = true,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth().testTag("input_auth_name"),
                )
            }
            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                label = { Text(stringResource(R.string.label_email_address)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                singleLine = true,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().testTag("input_auth_email"),
            )
            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                label = {
                    Text(stringResource(if (isCreateMode) R.string.label_password_min6 else R.string.label_password))
                },
                visualTransformation =
                if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                trailingIcon = {
                    IconButton(
                        onClick = onTogglePasswordVisible,
                        modifier = Modifier.testTag("btn_toggle_password_visibility"),
                    ) {
                        Icon(
                            imageVector =
                            if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription =
                            stringResource(
                                if (passwordVisible) R.string.cd_hide_password else R.string.cd_show_password,
                            ),
                        )
                    }
                },
                singleLine = true,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().testTag("input_auth_password"),
            )

            AuthFeedbackBanners(errorText = errorText, resetMessage = resetMessage)
            Button(
                onClick = onSubmit,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().testTag("btn_auth_email_submit"),
            ) {
                Text(
                    stringResource(
                        if (isCreateMode) R.string.action_create_cloud_account else R.string.action_sign_in_email,
                    ),
                )
            }

            if (!isCreateMode) {
                TextButton(
                    onClick = onForgotPassword,
                    enabled = !isBusy,
                    modifier = Modifier.align(Alignment.End).testTag("btn_forgot_password"),
                ) {
                    Text(stringResource(R.string.action_forgot_password))
                }
            }
        }
    }
}

@Composable
private fun AuthFeedbackBanners(errorText: String?, resetMessage: String?) {
    if (!errorText.isNullOrBlank()) {
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().testTag("txt_auth_error"),
        ) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(10.dp),
            )
        }
    }

    if (!resetMessage.isNullOrBlank()) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().testTag("txt_auth_reset_sent"),
        ) {
            Text(
                text = resetMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(10.dp),
            )
        }
    }
}

@Composable
private fun FossOfflineAuthNotice(onContinueOffline: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(stringResource(R.string.auth_foss_title), style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = stringResource(R.string.auth_foss_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Button(onClick = onContinueOffline, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.action_return_offline_ledger))
            }
        }
    }
}

private fun validateAuthForm(context: Context, email: String, password: String, isCreateMode: Boolean): String? {
    val cleanEmail = email.trim()
    return when {
        !cleanEmail.contains("@") || !cleanEmail.contains(".") -> context.getString(R.string.auth_err_invalid_email)
        password.isBlank() -> context.getString(R.string.auth_err_empty_password)
        isCreateMode && password.length < 6 -> context.getString(R.string.auth_err_short_password)
        else -> null
    }
}
