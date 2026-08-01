package com.rhythm.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

object NotificationHelper {
    const val CHANNEL_ID = "rhythm_alarms"
    const val NOTIFICATION_ID = 1001

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Task alarms",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Full-screen reminders when your tasks start and finish"
                    enableVibration(true)
                    setBypassDnd(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    /**
     * Builds the alert notification. Because it carries a full-screen intent on a
     * HIGH-importance, CATEGORY_ALARM channel, Android will launch
     * AlarmFullScreenActivity directly over the lock screen (same mechanism apps
     * like Google Calendar and alarm clocks use for "X starts in 15 minutes").
     * If the phone is unlocked and in use, it falls back to a normal heads-up
     * notification instead of interrupting with a full screen.
     */
    fun build(
        context: Context,
        taskId: Long,
        title: String,
        description: String,
        message: String,
        isEnd: Boolean,
        useFullScreen: Boolean
    ): Notification {
        ensureChannel(context)

        val openApp = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                if (description.isNotBlank()) "$message\n$description" else message
            ))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(openApp)

        if (useFullScreen) {
            val fullScreenIntent = Intent(context, AlarmFullScreenActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("taskId", taskId)
                putExtra("title", title)
                putExtra("description", description)
                putExtra("message", message)
                putExtra("isEnd", isEnd)
            }
            val fullScreenPendingIntent = PendingIntent.getActivity(
                context,
                (taskId * 10 + if (isEnd) 1 else 0).toInt(),
                fullScreenIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.setFullScreenIntent(fullScreenPendingIntent, true)
        }

        return builder.build()
    }
}
