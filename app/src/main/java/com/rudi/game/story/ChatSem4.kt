package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Say

/**
 * Year two, semester four (days 421 to 560, docs/CERITA-LANJUTAN.md): Bab 21 "Pemilihan himpunan"
 * (421 to 434), Bab 22 "Lomba karya tulis" (435 to 462), Bab 23 "UTS keempat" (463 to 476),
 * Bab 24 "Nadia ke kota" (477 to 511), Bab 25 "UAS keempat" (512 to 532) and Bab 26 "Dua tahun"
 * (533 to 560). Lectures from Monday, day 423; midterms days 465 to 469; finals days 528 to 532;
 * the break from day 533. Fikri's term ends and you can stand for the association; the village
 * study becomes an essay contest; Reza's band records a song; Nadia starts high school in the city
 * (or stays in the village); and Pak Seno brings up community service (KKN) for next year.
 */
object ChatSem4 {
    private val LIFE = setOf(Life.DONE)

    private fun d(day: Int, h: Int, m: Int = 0, all: Set<String> = emptySet(), none: Set<String> = emptySet()) =
        Cond(dayFrom = day, dayTo = day, from = h * 60 + m, all = LIFE + all, none = none)

    private fun t(text: String) = Msg(false, text)
    private fun g(who: String, text: String) = Msg(false, text, from = who)

    private val standReplies = listOf(
        Reply("Aku maju, Fik. Tapi kamu yang bikin poster.", listOf(friend("fikri", 2), flag("calon_ketua")), listOf(t("Poster dengan termos teh sebagai lambang"), t("Bercanda. Aku mulai besok"))),
        Reply("Aku dukung Putri saja. Dia lebih rapi dari aku.", listOf(friend("fikri", 1), friend("putri", 1), flag("dukung_putri_ketua")), listOf(t("Wah, ide bagus. Aku tanya dia"), t("Kamu memang tahu orang"))),
    )

