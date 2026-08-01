package com.rhythm.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Fires at a task's start or end time. Hands off to AlarmService, which does the
 * actual notification + text-to-speech work (a BroadcastReceiver only gets a
 * few seconds of runtime, which isn't enough for TTS to finish speaking).
 */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra("taskId", -1L)
        val isEnd = intent.getBooleanExtra("isEnd", false)

        val allTasks = TaskStore.getAll(context)
        val task = allTasks.find { it.id == taskId }
        val title = task?.title ?: intent.getStringExtra("title") ?: "Task"
        val description = task?.description ?: ""

        // Whichever task starts next today, for a natural "up next" phrase on end alerts.
        val nextTitle = if (isEnd && task != null) {
            allTasks.filter { it.startMinute > task.endMinute }
                .minByOrNull { it.startMinute }
                ?.title
        } else null

        val serviceIntent = Intent(context, AlarmService::class.java).apply {
            putExtra("taskId", taskId)
            putExtra("title", title)
            putExtra("description", description)
            putExtra("isEnd", isEnd)
            putExtra("nextTitle", nextTitle)
        }
        context.startForegroundService(serviceIntent)

        // Re-arm this task for the same time tomorrow, so it repeats daily.
        if (task != null) {
            AlarmScheduler.schedule(context, task)
        }
    }
}
