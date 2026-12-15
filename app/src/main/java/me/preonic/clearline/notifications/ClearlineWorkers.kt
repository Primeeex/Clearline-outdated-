package me.preonic.clearline.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import me.preonic.clearline.ClearlineApplication
import me.preonic.clearline.domain.calculator.MilestoneCalculator
import me.preonic.clearline.domain.calculator.QuitStatsCalculator
import me.preonic.clearline.domain.model.AppPreferences
import me.preonic.clearline.domain.model.CravingRecord
import me.preonic.clearline.widget.ClearlineWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.math.max

class MilestoneNotificationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as ClearlineApplication
        val prefs = app.container.preferencesRepository.getPreferencesOnce()
        if (!prefs.notifications.milestoneAlertsEnabled) return Result.success()
        if (NotificationHelper.isInQuietHours(prefs.notifications)) return Result.success()

        val title = inputData.getString("title") ?: "Health Milestone Unlocked"
        val body = inputData.getString("body") ?: "Your body reached a new recovery benchmark."
        val id = inputData.getInt("id", 2001)

        NotificationHelper.postNotification(
            context = applicationContext,
            channelId = NotificationHelper.CHANNEL_MILESTONES,
            notificationId = id,
            title = title,
            body = body
        )
        ClearlineWidgetUpdater.updateAll(applicationContext)
        return Result.success()
    }
}

class DailyPledgeReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as ClearlineApplication
        val prefs = app.container.preferencesRepository.getPreferencesOnce()
        val isEvening = inputData.getBoolean("isEvening", false)
        if (isEvening && !prefs.notifications.eveningReflectionEnabled) return Result.success()
        if (!isEvening && !prefs.notifications.morningPledgeEnabled) return Result.success()
        if (NotificationHelper.isInQuietHours(prefs.notifications)) return Result.success()

        val title = if (isEvening) "Evening Check-In" else "Morning Smoke-Free Pledge"
        val body = if (isEvening) {
            "Take 30 seconds to reflect on today's wins and close the day strong."
        } else {
            "Commit to staying smoke-free today. One clear day at a time."
        }
        NotificationHelper.postNotification(
            context = applicationContext,
            channelId = NotificationHelper.CHANNEL_PLEDGES,
            notificationId = if (isEvening) 3002 else 3001,
            title = title,
            body = body
        )
        return Result.success()
    }
}

class HighRiskHourWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as ClearlineApplication
        val prefs = app.container.preferencesRepository.getPreferencesOnce()
        if (!prefs.notifications.highRiskNudgeEnabled) return Result.success()
        if (NotificationHelper.isInQuietHours(prefs.notifications)) return Result.success()

        NotificationHelper.postNotification(
            context = applicationContext,
            channelId = NotificationHelper.CHANNEL_CRAVINGS,
            notificationId = 4001,
            title = "Heads Up — High-Risk Window Ahead",
            body = "Cravings often peak around this hour for you. Drink a glass of cold water or tap to open the SOS Toolkit.",
            openSos = true
        )
        return Result.success()
    }
}

class WidgetRefreshWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        ClearlineWidgetUpdater.updateAll(applicationContext)
        return Result.success()
    }
}

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? ClearlineApplication
                app?.container?.repository?.refreshBackgroundJobsAndWidgets()
            } finally {
                pendingResult.finish()
            }
        }
    }
}

object ClearlineWorkScheduler {

    fun scheduleAll(context: Context, prefs: AppPreferences, cravings: List<CravingRecord>) {
        val wm = WorkManager.getInstance(context)
        val now = System.currentTimeMillis()

        // 1. Periodic widget refresh every 30 minutes
        val widgetReq = PeriodicWorkRequestBuilder<WidgetRefreshWorker>(30, TimeUnit.MINUTES).build()
        wm.enqueueUniquePeriodicWork("clearline_widget_refresh", ExistingPeriodicWorkPolicy.KEEP, widgetReq)

        if (!prefs.profile.onboardingCompleted) return

        // 2. Upcoming health milestone alerts
        if (prefs.notifications.milestoneAlertsEnabled) {
            val statuses = MilestoneCalculator.evaluateAll(prefs.profile.quitTimestampMillis, now)
            statuses.filter { !it.isUnlocked && it.remainingSeconds > 0L }.take(6).forEachIndexed { idx, ms ->
                val data = Data.Builder()
                    .putString("title", "${ms.milestone.timeframeLabel}: ${ms.milestone.title}")
                    .putString("body", ms.milestone.summary)
                    .putInt("id", 2100 + idx)
                    .build()
                val req = OneTimeWorkRequestBuilder<MilestoneNotificationWorker>()
                    .setInitialDelay(ms.remainingSeconds, TimeUnit.SECONDS)
                    .setInputData(data)
                    .build()
                wm.enqueueUniqueWork("milestone_${ms.milestone.id}", ExistingWorkPolicy.REPLACE, req)
            }
        }

        // 3. Morning pledge reminder
        if (prefs.notifications.morningPledgeEnabled) {
            val delayMs = millisUntilNextTime(prefs.notifications.morningPledgeHour, prefs.notifications.morningPledgeMinute)
            val req = PeriodicWorkRequestBuilder<DailyPledgeReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setInputData(Data.Builder().putBoolean("isEvening", false).build())
                .build()
            wm.enqueueUniquePeriodicWork("clearline_morning_pledge", ExistingPeriodicWorkPolicy.UPDATE, req)
        } else {
            wm.cancelUniqueWork("clearline_morning_pledge")
        }

        // 4. Evening reflection reminder
        if (prefs.notifications.eveningReflectionEnabled) {
            val delayMs = millisUntilNextTime(prefs.notifications.eveningReflectionHour, prefs.notifications.eveningReflectionMinute)
            val req = PeriodicWorkRequestBuilder<DailyPledgeReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setInputData(Data.Builder().putBoolean("isEvening", true).build())
                .build()
            wm.enqueueUniquePeriodicWork("clearline_evening_reflection", ExistingPeriodicWorkPolicy.UPDATE, req)
        } else {
            wm.cancelUniqueWork("clearline_evening_reflection")
        }

        // 5. Smart high-risk craving window nudge (30 min before peak hour)
        val peakHour = QuitStatsCalculator.computePeakRiskHour(cravings)
        if (prefs.notifications.highRiskNudgeEnabled && peakHour != null) {
            val nudgeHour = (peakHour + 23) % 24
            val delayMs = millisUntilNextTime(nudgeHour, 30)
            val req = PeriodicWorkRequestBuilder<HighRiskHourWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .build()
            wm.enqueueUniquePeriodicWork("clearline_high_risk_nudge", ExistingPeriodicWorkPolicy.UPDATE, req)
        } else {
            wm.cancelUniqueWork("clearline_high_risk_nudge")
        }
    }

    private fun millisUntilNextTime(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return max(60_000L, target.timeInMillis - now.timeInMillis)
    }
}
