package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Say

/**
 * Semester two, second half (docs/CERITA-LANJUTAN.md): Bab 12 "Mesin perahu" (days 197 to 231),
 * Bab 13 "UAS kedua" (232 to 252) and Bab 14 "Setahun di Kota Senja" (253 to 280). Ayah's boat
 * engine breaks and Damar, who studies mechanical engineering, can mend it; Nadia plays the
 * provincial badminton final in the city; Reza's band plays its first show; the second finals
 * run days 248 to 252; and a year after you arrived, the family and friends look back.
 */
object ChatSem2b {
    private val LIFE = setOf(Life.DONE)

    private fun d(day: Int, h: Int, m: Int = 0, all: Set<String> = emptySet(), none: Set<String> = emptySet()) =
        Cond(dayFrom = day, dayTo = day, from = h * 60 + m, all = LIFE + all, none = none)

    private fun t(text: String) = Msg(false, text)
    private fun g(who: String, text: String) = Msg(false, text, from = who)

    val beats: List<Beat> = listOf(
        // ------------------------------------------------------------ Bab 12. Day 197, Saturday: the engine
        Beat("ibu_s2a", "ibu", d(197, 9), listOf(
            t("Nak, mesin perahu Ayah mati di tengah laut kemarin. Untung ditarik perahu Pak Karta"),
            t("Kata bengkel kapal, perbaikannya Rp 1.200.000. Ayah mau pinjam ke juragan, bunganya besar"),
            t("Ibu cuma cerita. Jangan dipikirkan, kuliah saja"),
        ), listOf(
            Reply("Bu, aku cari teman yang paham mesin dulu.", listOf(friend("ibu", 1), flag("tanya_damar_mesin"), Percaya.honest("ibu")), listOf(t("Oh ya? Kalau bisa, Ayah pasti lega"), t("Tapi jangan merepotkan temanmu ya"))),
            Reply("Aku kirim tabunganku Rp 500.000, Bu.", listOf(friend("ibu", 2), friend("ayah", 1), Effect.Money(-500_000, "Bantu perbaikan mesin perahu Ayah"), flag("kirim_mesin")), listOf(t("Ya Allah, Nak... Itu uang makanmu"), t("Ayah pasti menangis kalau tahu. Terima kasih"))),
            Reply("Jangan pinjam ke juragan, Bu. Nanti kita cari jalan.", listOf(friend("ibu", 1)), listOf(t("Iya. Ibu bilang ke Ayah"), t("Doakan ya"))),
        )),
        Beat("damar_s2b", "damar", d(199, 19, all = setOf("tanya_damar_mesin")), listOf(
            t("Ibumu cerita ke ibuku soal mesin perahu ayahmu. Ibu-ibu kita masih saling telepon ternyata"),
            t("Mesinnya diesel kecil, kan"),
            t("Kemungkinan cuma pompa injeksi atau ring piston. Kalau ganti onderdil saja paling Rp 300.000"),
            t("Sabtu, hari ke-204, aku ikut ke desamu. Bawa kunci-kunci dari bengkel Bapak"),
        ), listOf(
            Reply("Serius, Mar? Aku traktir tiket keretanya.", listOf(friend("damar", 3), flag("damar_ke_desa")), listOf(t("Tiket boleh. Makan siang dari ibumu juga boleh"), t("Jam 6 pagi di stasiun ya"))),
        ), effects = listOf(unlock("contact:damar"))),

        // ------------------------------------------------------------ Day 206, Monday: Nadia's final
        Beat("nadia_s2a", "nadia", d(206, 17), listOf(
            t("KAK! Aku juara 2 tingkat kabupaten!"),
            t("Aku masuk final tingkat provinsi. Tempatnya di Kota Senja, Sabtu, hari ke-211, di Lapangan Kota"),
            t("Kakak datang nonton ya? Ayah sama Ibu juga datang"),
        ), listOf(
            Reply("Pasti datang! Kakak yang paling keras teriak.", listOf(friend("nadia", 2), flag("nonton_nadia")), listOf(t("Jangan malu-maluin ya, Kak"), t("Hehe. Aku tunggu"))),
            Reply("Kakak usahakan, Dik. Semangat!", listOf(friend("nadia", 1)), listOf(t("Usahakan itu artinya iya ya"), t("Aku tunggu"))),
        )),

        // ------------------------------------------------------------ Day 216, Thursday: the band's first show
        Beat("reza_s2b", "reza", d(216, 20), listOf(
            t("Senja Akustik dapat tawaran main di Kafe Lentera. Sabtu, hari ke-218, jam 7 malam"),
            t("Tiga lagu. Aku sudah gemetar dari sekarang"),
            t("Datang ya. Kalau kamu di depan, aku lebih tenang"),
        ), listOf(
            Reply("Aku datang, di barisan paling depan.", listOf(friend("reza", 2), flag("nonton_band")), listOf(t("Oke. Jangan rekam kalau aku salah"), t("Rekam kalau bagus"))),
            Reply("Semangat, Rez. Kalau sempat aku mampir.", listOf(friend("reza", 1)), listOf(t("Oke"), t("Makasih"))),
        )),

        // ------------------------------------------------------------ Day 225, Saturday: Nayla homesick
        Beat("nayla_s2a", "nayla", d(225, 21), listOf(
            t("Aku kangen rumah. Kangen banget"),
            t("Kadang aku mikir, kenapa aku jauh-jauh ke kota. Di desa aku bisa bantu Ibu jualan"),
            t("Kamu pernah mikir begitu juga?"),
        ), listOf(
            Reply("Pernah. Aku bahkan mimpi jadi nelayan. Tapi aku memilih di sini, dan kamu juga.", listOf(friend("nayla", 2), Percaya.honest("nayla")), listOf(t("Kamu mimpi juga? Berarti aku nggak aneh"), t("Makasih. Aku tidur dulu. Besok masuk kelas"))),
            Reply("Telepon ibumu sekarang, Nay. Pasti beliau juga kangen.", listOf(friend("nayla", 1)), listOf(t("Iya. Aku telepon"), t("Makasih ya"))),
        )),

        // ------------------------------------------------------------ Bab 13. Day 232, Saturday: the second finals
        Beat("seno_s2c", "seno", d(232, 9), listOf(
            t("Jadwal UAS semester dua: Senin sampai Jumat, hari ke-248 sampai 252."),
            t("Setelah itu libur. Satu tahun pertama kalian selesai."),
            t("Beasiswa prestasi berlaku lagi untuk IP 3,50 ke atas, bagi yang mengincarnya."),
        ), listOf(
            Reply("Terima kasih, Pak. Saya siapkan.", listOf(friend("seno", 1)), listOf(t("Semester ini kamu lebih rapi. Teruskan."), t("Semangat."))),
        )),
        Beat("gk3_s2b", "grup_kelompok", d(246, 10), listOf(
            g("fikri", "Belajar terakhir sebelum UAS, perpustakaan kota, jam 9?"),
            g("gilang", "Aku datang. Aku sekarang orang yang belajar"),
            g("nayla", "Aku bawa ringkasan. Kali ini ada gambarnya juga"),
        ), listOf(
            Reply("Datang! Kelompok 3 terakhir di tahun pertama.", listOf(friend("nayla", 1), friend("fikri", 1), friend("gilang", 1), Effect.Var(Campus.AKADEMIK, 2)), listOf(g("fikri", "Jangan bikin aku sedih dulu"), g("gilang", "Tahun depan kita masih sekelompok, kan?"))),
            Reply("Aku belajar sendiri kali ini. Semangat semua!", emptyList(), listOf(g("nayla", "Semangat juga!"), g("gilang", "Jangan lupa makan"))),
        )),

        // ------------------------------------------------------------ Bab 14. Day 255, Monday: home for the break
        Beat("ibu_s2b", "ibu", d(255, 10), listOf(
            t("Nak, sudah setahun kamu di kota. Cepat sekali"),
            t("Libur ini pulang, ya. Ayah mau ajak melaut pakai mesin yang sudah diperbaiki"),
            t("Nadia sudah pasang mendalinya di dinding kamarmu"),
        ), listOf(
            Reply("Iya, Bu. Aku pulang.", listOf(friend("ibu", 2), flag("pulang_libur2")), listOf(t("Ibu masak opor dan ikan bakar"), t("Kabari keretanya ya"))),
            Reply("Aku pulang setelah sif kerja selesai, Bu.", listOf(friend("ibu", 1), flag("pulang_libur2")), listOf(t("Iya. Jaga badan"), t("Ibu tunggu"))),
        )),

        // ------------------------------------------------------------ Day 260, Saturday: the mango tree flowers
        Beat("wulan_s2b", "wulan", d(260, 9, all = setOf("mangga_ditanam")), listOf(
            t("Kamu nggak akan percaya"),
            t("Pohon mangga kita berbunga! Kecil-kecil, putih kekuningan"),
            t("Kata penjaga sekolah, mungkin belum jadi buah tahun ini. Tapi tetap saja"),
        ), listOf(
            Reply("Setahun lalu masih bibit sekecil jari. Kita lihat bareng ya.", listOf(friend("wulan", 2)), listOf(t("Ayo. Aku bawa kamera Salsa"), t("Eh, pinjam dulu maksudnya"))),
        )),

        // ------------------------------------------------------------ Day 267, Saturday: a year in the city
        Beat("gkelas_s2b", "grup_kelas", d(267, 17), listOf(
            g("salsa", "Tahu nggak, setahun lalu kita belum saling kenal"),
            g("putri", "Setahun lalu aku belum berani bilang tidak ke Ayah"),
            g("reza", "Setahun lalu aku belum pernah main di depan orang"),
            g("gilang", "Setahun lalu Statistika-ku 41. Rahasia, jangan disebar"),
        ), listOf(
            Reply("Setahun lalu aku baru turun dari kereta desa. Makasih, semuanya.", listOf(friend("salsa", 1), friend("putri", 1), friend("reza", 1), friend("gilang", 1)), listOf(g("salsa", "Nanti malam ke Bukit Senja? Foto satu kelas"), g("fikri", "Aku bawa termos teh"))),
        ), effects = listOf(flag("ke_bukit_setahun"))),

        // ------------------------------------------------------------ Day 280, Friday: the night before year two
        Beat("gkel_s2a", "grup_keluarga", d(280, 19, all = setOf("mesin_diperbaiki")), listOf(
            g("nadia", "Kak, besok tahun kedua kuliah ya"),
            g("ayah", "Lentera Kecil sekarang paling kencang di desa. Berkat temanmu"),
            g("ibu", "Setahun lalu Ibu menangis di stasiun. Sekarang Ibu bangga"),
            g("nadia", "Aku juga mau kuliah di kota nanti"),
        ), listOf(
            Reply("Kita sama-sama sampai sejauh ini. Aku sayang kalian.", listOf(friend("ibu", 1), friend("ayah", 1), friend("nadia", 1)), listOf(g("ayah", "Ayah juga."), g("nadia", "Kakak lebay. Tapi aku juga"))),
        ), effects = listOf(flag("tahun1_selesai"))),
        Beat("gkel_s2b", "grup_keluarga", d(280, 19, all = setOf("kirim_mesin"), none = setOf("mesin_diperbaiki")), listOf(
            g("nadia", "Kak, besok tahun kedua kuliah ya"),
            g("ayah", "Mesin perahu sudah jalan lagi. Berkat kirimanmu, Ayah tidak jadi pinjam ke juragan"),
            g("ibu", "Setahun lalu Ibu menangis di stasiun. Sekarang Ibu bangga"),
            g("nadia", "Aku juga mau kuliah di kota nanti"),
        ), listOf(
            Reply("Kita sama-sama sampai sejauh ini. Aku sayang kalian.", listOf(friend("ibu", 1), friend("ayah", 1), friend("nadia", 1)), listOf(g("ayah", "Ayah juga."), g("nadia", "Kakak lebay. Tapi aku juga"))),
        ), effects = listOf(flag("tahun1_selesai"))),
        Beat("gkel_s2c", "grup_keluarga", d(280, 19, none = setOf("mesin_diperbaiki", "kirim_mesin")), listOf(
            g("nadia", "Kak, besok tahun kedua kuliah ya"),
            g("ayah", "Mesin perahu sudah jalan lagi. Ayah cicil pelan-pelan, tidak ke juragan"),
            g("ibu", "Setahun lalu Ibu menangis di stasiun. Sekarang Ibu bangga"),
            g("nadia", "Aku juga mau kuliah di kota nanti"),
        ), listOf(
            Reply("Kita sama-sama sampai sejauh ini. Aku sayang kalian.", listOf(friend("ibu", 1), friend("ayah", 1), friend("nadia", 1)), listOf(g("ayah", "Ayah juga."), g("nadia", "Kakak lebay. Tapi aku juga"))),
        ), effects = listOf(flag("tahun1_selesai"))),
    )

