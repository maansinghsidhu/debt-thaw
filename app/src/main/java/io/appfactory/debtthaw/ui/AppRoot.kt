package io.appfactory.debtthaw.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.debtthaw.R
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.platform.DistributionInfo
import io.appfactory.debtthaw.ui.screens.AuthScreen
import io.appfactory.debtthaw.ui.screens.LedgerScreen
import io.appfactory.debtthaw.ui.screens.PlanScreen
import io.appfactory.debtthaw.ui.screens.SettingsScreen
import io.appfactory.debtthaw.ui.screens.SimulatorScreen
import io.appfactory.debtthaw.ui.screens.SubscriptionScreen
import io.appfactory.debtthaw.ui.sheets.AddEditDebtSheet
import io.appfactory.debtthaw.ui.sheets.AddWindfallSheet
import io.appfactory.debtthaw.ui.sheets.LegalDocumentSheet
import io.appfactory.debtthaw.ui.sheets.LegalSheetType
import io.appfactory.debtthaw.ui.sheets.LogPaymentSheet
import io.appfactory.debtthaw.ui.state.DebtThawAction
import io.appfactory.debtthaw.ui.state.DebtThawUiState

private enum class AppOverlay {
    NONE,
    AUTH,
    SUBSCRIPTION,
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AppRoot(
    uiState: DebtThawUiState = DebtThawUiState(),
    onAction: (DebtThawAction) -> Unit = {},
    initialShortcutAction: String? = null,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableStateOf(DebtThawTab.LEDGER) }
    var activeOverlay by rememberSaveable { mutableStateOf(AppOverlay.NONE) }
    var legalSheet by rememberSaveable { mutableStateOf<LegalSheetType?>(null) }
    var showAddDebtSheet by rememberSaveable { mutableStateOf(false) }
    var editingDebtId by rememberSaveable { mutableStateOf<Long?>(null) }
    var paymentTargetDebtId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showAddWindfallSheet by rememberSaveable { mutableStateOf(false) }
    var localNotice by rememberSaveable { mutableStateOf<String?>(null) }
    var lastHandledAuthTick by rememberSaveable { mutableIntStateOf(uiState.authSuccessTick) }
    var lastHandledShortcut by rememberSaveable { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val activity = LocalContext.current as? Activity

    AppRootEffects(
        initialShortcutAction = initialShortcutAction,
        uiState = uiState,
        localNotice = localNotice,
        activeOverlay = activeOverlay,
        snackbarHostState = snackbarHostState,
        lastHandledAuthTick = lastHandledAuthTick,
        lastHandledShortcut = lastHandledShortcut,
        onShortcutHandled = { shortcut, debtId ->
            lastHandledShortcut = shortcut
            if (shortcut == "simulator") selectedTab = DebtThawTab.SIMULATOR
            if (shortcut == "plan") selectedTab = DebtThawTab.PLAN
            if (shortcut == "log_payment") {
                selectedTab = DebtThawTab.LEDGER
                if (debtId != null) paymentTargetDebtId = debtId
            }
        },
        onAuthSuccessTickHandled = { tick ->
            lastHandledAuthTick = tick
            if (activeOverlay == AppOverlay.AUTH) activeOverlay = AppOverlay.NONE
        },
        onClearLocalNotice = { localNotice = null },
        onClearRemoteStatus = { onAction(DebtThawAction.ClearStatus) },
        onCloseOverlay = { activeOverlay = AppOverlay.NONE },
    )

    AppRootContent(
        activeOverlay = activeOverlay,
        selectedTab = selectedTab,
        uiState = uiState,
        activity = activity,
        snackbarHostState = snackbarHostState,
        onSelectTab = { selectedTab = it },
        onSetOverlay = { activeOverlay = it },
        onOpenLegalSheet = { legalSheet = it },
        onNotify = { localNotice = it },
        onAddDebt = {
            editingDebtId = null
            showAddDebtSheet = true
        },
        onEditDebt = {
            editingDebtId = it.id
            showAddDebtSheet = true
        },
        onLogPayment = { paymentTargetDebtId = it.id },
        onAddWindfall = { showAddWindfallSheet = true },
        onAction = onAction,
        modifier = modifier,
    )

    DebtThawSheetsHost(
        showAddDebtSheet = showAddDebtSheet,
        editingDebt = editingDebtId?.let { id -> uiState.debts.firstOrNull { it.id == id } },
        paymentTargetDebt = paymentTargetDebtId?.let { id -> uiState.debts.firstOrNull { it.id == id } },
        showAddWindfallSheet = showAddWindfallSheet,
        legalSheet = legalSheet,
        onDismissAddDebt = {
            showAddDebtSheet = false
            editingDebtId = null
        },
        onDismissPayment = { paymentTargetDebtId = null },
        onDismissWindfall = { showAddWindfallSheet = false },
        onDismissLegalSheet = { legalSheet = null },
        onAction = onAction,
    )
}

@Composable
private fun AppRootEffects(
    initialShortcutAction: String?,
    uiState: DebtThawUiState,
    localNotice: String?,
    activeOverlay: AppOverlay,
    snackbarHostState: SnackbarHostState,
    lastHandledAuthTick: Int,
    lastHandledShortcut: String?,
    onShortcutHandled: (shortcut: String, targetDebtId: Long?) -> Unit,
    onAuthSuccessTickHandled: (Int) -> Unit,
    onClearLocalNotice: () -> Unit,
    onClearRemoteStatus: () -> Unit,
    onCloseOverlay: () -> Unit,
) {
    LaunchedEffect(initialShortcutAction, uiState.debts) {
        if (initialShortcutAction != null && initialShortcutAction != lastHandledShortcut) {
            when (initialShortcutAction) {
                "simulator", "plan" -> onShortcutHandled(initialShortcutAction, null)
                "log_payment" -> {
                    val target = uiState.debts.firstOrNull { !it.isPaidOff }
                    if (target != null) {
                        onShortcutHandled(initialShortcutAction, target.id)
                    } else {
                        onShortcutHandled("", null)
                    }
                }
            }
        }
    }
    LaunchedEffect(uiState.authSuccessTick) {
        if (uiState.authSuccessTick > lastHandledAuthTick) onAuthSuccessTickHandled(uiState.authSuccessTick)
    }
    LaunchedEffect(uiState.statusMessage, localNotice) {
        val msg = localNotice ?: uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            if (localNotice != null) onClearLocalNotice() else onClearRemoteStatus()
        }
    }
    BackHandler(enabled = activeOverlay != AppOverlay.NONE, onBack = onCloseOverlay)
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun AppRootContent(
    activeOverlay: AppOverlay,
    selectedTab: DebtThawTab,
    uiState: DebtThawUiState,
    activity: Activity?,
    snackbarHostState: SnackbarHostState,
    onSelectTab: (DebtThawTab) -> Unit,
    onSetOverlay: (AppOverlay) -> Unit,
    onOpenLegalSheet: (LegalSheetType) -> Unit,
    onNotify: (String) -> Unit,
    onAddDebt: () -> Unit,
    onEditDebt: (DebtItem) -> Unit,
    onLogPayment: (DebtItem) -> Unit,
    onAddWindfall: () -> Unit,
    onAction: (DebtThawAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (activeOverlay) {
        AppOverlay.AUTH ->
            AuthScreen(
                isBusy = uiState.isAuthBusy,
                errorMessage = uiState.authErrorMessage,
                passwordResetMessage = uiState.passwordResetMessage,
                isCloudAuthSupported = uiState.authCapabilities.isCloudAuthSupported,
                onGoogleSignIn = { onAction(DebtThawAction.SignInWithGoogle(activity)) },
                onEmailSignIn = { email, pwd -> onAction(DebtThawAction.SignInWithEmail(email, pwd)) },
                onEmailCreateAccount = { name, email, pwd ->
                    onAction(DebtThawAction.CreateAccountWithEmail(name, email, pwd))
                },
                onForgotPassword = { email -> onAction(DebtThawAction.SendPasswordReset(email)) },
                onClearFeedback = { onAction(DebtThawAction.ClearAuthFeedback) },
                onContinueOffline = { onSetOverlay(AppOverlay.NONE) },
                modifier = modifier,
            )
        AppOverlay.SUBSCRIPTION -> {
            LaunchedEffect(Unit) {
                if (uiState.isBillingLive) {
                    onAction(DebtThawAction.RefreshBillingCatalog)
                }
            }
            SubscriptionScreen(
                tier = uiState.tier,
                selectedPlan = uiState.selectedBillingPlan,
                billingCatalog = uiState.billingCatalog,
                isBillingLive = uiState.isBillingLive,
                isFossBuild = DistributionInfo.IS_FOSS,
                onSelectPlan = { onAction(DebtThawAction.SelectBillingPlan(it)) },
                onUpgradePlan = { onAction(DebtThawAction.UpgradePlan(it, activity)) },
                onRestorePurchases = { onAction(DebtThawAction.RestorePurchases) },
                onOpenPrivacyPolicy = { onOpenLegalSheet(LegalSheetType.PRIVACY_POLICY) },
                onOpenTerms = { onOpenLegalSheet(LegalSheetType.TERMS_OF_SERVICE) },
                onBack = { onSetOverlay(AppOverlay.NONE) },
                modifier = modifier,
            )
        }
        AppOverlay.NONE ->
            Scaffold(
                modifier = modifier.fillMaxSize().semantics { testTagsAsResourceId = true },
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    DebtThawTopBar(
                        isPro = uiState.isPro,
                        onOpenSubscription = { onSetOverlay(AppOverlay.SUBSCRIPTION) },
                    )
                },
                floatingActionButton = {
                    DebtThawFab(visible = selectedTab == DebtThawTab.LEDGER, onClick = onAddDebt)
                },
                bottomBar = { DebtThawBottomBar(selectedTab = selectedTab, onSelect = onSelectTab) },
            ) { innerPadding ->
                DebtThawTabHost(
                    selectedTab = selectedTab,
                    uiState = uiState,
                    activity = activity,
                    onAction = onAction,
                    onOpenAuth = { onSetOverlay(AppOverlay.AUTH) },
                    onOpenSubscription = { onSetOverlay(AppOverlay.SUBSCRIPTION) },
                    onOpenLegalSheet = onOpenLegalSheet,
                    onNotify = onNotify,
                    onAddDebt = onAddDebt,
                    onEditDebt = onEditDebt,
                    onLogPayment = onLogPayment,
                    onAddWindfall = onAddWindfall,
                    modifier = Modifier.padding(innerPadding),
                )
            }
    }
}

@Composable
private fun DebtThawFab(visible: Boolean, onClick: () -> Unit) {
    if (!visible) return
    FloatingActionButton(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("fab_add_debt"),
    ) {
        Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_add_debt))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DebtThawTopBar(isPro: Boolean, onOpenSubscription: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        actions = {
            Surface(
                color =
                if (isPro) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                shape = MaterialTheme.shapes.small,
                modifier =
                Modifier
                    .padding(end = 12.dp)
                    .clickable(onClick = onOpenSubscription)
                    .testTag("badge_tier"),
            ) {
                Text(
                    text = stringResource(if (isPro) R.string.badge_pro else R.string.badge_offline),
                    style = MaterialTheme.typography.labelSmall,
                    color =
                    if (isPro) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

@Composable
private fun DebtThawBottomBar(selectedTab: DebtThawTab, onSelect: (DebtThawTab) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        DebtThawTab.entries.forEach { tab ->
            val label = stringResource(tab.labelRes)
            NavigationBarItem(
                selected = selectedTab == tab,
                onClick = { onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = label) },
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag(tab.testTag),
            )
        }
    }
}

@Composable
private fun DebtThawTabHost(
    selectedTab: DebtThawTab,
    uiState: DebtThawUiState,
    activity: Activity?,
    onAction: (DebtThawAction) -> Unit,
    onOpenAuth: () -> Unit,
    onOpenSubscription: () -> Unit,
    onOpenLegalSheet: (LegalSheetType) -> Unit,
    onNotify: (String) -> Unit,
    onAddDebt: () -> Unit,
    onEditDebt: (DebtItem) -> Unit,
    onLogPayment: (DebtItem) -> Unit,
    onAddWindfall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (selectedTab) {
        DebtThawTab.LEDGER ->
            LedgerScreen(
                uiState = uiState,
                onAddDebtClick = onAddDebt,
                onEditDebtClick = onEditDebt,
                onDeleteDebtClick = { onAction(DebtThawAction.DeleteDebt(it)) },
                onLogPaymentClick = onLogPayment,
                onMoveDebtOrder = { id, up -> onAction(DebtThawAction.MoveDebtOrder(id, up)) },
                onLoadSampleClick = { onAction(DebtThawAction.LoadSamplePortfolio) },
                onDismissOnboarding = { onAction(DebtThawAction.CompleteOnboarding) },
                modifier = modifier,
            )
        DebtThawTab.PLAN ->
            PlanScreen(
                uiState = uiState,
                onSelectStrategy = { onAction(DebtThawAction.SelectStrategy(it)) },
                onExportPdf = { onAction(DebtThawAction.ExportPdf) },
                onExportCsv = { onAction(DebtThawAction.ExportCsv) },
                onOpenSubscription = onOpenSubscription,
                modifier = modifier,
            )
        DebtThawTab.SIMULATOR ->
            SimulatorScreen(
                uiState = uiState,
                onExtraMonthlyChange = { onAction(DebtThawAction.SetExtraMonthly(it)) },
                onBiweeklyChange = { onAction(DebtThawAction.SetBiweeklyBoost(it)) },
                onAddWindfallClick = onAddWindfall,
                onDeleteWindfall = { onAction(DebtThawAction.DeleteWindfall(it)) },
                onGenerateAiPlan = { onAction(DebtThawAction.GenerateAiPlan) },
                onUpdateRefinance = { onAction(DebtThawAction.UpdateRefinance(it)) },
                onOpenSubscription = onOpenSubscription,
                modifier = modifier,
            )
        DebtThawTab.SETTINGS ->
            SettingsScreen(
                uiState = uiState,
                onSetPreviewTier = { onAction(DebtThawAction.SetPreviewTier(it)) },
                onSetThemeMode = { onAction(DebtThawAction.SetThemeMode(it)) },
                onSetDynamicColor = { onAction(DebtThawAction.SetDynamicColor(it)) },
                onSelectStrategy = { onAction(DebtThawAction.SelectStrategy(it)) },
                onSetHapticsEnabled = { onAction(DebtThawAction.SetHapticsEnabled(it)) },
                onExportEncryptedBackup = { onAction(DebtThawAction.ExportEncryptedBackup(it)) },
                onRestoreEncryptedBackup = { env, pass ->
                    onAction(DebtThawAction.RestoreEncryptedBackup(env, pass))
                },
                onOpenAuth = onOpenAuth,
                onOpenSubscription = onOpenSubscription,
                onSyncNow = { onAction(DebtThawAction.SyncCloudNow) },
                onRestoreCloud = { onAction(DebtThawAction.RestoreFromCloud) },
                onSignOut = { onAction(DebtThawAction.SignOut) },
                onRequestDeleteAccount = { onAction(DebtThawAction.RequestDeleteAccount) },
                onReauthGoogleAndDelete = { onAction(DebtThawAction.ReauthenticateGoogleAndDelete(activity)) },
                onReauthEmailAndDelete = { pwd -> onAction(DebtThawAction.ReauthenticateEmailAndDelete(pwd)) },
                onCancelReauthDelete = { onAction(DebtThawAction.CancelAccountDeletionReauth) },
                onClearExportCache = { onAction(DebtThawAction.ClearExportCache) },
                onClearAllLocalData = { onAction(DebtThawAction.ClearAllLocalData) },
                onOpenLegalSheet = onOpenLegalSheet,
                onNotify = onNotify,
                modifier = modifier,
            )
    }
}

@Composable
private fun DebtThawSheetsHost(
    showAddDebtSheet: Boolean,
    editingDebt: DebtItem?,
    paymentTargetDebt: DebtItem?,
    showAddWindfallSheet: Boolean,
    legalSheet: LegalSheetType?,
    onDismissAddDebt: () -> Unit,
    onDismissPayment: () -> Unit,
    onDismissWindfall: () -> Unit,
    onDismissLegalSheet: () -> Unit,
    onAction: (DebtThawAction) -> Unit,
) {
    if (showAddDebtSheet) {
        AddEditDebtSheet(
            existing = editingDebt,
            onDismiss = onDismissAddDebt,
            onSave = { debt ->
                onAction(DebtThawAction.UpsertDebt(debt))
                onDismissAddDebt()
            },
        )
    }
    paymentTargetDebt?.let { target ->
        LogPaymentSheet(
            debt = target,
            onDismiss = onDismissPayment,
            onConfirm = { amount, isExtra, note ->
                onAction(DebtThawAction.LogPayment(target.id, amount, isExtra, note))
                onDismissPayment()
            },
        )
    }
    if (showAddWindfallSheet) {
        AddWindfallSheet(
            onDismiss = onDismissWindfall,
            onSave = { wf ->
                onAction(DebtThawAction.AddWindfall(wf))
                onDismissWindfall()
            },
        )
    }
    legalSheet?.let { type -> LegalDocumentSheet(type = type, onDismiss = onDismissLegalSheet) }
}
