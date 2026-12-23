package com.rudi.game.story

/**
 * The calendar date of each game day. Day 1 is Saturday 23 August, the evening the
 * story starts. A story year (World.YEAR_DAYS, 280 days) is a whole calendar year, from
 * one 23 August to the next: the days of lectures run date by date, and the two breaks
 * are quicker, so each break day covers two days (the December break, 13 December to
 * early February) or about three (the long break, June to August). Graduation, four
 * story years on, is four calendar years on too. A leap day every fourth February,
 * the first one in the fourth year. The year itself is never named.
 *
 * Holidays and birthdays hang on these dates: Hari Kemerdekaan, Natal, Tahun Baru,
 * Ramadan and Idul Fitri, and everyone's birthday from their profile.
 */
object Tanggal {
    val MONTHS = listOf("Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember")
    private const val START_MONTH = 8
    private const val START_DATE = 23
    /** Year 0 is the year the story starts; year 3 has a 29 February. */
    private fun leap(year: Int) = year % 4 == 3
    private fun length(month: Int, year: Int) = when (month) {
        2 -> if (leap(year)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }

    /** Days in story year [y] (23 August to 22 August): 366 when its February has a leap day. */
    private fun yearLength(y: Int) = if (leap(y + 1)) 366 else 365
    private const val TERM = 112          // days of lectures and exams in a semester (Campus.LECTURE_END)
    private const val SHORT_BREAK = 56    // calendar days of the December break
    /** The break day (counted from 0) that is 31 December alone: 13 December + 18 dates. */
    private const val EVE_DAY = 9

    /** Calendar days from day 1 to the first date of [day]. */
    fun calendarIndex(day: Int): Int {
        val y = (day - 1) / World.YEAR_DAYS
        val t = (day - 1) % World.YEAR_DAYS
        val start = (0 until y).sumOf { yearLength(it) }
        val longBreak = yearLength(y) - 2 * TERM - SHORT_BREAK
        val inYear = when {
            t < TERM -> t
            // The December break, two dates a day; New Year's Eve has a day to itself, so the eve
            // and 1 January never share one, and the last break day takes three.
            t < Campus.SEMESTER -> (t - TERM).let { k -> TERM + 2 * k - (if (k > EVE_DAY) 1 else 0) }
            t < Campus.SEMESTER + TERM -> TERM + SHORT_BREAK + (t - Campus.SEMESTER)
            else -> 2 * TERM + SHORT_BREAK + (t - Campus.SEMESTER - TERM) * longBreak / (World.YEAR_DAYS - Campus.SEMESTER - TERM)
        }
        return start + inYear
    }

    /** The date [index] calendar days after 23 August of the first year: (date, month 1..12, year). */
    private fun dateAt(index: Int): Triple<Int, Int, Int> {
        var d = START_DATE; var m = START_MONTH; var y = 0
        var left = index
        while (left > 0) {
            val room = length(m, y) - d
            if (left <= room) { d += left; left = 0 } else {
                left -= room + 1; d = 1; m += 1
                if (m > 12) { m = 1; y += 1 }
            }
        }
        return Triple(d, m, y)
    }

    /** The first date of [day]. */
    fun firstOf(day: Int): Triple<Int, Int, Int> = dateAt(calendarIndex(day))

    /**
     * Date of [day]: (date, month 1..12, year counted from the start). On a break day that covers
     * a holiday or a birthday, that date (17 August is 17 August); otherwise its first date.
     */
    fun of(day: Int): Triple<Int, Int, Int> {
        val all = datesOf(day)
        if (all.size == 1) return all[0]
        return all.firstOrNull { d -> FIXED.any { it.first == d.first && it.second == d.second } || birthdays.any { it.second == d.first && it.third == d.second } } ?: all[0]
    }
    /** Holidays on a fixed date: 17 August, Christmas, New Year's Eve and New Year. */
    private val FIXED = listOf(17 to 8, 25 to 12, 31 to 12, 1 to 1)

    /** "13–14 Desember" on a break day, "13 Desember" on a term day (for the Calendar). */
    fun span(day: Int): String {
        val all = datesOf(day)
        val a = all.first(); val b = all.last()
        return when {
            all.size == 1 -> "${a.first} ${MONTHS[a.second - 1]}"
            a.second == b.second -> "${a.first}–${b.first} ${MONTHS[a.second - 1]}"
            else -> "${a.first} ${MONTHS[a.second - 1]} – ${b.first} ${MONTHS[b.second - 1]}"
        }
    }

    /** The first game day at least [n] dates after [day]: monthly bills and transfers go by dates, not game days. */
    fun plusDates(day: Int, n: Int): Int {
        val target = calendarIndex(day) + n
        var d = day + 1
        while (calendarIndex(d + 1) <= target) d++
        return d
    }

    /** "Semester 4", "Libur semester 4", or "Setelah wisuda": where in the four years [day] is. */
    fun stage(day: Int): String {
        val s = Campus.semester(day)
        return when {
            s >= Campus.SEMESTERS -> "Setelah kuliah"
            Campus.onBreak(day) -> "Libur semester ${s + 1}"
            else -> "Semester ${s + 1}"
        }
    }
    /** "Smt 4", "Libur", "Lulus": the stage in a few letters, for the status bar. */
    fun stageShort(day: Int): String {
        val s = Campus.semester(day)
        return when { s >= Campus.SEMESTERS -> "Setelah kuliah"; Campus.onBreak(day) -> "Libur smt ${s + 1}"; else -> "Smt ${s + 1}" }
    }
    /** What a save slot or a card says about when you are: the festival countdown in Bab 1, then the stage and date. */
    fun now(w: World): String = if (!Life.bab1Done(w)) "Hari ${w.day} dari ${World.LAST_DAY}" else label(w.day)
    /** "Semester 4 · Selasa, 3 Februari". */
    fun label(day: Int): String = stage(day) + " · " + full(day)

    /** The game day of story year [year] (0 for the first) that covers [date] [month]. */
    fun dayOf(date: Int, month: Int, year: Int): Int =
        (year * World.YEAR_DAYS + 1..(year + 1) * World.YEAR_DAYS).first { day -> datesOf(day).any { it.first == date && it.second == month } }

    /** Every date [day] covers: one in term, two or three on a break day. */
    fun datesOf(day: Int): List<Triple<Int, Int, Int>> = (calendarIndex(day) until calendarIndex(day + 1)).map { dateAt(it) }

    /** "23 Agustus". */
    fun text(day: Int): String = of(day).let { "${it.first} ${MONTHS[it.second - 1]}" }
    /** "Sabtu, 23 Agustus". */
    fun full(day: Int): String = Campus.dayName(day) + ", " + text(day)
    /** "23 Agu". */
    fun short(day: Int): String = of(day).let { "${it.first} ${MONTHS[it.second - 1].take(3)}" }

    /** Every game day from [from] to [to] that falls on [date] [month]. */
    fun daysOn(date: Int, month: Int, from: Int = 1, to: Int = Life.LIVED_DAYS): List<Int> =
        (from..to).filter { day -> datesOf(day).any { it.first == date && it.second == month } }

    class Holiday(val id: String, val name: String, val days: IntRange, val noClass: Boolean, val note: String)

    /**
     * Holidays of the first two years. Ramadan and Idul Fitri move with the moon, about
     * eleven days earlier each year; the dates here follow that.
     */
    val holidays: List<Holiday> by lazy {
        fun on(d: Int, m: Int) = daysOn(d, m)
        val list = ArrayList<Holiday>()
        for (d in on(17, 8)) list += Holiday("merdeka", "Hari Kemerdekaan", d..d, true, "Upacara pagi dan lomba tujuh belasan di Lapangan Kota.")
        for (d in on(25, 12)) list += Holiday("natal", "Hari Natal", d..d, true, "Lonceng Gereja Kasih berbunyi sejak pagi.")
        for (d in on(1, 1)) list += Holiday("tahun_baru", "Tahun Baru", d..d, true, "Kembang api di atas Pelabuhan Senja tengah malam tadi.")
        // Ramadan begins the evening after a new moon (Life.newMoon) and lasts to the next; Idul Fitri follows.
        for (y in ramadans) {
            list += Holiday("ramadan", "Bulan Ramadan", y.start until y.lebaran, false, "Sahur sebelum subuh, buka puasa saat azan magrib.")
            list += Holiday("lebaran", "Libur Idul Fitri", y.holiday, true, "Idul Fitri jatuh pada ${full(y.lebaran)}. Kampus libur.")
        }
        list.sortedBy { it.days.first }
    }

    /** One Ramadan: its first day, Idul Fitri, and the days lectures stop. */
    class Ramadan(val start: Int, val lebaran: Int, val holiday: IntRange)

    /**
     * Ramadan of each year, twelve lunar months apart (about eleven days earlier each year).
     * The holiday is a week around Idul Fitri, shorter where the finals would start.
     */
    val ramadans: List<Ramadan> by lazy {
        (0 until 8).map { n ->
            val k = Life.FIRST_RAMADAN_MOON + 12 * n
            val start = Life.dayAfterDate(Life.newMoon(k))
            val lebaran = Life.dayAfterDate(Life.newMoon(k + 1))
            var holiday = (lebaran - 2)..(lebaran + 4)
            val finals = (0 until Campus.SEMESTERS).map { it * Campus.SEMESTER + Campus.UAS_WEEK }.firstOrNull { it in holiday }
            if (finals != null) holiday = (lebaran - 1) until finals
            Ramadan(start, lebaran, holiday)
        }
    }

    fun holidayOn(day: Int): Holiday? = holidays.firstOrNull { day in it.days && it.id != "ramadan" } ?: holidays.firstOrNull { day in it.days }
    /** Whether lectures stop for a holiday on [day]. */
    fun noClass(day: Int): Boolean = holidays.any { it.noClass && day in it.days }
    fun ramadan(day: Int): Boolean = holidays.any { it.id == "ramadan" && day in it.days }

    /** Birthdays from the profiles, as (contact, date, month). */
    val birthdays: List<Triple<String, Int, Int>> = listOf(
        Triple("aira", 14, 8), Triple("bima", 3, 2), Triple("dita", 22, 10), Triple("harun", 9, 6),
        Triple("ayah", 3, 8), Triple("nadia", 26, 12), Triple("damar", 12, 2), Triple("wulan", 5, 5),
        Triple("nayla", 21, 1), Triple("fikri", 9, 9), Triple("gilang", 1, 4), Triple("salsa", 14, 10),
        Triple("reza", 30, 6), Triple("putri", 2, 3), Triple("seno", 17, 11), Triple("ibu", 27, 4),
    )

    /** Birthdays falling on [day]: contact ids. */
    fun birthdaysOn(day: Int): List<String> = datesOf(day).let { ds -> birthdays.filter { b -> ds.any { b.second == it.first && b.third == it.second } }.map { it.first } }
}
