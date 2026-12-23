package com.kiras.tasks.data.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.kiras.tasks.data.R
import com.kiras.tasks.domain.summary.SummaryPeriod

class TaskNotifier(
    private val context: Context
) {

    fun showPlanReminder() {
        notify(
            id = PLAN_NOTIFICATION_ID,
            channelId = REMINDER_CHANNEL_ID,
            title = context.getString(R.string.notification_plan_title),
            text = context.getString(R.string.notification_plan_text),
            deepLink = PLAN_DEEP_LINK
        )
    }

    fun showSummary(period: SummaryPeriod, completed: Int, planned: Int) {
        val title = when (period) {
            SummaryPeriod.WEEK -> R.string.notification_week_title
            SummaryPeriod.MONTH -> R.string.notification_month_title
        }
        notify(
            id = if (period == SummaryPeriod.WEEK) WEEK_NOTIFICATION_ID else MONTH_NOTIFICATION_ID,
            channelId = RESULTS_CHANNEL_ID,
            title = context.getString(title),
            text = context.getString(R.string.notification_results_text, completed, planned),
            deepLink = SUMMARY_DEEP_LINK + period.name
        )
    }

    private fun notify(id: Int, channelId: String, title: String, text: String, deepLink: String) {
        if (!canNotify()) return
        createChannels()
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            action = Intent.ACTION_VIEW
            data = deepLink.toUri()
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        } ?: return
        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_moko)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (e: SecurityException) {
            return
        }
    }

    private fun canNotify(): Boolean {
        val hasPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        return hasPermission && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    private fun createChannels() {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(
                REMINDER_CHANNEL_ID,
                context.getString(R.string.notification_channel_reminders),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = context.getString(R.string.notification_channel_reminders_description) }
        )
        manager.createNotificationChannel(
            NotificationChannel(
                RESULTS_CHANNEL_ID,
                context.getString(R.string.notification_channel_results),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = context.getString(R.string.notification_channel_results_description) }
        )
    }

    private companion object {
        const val REMINDER_CHANNEL_ID = "plan_reminders"
        const val RESULTS_CHANNEL_ID = "period_results"
        const val PLAN_NOTIFICATION_ID = 1801
        const val WEEK_NOTIFICATION_ID = 2001
        const val MONTH_NOTIFICATION_ID = 2002
        const val PLAN_DEEP_LINK = "jobtracker://tasks/plan?showTomorrow=true"
        const val SUMMARY_DEEP_LINK = "jobtracker://tasks/summary?period="
    }
}
