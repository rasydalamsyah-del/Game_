package com.rudi.game.art

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory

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
}
