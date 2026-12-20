package com.rudi.game.story

/**
 * The player's need bars, each 0..100: health, food, drink, energy and sanity.
 * Shared rules live here; time, travel, food and fun change them.
 */
object Needs {
    const val SEHAT = "kesehatan"
    const val MAKAN = "makan"
    const val MINUM = "minum"
    const val ENERGI = "energi"
    const val WARAS = "kewarasan"
    val ALL = listOf(SEHAT, MAKAN, MINUM, ENERGI, WARAS)
    val LABEL = mapOf(SEHAT to "Kesehatan", MAKAN to "Makan", MINUM to "Minum", ENERGI to "Energi", WARAS to "Kewarasan")
    val START = mapOf(SEHAT to 90, MAKAN to 70, MINUM to 70, ENERGI to 80, WARAS to 75)

    fun get(w: World, name: String): Int = w.needs[name] ?: START[name] ?: 50
    fun set(w: World, name: String, v: Int) { w.needs[name] = v.coerceIn(0, 100) }
    fun add(w: World, name: String, d: Int) = set(w, name, get(w, name) + d)
    fun init(w: World) { for (n in ALL) if (n !in w.needs) w.needs[n] = START[n]!! }
}
