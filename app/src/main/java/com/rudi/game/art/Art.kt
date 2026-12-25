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
    /**
     * Pictures in use, by file, kept to an eighth of the app's memory (a 1200 x 800 photo is about 3.7 MB):
     * the least recently used go first, and all go when Android asks for memory back ([trim]).
     */
    private val cache = object : android.util.LruCache<String, Bitmap>((Runtime.getRuntime().maxMemory() / 8).toInt().coerceAtLeast(8 shl 20)) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount
    }
    /** Files that would not open, so they are not tried again. */
    private val broken = HashSet<String>()
    private var names: Set<String>? = null

    fun has(c: Context, name: String): Boolean {
        val n = names ?: (c.assets.list("art")?.toSet() ?: emptySet()).also { names = it }
        return name in n
    }

    fun bitmap(c: Context, name: String): Bitmap? {
        val base = name.substringBeforeLast('.')
        val file = listOf("$base.png", "$base.webp", "$base.jpg").firstOrNull { has(c, it) } ?: return null
        cache.get(file)?.let { return it }
        if (file in broken) return null
        val b = runCatching { c.assets.open("art/$file").use { BitmapFactory.decodeStream(it) } }.getOrNull()
        if (b == null) broken += file else cache.put(file, b)
        return b
    }

    /**
     * [name] at about [maxWidth] pixels or wider, decoded smaller (a power of two) when the file is much
     * bigger: a Galeri tile gets a 300 px picture, not the 1200 px photo. Falls back to [bitmap].
     */
    fun bitmap(c: Context, name: String, maxWidth: Int): Bitmap? {
        if (maxWidth <= 0) return bitmap(c, name)
        val base = name.substringBeforeLast('.')
        val file = listOf("$base.png", "$base.webp", "$base.jpg").firstOrNull { has(c, it) } ?: return null
        val full = widths.getOrPut(file) {
            runCatching { c.assets.open("art/$file").use { BitmapFactory.Options().apply { inJustDecodeBounds = true }.also { o -> BitmapFactory.decodeStream(it, null, o) }.outWidth } }.getOrDefault(0)
        }
        var sample = 1
        while (full / (sample * 2) >= maxWidth) sample *= 2
        if (sample == 1) return bitmap(c, name)
        val key = "$file@$sample"
        cache.get(key)?.let { return it }
        val b = runCatching { c.assets.open("art/$file").use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) } }.getOrNull()
            ?: return bitmap(c, name)
        cache.put(key, b)
        return b
    }
    private val widths = HashMap<String, Int>()

    /** Android asks for memory back (the game went to the background, or the phone is short): let go of pictures. */
    fun trim(level: Int) {
        if (level >= android.content.ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            cache.evictAll()
            bigCache.evictAll(); smallCache.evictAll()
        } else if (level >= android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
            cache.trimToSize(cache.maxSize() / 2); bigCache.trimToSize(bigCache.maxSize() / 2); smallCache.trimToSize(smallCache.maxSize() / 2)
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

    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    /** A finished look of [src]: "day", or a part of the day's painted table; [width] 0 = full size. */
    private data class Key(val src: Bitmap, val look: String, val width: Int)

    /**
     * Finished looks, kept by size, not by count (a full painting is several megabytes): full-size ones
     * within a sixteenth of the app's memory (at least two), thumbnails within another sixteenth.
     */
    private val budget = (Runtime.getRuntime().maxMemory() / 16).toInt().coerceAtLeast(6 shl 20)
    private val bigCache = object : android.util.LruCache<Key, Bitmap>(budget) { override fun sizeOf(key: Key, value: Bitmap) = value.byteCount }
    private val smallCache = object : android.util.LruCache<Key, Bitmap>(budget) { override fun sizeOf(key: Key, value: Bitmap) = value.byteCount }
    private val pending = HashSet<Key>()

    /** The width to work at for [view]: its own (rounded up to 120 px) when it is much smaller than [src]. */
    private fun widthFor(src: Bitmap, view: View): Int {
        val w = view.width
        if (w <= 0 || w >= src.width * 0.6f) return 0
        return ((w + 119) / 120 * 120).coerceAtMost(src.width)
    }

    /** The finished look from the cache, or null while it is made in the background ([view] redrawn then). */
    private fun finished(src: Bitmap, look: String, view: View, make: (IntArray, Int, Int) -> Unit): Bitmap? {
        val key = Key(src, look, widthFor(src, view))
        val cache = if (key.width == 0) bigCache else smallCache
        cache.get(key)?.let { return it }
        if (pending.add(key)) worker.execute {
            val out = runCatching {
                val from = if (key.width == 0) src else Bitmap.createScaledBitmap(src, key.width, (src.height.toLong() * key.width / src.width).toInt().coerceAtLeast(1), true)
                val w = from.width; val h = from.height
                val px = IntArray(w * h); from.getPixels(px, 0, w, 0, 0, w, h)
                if (from !== src) from.recycle()
                make(px, w, h)
                Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888)
            }.getOrNull()
            main.post { pending.remove(key); if (out != null) { cache.put(key, out); view.invalidate() } }
        } else main.postDelayed({ view.invalidate() }, 120)
        return null
    }

    /**
     * A daytime look for a painting made at dusk: purple and pink sky turns daylight blue and a strong
     * orange glow fades, mostly in the upper part of the picture (sky and windows), so the ground,
     * flowers and lamps keep their colours. Worked out once in the background (at the view's size for a
     * thumbnail); until it is ready this returns null and [view] is redrawn when it is.
     */
    fun daylight(src: Bitmap, view: View): Bitmap? = finished(src, "day", view) { px, w, h -> DayGrade.apply(px, w, h) }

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

    /** The strip image of [slot]'s painted table, for drawing it on the GPU (Android 13 and later). */
    fun tableStrip(c: android.content.Context, slot: String): Bitmap? = strips.getOrPut(slot) {
        runCatching { c.assets.open("art/grade_$slot.png").use { BitmapFactory.decodeStream(it) } }.getOrNull()
    }
    private val strips = HashMap<String, Bitmap?>()

    /**
     * A whole-day painting in the light of [slot] through its painted table (after the daylight grade in the
     * morning and at noon), on the CPU for phones before Android 13. Worked out in the background; null until
     * ready (and [view] redrawn then), or when that part of the day has no table.
     */
    fun painted(src: Bitmap, slot: String, view: View): Bitmap? {
        val table = table(view.context, slot) ?: return null
        return finished(src, "table_$slot", view) { px, w, h ->
            if (slot == "pagi" || slot == "siang") DayGrade.apply(px, w, h)
            table.apply(px)
        }
    }

    /** Build the daylight table early (in the background), so the first daytime scene is quick. */
    fun warm() { worker.execute { DayGrade.apply(IntArray(1), 1, 1) } }

    /** Places seen from inside: rain shows as drops on the window glass, not falling over the tables. */
    val indoor = setOf("rumah", "kantor", "kafe", "minimarket", "toko_bunga", "mall", "rumah_sakit", "gym")
}
