package com.rudi.game.story

/**
 * Surel as the campus's and the wallet's notice board: dated official news made from the game's own
 * schedules (Campus, Skripsi, Pay), not written one by one. A semester sends KRS, the UTS and UAS
 * timetables and the grades; a graduate gets the wedding-style invitation to the ceremony; a month with
 * wages gets its payslip from Pay. Each is two or three sentences with a way into Kuliah or Pay, and they
 * fall at most twice in a week. Each arrives only while it is still news (a timetable before its exams are
 * over) and, once arrived, stays in the inbox. Also here: Ibu's word on the morning of Idul Fitri about the fast.
 */
object Surel {
    private const val AKADEMIK = "Bagian Akademik"
    private const val AKADEMIK_MAIL = "akademik@unsenja.sj"
    private val LIFE = setOf(Life.DONE)
    private val STUDENT = setOf("lulus")

    /** Wages of a calendar month, counted as they are paid (Engine.pay), so the slip never depends on old Pay lines. */
    fun monthKey(day: Int): Int = Tanggal.of(day).let { it.third * 12 + it.second - 1 }
    fun wageVar(key: Int) = "gaji_bulan_$key"
    fun shiftVar(key: Int) = "sif_bulan_$key"
    fun countWage(w: World, amount: Long) {
        val k = monthKey(w.day)
        w.vars[wageVar(k)] = w.v(wageVar(k)) + (amount / 1000).toInt()   // in thousands, so an Int holds years of pay
        w.vars[shiftVar(k)] = w.v(shiftVar(k)) + 1
    }

    private fun semesterMails(): List<Mail> = (0 until Campus.SEMESTERS).flatMap { s ->
        val base = s * Campus.SEMESTER
        val n = s + 1
        val out = ArrayList<Mail>()
        // KRS from the second semester on (the first one starts with the story itself).
        if (s > 0) out += Mail("surel_krs_$n", AKADEMIK, AKADEMIK_MAIL, "KRS semester $n sudah dibuka",
            "Kartu Rencana Studi semester $n sudah terisi sesuai paket mata kuliahmu. Jadwal, tugas dan kuis ada di aplikasi Kuliah. Kuliah mulai {tgl:${base + Campus.FIRST_DAY}}.",
            Cond(dayFrom = base + 1, dayTo = base + Campus.FIRST_DAY + 7, all = LIFE, none = STUDENT), open = Campus.APP)
        out += Mail("surel_uts_$n", AKADEMIK, AKADEMIK_MAIL, "Jadwal UTS semester $n",
            "UTS semester $n berlangsung {tg:${base + Campus.UTS_WEEK}} sampai {tg:${base + Campus.UTS_WEEK + 6}}. Setiap mata kuliah diujikan di hari kuliahnya. Belajar di perpustakaan sehari sebelumnya membantu nilaimu.",
            Cond(dayFrom = base + Campus.UTS_WEEK - 6, dayTo = base + Campus.UTS_WEEK + 6, all = LIFE, none = STUDENT), open = Campus.APP)
        out += Mail("surel_uas_$n", AKADEMIK, AKADEMIK_MAIL, "Jadwal UAS semester $n",
            "UAS semester $n berlangsung {tg:${base + Campus.UAS_WEEK}} sampai {tg:${base + Campus.UAS_WEEK + 6}}. Ujian yang terlewat bisa ditanyakan ke Pak Seno untuk ujian susulan.",
            Cond(dayFrom = base + Campus.UAS_WEEK - 6, dayTo = base + Campus.UAS_WEEK + 6, all = LIFE, none = STUDENT), open = Campus.APP)
        out += Mail("surel_nilai_$n", AKADEMIK, AKADEMIK_MAIL, "Nilai semester $n sudah keluar",
            "", Cond(dayFrom = base + Campus.LECTURE_END + 1, dayTo = base + Campus.SEMESTER, all = LIFE, none = STUDENT), open = Campus.APP,
            live = { w ->
                val ip = Campus.ip(w, s)
                if (ip == null) "Nilai semester $n sudah keluar. Rinciannya ada di aplikasi Kuliah."
                else "Nilai semester $n sudah keluar. IP semestermu ${Campus.ipText(ip)}." +
                    // Only when the scholarship was actually paid (you signed up with Pak Seno, Campus.tick).
                    (if (w.has("beasiswa_prestasi_$s")) " Selamat, beasiswa prestasi ${Kos.rp(Campus.SCHOLARSHIP)} sudah masuk ke Pay." else "") +
                    " Rincian nilai per mata kuliah ada di aplikasi Kuliah."
            })
        out
    }

