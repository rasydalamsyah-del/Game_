package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Say

/**
 * Bab 6, "Musim angin barat" (days 71 to 91, docs/CERITA-LANJUTAN.md, from the fishing village in
 * Rudi's own game, Threads of Destiny): the sea is too rough for Ayah's boat for weeks, money from
 * home runs thin, Damar's workshop is close to shutting, Nadia needs a fee for a badminton contest,
 * and Pak Seno knows of an emergency grant. A second lie can come out (Percaya.kt): telling Ibu
 * your money is fine when your rent is late.
 */
object ChatBab6 {
    private val LIFE = setOf(Life.DONE)

    private fun d(day: Int, h: Int, m: Int = 0, all: Set<String> = emptySet(), none: Set<String> = emptySet()) =
        Cond(dayFrom = day, dayTo = day, from = h * 60 + m, all = LIFE + all, none = none)
    /** Waits over a few days until something happened (a late rent, for one). */
    private fun span(from: Int, to: Int, h: Int, all: Set<String>, none: Set<String> = emptySet()) =
        Cond(dayFrom = from, dayTo = to, from = h * 60, all = LIFE + all, none = none)

    private fun t(text: String) = Msg(false, text)
    private fun g(who: String, text: String) = Msg(false, text, from = who)

    val beats: List<Beat> = listOf(
        // ------------------------------------------------------------ Day 71, Saturday: the west wind
        Beat("ibu_b6a", "ibu", d(71, 19, all = setOf("uang_tipis")), listOf(
            t("Nak, angin barat sudah datang. Ombak tinggi, Ayah sudah seminggu tidak melaut"),
            t("Warung gorengan juga sepi, orang-orang menahan uang"),
            t("Kiriman bulan ini mungkin telat. Uangmu masih cukup?"),
        ), listOf(
            Reply("Agak tipis, Bu. Aku cari kerja tambahan.", listOf(Percaya.honest("ibu"), flag("jujur_uang")), listOf(t("Maaf ya, Nak. Jangan sampai kuliahmu keteteran"), t("Doakan Ayah ya. Dia diam saja, tapi Ibu tahu dia pusing"))),
            Reply("Masih banyak, Bu. Jangan khawatir.", Percaya.lie("ibu", "uang_ibu"), listOf(t("Syukurlah. Ibu jadi tenang"))),
        )),
        Beat("ibu_b6d", "ibu", d(71, 19, none = setOf("uang_tipis")), listOf(
            t("Nak, angin barat sudah datang. Ombak tinggi, Ayah sudah seminggu tidak melaut"),
            t("Warung gorengan juga sepi, orang-orang menahan uang"),
            t("Kiriman bulan ini mungkin telat. Uangmu masih cukup?"),
        ), listOf(
            Reply("Masih cukup, Bu. Aku juga kerja paruh waktu.", listOf(Percaya.honest("ibu")), listOf(t("Syukurlah. Hemat-hemat ya"), t("Doakan Ayah ya. Dia diam saja, tapi Ibu tahu dia pusing"))),
            Reply("Masih, Bu. Kalau perlu, aku bisa kirim sedikit.", listOf(Percaya.honest("ibu"), friend("ibu", 1)), listOf(t("Jangan. Simpan untukmu"), t("Tapi Ibu terharu, Nak"))),
        )),
        Beat("gkel_b6a", "grup_keluarga", d(72, 7), listOf(
            g("nadia", "Pagi ini laut kayak marah. Ombaknya sampai ke jalan"),
            g("ayah", "Perahu sudah Ayah ikat dua kali. Aman"),
            g("nadia", "Kak, kirim foto kota dong. Biar aku lihat yang nggak hujan"),
        ), listOf(
            Reply("Kirim foto taman kota yang cerah.", listOf(friend("nadia", 1)), listOf(g("nadia", "Wah. Kapan-kapan aku ke sana lagi"), g("ibu", "Kamu juga jaga kesehatan di kota, Nak"))),
        )),

        // ------------------------------------------------------------ Day 73, Monday: Damar's workshop
        Beat("damar_b6a", "damar", d(73, 20), listOf(
            t("Bapak bilang bengkel mungkin tutup akhir bulan"),
            t("Sejak ada bengkel besar di jalan utama, pelanggan tinggal sedikit"),
            t("Aku nggak tahu harus bagaimana. Bapak sudah 20 tahun di situ"),
        ), listOf(
            Reply("Gimana kalau buka cuci motor tiap Minggu? Aku bantu.", listOf(friend("damar", 2), flag("ide_cuci_motor")), listOf(t("Hmm... Bisa dicoba. Hari Minggu ya, hari ke-79"), t("Kamu memang dari dulu banyak ide"))),
            Reply("Kita sama, Mar. Di rumahku juga lagi susah.", listOf(friend("damar", 1)), listOf(t("Ternyata bukan cuma aku. Makasih sudah cerita juga"))),
        )),

        // ------------------------------------------------------------ Day 75, Wednesday: Nadia's contest fee
        Beat("nadia_b6a", "nadia", d(75, 16), listOf(
            t("Kak, aku lolos seleksi lomba badminton tingkat kota!"),
            t("Tapi pendaftarannya Rp 100.000. Aku nggak berani minta Ibu, lagi susah"),
        ), listOf(
            Reply("Kakak kirim. Menang ya!", listOf(Effect.Money(-100_000, "Pendaftaran lomba Nadia"), friend("nadia", 3), flag("bayar_lomba_nadia")), listOf(t("KAKAK!!! Aku janji latihan tiap sore"), t("Pelatih bilang aku punya peluang juara"))),
            Reply("Kakak juga lagi seret, Dik. Coba tanya pelatihmu soal keringanan.", listOf(friend("nadia", 1), flag("nadia_minta_pelatih")), listOf(t("Oke... aku coba tanya"))),
        )),

        // ------------------------------------------------------------ Day 78, Saturday: Ayah ashore
        Beat("ayah_b6a", "ayah", d(78, 21), listOf(
            t("Ayah sekarang bantu angkut di pasar ikan selama belum bisa melaut"),
            t("Badan pegal, tapi lumayan buat beli beras"),
            t("Jangan bilang ibumu Ayah mengeluh"),
        ), listOf(
            Reply("Rahasia aman, Yah. Jaga badan ya.", listOf(friend("ayah", 2), flag("rahasia_ayah")), listOf(t("Iya. Kamu juga"), t("Sudah, tidur sana. Besok kuliah"))),
            Reply("Ayah nggak perlu menanggung sendiri.", listOf(friend("ayah", 1)), listOf(t("Ayah tahu. Tapi itu tugas Ayah"))),
        )),

        // ------------------------------------------------------------ Day 80, Monday: an emergency grant
        Beat("seno_b6a", "seno", d(80, 10), listOf(
            t("Selamat pagi. Saya dengar dari teman kelasmu, keluargamu sedang terdampak musim angin barat."),
            t("Kampus punya beasiswa darurat untuk mahasiswa yang keluarganya kesulitan: Rp 1.000.000 sekali. Perlu surat keterangan dari desa dan esai satu halaman, paling lambat hari ke-84."),
        ), listOf(
            Reply("Saya mau mendaftar, Pak.", listOf(flag("daftar_beasiswa_darurat"), friend("seno", 1)), listOf(t("Baik. Kirim berkasnya lewat surel saya."), t("Jangan malu. Beasiswa ini memang untuk keadaan seperti ini."))),
            Reply("Biar untuk yang lebih membutuhkan, Pak.", listOf(friend("seno", 1)), listOf(t("Itu sikap yang baik. Kalau berubah pikiran, kabari saya."))),
        )),
        Beat("ibu_b6b", "ibu", span(81, 83, 9, setOf("daftar_beasiswa_darurat")), listOf(
            t("Surat keterangan dari Pak Kades sudah Ibu foto, ini ya"),
            t("Semoga dapat, Nak. Ibu doakan"),
        ), listOf(
            Reply("Makasih, Bu.", listOf(friend("ibu", 1)), listOf(t("Sama-sama"))),
        ), effects = listOf(flag("berkas_beasiswa"))),

        // ------------------------------------------------------------ Day 84 onwards: the money lie comes out if the rent was late
        Beat("ibu_b6c", "ibu", span(84, 91, 19, setOf("bohong_uang_ibu", "kos_telat_b6")), listOf(
            t("Nak, ibu kosmu menelepon Ibu. Katanya sewamu telat"),
            t("Kemarin kamu bilang uangmu masih banyak..."),
        ), listOf(
            Reply("Maaf, Bu. Aku nggak mau menambah beban.", listOf(friend("ibu", 1)), listOf(t("Kamu anak Ibu. Bebanmu juga beban Ibu. Jangan disembunyikan lagi"))),
            Reply("Sudah aku bayar kok, Bu.", emptyList(), listOf(t("Ibu cuma minta kamu jujur"))),
        ), effects = Percaya.found("ibu", "uang_ibu")),

        // ------------------------------------------------------------ Day 88, Tuesday: the grant
        Beat("seno_b6b", "seno", d(88, 10, all = setOf("berkas_beasiswa")), listOf(
            t("Kabar baik. Beasiswa daruratmu disetujui. Dananya sudah masuk."),
            t("Gunakan untuk kebutuhan kuliah dan hidupmu. Semangat."),
        ), listOf(
            Reply("Terima kasih banyak, Pak.", listOf(friend("seno", 1)), listOf(t("Sama-sama. Kamu yang berusaha."), t("Kalau butuh bicara soal kuliah atau keluarga, ruangan saya terbuka."))),
        ), effects = listOf(Effect.Money(1_000_000, "Beasiswa darurat Universitas Senja"), flag("beasiswa_darurat"))),

        // ------------------------------------------------------------ Day 91, Friday: the wind drops
        Beat("gkel_b6b", "grup_keluarga", d(91, 6), listOf(
            g("ayah", "Laut sudah tenang. Pagi ini Ayah melaut lagi"),
            g("nadia", "AYAH PULANG BAWA CUMI!!"),
            g("ibu", "Alhamdulillah. Terima kasih sudah kuat, semuanya"),
        ), listOf(
            Reply("Alhamdulillah. Hati-hati, Yah.", listOf(friend("ayah", 1), friend("ibu", 1)), listOf(g("ayah", "Iya. Kamu juga di kota"), g("nadia", "Nanti cuminya aku foto buat Kakak"))),
        ), effects = listOf(flag("bab6_selesai"))),
    )

