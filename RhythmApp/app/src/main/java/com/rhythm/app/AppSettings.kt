package com.rhythm.app

import android.content.Context

/** Small SharedPreferences wrapper for the two user-facing settings. */
object AppSettings {
    private const val PREFS = "rhythm_settings"
    private const val KEY_VOICE = "voice_on"
    private const val KEY_ALERT_STYLE = "alert_style" // "full" or "small"

    fun voiceOn(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_VOICE, true)

    fun setVoiceOn(context: Context, on: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_VOICE, on).apply()
    }

    fun alertStyle(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_ALERT_STYLE, "full") ?: "full"

    fun setAlertStyle(context: Context, style: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_ALERT_STYLE, style).apply()
    }
}
