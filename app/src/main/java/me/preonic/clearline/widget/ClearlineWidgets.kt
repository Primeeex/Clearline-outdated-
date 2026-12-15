package me.preonic.clearline.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import me.preonic.clearline.ClearlineApplication
import me.preonic.clearline.MainActivity
import me.preonic.clearline.domain.calculator.MilestoneCalculator
import me.preonic.clearline.domain.calculator.QuitStatsCalculator
import me.preonic.clearline.domain.model.SlipRecord
import java.util.Locale

private data class WidgetSnapshot(
    val daysFree: Long,
    val hoursRem: Int,
    val moneySavedLabel: String,
    val unitsAvoided: Int,
    val unitPlural: String,
    val nextMilestoneTitle: String,
    val nextMilestonePct: Int
)

private suspend fun loadWidgetSnapshot(context: Context): WidgetSnapshot {
    val app = context.applicationContext as ClearlineApplication
    val prefs = app.container.preferencesRepository.getPreferencesOnce()
    val slips = app.container.database.slipDao().getAllOnce().map {
        SlipRecord(it.id, it.timestampMillis, it.unitsConsumed, it.trigger, it.reflection, it.causedReset)
    }
    val now = System.currentTimeMillis()
    val stats = QuitStatsCalculator.computeStats(prefs.profile, now, slips)
    val next = MilestoneCalculator.nextMilestone(prefs.profile.quitTimestampMillis, now)
    val totalDays = if (stats.duration.isFuture) 0L else stats.duration.totalSeconds / 86_400L

    return WidgetSnapshot(
        daysFree = totalDays,
        hoursRem = stats.duration.hours,
        moneySavedLabel = "${prefs.profile.currencySymbol}${"%.2f".format(Locale.US, stats.moneySaved)}",
        unitsAvoided = stats.unitsAvoided.toInt(),
        unitPlural = prefs.profile.productType.unitPlural,
        nextMilestoneTitle = next.milestone.timeframeLabel,
        nextMilestonePct = (next.progress * 100f).toInt()
    )
}

class ClearlineCompactWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snap = loadWidgetSnapshot(context)
        val openAppIntent = Intent(context, MainActivity::class.java)
        provideContent {
            CompactWidgetContent(snap, openAppIntent)
        }
    }
}

@Composable
private fun CompactWidgetContent(snap: WidgetSnapshot, openAppIntent: Intent) {
    Row(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(Color(0xFF0F766E))
            .cornerRadius(20.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clickable(actionStartActivity(openAppIntent)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = "Clearline",
                style = TextStyle(color = ColorProvider(Color(0xFF99F6E4)), fontSize = 11.sp, fontWeight = FontWeight.Medium)
            )
            Text(
                text = "${snap.daysFree}d ${snap.hoursRem}h free",
                style = TextStyle(color = ColorProvider(Color.White), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "Saved",
                style = TextStyle(color = ColorProvider(Color(0xFFCCFBF1)), fontSize = 11.sp)
            )
            Text(
                text = snap.moneySavedLabel,
                style = TextStyle(color = ColorProvider(Color.White), fontSize = 17.sp, fontWeight = FontWeight.Bold)
            )
        }
    }
}

class ClearlineDashboardWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snap = loadWidgetSnapshot(context)
        val openAppIntent = Intent(context, MainActivity::class.java)
        val openSosIntent = Intent(Intent.ACTION_VIEW, Uri.parse("clearline://sos"), context, MainActivity::class.java)
        provideContent {
            DashboardWidgetContent(snap, openAppIntent, openSosIntent)
        }
    }
}

@Composable
private fun DashboardWidgetContent(
    snap: WidgetSnapshot,
    openAppIntent: Intent,
    openSosIntent: Intent
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .cornerRadius(22.dp)
            .padding(14.dp)
            .clickable(actionStartActivity(openAppIntent))
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = "CLEARLINE",
                    style = TextStyle(color = ColorProvider(Color(0xFF2DD4BF)), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "${snap.daysFree}d ${snap.hoursRem}h smoke-free",
                    style = TextStyle(color = ColorProvider(Color.White), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                )
            }
            Text(
                text = "SOS",
                modifier = GlanceModifier
                    .background(Color(0xFFE11D48))
                    .cornerRadius(12.dp)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .clickable(actionStartActivity(openSosIntent)),
                style = TextStyle(color = ColorProvider(Color.White), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            )
        }
        Spacer(modifier = GlanceModifier.height(10.dp))
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text("Saved", style = TextStyle(color = ColorProvider(Color(0xFF94A3B8)), fontSize = 11.sp))
                Text(snap.moneySavedLabel, style = TextStyle(color = ColorProvider(Color(0xFF10B981)), fontSize = 15.sp, fontWeight = FontWeight.Bold))
            }
            Spacer(modifier = GlanceModifier.width(8.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text("Avoided", style = TextStyle(color = ColorProvider(Color(0xFF94A3B8)), fontSize = 11.sp))
                Text("${snap.unitsAvoided} ${snap.unitPlural}", style = TextStyle(color = ColorProvider(Color.White), fontSize = 14.sp, fontWeight = FontWeight.Bold))
            }
            Spacer(modifier = GlanceModifier.width(8.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text("Next: ${snap.nextMilestoneTitle}", style = TextStyle(color = ColorProvider(Color(0xFF94A3B8)), fontSize = 11.sp))
                Text("${snap.nextMilestonePct}%", style = TextStyle(color = ColorProvider(Color(0xFF2DD4BF)), fontSize = 15.sp, fontWeight = FontWeight.Bold))
            }
        }
    }
}

class ClearlineCompactWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ClearlineCompactWidget()
}

class ClearlineDashboardWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ClearlineDashboardWidget()
}

object ClearlineWidgetUpdater {
    suspend fun updateAll(context: Context) {
        val manager = GlanceAppWidgetManager(context)
        manager.getGlanceIds(ClearlineCompactWidget::class.java).forEach { id ->
            ClearlineCompactWidget().update(context, id)
        }
        manager.getGlanceIds(ClearlineDashboardWidget::class.java).forEach { id ->
            ClearlineDashboardWidget().update(context, id)
        }
    }
}
