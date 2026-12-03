package io.appfactory.debtthaw.platform

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import io.appfactory.debtthaw.MainActivity
import io.appfactory.debtthaw.R

data class WidgetSnapshot(
    val debtFreeDateLabel: String = "Add a debt",
    val thawedPercent: Int = 0,
    val remainingBalanceLabel: String = "$0.00",
    val strategyLabel: String = "Avalanche",
)

object WidgetSnapshotStore {
    private const val PREFS_NAME = "debt_thaw_widget_snapshot"
    private const val KEY_DATE = "date"
    private const val KEY_PCT = "pct"
    private const val KEY_BALANCE = "balance"
    private const val KEY_STRATEGY = "strategy"

    fun save(context: Context, snapshot: WidgetSnapshot) {
        context
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DATE, snapshot.debtFreeDateLabel)
            .putInt(KEY_PCT, snapshot.thawedPercent.coerceIn(0, 100))
            .putString(KEY_BALANCE, snapshot.remainingBalanceLabel)
            .putString(KEY_STRATEGY, snapshot.strategyLabel)
            .apply()
    }

    fun load(context: Context): WidgetSnapshot {
        val localized = AppLocaleManager.wrapContext(context)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val defaultDate = localized.getString(R.string.widget_add_a_debt)
        val defaultStrategy = localized.getString(R.string.strategy_avalanche)
        return WidgetSnapshot(
            debtFreeDateLabel = prefs.getString(KEY_DATE, defaultDate) ?: defaultDate,
            thawedPercent = prefs.getInt(KEY_PCT, 0),
            remainingBalanceLabel = prefs.getString(KEY_BALANCE, "$0.00") ?: "$0.00",
            strategyLabel = prefs.getString(KEY_STRATEGY, defaultStrategy) ?: defaultStrategy,
        )
    }

    suspend fun refreshWidgets(context: Context) {
        runCatching { DebtThawWidget().updateAll(context) }
    }
}

class DebtThawWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val localized = AppLocaleManager.wrapContext(context)
        val snapshot = WidgetSnapshotStore.load(localized)
        val headerText = localized.getString(R.string.widget_brand_header)
        val debtFreeLine = localized.getString(R.string.widget_debt_free_line, snapshot.debtFreeDateLabel)
        val thawedLine =
            localized.getString(
                R.string.widget_thawed_line,
                snapshot.thawedPercent,
                snapshot.remainingBalanceLabel,
            )
        provideContent {
            DebtThawWidgetContent(
                headerText = headerText,
                strategyLabel = snapshot.strategyLabel,
                debtFreeLine = debtFreeLine,
                thawedLine = thawedLine,
            )
        }
    }
}

@Composable
private fun DebtThawWidgetContent(
    headerText: String,
    strategyLabel: String,
    debtFreeLine: String,
    thawedLine: String,
) {
    val bgColor = ColorProvider(Color(0xFF0D1520))
    val tealColor = ColorProvider(Color(0xFF2DD4BF))
    val amberColor = ColorProvider(Color(0xFFF59E0B))
    val inkColor = ColorProvider(Color(0xFFF1F5F9))
    val mutedColor = ColorProvider(Color(0xFF94A3B8))

    Column(
        modifier =
        GlanceModifier
            .fillMaxSize()
            .background(bgColor)
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Text(
                text = headerText,
                style = TextStyle(color = tealColor, fontSize = 11.sp, fontWeight = FontWeight.Bold),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = strategyLabel,
                style = TextStyle(color = amberColor, fontSize = 11.sp, fontWeight = FontWeight.Medium),
            )
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = debtFreeLine,
            style = TextStyle(color = inkColor, fontSize = 16.sp, fontWeight = FontWeight.Bold),
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = thawedLine,
            style = TextStyle(color = mutedColor, fontSize = 12.sp),
        )
    }
}

class DebtThawWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DebtThawWidget()
}
