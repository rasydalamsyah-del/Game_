package com.rudi.game.audio

import android.content.Context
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
    private const val RATE = 22050
    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private val cache = HashMap<String, ShortArray>()
    private val sfxCache = HashMap<Sfx, ShortArray>()
    private var track: AudioTrack? = null
    private var wanted: String? = null
    var current: String? = null
        private set
    var playing = false
        private set
    private var app: Context? = null

    fun init(c: Context) { app = c.applicationContext }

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

    /** Start (or switch to) a looping track, fading the old one out and the new one in. Generating it may take a moment the first time. */
    fun play(id: String) {
        if (id == current && playing) return
        wanted = id
        worker.execute {
            val pcm = cache.getOrPut(id) { render(id) }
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

    private fun start(id: String, pcm: ShortArray, fadeIn: Boolean) {
        stopTrack()
        @Suppress("DEPRECATION")
        val t = AudioTrack(AudioManager.STREAM_MUSIC, RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT, pcm.size * 2, AudioTrack.MODE_STATIC)
        t.write(pcm, 0, pcm.size)
        t.setLoopPoints(0, pcm.size, -1)
        track = t; current = id; playing = true
        fadeGain = if (fadeIn) 0f else 1f
        applyVolume(t)
        t.play()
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

    fun pause() { track?.pause(); playing = false }
    fun resume() { if (track != null && !playing) { applyVolume(track!!); track?.play(); playing = true } }
    fun stop() { wanted = null; stopTrack(); current = null }

    fun refreshVolume() { track?.let { applyVolume(it) } }

    /** Turn the music down to a quarter while the phone rings, and back up after. */
    fun duck(on: Boolean) { ducked = on; track?.let { applyVolume(it) } }

    @Suppress("DEPRECATION")
    private fun applyVolume(t: AudioTrack) { val v = musicVol() * fadeGain * (if (ducked) 0.25f else 1f); t.setStereoVolume(v, v) }

    private fun stopTrack() {
        track?.let { runCatching { it.stop() }; it.release() }
        track = null; playing = false
    }

    /** Position in the current loop, 0..1, for the player's progress bar. */
    fun progress(): Float {
        val t = track ?: return 0f
        val len = cache[current]?.size ?: return 0f
        return (t.playbackHeadPosition % len).toFloat() / len
    }

    fun sfx(kind: Sfx) {
        val vol = sfxVol()
        if (vol <= 0f || !foreground) return
        worker.execute {
            val pcm = sfxCache.getOrPut(kind) { renderSfx(kind) }
            main.post {
                @Suppress("DEPRECATION")
                val t = AudioTrack(AudioManager.STREAM_MUSIC, RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT, pcm.size * 2, AudioTrack.MODE_STATIC)
                t.write(pcm, 0, pcm.size)
                @Suppress("DEPRECATION") t.setStereoVolume(vol, vol)
                t.play()
                main.postDelayed({ runCatching { t.release() } }, pcm.size * 1000L / RATE + 200)
            }
        }
    }

    // ---------------------------------------------------------------- synthesis

    private fun note(semitone: Int): Double = 220.0 * Math.pow(2.0, semitone / 12.0)

    /** Render a gentle looping piece: pad chords, plucked arpeggio, soft bass, light hats on faster tracks. */
    fun render(id: String): ShortArray {
        if (id.endsWith(Content.RAIN_LAYER)) return withRain(render(id.removeSuffix(Content.RAIN_LAYER)))
        val tr = Content.tracks.firstOrNull { it.id == id } ?: Content.tracks.first()
        val rnd = Random(tr.seed)
        val progressions = listOf(intArrayOf(0, 7, 9, 5), intArrayOf(0, 9, 5, 7), intArrayOf(9, 5, 0, 7), intArrayOf(0, 5, 9, 7))
        val prog = progressions[rnd.nextInt(progressions.size)]
        val key = rnd.nextInt(-3, 3)
        val beat = 60.0 / tr.bpm
        val bars = 8
        val total = (bars * 4 * beat * RATE).toInt()
        val buf = DoubleArray(total)
        val arpPattern = intArrayOf(0, 2, 1, 2, 0, 2, 1, 3).let { if (rnd.nextBoolean()) it.reversedArray() else it }
        for (bar in 0 until bars) {
            val root = prog[bar % 4] + key
            val minor = root.mod(12) in setOf(9, 2, 4)
            val chord = intArrayOf(root, root + if (minor) 3 else 4, root + 7, root + 12)
            val barStart = (bar * 4 * beat * RATE).toInt()
            val barLen = (4 * beat * RATE).toInt()
            // Pad.
            for (n in 0..2) {
                val f = note(chord[n] - 12)
                for (i in 0 until barLen) {
                    val tt = i.toDouble() / RATE
                    val env = minOf(1.0, tt / 0.6) * minOf(1.0, (barLen - i).toDouble() / RATE / 0.3)
                    buf[barStart + i] += 0.06 * env * (sin(2 * PI * f * tt) + 0.3 * sin(4 * PI * f * tt))
                }
            }
            // Bass.
            for (b in intArrayOf(0, 2)) {
                val f = note(root - 24)
                val s0 = barStart + (b * beat * RATE).toInt()
                val len = (beat * 1.6 * RATE).toInt()
                for (i in 0 until len) { if (s0 + i >= total) break
                    val tt = i.toDouble() / RATE
                    val tri = 2 / PI * Math.asin(sin(2 * PI * f * tt))
                    buf[s0 + i] += 0.12 * exp(-tt * 2.5) * tri }
            }
            // Arpeggio in eighth notes.
            for (k in 0 until 8) {
                val f = note(chord[arpPattern[k]] + 12)
                val s0 = barStart + (k * beat / 2 * RATE).toInt()
                val len = (beat * 1.5 * RATE).toInt()
                for (i in 0 until len) { if (s0 + i >= total) break
                    val tt = i.toDouble() / RATE
                    buf[s0 + i] += 0.09 * exp(-tt * 5) * (sin(2 * PI * f * tt) + 0.2 * sin(6 * PI * f * tt)) }
            }
            // Soft hats on upbeats for livelier tracks.
            if (tr.bpm >= 80) for (k in 0 until 4) {
                val s0 = barStart + ((k + 0.5) * beat * RATE).toInt()
                for (i in 0 until 1200) { if (s0 + i >= total) break
                    buf[s0 + i] += 0.025 * exp(-i / 180.0) * (rnd.nextDouble() * 2 - 1) }
            }
        }
        // Gentle low-pass and normalise.
        var y = 0.0; var peak = 0.0
        for (i in buf.indices) { y += 0.35 * (buf[i] - y); buf[i] = y; if (kotlin.math.abs(y) > peak) peak = kotlin.math.abs(y) }
        val gain = if (peak > 0) 0.75 / peak else 1.0
        return ShortArray(total) { (buf[it] * gain * 32767).toInt().coerceIn(-32767, 32767).toShort() }
    }

    /** Soft rain under the music: filtered noise that swells a little, and now and then a drip. It loops with the track. */
    private fun withRain(music: ShortArray): ShortArray {
        val rnd = Random(97)
        val n = music.size
        val out = ShortArray(n)
        var lp = 0.0; var lp2 = 0.0
        val drips = DoubleArray(n)
        repeat(n / (RATE / 3)) {
            val s0 = rnd.nextInt(n); val f = 1400.0 + rnd.nextDouble() * 1600.0
            for (i in 0 until 900) { if (s0 + i >= n) break
                drips[s0 + i] += 0.05 * exp(-i / 140.0) * sin(2 * PI * f * i / RATE * (1 - i / 2500.0)) }
        }
        for (i in 0 until n) {
            val white = rnd.nextDouble() * 2 - 1
            lp += 0.25 * (white - lp); lp2 += 0.08 * (lp - lp2)
            val swell = 0.8 + 0.2 * sin(2 * PI * i / n * 3)        // whole cycles, so the loop is seamless
            val rain = (lp - lp2) * 0.55 * swell + drips[i]
            out[i] = (music[i] * 0.85 + rain * 32767 * 0.5).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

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
