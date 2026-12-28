package com.rudi.game.story

/**
 * Kuliah: the student's semester inside the story. Classes every weekday morning at
 * the Kampus (place id "kantor"), assignments with deadlines, short quizzes, a club
 * (UKM) that meets once a week, and three stats that these raise: Akademik, Sosial
 * and Fisik. A grade for each course and a running IP come out of attendance,
 * assignments and quizzes.
 *
 * Everything is kept in [World.vars] and [World.flags], so old saves load as they are.
 * Nothing here is needed to finish the story: it is the daily life around it.
 */
object Campus {
    const val APP = "kuliah"

    const val AKADEMIK = "stat_akademik"
    const val SOSIAL = "stat_sosial"
    const val FISIK = "stat_fisik"
    val STATS = listOf(AKADEMIK, SOSIAL, FISIK)
    /** Every stat starts here; what you do adds to it, up to [MAX]. */
    const val BASE = 10
    const val MAX = 100

    /** The first day of lectures: Monday, day 3. */
    const val FIRST_DAY = 3
    /** Late by more than this many minutes and the lecturer doesn't let you in. */
    const val LATE = 30
    const val PLACE = "kantor"

    val DAY_NAMES = listOf("Sabtu", "Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat")
    fun dayName(day: Int): String = DAY_NAMES[(day - 1).mod(7)]
    /** 0 = Monday .. 4 = Friday, -1 on the weekend. */
    fun weekday(day: Int): Int = ((day - 1).mod(7) - 2).let { if (it in 0..4) it else -1 }

    fun statName(key: String): String = when (key) { AKADEMIK -> "Akademik"; SOSIAL -> "Sosial"; else -> "Fisik" }
    fun stat(w: World, key: String): Int = (BASE + w.v(key)).coerceIn(0, MAX)
    fun raise(w: World, key: String, add: Int) { w.vars[key] = (w.v(key) + add).coerceAtMost(MAX - BASE) }
    fun level(v: Int): String = when { v >= 75 -> "Hebat"; v >= 50 -> "Mahir"; v >= 25 -> "Lumayan"; else -> "Pemula" }
    /** What each stat is good for, in one line. */
    fun statHint(key: String): String = when (key) {
        AKADEMIK -> "Naik dari kuliah, belajar dan tugas. Membantu nilai kuis dan tugas."
        SOSIAL -> "Naik dari kantin, sanggar, fotografi dan kencan."
        else -> "Naik dari gym dan UKM Futsal."
    }

    // ------------------------------------------------------------ courses

    class Course(val id: String, val name: String, val lecturer: String, val weekday: Int, val start: Int = 8 * 60, val minutes: Int = 100) {
        val end: Int get() = start + minutes
    }

    val courses = listOf(
        Course("bind", "Bahasa Indonesia Akademik", "Bu Laras", 0),
        Course("stat", "Pengantar Statistika", "Pak Danu", 1),
        Course("sej", "Sejarah Kota Pesisir", "Bu Wening", 2),
        Course("ing", "Bahasa Inggris", "Mr. Hadi", 3),
        Course("sos", "Pengantar Ilmu Sosial", "Pak Seno", 4),
    )

    /**
     * The courses grow with you: the same five weekday slots (and ids, which saves and quizzes
     * keep), with new names from year two (methods and social statistics) and year three
     * (electives and the thesis seminar).
     */
    private val laterCourses = listOf(
        listOf(
            Course("bind", "Penulisan Karya Ilmiah", "Bu Laras", 0),
            Course("stat", "Statistik Sosial", "Pak Danu", 1),
            Course("sej", "Sejarah Ekonomi Pesisir", "Bu Wening", 2),
            Course("ing", "Bahasa Inggris Akademik", "Mr. Hadi", 3),
            Course("sos", "Metode Penelitian Sosial", "Pak Seno", 4),
        ),
        listOf(
            Course("bind", "Penulisan Proposal Penelitian", "Bu Laras", 0),
            Course("stat", "Analisis Data Kuantitatif", "Pak Danu", 1),
            Course("sej", "Sosiologi Masyarakat Pesisir", "Bu Wening", 2),
            Course("ing", "Membaca Jurnal Internasional", "Mr. Hadi", 3),
            Course("sos", "Seminar Proposal", "Pak Seno", 4),
        ),
        listOf(
            Course("bind", "Penyuntingan Naskah Skripsi", "Bu Laras", 0),
            Course("stat", "Statistik Lanjut untuk Skripsi", "Pak Danu", 1),
            Course("sej", "Sosiologi Pembangunan Pesisir", "Bu Wening", 2),
            Course("ing", "Presentasi Ilmiah", "Mr. Hadi", 3),
            Course("sos", "Bimbingan Skripsi", "Pak Seno", 4),
        ),
    )