    val beats: List<Beat> = listOf(
        // ------------------------------------------------------------ Bab 21. Day 423, Monday: who leads next
        Beat("fikri_s4a", "fikri", d(423, 20, all = setOf("dampingi_maba")), listOf(
            t("Masa jabatanku selesai bulan ini. Pemilihan ketua himpunan {tgl:434}, jam 13 di aula kampus"),
            t("Banyak yang menyebut namamu. Anak-anak baru yang dulu kamu dampingi juga"),
            t("Mau maju? Aku jadi tim suksesmu"),
        ), standReplies),
        Beat("fikri_s4a2", "fikri", d(423, 20, none = setOf("dampingi_maba")), listOf(
            t("Masa jabatanku selesai bulan ini. Pemilihan ketua himpunan {tgl:434}, jam 13 di aula kampus"),
            t("Ada yang menyebut namamu. Katanya kamu kakak tingkat yang paling ramah"),
            t("Mau maju? Aku jadi tim suksesmu"),
        ), standReplies),
        Beat("fikri_s4c", "fikri", d(424, 19, all = setOf("calon_ketua")), listOf(
            t("Rencananya begini: tiap sore sampai Kamis kita kampanye di kampus"),
            t("Menyapa kelas, tempel poster, dengar keluhan anak-anak. Makin sering, makin dikenal"),
            t("Kamu tinggal datang ke Kampus siang atau sore, pilih Kampanye himpunan di Peta"),
        ), listOf(
            Reply("Siap. Mulai besok.", listOf(friend("fikri", 1)), listOf(t("Aku bawa selotip dan termos"), t("Kamu bawa senyum"))),
        )),
        // Day 431, Wednesday: how it looks (Lomba.voteChance).
        Beat("fikri_s4d", "fikri", d(431, 20, all = setOf("peluang_ketua_kuat")), listOf(
            t("Hitungan kasarku dari obrolan di kelas-kelas: peluangmu KUAT"),
            t("Tapi jangan santai. Pidato Jumat tetap penting"),
            t("Tiga menit. Bicara yang kamu tahu"),
        ), listOf(Reply("Aku siapkan malam ini.", listOf(friend("fikri", 1)), listOf(t("Mantap"), t("Jumat jam 13, aula kampus"))))),
        Beat("fikri_s4e", "fikri", d(431, 20, all = setOf("peluang_ketua_imbang")), listOf(
            t("Hitungan kasarku dari obrolan di kelas-kelas: peluangmu IMBANG"),
            t("Masih ada dua sore buat kampanye, dan pidato Jumat bisa menentukan"),
            t("Tiga menit. Bicara yang kamu tahu"),
        ), listOf(Reply("Oke. Dua sore lagi, lalu pidato.", listOf(friend("fikri", 1)), listOf(t("Itu semangatnya"), t("Jumat jam 13, aula kampus"))))),
        Beat("fikri_s4f", "fikri", d(431, 20, all = setOf("peluang_ketua_tipis")), listOf(
            t("Jujur ya: peluangmu masih TIPIS. Banyak yang belum kenal kamu"),
            t("Dua sore kampanye lagi bisa mengubah banyak. Pidato Jumat juga"),
            t("Kalaupun kalah, kita tetap dapat pengalaman"),
        ), listOf(Reply("Aku coba sekuat tenaga.", listOf(friend("fikri", 1)), listOf(t("Itu yang penting"), t("Jumat jam 13, aula kampus"))))),
        Beat("fikri_s4b", "fikri", d(434, 19, all = setOf("ketua_himpunan")), listOf(
            t("HASIL PEMILIHAN"),
            t("Kamu menang. Selisihnya lumayan"),
            t("Anak-anak baru banyak yang memilihmu. Sore-sore kampanye itu terbayar"),
        ), listOf(
            Reply("Makasih, Fik. Aku nggak akan bisa tanpa kamu.", listOf(friend("fikri", 2), Effect.Var(Campus.SOSIAL, 4)), listOf(t("Selamat, Ketua"), t("Rapat pertama Kamis. Jangan lupa termos"))),
        )),
        Beat("fikri_s4g", "fikri", d(434, 19, all = setOf("kalah_pemilihan")), listOf(
            t("Hasilnya keluar. Kamu kalah tipis"),
            t("Ketua barunya minta kamu jadi sekretaris. Katanya pidatomu bikin dia mikir"),
            t("Tahun depan lagi? Aku masih punya selotip"),
        ), listOf(
            Reply("Aku terima jadi sekretaris. Makasih sudah berjuang, Fik.", listOf(friend("fikri", 2), Effect.Var(Campus.SOSIAL, 2), flag("sekretaris_himpunan")), listOf(t("Kamu kalah dengan cara yang bagus"), t("Ayo makan di warung ibuku. Aku traktir"))),
            Reply("Aku istirahat dulu dari himpunan, Fik.", listOf(friend("fikri", 1)), listOf(t("Paham. Kamu sudah berusaha"), t("Pintu himpunan tetap terbuka"))),
        )),
        Beat("putri_s4a", "putri", d(434, 19, all = setOf("dukung_putri_ketua")), listOf(
            t("Aku menang jadi ketua himpunan"),
            t("Setahun lalu aku bahkan nggak berani bilang tidak ke Ayah"),
            t("Kamu yang pertama nyebut namaku. Makasih"),
        ), listOf(
            Reply("Kamu pantas, Put. Selamat.", listOf(friend("putri", 3)), listOf(t("Aku mau kamu jadi penasihat. Nggak boleh nolak"), t("Hehe"))),
        )),

        // ------------------------------------------------------------ Bab 22. Day 435, Saturday: the essay contest
        Beat("seno_s4a", "seno", d(435, 9, all = setOf("jurnal_kampus")), listOf(
            t("Ada lomba karya tulis mahasiswa tingkat provinsi. Naskah dikirim paling lambat {tgl:448}."),
            t("Penelitian Tanjung Lentera kita bisa dikembangkan jadi karya tulis tentang nelayan dan musim angin barat."),
            t("Kamu, Putri dan Nayla bisa jadi satu tim. Tulis di perpustakaan kampus sore hari. Saya pembimbingnya."),
        ), listOf(
            Reply("Kami ikut, Pak.", listOf(friend("seno", 1), flag("lomba_karya_tulis")), listOf(t("Bagus. Mulai menulis Senin."), t("Jujur dan berdasarkan data, itu kuncinya."))),
            Reply("Semester ini saya penuh, Pak.", listOf(friend("seno", 1)), listOf(t("Saya mengerti."), t("Mungkin tahun depan."))),
        )),
        Beat("seno_s4b", "seno", d(435, 9, none = setOf("jurnal_kampus")), listOf(
            t("Ada lomba karya tulis mahasiswa tingkat provinsi. Naskah dikirim paling lambat {tgl:448}."),
            t("Kalau kamu punya ide tentang kehidupan di kampungmu, ini kesempatan."),
            t("Putri dan Nayla sedang mencari anggota tim. Mereka menulis di perpustakaan kampus sore hari."),
        ), listOf(
            Reply("Saya mau ikut tim mereka, Pak.", listOf(friend("seno", 1), flag("lomba_karya_tulis")), listOf(t("Bagus. Temui mereka di perpustakaan."), t("Saya tunggu kerangkanya."))),
            Reply("Terima kasih infonya, Pak.", emptyList(), listOf(t("Sama-sama."), t("Semoga lain kali."))),
        )),
        // Day 446, Wednesday: Pak Seno reads the draft (Lomba.essayChance).
        Beat("seno_s4e", "seno", d(446, 12, all = setOf("peluang_lomba_kuat")), listOf(
            t("Saya sudah membaca draf kalian. Menurut saya peluangnya kuat."),
            t("Rapikan daftar pustakanya. Naskahnya kalian kirim {tgl:448} dari perpustakaan kampus, sesudah sore terakhir menulis."),
        ), listOf(Reply("Baik, Pak. Terima kasih.", listOf(friend("seno", 1)), listOf(t("Sama-sama."), t("Saya bangga pada tim ini."))))),
        Beat("seno_s4f", "seno", d(446, 12, all = setOf("peluang_lomba_imbang")), listOf(
            t("Saya sudah membaca draf kalian. Peluangnya imbang."),
            t("Bagian datanya masih tipis. Satu atau dua sore lagi di perpustakaan akan sangat membantu."),
            t("Naskahnya kalian kirim {tgl:448} dari perpustakaan kampus, jadi masih ada sore ini dan besok."),
        ), listOf(Reply("Kami tambah datanya, Pak.", listOf(friend("seno", 1)), listOf(t("Bagus."), t("Jujur pada data, itu saja."))))),
        Beat("seno_s4g", "seno", d(446, 12, all = setOf("peluang_lomba_tipis")), listOf(
            t("Saya sudah membaca draf kalian. Terus terang, peluangnya masih tipis."),
            t("Naskahnya baru kerangka. Kalau bisa, luangkan sore-sore terakhir di perpustakaan."),
            t("Naskahnya kalian kirim {tgl:448}. Apa pun hasilnya, menulis itu sendiri pelajaran."),
        ), listOf(Reply("Saya usahakan, Pak.", listOf(friend("seno", 1)), listOf(t("Baik."), t("Saya tunggu."))))),
        Beat("nayla_s4d", "nayla", d(449, 9, all = setOf("naskah_tak_terkirim")), listOf(
            t("Kemarin batas kirimnya lewat"),
            t("Naskah kita belum jadi, jadi nggak terkirim. Aku sedih, tapi aku juga lega nggak memaksa"),
            t("Tahun depan kita mulai lebih awal ya?"),
        ), listOf(Reply("Tahun depan, dari minggu pertama.", listOf(friend("nayla", 1)), listOf(t("Janji"), t("Aku simpan kerangkanya"))))),
        Beat("nayla_s4e", "nayla", d(449, 9, all = setOf("naskah_dikirim_putri")), listOf(
            t("Putri yang menekan tombol kirim kemarin malam, jam 22.58"),
            t("Kamu nggak sempat datang ke perpustakaan, jadi kami rapikan berdua"),
            t("Bagianmu tetap ada. Namamu juga"),
        ), listOf(
            Reply("Maaf aku nggak datang. Makasih, Nay.", listOf(friend("nayla", 1), friend("putri", 1), Percaya.honest("nayla")), listOf(t("Nggak apa-apa"), t("Pengumumannya {tgl:456}"))),
            // A small lie: easier now, noted (Percaya). Putri sees the laptop in class two days later.
            Reply("Laptopku rusak kemarin, Nay. Maaf.", Percaya.lie("nayla", "laptop") + friend("putri", 1), listOf(t("Yah. Semoga cepat bisa dipakai lagi"), t("Pengumumannya {tgl:456}"))),
        )),
        Beat("nayla_s4_laptop", "nayla", d(451, 19, all = setOf("bohong_laptop")), listOf(
            t("Tadi Putri lihat kamu pakai laptop di kelas pagi. Katanya nyala dan baik-baik saja"),
            t("Aku nggak marah soal naskahnya. Tapi kenapa nggak bilang saja nggak sempat?"),
        ), listOf(
            Reply("Maaf, Nay. Aku malu, jadi cari alasan.", listOf(Percaya.change("nayla", 5)), listOf(t("Makasih sudah jujur sekarang"), t("Lain kali bilang saja. Aku lebih suka tahu"))),
            Reply("Laptopnya memang sempat rusak kok.", emptyList(), listOf(t("Oke"))),
        ), effects = Percaya.found("nayla", "laptop")),
        Beat("nayla_s4a", "nayla", d(456, 19, all = setOf("juara_karya_tulis", "ke_desa_penelitian")), listOf(
            t("Pengumuman lomba sudah keluar"),
            t("Kita juara 2 tingkat provinsi! Dapat uang pembinaan Rp 1.500.000 dibagi tiga"),
            t("Aku nangis di perpustakaan. Penjaganya sampai kasih tisu"),
        ), listOf(
            Reply("Nayla! Kita berhasil!", listOf(friend("nayla", 2), friend("putri", 1)), listOf(t("Bagianmu tentang Ayahmu yang paling dipuji juri"), t("Kita rayakan di Kafe Lentera ya"))),
        ), effects = listOf(Effect.Money(500_000, "Juara 2 lomba karya tulis (bagianmu)"))),
        Beat("nayla_s4f", "nayla", d(456, 19, all = setOf("juara_karya_tulis"), none = setOf("ke_desa_penelitian")), listOf(
            t("Pengumuman lomba sudah keluar"),
            t("Kita juara 2 tingkat provinsi! Dapat uang pembinaan Rp 1.500.000 dibagi tiga"),
            t("Aku nangis di perpustakaan. Penjaganya sampai kasih tisu"),
        ), listOf(
            Reply("Nayla! Kita berhasil!", listOf(friend("nayla", 2), friend("putri", 1)), listOf(t("Bagianmu tentang musim angin barat yang paling dipuji juri"), t("Kita rayakan di Kafe Lentera ya"))),
        ), effects = listOf(Effect.Money(500_000, "Juara 2 lomba karya tulis (bagianmu)"))),
        Beat("nayla_s4b", "nayla", d(456, 19, all = setOf("harapan_karya_tulis")), listOf(
            t("Pengumuman lomba sudah keluar"),
            t("Kita juara harapan! Dapat piagam dan uang pembinaan Rp 450.000 dibagi tiga"),
            t("Bukan juara 1, tapi namanya ada di daftar. Aku sudah foto pengumumannya lima kali"),
        ), listOf(
            Reply("Juara harapan itu tetap juara, Nay.", listOf(friend("nayla", 2), friend("putri", 1)), listOf(t("Kata Putri tahun depan kita incar juara 1"), t("Rayakan kecil-kecilan di Kafe Lentera?"))),
        ), effects = listOf(Effect.Money(150_000, "Juara harapan lomba karya tulis (bagianmu)"))),
        Beat("nayla_s4c", "nayla", d(456, 19, all = setOf("kalah_karya_tulis")), listOf(
            t("Pengumuman lomba sudah keluar. Kita belum masuk daftar juara"),
            t("Tapi juri menulis catatan: datanya jujur, tinggal dipertajam"),
            t("Aku tetap senang kita menulis bareng"),
        ), listOf(
            Reply("Aku juga, Nay. Tahun depan kita coba lagi.", listOf(friend("nayla", 2), friend("putri", 1)), listOf(t("Janji ya"), t("Aku simpan catatan jurinya"))),
        )),

        // ------------------------------------------------------------ Bab 23. Day 463, Saturday: the fourth midterms, and a song
        Beat("seno_s4c", "seno", d(463, 9), listOf(
            t("Pengingat: UTS semester empat {tg:465} sampai {tg:469}."),
            t("Setelah semester ini, tahun depan ada Kuliah Kerja Nyata. Mulai pikirkan desa tujuan."),
            t("Semoga lancar."),
        ), listOf(
            Reply("Saya ingin KKN di Tanjung Lentera, Pak.", listOf(friend("seno", 1), flag("kkn_desa")), listOf(t("Itu bisa diusulkan."), t("Kamu sudah punya hubungan baik dengan warganya."))),
            Reply("Terima kasih, Pak. Saya pikirkan dulu.", emptyList(), listOf(t("Silakan."), t("Masih ada waktu."))),
        )),
        Beat("reza_s4a", "reza", d(470, 20), listOf(
            t("Senja Akustik rekam lagu pertama. Judulnya Peron Sore"),
            t("Liriknya tentang orang yang datang dari jauh, lalu merasa pulang di kota baru"),
            t("Itu tentang kamu sebenarnya. Jangan geer"),
        ), listOf(
            Reply("Aku dengar sekarang. Kamu hebat, Rez.", listOf(friend("reza", 2)), listOf(t("Gilang nangis waktu rekaman. Dia bilang kena debu"), t("Sabtu kami main di Kafe Lentera lagi"))),
        ), effects = listOf(flag("lagu_peron_sore"))),

        // ------------------------------------------------------------ Bab 24. Nadia comes to the city (or not)
        Beat("ibu_s4a", "ibu", d(477, 19, none = setOf("dukung_nadia_kota", "nadia_sma_desa")), listOf(
            t("Nak, pengumuman SMA sudah keluar"),
            t("Nadia diterima di SMA Negeri 2 Kota Senja. Dan juga di SMA di desa"),
            t("Ibu dan Ayah ikut maunya Nadia. Tapi kami ingin tahu pendapatmu dulu"),
        ), listOf(
            Reply("Kalau dia mau di kota, aku yang jaga, Bu.", listOf(friend("ibu", 2), friend("nadia", 2), flag("nadia_ke_kota")), listOf(t("Ibu tenang kalau ada kamu"), t("Dia akan kos dekat kosmu, di tempat Bu Hartini"))),
            Reply("Di desa dia dekat Ibu dan Ayah. Itu juga berharga.", listOf(friend("ibu", 1), flag("nadia_di_desa")), listOf(t("Iya. Nadia juga bilang begitu semalam"), t("Dia akan sering telepon kamu"))),
        )),
        Beat("ibu_s4b", "ibu", d(477, 19, all = setOf("dukung_nadia_kota")), listOf(
            t("Nak, pengumuman SMA sudah keluar"),
            t("Nadia diterima di SMA Negeri 2 Kota Senja. Dan juga di SMA di desa"),
            t("Kamu kan dulu sudah bilang ke Nadia mau bantu yakinkan Ibu. Dia ingat terus. Jadi sekarang Ibu tanya langsung"),
        ), listOf(
            Reply("Kalau dia mau di kota, aku yang jaga, Bu.", listOf(friend("ibu", 2), friend("nadia", 2), flag("nadia_ke_kota")), listOf(t("Ibu tenang kalau ada kamu"), t("Dia akan kos dekat kosmu, di tempat Bu Hartini"))),
            Reply("Di desa dia dekat Ibu dan Ayah. Itu juga berharga.", listOf(friend("ibu", 1), flag("nadia_di_desa")), listOf(t("Iya. Nadia juga bilang begitu semalam"), t("Dia akan sering telepon kamu"))),
        )),
        Beat("ibu_s4c", "ibu", d(477, 19, all = setOf("nadia_sma_desa")), listOf(
            t("Nak, pengumuman SMA sudah keluar"),
            t("Nadia diterima di SMA Negeri 2 Kota Senja. Dan juga di SMA di desa"),
            t("Dulu kamu bilang ke Nadia SMA di desa juga bisa membawanya ke kampus. Dia masih menimbang itu. Kamu sekarang gimana?"),
        ), listOf(
            Reply("Kalau dia mau di kota, aku yang jaga, Bu.", listOf(friend("ibu", 2), friend("nadia", 2), flag("nadia_ke_kota")), listOf(t("Ibu tenang kalau ada kamu"), t("Dia akan kos dekat kosmu, di tempat Bu Hartini"))),
            Reply("Di desa dia dekat Ibu dan Ayah. Itu juga berharga.", listOf(friend("ibu", 1), flag("nadia_di_desa")), listOf(t("Iya. Nadia juga bilang begitu semalam"), t("Dia akan sering telepon kamu"))),
        )),
        Beat("nadia_s4a", "nadia", d(492, 19, all = setOf("nadia_ke_kota")), listOf(
            t("Kak, aku sudah sampai kos! Bu Hartini galak tapi kasih teh"),
            t("Kamarku kecil tapi jendelanya menghadap Bukit Senja"),
            t("Besok antar aku ke sekolah ya? Sekali saja. Biar nggak nyasar"),
        ), listOf(
            Reply("Besok jam 6 Kakak jemput.", listOf(friend("nadia", 2), flag("antar_nadia_sma")), listOf(t("Jangan telat. Aku nggak mau terlambat di hari pertama"), t("Ketemu di depan Warung Bu Sri ya"))),
            Reply("Kakak ada kelas pagi. Nanti sore Kakak mampir ke kosmu.", listOf(friend("nadia", 1), flag("nadia_sore_dijenguk")), listOf(t("Oke deh. Aku jalan sendiri"), t("Tapi sore beneran mampir ya"))),
        )),
        Beat("nadia_s4c", "nadia", d(492, 21, all = setOf("nadia_ke_kota", "surat_nadia")), listOf(
            t("Oh iya Kak, surat ulang tahun dari Kakak dulu aku bawa ke kota"),
            t("Aku tempel di dalam lemari. Biar tiap pagi kebaca"),
        ), listOf(
            Reply("Kakak nggak nyangka kamu masih simpan.", listOf(friend("nadia", 1)), listOf(t("Ya iyalah"), t("Itu surat pertama yang pernah aku dapat"), t("Selamat malam, Kak"))),
        )),
        Beat("nadia_s4d", "nadia", d(493, 8, all = setOf("antar_nadia_sma"), none = setOf("nadia_hari_pertama")), listOf(
            t("Kak, aku sudah jalan sendiri ke sekolah"),
            t("Nggak nyasar kok! Cuma salah belok sekali"),
            t("Kakak ketiduran ya? Hehe. Nggak apa-apa"),
        ), listOf(
            Reply("Maaf, Dik. Kakak ketiduran. Semangat hari pertama!", listOf(friend("nadia", 1)), listOf(t("Siap! Nanti aku cerita"), t("Sore traktir es teh ya, sebagai hukuman"))),
        )),
        Beat("nadia_s4e", "nadia", d(493, 17, all = setOf("nadia_sore_dijenguk")), listOf(
            t("Kak, hari pertama selesai"),
            t("Teman sebangkuku dari Kota Pelabuhan. Dia juga anak kos"),
            t("Jadi mampir? Aku di kos Bu Hartini"),
        ), listOf(
            Reply("Kakak ke sana. Bawa martabak.", listOf(friend("nadia", 2), flag("nadia_hari_pertama")), listOf(t("MARTABAK"), t("Bu Hartini juga suka yang cokelat"))),
        )),
        Beat("nadia_s4f", "nadia", d(492, 20, all = setOf("nadia_ke_kota", "dukung_nadia_kota")), listOf(
            t("Kak, ingat nggak dulu Kakak bilang kita yakinkan Ibu bareng-bareng?"),
            t("Berhasil! Sekutu terbaik sedunia"),
        ), listOf(
            Reply("Kamu yang berjuang, Dik. Kakak cuma bantu.", listOf(friend("nadia", 1)), listOf(t("Tetap saja"), t("Makasih, Kak"), t("Besok aku pakai seragam baru!"))),
        )),
        Beat("nadia_s4g", "nadia", d(493, 20, all = setOf("nadia_di_desa", "nadia_sma_desa")), listOf(
            t("Kak, kata Kakak dulu SMA di desa juga bisa membawaku ke kampus"),
            t("Aku pegang itu. Hari pertama sudah aku tulis di buku target"),
        ), listOf(
            Reply("Kakak bangga sama kamu.", listOf(friend("nadia", 1)), listOf(t("Hehe"), t("Target nomor satu: kampus Kakak"), t("Nomor dua: juara badminton lagi"))),
        )),
        Beat("nadia_s4b", "nadia", d(493, 19, all = setOf("nadia_di_desa")), listOf(
            t("Kak, hari pertama SMA di desa"),
            t("Aku jadi ketua kelas! Kayak Kak Fikri katanya"),
            t("Nanti aku kuliah di kampusmu. Tunggu aku ya"),
        ), listOf(
            Reply("Kakak tunggu. Belajar yang rajin, Ketua.", listOf(friend("nadia", 2)), listOf(t("Siap, Kak"), t("Nanti aku telepon tiap Minggu"))),
        )),

        // ------------------------------------------------------------ Bab 25. Day 512, Saturday: the fourth finals
        Beat("seno_s4d", "seno", d(512, 9), listOf(
            t("Jadwal UAS semester empat: {tg:528} sampai {tg:532}."),
            t("Dua tahun kuliah kalian akan selesai. Saya senang melihat perkembangan kelas ini."),
            t("Beasiswa prestasi tetap berlaku untuk IP 3,50 ke atas."),
        ), listOf(
            Reply("Terima kasih atas bimbingannya selama dua tahun, Pak.", listOf(friend("seno", 2)), listOf(t("Masih dua tahun lagi."), t("Jangan berpamitan dulu."))),
        )),

        // ------------------------------------------------------------ Bab 26. Two years
        Beat("gkelas_s4a", "grup_kelas", d(546, 17), listOf(
            g("salsa", "Dua tahun! Bukit Senja nanti malam, foto ketiga?"),
            g("reza", "Aku bawa gitar. Lagu Peron Sore versi akustik"),
            g("putri", "Aku bawa kue. Buatan sendiri, jangan protes"),
            g("gilang", "Aku bawa diri"),
        ), listOf(
            Reply("Aku datang. Jam 7 di Bukit Senja.", listOf(friend("salsa", 1), friend("reza", 1), friend("putri", 1), friend("gilang", 1), flag("bukit_dua_tahun")), listOf(g("fikri", "Termos teh siap"), g("nayla", "Aku bawa senter dua, seperti biasa"))),
        )),
        Beat("gkel_s4a", "grup_keluarga", d(560, 19), listOf(
            g("ibu", "Dua tahun, Nak. Separuh jalan"),
            g("ayah", "Lentera Kecil sudah dicat ulang. Biru, warna kampusmu"),
            g("nadia", "Aku juga mau kuliah di sana. Catat ya"),
            g("ibu", "Ibu doakan kalian berdua"),
        ), listOf(
            Reply("Dua tahun lagi. Aku sayang kalian.", listOf(friend("ibu", 1), friend("ayah", 1), friend("nadia", 1)), listOf(g("ayah", "Ayah juga."), g("nadia", "Kakak lebay, edisi kedua"))),
        ), effects = listOf(flag("tahun2_selesai"))),
    )