    /** The invitation to the ceremony that is yours (Skripsi.ceremony): the first after you passed. */
    private fun wisudaMails(): List<Mail> = Skripsi.WISUDA_DAYS.map { c ->
        Mail("surel_wisuda_$c", AKADEMIK, AKADEMIK_MAIL, "Undangan wisuda Universitas Senja",
            "Selamat, kamu dinyatakan lulus. Wisuda berlangsung {tgl:$c} pukul 07.00 di aula Universitas Senja. Toga dibagikan di pintu aula pagi itu, dan keluarga boleh ikut masuk ke aula.",
            Cond(dayFrom = c - 14, dayTo = c, all = LIFE + setOf("lulus")), open = "calendar",
            show = { w -> Skripsi.ceremony(w) == c })
    }

    /** First days of each calendar month after Bab 1: a payslip for the month before, when there were wages. */
    private fun slipMails(busy: List<Int>): List<Mail> = (World.LAST_DAY + 1..Life.LIVED_DAYS).filter { d -> Tanggal.datesOf(d).any { it.first == 1 } }.map { first ->
        // On the first of the month, or a few days on when the campus has just written, so no week gets three.
        val d = (first..first + 9).firstOrNull { c -> busy.none { kotlin.math.abs(it - c) <= 3 } } ?: first
        val key = monthKey(first) - 1
        val month = Tanggal.MONTHS[key.mod(12)]
        Mail("surel_slip_$key", "Pay", "laporan@pay.sj", "Slip gaji $month",
            "", Cond(dayFrom = d, dayTo = d + 20, all = LIFE), open = "pay",
            live = { w -> "Ringkasan gaji $month: ${w.v(shiftVar(key))} kali kerja, total ${Kos.rp(w.v(wageVar(key)) * 1000L)}. Rincian setiap pembayaran dan ringkasan bulan lalu ada di aplikasi Pay." },
            show = { w -> w.v(wageVar(key)) > 0 })
    }

    val mails: List<Mail> by lazy {
        val campus = semesterMails() + wisudaMails()
        campus + slipMails(campus.map { it.cond.dayFrom }) + exchangeMail
    }

    /**
     * The "Menyusul" ending (bab1_akhir_susul): the exchange papers Kak Dita sent come back in the first
     * break. Two places went to final-year students; the answer is honest and closes the promise (AiraJauh).
     */
    private val exchangeMail = listOf(Mail("surel_pertukaran", "Kantor Kerja Sama", "kerjasama@unsenja.sj", "Hasil seleksi pertukaran mahasiswa ke Kota Pelabuhan",
        "Terima kasih sudah mendaftar program pertukaran satu semester ke Universitas Pelabuhan. Tahun ini hanya ada dua tempat, dan keduanya diberikan kepada mahasiswa tingkat akhir yang sedang meneliti di sana. Berkasmu lengkap dan dinilai baik, tetapi belum bisa kami terima. Program ini hanya dibuka sekali setahun dan tidak dibuka lagi untuk angkatanmu. Kami doakan kuliahmu lancar di Kota Senja.",
        Cond(dayFrom = 120, from = 9 * 60, all = setOf(Life.DONE, "bab1_akhir_susul"))))

    // ------------------------------------------------------------- Idul Fitri

    /** Days of this Ramadan held to magrib (Puasa.check counts them). */
    fun fastVar(r: Tanggal.Ramadan) = "puasa_ramadan_${r.start}"
    fun fastedFlag(r: Tanggal.Ramadan) = "puasa_pernah_${r.start}"
    /** Woke at home in Tanjung Lentera on the day of Idul Fitri (Engine sets it when a night away lands on it). */
    fun homeFlag(r: Tanggal.Ramadan) = "lebaran_di_rumah_${r.start}"

    private fun t(text: String) = Msg(false, text)

