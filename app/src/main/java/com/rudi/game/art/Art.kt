package com.rudi.game.art

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory

/**
 * Optional artwork bundled in assets/art/. When a file exists it replaces the
 * drawn placeholder; when it doesn't, the game draws its own shapes.
 *
 * Names: portrait_<contact id>.png (e.g. portrait_aira.png), cg_<0..11>.png,
 * wall_<senja|fajar|neon|kertas>.png, place_<place id>.png.
 */
object Art {
    private val cache = HashMap<String, Bitmap?>()
    private var names: Set<String>? = null

    fun has(c: Context, name: String): Boolean {
        val n = names ?: (c.assets.list("art")?.toSet() ?: emptySet()).also { names = it }
        return name in n
    }

    fun bitmap(c: Context, name: String): Bitmap? {
        if (!has(c, name)) return null
        return cache.getOrPut(name) {
            runCatching { c.assets.open("art/$name").use { BitmapFactory.decodeStream(it) } }.getOrNull()
        }
    }
}