    /** 0 in year one, 1 in year two, 2 in year three, 3 in year four. */
    fun stage(day: Int): Int = (semester(day) / 2).coerceIn(0, 3)
    fun coursesOn(day: Int): List<Course> = if (stage(day) == 0) courses else laterCourses[stage(day) - 1]
    fun course(id: String, day: Int = 1): Course = coursesOn(day).first { it.id == id }
    // ------------------------------------------------------------ semesters

    /** A semester is 140 days (20 weeks): lectures until day 112 of it, then the semester break. */
    const val SEMESTER = 140
    const val SCHOLARSHIP_IP = 3.5
    const val SCHOLARSHIP = 1_500_000L
    const val LECTURE_END = 112
    /** 0 for the first semester, 1 for the second, and so on. */
    fun semester(day: Int): Int = (day - 1) / SEMESTER
    fun dayInSemester(day: Int): Int = (day - 1) % SEMESTER + 1
    fun inLectures(day: Int): Boolean = dayInSemester(day) in FIRST_DAY..LECTURE_END && semester(day) < SEMESTERS
    fun onBreak(day: Int): Boolean = dayInSemester(day) > LECTURE_END
    /** The first day of lectures in the next semester (a Monday). */
    fun nextSemesterStart(day: Int): Int = (semester(day) + 1) * SEMESTER + FIRST_DAY
    /** Lectures are over for good: the break after the eighth semester, and every day after it. */
    /** What the Kuliah app says once lectures are over: the thesis may still be open (Skripsi). */
    fun afterLectures(w: World): String = when {
        w.has("lulus") -> "Kuliahmu sudah selesai. Kamu sarjana."
        w.has("jadwal_sidang_ulang") -> "Kuliahmu sudah selesai. Naskah skripsimu utuh: sidang ulang bisa Rabu pagi mana saja, pukul 09.00, di Kampus."
        w.has("proposal_diterima") -> "Kuliahmu sudah selesai, skripsimu belum. Tulis di perpustakaan kampus, 13.00 sampai 20.00, sampai naskahmu utuh, lalu sidang ulang."
        else -> "Kuliahmu sudah selesai. Tidak ada kelas lagi."
    }
    fun lecturesOver(day: Int): Boolean = semester(day) >= SEMESTERS || (semester(day) == SEMESTERS - 1 && onBreak(day))

    fun courseOn(day: Int): Course? = if (!inLectures(day) || Tanggal.noClass(day)) null else coursesOn(day).firstOrNull { it.weekday == weekday(day) }
    /** The class days of [c] up to and including [upTo]. */
    fun classDays(c: Course, upTo: Int): List<Int> = (FIRST_DAY..upTo).filter { inLectures(it) && !Tanggal.noClass(it) && weekday(it) == c.weekday }

    private fun attendKey(c: Course, day: Int) = "hadir_${c.id}@$day"
    fun attended(w: World, c: Course, day: Int): Boolean = w.has(attendKey(c, day))

    /** Classes of [c] that are over: earlier days, and today's once the door has closed or you went. */
    fun held(w: World, c: Course, sem: Int? = null): List<Int> = classDays(c, w.day).filter { d ->
        (sem == null || semester(d) == sem) && (d < w.day || attended(w, c, d) || w.minutes > c.start + LATE)
    }
    /** Missed classes; a day you fainted (Pingsan) is excused. */
    fun absences(w: World, c: Course): Int = held(w, c).count { !attended(w, c, it) && !w.has("pingsan@$it") }

    /** Why you can't go to today's lecture now, or null when you can. */
    fun attendBlocked(e: Engine): String? {
        val w = e.w
        val c = courseOn(w.day)
        return when {
            w.ending != null -> "Cerita sudah selesai."
            c == null -> if (w.day < FIRST_DAY) "Kuliah mulai ${Tanggal.full(FIRST_DAY)}." else if (lecturesOver(w.day)) afterLectures(w) else Tanggal.holidayOn(w.day)?.takeIf { it.noClass }?.let { "Hari ini libur kuliah: ${it.name}." } ?: "Hari ini libur kuliah."
            attended(w, c, w.day) -> "Kamu sudah ikut kuliah hari ini."
            w.minutes > c.start + LATE -> "Kelas sudah mulai lebih dari $LATE menit. Dosen tidak mengizinkan masuk."
            w.location != PLACE -> "Kuliah di Kampus. Berangkat lewat Peta."
            w.minutes < c.start - 30 -> "Kelas dibuka pukul ${World.clockText(c.start - 30)}."
            Needs.get(w, Needs.ENERGI) < 8 -> "Kamu terlalu lelah. Istirahat dulu."
            else -> null
        }
    }

