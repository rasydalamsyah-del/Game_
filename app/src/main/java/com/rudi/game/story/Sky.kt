package com.rudi.game.story

/**
 * The one answer to "what is the sky like at this hour": the day's weather, the part of the day,
 * night or not, rain and the temperature. The Cuaca app, the home screen line, the wallpaper's rain,
 * place pictures in scenes, Jendela and save slots all read it, so every screen agrees.
 */
data class Sky(val day: Int, val minutes: Int, val weather: Weather, private val forcedRain: Boolean = false) {
    val slot: Slot get() = Slot.of(minutes)
    val night: Boolean get() = slot == Slot.MALAM
    /** Rain from the day's weather (or a scene that asks for it). */
    val rain: Boolean get() = forcedRain || slot in Content.rainSlots(weather)
    /** The icon kind: rain while it rains (or a scene asks for it), clouds on a rainy day's dry hours, else the weather. */
    val kind: String get() = kindAt(slot)
    fun kindAt(s: Slot): String = when {
        (forcedRain && s == slot) || s in Content.rainSlots(weather) -> "hujan"
        weather.kind == "hujan" -> "berawan"
        else -> weather.kind
    }
    val temp: Int get() = tempAt(slot)

    /** The temperature at [s]: cool mornings, warm noons, cooler nights. */
    fun tempAt(s: Slot): Int = weather.temp + when (s) { Slot.PAGI -> -3; Slot.SIANG -> 2; Slot.SORE -> 0; Slot.MALAM -> -4 }

    companion object {
        /** The sky the player is under now. */
        fun of(w: World) = Sky(w.day, w.minutes, Content.weatherOn(w.day), w.has("hujan"))
        /** The sky at another time, e.g. when a photo or a post was made. */
        fun at(day: Int, minutes: Int) = Sky(day, minutes, Content.weatherOn(day))
    }
}
