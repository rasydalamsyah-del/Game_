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
     * else (morning and noon) one for the other daylight slot, else one for the whole day. The flag says whether it is the whole-day one, to be tinted with [placeTint].
     */
    fun place(c: Context, place: String, slot: String): Pair<Bitmap, Boolean>? {
        bitmap(c, "place_${place}_$slot.png")?.let { return it to false }
        // One daylight painting serves both morning and noon.
        val twin = when (slot) { "pagi" -> "siang"; "siang" -> "pagi"; else -> null }
        if (twin != null) bitmap(c, "place_${place}_$twin.png")?.let { return it to false }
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

    /** A few graded paintings, the most recently used kept (each is several megabytes). */
    private val dayCache = object : LinkedHashMap<Bitmap, Bitmap>(4, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Bitmap, Bitmap>?) = size > 3
    }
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

    internal fun gradeDay(src: Bitmap): Bitmap {
        val w = src.width; val h = src.height
        val px = IntArray(w * h)
        src.getPixels(px, 0, w, 0, 0, w, h)
        DayGrade.apply(px, w, h)
        return Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888)
    }

    // ------------------------------------------------------------ painted colour tables

    private val tables = HashMap<String, ColorTable?>()

    /** The colour table painted for [slot] (assets art/grade_<slot>.png), or null when there is none. */
    fun table(c: android.content.Context, slot: String): ColorTable? = tables.getOrPut(slot) {
        val bmp = runCatching { c.assets.open("art/grade_$slot.png").use { BitmapFactory.decodeStream(it) } }.getOrNull() ?: return@getOrPut null
        val px = IntArray(bmp.width * bmp.height); bmp.getPixels(px, 0, bmp.width, 0, 0, bmp.width, bmp.height)
        ColorTable.fromStrip(px, bmp.width, bmp.height)
    }

    private val tableCache = object : LinkedHashMap<Pair<Bitmap, String>, Bitmap>(4, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Pair<Bitmap, String>, Bitmap>?) = size > 3
    }
    private val tablePending = HashSet<Pair<Bitmap, String>>()

    /**
     * A whole-day painting in the light of [slot] through its painted table (after the daylight grade in the
     * morning and at noon). Worked out in the background; null until ready (and [view] redrawn then), or when
     * that part of the day has no table.
     */
    fun painted(src: Bitmap, slot: String, view: View): Bitmap? {
        val table = table(view.context, slot) ?: return null
        val key = src to slot
        tableCache[key]?.let { return it }
        if (tablePending.add(key)) worker.execute {
            val out = runCatching {
                val w = src.width; val h = src.height
                val px = IntArray(w * h); src.getPixels(px, 0, w, 0, 0, w, h)
                if (slot == "pagi" || slot == "siang") DayGrade.apply(px, w, h)
                table.apply(px)
                Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888)
            }.getOrNull()
            main.post { tablePending.remove(key); if (out != null) { tableCache[key] = out; view.invalidate() } }
        } else main.postDelayed({ view.invalidate() }, 200)
        return null
    }

    /** Build the daylight table early (in the background), so the first daytime scene is quick. */
    fun warm() { worker.execute { DayGrade.apply(IntArray(1), 1, 1) } }

    /** Places seen from inside: rain shows as drops on the window glass, not falling over the tables. */
    val indoor = setOf("rumah", "kantor", "kafe", "minimarket", "toko_bunga", "mall", "rumah_sakit", "gym")
}