    /** Go to today's lecture: time runs to its end, Akademik rises, a quiz that day is taken. */
    fun attend(e: Engine): String? {
        if (attendBlocked(e) != null) return null
        val w = e.w
        val c = courseOn(w.day)!!
        val late = w.minutes > c.start
        w.flags += attendKey(c, w.day)
        e.apply(listOf(Effect.Need(Needs.ENERGI, -8), Effect.Need(Needs.WARAS, -2)))
        raise(w, AKADEMIK, if (late) 2 else 3)
        val quiz = quizzes.firstOrNull { it.course == c.id && it.day == w.day }
        var line = if (late) "Kamu masuk agak terlambat, tapi masih bisa mengikuti ${c.name}." else "Kuliah ${c.name} selesai. Catatanmu rapi."
        if (quiz != null) {
            val score = quizScore(w, quiz)
            w.vars[quizKey(quiz)] = score
            line = "${quiz.title} ${c.name}: nilaimu $score." + if (prepared(w, quiz)) " Belajarmu terbayar." else ""
        }
        val wait = (c.end - w.minutes).coerceAtLeast(30)
        e.advance(wait)
        e.refresh()
        return line
    }

    // ------------------------------------------------------------ assignments

    class Task(val id: String, val course: String, val title: String, val desc: String, val given: Int, val due: Int, val minutes: Int = 120)

    /** Bu Laras's essay after Bab 1: you pick whom to write about by answering her mail (ChatBab2). */
    const val ESSAY = "esai_berubah"

    /** Week after week after Bab 1, one assignment from each course in turn: given on Monday, due the Sunday after. */
    private val weeklyTitles = mapOf(
        "bind" to listOf("Ringkasan artikel ilmiah" to "Ringkas satu artikel jurnal menjadi satu halaman dengan bahasa baku.",
            "Surat resmi" to "Tulis surat permohonan izin kegiatan kepada dekan.",
            "Resensi buku" to "Resensi satu buku nonfiksi dari perpustakaan kampus."),
        "stat" to listOf("Lembar kerja: simpangan baku" to "Hitung simpangan baku harga ikan di Pasar Senja selama seminggu.",
            "Diagram dan tabel" to "Buat diagram batang dari data penumpang Stasiun Senja.",
            "Peluang sederhana" to "Kerjakan sepuluh soal peluang dari buku Pak Danu."),
        "sej" to listOf("Peta kota lama" to "Bandingkan peta Kota Senja tahun 1950 dengan sekarang.",
            "Riwayat pelabuhan" to "Tulis sejarah singkat Pelabuhan Senja dari arsip perpustakaan.",
            "Cerita kampung nelayan" to "Kumpulkan satu cerita lama dari kampung nelayan di pesisir."),
        "ing" to listOf("Self-introduction video script" to "Tulis naskah perkenalan diri dua menit dalam bahasa Inggris.",
            "Reading report" to "Laporan bacaan satu cerpen berbahasa Inggris.",
            "Describe your hometown" to "Satu halaman bahasa Inggris tentang kampung halamanmu."),
        "sos" to listOf("Pengamatan pasar" to "Amati interaksi penjual dan pembeli di pasar selama satu jam, lalu catat.",
            "Kuesioner kecil" to "Buat lima pertanyaan kuesioner tentang kebiasaan mahasiswa rantau.",
            "Refleksi kelompok" to "Tulis refleksi tentang cara kelompokmu bekerja."),
    )

