package com.rudi.game.audio

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/**
 * "Bacakan teks cerita": the phone's own text-to-speech reads each story line aloud, in Indonesian
 * (id-ID), for players who find reading the screen hard. Started the first time it is needed; a line
 * that comes while the voice is still loading waits for it.
 *
 * - Auto waits for a line to be read out ([whenDone]) before it counts its pause.
 * - A phone without an Indonesian voice is told so ([check]), instead of hearing an English accent or nothing.
 * - Each speaker has their own pitch, so who is talking can be heard; the name is said only when the speaker changes.
 */
object Narrator {
    const val MISSING = "Suara bahasa Indonesia belum terpasang di HP ini. Pasang lewat Setelan HP > Bahasa > Text-to-speech."

    private val main = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var ready = false
    private var pending: Pair<String, Float>? = null
    private var waiting: (() -> Unit)? = null
    private var lastWho: String? = null
    /** null until the voice has loaded; then whether the phone can speak Indonesian. */
    var hasIndonesian: Boolean? = null; private set
    @Volatile var speaking = false; private set
    @Volatile private var current = 0

    /** Starts the voice if needed and answers on the main thread whether Indonesian can be read aloud. */
    fun check(c: Context, answer: (Boolean) -> Unit) {
        hasIndonesian?.let { answer(it); return }
        start(c) { answer(hasIndonesian == true) }
    }

    /**
     * Reads [text]; [who] is the speaker's name as shown (empty for narration) and [pitch] their voice.
     * The name is read only when the speaker changes from the line before.
     */
    fun say(c: Context, who: String, text: String, pitch: Float = 1f) {
        // No Indonesian voice: nothing is queued, so Auto (whenDone) never waits on a line that won't be read.
        if (text.isBlank() || hasIndonesian == false) return
        com.rudi.game.data.GameSettings(c).let { rate = it.voiceRate / 100f; volume = it.voiceVolume / 100f }
        val line = if (who.isNotEmpty() && who != lastWho) "$who. $text" else text
        lastWho = who
        if (tts == null) { pending = line to pitch; start(c) { }; return }
        if (!ready) { pending = line to pitch; return }
        speak(line, pitch)
    }

    /** Runs [then] once the current line has been read out, or at once when nothing is being read. */
    fun whenDone(then: () -> Unit) {
        if (hasIndonesian == false || (!speaking && pending == null)) { then(); return }
        waiting = then
    }

    private var cutOff = false

    /** Whether the last line was cut off by [stop]; asking clears it. */
    fun takeCutOff(): Boolean = cutOff.also { cutOff = false }

    /** Said once per run of the game in a scene, when the phone has no Indonesian voice. */
    var toldMissing = false

    /** The next line says its speaker's name again (a line heard again on a long press). */
    fun forgetSpeaker() { lastWho = null }

    /** Silence now: the game went to the background, the scene ended, or the player turned it off. */
    fun stop() {
        // A line still being read (or waited on) is cut off: coming back to the game reads it again.
        if (speaking || pending != null || waiting != null) cutOff = true
        waiting = null; pending = null; lastWho = null
        speaking = false
        Audio.narrate(false)
        tts?.stop()
    }

    /** Frees the phone's voice engine; the next line starts it again. */
    fun shutdown() {
        stop()
        tts?.shutdown(); tts = null; ready = false; onLoad.clear()
    }

    /** Everyone waiting for the voice to finish loading (a check asked while it loads is answered then). */
    private val onLoad = mutableListOf<() -> Unit>()

    private fun start(c: Context, loaded: () -> Unit) {
        if (tts != null) { if (hasIndonesian != null) loaded() else onLoad += loaded; return }
        onLoad += loaded
        tts = TextToSpeech(c.applicationContext) { status ->
            main.post {
                val t = tts ?: return@post
                val r = if (status == TextToSpeech.SUCCESS) t.setLanguage(Locale("id", "ID")) else TextToSpeech.LANG_NOT_SUPPORTED
                hasIndonesian = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
                ready = hasIndonesian == true
                if (ready) {
                    t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        // A line cut off by the next one (QUEUE_FLUSH) reports as stopped, under its own id: only the current line counts.
                        override fun onStart(id: String?) {}
                        override fun onDone(id: String?) { finished(id) }
                        @Deprecated("Deprecated in Java") override fun onError(id: String?) { finished(id) }
                        override fun onError(id: String?, code: Int) { finished(id) }
                    })
                    pending?.let { (l, p) -> speak(l, p) }
                } else waiting?.let { w -> waiting = null; w() }
                pending = null
                val all = onLoad.toList(); onLoad.clear(); all.forEach { it() }
            }
        }
    }

    /** Kecepatan suara (0.5 to 2) and Volume suara pembaca (0 to 1), from Pengaturan game. */
    var rate = 1f
    var volume = 1f

    private fun speak(line: String, pitch: Float) {
        val t = tts ?: return
        speaking = true
        current++
        t.setPitch(pitch)
        t.setSpeechRate(rate)
        Audio.narrate(true)
        val params = android.os.Bundle().apply { putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume) }
        t.speak(line, TextToSpeech.QUEUE_FLUSH, params, "line$current")
    }

    /** Settings changed: read a short line so the player hears the new speed and volume. */
    fun sample(c: Context) { lastWho = null; say(c, "", "Begini suaraku sekarang.") }

    private fun finished(id: String?) {
        if (id != "line$current") return
        speaking = false
        main.post { if (!speaking) Audio.narrate(false) }
        main.post { if (!speaking) waiting?.let { w -> waiting = null; w() } }
    }
}
