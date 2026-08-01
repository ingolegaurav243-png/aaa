package com.rhythm.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/**
 * Turns a Task's start/end times into two exact alarms (one to announce the task
 * starting, one to announce it finishing and hand off to whatever is next).
 * Each task uses two distinct request codes so start/end can be scheduled and
 * cancelled independently.
 */
object AlarmScheduler {

    private fun requestCode(taskId: Long, isEnd: Boolean): Int =
        (taskId * 2 + if (isEnd) 1 else 0).toInt()

    private fun nextOccurrence(minuteOfDay: Int): Calendar {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, minuteOfDay / 60)
        cal.set(Calendar.MINUTE, minuteOfDay % 60)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        if (cal.timeInMillis <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal
    }

    private fun buildPendingIntent(
        context: Context,
        task: Task,
        isEnd: Boolean
    ): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("taskId", task.id)
            putExtra("title", task.title)
            putExtra("isEnd", isEnd)
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getBroadcast(context, requestCode(task.id, isEnd), intent, flags)
    }

    fun schedule(context: Context, task: Task) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val startTime = nextOccurrence(task.startMinute).timeInMillis
        val endTime = nextOccurrence(task.endMinute).timeInMillis

        setExact(am, startTime, buildPendingIntent(context, task, isEnd = false))
        setExact(am, endTime, buildPendingIntent(context, task, isEnd = true))
    }

    private fun setExact(am: AlarmManager, triggerAt: Long, pi: PendingIntent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
            // Falls back to an inexact alarm if the user hasn't granted the
            // "Alarms & reminders" permission yet; still fires, just less precisely.
            am.set(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            return
        }
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
    }

    fun cancel(context: Context, task: Task) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(buildPendingIntent(context, task, isEnd = false))
        am.cancel(buildPendingIntent(context, task, isEnd = true))
    }

    /** Re-arms every saved task's alarms — used after boot, since alarms don't survive a reboot. */
    fun rescheduleAll(context: Context) {
        TaskStore.getAll(context).forEach { schedule(context, it) }
    }
}