    /** The same weekly slot in later years (stage 1 to 3 = years two to four), so a thesis course never asks for a self-introduction. */
    private val laterTitles = listOf(
        mapOf(
            "bind" to listOf("Kerangka karya ilmiah" to "Susun kerangka tulisan ilmiah lima bagian tentang satu masalah di Kota Senja.",
                "Kutipan dan daftar pustaka" to "Rapikan sepuluh kutipan dan daftar pustaka sesuai gaya selingkung jurnal kampus.",
                "Abstrak 200 kata" to "Tulis abstrak dua ratus kata untuk artikel yang kamu baca minggu ini."),
            "stat" to listOf("Tabel silang" to "Buat tabel silang pekerjaan orang tua dan kota asal mahasiswa angkatanmu.",
                "Uji beda rata-rata" to "Bandingkan rata-rata jam belajar dua kelas dengan uji t.",
                "Korelasi sederhana" to "Hitung korelasi jarak rumah dan waktu tempuh dua puluh mahasiswa."),
            "sej" to listOf("Harga ikan dari masa ke masa" to "Kumpulkan harga ikan di Pasar Senja dari arsip koran tiga dekade.",
                "Koperasi nelayan" to "Tulis sejarah singkat koperasi nelayan pertama di pesisir Senja.",
                "Jalur dagang pelabuhan" to "Petakan jalur dagang Pelabuhan Senja sebelum dan sesudah rel kereta."),
            "ing" to listOf("Academic summary" to "Ringkas satu artikel jurnal berbahasa Inggris dalam tiga ratus kata.",
                "Paraphrasing practice" to "Tulis ulang lima paragraf akademik dengan kata-katamu sendiri.",
                "Short argumentative essay" to "Esai argumentasi satu halaman berbahasa Inggris tentang transportasi kota."),
            "sos" to listOf("Rancangan kuesioner" to "Susun kuesioner dua puluh butir lengkap dengan skala jawabannya.",
                "Pedoman wawancara" to "Buat pedoman wawancara untuk tiga pedagang Pasar Malam.",
                "Uji coba instrumen" to "Coba kuesionermu pada lima teman, lalu catat butir yang membingungkan."),
        ),
        mapOf(
            "bind" to listOf("Latar belakang proposal" to "Tulis dua halaman latar belakang untuk rencana penelitianmu.",
                "Rumusan masalah" to "Rumuskan tiga pertanyaan penelitian yang bisa dijawab dalam satu semester.",
                "Tinjauan pustaka singkat" to "Bandingkan lima penelitian terdahulu yang paling dekat dengan topikmu."),
            "stat" to listOf("Membersihkan data" to "Rapikan data survei seratus responden: isian kosong, ganda dan salah ketik.",
                "Regresi linear" to "Jalankan regresi sederhana dan tafsirkan koefisiennya dalam satu halaman.",
                "Grafik untuk laporan" to "Buat tiga grafik yang jujur dari data survei kelas."),
            "sej" to listOf("Catatan lapangan" to "Tulis catatan lapangan dari satu sore di dermaga nelayan.",
                "Profil kampung pesisir" to "Susun profil penduduk dan mata pencarian satu kampung pesisir.",
                "Perempuan di pasar ikan" to "Wawancarai dua pedagang perempuan tentang peran mereka di pasar ikan."),
            "ing" to listOf("Journal reading log" to "Catat tiga artikel jurnal internasional: tujuan, metode dan temuannya.",
                "Critical review" to "Kritik satu artikel jurnal berbahasa Inggris dalam satu halaman.",
                "Vocabulary of research" to "Kumpulkan tiga puluh istilah penelitian dan contoh kalimatnya."),
            "sos" to listOf("Draf Bab 1 proposal" to "Tulis draf Bab 1 proposal untuk dibahas di seminar Pak Seno.",
                "Tanggapan untuk teman" to "Beri tanggapan tertulis untuk proposal satu teman seminar.",
                "Revisi sesudah seminar" to "Perbaiki proposalmu sesuai catatan dari seminar minggu lalu."),
        ),
        mapOf(
            "bind" to listOf("Penyuntingan Bab 1" to "Sunting Bab 1 skripsimu: kalimat panjang, ejaan dan istilah yang tidak konsisten.",
                "Penyuntingan Bab 2" to "Periksa kutipan dan parafrase di Bab 2 skripsimu.",
                "Halaman depan dan abstrak" to "Rapikan halaman judul, kata pengantar dan abstrak skripsi."),
            "stat" to listOf("Uji instrumen skripsi" to "Uji validitas dan reliabilitas kuesioner skripsimu.",
                "Analisis data skripsi" to "Jalankan analisis utama skripsimu dan catat hasilnya dalam tabel.",
                "Tabel hasil penelitian" to "Susun tabel dan grafik hasil untuk Bab 4 skripsi."),
            "sej" to listOf("Kebijakan pesisir" to "Ulas satu kebijakan pemerintah kota tentang kawasan pesisir.",
                "Dampak pembangunan dermaga" to "Tulis analisis singkat dampak pembangunan dermaga baru bagi nelayan.",
                "Usulan program warga" to "Rancang satu usulan program pemberdayaan untuk kampung pesisir."),
            "ing" to listOf("Slide presentasi 10 menit" to "Buat slide presentasi sepuluh menit dalam bahasa Inggris tentang penelitianmu.",
                "Abstract in English" to "Terjemahkan dan rapikan abstrak skripsimu ke bahasa Inggris.",
                "Q and A practice" to "Siapkan jawaban untuk lima pertanyaan penguji dalam bahasa Inggris."),
            "sos" to listOf("Draf Bab 2" to "Kirim draf Bab 2 skripsi ke Pak Seno sebelum bimbingan.",
                "Draf Bab 4" to "Kirim draf Bab 4: hasil penelitian dan pembahasannya.",
                "Revisi bimbingan" to "Perbaiki naskah sesuai catatan bimbingan minggu lalu."),
        ),
    )

    private fun weekly(id: String, monday: Int, k: Int): Pair<String, String> {
        val st = stage(monday)
        val list = if (st == 0) weeklyTitles.getValue(id) else laterTitles[st - 1].getValue(id)
        return list[(k / courses.size) % 3]
    }

