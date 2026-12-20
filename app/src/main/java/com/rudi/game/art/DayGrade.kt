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

    /**
     * The graded colour of r, g, b (0..1) at weight [wy], as 0..255 ints. Purple and pink fade toward
     * pale colours with a little daylight blue, and an orange glow fades to a soft warm white. Every
     * step changes smoothly with the colour (no hue turned), so clouds keep clean edges.
     */
    fun grade(r: Float, g: Float, b: Float, wy: Float): IntArray {
        val mx = maxOf(r, g, b); val mn = minOf(r, g, b); val d = mx - mn
        val hue = when {
            d < 1e-5f -> 0f
            mx == r -> (((g - b) / d) % 6f + 6f) % 6f * 60f
            mx == g -> ((b - r) / d + 2f) * 60f
            else -> ((r - g) / d + 4f) * 60f
        }
        val sat = if (mx > 0f) d / mx else 0f
        var rr = r; var gg = g; var bb = b
        if (wy > 0f) {
            val colour = smooth(sat / 0.2f)
            val purple = smooth((80f - hueDist(hue, 295f)) / 45f) * colour
            val glow = smooth((50f - hueDist(hue, 25f)) / 30f) * smooth((sat - 0.25f) / 0.3f) * smooth((mx - 0.45f) / 0.3f)
            // Less colour where the dusk shows: purple and pink sky, orange glow.
            val fade = wy * (0.75f * purple + 0.7f * glow).coerceAtMost(0.8f)
            val lum = 0.2126f * rr + 0.7152f * gg + 0.0722f * bb
            rr = rr + (lum - rr) * fade; gg = gg + (lum - gg) * fade; bb = bb + (lum - bb) * fade
            // Lighter, and a touch of daylight blue in the sky.
            val lift = wy * (0.05f + 0.12f * purple + 0.10f * glow)
            rr += (1f - rr) * lift; gg += (1f - gg) * lift; bb += (1f - bb) * lift
            // The sky takes the colour of a day sky of the same brightness: deep blue where it was
            // dark, pale blue where it was light. This depends on brightness alone, so it is smooth.
            val l2 = 0.2126f * rr + 0.7152f * gg + 0.0722f * bb
            val t = smooth((l2 - 0.25f) / 0.7f)
            val sr = 0.36f + (0.86f - 0.36f) * t; val sg = 0.56f + (0.92f - 0.56f) * t; val sb = 0.86f + (0.99f - 0.86f) * t
            val blue = wy * 0.6f * purple
            rr += (sr - rr) * blue; gg += (sg - gg) * blue; bb += (sb - bb) * blue
        }
        // Daylight white balance: the purple cast of dusk out (a little more green, less red and blue),
        // a little less colour overall and a brighter middle.
        rr *= 0.97f; gg *= 1.06f; bb *= 0.97f
        val lum = 0.2126f * rr + 0.7152f * gg + 0.0722f * bb
        rr = lum + (rr - lum) * 0.9f; gg = lum + (gg - lum) * 0.9f; bb = lum + (bb - lum) * 0.9f
        rr = Math.pow(rr.coerceIn(0f, 1f).toDouble(), 0.85).toFloat(); gg = Math.pow(gg.coerceIn(0f, 1f).toDouble(), 0.85).toFloat(); bb = Math.pow(bb.coerceIn(0f, 1f).toDouble(), 0.85).toFloat()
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

    /**
     * Grade [px] (ARGB, [w] by [h]) in place. The change is blended from the 8 nearest grid colours
     * and the 2 nearest heights, so smooth skies stay smooth (no contour lines).
     */
    fun apply(px: IntArray, w: Int, h: Int) {
        val t = lut
        val step = 255f / (Q - 1)
        val cells = Q * Q * Q
        for (y in 0 until h) {
            val lvf = weight(y, h) * (LEVELS - 1)
            val l0 = lvf.toInt().coerceAtMost(LEVELS - 2); val lf = lvf - l0
            for (x in 0 until w) {
                val i = y * w + x
                val c = px[i]
                val r = c shr 16 and 0xFF; val g = c shr 8 and 0xFF; val b = c and 0xFF
                val rf = r / step; val gf = g / step; val bf = b / step
                val r0 = rf.toInt().coerceAtMost(Q - 2); val g0 = gf.toInt().coerceAtMost(Q - 2); val b0 = bf.toInt().coerceAtMost(Q - 2)
                val fr = rf - r0; val fg = gf - g0; val fb = bf - b0
                var dr = 0f; var dg = 0f; var db = 0f
                for (lv in 0..1) {
                    val wl = if (lv == 0) 1f - lf else lf
                    if (wl <= 0f) continue
                    val base = (l0 + lv) * cells
                    for (cr in 0..1) for (cg in 0..1) for (cb in 0..1) {
                        val wgt = wl * (if (cr == 0) 1f - fr else fr) * (if (cg == 0) 1f - fg else fg) * (if (cb == 0) 1f - fb else fb)
                        if (wgt <= 0f) continue
                        val k = t[base + ((r0 + cr) * Q + (g0 + cg)) * Q + (b0 + cb)]
                        dr += wgt * ((k shr 20 and 0x3FF) - 256); dg += wgt * ((k shr 10 and 0x3FF) - 256); db += wgt * ((k and 0x3FF) - 256)
                    }
                }
                val nr = (r + Math.round(dr)).coerceIn(0, 255)
                val ng = (g + Math.round(dg)).coerceIn(0, 255)
                val nb = (b + Math.round(db)).coerceIn(0, 255)
                px[i] = (c and -0x1000000) or (nr shl 16) or (ng shl 8) or nb
            }
        }
    }
}
