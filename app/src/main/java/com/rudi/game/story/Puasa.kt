package com.rudi.game.story

/**
 * Fasting on a Ramadan day, by choice: "Niat puasa hari ini" before 08.00 (HomeLife "puasa"). From subuh to magrib
 * eating or drinking breaks it; held to magrib it gives a little calm. Players who don't fast play as usual.
 */
object Puasa {
    /** Fasting today, not yet broken, not yet magrib. */
    const val FLAG = "puasa_hari_ini"
    /** Held to magrib today. */
    const val DONE = "puasa_tuntas"
    /** Broken by eating or drinking in the day. */
    const val BROKEN = "puasa_batal"
    /** Ate or drank in the fasting hours today (so a fast can't be started after breakfast). */
    const val ATE = "makan_siang_ramadan"
    /** Days held to magrib, over the whole game. */
    const val COUNT = "puasa_hari"

    /** The day's times, the same as the sahur and buka puasa windows in HomeLife. */
    const val IMSAK = 4 * 60 + 35
    const val SUBUH = 4 * 60 + 45
    const val MAGRIB = 17 * 60 + 45
    /** Calm for a fast held to magrib. */
    const val CALM = 5

    fun schedule(day: Int): String? = if (Tanggal.ramadan(day)) "Imsak ${World.clockText(IMSAK)} · Subuh ${World.clockText(SUBUH)} · Magrib ${World.clockText(MAGRIB)}" else null

    fun fastingHours(w: World) = w.minutes in SUBUH until MAGRIB
    fun fasting(w: World) = w.has(FLAG) && fastingHours(w)

    /** Whether something with these food and drink gains would break today's fast right now. */
    fun breaks(w: World, makan: Int, minum: Int) = fasting(w) && (makan > 0 || minum > 0)
    fun breaks(w: World, effects: List<Effect>) = breaks(w,
        effects.filterIsInstance<Effect.Need>().filter { it.name == Needs.MAKAN }.sumOf { it.add },
        effects.filterIsInstance<Effect.Need>().filter { it.name == Needs.MINUM }.sumOf { it.add })
    fun breaks(w: World, item: Item) = breaks(w, item.needs[Needs.MAKAN] ?: 0, item.needs[Needs.MINUM] ?: 0)
    const val NOTE = " · membatalkan puasa"

    /** Needs.add calls this for food and drink: in the fasting hours of Ramadan it counts as eating. */
    fun ate(w: World) {
        if (!Tanggal.ramadan(w.day) || !fastingHours(w)) return
        w.flags += ATE
        if (w.flags.remove(FLAG)) w.flags += BROKEN
    }

    /** A new day: yesterday's fast is over. */
    fun morning(w: World) { w.flags -= FLAG; w.flags -= DONE; w.flags -= BROKEN; w.flags -= ATE }

    /** After anything changes: magrib ends a held fast. */
    fun check(e: Engine) {
        val w = e.w
        if (FLAG !in w.flags || w.minutes < MAGRIB) return
        w.flags -= FLAG; w.flags += DONE
        Needs.add(w, Needs.WARAS, CALM)
        w.vars[COUNT] = w.v(COUNT) + 1
        e.notify("rumah", "Puasa hari ini tuntas", "Azan magrib terdengar dari Masjid Al-Hikmah. Waras +$CALM. Selamat berbuka.")
    }

    /** The hunger warning on a fasting day. */
    fun hungerLine(w: World): String? = if (fasting(w)) "Perutmu keroncongan. Tahan sampai magrib, ${World.clockText(MAGRIB)}." else null
    fun thirstLine(w: World): String? = if (fasting(w)) "Kamu haus. Tahan sampai magrib, ${World.clockText(MAGRIB)}." else null
}
