package com.rudi.game.audio

import com.rudi.game.story.Content
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/** The game's music, made from numbers: no files, no Android, so every song can be checked in a plain test. */
object Synth {
    const val RATE = 22050

    fun note(semitone: Int): Double = 220.0 * Math.pow(2.0, semitone / 12.0)

    /** Render a gentle looping piece: pad chords, plucked arpeggio, soft bass, light hats on faster tracks. */
    fun render(id: String): ShortArray {
        if (id.endsWith(Content.RAIN_LAYER)) return withRain(render(id.removeSuffix(Content.RAIN_LAYER)))
        val tr = Content.tracks.firstOrNull { it.id == id } ?: Content.tracks.first()
        val rnd = Random(tr.seed)
        val progressions = listOf(intArrayOf(0, 7, 9, 5), intArrayOf(0, 9, 5, 7), intArrayOf(9, 5, 0, 7), intArrayOf(0, 5, 9, 7))
        val prog = progressions[rnd.nextInt(progressions.size)]
        val key = rnd.nextInt(-3, 3)
        val beat = 60.0 / tr.bpm
        // Three parts, A B A', eight bars each: the bridge moves to other chords and a higher bass, the return
        // plays its arpeggio the other way round, so one pass lasts 74 to 99 seconds instead of 18 to 33.
        // Quicker songs get a fourth part (the bridge again), so none loops in under about 72 seconds.
        val bars = maxOf(24, Math.ceil(72.0 * tr.bpm / 60 / 4 / 8).toInt() * 8)
        val total = (bars * 4 * beat * RATE).toInt()
        val buf = DoubleArray(total)
        val arpA = intArrayOf(0, 2, 1, 2, 0, 2, 1, 3).let { if (rnd.nextBoolean()) it.reversedArray() else it }
        val arpB = intArrayOf(0, 1, 2, 3, 2, 1, 2, 0)
        val arpC = arpA.reversedArray()
        val bridge = progressions.first { !it.contentEquals(prog) }
        for (bar in 0 until bars) {
            val part = bar / 8
            val arpPattern = when (part) { 0 -> arpA; 2 -> arpC; else -> arpB }
            val root = (if (part % 2 == 1) bridge else prog)[bar % 4] + key
            val bassUp = if (part % 2 == 1) 12 else 0
            val minor = root.mod(12) in setOf(9, 2, 4)
            val chord = intArrayOf(root, root + if (minor) 3 else 4, root + 7, root + 12)
            val barStart = (bar * 4 * beat * RATE).toInt()
            val barLen = (4 * beat * RATE).toInt()
            // Pad.
            for (n in 0..2) {
                val f = note(chord[n] - 12)
                for (i in 0 until barLen) { if (barStart + i >= total) break
                    val tt = i.toDouble() / RATE
                    val env = minOf(1.0, tt / 0.6) * minOf(1.0, (barLen - i).toDouble() / RATE / 0.3)
                    buf[barStart + i] += 0.06 * env * (sin(2 * PI * f * tt) + 0.3 * sin(4 * PI * f * tt))
                }
            }
            // Bass.
            for (b in intArrayOf(0, 2)) {
                val f = note(root - 24 + bassUp)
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
    fun withRain(music: ShortArray): ShortArray {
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

}