    val tasks: List<Task> = listOf(
        Task("esai", "bind", "Esai: tempat yang paling kamu rindukan", "Satu halaman tentang satu tempat di Kota Senja dan kenapa kamu merindukannya.", 3, 7),
        Task("lks", "stat", "Lembar kerja: rata-rata dan median", "Hitung rata-rata dan median dari data curah hujan Kota Senja.", 4, 11),
        Task("wawancara", "sej", "Laporan wawancara warga", "Tanyai warga tentang asal-usul Festival Lentera, lalu tulis laporannya.", 5, 13, minutes = 150),
        Task(ESSAY, "bind", "Esai: orang yang paling berubah dalam hidupku", "Pilih orangnya dengan membalas surel Bu Laras, lalu tulis satu halaman yang jujur.", 20, 27),
    ) + weeks().mapIndexed { k, monday ->
        val c = courses[(k + 1) % courses.size]
        val (title, desc) = weekly(c.id, monday, k)
        Task("tugas_${c.id}_$k", c.id, title, desc, monday, monday + 6)
    }

    /** How many semesters are written out ahead (a long game simply repeats the pattern this far). */
    /** Four years of lectures; after the eighth semester (day 1120) you have graduated. */
    const val SEMESTERS = 8

    /** Every Monday after Bab 1 that starts a whole week of lectures: from day 17 in the first semester, from the first Monday in the others. */
    fun weeks(): List<Int> = (0 until SEMESTERS).flatMap { s ->
        val base = s * SEMESTER
        generateSequence(base + if (s == 0) 17 else FIRST_DAY) { it + 7 }.takeWhile { it + 4 <= base + LECTURE_END }.toList()
    }

    fun task(id: String): Task = tasks.first { it.id == id }
    fun taskKey(t: Task) = "tugas_" + t.id
    fun taskDone(w: World, t: Task): Boolean = taskKey(t) in w.vars
    fun taskScore(w: World, t: Task): Int? = w.vars[taskKey(t)]
    fun tasksOpen(w: World): List<Task> = tasks.filter { it.given <= w.day && !taskDone(w, it) && w.day <= it.due }

    fun taskBlocked(e: Engine, t: Task): String? {
        val w = e.w
        return when {
            w.ending != null -> "Cerita sudah selesai."
            w.day < t.given -> "Tugas ini baru diberikan ${Tanggal.text(t.given)}."
            taskDone(w, t) -> "Sudah dikumpulkan."
            t.id == ESSAY && listOf("esai_ayah", "esai_aira", "esai_nadia").none { w.has(it) } -> "Balas dulu surel Bu Laras untuk memilih orangnya."
            w.day > t.due -> "Batas waktunya sudah lewat."
            w.location != "rumah" && w.location != PLACE -> "Kerjakan di rumah atau di Kampus."
            w.minutes + t.minutes > 23 * 60 + 59 -> "Sudah terlalu malam untuk mulai."
            Needs.get(w, Needs.ENERGI) < 10 -> "Kamu terlalu lelah. Istirahat dulu."
            else -> null
        }
    }

    /** Write and hand in [t]: the score follows Akademik, a little better in the campus library. */
    fun doTask(e: Engine, t: Task): String? {
        if (taskBlocked(e, t) != null) return null
        val w = e.w
        // Sleepy or low work shows in the grade (up to 10 points); handing in two days early earns a little.
        val low = minOf(Needs.get(w, Needs.ENERGI), Needs.get(w, Needs.WARAS))
        val tired = if (low < 30) ((30 - low) / 2).coerceIn(3, 10) else 0
        val early = if (t.due - w.day >= 2) 3 else 0
        val score = (50 + stat(w, AKADEMIK) * 45 / 100 + (if (w.location == PLACE) 5 else 0) - tired + early).coerceIn(0, 100)
        w.vars[taskKey(t)] = score
        e.apply(listOf(Effect.Need(Needs.ENERGI, -10), Effect.Need(Needs.WARAS, -4)))
        raise(w, AKADEMIK, 1)
        e.advance(t.minutes)
        e.refresh()
        val why = when {
            tired > 0 && Needs.get(w, Needs.WARAS) < Needs.get(w, Needs.ENERGI) -> " Pikiranmu sedang penat, jadi hasilnya kurang rapi."
            tired > 0 -> " Kamu mengerjakannya sambil mengantuk."
            early > 0 -> " Dikumpulkan lebih awal, dosennya senang."
            else -> ""
        }
        return "Tugas dikumpulkan. Nilainya $score.$why"
    }

    // ------------------------------------------------------------ quizzes

    class Quiz(val id: String, val course: String, val day: Int, val title: String = "Kuis")

    /** Midterms (Bab 4) and finals (Bab 7) start on these days of every semester: every course that week. */
    /** The slot that becomes the thesis seminar (year three) and thesis supervision (year four). */
    const val THESIS_COURSE = "sos"
    const val UTS_WEEK = 45
    const val UAS_WEEK = 108

