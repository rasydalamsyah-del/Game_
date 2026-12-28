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
 * Ramadan and Idulfitri, and everyone's birthday from their profile.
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
        val first = calendarIndex(day)
        all.indices.firstOrNull { first + it in lunarIndex }?.let { return all[it] }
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

    /** Whether [day] is more than [n] dates after [since] (food that keeps [n] days has gone off). */
    fun pastDates(day: Int, since: Int, n: Int): Boolean = calendarIndex(day) > calendarIndex(since) + n
    /** The last game day that is at most [n] dates after [since]. */
    fun lastWithin(since: Int, n: Int): Int {
        var d = since
        while (!pastDates(d + 1, since, n)) d++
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
    /**
     * The stage as this player lives it: "Lulus" once the defence passed and lectures are over,
     * "Menyelesaikan skripsi" for one still writing after the eighth semester, otherwise [stage].
     */
    fun stage(w: World, day: Int = w.day): String = when {
        Campus.lecturesOver(day) && Skripsi.passed(w) -> "Lulus"
        Campus.semester(day) >= Campus.SEMESTERS -> "Menyelesaikan skripsi"
        else -> stage(day)
    }
    fun stageShort(w: World, day: Int = w.day): String = when {
        Campus.lecturesOver(day) && Skripsi.passed(w) -> "Lulus"
        Campus.semester(day) >= Campus.SEMESTERS -> "Skripsi"
        else -> stageShort(day)
    }
    /** What a save slot or a card says about when you are: the festival countdown in Bab 1, then the stage and date. */
    fun now(w: World): String = if (!Life.bab1Done(w)) "Hari ${w.day} dari ${World.LAST_DAY}" else stage(w) + " · " + full(w.day)
    /** "Semester 4 · Selasa, 3 Februari". */
    fun label(day: Int): String = stage(day) + " · " + full(day)

    /** The game day of story year [year] (0 for the first) that covers [date] [month]. */
    fun dayOf(date: Int, month: Int, year: Int): Int =
        (year * World.YEAR_DAYS + 1..(year + 1) * World.YEAR_DAYS).first { day -> datesOf(day).any { it.first == date && it.second == month } }

    /** Every date [day] covers: one in term, two or three on a break day. */
    fun datesOf(day: Int): List<Triple<Int, Int, Int>> = (calendarIndex(day) until calendarIndex(day + 1)).map { dateAt(it) }

    /** "23 Agustus". */
    fun text(day: Int): String = of(day).let { "${it.first} ${MONTHS[it.second - 1]}" }

    /** The year of the story [day] falls in, counted from 1 (the town's calendar never names the year itself). */
    fun yearNo(day: Int): Int = of(day).third + 1
    /** "1 Februari", with ", tahun ke-2" when [day] is in another year than [now]. */
    fun textFrom(day: Int, now: Int): String = text(day) + if (yearNo(day) != yearNo(now)) ", tahun ke-${yearNo(day)}" else ""
    /** "Sabtu, 23 Agustus". */
    fun full(day: Int): String = Campus.dayName(day) + ", " + text(day)
    /** "23 Agu". */
    fun short(day: Int): String = of(day).let { "${it.first} ${MONTHS[it.second - 1].take(3)}" }

    /** Every game day from [from] to [to] that falls on [date] [month]. */
    fun daysOn(date: Int, month: Int, from: Int = 1, to: Int = Life.LIVED_DAYS): List<Int> =
        (from..to).filter { day -> datesOf(day).any { it.first == date && it.second == month } }

    class Holiday(val id: String, val name: String, val days: IntRange, val noClass: Boolean, val note: String)

    /**
     * Holidays of the first two years. Ramadan and Idulfitri move with the moon, about
     * eleven days earlier each year; the dates here follow that.
     */
    val holidays: List<Holiday> by lazy {
        fun on(d: Int, m: Int) = daysOn(d, m)
        val list = ArrayList<Holiday>()
        for (d in on(17, 8)) list += Holiday("merdeka", "Hari Kemerdekaan", d..d, true, "Upacara pagi dan lomba tujuh belasan di Lapangan Kota.")
        for (d in on(25, 12)) list += Holiday("natal", "Hari Natal", d..d, true, "Lonceng Gereja Kasih berbunyi sejak pagi.")
        for (d in on(1, 1)) list += Holiday("tahun_baru", "Tahun Baru", d..d, true, "Kembang api di atas Pelabuhan Senja tengah malam tadi.")
        // Ramadan begins the evening after a new moon (Life.newMoon) and lasts to the next; Idulfitri follows.
        for (y in ramadans) {
            list += Holiday("ramadan", "Bulan Ramadan", y.start until y.lebaran, false, "Sahur sebelum subuh, buka puasa saat azan magrib.")
            list += Holiday("lebaran", "Libur Idulfitri", y.holiday, true, "Idulfitri jatuh pada ${full(y.lebaran)}. Kampus libur.")
        }
        // The other national holidays (tanggal merah). In an exam week the faculty keeps the exam and
        // the day stays on the calendar without closing the campus.
        fun add(id: String, name: String, day: Int, note: String) {
            if (day > Life.LIVED_DAYS) return
            val exam = Campus.semester(day) < Campus.SEMESTERS && Campus.dayInSemester(day).let { it in Campus.UTS_WEEK..Campus.UTS_WEEK + 4 || it in Campus.UAS_WEEK..Campus.UAS_WEEK + 4 }
            list += Holiday(id, name, day..day, !exam, if (exam) "$note Ujian tetap berjalan sesuai jadwal fakultas." else note)
        }
        for (d in on(1, 5)) add("buruh", "Hari Buruh", d, "Libur nasional. Ada pawai kecil di jalan depan pasar.")
        for (d in on(1, 6)) add("pancasila", "Hari Lahir Pancasila", d, "Libur nasional. Upacara pagi di balai kota.")
        for (i in lunarHolidays) add(i.first, i.second, i.third, LUNAR_NOTES.getValue(i.first))
        list.sortedBy { it.days.first }
    }

    /** One Ramadan: its first day, Idulfitri, the days lectures stop, and Iduladha seventy days on. */
    class Ramadan(val start: Int, val lebaran: Int, val holiday: IntRange, val moon: Int = 0) {
        /** 10 Dzulhijjah: three new moons after Ramadan's, plus nine dates. */
        val adha: Int get() = dayOfIndex(kotlin.math.ceil(Life.newMoon(moon + 3) + 9.5).toInt())
    }

    private val LUNAR_NOTES = mapOf(
        "iduladha" to "Salat Id di Masjid Al-Hikmah, lalu daging kurban dibagikan ke warga.",
        "tahun_baru_islam" to "Libur nasional, 1 Muharam. Pawai obor anak-anak selepas magrib.",
        "maulid" to "Libur nasional, Maulid Nabi. Pengajian dan nasi berkat di masjid.",
        "isra_mikraj" to "Libur nasional, Isra Mikraj.",
        "imlek" to "Libur nasional, Tahun Baru Imlek. Lampion merah di toko-toko dekat pasar.",
        "nyepi" to "Libur nasional, Hari Raya Nyepi.",
        "waisak" to "Libur nasional, Hari Raya Waisak, saat bulan purnama.",
        "jumat_agung" to "Libur nasional, Jumat Agung. Ibadah di Gereja Kasih.",
        "kenaikan" to "Libur nasional, Kenaikan Isa Almasih.",
    )

    /** The date [index] calendar days from day 1, as (date, month, calendar year counted from the start). */
    private fun dateOfIndex(index: Int) = dateAt(index)
    /** The game day whose dates include calendar index [index]. */
    private fun dayOfIndex(index: Int): Int { var d = 1; while (calendarIndex(d + 1) <= index) d++; return d }

    /** Calendar indexes of the moving holidays (for the headline date of a break day), with their game days. */
    private val lunarList: List<Triple<String, String, Int>> by lazy {
        val out = ArrayList<Triple<String, String, Int>>()
        val last = calendarIndex(Life.LIVED_DAYS)
        fun put(id: String, name: String, index: Double) { val i = kotlin.math.ceil(index).toInt(); if (i in 1..last) out += Triple(id, name, i) }
        for (r in ramadans) {
            put("iduladha", "Iduladha", Life.newMoon(r.moon + 3) + 9.5)
            put("tahun_baru_islam", "Tahun Baru Islam", Life.newMoon(r.moon + 4) + 0.5)
            put("maulid", "Maulid Nabi Muhammad", Life.newMoon(r.moon + 6) + 11.5)
            put("isra_mikraj", "Isra Mikraj", Life.newMoon(r.moon - 2) + 26.5)
        }
        // By the moon too: Imlek on the new moon of late January or February, Nyepi the day after
        // the new moon of March, Waisak on the full moon of May. Each once a calendar year: the
        // windows are a little longer than a month, so a second moon in one is left out.
        val once = HashSet<String>()
        fun yearly(id: String, name: String, index: Double, year: Int) { if (once.add("$id:$year")) put(id, name, index) }
        for (k in 0..(last / Life.LUNATION).toInt() + 2) {
            val nm = Life.newMoon(k); val i = kotlin.math.ceil(nm).toInt()
            if (i !in 1..last) continue
            val (d, m, y) = dateOfIndex(i)
            if ((m == 1 && d >= 21) || (m == 2 && d <= 20)) yearly("imlek", "Tahun Baru Imlek", nm, y)
            if ((m == 3 && d >= 10) || (m == 4 && d <= 9)) yearly("nyepi", "Hari Raya Nyepi", nm + 1, y)
            val full = nm + Life.LUNATION / 2
            val fi = kotlin.math.ceil(full).toInt()
            if (fi in 1..last) dateOfIndex(fi).let { f -> if (f.second == 5) yearly("waisak", "Hari Raya Waisak", full, f.third) }
        }
        // By the church calendar: Easter is the first Sunday after the first full moon from 21 March,
        // counted with this game's own moon and weekdays, so Good Friday is always a Friday and
        // Ascension, 39 days after Easter, a Thursday.
        for (y in 0 until Life.LIVED_DAYS / World.YEAR_DAYS) {
            val start = calendarIndex(y * World.YEAR_DAYS + 1)
            val equinox = (start until start + 370).firstOrNull { dateOfIndex(it).let { d -> d.first == 21 && d.second == 3 } } ?: continue
            val k = kotlin.math.ceil((equinox - Life.newMoon(0) - Life.LUNATION / 2) / Life.LUNATION).toInt()
            val fullDay = dayOfIndex(kotlin.math.ceil(Life.newMoon(k) + Life.LUNATION / 2).toInt())
            val easter = (fullDay + 1..fullDay + 7).first { Campus.dayName(it) == "Minggu" }
            if (easter + 39 > Life.LIVED_DAYS) continue
            put("jumat_agung", "Jumat Agung", calendarIndex(easter - 2).toDouble())
            put("kenaikan", "Kenaikan Isa Almasih", calendarIndex(easter + 39).toDouble())
        }
        out
    }
    private val lunarIndex: Set<Int> by lazy { lunarList.map { it.third }.toSet() }
    /** The moving holidays as (id, name, game day). */
    val lunarHolidays: List<Triple<String, String, Int>> by lazy { lunarList.map { Triple(it.first, it.second, dayOfIndex(it.third)) } }

    /**
     * Ramadan of each year, twelve lunar months apart (about eleven days earlier each year).
     * The holiday is a week around Idulfitri, shorter where the finals would start.
     */
    val ramadans: List<Ramadan> by lazy {
        (0 until 8).map { n ->
            val k = Life.FIRST_RAMADAN_MOON + 12 * n
            val start = Life.dayAfterDate(Life.newMoon(k))
            val lebaran = Life.dayAfterDate(Life.newMoon(k + 1))
            var holiday = (lebaran - 2)..(lebaran + 4)
            val finals = (0 until Campus.SEMESTERS).map { it * Campus.SEMESTER + Campus.UAS_WEEK }.firstOrNull { it in holiday }
            if (finals != null) holiday = (lebaran - 1) until finals
            Ramadan(start, lebaran, holiday, k)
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
