package com.galaxymap.app.domain.navigation

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

/**
 * Thin wrapper around Android TTS. All failures are silent so navigation never blocks on speech.
 */
class SpeechAnnouncer(private val context: Context) {

    private var engine: TextToSpeech? = null
    private var ready = false
    private var currentRate = 0.92f
    private var pendingText: String? = null
    private var pendingRate: Float = 0.92f
    private var pendingInterrupt: Boolean = true
    private val utteranceCounter = AtomicInteger(0)

    /**
     * @param interrupt true for warnings and direct user actions, false for ordinary turn cues
     * that may wait behind the current sentence instead of cutting it off.
     */
    fun speak(text: String, rate: Float = 0.92f, interrupt: Boolean = true) {
        if (text.isBlank()) return
        currentRate = rate.coerceIn(0.6f, 1.3f)
        val tts = engine ?: createEngine() ?: return
        if (!ready) {
            pendingText = text
            pendingRate = currentRate
            pendingInterrupt = interrupt
            return
        }
        tts.setSpeechRate(currentRate)
        val utteranceId = "galaxy-${utteranceCounter.incrementAndGet()}"
        val queueMode = if (interrupt) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        tts.speak(text, queueMode, null, utteranceId)
    }

    fun stop() {
        engine?.stop()
    }

    fun shutdown() {
        runCatching { engine?.stop() }
        runCatching { engine?.shutdown() }
        engine = null
        ready = false
    }

    private fun createEngine(): TextToSpeech? {
        if (engine != null) return engine
        val created = runCatching {
            TextToSpeech(context) { status ->
                val tts = engine
                if (status == TextToSpeech.SUCCESS && tts != null) {
                    val languageResult = tts.setLanguage(Locale.SIMPLIFIED_CHINESE)
                    ready = languageResult != TextToSpeech.LANG_MISSING_DATA &&
                        languageResult != TextToSpeech.LANG_NOT_SUPPORTED
                    runCatching {
                        tts.setSpeechRate(currentRate)
                        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) = Unit
                            override fun onDone(utteranceId: String?) = Unit
                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) = Unit
                        })
                    }
                    if (ready) {
                        pendingText?.let { queued ->
                            pendingText = null
                            val queueMode = if (pendingInterrupt) {
                                TextToSpeech.QUEUE_FLUSH
                            } else {
                                TextToSpeech.QUEUE_ADD
                            }
                            tts.setSpeechRate(pendingRate)
                            tts.speak(
                                queued,
                                queueMode,
                                null,
                                "galaxy-${utteranceCounter.incrementAndGet()}",
                            )
                        }
                    }
                }
            }
        }.getOrNull()
        engine = created
        return created
    }
}
