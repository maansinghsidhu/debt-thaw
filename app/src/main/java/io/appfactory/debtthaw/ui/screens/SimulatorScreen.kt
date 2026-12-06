package io.appfactory.debtthaw.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.debtthaw.R
import io.appfactory.debtthaw.domain.engine.CurrencyFormat
import io.appfactory.debtthaw.domain.model.RefinanceAnalysis
import io.appfactory.debtthaw.domain.model.RefinanceInput
import io.appfactory.debtthaw.domain.model.WindfallEvent
import io.appfactory.debtthaw.platform.AdvisorPlan
import io.appfactory.debtthaw.ui.components.PayoffHorizonCanvas
import io.appfactory.debtthaw.ui.components.localizedMonthsDuration
import io.appfactory.debtthaw.ui.state.DebtThawUiState
import io.appfactory.debtthaw.ui.theme.TabularCaptionStyle
import io.appfactory.debtthaw.ui.theme.TabularMetricStyle
import kotlin.math.roundToLong

@Composable
fun SimulatorScreen(
    uiState: DebtThawUiState,
    onExtraMonthlyChange: (Long) -> Unit,
    onBiweeklyChange: (Boolean) -> Unit,
    onAddWindfallClick: () -> Unit,
    onDeleteWindfall: (Long) -> Unit,
    onGenerateAiPlan: () -> Unit,
    onUpdateRefinance: (RefinanceInput) -> Unit,
    onOpenSubscription: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("screen_simulator"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!uiState.isPro) {
            item(key = "pro_unlock_banner") { ProUpgradeBanner(onOpenSubscription = onOpenSubscription) }
        }
        item(key = "extra_payment_slider") {
            ExtraPaymentSliderCard(
                isPro = uiState.isPro,
                extraMonthlyCents = uiState.effectiveExtraMonthlyCents,
                monthsShaved = uiState.comparison.monthsShavedVsBaseline,
                interestSavedCents = uiState.comparison.interestSavedVsBaselineCents,
                debtFreeDateLabel = CurrencyFormat.formatYearMonth(uiState.comparison.activeSchedule.debtFreeDate),
                onExtraMonthlyChange = onExtraMonthlyChange,
                onOpenSubscription = onOpenSubscription,
            )
        }
        item(key = "live_sim_chart") {
            PayoffHorizonCanvas(
                baseline = uiState.comparison.baselineSchedule,
                accelerated = uiState.comparison.activeSchedule,
                hapticsEnabled = uiState.preferences.hapticsEnabled,
            )
        }
        item(key = "biweekly_card") {
            BiweeklyAcceleratorCard(
                isPro = uiState.isPro,
                enabled = uiState.preferences.biweeklyBoostEnabled,
                onToggle = { if (uiState.isPro) onBiweeklyChange(it) else onOpenSubscription() },
            )
        }
        item(key = "windfalls_header") {
            WindfallsHeaderRow(
                isPro = uiState.isPro,
                count = if (uiState.isPro) uiState.windfalls.size else 0,
                onAddClick = { if (uiState.isPro) onAddWindfallClick() else onOpenSubscription() },
            )
        }
        if (uiState.isPro && uiState.windfalls.isNotEmpty()) {
            items(items = uiState.windfalls, key = { it.id }) { wf ->
                WindfallRowCard(windfall = wf, onDelete = { onDeleteWindfall(wf.id) })
            }
        }
        item(key = "ai_strategist") {
            AiStrategistCard(
                isPro = uiState.isPro,
                isLoading = uiState.isAdvisorLoading,
                engineLabel = uiState.advisorEngineDescription,
                plan = uiState.advisorPlan,
                onGenerate = { if (uiState.isPro) onGenerateAiPlan() else onOpenSubscription() },
            )
        }
        item(key = "refinance_analyzer") {
            RefinanceBreakevenCard(
                isPro = uiState.isPro,
                input = uiState.refinanceInput,
                analysis = uiState.refinanceAnalysis,
                onUpdate = onUpdateRefinance,
                onOpenSubscription = onOpenSubscription,
            )
        }
    }
}

