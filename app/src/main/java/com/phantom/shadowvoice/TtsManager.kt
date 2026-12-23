package com.phantom.shadowvoice

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class TtsManager(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var ready = false

    fun init(onReady: () -> Unit) {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val lang = Locale("ar", "EG")
                val res = tts?.setLanguage(lang)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.setLanguage(Locale("ar"))
                }
                tts?.setSpeechRate(0.95f)
                tts?.setPitch(1.0f)
                ready = true
                onReady()
            }
        }
    }

    fun speak(text: String) {
        if (!ready) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "shadow_${System.currentTimeMillis()}")
    }

    fun shutdown() { tts?.shutdown(); tts = null; ready = false }
}
