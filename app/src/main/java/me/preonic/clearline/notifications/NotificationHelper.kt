package me.preonic.clearline.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import me.preonic.clearline.MainActivity
import me.preonic.clearline.R
import me.preonic.clearline.domain.model.NotificationSettings
import java.util.Calendar

object NotificationHelper {
    const val CHANNEL_MILESTONES = "clearline_milestones"
    const val CHANNEL_PLEDGES = "clearline_pledges"
    const val CHANNEL_CRAVINGS = "clearline_cravings"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channels = listOf(
            NotificationChannel(
                CHANNEL_MILESTONES,
                context.getString(R.string.notification_channel_milestones),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Celebrates unlocked health and time recovery milestones." },
            NotificationChannel(
                CHANNEL_PLEDGES,
                context.getString(R.string.notification_channel_pledges),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Morning smoke-free pledge and evening reflection reminders." },
            NotificationChannel(
                CHANNEL_CRAVINGS,
                context.getString(R.string.notification_channel_cravings),
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Proactive nudges before your historically highest-risk craving hour." }
        )
        channels.forEach { nm.createNotificationChannel(it) }
    }

    fun isInQuietHours(settings: NotificationSettings, hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): Boolean {
        val start = settings.quietHoursStart
        val end = settings.quietHoursEnd
        return if (start == end) {
            false
        } else if (start < end) {
            hourOfDay in start until end
        } else {
            hourOfDay >= start || hourOfDay < end
        }
    }

    fun postNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String,
        openSos: Boolean = false
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val intent = if (openSos) {
            Intent(Intent.ACTION_VIEW, Uri.parse("clearline://sos"), context, MainActivity::class.java)
        } else {
            Intent(context, MainActivity::class.java)
        }.apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_leaf)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
