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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.debtthaw.domain.engine.CurrencyFormat
import io.appfactory.debtthaw.domain.model.RefinanceAnalysis
import io.appfactory.debtthaw.domain.model.RefinanceInput
import io.appfactory.debtthaw.domain.model.WindfallEvent
import io.appfactory.debtthaw.platform.AdvisorPlan
import io.appfactory.debtthaw.ui.components.PayoffHorizonCanvas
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
                text = "DebtThaw Pro Accelerator",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text =
                "Unlock Extra-Payment Slider, Lump-Sum Windfalls, Bi-Weekly Accelerator, Refinance Breakeven, " +
                    "PDF/CSV Export & AI Debt Strategist.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Button(
                onClick = onOpenSubscription,
                modifier = Modifier.testTag("btn_enable_pro_from_sim"),
            ) {
                Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Compare Plans & Unlock", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                SimMetric("Debt-Free", debtFreeDateLabel)
                SimMetric("Shaved", CurrencyFormat.formatMonthsDuration(monthsShaved))
                SimMetric("Saved", CurrencyFormat.formatCompactCents(interestSavedCents))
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
            text = "Extra Monthly Payment",
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        AnimatedContent(targetState = extraMonthlyCents, label = "extra_payment_roll") { cents ->
            Text(
                text = "+${CurrencyFormat.formatCents(cents, false)}/mo",
                style = TabularMetricStyle,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("txt_extra_monthly_value"),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExtraPresetChipsRow(
    isPro: Boolean,
    onExtraMonthlyChange: (Long) -> Unit,
    onOpenSubscription: () -> Unit,
) {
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
                    text = "Bi-Weekly Mortgage & Auto Accelerator",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Simulates 26 half-payments/year (+1 full extra payment annually).",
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
            text = "Lump-Sum Windfalls ($count)",
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        FilledTonalButton(onClick = onAddClick, modifier = Modifier.testTag("btn_add_windfall")) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (isPro) "Add Windfall" else "Unlock", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                    text = "Month ${windfall.monthOffset}  •  ${CurrencyFormat.formatCents(windfall.amountCents)}",
                    style = TabularCaptionStyle,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove windfall")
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
                        text = "AI Debt-Freedom Strategist",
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
                        text = if (isPro) "Generate Strategy Plan" else "Unlock AI Strategist (Pro)",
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
                        text = "Next Step: ${plan.nextAction}",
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
    val balanceError = CurrencyFormat.parseDollarsToCents(balanceText)?.let { it <= 0L } ?: true
    val aprError = CurrencyFormat.parseAprToBasisPoints(newAprText) == null
    val closingError = closingText.isNotBlank() && CurrencyFormat.parseDollarsToCents(closingText) == null

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("card_refinance"),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Refinance & Balance-Transfer Breakeven",
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            RefinanceInputsRow(
                isPro = isPro,
                balanceText = balanceText,
                newAprText = newAprText,
                closingText = closingText,
                balanceError = balanceError,
                aprError = aprError,
                closingError = closingError,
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
                FilledTonalButton(onClick = onOpenSubscription, modifier = Modifier.fillMaxWidth()) {
                    Text("Unlock Pro to Customize", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            val breakevenLabel = analysis.breakevenMonths?.let { "$it mo" } ?: "No breakeven"
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SimMetric("Monthly Delta", CurrencyFormat.formatCents(analysis.monthlySavingsCents, false))
                SimMetric("Breakeven", breakevenLabel)
                SimMetric("Net Lifetime", CurrencyFormat.formatCompactCents(analysis.lifetimeNetSavingsCents))
            }
        }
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
            label = { Text("Balance ($)", maxLines = 1) },
            isError = isPro && balanceError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            enabled = isPro,
            modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
            value = newAprText,
            onValueChange = onAprChange,
            label = { Text("New APR %", maxLines = 1) },
            isError = isPro && aprError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            enabled = isPro,
            modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
            value = closingText,
            onValueChange = onClosingChange,
            label = { Text("Fees ($)", maxLines = 1) },
            isError = isPro && closingError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            enabled = isPro,
            modifier = Modifier.weight(1f),
        )
    }
}