    val quizzes: List<Quiz> = listOf(Quiz("kuis_ing", "ing", 6), Quiz("kuis_stat", "stat", 11)) +
        weeks().mapIndexedNotNull { k, monday ->
            if (dayInSemester(monday) == UTS_WEEK || dayInSemester(monday) == UAS_WEEK) return@mapIndexedNotNull null
            val c = courses[(k + 3) % courses.size]
            Quiz("kuis_${c.id}_$k", c.id, monday + c.weekday).takeIf { !Tanggal.noClass(it.day) }
        } +
        (0 until SEMESTERS).flatMap { s ->
            val base = s * SEMESTER
            // No written exam for the thesis seminar and thesis supervision (years three and four): those are graded by the drafts.
            val written = courses.filter { !(it.id == THESIS_COURSE && stage(base + UTS_WEEK) >= 2) }
            written.map { Quiz("uts${s + 1}_" + it.id, it.id, base + UTS_WEEK + it.weekday, "UTS") } +
                written.map { Quiz("uas${s + 1}_" + it.id, it.id, base + UAS_WEEK + it.weekday, "UAS") }
        }

    fun quizKey(q: Quiz) = "kuis_nilai_" + q.id
    fun weight(q: Quiz): Int = if (q.title == "Kuis") 1 else 3
    fun isExam(q: Quiz): Boolean = q.title != "Kuis"
    fun quizScore(w: World, q: Quiz): Int = (35 + stat(w, AKADEMIK) / 2 + if (prepared(w, q)) 15 else 0).coerceAtMost(100)
    private fun prepKey(q: Quiz) = "siap_" + q.id
    fun prepared(w: World, q: Quiz): Boolean = w.has(prepKey(q))
    /** The next quiz you can still study for, if one is near (three days ahead or today). */
    fun nextQuiz(w: World): Quiz? = quizzes.firstOrNull { it.day >= w.day && it.day - w.day <= 3 && quizKey(it) !in w.vars }
    /**
     * What studying now prepares: the nearest quiz in the next three days not studied for yet, so a weekend
     * before exam week readies Monday's and then Tuesday's, not Monday's twice. Then the nearest one.
     */
    fun quizToStudy(w: World): Quiz? = Susulan.toStudy(w)?.takeIf { !prepared(w, it) } ?: quizzes.filter { it.day >= w.day && it.day - w.day <= 3 && quizKey(it) !in w.vars }
        .let { near -> near.firstOrNull { !prepared(w, it) } ?: near.firstOrNull() }

    // ------------------------------------------------------------ study and campus life

    private fun n(name: String, add: Int) = Effect.Need(name, add)

    val study = listOf(
        HomeLife.Activity("perpus", "Belajar di perpustakaan kampus", "Akademik +3, Energi -8 · sekali sehari", 90,
            listOf(n(Needs.ENERGI, -8), n(Needs.WARAS, -2)), place = PLACE, from = 10 * 60, until = 17 * 60, perDay = true),
        HomeLife.Activity("belajar", "Belajar di kamar", "Akademik +2, Energi -6 · sekali sehari", 60,
            listOf(n(Needs.ENERGI, -6), n(Needs.WARAS, -2)), place = "rumah", from = 6 * 60, until = 23 * 60, perDay = true),
        HomeLife.Activity("kantin", "Makan di kantin bareng teman sekelas", "Sosial +2, Makan +35 · Rp 15.000, 11.30 sampai 14.00", 45,
            listOf(Effect.Money(-15_000, "Kantin kampus"), n(Needs.MAKAN, 35), n(Needs.WARAS, 4)), place = PLACE, price = 15_000,
            from = 11 * 60 + 30, until = 14 * 60, perDay = true),
    )
    private val statOf = mapOf("perpus" to (AKADEMIK to 3), "belajar" to (AKADEMIK to 2), "kantin" to (SOSIAL to 2))

    fun activityBlocked(e: Engine, a: HomeLife.Activity): String? =
        if (e.w.day < FIRST_DAY && a.place == PLACE) "Kampus mulai ramai hari Senin."
        else if (a.id == "kantin" && Puasa.fasting(e.w)) "Kamu sedang puasa hari ini. Teman sekelasmu juga menunggu magrib."
        else HomeLife.blocked(e, a)

    /** Do a study or campus activity; studying in the days before a quiz counts as preparing for it. */
    fun doActivity(e: Engine, a: HomeLife.Activity): String? {
        if (activityBlocked(e, a) != null) return null
        val quiz = quizToStudy(e.w)
        val r = HomeLife.doIt(e, a) ?: return null
        val w = e.w
        statOf[a.id]?.let { (k, add) -> raise(w, k, add) }
        if (a.id != "kantin" && quiz != null) w.flags += prepKey(quiz)
        return when (a.id) {
            "perpus" -> if (quiz != null) "Kamu belajar untuk ${quiz.title} ${course(quiz.course, quiz.day).name}." else "Perpustakaan sepi. Kamu bisa fokus."
            "belajar" -> if (quiz != null) "Kamu mengulang materi untuk ${quiz.title} ${course(quiz.course, quiz.day).name}." else "Satu bab selesai dibaca."
            "kantin" -> "Teman sekelasmu ternyata seru diajak ngobrol."
            else -> r
        }
    }

    // ------------------------------------------------------------ clubs

