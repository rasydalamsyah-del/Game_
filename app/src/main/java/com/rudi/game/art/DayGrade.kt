package com.rudi.game.art

/**
 * The daytime look for a painting made at dusk, on plain ARGB pixels (no Android types, so it is
 * tested on the JVM). Purple and pink sky turns daylight blue and a strong orange glow fades,
 * mostly in the upper part of the picture (sky and windows), so ground, flowers and lamps keep
 * their colours.
 *
 * Fast: the colour math runs once for a 32-step grid of colours at [LEVELS] heights and is kept
 * in a table; each pixel then takes the change of its nearest grid colour, added to its own
 * colour, so smooth skies keep their fine steps.
 */
object DayGrade {
    const val LEVELS = 9
    private const val Q = 32                     // grid steps per channel
    private val lut: IntArray by lazy { build() } // per level and grid colour: packed change (dr, dg, db)

    private fun smooth(x: Float): Float { val t = x.coerceIn(0f, 1f); return t * t * (3 - 2 * t) }
    private fun hueDist(a: Float, b: Float): Float = Math.abs(((a - b + 540f) % 360f) - 180f)

    /** How strongly row [y] of [h] is graded: full in the upper part, none near the bottom. */
    fun weight(y: Int, h: Int): Float = ((0.78f - y.toFloat() / h) / 0.25f).coerceIn(0f, 1f)

    /** The graded colour of r, g, b (0..1) at weight [wy], as 0..255 ints. */
    fun grade(r: Float, g: Float, b: Float, wy: Float): IntArray {
        val mx = maxOf(r, g, b); val mn = minOf(r, g, b); val d = mx - mn
        var hue = when {
            d < 1e-5f -> 0f
            mx == r -> (((g - b) / d) % 6f + 6f) % 6f * 60f
            mx == g -> ((b - r) / d + 2f) * 60f
            else -> ((r - g) / d + 4f) * 60f
        }
        var sat = if (mx > 0f) d / mx else 0f
        var v = mx
        if (wy > 0f) {
            val purple = smooth((65f - hueDist(hue, 290f)) / 25f) * smooth(sat / 0.15f)
            val dh = ((200f - hue + 540f) % 360f) - 180f
            hue += purple * wy * dh * 0.9f
            sat *= 1f - purple * wy * 0.35f
            val glow = smooth((40f - hueDist(hue, 22f)) / 20f) * smooth((sat - 0.3f) / 0.25f) * smooth((v - 0.5f) / 0.25f)
            sat *= 1f - glow * wy * 0.8f
            v = (v * (1f + 0.10f * wy) + 0.04f + glow * wy * 0.08f).coerceIn(0f, 1f)
        } else v = (v + 0.04f).coerceIn(0f, 1f)
        val cc = v * sat; val hp = ((hue % 360f + 360f) % 360f) / 60f
        val xx = cc * (1f - Math.abs(hp % 2f - 1f)); val m = v - cc
        var rr: Float; var gg: Float; var bb: Float
        when {
            hp < 1f -> { rr = cc; gg = xx; bb = 0f }
            hp < 2f -> { rr = xx; gg = cc; bb = 0f }
            hp < 3f -> { rr = 0f; gg = cc; bb = xx }
            hp < 4f -> { rr = 0f; gg = xx; bb = cc }
            hp < 5f -> { rr = xx; gg = 0f; bb = cc }
            else -> { rr = cc; gg = 0f; bb = xx }
        }
        rr += m; gg += m; bb += m
        val lum = 0.2126f * rr + 0.7152f * gg + 0.0722f * bb
        rr = lum + (rr - lum) * 0.85f; gg = lum + (gg - lum) * 0.85f; bb = lum + (bb - lum) * 0.85f
        return intArrayOf((rr * 255f).toInt().coerceIn(0, 255), (gg * 255f).toInt().coerceIn(0, 255), (bb * 255f).toInt().coerceIn(0, 255))
    }

    private fun center(i: Int) = i * 255 / (Q - 1)

    private fun build(): IntArray {
        val out = IntArray(LEVELS * Q * Q * Q)
        for (lv in 0 until LEVELS) {
            val wy = lv / (LEVELS - 1f)
            for (ri in 0 until Q) for (gi in 0 until Q) for (bi in 0 until Q) {
                val r0 = center(ri); val g0 = center(gi); val b0 = center(bi)
                val o = grade(r0 / 255f, g0 / 255f, b0 / 255f, wy)
                // Store the change, each part shifted by 256 into 10 bits.
                out[((lv * Q + ri) * Q + gi) * Q + bi] = ((o[0] - r0 + 256) shl 20) or ((o[1] - g0 + 256) shl 10) or (o[2] - b0 + 256)
            }
        }
        return out
    }

    /** Grade [px] (ARGB, [w] by [h]) in place. */
    fun apply(px: IntArray, w: Int, h: Int) {
        val t = lut
        for (y in 0 until h) {
            val lv = Math.round(weight(y, h) * (LEVELS - 1))
            val base = lv * Q * Q * Q
            for (x in 0 until w) {
                val i = y * w + x
                val c = px[i]
                val r = c shr 16 and 0xFF; val g = c shr 8 and 0xFF; val b = c and 0xFF
                val k = t[base + ((r * (Q - 1) + 127) / 255 * Q + (g * (Q - 1) + 127) / 255) * Q + (b * (Q - 1) + 127) / 255]
                val nr = (r + (k shr 20 and 0x3FF) - 256).coerceIn(0, 255)
                val ng = (g + (k shr 10 and 0x3FF) - 256).coerceIn(0, 255)
                val nb = (b + (k and 0x3FF) - 256).coerceIn(0, 255)
                px[i] = (c and -0x1000000) or (nr shl 16) or (ng shl 8) or nb
            }
        }
    }
}
