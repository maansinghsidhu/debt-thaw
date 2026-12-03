package io.appfactory.debtthaw.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.appfactory.debtthaw.R

/**
 * Custom Nordic Ledger & Glacier-Thaw geometric horizon artwork.
 * Used on optional Auth and Empty Ledger states to establish DebtThaw's visual identity.
 */
@Composable
fun GlacierThawHeroCanvas(
    modifier: Modifier = Modifier,
    heightDp: Int = 128,
    contentLabel: String = stringResource(R.string.cd_glacier_hero),
) {
    val teal = MaterialTheme.colorScheme.primary
    val tealContainer = MaterialTheme.colorScheme.primaryContainer
    val amber = MaterialTheme.colorScheme.secondary
    val grid = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    Canvas(
        modifier =
        modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .semantics { contentDescription = contentLabel },
    ) {
        val w = size.width
        val h = size.height

        // Subtle Swiss-ledger horizontal hairlines
        for (step in 1..3) {
            val y = h * (step / 4f)
            drawLine(color = grid, start = Offset(0f, y), end = Offset(w, y), strokeWidth = 1.dp.toPx())
        }

        val isRtl = layoutDirection == LayoutDirection.Rtl
        withTransform({
            if (isRtl) {
                scale(scaleX = -1f, scaleY = 1f, pivot = Offset(w / 2f, h / 2f))
            }
        }) {
            // Glacier ridge silhouette
            val glacierPath =
                Path().apply {
                    moveTo(0f, h * 0.78f)
                    lineTo(w * 0.18f, h * 0.34f)
                    lineTo(w * 0.36f, h * 0.54f)
                    lineTo(w * 0.56f, h * 0.18f)
                    lineTo(w * 0.76f, h * 0.48f)
                    lineTo(w * 0.90f, h * 0.32f)
                    lineTo(w, h * 0.52f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
            drawPath(
                path = glacierPath,
                brush =
                Brush.verticalGradient(
                    colors = listOf(tealContainer.copy(alpha = 0.85f), teal.copy(alpha = 0.12f)),
                ),
            )

            // Accelerated debt-free thaw curve descending cleanly into amber milestone glow
            val thawCurve =
                Path().apply {
                    moveTo(w * 0.06f, h * 0.24f)
                    cubicTo(w * 0.34f, h * 0.26f, w * 0.62f, h * 0.68f, w * 0.92f, h * 0.84f)
                }
            drawPath(
                path = thawCurve,
                brush = Brush.horizontalGradient(listOf(teal, amber)),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
            )

            // Freedom milestone beacon
            val beaconCenter = Offset(w * 0.92f, h * 0.84f)
            drawCircle(color = amber.copy(alpha = 0.22f), radius = 12.dp.toPx(), center = beaconCenter)
            drawCircle(color = amber, radius = 5.dp.toPx(), center = beaconCenter)
        }
    }
}