@Composable
private fun ProUpgradeBanner(onOpenSubscription: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().testTag("banner_pro_preview"),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.sim_pro_banner_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.sim_pro_banner_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Button(
                onClick = onOpenSubscription,
                modifier = Modifier.testTag("btn_enable_pro_from_sim"),
            ) {
                Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    stringResource(R.string.action_compare_plans_unlock),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExtraPaymentSliderCard(
    isPro: Boolean,
    extraMonthlyCents: Long,
    monthsShaved: Int,
    interestSavedCents: Long,
    debtFreeDateLabel: String,
    onExtraMonthlyChange: (Long) -> Unit,
    onOpenSubscription: () -> Unit,
) {
    val dollars = (extraMonthlyCents / 100L).toFloat().coerceIn(0f, 2000f)
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("card_extra_payment_sim"),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ExtraSliderHeader(extraMonthlyCents = extraMonthlyCents)
            Slider(
                value = dollars,
                onValueChange = { raw ->
                    if (isPro) {
                        val stepped = ((raw / 25f).roundToLong() * 25L).coerceIn(0L, 2000L)
                        onExtraMonthlyChange(stepped * 100L)
                    } else {
                        onOpenSubscription()
                    }
                },
                valueRange = 0f..2000f,
                modifier = Modifier.fillMaxWidth().testTag("slider_extra_payment"),
            )
            ExtraPresetChipsRow(
                isPro = isPro,
                onExtraMonthlyChange = onExtraMonthlyChange,
                onOpenSubscription = onOpenSubscription,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SimMetric(stringResource(R.string.metric_debt_free), debtFreeDateLabel)
                SimMetric(stringResource(R.string.sim_metric_shaved), localizedMonthsDuration(monthsShaved))
                SimMetric(
                    stringResource(R.string.sim_metric_saved),
                    CurrencyFormat.formatCompactCents(interestSavedCents),
                )
            }
        }
    }
}

@Composable
private fun ExtraSliderHeader(extraMonthlyCents: Long) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.sim_extra_monthly_title),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        AnimatedContent(targetState = extraMonthlyCents, label = "extra_payment_roll") { cents ->
            Text(
                text = stringResource(R.string.sim_extra_monthly_value, CurrencyFormat.formatCents(cents, false)),
                style = TabularMetricStyle,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("txt_extra_monthly_value"),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExtraPresetChipsRow(isPro: Boolean, onExtraMonthlyChange: (Long) -> Unit, onOpenSubscription: () -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        listOf(100L, 250L, 500L, 1000L).forEach { preset ->
            AssistChip(
                onClick = { if (isPro) onExtraMonthlyChange(preset * 100L) else onOpenSubscription() },
                label = {
                    Text(
                        text = "+$preset",
                        style = TabularCaptionStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                modifier = Modifier.testTag("chip_extra_$preset"),
            )
        }
    }
}

@Composable
private fun SimMetric(label: String, value: String) {
    Column {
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
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun BiweeklyAcceleratorCard(isPro: Boolean, enabled: Boolean, onToggle: (Boolean) -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.sim_biweekly_title),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.sim_biweekly_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = isPro && enabled,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag("switch_biweekly"),
            )
        }
    }
}

@Composable
private fun WindfallsHeaderRow(isPro: Boolean, count: Int, onAddClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.sim_windfalls_header, count),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        FilledTonalButton(onClick = onAddClick, modifier = Modifier.testTag("btn_add_windfall")) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(if (isPro) R.string.action_add_windfall else R.string.action_unlock),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun WindfallRowCard(windfall: WindfallEvent, onDelete: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = windfall.label,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                    stringResource(
                        R.string.sim_windfall_row_subtitle,
                        windfall.monthOffset,
                        CurrencyFormat.formatCents(windfall.amountCents),
                    ),
                    style = TabularCaptionStyle,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("btn_delete_windfall_${windfall.id}"),
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = stringResource(R.string.cd_remove_windfall))
            }
        }
    }
}

