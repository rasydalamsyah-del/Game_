package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Say

/**
 * Bab 4, "UTS" (days 43 to 56, docs/CERITA-LANJUTAN.md), fitted to the game's calendar: the
 * midterms run Monday to Friday, days 45 to 49 (Campus.UTS_WEEK), one course a day at 08.00.
 * Around them: a Sunday where studying and futsal pull both ways, Nadia's fever back in the
 * village, Putri fainting from studying all night, the results and Pak Seno's scholarship news,
 * Gilang's secret, and a night at the Pasar Malam with the group.
 */
object ChatBab4 {
    private val LIFE = setOf(Life.DONE)

    private fun d(day: Int, h: Int, m: Int = 0, all: Set<String> = emptySet(), none: Set<String> = emptySet(), after: String? = null) =
        Cond(dayFrom = day, dayTo = day, from = h * 60 + m, all = LIFE + all, none = none, after = after)

    private fun t(text: String) = Msg(false, text)
    private fun g(who: String, text: String) = Msg(false, text, from = who)

    val beats: List<Beat> = listOf(
        // ------------------------------------------------------------ Day 43, Saturday: the timetable
        Beat("seno_b4a", "seno", d(43, 9), listOf(
            t("Selamat pagi. Jadwal UTS sudah ada di aplikasi Kuliah: Senin sampai Jumat, hari ke-45 sampai 49, satu mata kuliah tiap pagi pukul 08.00."),
            t("Pintu ditutup 30 menit setelah ujian mulai. Tidur cukup, sarapan, dan bawa kartu mahasiswa."),
        ), listOf(
            Reply("Baik, Pak. Terima kasih infonya.", listOf(friend("seno", 1)), listOf(t("Semoga lancar."), t("Satu lagi: jangan begadang malam sebelum ujian."))),
            Reply("Pak, kalau sakit waktu UTS bagaimana?", listOf(flag("tanya_susulan")), listOf(t("Bawa surat dokter, nanti ada ujian susulan. Tapi jangan dijadikan rencana, ya."))),
        )),

        // ------------------------------------------------------------ Day 44, Sunday: study or futsal
        Beat("gk3_b4a", "grup_kelompok", d(44, 9), listOf(
            g("nayla", "Besok UTS Bahasa Indonesia. Ada yang mau belajar bareng di Kafe Lentera jam 2?"),
            g("gilang", "Jam 2 aku futsal. Turnamen kecil antar-UKM"),
            g("gilang", "Ayo ikut, kurang satu pemain. Habis itu baru belajar, janji"),
            g("fikri", "Gilang, besok UTS..."),
        ), listOf(
            Reply("Aku belajar bareng Nayla dan Fikri.", listOf(friend("nayla", 1), friend("fikri", 1), flag("belajar_uts"), flag("siap_uts1_bind"), Effect.Var(Campus.AKADEMIK, 2)), listOf(g("nayla", "Aku bawa catatan lengkap"), g("gilang", "Pengkhianat. Tapi oke"))),
            Reply("Aku ikut futsal, belajarnya malam.", listOf(friend("gilang", 2), flag("futsal_uts"), Effect.Var(Campus.FISIK, 2), Effect.Need(Needs.ENERGI, -15)), listOf(g("gilang", "TERBAIK"), g("fikri", "Jangan begadang ya kalian"))),
        )),

        // ------------------------------------------------------------ Day 46, Tuesday: Nadia's fever
        Beat("ibu_b4a", "ibu", d(46, 19), listOf(
            t("Nak, Nadia demam tinggi dari kemarin. Tadi sore Ibu bawa ke puskesmas"),
            t("Kata bidan cuma kecapekan, tapi dia rewel cari kakaknya terus"),
            t("Kamu lagi ujian ya? Jangan pulang, nanti nilaimu"),
        ), listOf(
            Reply("Aku telepon Nadia sekarang, Bu.", listOf(friend("nadia", 2), friend("ibu", 1), flag("telepon_nadia_sakit")), listOf(t("Dia langsung senyum dengar suaramu. Makasih, Nak"), t("Nanti kalau sudah sembuh, Nadia yang kirim pesan sendiri ya"))),
            Reply("Aku kirim uang buat obatnya ya, Bu.", listOf(friend("ibu", 1), Effect.Money(-50_000, "Obat Nadia"), flag("kirim_obat_nadia")), listOf(t("Ya Allah, kamu sendiri cukup? Makasih ya"))),
            Reply("Salam buat Nadia. Aku fokus ujian dulu, Bu.", listOf(flag("fokus_uts")), listOf(t("Iya, Ibu ngerti. Belajar yang benar"))),
        )),
        Beat("nadia_b4a", "nadia", d(47, 16, all = setOf("telepon_nadia_sakit")), listOf(
            t("Kak, aku udah bisa makan bubur"),
            t("Makasih kemarin ditelepon. Ujiannya gimana?"),
        ), listOf(
            Reply("Lancar. Cepat sembuh, Dik.", listOf(friend("nadia", 1)), listOf(t("Siap. Nanti kalau Kakak pulang, bawa martabak ya"), t("Ibu bilang aku harus tidur. Dah, Kak"))),
        )),

        // ------------------------------------------------------------ Day 47, Wednesday: Putri faints
        Beat("gkelas_b4a", "grup_kelas", d(47, 11), listOf(
            g("salsa", "Guys, Putri pingsan habis UTS Sejarah tadi"),
            g("reza", "Katanya belajar sampai subuh, belum makan"),
            g("salsa", "Sekarang di Rumah Sakit Harapan, diinfus. Sore ini mau jenguk bareng?"),
        ), listOf(
            Reply("Aku ikut jenguk sore ini.", listOf(friend("salsa", 1), flag("janji_jenguk_putri")), listOf(g("salsa", "Oke, jam 4 di lobi ya"), g("reza", "Aku bawa buah. Putri pasti belum makan"))),
            Reply("Aku kirim pesan ke Putri saja dulu.", listOf(friend("putri", 1)), listOf(g("reza", "Dia pasti senang"))),
        )),

        // ------------------------------------------------------------ Day 50, Saturday: done
        Beat("gk3_b4b", "grup_kelompok", d(50, 10), listOf(
            g("gilang", "UTS SELESAI. AKU BEBAS"),
            g("fikri", "Nilainya keluar Kamis"),
            g("gilang", "Jangan bahas nilai dulu, Fik. Biarkan aku bahagia dua hari"),
        ), listOf(
            Reply("Hahaha. Istirahat dulu, semua.", listOf(friend("gilang", 1)), listOf(g("nayla", "Aku mau tidur seharian"), g("fikri", "Selamat istirahat, Kelompok 3"))),
        )),

        // ------------------------------------------------------------ Day 55, Thursday: results, the scholarship, Gilang's secret
        Beat("seno_b4b", "seno", d(55, 10), listOf(
            t("Nilai UTS sudah masuk di aplikasi Kuliah."),
            t("Satu info: ada beasiswa prestasi kampus untuk semester depan. Syaratnya IP semester ini 3,50 ke atas. Pendaftaran setelah UAS."),
        ), listOf(
            Reply("Saya mau coba, Pak.", listOf(friend("seno", 1), flag("incar_beasiswa")), listOf(t("Bagus. Jaga kehadiran dan tugas sampai akhir semester."), t("Nilai bisa naik kalau kamu konsisten sampai UAS."))),
            Reply("Terima kasih, Pak. Saya lihat nilai saya dulu.", emptyList(), listOf(t("Silakan. Pintu saya terbuka kalau mau konsultasi."))),
        ), effects = listOf(flag("info_beasiswa"))),
        Beat("gilang_b4a", "gilang", d(55, 20), listOf(
            t("{nama}, boleh cerita?"),
            t("UTS-ku jelek semua. Statistika 41"),
            t("Jangan bilang siapa-siapa ya. Apalagi di grup. Malu aku, katanya badut kelas"),
        ), listOf(
            Reply("Rahasiamu aman. Mau belajar bareng tiap Selasa?", listOf(friend("gilang", 2), flag("rahasia_gilang"), flag("ajari_gilang")), listOf(t("Serius? Aku traktir es teh tiap Selasa"), t("Kamu teman yang baik. Serius"))),
            Reply("Aman. Tapi coba bilang ke Pak Danu, siapa tahu ada tugas tambahan.", listOf(friend("gilang", 1), flag("rahasia_gilang")), listOf(t("Hmm. Oke, aku coba. Makasih nggak ketawa"))),
        )),

        // ------------------------------------------------------------ Day 56, Friday: the night market
        Beat("gk3_b4c", "grup_kelompok", d(56, 12), listOf(
            g("fikri", "Pasar Malam buka lagi. Nanti malam jam 7 kita makan di sana? Rayakan UTS selesai"),
            g("nayla", "Aku ikut"),
            g("gilang", "Asal bukan aku yang bayar"),
        ), listOf(
            Reply("Ikut! Jam 7 di Pasar Malam.", listOf(flag("pasar_kelompok")), listOf(g("fikri", "Siap"), g("gilang", "Aku pesan martabak manis dua, jangan protes"))),
            Reply("Aku sif kerja malam ini, maaf.", emptyList(), listOf(g("nayla", "Nggak apa-apa. Lain kali ya"))),
        )),
    )