    val scenes = listOf(
        Scene("pemilihan_ketua", "Pemilihan ketua himpunan", Cond(dayFrom = 434, dayTo = 434, from = 12 * 60 + 30, until = 15 * 60, at = "kantor", all = LIFE + setOf("calon_ketua")), listOf(
            Say("", "Aula kampus penuh. Kursi plastik berderet sampai pintu, dan anak-anak baru duduk paling depan."),
            Say("Fikri", "Tiga menit. Tarik napas. Bicara yang kamu tahu.", Mood.SENYUM),
            Say("", "Namamu dipanggil. Mikrofonnya berdengung sebentar, lalu aula menjadi sunyi."),
            Choose(listOf(
                Option("Bercerita tentang hari pertamamu sebagai perantau", listOf(Effect.Var(Lomba.PIDATO, 10)), listOf(
                    Say("", "Kamu bercerita soal tas yang terlalu berat, kos yang tidak kamu kenal, dan grup kelas yang menyelamatkanmu."),
                    Say("", "Beberapa anak baru mengangguk pelan. Satu orang menyeka mata."))),
                Option("Menyebut tiga program kerja yang jelas", listOf(Effect.Var(Lomba.PIDATO, 8)), listOf(
                    Say("", "Bank soal untuk adik tingkat, daftar kos murah yang diperbarui tiap bulan, dan malam keakraban yang tidak mahal."),
                    Say("", "Seorang dosen di barisan belakang mencatat sesuatu."))),
                Option("Pidato singkat dan bercanda", listOf(Effect.Var(Lomba.PIDATO, 3)), listOf(
                    Say("", "Aula tertawa dua kali. Tapi saat kamu turun panggung, kamu tidak yakin mereka ingat apa yang kamu janjikan."))),
            )),
            Say("", "Kotak suara ditutup pukul tiga. Panitia menghitung di ruang himpunan."),
            Say("Fikri", "Hasilnya diumumkan malam ini. Apa pun hasilnya, kamu sudah berdiri di sana.", Mood.SENYUM),
        ), effects = listOf(Effect.Need(Needs.WARAS, -4), Effect.Time(60))),
        Scene("kirim_naskah", "Mengirim naskah lomba", Cond(dayFrom = 448, dayTo = 448, from = 13 * 60, until = 22 * 60, at = "kantor", all = LIFE + setOf("lomba_karya_tulis"), none = setOf(Lomba.SENT), minVar = Lomba.NASKAH to 1), listOf(
            Say("", "Perpustakaan kampus hampir kosong. Putri membaca naskah dari layar laptop dengan suara pelan, Nayla mencocokkan angka di tabel."),
            Say("Putri", "Halaman tujuh sudah. Daftar pustaka sudah. Tinggal kamu yang tekan tombolnya.", Mood.SENYUM),
            Choose(listOf(
                Option("Kirim sekarang", emptyList(), listOf(
                    Say("", "Tombol kirim ditekan. Layar menampilkan tanda centang hijau. Kalian bertiga bertepuk tangan pelan, takut ditegur penjaga."))),
                Option("Baca sekali lagi dari awal, lalu kirim", listOf(Effect.Var(Lomba.NASKAH, 1), Effect.Time(60)), listOf(
                    Say("", "Kamu menemukan dua angka yang tertukar di tabel. Nayla memelukmu. Lalu tombol kirim ditekan."))),
            )),
            Say("Nayla", "Pengumumannya {tgl:456}. Sampai saat itu, jangan buka laptop ini lagi.", Mood.SENYUM),
        ), effects = listOf(flag(Lomba.SENT), friend("putri", 1), friend("nayla", 1), Effect.Time(30))),
        Scene("kafe_harapan", "Merayakan juara harapan", Cond(dayFrom = 457, dayTo = 457, from = 18 * 60 + 30, until = 22 * 60, at = "kafe", all = LIFE + setOf("harapan_karya_tulis")), listOf(
            Say("", "Kafe Lentera, meja pojok yang sama dengan setahun lalu. Piagam juara harapan berdiri di antara tiga gelas teh."),
            Say("Putri", "Ayahku bilang, harapan itu awal yang bagus. Dia tidak bilang kurang.", Mood.SENYUM),
            Say("Nayla", "Tahun depan kita mulai dari minggu pertama.", Mood.SENYUM),
        ), effects = listOf(friend("putri", 1), friend("nayla", 1), Effect.Need(Needs.WARAS, 10))),
        Scene("kafe_juara", "Merayakan karya tulis", Cond(dayFrom = 457, dayTo = 457, from = 18 * 60 + 30, until = 22 * 60, at = "kafe", all = LIFE + setOf("juara_karya_tulis")), listOf(
            Say("", "Kafe Lentera, meja pojok yang sama dengan setahun lalu. Putri memesan kue cokelat, Nayla memesan teh."),
            Say("Putri", "Ayahku menelepon. Dia bilang bangga. Kata itu langka sekali dari dia.", Mood.SENYUM),
            Say("Nayla", "Ibuku mau memajang piagamnya di warung.", Mood.SENYUM),
            Say("", "Kamu mengirim foto piagam itu ke grup keluarga. Ayah membalas dengan satu kalimat panjang, pertama kalinya."),
        ), effects = listOf(friend("putri", 1), friend("nayla", 1), Effect.Need(Needs.WARAS, 15))),
        Scene("antar_nadia_sma", "Hari pertama Nadia", Cond(dayFrom = 493, dayTo = 493, from = 5 * 60 + 45, until = 7 * 60 + 30, at = "warung", all = LIFE + setOf("antar_nadia_sma")), listOf(
            Say("", "Nadia menunggu di depan Warung Bu Sri dengan seragam putih abu-abu yang masih kaku. Ia berjalan setengah langkah di belakangmu menuju SMA Negeri 2."),
            Say("Nadia", "Kak, kalau nanti aku nggak punya teman gimana?", Mood.SEDIH),
            Say("", "Kamu bercerita soal Nayla yang dulu takut bicara, dan Gilang yang dulu nilai Statistika-nya 41. Nadia tertawa."),
            Say("Nadia", "Oke. Aku masuk. Jangan lihat aku, malu.", Mood.SENYUM),
        ), effects = listOf(friend("nadia", 2), flag("nadia_hari_pertama"))),
        Scene("bukit_dua_tahun", "Dua tahun di Bukit Senja", Cond(dayFrom = 546, dayTo = 546, from = 18 * 60 + 30, until = 22 * 60, at = "bukit", all = LIFE + setOf("bukit_dua_tahun")), listOf(
            Say("", "Reza memetik lagu Peron Sore. Semua sudah hafal refrainnya."),
            Say("", "Salsa memasang kamera di atas batu dan berlari ke barisan. Lampu kota menyala di bawah kalian."),
            Say("Fikri", "Dua tahun lagi kita di sini, pakai toga.", Mood.SENYUM),
            Say("", "Kamu memandang kota itu lama. Kota yang dulu asing, sekarang penuh nama yang kamu kenal."),
        ), effects = listOf(flag("foto_dua_tahun"), Effect.Need(Needs.WARAS, 20))),
    )

