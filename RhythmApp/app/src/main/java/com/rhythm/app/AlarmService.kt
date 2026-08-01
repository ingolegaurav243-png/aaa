package com.rhythm.app

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.PowerManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import kotlin.random.Random

/**
 * Does the actual work when an alarm fires: shows a full-screen-capable
 * notification and speaks a natural-sounding message aloud, then stops itself.
 * Runs as a foreground service so Android doesn't kill it mid-sentence.
 */
class AlarmService : Service(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var pendingMessage: String = ""

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val taskId = intent?.getLongExtra("taskId", -1L) ?: -1L
        val title = intent?.getStringExtra("title") ?: "Task"
        val description = intent?.getStringExtra("description") ?: ""
        val nextTitle = intent?.getStringExtra("nextTitle")
        val isEnd = intent?.getBooleanExtra("isEnd", false) ?: false

        pendingMessage = if (isEnd) Phrases.end(title, nextTitle) else Phrases.start(title)

        val useFullScreen = AppSettings.alertStyle(this) == "full"
        val voiceOn = AppSettings.voiceOn(this)

        val pm = getSystemService(POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Rhythm:AlarmWakeLock")
        wakeLock?.acquire(30_000L)

        val notification = NotificationHelper.build(
            this, taskId, title, description, pendingMessage, isEnd, useFullScreen
        )
        startForeground(NotificationHelper.NOTIFICATION_ID, notification)

        if (voiceOn) {
            tts = TextToSpeech(this, this)
        } else {
            stopSelfSafely()
        }
        return START_NOT_STICKY
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            stopSelfSafely()
            return
        }
        tts?.language = Locale.getDefault()
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) { stopSelfSafely() }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) { stopSelfSafely() }
        })
        tts?.speak(pendingMessage, TextToSpeech.QUEUE_FLUSH, null, "rhythm_utterance")
    }

    private fun stopSelfSafely() {
        if (wakeLock?.isHeld == true) wakeLock?.release()
        tts?.stop()
        tts?.shutdown()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        if (wakeLock?.isHeld == true) wakeLock?.release()
        tts?.shutdown()
        super.onDestroy()
    }
}

/** A small pool of natural-sounding phrasings so alarms don't repeat the same line every time. */
object Phrases {
    private val startTemplates = listOf<(String) -> String>(
        { t -> "Hey, time to start $t." },
        { t -> "$t kicks off now. You've got this." },
        { t -> "Quick heads up, $t is starting." },
        { t -> "It's $t time. Let's get into it." },
        { t -> "Reminder from your plan, $t starts now." },
        { t -> "Alright, switching gears to $t." }
    )
    private val endWithNext = listOf<(String, String) -> String>(
        { t, n -> "Nice, $t is done. Up next, $n." },
        { t, n -> "That wraps up $t. Time to move on to $n." },
        { t, n -> "$t finished. Let's shift into $n." },
        { t, n -> "Good work on $t. $n is up next." },
        { t, n -> "You've completed $t. Ready for $n?" }
    )
    private val endNoNext = listOf<(String) -> String>(
        { t -> "You're all wrapped up with $t." },
        { t -> "$t is finished. Nothing else on the plan right now." },
        { t -> "Done with $t. Nice work today." },
        { t -> "That's $t complete. Take a breath." }
    )

    fun start(title: String): String = startTemplates[Random.nextInt(startTemplates.size)](title)

    fun end(title: String, nextTitle: String?): String =
        if (nextTitle != null) endWithNext[Random.nextInt(endWithNext.size)](title, nextTitle)
        else endNoNext[Random.nextInt(endNoNext.size)](title)
}