    class Club(val id: String, val name: String, val desc: String, val weekday: Int, val start: Int, val place: String,
               val stat: String, val gain: Int, val friend: String? = null)

    val clubs = listOf(
        Club("futsal", "UKM Futsal", "Latihan bareng mahasiswa lain di Lapangan Kota. Fisik +4.", 2, 16 * 60, "lapangan", FISIK, 4),
        Club("sanggar", "Sanggar Lentera", "Membuat lentera dan dekorasi kampus. Kak Dita salah satu pengurusnya. Sosial +4.", 3, 16 * 60, PLACE, SOSIAL, 4, friend = "dita"),
        Club("foto", "UKM Fotografi", "Berburu foto langit sore di Taman Kota. Sosial +3, Waras +6.", 1, 16 * 60, "taman", SOSIAL, 3),
    )

    fun club(id: String): Club = clubs.first { it.id == id }
    fun joined(w: World): Club? = clubs.firstOrNull { w.has("ukm_" + it.id) }
    fun join(w: World, id: String) {
        // The first club counts at once; a change takes effect from next Monday (no switching every day).
        val switching = w.has(CLUB_EVER)
        leave(w)
        w.flags += "ukm_$id"; w.flags += CLUB_EVER
        w.vars[CLUB_FROM] = if (switching) (w.day + 1..w.day + 7).first { weekday(it) == 0 } else w.day
    }
    private const val CLUB_EVER = "ukm_pernah"
    const val CLUB_FROM = "ukm_mulai"
    /** The first day the club you joined counts. */
    fun clubFrom(w: World): Int = w.vars[CLUB_FROM] ?: 0
    /** Whether joining now is a change, which counts from next Monday. */
    fun switching(w: World): Boolean = w.has(CLUB_EVER)
    fun leave(w: World) { clubs.forEach { w.flags -= "ukm_" + it.id } }
    /** The next day (today or later) the club meets. */
    fun nextMeeting(w: World, c: Club): Int = (w.day..w.day + 7).first { weekday(it) == c.weekday && it >= FIRST_DAY && !(it == w.day && w.minutes > c.start + 30) }
    private fun meetKey(c: Club, day: Int) = "ukm_hadir_${c.id}@$day"
    fun met(w: World, c: Club, day: Int) = w.has(meetKey(c, day))

    fun meetBlocked(e: Engine, c: Club): String? {
        val w = e.w
        val placeName = Content.place(c.place).name
        return when {
            w.ending != null -> "Cerita sudah selesai."
            joined(w)?.id != c.id -> "Gabung dulu."
            w.day < clubFrom(w) -> "Kamu ikut mulai ${Tanggal.full(clubFrom(w))}."
            w.day < FIRST_DAY || weekday(w.day) != c.weekday -> "Kegiatannya setiap ${DAY_NAMES[c.weekday + 2]} pukul ${World.clockText(c.start)}."
            met(w, c, w.day) -> "Kamu sudah ikut hari ini."
            w.minutes > c.start + 30 -> "Kegiatan hari ini sudah jalan. Ikut minggu depan."
            w.location != c.place -> "Kumpulnya di $placeName. Berangkat lewat Peta."
            w.minutes < c.start - 30 -> "Kumpul mulai pukul ${World.clockText(c.start - 30)}."
            Needs.get(w, Needs.ENERGI) < 10 -> "Kamu terlalu lelah."
            else -> null
        }
    }

    fun meet(e: Engine, c: Club): String? {
        if (meetBlocked(e, c) != null) return null
        val w = e.w
        w.flags += meetKey(c, w.day)
        raise(w, c.stat, c.gain)
        val fx = mutableListOf<Effect>(Effect.Need(Needs.ENERGI, -10), Effect.Need(Needs.WARAS, 6))
        c.friend?.let { fx += friend(it, 1) }
        e.apply(fx)
        e.advance(120)
        e.refresh()
        return when (c.id) {
            "futsal" -> "Latihan selesai. Kakimu pegal, tapi napasmu makin panjang."
            "sanggar" -> "Kak Dita mengajarimu melipat kerangka lentera."
            else -> "Kamu dapat satu foto langit yang bagus."
        }
    }

    // ------------------------------------------------------------ grades

    /** A course's score so far (0..100), or null before its first class: attendance 30%, assignments 40%, quizzes 30%. */
    fun courseScore(w: World, c: Course, sem: Int? = null): Int? {
        val held = held(w, c, sem)
        if (held.isEmpty()) return null
        val parts = mutableListOf<Pair<Int, Int>>()   // score to weight
        parts += (100 * held.count { attended(w, c, it) } / held.size) to 30
        val ts = tasks.filter { it.course == c.id && (sem == null || semester(it.given) == sem) && (taskDone(w, it) || w.day > it.due) }
        if (ts.isNotEmpty()) parts += (ts.sumOf { taskScore(w, it) ?: 0 } / ts.size) to 40
        val qs = quizzes.filter { it.course == c.id && (sem == null || semester(it.day) == sem) && (quizKey(it) in w.vars || w.day > it.day || (w.day == it.day && w.minutes > c.start + LATE)) }
        // Midterms and finals count three times as much as a weekly quiz.
        if (qs.isNotEmpty()) parts += (qs.sumOf { (w.vars[quizKey(it)] ?: 0) * weight(it) } / qs.sumOf { weight(it) }) to 30
        return parts.sumOf { it.first * it.second } / parts.sumOf { it.second }
    }