    val scenes = listOf(
        Scene("jenguk_putri", "Menjenguk Putri", Cond(dayFrom = 47, dayTo = 47, from = 15 * 60 + 30, until = 19 * 60, at = "rumah_sakit", all = LIFE + setOf("janji_jenguk_putri")), listOf(
            Say("", "Putri duduk bersandar di ranjang, tangannya diinfus. Di meja ada buku Sejarah yang masih terbuka."),
            Say("Salsa", "Putri! Bukunya ditutup dulu, ya ampun.", Mood.KAGET),
            Say("Putri", "Besok masih ada UTS Inggris...", Mood.SEDIH),
            Choose(listOf(
                Option("\"Satu nilai nggak sebanding sama kesehatanmu, Put.\"", listOf(friend("putri", 2), flag("putri_istirahat")), listOf(
                    Say("Putri", "Ayahku nggak akan bilang begitu.", Mood.SEDIH),
                    Say("Putri", "Tapi... makasih. Aku coba tidur malam ini.", Mood.SENYUM))),
                Option("Menawarkan rangkuman catatan Inggris", listOf(friend("putri", 1), flag("bantu_putri")), listOf(
                    Say("Putri", "Rangkumanmu rapi juga. Aku baca sebentar saja, janji.", Mood.SENYUM))),
            )),
        ), effects = listOf(flag("jenguk_putri"))),
        Scene("pasar_kelompok", "Pasar Malam", Cond(dayFrom = 56, dayTo = 56, from = 18 * 60 + 30, until = 22 * 60, at = "pasar", all = LIFE + setOf("pasar_kelompok", "uts_bagus")), listOf(
            Say("", "Lampu-lampu pasar menyala lagi. Bau jagung bakar dan martabak memenuhi udara."),
            Say("Fikri", "Aku dapat B+ di Statistika. Ibu langsung masak opor.", Mood.SENYUM),
            Say("Nayla", "Bahasa Indonesia-ku A. Aku sampai baca tiga kali.", Mood.SENYUM),
            Say("Nayla", "Kamu juga bagus semua kan? Aku lihat namamu di atas tujuh puluh semua.", Mood.SENYUM),
            Say("", "Gilang tertawa paling keras malam itu, dan tidak sekali pun membahas nilainya. Ia melirikmu sebentar."),
            Choose(listOf(
                Option("Mengalihkan obrolan ke turnamen futsal", listOf(friend("gilang", 1)), listOf(
                    Say("Gilang", "Nah! Itu baru topik penting.", Mood.SENYUM))),
                Option("Mentraktir semua jagung bakar", listOf(Effect.Money(-40_000, "Jagung bakar untuk kelompok"), friend("nayla", 1), friend("fikri", 1), friend("gilang", 1)), listOf(
                    Say("Fikri", "Wah, sultan. Terima kasih!", Mood.SENYUM))),
            )),
        ), effects = listOf(flag("bab4_selesai"))),
        Scene("pasar_kelompok_b", "Pasar Malam", Cond(dayFrom = 56, dayTo = 56, from = 18 * 60 + 30, until = 22 * 60, at = "pasar", all = LIFE + setOf("pasar_kelompok"), none = setOf("uts_bagus")), listOf(
            Say("", "Lampu-lampu pasar menyala lagi. Bau jagung bakar dan martabak memenuhi udara."),
            Say("Fikri", "Aku dapat B+ di Statistika. Ibu langsung masak opor.", Mood.SENYUM),
            Say("Nayla", "Bahasa Indonesia-ku A. Aku sampai baca tiga kali.", Mood.SENYUM),
            Say("", "Fikri bertanya nilaimu. Kamu bilang ada yang di bawah tujuh puluh. Ia menepuk bahumu: masih ada UAS, dan kalian belajar bareng."),
            Say("", "Gilang tertawa paling keras malam itu, dan tidak sekali pun membahas nilainya. Ia melirikmu sebentar."),
            Choose(listOf(
                Option("Mengalihkan obrolan ke turnamen futsal", listOf(friend("gilang", 1)), listOf(
                    Say("Gilang", "Nah! Itu baru topik penting.", Mood.SENYUM))),
                Option("Mentraktir semua jagung bakar", listOf(Effect.Money(-40_000, "Jagung bakar untuk kelompok"), friend("nayla", 1), friend("fikri", 1), friend("gilang", 1)), listOf(
                    Say("Fikri", "Wah, sultan. Terima kasih!", Mood.SENYUM))),
            )),
        ), effects = listOf(flag("bab4_selesai"))),
    )

    val calendar = listOf(
        CalEvent(45, "08.00", "UTS Bahasa Indonesia Akademik", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(46, "08.00", "UTS Pengantar Statistika", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(47, "08.00", "UTS Sejarah Kota Pesisir", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(47, "16.00", "Menjenguk Putri di Rumah Sakit Harapan", Cond(all = LIFE + setOf("janji_jenguk_putri")), open = "map:rumah_sakit"),
        CalEvent(48, "08.00", "UTS Bahasa Inggris", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(49, "08.00", "UTS Pengantar Ilmu Sosial", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(56, "19.00", "Makan bersama kelompok di Pasar Malam", Cond(all = LIFE + setOf("pasar_kelompok")), open = "map:pasar"),
    )
}
