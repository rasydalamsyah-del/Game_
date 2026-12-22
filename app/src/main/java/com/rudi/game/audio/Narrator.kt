package com.rudi.game.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * "Bacakan teks cerita": the phone's own text-to-speech reads each story line aloud, in Indonesian
 * (id-ID), for players who find reading the screen hard. Started the first time it is needed; a line
 * that comes while the voice is still loading waits for it.
 */
object Narrator {
    private var tts: TextToSpeech? = null
    private var ready = false
    private var pending: String? = null

    fun say(c: Context, text: String) {
        if (text.isBlank()) return
        val t = tts
        if (t == null) {
            pending = text
            tts = TextToSpeech(c.applicationContext) { status ->
                ready = status == TextToSpeech.SUCCESS
                if (ready) {
                    tts?.language = Locale("id", "ID")
                    pending?.let { tts?.speak(it, TextToSpeech.QUEUE_FLUSH, null, "line") }
                    pending = null
                }
            }
            return
        }
        if (!ready) { pending = text; return }
        t.speak(text, TextToSpeech.QUEUE_FLUSH, null, "line")
    }

    fun stop() { tts?.stop() }
}