    val scenes = listOf(
        Scene("cuci_motor", "Cuci motor di bengkel", Cond(dayFrom = 79, dayTo = 79, from = 8 * 60, until = 15 * 60, at = "lapangan", all = LIFE + setOf("ide_cuci_motor")), listOf(
            Say("", "Di depan bengkel, Damar sudah memasang spanduk dari kardus: CUCI MOTOR Rp 10.000."),
            Say("Damar", "Kalau sampai siang nggak ada yang datang, kita cuci motor sendiri saja.", Mood.SENYUM),
            Say("", "Motor pertama datang pukul sembilan. Lalu dua, lalu lima. Bapak Damar keluar membawa teh, matanya basah."),
            Choose(listOf(
                Option("\"Minggu depan kita buka lagi, Mar.\"", listOf(friend("damar", 2), flag("bengkel_bertahan")), listOf(
                    Say("Damar", "Iya. Bengkel ini belum selesai.", Mood.SENYUM))),
                Option("Menyerahkan bagian uangmu untuk bengkel", listOf(friend("damar", 3), flag("bengkel_bertahan")), listOf(
                    Say("Damar", "Nggak usah... Tapi makasih. Aku nggak akan lupa.", Mood.SEDIH))),
            )),
        ), effects = listOf(Effect.Money(40_000, "Cuci motor di bengkel Damar"), Effect.Need(Needs.ENERGI, -15))),
    )

    val calendar = listOf(
        CalEvent(79, "08.00", "Cuci motor bersama Damar di bengkel", Cond(all = LIFE + setOf("ide_cuci_motor")), open = "map:lapangan"),
        CalEvent(84, "23.00", "Batas berkas beasiswa darurat", Cond(all = LIFE + setOf("daftar_beasiswa_darurat"))),
    )
}