    val scenes = listOf(
        Scene("mesin_perahu", "Ke desa bersama Damar", Cond(dayFrom = 204, dayTo = 204, from = 5 * 60 + 30, until = 9 * 60, at = "stasiun", all = LIFE + setOf("damar_ke_desa")), listOf(
            Say("", "Damar tidur sepanjang perjalanan, memeluk tas berisi kunci-kunci. Ia baru bangun ketika bau garam masuk lewat jendela."),
            Say("", "Di dermaga, Ayah berdiri di samping Lentera Kecil. Ia menatap Damar ragu, lalu menyalaminya erat."),
            Say("Damar", "Permisi, Pak. Boleh saya buka mesinnya?", Mood.SENYUM),
            Say("", "Dua jam kemudian, tangan Damar hitam oleh oli. Ayah ikut jongkok di sampingnya, menyerahkan kunci tanpa diminta."),
            Say("", "Mesin terbatuk, lalu menyala. Suaranya halus. Ayah tertawa, keras sekali, seperti yang jarang kamu dengar."),
            Say("Ayah", "Anak kota ternyata bisa juga.", Mood.SENYUM),
            Choose(listOf(
                Option("Membayar onderdil dari tabunganmu (Rp 300.000)", listOf(Effect.Money(-300_000, "Onderdil mesin perahu Ayah"), friend("ayah", 2), flag("bayar_onderdil")), listOf(
                    Say("Ayah", "Simpan uangmu... Ah, kamu memang keras kepala seperti ibumu.", Mood.SENYUM))),
                Option("Membiarkan Ayah membayar onderdilnya", listOf(friend("ayah", 1)), listOf(
                    Say("Ayah", "Ini urusan Ayah. Kamu sudah bawa orang yang tepat.", Mood.SENYUM))),
            )),
            Say("", "Sore itu Ibu menyuguhkan ikan bakar. Damar makan tiga piring dan tidak berhenti memuji sambalnya."),
            Say("", "Kereta malam membawa kalian kembali ke Stasiun Senja. Damar tertidur lagi, kali ini sambil tersenyum."),
        ), effects = listOf(friend("damar", 2), Effect.Money(-80_000, "Tiket kereta dua orang"), Effect.Time(14 * 60), flag("mesin_diperbaiki"))),
        Scene("final_nadia", "Final lomba Nadia", Cond(dayFrom = 211, dayTo = 211, from = 8 * 60, until = 14 * 60, at = "lapangan", all = LIFE + setOf("nonton_nadia")), listOf(
            Say("", "Lapangan Kota dipasangi tenda dan jaring badminton. Nadia memakai kaus biru dengan nomor punggung yang kebesaran."),
            Say("", "Set pertama kalah. Set kedua menang tipis. Di set ketiga, kamu berteriak sampai suaramu habis, dan Ayah ikut berdiri."),
            Say("", "Nadia kalah dua angka. Ia menangis di pelukan Ibu, lalu berlari ke arahmu."),
            Say("Nadia", "Kak, aku juara 2 provinsi! Aku kalah, tapi aku juara 2!", Mood.SENYUM),
        ), effects = listOf(friend("nadia", 3), flag("nadia_juara_provinsi"))),
        Scene("band_pertama", "Senja Akustik", Cond(dayFrom = 218, dayTo = 218, from = 18 * 60 + 30, until = 22 * 60, at = "kafe", all = LIFE + setOf("nonton_band")), listOf(
            Say("", "Kafe Lentera penuh. Gilang menepuk kajon terlalu keras di lagu pertama, dan Reza menatapmu sebentar."),
            Say("", "Lagu kedua lebih tenang. Di lagu ketiga, seisi kafe ikut bernyanyi bagian refrainnya."),
            Say("Reza", "Terima kasih. Lagu terakhir tadi... kami tulis sendiri.", Mood.SENYUM),
            Say("", "Pemilik kafe mengajak mereka main lagi bulan depan."),
        ), effects = listOf(friend("reza", 2), friend("gilang", 1), flag("band_main"))),
        Scene("bukit_setahun", "Setahun di Bukit Senja", Cond(dayFrom = 267, dayTo = 267, from = 18 * 60, until = 22 * 60, at = "bukit", all = LIFE + setOf("ke_bukit_setahun")), listOf(
            Say("", "Hampir satu kelas naik ke Bukit Senja. Fikri benar-benar membawa termos teh."),
            Say("", "Dari atas, lampu kota menyala satu-satu, sama seperti malam festival setahun lalu."),
            Say("Salsa", "Semuanya merapat! Satu, dua...", Mood.SENYUM),
            Say("", "Di foto itu, kamu berdiri di tengah. Kamu baru sadar: kota ini bukan lagi kota asing."),
        ), effects = listOf(flag("foto_setahun"), Effect.Need(Needs.WARAS, 20))),
    )

    val calendar = listOf(
        CalEvent(204, "06.00", "Ke desa bersama Damar memperbaiki mesin perahu", Cond(all = LIFE + setOf("damar_ke_desa")), open = "map:stasiun"),
        CalEvent(211, "08.00", "Final lomba badminton Nadia di Lapangan Kota", Cond(all = LIFE + setOf("nonton_nadia")), open = "map:lapangan"),
        CalEvent(218, "19.00", "Senja Akustik main di Kafe Lentera", Cond(all = LIFE + setOf("nonton_band")), open = "map:kafe"),
        CalEvent(248, "08.00", "UAS semester dua mulai", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(267, "18.30", "Foto satu kelas di Bukit Senja", Cond(all = LIFE + setOf("ke_bukit_setahun")), open = "map:bukit"),
    )
}
