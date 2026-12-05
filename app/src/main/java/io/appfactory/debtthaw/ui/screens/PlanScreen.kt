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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.debtthaw.R
import io.appfactory.debtthaw.domain.engine.CurrencyFormat
import io.appfactory.debtthaw.domain.model.MonthlyAmortizationRow
import io.appfactory.debtthaw.domain.model.PayoffSchedule
import io.appfactory.debtthaw.domain.model.PayoffStrategy
import io.appfactory.debtthaw.ui.components.PayoffHorizonCanvas
import io.appfactory.debtthaw.ui.state.DebtThawUiState
import io.appfactory.debtthaw.ui.theme.TabularCaptionStyle
import io.appfactory.debtthaw.ui.theme.TabularMetricStyle

@Composable
fun PlanScreen(
    uiState: DebtThawUiState,
    onSelectStrategy: (PayoffStrategy) -> Unit,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit,
    onOpenSubscription: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val comparison = uiState.comparison
    val schedule = comparison.activeSchedule
    val visibleRows = schedule.monthlyRows.take(60)

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("screen_plan"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "strategy_selector") {
            StrategySelectorRow(
                selected = uiState.effectiveStrategy,
                isPro = uiState.isPro,
                onSelect = onSelectStrategy,
                onOpenSubscription = onOpenSubscription,
            )
        }

        item(key = "snowball_vs_avalanche") {
            SnowballVsAvalancheCard(
                snowball = comparison.snowballSchedule,
                avalanche = comparison.avalancheSchedule,
                interestDeltaCents = comparison.avalancheVsSnowballInterestDeltaCents,
            )
        }

        item(key = "horizon_chart") {
            PayoffHorizonCanvas(
                baseline = comparison.baselineSchedule,
                accelerated = schedule,
                hapticsEnabled = uiState.preferences.hapticsEnabled,
            )
        }

        item(key = "export_bar") {
            ExportScheduleBar(
                isPro = uiState.isPro,
                hasRows = schedule.monthlyRows.isNotEmpty(),
                onExportPdf = onExportPdf,
                onExportCsv = onExportCsv,
                onOpenSubscription = onOpenSubscription,
            )
        }

        item(key = "amortization_header") {
            AmortizationSectionHeader(totalMonths = schedule.monthlyRows.size)
        }

        if (visibleRows.isEmpty()) {
            item(key = "no_schedule") {
                EmptyScheduleHint()
            }
        } else {
            items(items = visibleRows, key = { it.monthIndex }) { row ->
                AmortizationMonthRow(row = row)
            }
            if (schedule.monthlyRows.size > visibleRows.size) {
                item(key = "schedule_truncated_hint") {
                    Text(
                        text =
                        stringResource(
                            R.string.plan_schedule_truncated,
                            visibleRows.size,
                            schedule.monthlyRows.size,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun AmortizationSectionHeader(totalMonths: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.plan_amortization_header),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        Text(
            text = stringResource(R.string.plan_total_months, totalMonths),
            style = TabularCaptionStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun EmptyScheduleHint() {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(R.string.plan_empty_schedule_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StrategySelectorRow(
    selected: PayoffStrategy,
    isPro: Boolean,
    onSelect: (PayoffStrategy) -> Unit,
    onOpenSubscription: () -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        PayoffStrategy.entries.forEach { strategy ->
            val locked = strategy == PayoffStrategy.CUSTOM && !isPro
            val tag =
                when (strategy) {
                    PayoffStrategy.SNOWBALL -> "strategy_snowball"
                    PayoffStrategy.AVALANCHE -> "strategy_avalanche"
                    PayoffStrategy.CUSTOM -> "strategy_custom"
                }
            val label = stringResource(strategy.labelRes)
            FilterChip(
                selected = selected == strategy,
                onClick = {
                    if (locked) onOpenSubscription() else onSelect(strategy)
                },
                label = {
                    Text(
                        text = if (locked) stringResource(R.string.strategy_pro_suffix, label) else label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                modifier = Modifier.testTag(tag),
            )
        }
    }
}

@Composable
private fun SnowballVsAvalancheCard(snowball: PayoffSchedule, avalanche: PayoffSchedule, interestDeltaCents: Long) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("card_strategy_comparison"),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.plan_comparison_title),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StrategySummaryColumn(
                    title = stringResource(R.string.strategy_snowball),
                    subtitle = stringResource(R.string.plan_snowball_subtitle),
                    schedule = snowball,
                    modifier = Modifier.weight(1f),
                )
                StrategySummaryColumn(
                    title = stringResource(R.string.strategy_avalanche),
                    subtitle = stringResource(R.string.plan_avalanche_subtitle),
                    schedule = avalanche,
                    modifier = Modifier.weight(1f),
                )
            }
            val callout =
                when {
                    interestDeltaCents > 0L ->
                        stringResource(
                            R.string.plan_avalanche_saves_more,
                            CurrencyFormat.formatCents(interestDeltaCents),
                        )
                    interestDeltaCents < 0L ->
                        stringResource(
                            R.string.plan_snowball_saves_more,
                            CurrencyFormat.formatCents(-interestDeltaCents),
                        )
                    else -> stringResource(R.string.plan_strategies_identical)
                }
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = callout,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun StrategySummaryColumn(
    title: String,
    subtitle: String,
    schedule: PayoffSchedule,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = CurrencyFormat.formatYearMonth(schedule.debtFreeDate),
                style = TabularMetricStyle,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text =
                stringResource(
                    R.string.plan_interest_amount,
                    CurrencyFormat.formatCents(schedule.totalInterestCents, false),
                ),
                style = TabularCaptionStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ExportScheduleBar(
    isPro: Boolean,
    hasRows: Boolean,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit,
    onOpenSubscription: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
            onClick = { if (isPro) onExportPdf() else onOpenSubscription() },
            enabled = hasRows || !isPro,
            modifier = Modifier.weight(1f).testTag("btn_export_pdf"),
        ) {
            Icon(
                imageVector = if (isPro) Icons.Rounded.Description else Icons.Rounded.Lock,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_export_pdf), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
            onClick = { if (isPro) onExportCsv() else onOpenSubscription() },
            enabled = hasRows || !isPro,
            modifier = Modifier.weight(1f).testTag("btn_export_csv"),
        ) {
            Icon(
                imageVector = if (isPro) Icons.Rounded.TableChart else Icons.Rounded.Lock,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_export_csv), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AmortizationMonthRow(row: MonthlyAmortizationRow) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text =
                    stringResource(
                        R.string.plan_row_month_date,
                        row.monthIndex,
                        CurrencyFormat.formatYearMonth(row.yearMonth),
                    ),
                    style = TabularCaptionStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                    stringResource(
                        R.string.plan_row_balance,
                        CurrencyFormat.formatCents(row.remainingBalanceCents),
                    ),
                    style = TabularCaptionStyle,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text =
                    stringResource(
                        R.string.plan_row_principal,
                        CurrencyFormat.formatCents(row.principalPaidCents),
                    ),
                    style = TabularCaptionStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                    stringResource(
                        R.string.plan_row_interest,
                        CurrencyFormat.formatCents(row.interestPaidCents),
                    ),
                    style = TabularCaptionStyle,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (row.paidOffDebtNames.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.plan_row_paid_off, row.paidOffDebtNames.joinToString(", ")),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
