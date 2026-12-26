package com.rudi.game.audio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import com.rudi.game.data.GameSettings
import com.rudi.game.phone.Sfx
import com.rudi.game.story.Content
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Music and sound effects, all synthesised in code (no audio files).
 * Music volume and sound volume follow Pengaturan.
 */
object Audio {
    private const val RATE = Synth.RATE
    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    /** The last few songs rendered (each is a minute or more of sound, so not every song is kept). */
    private val cache = object : LinkedHashMap<String, ShortArray>(4, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ShortArray>?) = size > 3
    }
    private val sfxCache = HashMap<Sfx, ShortArray>()
    private var track: AudioTrack? = null
    private var wanted: String? = null
    var current: String? = null
        private set
    var playing = false
        private set
    private var app: Context? = null

    fun init(c: Context) { app = c.applicationContext; listenNoisy(c.applicationContext) }
    private const val PREFS = "audio"

    private fun musicVol(): Float = (app?.let { GameSettings(it).musicVolume } ?: 70) / 100f * 0.8f
    private fun sfxVol(): Float = (app?.let { GameSettings(it).sfxVolume } ?: 80) / 100f

    /**
     * A track the player picked in Musik. It keeps playing until they pick another or choose
     * "Ikut waktu" again; until then the phone does not switch music for the time of day.
     */
    var chosen: String? = null

    /** False while the game is in the background: no sound effects then (a ringing phone stays quiet). */
    var foreground = true

    /** Music turned down (a phone ringing), restored by [duck] false. */
    private var ducked = false
    /** How far the current track has faded in, 0..1. */
    private var fadeGain = 1f
    private var fadeRun: Runnable? = null

    // ---------------------------------------------------------------- holds: the player's Jeda, audio focus, headphones

    /**
     * The player pressed Jeda: music stays off (also after the screen turns off or another app) until Putar,
     * or until the game is closed: tomorrow's game starts with music again, not in an unexplained silence.
     */
    private var userHeld = false
    /** Another app took the sound for good, or the headphones came out: off until the player presses Putar. */
    private var focusHeld = false
    /** A short loss (a call, a voice note): back when the focus returns. */
    private var shortLoss = false
    /** Another app asked us to play quieter. */
    private var focusDuck = false
    private var hasFocus = false
    private var focusRequest: Any? = null
    private var noisy: BroadcastReceiver? = null

    /** Music is off on purpose (Jeda, lost focus, headphones out). */
    val held get() = userHeld || focusHeld
    /** Paused by the player's own Jeda only (not by headphones coming out or another app). */
    val pausedByPlayer get() = userHeld && !focusHeld

    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        main.post {
            when (change) {
                AudioManager.AUDIOFOCUS_LOSS -> { hasFocus = false; focusHeld = true; shortLoss = false; pauseTrack(); Narrator.stop() }
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> { if (playing) shortLoss = true; pauseTrack(); Narrator.stop() }
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> { focusDuck = true; refreshVolume() }
                AudioManager.AUDIOFOCUS_GAIN -> {
                    hasFocus = true; focusDuck = false; refreshVolume()
                    if (shortLoss) { shortLoss = false; resume() }
                }
            }
        }
    }

    private fun attributes(): android.media.AudioAttributes = android.media.AudioAttributes.Builder()
        .setUsage(android.media.AudioAttributes.USAGE_GAME)
        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC).build()

    /** Ask Android for the sound before playing (USAGE_GAME), so the game never plays over another app's music. */
    private fun requestFocus(): Boolean {
        if (hasFocus) return true
        val am = app?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return true
        val r = if (android.os.Build.VERSION.SDK_INT >= 26) {
            val req = (focusRequest as? android.media.AudioFocusRequest) ?: android.media.AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(attributes()).setOnAudioFocusChangeListener(focusListener, main).setWillPauseWhenDucked(false).build().also { focusRequest = it }
            am.requestAudioFocus(req)
        } else @Suppress("DEPRECATION") am.requestAudioFocus(focusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
        hasFocus = r == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        return hasFocus
    }

    private fun abandonFocus() {
        val am = app?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        if (android.os.Build.VERSION.SDK_INT >= 26) (focusRequest as? android.media.AudioFocusRequest)?.let { am.abandonAudioFocusRequest(it) }
        else @Suppress("DEPRECATION") am.abandonAudioFocus(focusListener)
        hasFocus = false
    }

    /** Headphones pulled out: stop at once rather than play on the speaker. */
    private fun listenNoisy(c: Context) {
        if (noisy != null) return
        val r = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, i: Intent?) {
                if (i?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) main.post { if (playing) focusHeld = true; pauseTrack(); Narrator.stop() }
            }
        }
        val f = IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
        if (android.os.Build.VERSION.SDK_INT >= 33) c.registerReceiver(r, f, Context.RECEIVER_NOT_EXPORTED) else c.registerReceiver(r, f)
        noisy = r
    }

    /** Musik's Jeda. */
    fun userPause() { userHeld = true; pauseTrack(); abandonFocus() }
    /** Musik's Putar, or picking a song: the player wants sound again. */
    fun userPlay() { userHeld = false; focusHeld = false; shortLoss = false; if (track != null) resume() else (wanted ?: current)?.let { play(it) } }

    // ---------------------------------------------------------------- playing

    /** Start (or switch to) a looping track, fading the old one out and the new one in. Generating it may take a moment the first time. */
    fun play(id: String) {
        if (id == current && (playing || held)) return
        wanted = id
        worker.execute {
            val pcm = synchronized(cache) { cache[id] } ?: render(id).also { synchronized(cache) { cache[id] = it } }
            main.post {
                if (wanted != id) return@post
                val old = track
                if (old != null && playing && id != current) {
                    // Fade the old track out, then let the new one rise.
                    ramp(1f, 0f, 700) { if (wanted == id) start(id, pcm, fadeIn = true) }
                    return@post
                }
                start(id, pcm, fadeIn = old != null)
            }
        }
    }

    /** Writes the song again and again into a streaming track, so a long song needs no large buffer. */
    private class Loop(val t: AudioTrack, val pcm: ShortArray) : Thread("musik") {
        @Volatile var running = true
        override fun run() {
            var off = 0
            while (running) {
                val n = minOf(4096, pcm.size - off)
                val r = runCatching { t.write(pcm, off, n) }.getOrDefault(-1)
                if (r < 0) break
                if (r == 0) { try { sleep(20) } catch (_: InterruptedException) { break }; continue }
                off += r; if (off >= pcm.size) off = 0
            }
            runCatching { t.release() }
        }
    }
    private var loop: Loop? = null
    private var curLen = 0

    private fun newTrack(): AudioTrack {
        val min = AudioTrack.getMinBufferSize(RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT).coerceAtLeast(4096)
        return if (android.os.Build.VERSION.SDK_INT >= 23) AudioTrack.Builder().setAudioAttributes(attributes())
            .setAudioFormat(AudioFormat.Builder().setSampleRate(RATE).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).setEncoding(AudioFormat.ENCODING_PCM_16BIT).build())
            .setBufferSizeInBytes(min * 4).setTransferMode(AudioTrack.MODE_STREAM).build()
        else @Suppress("DEPRECATION") AudioTrack(AudioManager.STREAM_MUSIC, RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT, min * 4, AudioTrack.MODE_STREAM)
    }

    private fun start(id: String, pcm: ShortArray, fadeIn: Boolean) {
        stopTrack()
        val t = newTrack()
        track = t; current = id; curLen = pcm.size
        fadeGain = if (fadeIn) 0f else 1f
        applyVolume(t)
        loop = Loop(t, pcm).also { it.start() }
        // Ready, but silent while the player (or another app) holds the music.
        if (held || !requestFocus()) { playing = false; return }
        t.play(); playing = true
        if (fadeIn) ramp(0f, 1f, 900) {}
    }

    /** Moves the current track's fade from [from] to [to] over [ms], then runs [done]. */
    private fun ramp(from: Float, to: Float, ms: Long, done: () -> Unit) {
        fadeRun?.let { main.removeCallbacks(it) }
        val steps = (ms / 40).coerceAtLeast(1)
        var i = 0
        val r = object : Runnable {
            override fun run() {
                i++
                fadeGain = from + (to - from) * (i.toFloat() / steps)
                track?.let { applyVolume(it) }
                if (i < steps) main.postDelayed(this, 40) else { fadeRun = null; done() }
            }
        }
        fadeRun = r
        main.post(r)
    }

    private fun pauseTrack() { runCatching { track?.pause() }; playing = false }
    /** The game left the screen. */
    fun pause() { pauseTrack() }
    /** The game is back, or a short loss of focus is over: music again, unless it is held. */
    fun resume() {
        val t = track ?: return
        if (playing || held || !requestFocus()) return
        applyVolume(t); runCatching { t.play() }; playing = true
    }
    fun stop() { wanted = null; stopTrack(); current = null }

    fun refreshVolume() { track?.let { applyVolume(it) } }

    /** Turn the music down to a quarter while the phone rings, and back up after. */
    fun duck(on: Boolean) { ducked = on; track?.let { applyVolume(it) } }

    @Suppress("DEPRECATION")
    private fun applyVolume(t: AudioTrack) { val v = musicVol() * fadeGain * (if (ducked || focusDuck) 0.25f else if (narrating) 0.3f else 1f); runCatching { t.setStereoVolume(v, v) } }

    /** "Bacakan teks cerita" is reading a line: the music steps back to 30%, then comes up again. */
    private var narrating = false
    fun narrate(on: Boolean) { if (narrating == on) return; narrating = on; track?.let { applyVolume(it) } }

    private fun stopTrack() {
        val l = loop; val t = track
        loop = null; track = null; playing = false
        if (l != null) { l.running = false; runCatching { t?.pause(); t?.flush() }; l.interrupt() }
        else t?.let { runCatching { it.stop() }; it.release() }
    }

    /** Position in the current loop, 0..1, for the player's progress bar. */
    fun progress(): Float {
        val t = track ?: return 0f
        val len = curLen.takeIf { it > 0 } ?: return 0f
        return (runCatching { t.playbackHeadPosition }.getOrDefault(0).toLong() % len).toFloat() / len
    }

    fun sfx(kind: Sfx) {
        val vol = sfxVol()
        if (vol <= 0f || !foreground || focusHeld || shortLoss) return
        worker.execute {
            val pcm = sfxCache.getOrPut(kind) { renderSfx(kind) }
            main.post {
                val t = if (android.os.Build.VERSION.SDK_INT >= 23) AudioTrack.Builder().setAudioAttributes(attributes())
                    .setAudioFormat(AudioFormat.Builder().setSampleRate(RATE).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).setEncoding(AudioFormat.ENCODING_PCM_16BIT).build())
                    .setBufferSizeInBytes(pcm.size * 2).setTransferMode(AudioTrack.MODE_STATIC).build()
                else @Suppress("DEPRECATION") AudioTrack(AudioManager.STREAM_MUSIC, RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT, pcm.size * 2, AudioTrack.MODE_STATIC)
                t.write(pcm, 0, pcm.size)
                @Suppress("DEPRECATION") t.setStereoVolume(vol, vol)
                t.play()
                main.postDelayed({ runCatching { t.release() } }, pcm.size * 1000L / RATE + 200)
            }
        }
    }

    // ---------------------------------------------------------------- synthesis

    /** The songs themselves are made in [Synth], which needs nothing from Android (and is tested on its own). */
    fun render(id: String): ShortArray = Synth.render(id)

    private fun renderSfx(kind: Sfx): ShortArray {
        fun tone(freqs: List<Pair<Double, Double>>, decay: Double, len: Double, noise: Double = 0.0): ShortArray {
            val n = (len * RATE).toInt()
            val rnd = Random(1)
            return ShortArray(n) { i ->
                val tt = i.toDouble() / RATE
                var v = 0.0
                for ((f, start) in freqs) if (tt >= start) v += sin(2 * PI * f * (tt - start)) * exp(-(tt - start) * decay)
                v += noise * (rnd.nextDouble() * 2 - 1) * exp(-tt * decay * 2)
                (v * 0.35 * 32767).toInt().coerceIn(-32767, 32767).toShort()
            }
        }
        return when (kind) {
            Sfx.TAP -> tone(listOf(1200.0 to 0.0), 60.0, 0.05)
            Sfx.POP -> tone(listOf(660.0 to 0.0, 990.0 to 0.04), 25.0, 0.15)
            Sfx.NOTIFY -> tone(listOf(880.0 to 0.0, 1318.5 to 0.09, 1760.0 to 0.18), 9.0, 0.5)
            Sfx.SHUTTER -> tone(listOf(300.0 to 0.0), 40.0, 0.12, noise = 0.8)
            Sfx.SUCCESS -> tone(listOf(523.3 to 0.0, 659.3 to 0.08, 784.0 to 0.16, 1046.5 to 0.24), 6.0, 0.7)
            Sfx.ERROR -> tone(listOf(220.0 to 0.0, 196.0 to 0.08), 12.0, 0.25)
            Sfx.COIN -> tone(listOf(987.8 to 0.0, 1318.5 to 0.07), 10.0, 0.35)
            // A soft chime with a breath of air as a scene opens.
            Sfx.SCENE -> tone(listOf(392.0 to 0.0, 587.3 to 0.12, 784.0 to 0.24), 3.5, 1.2, noise = 0.12)
            // A chat message: two soft wooden notes, rising.
            Sfx.MESSAGE -> tone(listOf(783.99 to 0.0, 1174.66 to 0.11), 14.0, 0.4)
            // The ringtone: a bright little phrase, played again every two seconds while the phone rings.
            Sfx.RING -> tone(listOf(1318.5 to 0.0, 1568.0 to 0.12, 1318.5 to 0.24, 1568.0 to 0.36, 1975.5 to 0.5, 1568.0 to 0.68), 5.0, 1.3)
        }
    }
}
