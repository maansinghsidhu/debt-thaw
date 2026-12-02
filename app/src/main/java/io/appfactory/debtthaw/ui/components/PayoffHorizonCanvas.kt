package io.appfactory.debtthaw.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.debtthaw.domain.engine.CurrencyFormat
import io.appfactory.debtthaw.domain.model.PayoffSchedule
import io.appfactory.debtthaw.ui.theme.TabularCaptionStyle
import io.appfactory.debtthaw.ui.theme.TabularMetricStyle
import kotlin.math.roundToInt

private data class ChartRenderSpec(
    val baseline: PayoffSchedule,
    val accelerated: PayoffSchedule,
    val maxMonths: Int,
    val maxBalance: Long,
    val scrubMonth: Int,
    val tealColor: Color,
    val amberColor: Color,
    val baselineColor: Color,
    val gridColor: Color,
)

@Composable
fun PayoffHorizonCanvas(
    baseline: PayoffSchedule,
    accelerated: PayoffSchedule,
    hapticsEnabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val maxMonths = maxOf(baseline.monthsToPayoff, accelerated.monthsToPayoff, 1)
    val maxBalance = maxOf(baseline.startingBalanceCents, accelerated.startingBalanceCents, 1L)
    var scrubMonth by rememberSaveable { mutableIntStateOf(-1) }
    val clampedScrub = scrubMonth.coerceIn(-1, maxMonths)

    val tealColor = MaterialTheme.colorScheme.primary
    val amberColor = MaterialTheme.colorScheme.secondary
    val baselineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    val renderSpec =
        ChartRenderSpec(
            baseline = baseline,
            accelerated = accelerated,
            maxMonths = maxMonths,
            maxBalance = maxBalance,
            scrubMonth = clampedScrub,
            tealColor = tealColor,
            amberColor = amberColor,
            baselineColor = baselineColor,
            gridColor = gridColor,
        )

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.medium,
        modifier =
        modifier
            .fillMaxWidth()
            .testTag("payoff_horizon_chart")
            .semantics {
                contentDescription =
                    "Payoff Horizon Chart comparing baseline ${baseline.monthsToPayoff} months " +
                    "versus ${accelerated.strategy.displayName} ${accelerated.monthsToPayoff} months"
            },
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            ChartLegendRow(
                baselineMonths = baseline.monthsToPayoff,
                acceleratedName = accelerated.strategy.displayName,
                acceleratedMonths = accelerated.monthsToPayoff,
                baselineColor = baselineColor,
                tealColor = tealColor,
                amberColor = amberColor,
            )
            Spacer(modifier = Modifier.height(10.dp))
            DualCurvePlot(spec = renderSpec, hapticsEnabled = hapticsEnabled, onScrubChange = { scrubMonth = it })
            Spacer(modifier = Modifier.height(8.dp))
            ChartFooterReadout(
                baseline = baseline,
                accelerated = accelerated,
                maxMonths = maxMonths,
                maxBalance = maxBalance,
                scrubMonth = clampedScrub,
            )
        }
    }
}

@Composable
private fun DualCurvePlot(spec: ChartRenderSpec, hapticsEnabled: Boolean, onScrubChange: (Int) -> Unit) {
    val latestMaxMonths by rememberUpdatedState(spec.maxMonths)
    val latestScrub by rememberUpdatedState(spec.scrubMonth)
    val latestOnScrub by rememberUpdatedState(onScrubChange)
    val latestHapticsEnabled by rememberUpdatedState(hapticsEnabled)
    val haptics = LocalHapticFeedback.current

    Canvas(
        modifier =
        Modifier
            .fillMaxWidth()
            .height(180.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val ratio = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val month = (ratio * latestMaxMonths).roundToInt().coerceIn(1, latestMaxMonths)
                    latestOnScrub(month)
                    if (latestHapticsEnabled) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                }
            }.pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    val ratio = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val month = (ratio * latestMaxMonths).roundToInt().coerceIn(1, latestMaxMonths)
                    if (month != latestScrub) {
                        latestOnScrub(month)
                        if (latestHapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                }
            },
    ) {
        drawPayoffCurves(spec)
    }
}

private fun DrawScope.drawPayoffCurves(spec: ChartRenderSpec) {
    val padX = 8.dp.toPx()
    val padY = 10.dp.toPx()
    val chartW = (size.width - padX * 2f).coerceAtLeast(1f)
    val chartH = (size.height - padY * 2f).coerceAtLeast(1f)

    for (step in 0..4) {
        val y = padY + (chartH * step / 4f)
        drawLine(spec.gridColor, Offset(padX, y), Offset(padX + chartW, y), strokeWidth = 1.dp.toPx())
    }

    val xFor: (Int) -> Float = { m -> padX + (m.toFloat() / spec.maxMonths.toFloat()) * chartW }
    val yFor: (Long) -> Float = { cents ->
        val frac = (cents.toDouble() / spec.maxBalance.toDouble()).toFloat().coerceIn(0f, 1f)
        padY + chartH * (1f - frac)
    }

    val (basePts, accelPts) = sampleCurvePoints(spec, xFor, yFor)
    if (basePts.size >= 2) {
        drawCurvePaths(basePts, accelPts, spec)
    }

    if (spec.scrubMonth in 1..spec.maxMonths) {
        val sx = xFor(spec.scrubMonth)
        drawLine(spec.amberColor, Offset(sx, padY), Offset(sx, padY + chartH), strokeWidth = 1.5.dp.toPx())
        val aBal = balanceAtMonth(spec.accelerated, spec.scrubMonth)
        drawCircle(spec.tealColor, radius = 5.dp.toPx(), center = Offset(sx, yFor(aBal)))
    }
}

