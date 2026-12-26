package com.rudi.game.story

/**
 * Life after the festival (docs/CERITA-LANJUTAN.md). The first two weeks are Bab 1 and end at the
 * full moon as they always did; from the ending screen the player can go on living, and the days
 * simply continue, chapter after chapter, with no fixed end.
 *
 * Going on keeps which ending Bab 1 had (flag "bab1_akhir_<id>") and clears [World.ending], so the
 * phone, the map and every app work again. Old saves that ended keep their ending until the player
 * chooses to go on.
 */
object Life {
    const val DONE = "bab1_selesai"
    private const val ENDED = "bab1_akhir_"

    fun bab1Done(w: World): Boolean = w.has(DONE)
    fun bab1Ending(w: World): String? = w.flags.firstOrNull { it.startsWith(ENDED) }?.removePrefix(ENDED)

    /** From the ending screen: Bab 1 is kept, and the next morning (day 15) begins. */
    fun goOn(e: Engine) {
        val w = e.w
        val end = w.ending ?: return
        w.flags += DONE
        w.flags += ENDED + end
        w.ending = null
        if (w.day < World.LAST_DAY) w.day = World.LAST_DAY
        e.sleep()
    }

    class Chapter(val number: Int, val title: String, val from: Int)

    val chapters = listOf(
        Chapter(1, "Dua minggu pertama", 1),
        Chapter(2, "Setelah festival", 15),
        Chapter(3, "Kelas mulai ramai", 22),
        Chapter(4, "UTS", 43),
        Chapter(5, "Dies Natalis", 57),
        Chapter(6, "Ujian di rumah", 71),
        Chapter(7, "UAS dan akhir semester", 92),
        Chapter(8, "Libur semester", 113),
        Chapter(9, "Semester dua", 141),
        Chapter(10, "Malam keakraban", 155),
        Chapter(11, "UTS kedua", 183),
        Chapter(12, "Mesin perahu", 197),
        Chapter(13, "UAS kedua", 232),
        Chapter(14, "Setahun di Kota Senja", 253),
        Chapter(15, "Adik tingkat", 281),
        Chapter(16, "Proyek Pak Seno", 295),
        Chapter(17, "UTS ketiga", 323),
        Chapter(18, "Penelitian di desa", 337),
        Chapter(19, "UAS ketiga", 372),
        Chapter(20, "Buah pertama", 393),
        Chapter(21, "Pemilihan himpunan", 421),
        Chapter(22, "Lomba karya tulis", 435),
        Chapter(23, "UTS keempat", 463),
        Chapter(24, "Nadia ke kota", 477),
        Chapter(25, "UAS keempat", 512),
        Chapter(26, "Dua tahun", 533),
        Chapter(27, "Semester lima", 561),
        Chapter(28, "Rencana KKN", 589),
        Chapter(29, "Sebelum berangkat", 617),
        Chapter(30, "KKN", 673),
        Chapter(31, "Semester enam", 701),
        Chapter(32, "Pameran", 745),
        Chapter(33, "Tiga tahun", 791),
        Chapter(34, "Semester tujuh", 841),
        Chapter(35, "Proposal", 869),
        Chapter(36, "Akhir semester tujuh", 916),
        Chapter(37, "Penelitian", 953),
        Chapter(38, "Semester delapan", 981),
        Chapter(39, "Sidang", 1036),
        Chapter(40, "Wisuda", 1091),
    )
    /** The chapters written out: four years of university, from the first train to graduation. */
    const val WRITTEN_DAYS = 1120
    /** How far daily life is kept up after the written story: birthdays, holidays and Ramadan, eight story years in all. */
    const val LIVED_DAYS = 2240
    /** Set on the evening of the last written day; the "story so far" card follows (StoryEnd). */
    const val WRITTEN_END_FLAG = "tahun4_selesai"
    /** One semester and its holiday: from here on the pattern repeats, semester after semester. */
    const val SEMESTER_DAYS = 140

    fun chapter(day: Int): Chapter {
        if (day > WRITTEN_DAYS) {
            // Past the written story: honest about it, not a chapter that never comes.
            return Chapter(chapters.last().number + 1, "Bersambung · Setelah wisuda", WRITTEN_DAYS + 1)
        }
        return chapters.last { day >= it.from }
    }

    /** "Hari 5 dari 14" during Bab 1, "Hari 23 · Bab 3" after it. */
    fun dayLabel(w: World): String = if (!bab1Done(w)) "Hari ${w.day} dari ${World.LAST_DAY}" else if (w.day > WRITTEN_DAYS) "Bersambung · ${Tanggal.stage(w)}" else "Bab ${chapter(w.day).number} · ${Tanggal.stage(w)}"

    /** How far ahead the calendar and plans look: the festival in Bab 1, two weeks after it. */
    fun horizon(w: World): Int = if (!bab1Done(w)) World.LAST_DAY else w.day + 13

    /** Dates from one new moon to the next. The moon goes by the calendar (Tanggal), not by game days. */
    const val LUNATION = 29.53
    /** Calendar index (Tanggal.calendarIndex) of the festival's full moon, day 14. */
    private val FULL_AT get() = Tanggal.calendarIndex(World.LAST_DAY)
    /** Where the moon is in its cycle on [day]: 0 new, 0.5 full (the festival, day 14), back to 1. */
    fun moonPhase(day: Int): Double = ((Tanggal.calendarIndex(day) - FULL_AT) / LUNATION + 0.5).mod(1.0)
    /**
     * Whether a full moon falls on [day]'s dates: the night of the festival, then once a lunar month
     * (a day of a break, which spans two or three dates, can hold it too).
     */
    fun fullOn(day: Int): Boolean {
        if (day < 1) return false
        val from = Tanggal.calendarIndex(day) - 0.5
        val to = Tanggal.calendarIndex(day + 1) - 0.5
        val k = kotlin.math.ceil((from - FULL_AT) / LUNATION)
        return FULL_AT + k * LUNATION < to
    }
    /** Days from [day] to the next full moon (0 on the night itself), or null past [WRITTEN_DAYS]. */
    fun daysToFull(day: Int): Int? = (0..40).firstOrNull { fullOn(day + it) }?.takeIf { day + it <= WRITTEN_DAYS + 30 }

    /** The calendar index (fraction) of the [k]th new moon after the story's start. */
    fun newMoon(k: Int): Double = FULL_AT - LUNATION / 2 + LUNATION * k
    /** The new moon that begins the first Ramadan: April of the first year (then about eleven dates earlier each year). */
    const val FIRST_RAMADAN_MOON = 8
    /** The first game day whose dates begin after calendar index [index]: the day after a new moon. */
    fun dayAfterDate(index: Double): Int {
        var d = 1
        while (Tanggal.calendarIndex(d) <= index) d++
        return d
    }

    /** The moon's lit part, 0.12 (a thin crescent) to 1 (full), on a true lunar month: full on the festival night. */
    fun moon(day: Int): Float {
        val lit = (1 - kotlin.math.cos(2 * Math.PI * moonPhase(day))) / 2
        return (0.12 + 0.88 * lit).toFloat().coerceIn(0.12f, 1f)
    }
    /** After full moon the light shrinks from the other side. */
    fun moonWaning(day: Int): Boolean = moonPhase(day) > 0.5
}
