package io.appfactory.debtthaw.ui

import android.app.Activity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.platform.AppTier
import io.appfactory.debtthaw.ui.screens.LedgerScreen
import io.appfactory.debtthaw.ui.screens.PlanScreen
import io.appfactory.debtthaw.ui.screens.SettingsScreen
import io.appfactory.debtthaw.ui.screens.SimulatorScreen
import io.appfactory.debtthaw.ui.sheets.AddEditDebtSheet
import io.appfactory.debtthaw.ui.sheets.AddWindfallSheet
import io.appfactory.debtthaw.ui.sheets.LogPaymentSheet
import io.appfactory.debtthaw.ui.state.DebtThawAction
import io.appfactory.debtthaw.ui.state.DebtThawUiState

enum class DebtThawTab(
    val label: String,
    val icon: ImageVector,
    val testTag: String,
) {
    LEDGER("Ledger", Icons.Rounded.AccountBalanceWallet, "nav_ledger"),
    PLAN("Plan", Icons.Rounded.AutoGraph, "nav_plan"),
    SIMULATOR("Simulate", Icons.Rounded.Tune, "nav_simulator"),
    SETTINGS("Settings", Icons.Rounded.Settings, "nav_settings"),
}

@Composable
fun AppRoot(
    uiState: DebtThawUiState = DebtThawUiState(),
    onAction: (DebtThawAction) -> Unit = {},
    initialShortcutAction: String? = null,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable {
        mutableStateOf(
            when (initialShortcutAction) {
                "simulator" -> DebtThawTab.SIMULATOR
                "plan" -> DebtThawTab.PLAN
                else -> DebtThawTab.LEDGER
            },
        )
    }
    var showAddDebtSheet by rememberSaveable { mutableStateOf(false) }
    var editingDebt by remember { mutableStateOf<DebtItem?>(null) }
    var paymentTargetDebt by remember { mutableStateOf<DebtItem?>(null) }
    var showAddWindfallSheet by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val activity = LocalContext.current as? Activity

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onAction(DebtThawAction.ClearStatus)
        }
    }

    LaunchedEffect(initialShortcutAction, uiState.debts) {
        if (initialShortcutAction == "log_payment" && paymentTargetDebt == null) {
            uiState.debts.firstOrNull { !it.isPaidOff }?.let { paymentTargetDebt = it }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { DebtThawTopBar(isPro = uiState.isPro) },
        floatingActionButton = {
            if (selectedTab == DebtThawTab.LEDGER) {
                FloatingActionButton(
                    onClick = {
                        editingDebt = null
                        showAddDebtSheet = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("fab_add_debt"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add Debt")
                }
            }
        },
        bottomBar = { DebtThawBottomBar(selectedTab = selectedTab, onSelect = { selectedTab = it }) },
    ) { innerPadding ->
        DebtThawTabHost(
            selectedTab = selectedTab,
            uiState = uiState,
            activity = activity,
            onAction = onAction,
            onAddDebt = {
                editingDebt = null
                showAddDebtSheet = true
            },
            onEditDebt = {
                editingDebt = it
                showAddDebtSheet = true
            },
            onLogPayment = { paymentTargetDebt = it },
            onAddWindfall = { showAddWindfallSheet = true },
            modifier = Modifier.padding(innerPadding),
        )
    }

    DebtThawSheetsHost(
        showAddDebtSheet = showAddDebtSheet,
        editingDebt = editingDebt,
        paymentTargetDebt = paymentTargetDebt,
        showAddWindfallSheet = showAddWindfallSheet,
        onDismissAddDebt = { showAddDebtSheet = false },
        onDismissPayment = { paymentTargetDebt = null },
        onDismissWindfall = { showAddWindfallSheet = false },
        onAction = onAction,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DebtThawTopBar(isPro: Boolean) {
    TopAppBar(
        title = {
            Text(
                text = "DebtThaw",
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
                modifier = Modifier.padding(end = 12.dp),
            ) {
                Text(
                    text = if (isPro) "PRO PREVIEW" else "OFFLINE",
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
private fun DebtThawBottomBar(
    selectedTab: DebtThawTab,
    onSelect: (DebtThawTab) -> Unit,
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        DebtThawTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = selectedTab == tab,
                onClick = { onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
                onEnableProPreview = { onAction(DebtThawAction.SetPreviewTier(AppTier.PRO)) },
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
                onEnableProPreview = { onAction(DebtThawAction.SetPreviewTier(AppTier.PRO)) },
                modifier = modifier,
            )
        DebtThawTab.SETTINGS ->
            SettingsScreen(
                uiState = uiState,
                onSetPreviewTier = { onAction(DebtThawAction.SetPreviewTier(it)) },
                onSetThemeMode = { onAction(DebtThawAction.SetThemeMode(it)) },
                onSetDynamicColor = { onAction(DebtThawAction.SetDynamicColor(it)) },
                onExportEncryptedBackup = { onAction(DebtThawAction.ExportEncryptedBackup(it)) },
                onRestoreEncryptedBackup = { env, pass ->
                    onAction(DebtThawAction.RestoreEncryptedBackup(env, pass))
                },
                onSignInClick = { onAction(DebtThawAction.SignIn(activity)) },
                onSignOutClick = { onAction(DebtThawAction.SignOut) },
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
    onDismissAddDebt: () -> Unit,
    onDismissPayment: () -> Unit,
    onDismissWindfall: () -> Unit,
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
}
