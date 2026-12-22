package com.rudi.game.art

/**
 * A colour table painted in an image editor: a strip of [n] squares, each [n] by [n] pixels, laid side
 * by side (n*n wide, n high). Square b holds blue level b; inside it, x is red and y is green. An
 * untouched strip changes nothing; colour it like a screenshot (curves, warmth, a wash) and the game's
 * paintings take the same look. Plain ARGB pixels, no Android types, so it is tested on the JVM.
 */
class ColorTable(private val n: Int, private val rgb: IntArray) {
    init { require(rgb.size == n * n * n) { "a strip of $n squares of $n by $n" } }

    /** The colour the table gives r, g, b (0..255), blended from the 8 nearest entries. */
    fun map(r: Int, g: Int, b: Int): Int {
        val s = (n - 1) / 255f
        val rf = r * s; val gf = g * s; val bf = b * s
        val r0 = rf.toInt().coerceAtMost(n - 2); val g0 = gf.toInt().coerceAtMost(n - 2); val b0 = bf.toInt().coerceAtMost(n - 2)
        val fr = rf - r0; val fg = gf - g0; val fb = bf - b0
        var or = 0f; var og = 0f; var ob = 0f
        for (cb in 0..1) for (cg in 0..1) for (cr in 0..1) {
            val wgt = (if (cr == 0) 1 - fr else fr) * (if (cg == 0) 1 - fg else fg) * (if (cb == 0) 1 - fb else fb)
            if (wgt <= 0f) continue
            val c = rgb[((b0 + cb) * n + (g0 + cg)) * n + (r0 + cr)]
            or += wgt * (c shr 16 and 0xFF); og += wgt * (c shr 8 and 0xFF); ob += wgt * (c and 0xFF)
        }
        return (Math.round(or).coerceIn(0, 255) shl 16) or (Math.round(og).coerceIn(0, 255) shl 8) or Math.round(ob).coerceIn(0, 255)
    }

    /** Re-colour [px] (ARGB) in place, keeping alpha. */
    fun apply(px: IntArray) {
        for (i in px.indices) { val c = px[i]; px[i] = (c and -0x1000000) or map(c shr 16 and 0xFF, c shr 8 and 0xFF, c and 0xFF) }
    }

    companion object {
        /** Reads a strip's pixels ([w] by [h], ARGB, w == h*h); null when the image is not such a strip. */
        fun fromStrip(px: IntArray, w: Int, h: Int): ColorTable? {
            if (h < 2 || w != h * h || px.size != w * h) return null
            val out = IntArray(h * h * h)
            for (b in 0 until h) for (g in 0 until h) for (r in 0 until h) out[(b * h + g) * h + r] = px[g * w + b * h + r] and 0xFFFFFF
            return ColorTable(h, out)
        }

        /** An untouched strip of [n] squares, as ARGB pixels: the starting point for painting a table. */
        fun identityStrip(n: Int): IntArray = IntArray(n * n * n) { i ->
            val w = n * n; val x = i % w; val g = i / w; val b = x / n; val r = x % n
            val s = 255f / (n - 1)
            -0x1000000 or (Math.round(r * s) shl 16) or (Math.round(g * s) shl 8) or Math.round(b * s)
        }
    }
}
