package com.rhythm.app

import org.json.JSONObject

data class ChecklistItem(
    val id: Long,
    val title: String,
    val description: String,
    val status: String? = null // null / "done" / "missed"
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("description", description)
        put("status", status ?: JSONObject.NULL)
    }

    companion object {
        fun fromJson(o: JSONObject): ChecklistItem = ChecklistItem(
            id = o.getLong("id"),
            title = o.getString("title"),
            description = o.optString("description", ""),
            status = if (o.isNull("status")) null else o.optString("status")
        )
    }
}
