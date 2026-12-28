package com.rudi.game.story

import com.rudi.game.story.Line.Say

/**
 * Kelompok 3 studying together before UAS, three times (years one and two). The group chat asks on Saturday;
 * a yes is a promise for Sunday 09.00 at Kafe Lentera, and only coming counts: Akademik, closeness and the
 * first two exams of the week ready. Not coming gets one message from the group, and a little less closeness.
 */
object BelajarBareng {
    /** The Saturdays the group asks (ChatBab7 gk3_b7a, ChatSem2b gk3_s2b, ChatSem3 gk3_s3a). */
    val ASKS = listOf(106, 246, 386)
    const val PLACE = "kafe"
    const val FROM = 9 * 60
    const val UNTIL = 12 * 60

    fun promise(ask: Int) = "belajar_bareng_janji_$ask"
    fun came(ask: Int) = "belajar_bareng_datang_$ask"

    private fun g(who: String, text: String) = Msg(false, text, from = who)

    /** The yes in the group chat: only the promise (and the reminder in Kalender). */
    fun yes(ask: Int): List<Effect> = listOf(flag(promise(ask)))

    private val talk = listOf(
        listOf(
            Say("", "Kafe Lentera baru buka. Nayla sudah menguasai meja panjang di dekat jendela, ringkasannya disusun rapi per mata kuliah."),
            Say("Nayla", "Statistika dulu, karena Senin pagi. Gilang, jelaskan lagi soal peluang yang kemarin.", Mood.SENYUM),
            Say("Gilang", "Siap, Bu Guru. Jadi kalau dua dadu dilempar..."),
            Say("Fikri", "Aku pesan es teh empat. Ini investasi."),
            Say("", "Tiga jam lewat tanpa terasa. Di halaman terakhir ringkasan Nayla, ada gambar kecil empat orang dan tulisan \"Kelompok 3 lulus\"."),
        ),
        listOf(
            Say("", "Meja yang sama di Kafe Lentera, setahun kemudian. Ringkasan Nayla kali ini penuh gambar panah dan bintang."),
            Say("Fikri", "Ini belajar terakhir kita di tahun pertama. Jangan ada yang bikin aku sedih."),
            Say("Gilang", "Aku yang menjelaskan regresi hari ini. Tolong catat sejarah ini.", Mood.SENYUM),
            Say("Nayla", "Sudah aku catat. Halaman tiga, pojok kanan."),
            Say("", "Kalian mengerjakan soal latihan sampai pelayan menyalakan lampu gantung kuning, padahal masih siang."),
        ),
        listOf(
            Say("", "Kafe Lentera, meja panjang dekat jendela. Tradisi Kelompok 3, edisi ketiga."),
            Say("Gilang", "Hari ini aku tutornya. Soal latihan sudah aku cetak, lengkap dengan kunci di halaman belakang."),
            Say("Fikri", "Jangan intip kuncinya. Aku lihat lho.", Mood.SENYUM),
            Say("Nayla", "Ringkasan bergambar edisi ketiga. Aku tambahkan kucing di setiap bab, supaya kalian mau membaca."),
            Say("", "Kalian pulang menjelang siang dengan kepala penuh rumus dan perut penuh roti bakar."),
        ),
    )

    /** The first two exams of exam week (Monday and Tuesday), made ready by a morning together. */
    private fun ready(ask: Int): List<Effect> = Campus.quizzes.filter { Campus.isExam(it) && it.day in ask + 2..ask + 3 }.map { flag("siap_" + it.id) }

    val scenes: List<Scene> = ASKS.mapIndexed { i, ask ->
        Scene("belajar_bareng_$ask", "Belajar bareng Kelompok 3", Cond(dayFrom = ask + 1, dayTo = ask + 1, from = FROM, until = UNTIL, at = PLACE,
            all = setOf(promise(ask)), none = setOf(came(ask))), talk[i],
            effects = listOf(flag(came(ask)), Effect.Var(Campus.AKADEMIK, 2), friend("nayla", 1), friend("fikri", 1), friend("gilang", 1),
                Effect.Need(Needs.ENERGI, -8), Effect.Need(Needs.WARAS, 4), Effect.Time(2 * 60 + 30)) + ready(ask))
    }

    val beats: List<Beat> = ASKS.map { ask ->
        Beat("belajar_bareng_absen_$ask", "grup_kelompok", Cond(dayFrom = ask + 1, dayTo = ask + 1, from = UNTIL + 15, all = setOf(promise(ask)), none = setOf(came(ask))), listOf(
            g("nayla", "Kamu nggak jadi datang? Kami tunggu sampai jam 12 tadi"),
            g("fikri", "Ringkasannya aku foto, nanti aku kirim. Semangat buat besok"),
        ), listOf(
            Reply("Maaf, aku nggak jadi datang. Makasih ringkasannya.", listOf(friend("nayla", -1), friend("gilang", -1)), listOf(g("nayla", "Nggak apa-apa. Lain kali ya"))),
        ))
    }

    val calendar: List<CalEvent> = ASKS.map { ask ->
        CalEvent(ask + 1, "09.00", "Belajar UAS bareng Kelompok 3 di Kafe Lentera", Cond(all = setOf(promise(ask)), none = setOf(came(ask))), open = "map:$PLACE")
    }
}