    fun letter(score: Int): Pair<String, Double> = when {
        score >= 85 -> "A" to 4.0
        score >= 80 -> "A-" to 3.7
        score >= 75 -> "B+" to 3.3
        score >= 70 -> "B" to 3.0
        score >= 65 -> "B-" to 2.7
        score >= 60 -> "C+" to 2.3
        score >= 55 -> "C" to 2.0
        score >= 40 -> "D" to 1.0
        else -> "E" to 0.0
    }

    /** The running IP over the courses that have started, or null before the first class. */
    fun ip(w: World, sem: Int? = null): Double? {
        val pts = courses.mapNotNull { courseScore(w, it, sem) }.map { letter(it).second }
        return if (pts.isEmpty()) null else pts.average()
    }

    fun ipText(v: Double): String = String.format(java.util.Locale.ROOT, "%.2f", v).replace('.', ',')

    // ------------------------------------------------------------ notices

    /** New assignments and tomorrow's quiz, once each, in the Kuliah app's badge. */
    fun tick(e: Engine) {
        val w = e.w
        // What the story reads about you (ChatBab5, ChatBab6): midterm grades and money, set once.
        if (w.day >= 55 && w.day < 66 && "uts_dicek" !in w.flags) {
            w.flags += "uts_dicek"
            val uts = quizzes.filter { it.title == "UTS" && semester(it.day) == 0 }
            if (uts.all { (w.vars[quizKey(it)] ?: 0) >= 70 }) w.flags += "uts_bagus"
        }
        if (w.day >= 70 && w.day < 71 + 1 && "uang_dicek" !in w.flags) {
            w.flags += "uang_dicek"
            if (w.money < 400_000 || Kos.owed(w) > 0) w.flags += "uang_tipis"
        }
        if (!Unlocks.appOpen(w, APP) || w.ending != null) return
        fun once(key: String, title: String, text: String) {
            if (key in w.announced) return
            w.announced += key
            e.notify(APP, title, text)
        }
        for (t in tasks) if (t.given <= w.day && w.day <= t.due && !taskDone(w, t))
            once("tugas:" + t.id, "Tugas baru · " + course(t.course, t.due).name, t.title + " · batas " + Tanggal.full(t.due))
        // The report at the start of each semester break: the semester's IP (IPS), kept for the Nilai page.
        if (onBreak(w.day)) {
            val s = semester(w.day)
            val key = "rapor:$s"
            // A makeup exam of this semester still to come: the report waits for it.
            if (key !in w.announced && Susulan.pending(w).none { semester(it.day) == s }) ip(w, s)?.let {
                w.vars["ips_$s"] = (it * 100).toInt()
                once(key, "Rapor semester ${s + 1}", "IP semestermu ${ipText(it)}." + if (lecturesOver(w.day)) " Itu semester terakhirmu." else " Libur sampai ${Tanggal.text(nextSemesterStart(w.day) - 1)}.")
                // Pak Seno's merit scholarship (Bab 4): IP 3,50 or more, for those who aimed for it.
                if (w.has("incar_beasiswa") && it >= SCHOLARSHIP_IP && !w.has("beasiswa_prestasi_$s")) {
                    w.flags += "beasiswa_prestasi_$s"
                    e.pay(SCHOLARSHIP, "Beasiswa prestasi Universitas Senja")
                    once("beasiswa:$s", "Beasiswa prestasi", "IP ${ipText(it)}: kamu mendapat beasiswa prestasi Rp 1.500.000.")
                }
            }
        }
        // A quiz or exam missed (not there, or later than the door): say so once, it counts as 0.
        for (q in quizzes) if (q.day <= w.day && quizKey(q) !in w.vars && (q.day < w.day || w.minutes > course(q.course).start + LATE) && q.day >= w.day - 1) {
            if ("lewat:" + q.id !in w.announced) Susulan.missed(w, q)
            once("lewat:" + q.id, q.title + " terlewat", course(q.course, q.day).name + ": kamu tidak ikut, jadi nilainya 0." + if (isExam(q)) " Pak Seno akan menghubungimu besok pagi soal ujian susulan." else "")
        }
        for (q in quizzes) if (w.day == q.day - 1)
            once("kuis:" + q.id, q.title + " besok", course(q.course, q.day).name + " pukul " + World.clockText(course(q.course).start) + ". Belajar dulu biar siap.")
    }
}
