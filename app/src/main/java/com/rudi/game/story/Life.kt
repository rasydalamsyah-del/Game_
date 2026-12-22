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
    )
    /** One semester and its holiday: from here on the pattern repeats, semester after semester. */
    const val SEMESTER_DAYS = 140

    fun chapter(day: Int): Chapter {
        if (day > SEMESTER_DAYS) {
            val sem = (day - 1) / SEMESTER_DAYS + 1
            return Chapter(8 + sem - 1, "Semester $sem", day)
        }
        return chapters.last { day >= it.from }
    }

    /** "Hari 5 dari 14" during Bab 1, "Hari 23 · Bab 3" after it. */
    fun dayLabel(w: World): String = if (!bab1Done(w)) "Hari ${w.day} dari ${World.LAST_DAY}" else "Hari ${w.day} · Bab ${chapter(w.day).number}"

    /** How far ahead the calendar and plans look: the festival in Bab 1, two weeks after it. */
    fun horizon(w: World): Int = if (!bab1Done(w)) World.LAST_DAY else w.day + 13

    /** The moon's lit part, 0.18 (a thin crescent) to 1 (full): growing to the festival, then waning and growing again. */
    fun moon(day: Int): Float {
        val pos = (day - 1).mod(26)
        val f = if (pos <= 13) pos / 13f else (26 - pos) / 13f
        return 0.18f + 0.82f * f
    }
}
