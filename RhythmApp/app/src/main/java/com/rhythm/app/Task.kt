package com.rhythm.app

import org.json.JSONObject

/**
 * A single scheduled task. startMinute/endMinute are minutes since midnight (0-1439),
 * which makes alarm math and persistence simple.
 *
 * status: null (not marked yet), "done" (user tapped the orange check), or
 * "missed" (user tapped the red cross). Reset automatically each new day.
 */
data class Task(
    val id: Long,
    val title: String,
    val description: String,
    val startMinute: Int,
    val endMinute: Int,
    val status: String? = null,
    val statusDateKey: String? = null // yyyy-MM-dd the status applies to
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("description", description)
        put("startMinute", startMinute)
        put("endMinute", endMinute)
        put("status", status ?: JSONObject.NULL)
        put("statusDateKey", statusDateKey ?: JSONObject.NULL)
    }

    companion object {
        fun fromJson(o: JSONObject): Task = Task(
            id = o.getLong("id"),
            title = o.getString("title"),
            description = o.optString("description", ""),
            startMinute = o.getInt("startMinute"),
            endMinute = o.getInt("endMinute"),
            status = if (o.isNull("status")) null else o.optString("status"),
            statusDateKey = if (o.isNull("statusDateKey")) null else o.optString("statusDateKey")
        )
    }

    fun startLabel(): String = minutesTo12h(startMinute)
    fun endLabel(): String = minutesTo12h(endMinute)
}

fun minutesTo12h(mins: Int): String {
    val h24 = mins / 60
    val m = mins % 60
    val ampm = if (h24 >= 12) "PM" else "AM"
    var h12 = h24 % 12
    if (h12 == 0) h12 = 12
    return String.format("%d:%02d %s", h12, m, ampm)
}

