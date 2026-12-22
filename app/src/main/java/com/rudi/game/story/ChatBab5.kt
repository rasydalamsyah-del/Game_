package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Say

/**
 * Bab 5, "Dies Natalis" (days 57 to 70, docs/CERITA-LANJUTAN.md): the campus anniversary on
 * Wednesday, day 68, with a bazaar, contests and a stage show. You help as staff or join with your
 * club, Reza is asked to play and gets nervous, Salsa quarrels with her parents, and the family
 * comes from the village to watch. The first lie that can come out later (Percaya.kt): what you
 * tell Ibu about your midterm grades.
 */
object ChatBab5 {
    private val LIFE = setOf(Life.DONE)

    private fun d(day: Int, h: Int, m: Int = 0, all: Set<String> = emptySet(), none: Set<String> = emptySet(), minVar: Pair<String, Int>? = null) =
        Cond(dayFrom = day, dayTo = day, from = h * 60 + m, all = LIFE + all, none = none, minVar = minVar)

    private fun t(text: String) = Msg(false, text)
    private fun g(who: String, text: String) = Msg(false, text, from = who)

    val beats: List<Beat> = listOf(
        // ------------------------------------------------------------ Day 57, Saturday: the announcement
        Beat("gkelas_b5a", "grup_kelas", d(57, 9), listOf(
            g("salsa", "PENGUMUMAN. Dies Natalis kampus hari Rabu, hari ke-68!"),
            g("salsa", "Pagi bazar, siang lomba antar-UKM, malam pentas di lapangan kampus"),
            g("reza", "Aku nonton dari pojok saja"),
            g("putri", "Itu seminggu sebelum kuis Inggris. Hati-hati, semuanya"),
        ), listOf(
            Reply("Seru! Aku pasti datang.", listOf(friend("salsa", 1)), listOf(g("salsa", "Nanti aku foto kalian semua"))),
            Reply("Putri, santai dulu sekali ini.", listOf(friend("putri", 1)), listOf(g("putri", "...Oke. Sekali ini"))),
        )),

        // ------------------------------------------------------------ Day 59, Monday: staff or club
        Beat("harun_b5a", "harun", d(59, 13), listOf(
            t("Siang. TU butuh panitia Dies Natalis untuk meja registrasi dan bazar."),
            t("Dibayar Rp 150.000 untuk seharian. Kalau kamu ikut lomba dengan UKM-mu, tidak apa-apa, bilang saja."),
        ), listOf(
            Reply("Saya mau jadi panitia, Pak.", listOf(flag("panitia_dies"), friend("harun", 1)), listOf(t("Bagus. Rabu pukul 07.00 di aula."), t("Kalau jadi panitia, kamu dapat kaus dan makan siang."))),
            Reply("Saya ikut lomba dengan UKM, Pak.", listOf(flag("peserta_dies")), listOf(t("Baik. Semoga menang."))),
        )),

        // ------------------------------------------------------------ Day 63, Friday: Reza's nerves
        Beat("reza_b5a", "reza", d(63, 20), listOf(
            t("Aku diminta isi pentas Dies Natalis. Satu lagu, gitar akustik"),
            t("Aku belum pernah main di depan lebih dari lima orang"),
            t("Besok sore aku latihan di taman kota. Kalau kamu sempat, temani ya. Biar ada yang dengar"),
        ), listOf(
            Reply("Aku temani. Kamu pasti bisa.", listOf(friend("reza", 2), flag("latih_reza")), listOf(t("Makasih. Jam 4, dekat lapangan futsal"), t("Bawa air minum ya. Aku pasti lupa"))),
            Reply("Aku nggak bisa besok, tapi aku nonton Rabu.", listOf(friend("reza", 1)), listOf(t("Oke. Cari aku di barisan depan, eh, maksudku kamu yang di depan"))),
        )),

        // ------------------------------------------------------------ Day 65, Sunday night: Salsa
        Beat("salsa_b5a", "salsa", d(65, 22), listOf(
            t("Maaf malam-malam"),
            t("Barusan bertengkar sama Mama. Kameraku mau dijual katanya, biar aku fokus jadi guru"),
            t("Padahal fotoku mau dipajang di pameran Rabu"),
        ), listOf(
            Reply("Ajak Mamamu datang ke pameran. Biar dia lihat sendiri.", listOf(friend("salsa", 2), flag("salsa_ajak_mama")), listOf(t("...Kamu benar. Aku coba ajak"), t("Kalau Mama datang, temani aku di pameran ya"))),
            Reply("Kamu bisa kuliah dan tetap memotret, Sal.", listOf(friend("salsa", 1)), listOf(t("Iya. Makasih sudah dengar"))),
        )),

        // ------------------------------------------------------------ Day 66, Monday: Ibu asks about grades
        Beat("ibu_b5a", "ibu", d(66, 19, none = setOf("uts_bagus")), listOf(
            t("Nak, Rabu Ibu, Ayah sama Nadia mau datang ke Dies Natalis kampusmu. Nadia yang paling semangat"),
            t("Oh iya, nilai UTS-mu kemarin bagaimana? Kerja paruh waktunya nggak ganggu kuliah, kan?"),
        ), listOf(
            Reply("Ada yang turun, Bu. Aku lagi kejar.", listOf(Percaya.honest("ibu"), flag("jujur_nilai")), listOf(t("Nggak apa-apa. Yang penting kamu jujur dan berusaha"), t("Ibu bawakan gorengan untuk teman-temanmu"))),
            Reply("Bagus semua, Bu. Tenang saja.", Percaya.lie("ibu", "nilai_ibu"), listOf(t("Alhamdulillah. Ibu bangga"))),
        )),

        Beat("ibu_b5c", "ibu", d(66, 19, all = setOf("uts_bagus")), listOf(
            t("Nak, Rabu Ibu, Ayah sama Nadia mau datang ke Dies Natalis kampusmu. Nadia yang paling semangat"),
            t("Oh iya, nilai UTS-mu kemarin bagaimana? Kerja paruh waktunya nggak ganggu kuliah, kan?"),
        ), listOf(
            Reply("Bagus semua, Bu. Nggak ada yang di bawah B.", listOf(Percaya.honest("ibu"), flag("jujur_nilai")), listOf(t("Alhamdulillah. Ibu bangga"), t("Ibu bawakan gorengan untuk teman-temanmu"))),
            Reply("Lumayan, Bu. Masih bisa lebih baik.", listOf(Percaya.honest("ibu")), listOf(t("Rendah hati seperti ayahmu"), t("Ibu bawakan gorengan untuk teman-temanmu"))),
        )),

        // ------------------------------------------------------------ Day 69, Thursday: results, and maybe the truth
        Beat("gkelas_b5b", "grup_kelas", d(69, 10), listOf(
            g("salsa", "Hasil lomba sudah keluar! Sanggar juara 2 lentera raksasa"),
            g("salsa", "Dan fotoku dibeli satu pengunjung"),
            g("reza", "Aku masih gemetar dari semalam"),
        ), listOf(
            Reply("Selamat, Sal! Reza, kamu keren semalam.", listOf(friend("salsa", 1), friend("reza", 1)), listOf(g("reza", "Jangan dibahas, malu"), g("putri", "Sekarang kembali belajar, semuanya"))),
        )),
        Beat("salsa_b5b", "salsa", d(69, 20, all = setOf("salsa_ajak_mama")), listOf(
            t("Mama datang ke pameran kemarin. Kamu benar"),
            t("Dia lama berdiri di depan fotoku, lalu tanya harga lensa"),
            t("Kameraku nggak jadi dijual"),
        ), listOf(
            Reply("Ikut senang, Sal. Mamamu akhirnya lihat sendiri.", listOf(friend("salsa", 2)), listOf(t("Makasih sudah nyuruh aku ajak dia"), t("Kamu orang pertama yang aku kabari"))),
        ), effects = listOf(flag("mama_salsa_setuju"))),
        Beat("ukm_b5a", "grup_kelas", d(69, 13, all = setOf("peserta_dies")), listOf(
            g("salsa", "Eh, UKM kalian juga dapat juara harapan lho!"),
            g("reza", "Itu berkat yang latihan tiap sore"),
            g("gilang", "Berarti aku juga. Aku dukung dari pinggir lapangan"),
        ), listOf(
            Reply("Itu kerja satu UKM. Makasih semua.", listOf(Effect.Var(Campus.SOSIAL, 3)), listOf(g("salsa", "Rendah hati amat"), g("putri", "Selamat ya"))),
        )),
        Beat("ibu_b5b", "ibu", d(69, 20, all = setOf("bohong_nilai_ibu")), listOf(
            t("Nak, kemarin di Dies Natalis Ibu sempat ngobrol sama dosen walimu, Pak Seno"),
            t("Katanya nilai UTS-mu ada yang di bawah rata-rata. Kenapa bilang bagus semua?"),
        ), listOf(
            Reply("Maaf, Bu. Aku takut Ibu kecewa.", listOf(friend("ibu", 1)), listOf(t("Ibu lebih kecewa kalau dibohongi. Lain kali cerita saja, ya"))),
            Reply("Itu cuma satu mata kuliah, Bu.", emptyList(), listOf(t("Bukan soal nilainya, Nak"))),
        ), effects = Percaya.found("ibu", "nilai_ibu")),

        Beat("harun_b5b", "harun", d(69, 8, all = setOf("panitia_dies", "dies_natalis")), listOf(
            t("Terima kasih sudah membantu di meja registrasi kemarin. Honor Rp 150.000 sudah saya transfer."),
        ), listOf(
            Reply("Terima kasih, Pak.", listOf(friend("harun", 1)), listOf(t("Sama-sama."))),
        ), effects = listOf(Effect.Money(150_000, "Honor panitia Dies Natalis"))),

        // ------------------------------------------------------------ Day 70, Friday: whoever is closest writes
        Beat("nayla_b5a", "nayla", d(70, 20, minVar = "nayla" to 4), listOf(
            t("Foto kita berdua di bazar bagus ya. Salsa yang ambil"),
            t("Minggu ini rasanya aku benar-benar punya teman di kota"),
        ), listOf(
            Reply("Aku juga senang, Nay.", listOf(friend("nayla", 1)), listOf(t("Hehe. Selamat malam"), t("Semoga kita sekelompok terus sampai lulus"))),
        )),
        Beat("fikri_b5a", "fikri", d(70, 20, minVar = "fikri" to 4), listOf(
            t("Makasih sudah mampir ke stan warung ibuku di bazar. Laku semua"),
            t("Ibu titip salam. Katanya kamu boleh makan gratis sekali"),
        ), listOf(
            Reply("Salam balik buat Ibu, Fik.", listOf(friend("fikri", 1)), listOf(t("Siap"), t("Jangan lupa, ya. Ibuku orangnya serius soal janji"))),
        )),
    )

