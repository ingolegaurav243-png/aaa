package com.rhythm.app

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.text.format.DateFormat
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Shown full-screen, even over the lock screen, when a task's start or end
 * alarm fires — the same mechanism used for incoming calls and time-sensitive
 * reminders like "your train leaves in 15 minutes."
 *
 * Lets the person immediately mark the task orange (completed) or red (not
 * completed) without unlocking the phone first.
 */
class AlarmFullScreenActivity : AppCompatActivity() {

    private var taskId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showOverLockScreen()
        setContentView(R.layout.activity_alarm_fullscreen)

        taskId = intent.getLongExtra("taskId", -1L)
        val title = intent.getStringExtra("title") ?: "Task"
        val description = intent.getStringExtra("description") ?: ""
        val message = intent.getStringExtra("message") ?: ""
        val isEnd = intent.getBooleanExtra("isEnd", false)

        findViewById<TextView>(R.id.fsTime).text =
            DateFormat.getTimeFormat(this).format(Date())
        findViewById<TextView>(R.id.fsTitle).text = title
        findViewById<TextView>(R.id.fsMessage).text = message
        findViewById<TextView>(R.id.fsDescription).apply {
            text = description
            visibility = if (description.isBlank()) android.view.View.GONE else android.view.View.VISIBLE
        }

        // These "complete" buttons make the most sense once a task has actually
        // ended; for a start alert they're still offered in case the person
        // wants to log it immediately, but they're most useful on the end alert.
        findViewById<Button>(R.id.btnOrangeDone).setOnClickListener {
            markStatus("done")
        }
        findViewById<Button>(R.id.btnRedMissed).setOnClickListener {
            markStatus("missed")
        }
        findViewById<Button>(R.id.btnDismiss).setOnClickListener {
            finish()
        }
    }

    private fun markStatus(status: String) {
        if (taskId != -1L) {
            val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            TaskStore.updateStatus(this, taskId, status, todayKey)
        }
        finish()
    }

    private fun showOverLockScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            km.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}
