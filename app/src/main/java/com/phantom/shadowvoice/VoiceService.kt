package com.phantom.shadowvoice

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*

class VoiceService : Service() {

    companion object {
        private const val CHANNEL = "shadow_voice"
        private const val NOTIF_ID = 42
        private val WAKE_WORDS = listOf("يا شادو", "شادو", "يا ظل", "shadow")
    }

    private lateinit var sr: SpeechRecognizerManager
    private lateinit var tts: TtsManager
    private lateinit var router: CommandRouter

    private var awake = false
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        createChannel()
        val notif = notification("ShadowVoice شغّال")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
        } else {
            startForeground(NOTIF_ID, notif)
        }

        tts = TtsManager(this)
        tts.init { tts.speak("شادو جاهز") }
        router = CommandRouter(this, tts)

        sr = SpeechRecognizerManager(
            this,
            onPartial = { text -> handlePartial(text) },
            onFinal   = { text -> handleFinal(text) }
        )
        sr.start()
    }

    private fun handlePartial(text: String) {
        if (!awake && WAKE_WORDS.any { text.contains(it, ignoreCase = true) }) {
            awake = true
            scope.launch { delay(200); tts.speak("أيوه") }
            scope.launch {
                delay(5000)
                awake = false
            }
        }
    }

    private fun handleFinal(text: String) {
        val cleaned = WAKE_WORDS.fold(text) { acc, w -> acc.replace(w, "", ignoreCase = true) }.trim()
        if (awake && cleaned.isNotBlank()) {
            awake = false
            router.dispatch(cleaned)
        } else if (cleaned.isNotBlank() && EgyptianParser.parse(cleaned) != null) {
            router.dispatch(cleaned)
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel(CHANNEL, "ShadowVoice", NotificationManager.IMPORTANCE_LOW)
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
        }
    }

    private fun notification(text: String): Notification =
        NotificationCompat.Builder(this, CHANNEL)
            .setContentTitle("ShadowVoice")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .build()

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        sr.destroy(); tts.shutdown(); scope.cancel()
        super.onDestroy()
    }
}
