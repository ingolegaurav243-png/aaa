package com.rhythm.app

import android.content.Context
import org.json.JSONArray

object ChecklistStore {
    private const val PREFS = "rhythm_prefs"
    private const val KEY_ITEMS = "checklist_items"

    fun getAll(context: Context): MutableList<ChecklistItem> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_ITEMS, "[]") ?: "[]"
        val arr = JSONArray(raw)
        val list = mutableListOf<ChecklistItem>()
        for (i in 0 until arr.length()) list.add(ChecklistItem.fromJson(arr.getJSONObject(i)))
        return list
    }

    fun saveAll(context: Context, items: List<ChecklistItem>) {
        val arr = JSONArray()
        items.forEach { arr.put(it.toJson()) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_ITEMS, arr.toString()).apply()
    }

    fun add(context: Context, item: ChecklistItem) {
        val all = getAll(context); all.add(item); saveAll(context, all)
    }

    fun remove(context: Context, id: Long) {
        saveAll(context, getAll(context).filter { it.id != id })
    }

    fun updateStatus(context: Context, id: Long, status: String?) {
        val all = getAll(context).map { if (it.id == id) it.copy(status = status) else it }
        saveAll(context, all)
    }

    fun nextId(context: Context): Long = (getAll(context).maxOfOrNull { it.id } ?: 0L) + 1
}