    val scenes = listOf(
        Scene("latihan_reza", "Latihan di taman", Cond(dayFrom = 64, dayTo = 64, from = 15 * 60 + 30, until = 18 * 60, at = "taman", all = LIFE + setOf("latih_reza")), listOf(
            Say("", "Reza duduk di bangku dekat lapangan futsal, memeluk gitar seperti perisai."),
            Say("Reza", "Kalau aku salah kunci, pura-pura nggak dengar ya.", Mood.SENYUM),
            Say("", "Ia salah kunci dua kali. Kali ketiga lagunya utuh, dan dua anak kecil yang lewat ikut bertepuk tangan."),
        ), effects = listOf(friend("reza", 1), flag("reza_siap"))),
        Scene("dies_natalis", "Dies Natalis", Cond(dayFrom = 68, dayTo = 68, from = 8 * 60, until = 21 * 60, at = "kantor", all = LIFE), listOf(
            Say("", "Kampus penuh umbul-umbul. Bau sate dan kopi bercampur di sepanjang jalan bazar."),
            Say("", "Di gerbang, Nadia melambai paling heboh. Ayah memakai kemeja batik terbaiknya, Ibu membawa sekotak gorengan untuk teman-temanmu."),
            Say("Nadia", "Kak! Kampusnya gede banget!", Mood.SENYUM),
            Say("Ayah", "Jadi di sini kamu belajar tiap hari.", Mood.SENYUM),
            Choose(listOf(
                Option("Mengajak keluarga keliling bazar", listOf(friend("ibu", 1), friend("ayah", 1), friend("nadia", 1)), listOf(
                    Say("", "Nadia membeli gantungan kunci lentera. Ibu menawar harga keripik seperti di pasar desa, dan menang."))),
                Option("Mengajak keluarga ke pameran foto Salsa", listOf(friend("salsa", 1), friend("nadia", 1)), listOf(
                    Say("Salsa", "Ini keluargamu? Boleh aku foto?", Mood.SENYUM),
                    Say("", "Foto itu kelak dipajang di kamar kosmu: Ayah, Ibu, Nadia dan kamu, semua tertawa."))),
            )),
            Say("", "Malamnya, lampu panggung menyala. Reza naik membawa gitarnya."),
            Say("Reza", "Lagu ini... untuk teman-teman yang bikin aku berani.", Mood.SENYUM),
            Say("", "Suaranya bergetar di bait pertama, lalu tenang. Lapangan kampus mendadak sunyi, lalu bertepuk tangan panjang."),
        ), effects = listOf(flag("dies_natalis"), friend("reza", 1))),
    )

    val calendar = listOf(
        CalEvent(64, "16.00", "Menemani Reza latihan di Taman Kota", Cond(all = LIFE + setOf("latih_reza")), open = "map:taman"),
        CalEvent(68, "08.00", "Dies Natalis Universitas Senja (keluarga datang)", Cond(all = LIFE), open = "map:kantor"),
    )
}