    /**
     * The evening of Idul Fitri, at home or in the city: Ibu names the days of fasting held, warmly, or,
     * for one who didn't fast, says only that she's proud you look after yourself. Never a reproach.
     */
    val beats: List<Beat> by lazy {
        Tanggal.ramadans.filter { it.lebaran <= Life.LIVED_DAYS }.flatMap { r ->
            // In the city: the evening of Idul Fitri (or the next, if the day was spent elsewhere).
            val at = Cond(dayFrom = r.lebaran, dayTo = r.lebaran + 1, from = 20 * 60 + 30, all = LIFE + setOf(fastedFlag(r)), none = setOf(homeFlag(r)))
            // Home for Lebaran: the mudik scene skips to the day after; Ibu writes once you're back in your room.
            val back = Cond(dayFrom = r.lebaran, dayTo = r.lebaran + 3, from = 20 * 60 + 30, all = LIFE + setOf(homeFlag(r), fastedFlag(r)))
            listOf(
                Beat("ibu_idulfitri_pulang_puasa_${r.start}", "ibu", back, listOf(
                    t("Nak, sudah sampai kos? Terima kasih sudah pulang Lebaran ini."),
                    t("Tadi di rumah Ibu lupa bilang: puasamu tuntas {var:${fastVar(r)}} hari bulan ini. Ibu bangga sekali."),
                    t("Ayah dari tadi bilang rumah jadi sepi lagi."),
                ), listOf(
                    Reply("Sudah, Bu. Opor Ibu masih terasa sampai sekarang.", listOf(Effect.Var("ibu", 1)), listOf(t("Nanti Ibu kirim resepnya. Masak sendiri di kos, ya"), t("Ketupatnya juga masih ada, Nadia simpan buat kamu"))),
                    Reply("Terima kasih, Bu. Doakan tahun depan lancar lagi.", listOf(Effect.Var("ibu", 1)), listOf(t("Ibu selalu doakan, Nak"), t("Istirahat ya. Besok sudah kerja lagi"))),
                )),
                Beat("ibu_idulfitri_pulang_${r.start}", "ibu", back.copy(all = LIFE + setOf(homeFlag(r)), none = setOf(fastedFlag(r))), listOf(
                    t("Nak, sudah sampai kos? Terima kasih sudah pulang Lebaran ini."),
                    t("Ibu bangga kamu jaga diri di kota. Makan yang cukup, tidur yang cukup, ya."),
                    t("Ayah dari tadi bilang rumah jadi sepi lagi."),
                ), listOf(
                    Reply("Sudah, Bu. Kangen rumah lagi.", listOf(Effect.Var("ibu", 1)), listOf(t("Rumah selalu menunggumu, Nak"), t("Ketupatnya masih ada, Nadia simpan buat kamu"))),
                )),
                Beat("ibu_idulfitri_puasa_${r.start}", "ibu", at, listOf(
                    t("Nak, tadi Ibu lupa bilang. Selamat Idul Fitri, mohon maaf lahir dan batin."),
                    t("Ibu dengar puasamu tuntas {var:${fastVar(r)}} hari bulan ini. Ibu bangga sekali."),
                    t("Di sini opornya habis sebelum zuhur. Nadia nambah tiga kali."),
                ), listOf(
                    Reply("Mohon maaf lahir dan batin juga, Bu. Kangen masakan Ibu.", listOf(Effect.Var("ibu", 1)), listOf(t("Ibu juga kangen. Nanti Ibu bungkuskan rendang kalau kamu pulang"), t("Jaga kesehatan, ya"))),
                    Reply("Terima kasih, Bu. Doakan tahun depan lancar lagi.", listOf(Effect.Var("ibu", 1)), listOf(t("Ibu selalu doakan, Nak"), t("Istirahat ya. Besok sudah kerja lagi"))),
                )),
                Beat("ibu_idulfitri_${r.start}", "ibu", at.copy(all = LIFE, none = setOf(fastedFlag(r), homeFlag(r))), listOf(
                    t("Nak, tadi Ibu lupa bilang. Selamat Idul Fitri, mohon maaf lahir dan batin."),
                    t("Ibu bangga kamu jaga diri di kota. Makan yang cukup, tidur yang cukup, ya."),
                    t("Di sini opornya habis sebelum zuhur. Nadia nambah tiga kali."),
                ), listOf(
                    Reply("Mohon maaf lahir dan batin juga, Bu. Kangen Ibu.", listOf(Effect.Var("ibu", 1)), listOf(t("Ibu juga kangen. Telepon Ibu kapan-kapan, ya"), t("Ayah titip salam"))),
                )),
            )
        }
    }
}
