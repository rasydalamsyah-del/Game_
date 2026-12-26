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
        if (!fastingHours(w)) return
        if (!Tanggal.ramadan(w.day) && w.v(MAKE_UP) <= 0 && FLAG !in w.flags) return
        w.flags += ATE
        if (w.flags.remove(FLAG)) {
            w.flags += BROKEN
            // Too ill to go on: the sick may break the fast and make the day up later. Said kindly, not as a failure.
            // A make-up day broken adds no new debt: the day is still owed.
            if (Needs.get(w, Needs.SEHAT) <= SICK) { w.flags += TOLD_ILL; if (!w.has(GANTI)) w.vars[MAKE_UP] = w.v(MAKE_UP) + 1 } else w.flags += TOLD_BROKEN
        }
    }
    /** Set with [FLAG] on a day of puasa ganti, outside Ramadan. */
    const val GANTI = "puasa_ganti_hari_ini"
    private const val TOLD_ILL = "puasa_berbuka_sakit_kabar"
    /** Fast days broken because of illness, to make up after Ramadan. */
    const val MAKE_UP = "puasa_ganti"
    /** The break is told once, by [check]. */
    private const val TOLD_BROKEN = "puasa_batal_kabar"

    /** For Kalender and the needs card: where today's fast stands, or null outside Ramadan. */
    fun status(w: World): String? = when {
        !Tanggal.ramadan(w.day) -> when {
            fasting(w) -> "Puasa ganti · magrib ${World.clockText(MAGRIB)}"
            w.v(MAKE_UP) > 0 -> "Utang puasa: ${w.v(MAKE_UP)} hari"
            else -> null
        }
        fasting(w) -> "Puasa · magrib ${World.clockText(MAGRIB)}"
        w.has(DONE) -> "Puasa hari ini tuntas"
        w.has(BROKEN) -> "Puasa hari ini batal"
        else -> null
    }

    /** Days held to magrib in the Ramadan that holds [day], out of the days that have gone by. */
    fun tally(w: World): String? {
        val r = Tanggal.ramadans.firstOrNull { w.day in it.start until it.lebaran } ?: return null
        val held = (r.start..w.day).count { w.has("$DAY_DONE$it") }
        return "Puasa tuntas $held dari ${w.day - r.start + 1} hari Ramadan ini"
    }
    private const val DAY_DONE = "puasa_tuntas@"

    /** A new day: yesterday's fast is over. */
    fun morning(w: World) { w.flags -= FLAG; w.flags -= DONE; w.flags -= BROKEN; w.flags -= ATE; w.flags -= TOLD_BROKEN; w.flags -= GANTI }

    /** After anything changes: magrib ends a held fast. */
    fun check(e: Engine) {
        val w = e.w
        if (w.flags.remove(TOLD_ILL)) e.notify("rumah", "Kamu berbuka karena sakit", "Orang sakit boleh berbuka. Hari ini bisa diganti di hari lain setelah kamu sehat. Istirahatlah dulu.")
        if (w.flags.remove(TOLD_BROKEN)) e.notify("rumah", "Puasa hari ini batal", "Kamu makan atau minum sebelum magrib. Besok bisa niat puasa lagi saat sahur.")
        if (FLAG !in w.flags || w.minutes < MAGRIB) return
        w.flags -= FLAG; w.flags += DONE
        if (w.flags.remove(GANTI)) {
            w.vars[MAKE_UP] = (w.v(MAKE_UP) - 1).coerceAtLeast(0)
            Needs.add(w, Needs.WARAS, CALM)
            e.notify("rumah", "Puasa ganti tuntas", "Satu hari utang puasa terbayar. " + if (w.v(MAKE_UP) > 0) "Tinggal ${w.v(MAKE_UP)} hari lagi." else "Utang puasamu lunas.")
            return
        }
        w.flags += "$DAY_DONE${w.day}"
        // For Ibu's word on Idul Fitri (Surel.beats): the days held in this Ramadan.
        Tanggal.ramadans.firstOrNull { w.day in it.start until it.lebaran }?.let { r -> w.vars[Surel.fastVar(r)] = w.v(Surel.fastVar(r)) + 1; w.flags += Surel.fastedFlag(r) }
        Needs.add(w, Needs.WARAS, CALM)
        w.vars[COUNT] = w.v(COUNT) + 1
        e.notify("rumah", "Puasa hari ini tuntas", "Azan magrib terdengar dari Masjid Al-Hikmah. Waras +$CALM. Selamat berbuka.")
    }

    /** The hunger warning on a fasting day. */
    /** Too ill to keep fasting: the sick may break the fast, so the game says so instead of "hold on". */
    fun tooIll(w: World) = fasting(w) && Needs.get(w, Needs.SEHAT) <= SICK
    const val SICK = 10
    fun hungerLine(w: World): String? = if (tooIll(w)) "Kamu lapar dan sedang sakit. Orang sakit boleh berbuka lalu menggantinya di hari lain: makan dan minumlah." else if (fasting(w)) "Perutmu keroncongan. Tahan sampai magrib, ${World.clockText(MAGRIB)}." else null
    fun thirstLine(w: World): String? = if (tooIll(w)) "Kamu haus dan sedang sakit. Orang sakit boleh berbuka: minumlah." else if (fasting(w)) "Kamu haus. Tahan sampai magrib, ${World.clockText(MAGRIB)}." else null
}
