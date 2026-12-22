package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Say

/**
 * Bab 3, "Kelas mulai ramai" (days 22 to 42, docs/CERITA-LANJUTAN.md): a fixed study group with
 * Nayla, Fikri and Gilang, the rest of the class (Salsa, Reza, Putri), Wulan from primary school,
 * and the first talk with Pak Seno, the class's academic advisor. Everyone who can be romanced
 * here is a classmate of 18 to 20; Pak Seno is a lecturer and never is.
 */
object ChatBab3 {
    private val LIFE = setOf(Life.DONE)

    private fun d(day: Int, h: Int, m: Int = 0, all: Set<String> = emptySet(), none: Set<String> = emptySet(), after: String? = null) =
        Cond(dayFrom = day, dayTo = day, from = h * 60 + m, all = LIFE + all, none = none, after = after)
    /** Over a few days: the chat waits until the player has met the person. */
    private fun span(from: Int, to: Int, h: Int, all: Set<String>) = Cond(dayFrom = from, dayTo = to, from = h * 60, all = LIFE + all)

    private fun t(text: String) = Msg(false, text)
    private fun g(who: String, text: String) = Msg(false, text, from = who)

    val beats: List<Beat> = listOf(
        // ------------------------------------------------------------ Day 24, Monday: groups for the semester
        Beat("seno_b3a", "seno", d(24, 7, 30), listOf(
            t("Selamat pagi. Saya Seno, dosen wali kelas kalian sekaligus pengampu Pengantar Ilmu Sosial."),
            t("Mulai minggu ini saya bagi kelompok belajar tetap untuk satu semester. Kamu di Kelompok 3 bersama Nayla, Fikri dan Gilang."),
            t("Bimbingan pertama hari Kamis ini, hari ke-27, di ruang dosen lantai dua. Datang antara pukul 10.00 dan 14.00."),
        ), listOf(
            Reply("Baik, Pak. Terima kasih.", listOf(friend("seno", 1)), listOf(t("Sama-sama. Semoga kelompoknya cocok."))),
            Reply("Siap, Pak. Saya datang Kamis.", listOf(flag("janji_bimbingan")), listOf(t("Baik. Saya tunggu."))),
        ), effects = listOf(unlock("contact:seno"))),
        Beat("gk3_b3a", "grup_kelompok", d(24, 10, 30), listOf(
            g("fikri", "Assalamualaikum. Aku bikin grup Kelompok 3 ya, biar gampang koordinasi"),
            g("gilang", "WAALAIKUMSALAM KETUA"),
            g("gilang", "Kita kelompok paling ganteng dan cantik se-fakultas"),
            g("nayla", "Halo semua. Aku Nayla"),
            g("fikri", "Besok jam 1 kumpul di perpustakaan ya, bahas tugas kelompok Bu Laras"),
        ), listOf(
            Reply("Halo! Besok aku datang.", listOf(friend("fikri", 1)), listOf(g("fikri", "Mantap. Jangan telat ya"), g("gilang", "Aku telat 10 menit, sudah tradisi"))),
            Reply("Gilang, kamu yang bawa camilan ya.", listOf(friend("gilang", 1)), listOf(g("gilang", "Siap. Kerupuk satu kaleng"), g("nayla", "Hehe"))),
        ), effects = listOf(unlock("contact:fikri"), unlock("contact:gilang"), unlock("contact:nayla"), unlock("contact:grup_kelompok"))),
        Beat("nayla_b3a", "nayla", d(24, 20, after = "gk3_b3a"), listOf(
            t("Maaf ganggu malam-malam"),
            t("Aku cuma mau bilang, aku agak susah ngomong di depan banyak orang"),
            t("Jadi kalau besok aku diam aja, bukan karena nggak peduli ya"),
        ), listOf(
            Reply("Nggak apa-apa. Kita kerjakan pelan-pelan bareng.", listOf(friend("nayla", 2), flag("nayla_tenang")), listOf(t("Makasih... Aku lega dengarnya"))),
            Reply("Oke, catat aja ya. Nanti kamu yang nulis.", listOf(friend("nayla", 1)), listOf(t("Bisa. Aku suka mencatat"))),
        )),

        // ------------------------------------------------------------ Day 24: Wulan
        Beat("wulan_b3a", "wulan", span(24, 26, 15, setOf("kenal_wulan")), listOf(
            t("Ini Wulan! Yang tadi di kantin"),
            t("Aku masih nggak percaya kamu sudah sebesar ini, padahal dulu kamu nangis gara-gara pensil warnamu patah"),
            t("Eh, kamu ingat janji kita di kelas 3? Tanam pohon mangga di halaman sekolah kalau sudah besar"),
            t("Hari Minggu, hari ke-30, aku mau ke SD. Ikut yuk, kita tepati janjinya"),
        ), listOf(
            Reply("Ingat! Ayo, Minggu aku ikut.", listOf(friend("wulan", 2), flag("janji_mangga")), listOf(t("Aku bawa bibitnya. Kamu bawa sekop ya!"))),
            Reply("Maaf, aku lupa janjinya. Tapi ayo.", listOf(friend("wulan", 1), flag("janji_mangga")), listOf(t("Hehe nggak apa-apa. Aku yang ingat buat kita berdua"))),
            Reply("Minggu aku nggak bisa, Lan.", listOf(flag("tolak_mangga")), listOf(t("Yah. Nggak apa-apa, lain kali ya"))),
        )),

        // ------------------------------------------------------------ Day 27: the rest of the class
        Beat("gkelas_b3a", "grup_kelas", d(27, 12), listOf(
            g("salsa", "Guys aku mau foto-foto kelas buat Jendela kampus. Boleh ya?"),
            g("reza", "Asal aku di belakang aja"),
            g("putri", "Jangan lupa Kuis Statistika kedua hari Selasa, hari ke-39. Aku sudah mulai belajar"),
            g("gilang", "PUTRI TOLONG ITU MASIH DUA MINGGU LAGI"),
            g("salsa", "Hahaha. Sore ini Reza main gitar di taman kampus, mampir yuk"),
        ), listOf(
            Reply("Aku mampir! Penasaran sama gitarnya Reza.", listOf(friend("reza", 1), friend("salsa", 1)), listOf(g("reza", "Jangan berharap banyak"), g("salsa", "Dia jago kok, cuma malu"))),
            Reply("Putri, nanti belajar bareng ya.", listOf(friend("putri", 1)), listOf(g("putri", "Boleh. Tapi serius ya, jangan ngobrol"))),
        ), effects = listOf(unlock("contact:salsa"), unlock("contact:reza"), unlock("contact:putri"), unlock("contact:grup_kelas"))),
        Beat("salsa_b3a", "salsa", d(27, 19, after = "gkelas_b3a"), listOf(
            t("Hai! Tadi aku foto kamu pas ketawa, boleh aku unggah?"),
            t("Aku lagi kumpulin foto buat portofolio. Ortuku pengennya aku jadi guru sih, tapi ya..."),
        ), listOf(
            Reply("Boleh. Fotomu bagus-bagus, Sal.", listOf(friend("salsa", 2)), listOf(t("Serius? Makasih! Itu berarti banget"))),
            Reply("Jangan yang itu, aku jelek hehe.", listOf(friend("salsa", 1)), listOf(t("Hahaha oke, aku cari yang lain"))),
        )),

        // ------------------------------------------------------------ Day 32, Tuesday: Fikri asleep in class
        Beat("fikri_b3a", "fikri", d(32, 21), listOf(
            t("Maaf tadi aku ketiduran di kelas Pak Danu"),
            t("Semalam warung ibu ramai sampai jam 1. Aku nggak tega ninggal"),
            t("Kamu sempat catat materinya?"),
        ), listOf(
            Reply("Ada. Aku kirim, terus besok aku temani jaga warung sebentar.", listOf(friend("fikri", 2), flag("bantu_fikri")), listOf(t("Ya ampun. Makasih banget. Nanti aku traktir mi goreng spesial"))),
            Reply("Ada, aku kirim sekarang.", listOf(friend("fikri", 1)), listOf(t("Makasih. Aku utang budi"))),
            Reply("Bilang ke Pak Seno aja, Fik. Siapa tahu bisa dibantu.", listOf(flag("lapor_fikri")), listOf(t("Hmm. Aku pikir dulu ya. Malu sebenarnya"))),
        )),

        // ------------------------------------------------------------ Day 39, Tuesday: Putri after the quiz
        Beat("putri_b3a", "putri", d(39, 19), listOf(
            t("Kuis Statistika tadi pagi, kamu dapat berapa?"),
            t("Aku 88. Masih kurang. Ayahku bilang minimal 90"),
        ), listOf(
            Reply("88 itu bagus banget, Put. Jangan terlalu keras sama dirimu.", listOf(friend("putri", 2), flag("hibur_putri")), listOf(t("...Makasih. Jarang ada yang bilang gitu"))),
            Reply("Lain kali kita bandingkan lagi!", listOf(friend("putri", 1)), listOf(t("Siap. Aku nggak akan kalah"))),
        )),

        // ------------------------------------------------------------ Day 36: Aira, and a small world
        Beat("aira_b3a", "aira", Cond(dayFrom = 36, dayTo = 36, from = 20 * 60, all = LIFE, none = setOf("bab1_akhir_terlambat")), listOf(
            t("Eh {nama}, dunia kecil banget"),
            t("Teman kosku punya sepupu namanya Reza, kuliah di kampusmu. Katanya satu kelas sama kamu!"),
            t("Titip salam ya buat dia. Dan buat kamu juga, tentu saja"),
        ), listOf(
            Reply("Reza? Iya, dia main gitar di taman kampus!", listOf(love(1), friend("reza", 1)), listOf(t("Wah, berarti nanti kalau aku pulang kita bisa ketemu bareng"))),
            Reply("Salam balik. Kangen, Ra.", listOf(love(1)), listOf(t("Aku juga. Purnama berikutnya tinggal sebentar"))),
        )),

        // ------------------------------------------------------------ Day 37: practising the presentation
        Beat("nayla_b3b", "nayla", d(37, 19, all = setOf("nayla_tenang")), listOf(
            t("Besok presentasi..."),
            t("Aku sudah hafal, tapi tanganku dingin terus"),
            t("Boleh aku latihan sekali di depan kamu? Lewat telepon juga nggak apa-apa"),
        ), listOf(
            Reply("Boleh. Pelan-pelan aja, aku dengerin.", listOf(friend("nayla", 2), flag("latih_nayla")), listOf(t("..."), t("Tadi aku nggak gemetar. Makasih ya"))),
            Reply("Kamu pasti bisa, Nay. Tidur cepat ya.", listOf(friend("nayla", 1)), listOf(t("Iya. Aku coba"))),
        )),

        // ------------------------------------------------------------ Day 28: the missed appointment, if it was missed
        Beat("seno_b3b", "seno", d(28, 8, none = setOf("bimbingan_1")), listOf(
            t("Selamat pagi. Kemarin saya menunggu sampai pukul 14.00 untuk bimbingan."),
            t("Kalau berhalangan, kabari saya sebelumnya. Bimbingan pengganti hari Senin, hari ke-31, jam yang sama."),
        ), listOf(
            Reply("Maaf, Pak. Saya lupa. Senin saya datang.", listOf(flag("janji_bimbingan")), listOf(t("Baik. Jangan diulangi."))),
            Reply("Maaf, Pak. Saya sedang kerja.", listOf(flag("seno_tahu_kerja")), listOf(t("Saya paham. Tapi kuliah tetap yang utama. Senin, ya."))),
        ), effects = listOf(friend("seno", -1), flag("bolos_bimbingan"))),

        // ------------------------------------------------------------ Day 42, Friday: the grade, and whether you were there
        Beat("gk3_b3c", "grup_kelompok", d(42, 10, none = setOf("presentasi_kelompok")), listOf(
            g("fikri", "Nilai presentasi keluar. Kelompok kita dapat B."),
            g("fikri", "Bu Laras bilang nilainya dipotong karena satu anggota tidak hadir."),
            g("nayla", "Aku yang menggantikan bagianmu. Tanganku gemetar terus"),
            g("gilang", "Tapi Nayla keren banget lho. Nanti malam jam 7 kita tetap makan di Kafe Lentera"),
        ), listOf(
            Reply("Maaf, semuanya. Nayla, makasih sudah menggantikan. Aku datang nanti.", listOf(friend("nayla", 1), flag("rayakan_kelompok")), listOf(g("nayla", "Iya... lain kali datang ya"))),
            Reply("Maaf. Aku nggak bisa datang nanti.", listOf(friend("fikri", -1), friend("nayla", -1)), listOf(g("fikri", "Oke. Semoga urusanmu beres"))),
        ), effects = listOf(friend("fikri", -1), friend("nayla", -1))),
        Beat("gk3_b3b", "grup_kelompok", d(42, 10, all = setOf("presentasi_kelompok")), listOf(
            g("fikri", "Nilai presentasi keluar. Kelompok kita dapat A-!"),
            g("gilang", "SUDAH KUBILANG KITA KELOMPOK PALING KEREN"),
            g("nayla", "Aku masih nggak percaya"),
            g("fikri", "Nanti malam jam 7 kita rayakan di Kafe Lentera ya. Aku traktir es teh"),
        ), listOf(
            Reply("Datang! Nayla, kamu hebat waktu presentasi.", listOf(friend("nayla", 1), flag("rayakan_kelompok")), listOf(g("nayla", "Hehe. Itu karena kalian"))),
            Reply("Datang. Es teh doang, Fik?", listOf(flag("rayakan_kelompok")), listOf(g("fikri", "Plus kerupuk, kalau Gilang nggak habisin duluan"))),
        )),
    )

