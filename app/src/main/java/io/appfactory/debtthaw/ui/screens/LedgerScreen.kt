package io.appfactory.debtthaw.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.debtthaw.domain.engine.CurrencyFormat
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.MilestoneBadge
import io.appfactory.debtthaw.domain.model.PayoffStrategy
import io.appfactory.debtthaw.ui.components.GlacierThawHeroCanvas
import io.appfactory.debtthaw.ui.components.ThawProgressRing
import io.appfactory.debtthaw.ui.sheets.ConfirmDestructiveActionDialog
import io.appfactory.debtthaw.ui.state.DebtThawUiState
import io.appfactory.debtthaw.ui.theme.TabularCaptionStyle
import io.appfactory.debtthaw.ui.theme.TabularHeroStyle
import io.appfactory.debtthaw.ui.theme.TabularMetricStyle

@Composable
fun LedgerScreen(
    uiState: DebtThawUiState,
    onAddDebtClick: () -> Unit,
    onEditDebtClick: (DebtItem) -> Unit,
    onDeleteDebtClick: (Long) -> Unit,
    onLogPaymentClick: (DebtItem) -> Unit,
    onMoveDebtOrder: (Long, Boolean) -> Unit,
    onLoadSampleClick: () -> Unit,
    onDismissOnboarding: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingDeleteDebtId by rememberSaveable { mutableStateOf<Long?>(null) }
    val pendingDeleteDebt = pendingDeleteDebtId?.let { id -> uiState.debts.firstOrNull { it.id == id } }

    LedgerListContent(
        uiState = uiState,
        onAddDebtClick = onAddDebtClick,
        onEditDebtClick = onEditDebtClick,
        onRequestDeleteDebt = { pendingDeleteDebtId = it },
        onLogPaymentClick = onLogPaymentClick,
        onMoveDebtOrder = onMoveDebtOrder,
        onLoadSampleClick = onLoadSampleClick,
        onDismissOnboarding = onDismissOnboarding,
        modifier = modifier,
    )

    pendingDeleteDebt?.let { debt ->
        ConfirmDestructiveActionDialog(
            title = "Remove ${debt.name}?",
            body = "This removes the debt account and its payment history from your local ledger.",
            confirmLabel = "Remove",
            onDismiss = { pendingDeleteDebtId = null },
            onConfirm = {
                pendingDeleteDebtId = null
                onDeleteDebtClick(debt.id)
            },
        )
    }
}

@Composable
private fun LedgerListContent(
    uiState: DebtThawUiState,
    onAddDebtClick: () -> Unit,
    onEditDebtClick: (DebtItem) -> Unit,
    onRequestDeleteDebt: (Long) -> Unit,
    onLogPaymentClick: (DebtItem) -> Unit,
    onMoveDebtOrder: (Long, Boolean) -> Unit,
    onLoadSampleClick: () -> Unit,
    onDismissOnboarding: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("screen_ledger"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!uiState.preferences.onboardingCompleted && uiState.debts.isEmpty()) {
            item(key = "welcome_banner") {
                FirstRunWelcomeCard(
                    onAddDebtClick = onAddDebtClick,
                    onLoadSampleClick = onLoadSampleClick,
                    onDismiss = onDismissOnboarding,
                )
            }
        }
        item(key = "hero_summary") { LedgerHeroCard(uiState = uiState) }
        if (uiState.milestones.isNotEmpty() && uiState.debts.isNotEmpty()) {
            item(key = "milestones_strip") { MilestonesRow(milestones = uiState.milestones) }
        }
        if (uiState.debts.isEmpty()) {
            item(key = "empty_ledger") {
                EmptyLedgerCard(onAddDebtClick = onAddDebtClick, onLoadSampleClick = onLoadSampleClick)
            }
        } else {
            item(key = "accounts_header") {
                AccountsSectionHeader(count = uiState.debts.size, minMonthlyCents = uiState.totalMinimumCents)
            }
            items(items = uiState.debts, key = { it.id }) { debt ->
                DebtAccountCard(
                    debt = debt,
                    showReorderControls = uiState.isPro && uiState.effectiveStrategy == PayoffStrategy.CUSTOM,
                    onLogPayment = { onLogPaymentClick(debt) },
                    onEdit = { onEditDebtClick(debt) },
                    onDelete = { onRequestDeleteDebt(debt.id) },
                    onMoveUp = { onMoveDebtOrder(debt.id, true) },
                    onMoveDown = { onMoveDebtOrder(debt.id, false) },
                )
            }
        }
    }
}