@Composable
private fun AiStrategistCard(
    isPro: Boolean,
    isLoading: Boolean,
    engineLabel: String,
    plan: AdvisorPlan?,
    onGenerate: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("card_ai_strategist"),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.sim_ai_title),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = engineLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Button(
                onClick = onGenerate,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth().testTag("btn_generate_ai_plan"),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        text = stringResource(if (isPro) R.string.sim_ai_generate else R.string.sim_ai_unlock),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (plan != null) {
                Text(
                    text = plan.headline,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("txt_ai_headline"),
                )
                plan.rationaleBullets.forEach { bullet ->
                    Text(
                        text = "• $bullet",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                plan.windfallAllocationTips.forEach { tip ->
                    Text(
                        text = "• $tip",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.small) {
                    Text(
                        text = stringResource(R.string.sim_ai_next_step, plan.nextAction),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun RefinanceBreakevenCard(
    isPro: Boolean,
    input: RefinanceInput,
    analysis: RefinanceAnalysis,
    onUpdate: (RefinanceInput) -> Unit,
    onOpenSubscription: () -> Unit,
) {
    var balanceText by rememberSaveable {
        mutableStateOf((input.currentBalanceCents / 100L).toString())
    }
    var newAprText by rememberSaveable {
        mutableStateOf("%.2f".format(java.util.Locale.US, input.newAprBasisPoints / 100.0))
    }
    var closingText by rememberSaveable {
        mutableStateOf((input.closingCostsCents / 100L).toString())
    }
    SyncRefinanceInputsEffect(
        input = input,
        balanceText = balanceText,
        newAprText = newAprText,
        closingText = closingText,
        onBalanceSynced = { balanceText = it },
        onAprSynced = { newAprText = it },
        onClosingSynced = { closingText = it },
    )

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("card_refinance"),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.sim_refinance_title),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            RefinanceInputsRow(
                isPro = isPro,
                balanceText = balanceText,
                newAprText = newAprText,
                closingText = closingText,
                balanceError = CurrencyFormat.parseDollarsToCents(balanceText)?.let { it <= 0L } ?: true,
                aprError = CurrencyFormat.parseAprToBasisPoints(newAprText) == null,
                closingError = closingText.isNotBlank() && CurrencyFormat.parseDollarsToCents(closingText) == null,
                onBalanceChange = { v ->
                    balanceText = v
                    CurrencyFormat.parseDollarsToCents(v)
                        ?.takeIf { it > 0L }
                        ?.let { onUpdate(input.copy(currentBalanceCents = it)) }
                },
                onAprChange = { v ->
                    newAprText = v
                    CurrencyFormat.parseAprToBasisPoints(v)?.let { onUpdate(input.copy(newAprBasisPoints = it)) }
                },
                onClosingChange = { v ->
                    closingText = v
                    val parsed = if (v.isBlank()) 0L else CurrencyFormat.parseDollarsToCents(v)
                    parsed?.let { onUpdate(input.copy(closingCostsCents = it)) }
                },
            )
            if (!isPro) {
                FilledTonalButton(
                    onClick = onOpenSubscription,
                    modifier = Modifier.fillMaxWidth().testTag("btn_unlock_refinance"),
                ) {
                    Text(stringResource(R.string.sim_refinance_unlock), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            RefinanceMetricsRow(analysis = analysis)
        }
    }
}

@Composable
private fun SyncRefinanceInputsEffect(
    input: RefinanceInput,
    balanceText: String,
    newAprText: String,
    closingText: String,
    onBalanceSynced: (String) -> Unit,
    onAprSynced: (String) -> Unit,
    onClosingSynced: (String) -> Unit,
) {
    LaunchedEffect(input.currentBalanceCents) {
        if (CurrencyFormat.parseDollarsToCents(balanceText) != input.currentBalanceCents) {
            onBalanceSynced(formatWholeOrDecimalDollars(input.currentBalanceCents))
        }
    }
    LaunchedEffect(input.newAprBasisPoints) {
        if (CurrencyFormat.parseAprToBasisPoints(newAprText) != input.newAprBasisPoints) {
            onAprSynced("%.2f".format(java.util.Locale.US, input.newAprBasisPoints / 100.0))
        }
    }
    LaunchedEffect(input.closingCostsCents) {
        val parsed = if (closingText.isBlank()) 0L else CurrencyFormat.parseDollarsToCents(closingText)
        if (parsed != input.closingCostsCents) {
            onClosingSynced(formatWholeOrDecimalDollars(input.closingCostsCents))
        }
    }
}

@Composable
private fun RefinanceMetricsRow(analysis: RefinanceAnalysis) {
    val breakevenLabel =
        analysis.breakevenMonths?.let { stringResource(R.string.sim_breakeven_months, it) }
            ?: stringResource(R.string.sim_no_breakeven)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        SimMetric(
            stringResource(R.string.sim_metric_monthly_delta),
            CurrencyFormat.formatCents(analysis.monthlySavingsCents, false),
        )
        SimMetric(stringResource(R.string.sim_metric_breakeven), breakevenLabel)
        SimMetric(
            stringResource(R.string.sim_metric_net_lifetime),
            CurrencyFormat.formatCompactCents(analysis.lifetimeNetSavingsCents),
        )
    }
}

@Composable
private fun RefinanceInputsRow(
    isPro: Boolean,
    balanceText: String,
    newAprText: String,
    closingText: String,
    balanceError: Boolean,
    aprError: Boolean,
    closingError: Boolean,
    onBalanceChange: (String) -> Unit,
    onAprChange: (String) -> Unit,
    onClosingChange: (String) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = balanceText,
            onValueChange = onBalanceChange,
            label = {
                Text(stringResource(R.string.label_balance_dollars), maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            isError = isPro && balanceError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            enabled = isPro,
            modifier = Modifier.weight(1f).testTag("input_refinance_balance"),
        )
        OutlinedTextField(
            value = newAprText,
            onValueChange = onAprChange,
            label = {
                Text(stringResource(R.string.label_new_apr_percent), maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            isError = isPro && aprError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            enabled = isPro,
            modifier = Modifier.weight(1f).testTag("input_refinance_apr"),
        )
        OutlinedTextField(
            value = closingText,
            onValueChange = onClosingChange,
            label = {
                Text(stringResource(R.string.label_fees_dollars), maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            isError = isPro && closingError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            enabled = isPro,
            modifier = Modifier.weight(1f).testTag("input_refinance_fees"),
        )
    }
}

private fun formatWholeOrDecimalDollars(cents: Long): String = if (cents % 100L == 0L) {
    (cents / 100L).toString()
} else {
    "%.2f".format(java.util.Locale.US, cents / 100.0)
}