    val scenes = listOf(
        Scene("kerja_kelompok", "Kerja kelompok", Cond(dayFrom = 25, dayTo = 25, from = 12 * 60 + 30, until = 17 * 60, at = "kantor", all = LIFE), listOf(
            Say("", "Perpustakaan fakultas sejuk dan sepi. Fikri sudah menyusun empat kursi di meja panjang dekat jendela."),
            Say("Fikri", "Tugasnya presentasi tentang pasar tradisional. Kita bagi: data, wawancara, slide, dan yang bicara.", Mood.SENYUM),
            Say("Gilang", "Aku wawancara! Aku jago ngobrol sama ibu-ibu pasar."),
            Say("", "Nayla menunduk, menulis cepat di bukunya. Catatannya rapi sekali, lengkap dengan gambar kecil di pinggir halaman."),
            Choose(listOf(
                Option("Mengajak Nayla bicara setelah kerja kelompok", listOf(friend("nayla", 2), flag("nayla_diajak")), listOf(
                    Say("Nayla", "Aku... takut logatku ditertawakan. Di desa kami bicaranya beda.", Mood.SEDIH),
                    Say("Nayla", "Tapi kalau kamu bilang nggak apa-apa, aku coba.", Mood.SENYUM))),
                Option("\"Nay, kamu harus ikut bicara juga, dong.\"", listOf(flag("nayla_ditegur")), listOf(
                    Say("", "Nayla mengangguk pelan dan tidak berkata apa-apa sampai selesai."))),
                Option("Membiarkannya mencatat", emptyList(), listOf(
                    Say("", "Kerja kelompok selesai tepat waktu. Nayla yang mengirim rangkumannya ke grup malam itu."))),
            )),
        ), effects = listOf(flag("kelompok_mulai"))),
        Scene("kantin_wulan", "Kantin kampus", Cond(dayFrom = 24, dayTo = 26, from = 11 * 60, until = 15 * 60, at = "kantor", all = LIFE), listOf(
            Say("", "Kantin ramai. Kamu baru duduk ketika seseorang berdiri di depan mejamu, menunjuk dengan sendok."),
            Say("Wulan", "Kamu! Anak yang dulu duduk di belakangku di kelas 3, yang selalu pinjam penghapus!", Mood.KAGET),
            Say("Wulan", "Aku Wulan. Kamu yang pindah ke desa waktu kelas 4, ingat? Sekarang aku kuliah Pendidikan Biologi di sini.", Mood.SENYUM),
            Say("", "Kalian mengobrol sampai bel kantin berbunyi. Wulan ingat hal-hal kecil yang sudah lama kamu lupakan."),
        ), effects = listOf(flag("kenal_wulan"), unlock("contact:wulan"))),
        Scene("pohon_mangga", "Pohon mangga", Cond(dayFrom = 30, dayTo = 30, from = 7 * 60, until = 15 * 60, at = "sekolah", all = LIFE + setOf("janji_mangga")), listOf(
            Say("", "Halaman SD Tunas Senja masih sama: ayunan tua, tiang bendera, dan pojok tanah kosong di dekat pagar."),
            Say("Wulan", "Di sini! Dulu kita gambar pohonnya pakai kapur di tembok.", Mood.SENYUM),
            Say("", "Kalian menggali bergantian. Bibit mangga itu kecil sekali, tapi Wulan menepuk tanahnya dengan hati-hati."),
            Say("Wulan", "Nanti kalau sudah berbuah, buah pertamanya buat kita berdua ya.", Mood.SENYUM),
        ), effects = listOf(flag("mangga_ditanam"), friend("wulan", 2))),
        Scene("bimbingan_seno", "Bimbingan dosen wali", Cond(dayFrom = 27, dayTo = 31, from = 10 * 60, until = 14 * 60, at = "kantor", all = LIFE), listOf(
            Say("", "Ruang dosen lantai dua berbau kopi dan kertas. Pak Seno membuka berkasmu dan aplikasi nilai di laptopnya."),
            Say("Pak Seno", "Mari kita lihat. Kehadiran, tugas, kuis..."),
            Say("Pak Seno", "Apa pun angkanya, yang penting kamu tahu kenapa angkanya begitu. Ada yang ingin kamu tanyakan?"),
            Choose(listOf(
                Option("\"Bagaimana supaya nilai saya naik, Pak?\"", listOf(friend("seno", 1)), listOf(
                    Say("Pak Seno", "Datang ke setiap kelas, kerjakan tugas sebelum tenggat, dan belajar dua hari sebelum kuis. Sederhana, tapi jarang dilakukan."))),
                Option("\"Saya kerja paruh waktu, Pak. Apa itu masalah?\"", listOf(friend("seno", 1), flag("seno_tahu_kerja")), listOf(
                    Say("Pak Seno", "Tidak, selama kamu jujur pada dirimu soal batas. Kalau mulai berat, bilang ke saya."))),
            )),
        ), effects = listOf(flag("bimbingan_1"))),
        Scene("presentasi_kelompok", "Presentasi kelompok", Cond(dayFrom = 38, dayTo = 38, from = 8 * 60, until = 12 * 60, at = "kantor", all = LIFE), listOf(
            Say("", "Kelas Bu Laras penuh. Kelompok 3 maju terakhir. Gilang membuka dengan lelucon yang membuat seisi kelas tertawa."),
            Say("", "Lalu giliran Nayla."),
            Say("Nayla", "Pasar tradisional... bukan cuma tempat jual beli. Di sana orang saling kenal namanya.", Mood.SENYUM),
            Say("", "Suaranya pelan di awal, lalu makin mantap. Bu Laras berhenti menulis dan mendengarkan."),
            Say("Bu Laras", "Bagus sekali. Terutama bagian penutup tadi."),
        ), effects = listOf(flag("presentasi_kelompok"))),
        Scene("rayakan_kelompok", "Kafe Lentera", Cond(dayFrom = 42, dayTo = 42, from = 18 * 60 + 30, until = 22 * 60, at = "kafe", all = LIFE + setOf("rayakan_kelompok")), listOf(
            Say("", "Empat gelas es teh dan sepiring pisang goreng. Gilang menirukan cara Pak Danu tertawa sampai Fikri tersedak."),
            Say("Fikri", "Aku senang kelompoknya kita. Serius.", Mood.SENYUM),
            Say("Nayla", "Aku juga. Ini pertama kali aku betah di kota.", Mood.SENYUM),
            Say("", "Di luar, lampu kota menyala satu-satu. Teman sekelasmu bukan lagi orang asing."),
        ), effects = listOf(flag("bab3_selesai"), friend("nayla", 1), friend("fikri", 1), friend("gilang", 1))),
    )

    val calendar = listOf(
        CalEvent(25, "13.00", "Kerja kelompok di perpustakaan kampus", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(30, "09.00", "Menanam pohon mangga bersama Wulan di SD", Cond(all = LIFE + setOf("janji_mangga")), open = "map:sekolah"),
        CalEvent(27, "10.00", "Bimbingan dengan Pak Seno", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(31, "10.00", "Bimbingan pengganti dengan Pak Seno", Cond(all = LIFE + setOf("bolos_bimbingan"), none = setOf("bimbingan_1")), open = "map:kantor"),
        CalEvent(38, "08.00", "Presentasi kelompok di kelas Bu Laras", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(42, "19.00", "Merayakan nilai di Kafe Lentera", Cond(all = LIFE + setOf("rayakan_kelompok")), open = "map:kafe"),
    )
}
