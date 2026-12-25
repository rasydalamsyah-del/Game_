package com.rudi.game.ui

import kotlin.math.pow

/** WCAG contrast helpers: keep text readable whatever theme or app colour is used. */
object Contrast {
    private fun lin(c: Int): Double { val v = c / 255.0; return if (v <= 0.03928) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4) }
    fun luminance(color: Int): Double =
        0.2126 * lin((color shr 16) and 255) + 0.7152 * lin((color shr 8) and 255) + 0.0722 * lin(color and 255)

    fun ratio(a: Int, b: Int): Double {
        val la = luminance(a); val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    /** Darken (on light backgrounds) or lighten (on dark ones) [fg] until it reaches [min] against [bg]. */
    fun ensure(fg: Int, bg: Int, min: Double = 4.5): Int {
        val opaque = fg or 0xFF000000.toInt()
        if (ratio(opaque, bg) >= min) return opaque
        val target = if (luminance(bg) > 0.4) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
        var t = 0.05f
        while (t <= 1f) {
            val c = blend(opaque, target, t)
            if (ratio(c, bg) >= min) return c
            t += 0.05f
        }
        return target
    }

    private fun blend(a: Int, b: Int, t: Float): Int {
        fun ch(shift: Int): Int { val x = (a ushr shift) and 0xFF; val y = (b ushr shift) and 0xFF; return (x + (y - x) * t).toInt().coerceIn(0, 255) }
        return (ch(24) shl 24) or (ch(16) shl 16) or (ch(8) shl 8) or ch(0)
    }
}
