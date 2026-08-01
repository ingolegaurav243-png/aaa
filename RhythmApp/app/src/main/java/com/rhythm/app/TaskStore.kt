package com.rhythm.app

import android.content.Context
import org.json.JSONArray

/**
 * Simple local persistence. Tasks are saved as a JSON array in SharedPreferences,
 * so the schedule survives app restarts and reboots.
 */
object TaskStore {
    private const val PREFS = "rhythm_prefs"
    private const val KEY_TASKS = "tasks"

    fun getAll(context: Context): MutableList<Task> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_TASKS, "[]") ?: "[]"
        val arr = JSONArray(raw)
        val list = mutableListOf<Task>()
        for (i in 0 until arr.length()) {
            list.add(Task.fromJson(arr.getJSONObject(i)))
        }
        list.sortBy { it.startMinute }
        return list
    }

    fun saveAll(context: Context, tasks: List<Task>) {
        val arr = JSONArray()
        tasks.forEach { arr.put(it.toJson()) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TASKS, arr.toString())
            .apply()
    }

    fun add(context: Context, task: Task) {
        val all = getAll(context)
        all.add(task)
        saveAll(context, all)
    }

    fun remove(context: Context, id: Long) {
        val all = getAll(context).filter { it.id != id }
        saveAll(context, all)
    }

    fun nextId(context: Context): Long {
        val all = getAll(context)
        return (all.maxOfOrNull { it.id } ?: 0L) + 1
    }

    /** Marks a task "done" (orange) or "missed" (red) for today, or clears it (undo) if null. */
    fun updateStatus(context: Context, id: Long, status: String?, dateKey: String) {
        val all = getAll(context).map {
            if (it.id == id) it.copy(status = status, statusDateKey = if (status == null) null else dateKey) else it
        }
        saveAll(context, all)
    }
}