@Composable
private fun AccountsSectionHeader(count: Int, minMonthlyCents: Long) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Debt Accounts ($count)",
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "Min/mo ${CurrencyFormat.formatCents(minMonthlyCents, false)}",
            style = TabularCaptionStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FirstRunWelcomeCard(onAddDebtClick: () -> Unit, onLoadSampleClick: () -> Unit, onDismiss: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().testTag("card_onboarding"),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = "Zero Bank Logins. 100% Offline.",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = "Your balances stay on this device. Compare Snowball vs. Avalanche and watch years melt away.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        onDismiss()
                        onAddDebtClick()
                    },
                    modifier = Modifier.testTag("btn_onboarding_add"),
                ) {
                    Text("Add Debt", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onLoadSampleClick,
                    modifier = Modifier.testTag("btn_load_sample"),
                ) {
                    Text("Try Sample", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun LedgerHeroCard(uiState: DebtThawUiState) {
    val thawedPct = (uiState.thawedFraction * 100f).toInt()
    val debtFreeText =
        when {
            uiState.debts.isEmpty() -> "No debts yet"
            uiState.debts.all { it.isPaidOff } -> "Debt-Free!"
            else -> CurrencyFormat.formatYearMonth(uiState.comparison.activeSchedule.debtFreeDate)
        }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("card_ledger_hero"),
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "REMAINING PRINCIPAL",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = CurrencyFormat.formatCents(uiState.totalCurrentCents),
                    style = TabularHeroStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("txt_total_balance"),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HeroMetricPill(label = "Debt-Free", value = debtFreeText, modifier = Modifier.weight(1f))
                    HeroMetricPill(
                        label = "Interest Saved",
                        value = CurrencyFormat.formatCompactCents(uiState.comparison.interestSavedVsBaselineCents),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            ThawProgressRing(progress = uiState.thawedFraction, label = "$thawedPct%")
        }
    }
}

@Composable
private fun HeroMetricPill(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = TabularCaptionStyle,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun MilestonesRow(milestones: List<MilestoneBadge>) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items = milestones, key = { it.id }) { badge ->
            val container =
                if (badge.unlocked) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                }
            val content =
                if (badge.unlocked) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            Surface(
                color = container,
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (badge.unlocked) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Unlocked",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = badge.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = content,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmptyLedgerCard(onAddDebtClick: () -> Unit, onLoadSampleClick: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("card_empty_ledger"),
    ) {
        Column(
            modifier = Modifier.padding(20.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GlacierThawHeroCanvas(heightDp = 96, contentLabel = "Empty debt ledger horizon")
            Text(
                text = "Start Your Offline Debt Ledger",
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Add credit cards, auto loans, student loans, or mortgages — no bank links required.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(onClick = onAddDebtClick, modifier = Modifier.testTag("btn_empty_add_debt")) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add First Debt", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(onClick = onLoadSampleClick, modifier = Modifier.testTag("btn_empty_load_sample")) {
                    Text("Load Sample", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun DebtAccountCard(
    debt: DebtItem,
    showReorderControls: Boolean,
    onLogPayment: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
) {
    val thawedPct = (debt.thawedFraction * 100f).toInt()
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("debt_card_${debt.id}"),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ThawProgressRing(progress = debt.thawedFraction, label = "$thawedPct%", sizeDp = 52, strokeDp = 5)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = debt.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val aprStr = CurrencyFormat.formatApr(debt.aprBasisPoints)
                        Text(
                            text = "${debt.category.displayName}  •  APR $aprStr",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CurrencyFormat.formatCents(debt.currentBalanceCents),
                        style = TabularMetricStyle,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Min ${CurrencyFormat.formatCents(debt.minimumPaymentCents, false)}/mo",
                        style = TabularCaptionStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            DebtAccountActionsRow(
                debt = debt,
                showReorderControls = showReorderControls,
                onLogPayment = onLogPayment,
                onEdit = onEdit,
                onDelete = onDelete,
                onMoveUp = onMoveUp,
                onMoveDown = onMoveDown,
            )
        }
    }
}

@Composable
private fun DebtAccountActionsRow(
    debt: DebtItem,
    showReorderControls: Boolean,
    onLogPayment: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledTonalButton(
            onClick = onLogPayment,
            enabled = !debt.isPaidOff,
            modifier = Modifier.testTag("btn_log_payment_${debt.id}"),
        ) {
            Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (debt.isPaidOff) "Paid Off" else "Log Payment",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showReorderControls) {
                IconButton(onClick = onMoveUp) {
                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move priority up")
                }
                IconButton(onClick = onMoveDown) {
                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move priority down")
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit ${debt.name}")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete ${debt.name}")
            }
        }
    }
}
