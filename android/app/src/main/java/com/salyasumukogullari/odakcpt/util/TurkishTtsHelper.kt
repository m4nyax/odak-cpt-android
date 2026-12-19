package com.salyasumukogullari.odakcpt.util

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Lightweight, lifecycle-safe Turkish Text-to-Speech helper for Odak-CPT.
 * Queues a pending utterance if called before engine initialization completes,
 * falls back cleanly to device default locale if tr-TR voice data is unavailable,
 * and never throws or crashes if TTS service is missing on the device.
 */
class TurkishTtsHelper(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    @Volatile
    private var isReady: Boolean = false
    @Volatile
    private var isReleased: Boolean = false
    @Volatile
    private var pendingMessage: String? = null

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext, this)
        }.onFailure { err ->
            AppLog.w("TurkishTtsHelper", "TTS başlatılamadı: ${err.message}")
        }
    }

    override fun onInit(status: Int) {
        if (isReleased) return
        if (status != TextToSpeech.SUCCESS) {
            AppLog.w("TurkishTtsHelper", "TTS init başarısız (status=$status)")
            isReady = false
            return
        }

        val engine = tts ?: return
        val trLocale = Locale("tr", "TR")
        val langResult = runCatching { engine.setLanguage(trLocale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)

        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            AppLog.w("TurkishTtsHelper", "tr-TR ses paketi bulunamadı, cihaz varsayılan dili deneniyor (code=$langResult)")
            runCatching { engine.setLanguage(Locale.getDefault()) }
        }

        runCatching {
            engine.setSpeechRate(0.95f)
            engine.setPitch(1.0f)
        }

        isReady = true
        val queued = pendingMessage
        pendingMessage = null
        if (!queued.isNullOrBlank()) {
            speak(queued)
        }
    }

    /**
     * Speaks the given Turkish instruction immediately (flushing any prior utterance),
     * or caches it until initialization completes.
     */
    fun speak(message: String) {
        if (isReleased || message.isBlank()) return
        val engine = tts ?: return
        if (!isReady) {
            pendingMessage = message
            return
        }
        runCatching {
            engine.speak(message, TextToSpeech.QUEUE_FLUSH, null, "odak_cpt_tts_${System.currentTimeMillis()}")
        }.onFailure { err ->
            AppLog.w("TurkishTtsHelper", "TTS konuşma hatası: ${err.message}")
        }
    }

    /**
     * Stops any ongoing utterance without destroying the engine.
     */
    fun stop() {
        if (isReleased) return
        pendingMessage = null
        runCatching { tts?.stop() }
    }

    /**
     * Releases native TextToSpeech resources. Call from Activity.onDestroy().
     */
    fun release() {
        if (isReleased) return
        isReleased = true
        isReady = false
        pendingMessage = null
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}
