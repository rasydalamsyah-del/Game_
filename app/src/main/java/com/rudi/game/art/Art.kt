package com.rudi.game.art

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import android.view.View
import java.util.concurrent.Executors

/**
 * Optional artwork bundled in assets/art/. When a file exists it replaces the
 * drawn placeholder; when it doesn't, the game draws its own shapes.
 *
 * Names: portrait_<contact id> (scene bust), avatar_<contact id> (chat picture),
 * cg_<0..13>, wall_<senja|fajar|neon|kertas>, place_<place id>_<slot> or place_<place id> (one picture for every
 * time of day, tinted by [placeTint]).
 * Each may be .png, .webp or .jpg; callers ask with .png and the first that exists is used.
 */
object Art {
    private val cache = HashMap<String, Bitmap?>()
    private var names: Set<String>? = null

    fun has(c: Context, name: String): Boolean {
        val n = names ?: (c.assets.list("art")?.toSet() ?: emptySet()).also { names = it }
        return name in n
    }

    fun bitmap(c: Context, name: String): Bitmap? {
        val base = name.substringBeforeLast('.')
        val file = listOf("$base.png", "$base.webp", "$base.jpg").firstOrNull { has(c, it) } ?: return null
        return cache.getOrPut(file) {
            runCatching { c.assets.open("art/$file").use { BitmapFactory.decodeStream(it) } }.getOrNull()
        }
    }

    /**
     * The painting for [place] at [slot] ("pagi", "siang", "sore", "malam"): one made for that time of day,
     * else one for the whole day. The flag says whether it is the whole-day one, to be tinted with [placeTint].
     */
    fun place(c: Context, place: String, slot: String): Pair<Bitmap, Boolean>? {
        bitmap(c, "place_${place}_$slot.png")?.let { return it to false }
        return bitmap(c, "place_$place.png")?.let { it to true }
    }

    /** A wash over a whole-day painting: darker at night, a touch lighter in the morning and at noon, none at dusk. */
    fun placeTint(slot: String): Int = when (slot) {
        "malam" -> 0x66080A20
        "pagi" -> 0x22FFF6E0
        "siang" -> 0x1AFFFFFF
        else -> 0
    }

    // ------------------------------------------------------------ daylight

    private val dayCache = HashMap<Bitmap, Bitmap>()
    private val dayPending = HashSet<Bitmap>()
    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    /**
     * A daytime look for a painting made at dusk: purple and pink sky turns daylight blue and a strong
     * orange glow fades, mostly in the upper part of the picture (sky and windows), so the ground,
     * flowers and lamps keep their colours. Worked out once in the background; until it is ready this
     * returns null and [view] is redrawn when it is.
     */
    fun daylight(src: Bitmap, view: View): Bitmap? {
        dayCache[src]?.let { return it }
        if (dayPending.add(src)) worker.execute {
            val out = runCatching { gradeDay(src) }.getOrNull()
            main.post { dayPending.remove(src); if (out != null) { dayCache[src] = out; view.invalidate() } }
        } else main.postDelayed({ view.invalidate() }, 200)
        return null
    }

    private fun smooth(x: Float): Float { val t = x.coerceIn(0f, 1f); return t * t * (3 - 2 * t) }
    private fun hueDist(a: Float, b: Float): Float = Math.abs(((a - b + 540f) % 360f) - 180f)

    internal fun gradeDay(src: Bitmap): Bitmap {
        val w = src.width; val h = src.height
        val px = IntArray(w * h)
        src.getPixels(px, 0, w, 0, 0, w, h)
        for (y in 0 until h) {
            val wy = ((0.78f - y.toFloat() / h) / 0.25f).coerceIn(0f, 1f)
            for (x in 0 until w) {
                val i = y * w + x
                val c = px[i]
                val r = (c shr 16 and 0xFF) / 255f; val g = (c shr 8 and 0xFF) / 255f; val b = (c and 0xFF) / 255f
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
                // HSV back to RGB.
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
                // A little less colour overall: plain daylight.
                val lum = 0.2126f * rr + 0.7152f * gg + 0.0722f * bb
                rr = lum + (rr - lum) * 0.85f; gg = lum + (gg - lum) * 0.85f; bb = lum + (bb - lum) * 0.85f
                px[i] = (0xFF shl 24) or ((rr * 255f).toInt().coerceIn(0, 255) shl 16) or ((gg * 255f).toInt().coerceIn(0, 255) shl 8) or (bb * 255f).toInt().coerceIn(0, 255)
            }
        }
        return Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888)
    }

    /** Places seen from inside: rain shows as drops on the window glass, not falling over the tables. */
    val indoor = setOf("rumah", "kantor", "kafe", "minimarket", "toko_bunga", "mall", "rumah_sakit", "gym")
}