private fun sampleCurvePoints(
    spec: ChartRenderSpec,
    xFor: (Int) -> Float,
    yFor: (Long) -> Float,
): Pair<List<Offset>, List<Offset>> {
    val samples = minOf(spec.maxMonths, 64)
    val basePts = ArrayList<Offset>(samples + 1)
    val accelPts = ArrayList<Offset>(samples + 1)
    for (i in 0..samples) {
        val month = ((i.toFloat() / samples.toFloat()) * spec.maxMonths).roundToInt()
        basePts.add(Offset(xFor(month), yFor(balanceAtMonth(spec.baseline, month))))
        accelPts.add(Offset(xFor(month), yFor(balanceAtMonth(spec.accelerated, month))))
    }
    return basePts to accelPts
}

private fun balanceAtMonth(schedule: PayoffSchedule, month: Int): Long = if (month == 0) {
    schedule.startingBalanceCents
} else {
    schedule.monthlyRows.getOrNull(month - 1)?.remainingBalanceCents ?: 0L
}

private fun DrawScope.drawCurvePaths(basePts: List<Offset>, accelPts: List<Offset>, spec: ChartRenderSpec) {
    val fillPath =
        Path().apply {
            moveTo(basePts.first().x, basePts.first().y)
            basePts.drop(1).forEach { lineTo(it.x, it.y) }
            accelPts.reversed().forEach { lineTo(it.x, it.y) }
            close()
        }
    val gradient = listOf(spec.tealColor.copy(alpha = 0.20f), spec.amberColor.copy(alpha = 0.28f))
    drawPath(path = fillPath, brush = Brush.horizontalGradient(gradient))

    val basePath =
        Path().apply {
            moveTo(basePts.first().x, basePts.first().y)
            basePts.drop(1).forEach { lineTo(it.x, it.y) }
        }
    val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
    drawPath(basePath, spec.baselineColor, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, pathEffect = dash))

    val accelPath =
        Path().apply {
            moveTo(accelPts.first().x, accelPts.first().y)
            accelPts.drop(1).forEach { lineTo(it.x, it.y) }
        }
    drawPath(accelPath, spec.tealColor, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
}

@Composable
private fun ChartFooterReadout(
    baseline: PayoffSchedule,
    accelerated: PayoffSchedule,
    maxMonths: Int,
    maxBalance: Long,
    scrubMonth: Int,
) {
    if (scrubMonth in 1..maxMonths) {
        val baseRow = baseline.monthlyRows.getOrNull(scrubMonth - 1)
        val accelRow = accelerated.monthlyRows.getOrNull(scrubMonth - 1)
        val date = accelRow?.yearMonth ?: baseRow?.yearMonth ?: accelerated.debtFreeDate
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Mo $scrubMonth (${CurrencyFormat.formatYearMonth(date)})",
                style = TabularCaptionStyle,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text =
                "Plan: ${CurrencyFormat.formatCompactCents(accelRow?.remainingBalanceCents ?: 0L)} vs " +
                    "Base: ${CurrencyFormat.formatCompactCents(baseRow?.remainingBalanceCents ?: 0L)}",
                style = TabularCaptionStyle,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Start: ${CurrencyFormat.formatCompactCents(maxBalance)}",
                style = TabularCaptionStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Drag to scrub horizon",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = CurrencyFormat.formatYearMonth(accelerated.debtFreeDate),
                style = TabularCaptionStyle,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChartLegendRow(
    baselineMonths: Int,
    acceleratedName: String,
    acceleratedMonths: Int,
    baselineColor: Color,
    tealColor: Color,
    amberColor: Color,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        LegendDotLabel(tealColor, "$acceleratedName (${CurrencyFormat.formatMonthsDuration(acceleratedMonths)})")
        LegendDotLabel(baselineColor, "Min-Only (${CurrencyFormat.formatMonthsDuration(baselineMonths)})")
        LegendDotLabel(amberColor, "Shaved")
    }
}

@Composable
private fun LegendDotLabel(color: Color, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Canvas(modifier = Modifier.size(8.dp)) { drawCircle(color = color) }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun ThawProgressRing(
    progress: Float,
    label: String,
    modifier: Modifier = Modifier,
    sizeDp: Int = 76,
    strokeDp: Int = 7,
) {
    val clamped = progress.coerceIn(0f, 1f)
    val trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    val activeColor = MaterialTheme.colorScheme.primary
    val accentColor = MaterialTheme.colorScheme.secondary

    Box(
        modifier =
        modifier
            .size(sizeDp.dp)
            .semantics { contentDescription = "$label principal thawed" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(sizeDp.dp)) {
            val stroke = strokeDp.dp.toPx()
            drawArc(trackColor, -90f, 360f, false, style = Stroke(stroke, cap = StrokeCap.Round))
            if (clamped > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(activeColor, accentColor, activeColor)),
                    startAngle = -90f,
                    sweepAngle = 360f * clamped,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
        }
        Text(
            text = label,
            style = if (sizeDp >= 70) TabularMetricStyle else TabularCaptionStyle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