    val calendar = listOf(
        CalEvent(424, "13.00", "Kampanye himpunan di Kampus, tiap sore sampai {tgl:433}", Cond(all = LIFE + setOf("calon_ketua")), open = "map:kantor"),
        CalEvent(434, "13.00", "Pemilihan ketua himpunan di aula kampus", Cond(all = LIFE + setOf("calon_ketua")), open = "map:kantor"),
        CalEvent(434, "13.00", "Pemilihan ketua himpunan: Putri maju", Cond(all = LIFE + setOf("dukung_putri_ketua")), open = "map:kantor"),
        CalEvent(437, "13.00", "Menulis naskah lomba di perpustakaan kampus, sore hari sampai {tgl:448}", Cond(all = LIFE + setOf("lomba_karya_tulis")), open = "map:kantor"),
        CalEvent(448, "13.00", "Batas kirim lomba karya tulis: kirim dari perpustakaan kampus", Cond(all = LIFE + setOf("lomba_karya_tulis"), none = setOf(Lomba.SENT)), open = "map:kantor"),
        CalEvent(457, "19.00", "Merayakan hasil lomba di Kafe Lentera", Cond(all = LIFE + setOf("harapan_karya_tulis")), open = "map:kafe"),
        CalEvent(457, "19.00", "Merayakan hasil lomba di Kafe Lentera", Cond(all = LIFE + setOf("juara_karya_tulis")), open = "map:kafe"),
        CalEvent(465, "08.00", "UTS semester empat mulai", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(493, "06.00", "Mengantar Nadia ke SMA (bertemu di Warung Bu Sri)", Cond(all = LIFE + setOf("antar_nadia_sma")), open = "map:warung"),
        CalEvent(528, "08.00", "UAS semester empat mulai", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(546, "19.00", "Foto dua tahun di Bukit Senja", Cond(all = LIFE + setOf("bukit_dua_tahun")), open = "map:bukit"),
    )
}
