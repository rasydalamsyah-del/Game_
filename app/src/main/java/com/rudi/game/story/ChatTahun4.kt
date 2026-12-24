package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Say

/**
 * Year four (days 841 to 1120, docs/CERITA-LANJUTAN.md): the thesis and graduation.
 *
 * Semester seven: lectures from Monday, day 843; the thesis topic in the first week; the proposal
 * seminar on Tuesday, day 900; midterms days 885 to 889; finals days 948 to 952. The break
 * (953 to 980) is for fieldwork. Ramadan comes in semester eight (Tanggal.ramadans, the fourth).
 * Semester eight: lectures from day 983 and afternoons of writing (Skripsi.kt); the defence on
 * day 1062 or 1083; graduation (wisuda) on Thursday, day 1105.
 *
 * Bab 34 "Semester tujuh" (841 to 868), Bab 35 "Proposal" (869 to 915), Bab 36 "Akhir semester tujuh"
 * (916 to 952), Bab 37 "Penelitian" (953 to 980), Bab 38 "Semester delapan" (981 to 1035),
 * Bab 39 "Sidang" (1036 to 1090) and Bab 40 "Wisuda" (1091 to 1120).
 */
object ChatTahun4 {
    private val LIFE = setOf(Life.DONE)
    private val NOT_LATE = setOf("bab1_akhir_terlambat")
    /** Ramadan of the fourth year (Tanggal.ramadans), the fourth of the story. */
    private val R3 get() = Tanggal.ramadans[3]

    private fun d(day: Int, h: Int, m: Int = 0, all: Set<String> = emptySet(), none: Set<String> = emptySet()) =
        Cond(dayFrom = day, dayTo = day, from = h * 60 + m, all = LIFE + all, none = none)
    /** A chat that may come on any day of [days], the first evening it can. */
    private fun dr(days: IntRange, h: Int, all: Set<String> = emptySet(), none: Set<String> = emptySet()) =
        Cond(dayFrom = days.first, dayTo = days.last, from = h * 60, all = LIFE + all, none = none)

    private fun t(text: String) = Msg(false, text)
    private fun g(who: String, text: String) = Msg(false, text, from = who)

    val beats: List<Beat> = listOf(
        // ------------------------------------------------------------ Bab 34. Day 841, Saturday: the last year
        Beat("gkelas_t4a", "grup_kelas", d(841, 10), listOf(
            g("salsa", "Tahun keempat. Tahun terakhir. Aku sudah mulai sedih dari sekarang"),
            g("gilang", "Sedihnya nanti saja, Sal. Sekarang skripsi dulu"),
            g("putri", "Gilang bilang skripsi dulu. Catat tanggalnya, ini sejarah"),
            g("fikri", "Pak Seno minta judul skripsi minggu ini. Jangan lupa"),
        ), listOf(
            Reply("Tahun terakhir, kita selesaikan sama-sama.", listOf(friend("fikri", 1), friend("salsa", 1)), listOf(g("nayla", "Sama-sama sampai toga"), g("reza", "Aku siapkan lagu wisuda dari sekarang"))),
        )),
        Beat("seno_t4a", "seno", d(845, 9), listOf(
            t("Selamat pagi. Saya menunggu judul skripsimu."),
            t("Pilih yang membuatmu penasaran. Kamu akan hidup dengannya satu tahun penuh."),
            t("Dari catatan saya, ada dua hal yang sering kamu tulis: desa pesisir dan pasar kota."),
        ), listOf(
            Reply("Nelayan Tanjung Lentera dan musim angin barat, Pak.", listOf(friend("seno", 2), flag("skripsi_pesisir")), listOf(t("Bagus. Kamu kenal tempatnya, tapi jangan sampai merasa sudah tahu jawabannya."), t("Libur semester nanti, kamu turun ke lapangan."))),
            Reply("Pedagang Pasar Malam Kota Senja, Pak.", listOf(friend("seno", 2), flag("skripsi_kota")), listOf(t("Bagus. Pasar itu ramai, tapi jarang ditanya."), t("Libur semester nanti, kamu wawancara pedagangnya satu per satu."))),
        )),
        Beat("seno_t4a2", "seno", dr(848..860, 9, all = setOf("judul_dari_seno")), listOf(
            t("Saya belum menerima judul darimu, jadi saya catat sementara: pedagang Pasar Malam Kota Senja."),
            t("Pasar itu dekat kampus, jadi kamu tidak perlu biaya ke desa untuk penelitian."),
            t("Kalau ada yang mengganjal, Kamis sore ruangan saya terbuka."),
        ), listOf(
            Reply("Maaf, Pak. Pasar Malam saja, saya mulai sekarang.", listOf(friend("seno", 1)), listOf(t("Baik."), t("Jawab pesan saya lebih cepat lain kali. Sidang nanti tidak menunggu."))),
        )),
        Beat("nadia_t4a", "nadia", d(855, 20, all = setOf("nadia_ke_kota")), listOf(
            t("Kak, guru BK tanya aku mau kuliah apa"),
            t("Aku jawab Pendidikan Olahraga. Biar bisa jadi pelatih badminton anak-anak di desa"),
            t("Dia bilang itu jawaban paling yakin yang dia dengar minggu ini"),
        ), listOf(
            Reply("Itu cocok sekali buat kamu, Dik.", listOf(friend("nadia", 2), flag("cita_nadia_pelatih")), listOf(t("Hehe"), t("Kakak orang pertama yang aku kasih tahu, sebelum Ibu"))),
            Reply("Bagus. Pikirkan pelan-pelan, masih ada waktu.", listOf(friend("nadia", 1), flag("cita_nadia_pelatih")), listOf(t("Iya"), t("Tapi aku sudah yakin, Kak"))),
        )),
        Beat("nadia_t4b", "nadia", d(855, 20, all = setOf("nadia_di_desa")), listOf(
            t("Kak, Pak Kades minta aku melatih anak-anak SD main badminton tiap Minggu"),
            t("Lapangannya cuma tanah depan balai desa. Netnya dari jaring bekas Ayah"),
            t("Aku mau kuliah Pendidikan Olahraga nanti. Biar bisa melatih beneran"),
        ), listOf(
            Reply("Kakak bangga, Dik. Itu cita-cita yang bagus.", listOf(friend("nadia", 2), flag("cita_nadia_pelatih")), listOf(t("Makasih, Kak"), t("Ayah bilang netnya harus diganti kalau aku sudah juara"))),
        )),
        Beat("aira_t4a", "aira", Cond(dayFrom = 850, dayTo = 860, from = 20 * 60, all = LIFE + setOf("skripsi_pesisir"), none = NOT_LATE), listOf(
            t("Aku juga mulai skripsi. Kualitas air di dermaga Kota Pelabuhan"),
            t("Tiap pagi ambil sampel, tiap malam menghitung. Kadang aku bicara sendiri dengan tabung reaksi"),
            t("Skripsimu tentang apa?"),
        ), listOf(
            Reply("Nelayan Tanjung Lentera dan musim angin barat. Nanti kita saling baca bab pertama.", listOf(love(2), flag("baca_skripsi_aira")), listOf(t("Deal. Laut kita sama, cuma beda dermaga"), t("Tapi jangan dikoreksi pakai tinta merah"), t("Aku trauma"))),
            Reply("Tentang nelayan desaku. Kamu baca nanti waktu sudah jadi.", listOf(love(1)), listOf(t("Desamu? Pasti Ayahmu masuk bab empat"), t("Oke, aku tunggu versi jadinya"))),
        )),
        Beat("aira_t4a_b", "aira", Cond(dayFrom = 850, dayTo = 860, from = 20 * 60, all = LIFE + setOf("skripsi_kota"), none = NOT_LATE), listOf(
            t("Aku juga mulai skripsi. Kualitas air di dermaga Kota Pelabuhan"),
            t("Tiap pagi ambil sampel, tiap malam menghitung. Kadang aku bicara sendiri dengan tabung reaksi"),
            t("Skripsimu tentang apa?"),
        ), listOf(
            Reply("Pedagang Pasar Malam Kota Senja. Nanti kita saling baca bab pertama.", listOf(love(2), flag("baca_skripsi_aira")), listOf(t("Deal. Pasar malam yang dekat stasiun itu?"), t("Tapi jangan dikoreksi pakai tinta merah"), t("Aku trauma"))),
            Reply("Tentang pasar malam dekat stasiun. Kamu baca nanti waktu sudah jadi.", listOf(love(1)), listOf(t("Yang ada martabaknya? Aku iri"), t("Oke, aku tunggu versi jadinya"))),
        )),
        Beat("fikri_t4a", "fikri", d(862, 20), listOf(
            t("Seminar proposal kita {tgl:900}"),
            t("Aku pinjam ruang kelas kosong Senin sore buat latihan presentasi. Gantian jadi penguji"),
            t("Putri sudah daftar jadi penguji galak"),
        ), listOf(
            Reply("Aku ikut latihan. Biar nggak gemetar di depan Bu Wening.", listOf(friend("fikri", 2), flag("latihan_proposal")), listOf(t("Siap"), t("Bawa slide, bawa air minum, bawa mental"))),
            Reply("Aku latihan sendiri saja di kos, Fik.", listOf(friend("fikri", 1)), listOf(t("Oke"), t("Kalau berubah pikiran, ruangnya masih kosong"))),
        )),

        // ------------------------------------------------------------ Bab 35. The proposal
        Beat("seno_t4b", "seno", d(875, 9), listOf(
            t("Jadwal seminar proposal: {tgl:900}, pukul 09.00, di Kampus."),
            t("Penguji: saya dan Bu Wening. Sepuluh menit presentasi, dua puluh menit pertanyaan."),
            t("Jangan hafalkan slide. Pahami pertanyaanmu sendiri."),
        ), listOf(
            Reply("Siap, Pak. Saya datang.", listOf(friend("seno", 1)), listOf(t("Bagus."), t("Bu Wening suka mahasiswa yang berani bilang belum tahu."))),
        )),
        Beat("reza_t4a", "reza", d(880, 21), listOf(
            t("Senja Akustik bikin album kecil. Lima lagu, direkam di kamar kos Gilang"),
            t("Peluncurannya di Kafe Lentera, {tgl:910} jam 7 malam"),
            t("Lagu keempat judulnya Bukit Tiga Tahun. Kamu tahu itu tentang siapa"),
        ), listOf(
            Reply("Aku datang, Za. Kursi paling depan.", listOf(friend("reza", 2), flag("datang_rilis_reza")), listOf(t("Kursinya plastik, tapi paling depan"), t("Makasih"))),
            Reply("Kalau sempat aku mampir. Selamat, Za!", listOf(friend("reza", 1)), listOf(t("Makasih"), t("Nanti aku kirim lagunya"))),
        )),
        Beat("putri_t4a", "putri", d(893, 20), listOf(
            t("Aku diterima magang di klinik konseling kampus. Mulai semester depan"),
            t("Ayahku yang antar aku wawancara. Dia menunggu di parkiran dua jam"),
            t("Dia tidak bilang apa-apa. Tapi dia beli martabak di jalan pulang"),
        ), listOf(
            Reply("Martabak itu artinya dia bangga, Put.", listOf(friend("putri", 2)), listOf(t("Aku tahu"), t("Aku makan tiga potong sambil senyum"))),
        )),
        Beat("seno_t4c", "seno", d(901, 9, all = setOf("seminar_susulan"), none = setOf("proposal_diterima")), listOf(
            t("Kemarin kamu tidak datang ke seminar proposal."),
            t("Saya beri satu jadwal lagi: {tgl:914}, pukul 09.00. Bu Wening sudah setuju."),
            t("Kalau ada masalah, bilang saja. Saya lebih suka kabar daripada kursi kosong."),
        ), listOf(
            Reply("Maaf, Pak. Saya datang tanggal itu.", listOf(friend("seno", 1)), listOf(t("Baik."), t("Saya tunggu."))),
        )),
        Beat("seno_t4c2", "seno", d(915, 9, all = setOf("proposal_terlambat")), listOf(
            t("Proposalmu saya terima lewat surel. Tidak ideal, tapi isinya cukup."),
            t("Kamu tertinggal dari teman-temanmu. Kejar di semester delapan."),
            t("Pintu ruangan saya terbuka tiap Kamis sore."),
        ), listOf(
            Reply("Terima kasih, Pak. Saya kejar.", listOf(friend("seno", 1)), listOf(t("Saya pegang kata-katamu."))),
        )),

        // ------------------------------------------------------------ The fourth Ramadan (semester eight)
        Beat("ramadan_3", "grup_keluarga", d(R3.start - 1, 19), listOf(
            g("ibu", "Besok puasa pertama. Ramadan keempat kamu jauh dari rumah, Nak"),
            g("ayah", "Sahur jangan cuma air putih."),
            g("nadia", "Aku bangunin Kakak lewat telepon jam 3. Siap-siap"),
        ), listOf(
            Reply("Selamat berpuasa semua. Nadia, jangan telepon jam 3.", listOf(friend("ibu", 1), friend("nadia", 1)), listOf(g("nadia", "Jam 3 lewat lima, oke"), g("ibu", "Selamat berpuasa, Nak"))),
        )),
        Beat("lebaran3_ajak", "grup_keluarga", d(R3.lebaran - 6, 19), listOf(
            g("ibu", "Lebaran tahun ini jatuh di tengah semester skripsimu ya, Nak"),
            g("ibu", "Kampus libur {tg:${R3.holiday.first}} sampai {tg:${R3.holiday.last}}. Pulang sebentar bisa?"),
            g("ayah", "Kalau mau belajar, kamar Ayah siapkan. Rumah sepi kalau malam."),
        ), listOf(
            Reply("Pulang, Bu. Kereta pagi {tgl:${R3.lebaran - 1}}, balik sebelum kuliah mulai lagi.", listOf(friend("ibu", 2), flag("mudik_lebaran3")), listOf(g("ibu", "Alhamdulillah"), g("nadia", "Lebaran terakhir Kakak sebagai mahasiswa!"))),
            Reply("Maaf, Bu. Aku belajar di kota. Aku telepon pagi Lebaran.", listOf(friend("ibu", 1)), listOf(g("ibu", "Ya sudah. Belajar yang tenang, Nak"), g("ayah", "Ayah kirim rendang lewat kereta."))),
        )),
        Beat("lebaran3_jauh", "grup_keluarga", d(R3.lebaran, 8, none = setOf("mudik_lebaran3_pulang")), listOf(
            g("ibu", "Mohon maaf lahir dan batin, Nak"),
            g("nadia", "Ini ketupat bagian Kakak. Aku makan, tapi sudah aku foto dulu"),
            g("ayah", "Lulus nanti, Lebaran di rumah."),
        ), listOf(
            Reply("Mohon maaf lahir dan batin, semua. Aku rindu.", listOf(friend("ibu", 1), friend("ayah", 1)), listOf(g("ibu", "Kami juga, Nak"), g("nadia", "Rindu ketupatnya atau aku?"))),
        )),

        // ------------------------------------------------------------ Bab 37. Fieldwork
        Beat("seno_t4d", "seno", d(953, 9, all = setOf("proposal_diterima", "skripsi_pesisir")), listOf(
            t("UAS selesai. Sekarang lapangan."),
            t("Turun ke Tanjung Lentera antara {tg:956} dan {tg:966}. Kereta pagi, satu minggu di sana."),
            t("Bawa buku catatan, bukan hanya ponsel. Nelayan bicara lebih jujur pada orang yang menulis."),
        ), listOf(
            Reply("Baik, Pak. Ayah sudah menunggu di dermaga.", listOf(friend("seno", 1)), listOf(t("Bagus."), t("Tanyakan juga apa yang tidak mereka tanyakan pada diri sendiri."))),
        )),
        Beat("seno_t4d2", "seno", d(953, 9, all = setOf("proposal_diterima", "skripsi_kota")), listOf(
            t("UAS selesai. Sekarang lapangan."),
            t("Wawancara pedagang Pasar Malam antara {tg:956} dan {tg:966}, malam hari, waktu pasar ramai."),
            t("Beli sesuatu dari tiap pedagang yang kamu tanya. Itu sopan, dan mereka jadi bercerita."),
        ), listOf(
            Reply("Baik, Pak. Saya siapkan uang receh.", listOf(friend("seno", 1)), listOf(t("Bagus."), t("Dan perut kosong."))),
        )),
        Beat("ayah_t4a", "ayah", d(954, 19, all = setOf("skripsi_pesisir")), listOf(
            t("Ayah sudah bilang Pak Karta dan nelayan lain. Mereka mau ditanya."),
            t("Kamarmu Ibu rapikan. Nadia pindah tidur ke ruang tengah."),
            t("Jangan bawa banyak baju. Di sini panas."),
        ), listOf(
            Reply("Makasih, Yah. Aku datang naik kereta pagi.", listOf(friend("ayah", 2)), listOf(t("Ayah jemput."), t("Seperti biasa."))),
        )),
        Beat("aira_t4b", "aira", Cond(dayFrom = 968, dayTo = 968, from = 20 * 60, all = LIFE, none = NOT_LATE), listOf(
            t("Bab empatku akhirnya jadi. Grafiknya naik turun seperti ombak"),
            t("Libur ini aku ke Kota Senja lagi, {tg:975} sampai {tg:978}"),
            t("Bukit Senja? Aku bawa laptop, kamu bawa laptop, kita saling baca"),
        ), listOf(
            Reply("Iya. Bangku dekat pohon, siang hari.", listOf(love(2), flag("aira_kunjung_t4")), listOf(t("Yay"), t("Rotinya tetap ada. Tradisi tidak boleh putus"))),
            Reply("Maaf, Ra. Datanya belum selesai aku olah.", listOf(love(-1)), listOf(t("Oke"), t("Semangat ngolah data. Aku kirim semangat dari dermaga"))),
        )),

        // ------------------------------------------------------------ Bab 38. Semester eight: writing
        Beat("seno_t4e", "seno", d(983, 9, all = setOf("proposal_diterima")), listOf(
            t("Semester terakhir. Sekarang menulis."),
            t("Perpustakaan kampus buka sampai pukul 20.00. Satu sore satu bagian. Delapan sore, naskahmu utuh."),
            t("Naskah utuh paling lambat {tgl:1040}. Setelah itu saya jadwalkan sidang."),
            t("Di sidang, penguji melihat tiga hal: naskahmu, data lapanganmu, dan caramu menjawab. Makin banyak sore menulis, makin kuat naskahnya."),
        ), listOf(
            Reply("Baik, Pak. Saya mulai minggu ini.", listOf(friend("seno", 1)), listOf(t("Mulai hari ini lebih baik."), t("Tapi minggu ini juga boleh."))),
        )),
        Beat("gkelas_t4b", "grup_kelas", d(990, 20), listOf(
            g("gilang", "Teman-teman, bab satuku baru dua halaman. Dua halaman itu judul dan daftar isi"),
            g("putri", "Lang. Itu bukan bab satu"),
            g("nayla", "Aku di perpustakaan tiap sore. Ada meja kosong di sebelahku"),
            g("salsa", "Aku bawa camilan. Perpustakaan melarang camilan. Aku tetap bawa"),
        ), listOf(
            Reply("Lang, besok sore nulis bareng di perpustakaan.", listOf(friend("gilang", 2), flag("nulis_bareng_gilang")), listOf(g("gilang", "Kamu penyelamatku"), g("fikri", "Aku ikut. Meja paling pojok, dekat colokan"))),
            Reply("Semangat semuanya. Aku nulis di kos saja.", listOf(friend("nayla", 1)), listOf(g("gilang", "Oke. Aku cari meja di sebelah Nayla"), g("nayla", "Mejanya tetap kosong buat kamu juga"))),
        )),
        Beat("seno_t4f", "seno", d(1007, 9, all = setOf("skripsi_lancar")), listOf(
            t("Saya sudah baca bab duamu."),
            t("Tulisanmu lebih tenang dari tiga tahun lalu. Teruskan."),
            t("Bagian metode perlu satu tabel lagi. Selebihnya bagus."),
        ), listOf(
            Reply("Terima kasih, Pak. Tabelnya saya tambahkan.", listOf(friend("seno", 2)), listOf(t("Bagus."), t("Saya tunggu bab tiga."))),
        )),
        Beat("seno_t4f2", "seno", d(1007, 9, all = setOf("skripsi_lambat")), listOf(
            t("Saya belum menerima satu bab pun darimu."),
            t("Waktumu sampai {tgl:1040} untuk naskah utuh. Itu tidak lama."),
            t("Satu sore di perpustakaan, satu bagian. Mulai dari yang paling mudah."),
        ), listOf(
            Reply("Maaf, Pak. Saya mulai sore ini.", listOf(friend("seno", 1)), listOf(t("Saya pegang."), t("Kalau buntu, Kamis sore pintu saya terbuka."))),
        )),
        Beat("salsa_t4a", "salsa", d(1000, 21), listOf(
            t("Aku dapat tawaran jadi fotografer koran di Kota Pelabuhan"),
            t("Mulai setelah wisuda. Gajinya kecil, tapi aku bisa motret tiap hari"),
            t("Mama menangis. Katanya bangga, tapi juga Kota Pelabuhan jauh"),
        ), listOf(
            Reply("Ambil, Sal. Kamu sudah memotret kota ini empat tahun.", listOf(friend("salsa", 2)), listOf(t("Iya"), t("Kota Senja sudah kufoto dari semua sudut. Saatnya kota baru"))),
        )),
        Beat("harun_t4a", "harun", d(1015, 10, all = setOf("magang_tu")), listOf(
            t("Selamat pagi."),
            t("Kantor TU butuh satu staf baru setelah semester ini. Saya ingat kerjamu waktu magang."),
            t("Kalau kamu sudah lulus nanti, posisi itu bisa untukmu. Pikirkan dulu."),
        ), listOf(
            Reply("Terima kasih, Pak. Saya mau.", listOf(friend("harun", 2), flag("terima_kerja_tu")), listOf(t("Baik. Selesaikan skripsimu dulu."), t("Dita akan senang."))),
            Reply("Terima kasih, Pak. Saya mau mencoba di luar dulu.", listOf(friend("harun", 1), flag("tolak_kerja_tu")), listOf(t("Saya mengerti."), t("Pintu kantor ini tetap terbuka."))),
        )),

        // ------------------------------------------------------------ Bab 39. The defence
        Beat("seno_t4g", "seno", d(1040, 15, all = setOf("jadwal_sidang_1")), listOf(
            t("Naskahmu utuh. Saya jadwalkan sidang: {tgl:1062}, pukul 09.00, di Kampus."),
            t("Penguji: saya, Bu Wening, dan Pak Danu."),
            t("Kamu sudah tahu isinya lebih baik dari siapa pun di ruangan itu. Ingat itu."),
        ), listOf(
            Reply("Siap, Pak. Saya datang.", listOf(friend("seno", 2)), listOf(t("Saya tahu."), t("Pakai kemeja putih. Bu Wening memperhatikan."))),
        )),
        Beat("seno_t4g2", "seno", d(1040, 15, all = setOf("sidang_mundur"), none = setOf("jadwal_sidang_1")), listOf(
            t("Naskahmu belum utuh, jadi sidangmu tidak bisa gelombang pertama."),
            t("Ada gelombang kedua: {tgl:1083}. Selesaikan naskah sebelum {tgl:1080}."),
            t("Kalau lewat, wisudamu semester depan. Itu bukan akhir dunia, tapi saya ingin kamu lulus bersama teman-temanmu."),
        ), listOf(
            Reply("Baik, Pak. Saya kejar.", listOf(friend("seno", 1)), listOf(t("Satu sore, satu bagian."), t("Kamu bisa."))),
        )),
        Beat("seno_t4h", "seno", dr(1066..1080, 9, all = setOf("jadwal_sidang_2")), listOf(
            t("Naskahmu sudah utuh. Sidang gelombang kedua: {tgl:1083}, pukul 09.00, di Kampus."),
            t("Pengujinya sama: saya, Bu Wening, Pak Danu."),
            t("Tidur yang cukup malam sebelumnya."),
        ), listOf(
            Reply("Terima kasih, Pak. Saya datang.", listOf(friend("seno", 1)), listOf(t("Saya tunggu."))),
        )),
        Beat("nayla_t4a", "nayla", d(1046, 20), listOf(
            t("Aku sudah memutuskan. Setelah wisuda aku pulang ke Desa Kaki Gunung"),
            t("SD di sana tidak punya guru gambar. Kepala sekolahnya bilang aku boleh mulai bulan depan"),
            t("Bapakku bilang: kamu kuliah jauh-jauh buat pulang? Lalu dia tertawa dan memelukku"),
        ), listOf(
            Reply("Anak-anak di sana beruntung punya kamu, Nay.", listOf(friend("nayla", 3)), listOf(t("Makasih"), t("Datang ya kalau ada pameran gambar anak-anak"))),
        )),
        Beat("fikri_t4b", "fikri", d(1052, 20), listOf(
            t("Aku dapat beasiswa S2 di Universitas Pelabuhan"),
            t("Pak Seno yang tulis surat rekomendasinya. Dia bilang aku terlalu rapi untuk berhenti belajar"),
            t("Aku masih tidak percaya. Ketua kelas paling membosankan dapat beasiswa"),
        ), listOf(
            Reply("Kamu bukan membosankan, Fik. Kamu bisa diandalkan.", listOf(friend("fikri", 3)), listOf(t("Hah"), t("Itu kalimat paling baik yang pernah aku dengar"), t("Aku simpan di catatan"))),
        )),
        Beat("lulus_pujian_seno", "seno", Cond(dayFrom = Skripsi.SIDANG_1, from = 12 * 60, all = LIFE + setOf("lulus_pujian")), listOf(
            t("Hasil sidangmu: lulus dengan nilai A."),
            t("Bu Wening jarang memberi nilai setinggi itu. Ia bilang kamu menjawab dengan jujur, bukan dengan hafalan."),
            t("Selamat. Saya bangga pernah jadi dosen walimu."),
        ), listOf(
            Reply("Terima kasih, Pak. Empat tahun ini karena Bapak juga.", listOf(friend("seno", 3)), listOf(t("Sebagian kecil saja."), t("Sisanya kamu sendiri."))),
        )),
        Beat("lulus_sidang_seno", "seno", Cond(dayFrom = Skripsi.SIDANG_1, from = 12 * 60, all = LIFE + setOf("lulus_sidang")), listOf(
            t("Hasil sidangmu: lulus."),
            t("Ada revisi kecil di bab empat. Satu minggu cukup."),
            t("Selamat. Kamu sudah sarjana, tinggal menunggu toga."),
        ), listOf(
            Reply("Terima kasih, Pak. Revisinya saya kirim minggu ini.", listOf(friend("seno", 2)), listOf(t("Bagus."), t("Selamat."))),
        )),
        Beat("lulus_revisi_seno", "seno", Cond(dayFrom = Skripsi.SIDANG_1, from = 12 * 60, all = LIFE + setOf("lulus_revisi")), listOf(
            t("Hasil sidangmu: lulus dengan revisi besar."),
            t("Bab tiga dan empat perlu ditulis ulang sebagian. Dua minggu, dan saya bantu."),
            t("Lulus tetap lulus. Banyak orang hebat yang revisinya lebih panjang dari skripsinya."),
        ), listOf(
            Reply("Baik, Pak. Saya kerjakan, dan terima kasih.", listOf(friend("seno", 2)), listOf(t("Kamis sore, ruangan saya."), t("Bawa kopi."))),
        )),
        // Why the grade was what it was, in Pak Seno's words.
        Beat("sidang_catatan", "seno", Cond(dayFrom = Skripsi.SIDANG_1, from = 13 * 60, all = LIFE + setOf("lulus"), none = setOf("lulus_pujian", "penelitian_lapangan")), listOf(
            t("Satu catatan dari rapat penguji, supaya kamu tahu."),
            t("Nilaimu tertahan karena skripsimu tidak punya data lapangan sendiri. Pak Danu bertanya tiga kali soal itu."),
            t("Kalau suatu hari kamu meneliti lagi, turunlah ke lapangan. Itu yang membedakan."),
        ), listOf(
            Reply("Saya mengerti, Pak. Terima kasih sudah jujur.", listOf(friend("seno", 1)), listOf(t("Itu tugas saya."), t("Kamu tetap lulus. Ingat itu juga."))),
        )),
        Beat("sidang_catatan_b", "seno", Cond(dayFrom = Skripsi.SIDANG_1, from = 13 * 60, all = LIFE + setOf("lulus", "penelitian_lapangan"), none = setOf("lulus_pujian")), listOf(
            t("Satu catatan dari rapat penguji, supaya kamu tahu."),
            t("Datamu bagus. Yang menahan nilaimu adalah naskah yang terasa ditulis terburu-buru di beberapa bab."),
            t("Lebih banyak sore di perpustakaan, dan latihan menjawab sebelum sidang, akan membuatnya lebih tenang."),
        ), listOf(
            Reply("Saya mengerti, Pak. Terima kasih sudah jujur.", listOf(friend("seno", 1)), listOf(t("Itu tugas saya."), t("Kamu tetap lulus. Ingat itu juga."))),
        )),
        Beat("tertunda_seno", "seno", Cond(dayFrom = Skripsi.SIDANG_2 + 2, from = 9 * 60, all = LIFE + setOf("wisuda_tertunda")), listOf(
            t("Sidangmu belum terlaksana, jadi wisudamu ikut gelombang berikutnya."),
            t("Saya tidak marah. Saya hanya ingin tahu apa yang bisa saya bantu."),
            t("Perpustakaan tetap terbuka untukmu. Tulis sampai naskahmu utuh, lalu sidang ulang bisa Rabu pagi mana saja."),
        ), listOf(
            Reply("Maaf, Pak. Semester depan saya selesaikan.", listOf(friend("seno", 1)), listOf(t("Saya pegang."), t("Jangan menghilang. Itu saja permintaan saya."))),
        )),

        // ------------------------------------------------------------ Bab 40. Graduation
        Beat("aira_t4c", "aira", Cond(dayFrom = 1088, dayTo = 1088, from = 20 * 60, all = LIFE, none = NOT_LATE), listOf(
            t("Aku lulus! Wisudaku di Kota Pelabuhan, {tgl:1098}"),
            t("Ibuku datang. Aku mau kamu datang juga, kalau bisa"),
            t("Kereta pagi, dua jam. Aku tunggu di gerbang kampus"),
        ), listOf(
            Reply("Aku datang, Ra. Aku bawa bunga.", listOf(love(2), flag("datang_wisuda_aira")), listOf(t("Bunga apa?"), t("Jangan bunga plastik"), t("Hehe, aku senang sekali"))),
            Reply("Maaf, Ra. Aku belum bisa ke sana. Selamat, ya.", listOf(love(-1)), listOf(t("Oke"), t("Nanti aku kirim foto toga"))),
        )),
        Beat("gkel_t4a", "grup_keluarga", d(1090, 19, all = setOf("lulus")), listOf(
            g("ibu", "Nak, Ibu, Ayah dan Nadia datang ke wisudamu, {tgl:1105}"),
            g("ayah", "Ayah sudah jahit baju batik baru. Pertama kali sejak nikahan."),
            g("nadia", "Aku bawa kamera pinjaman dari sekolah. Fotografer resmi keluarga"),
            g("ibu", "Kami naik kereta subuh"),
        ), listOf(
            Reply("Aku jemput di stasiun. Aku tidak sabar.", listOf(friend("ibu", 2), friend("ayah", 2), friend("nadia", 1)), listOf(g("ayah", "Tidak usah jemput. Kamu siap-siap saja."), g("nadia", "Kakak lebay edisi wisuda"))),
        )),
        Beat("gkel_t4b", "grup_keluarga", d(1090, 19, all = setOf("wisuda_tertunda")), listOf(
            g("ibu", "Nak, Ibu dengar dari Nadia wisudamu mundur"),
            g("ayah", "Tidak apa-apa. Ayah juga dulu dua kali gagal ujian kapal."),
            g("ibu", "Pulang dulu kalau perlu istirahat. Rumah selalu ada"),
        ), listOf(
            Reply("Maaf, Bu, Yah. Semester depan aku selesaikan.", listOf(friend("ibu", 2), friend("ayah", 2)), listOf(g("ibu", "Tidak usah minta maaf"), g("nadia", "Berarti aku punya waktu lebih buat latihan motret"))),
        )),
        Beat("aira_t4d", "aira", Cond(dayFrom = 1100, dayTo = 1100, from = 20 * 60, all = LIFE + setOf("lulus"), none = NOT_LATE), listOf(
            t("Kata Ibuku wisudamu {tgl:1105}"),
            t("Aku boleh datang? Aku sudah lihat jadwal kereta"),
            t("Kalau keluargamu ada, aku berdiri di belakang saja"),
        ), listOf(
            Reply("Datang, Ra. Jangan berdiri di belakang.", listOf(love(2), flag("aira_datang_wisuda")), listOf(t("Oke"), t("Aku berdiri di samping Nadia saja. Dia lebih galak dari aku"))),
            Reply("Hari itu buat keluargaku dulu, Ra. Kita ketemu sesudahnya.", listOf(love(1)), listOf(t("Aku mengerti"), t("Kirim fotomu pakai toga ya"))),
        )),
        Beat("gkelas_t4c", "grup_kelas", d(1110, 16, all = setOf("lulus")), listOf(
            g("salsa", "Foto kelima di Bukit Senja. Pakai toga. Nanti malam. Jangan ada yang menolak"),
            g("gilang", "Togaku pinjaman. Agak kekecilan. Aku tetap datang"),
            g("reza", "Aku bawa gitar. Lagunya sudah punya judul sekarang"),
            g("putri", "Aku bawa kue. Resep Ayah, edisi terakhir sebagai mahasiswa"),
        ), listOf(
            Reply("Aku datang. Jam 7, dengan toga.", listOf(friend("salsa", 1), friend("reza", 1), friend("putri", 1), friend("gilang", 1), flag("bukit_empat_tahun")), listOf(g("fikri", "Termos teh, tahun keempat"), g("nayla", "Senter dua. Yang terakhir"))),
        )),
        Beat("gkelas_t4c_b", "grup_kelas", d(1110, 16, none = setOf("lulus")), listOf(
            g("salsa", "Foto kelima di Bukit Senja nanti malam. Yang sudah wisuda pakai toga"),
            g("gilang", "Yang belum juga wajib datang. Kamu masih kelas kita, toga atau tidak"),
            g("putri", "Aku bawa kue. Satu potong besar buat yang sidangnya semester depan"),
            g("reza", "Lagunya untuk tujuh orang. Bukan enam"),
        ), listOf(
            Reply("Aku datang. Tanpa toga, tapi datang.", listOf(friend("salsa", 1), friend("gilang", 2), friend("putri", 1), friend("reza", 1), flag("bukit_empat_tahun")), listOf(g("fikri", "Termos teh, tahun keempat. Gelasmu tetap ada"), g("nayla", "Kamu berdiri di tengah. Itu aturannya"))),
            Reply("Aku malu, teman-teman. Tahun ini aku tidak ikut.", listOf(friend("gilang", 1)), listOf(g("salsa", "Oke. Tapi semester depan foto keenam, khusus kamu pakai toga"), g("gilang", "Janji ya"))),
        )),
        Beat("aira_t4e", "aira", Cond(dayFrom = 1114, dayTo = 1114, from = 20 * 60, all = LIFE, none = NOT_LATE), listOf(
            t("Laboratorium di Kota Pelabuhan sudah menunggu jawabanku. Aku bilang ya"),
            t("Sekarang aku mau tanya kamu, dan kali ini aku tidak mau jawaban jangan tunggu aku"),
            t("Setelah ini, kamu mau ke mana?"),
        ), listOf(
            Reply("Ke Kota Pelabuhan. Dekat laut, dekat kamu.", listOf(love(3), flag("ikut_ke_pelabuhan")), listOf(t("Serius?"), t("Aku cari kos di gang yang sama. Jangan protes"), t("Aku senang sekali, {nama}"))),
            Reply("Pulang ke Tanjung Lentera dulu. Jarak dua jam itu tidak jauh.", listOf(love(2), flag("pulang_ke_desa")), listOf(t("Tidak jauh"), t("Dua jam kereta, tiap akhir pekan"), t("Aku hafal jadwalnya"))),
            Reply("Aku tetap di Kota Senja, Ra. Kota ini sudah jadi rumahku.", listOf(love(1), flag("tetap_di_kota")), listOf(t("Aku mengerti"), t("Bukit Senja tetap tempat kita, ya"), t("Purnama berikutnya, aku pulang"))),
        )),
        Beat("gkel_t4c", "grup_keluarga", d(1120, 19), listOf(
            g("ibu", "Empat tahun, Nak. Ibu masih ingat hari pertama kamu naik kereta sendirian"),
            g("ayah", "Kamu sudah jauh berlayar. Ayah bangga."),
            g("nadia", "Giliran aku sebentar lagi. Kakak jangan lupa jadi penonton"),
            g("ibu", "Apa pun langkahmu sesudah ini, pintu rumah selalu terbuka"),
        ), listOf(
            Reply("Makasih sudah menemani empat tahun ini.", listOf(friend("ibu", 1), friend("ayah", 1), friend("nadia", 1)), listOf(g("ayah", "Bukan menemani. Bersama."), g("nadia", "Kakak lebay, edisi terakhir"))),
        ), effects = listOf(flag("tahun4_selesai"))),
    ) + afterBeats()

    val scenes = listOf(
        // The proposal seminar, on its day or the one Pak Seno gives again.
        Scene("seminar_proposal", "Seminar proposal", Cond(dayFrom = Skripsi.SEMINAR, dayTo = Skripsi.SEMINAR, from = 8 * 60, until = 12 * 60, at = "kantor", all = LIFE, none = setOf("proposal_diterima")), seminarLines(),
            effects = listOf(friend("seno", 1), Effect.Var(Campus.AKADEMIK, 2), Effect.Time(2 * 60), flag("proposal_diterima"))),
        Scene("seminar_proposal_b", "Seminar proposal, jadwal kedua", Cond(dayFrom = Skripsi.SEMINAR_2, dayTo = Skripsi.SEMINAR_2, from = 8 * 60, until = 12 * 60, at = "kantor", all = LIFE + setOf("seminar_susulan"), none = setOf("proposal_diterima")), seminarLines(),
            effects = listOf(Effect.Var(Campus.AKADEMIK, 1), Effect.Time(2 * 60), flag("proposal_diterima"))),
        Scene("rilis_reza", "Peluncuran album Senja Akustik", Cond(dayFrom = 910, dayTo = 910, from = 18 * 60 + 30, until = 22 * 60, at = "kafe", all = LIFE + setOf("datang_rilis_reza")), listOf(
            Say("", "Kafe Lentera penuh sampai ke trotoar. Kursi plastik paling depan memang menunggumu, dengan kertas bertuliskan namamu."),
            Say("", "Lagu keempat dimulai. Bukit Tiga Tahun. Reza menyanyikan malam keakraban, termos teh Fikri dan senter Nayla, dan semua orang di meja kalian tertawa sambil menangis."),
            Say("Reza", "Ini untuk teman-teman yang selalu datang, bahkan waktu penontonnya cuma tiga orang.", Mood.SENYUM),
            Say("", "Gilang menjual dua puluh keping CD dari kardus mi instan. Kamu membeli dua."),
        ), effects = listOf(friend("reza", 3), friend("gilang", 1), Effect.Money(-50_000, "Dua keping CD Senja Akustik"), Effect.Need(Needs.WARAS, 15), flag("rilis_reza_datang"))),
        Scene("mudik_lebaran3", "Lebaran keempat di Tanjung Lentera", Cond(dayFrom = R3.lebaran - 1, dayTo = R3.lebaran - 1, from = 6 * 60, until = 11 * 60, at = "stasiun", all = LIFE + setOf("mudik_lebaran3")), listOf(
            Say("", "Kereta mudik penuh, dan ranselmu berat oleh naskah skripsi. Kamu membaca satu bab di jalan, lalu tertidur di halaman yang sama."),
            Say("", "Malam takbiran, Nadia menarikmu ke masjid. Bedugnya dipukul anak-anak yang dulu kamu ajari membaca waktu KKN."),
            Line.Do(listOf(Effect.Overnight(6 * 60), flag("mudik_lebaran3_pulang"))),
            Say("", "Pagi Lebaran. Salat Id di lapangan dekat pantai. Tetangga tidak lagi bertanya kapan wisuda, tapi kerja di mana nanti."),
            Say("Ibu", "Mohon maaf lahir dan batin, Nak. Tahun depan kamu sudah bukan mahasiswa. Ibu belum siap.", Mood.SEDIH),
            Say("Ayah", "Ibumu siap. Ibumu cuma suka khawatir.", Mood.SENYUM),
            Line.Do(listOf(Effect.Overnight(14 * 60))),
            Say("", "Kereta sore membawamu kembali ke kota. Naskah skripsimu menunggu, dan tasmu berbau rendang."),
            Line.Do(listOf(Effect.Time(4 * 60))),
        ), effects = listOf(friend("ibu", 2), friend("ayah", 1), friend("nadia", 1), Effect.Money(-70_000, "Tiket kereta mudik"), Effect.Item("bahan_masak", 2), Effect.Need(Needs.WARAS, 20), flag("lebaran3_di_desa"))),
        // Fieldwork in the break: a week in the village, or evenings at the night market.
        Scene("penelitian_pesisir", "Penelitian di Tanjung Lentera", Cond(dayFrom = 956, dayTo = 966, from = 5 * 60 + 30, until = 10 * 60, at = "stasiun", all = LIFE + setOf("skripsi_pesisir", "proposal_diterima"), none = setOf("penelitian_lapangan")), listOf(
            Say("", "Ayah menunggu di stasiun kecil Tanjung Lentera. Di jok motornya ada buku tulis baru yang Nadia beli untukmu."),
            Say("", "Pagi pertama kamu ikut melaut. Pak Karta menjawab pertanyaanmu sambil menarik jaring, dan kamu menulis dengan tangan gemetar karena ombak."),
            Line.Do(listOf(Effect.Overnight(5 * 60), Effect.Need(Needs.MAKAN, 40))),
            Say("", "Hari-hari berikutnya kamu mendatangi rumah nelayan satu per satu. Mereka bercerita tentang angin barat, utang ke juragan, dan anak-anak yang ingin sekolah lebih tinggi."),
            Choose(listOf(
                Option("Tanyakan juga apa yang mereka harapkan, bukan hanya angka", listOf(Effect.Var(Campus.SOSIAL, 2), flag("tanya_harapan_nelayan")), listOf(
                    Say("Pak Karta", "Harapan? Belum pernah ada yang tanya itu. Saya ingin perahu saya dipakai anak saya, tapi bukan karena terpaksa.", Mood.SEDIH))),
                Option("Fokus mencatat hasil tangkapan dan harga", listOf(Effect.Var(Campus.AKADEMIK, 2)), listOf(
                    Say("", "Tabelmu penuh dalam dua hari. Angka-angkanya bercerita sendiri: musim angin barat makin panjang tiap tahun."))),
            )),
            Line.Do(listOf(Effect.Overnight(5 * 60), Effect.Need(Needs.MAKAN, 40))),
            Line.Do(listOf(Effect.Overnight(5 * 60), Effect.Need(Needs.MAKAN, 40))),
            Say("", "Malam terakhir Ibu memasak ikan bakar. Ayah membaca catatanmu pelan-pelan, satu halaman, lalu menutupnya."),
            Say("Ayah", "Kamu menulis Ayah dengan benar. Ayah tidak tahu harus bilang apa.", Mood.SEDIH),
            Line.Do(listOf(Effect.Overnight(7 * 60))),
            Say("", "Kereta siang membawamu pulang ke kota dengan satu buku tulis penuh dan sekantong ikan asin dari Ibu."),
            Line.Do(listOf(Effect.Time(5 * 60))),
        ), effects = listOf(friend("ayah", 3), friend("ibu", 1), Effect.Money(-40_000, "Tiket kereta ke Tanjung Lentera"), Effect.Need(Needs.WARAS, 15), flag("penelitian_lapangan"), flag("penelitian_pesisir_selesai"))),
        Scene("penelitian_kota", "Wawancara di Pasar Malam", Cond(dayFrom = 956, dayTo = 966, from = 18 * 60, until = 22 * 60, at = "pasar", all = LIFE + setOf("skripsi_kota", "proposal_diterima"), none = setOf("penelitian_lapangan")), listOf(
            Say("", "Lampu-lampu pasar malam baru menyala. Kamu membawa buku catatan dan segenggam uang receh."),
            Say("", "Penjual martabak bercerita sambil membalik adonan. Penjual mainan anak menunjukkan buku utangnya. Ibu penjual kopi meminta namanya tidak ditulis."),
            Choose(listOf(
                Option("Hormati permintaannya, tulis tanpa nama", listOf(Effect.Var(Campus.SOSIAL, 2), flag("tanya_tanpa_nama")), listOf(
                    Say("", "Ibu itu tersenyum, lalu bercerita lebih panjang dari yang lain. Ia menuangkan kopi kedua tanpa diminta."))),
                Option("Fokus mencatat omzet dan jam ramai", listOf(Effect.Var(Campus.AKADEMIK, 2)), listOf(
                    Say("", "Tabelmu penuh. Angka-angkanya bercerita: pasar paling ramai justru saat gerimis."))),
            )),
            Say("", "Pulang dari pasar, perutmu penuh martabak, kopi dan cerita. Data satu minggu terkumpul dalam satu malam panjang."),
        ), effects = listOf(friend("seno", 1), Effect.Money(-60_000, "Jajan di setiap lapak yang diwawancarai"), Effect.Need(Needs.MAKAN, 40), Effect.Need(Needs.WARAS, 10), Effect.Time(3 * 60), flag("penelitian_lapangan"))),
        Scene("aira_kunjung_t4", "Bukit Senja, libur semester tujuh", Cond(dayFrom = 975, dayTo = 978, from = 11 * 60, until = 17 * 60, at = "bukit", all = LIFE + setOf("aira_kunjung_t4")), listOf(
            Say("", "Dua laptop di bangku dekat pohon. Aira membaca bab satumu sambil menggigit roti, dan kamu membaca grafiknya yang naik turun seperti ombak."),
            Say("Aira", "Kalimat pertamamu bagus. Aku baca tiga kali.", Mood.SENYUM),
            Choose(listOf(
                Option("\"Kalimat itu aku tulis waktu ingat kamu di dermaga.\"", listOf(love(2)), listOf(
                    Say("Aira", "Curang. Sekarang aku tidak bisa membaca bab dua dengan tenang.", Mood.SENYUM))),
                Option("\"Grafikmu juga bagus. Aku hampir mengerti.\"", listOf(love(1)), listOf(
                    Say("Aira", "Hampir itu sudah lebih dari dosenku.", Mood.SENYUM))),
            )),
        ), effects = listOf(love(2), Effect.Need(Needs.WARAS, 15), flag("aira_kunjung_t4_selesai"))),
        // The defence, on the first date or the second.
        Scene("sidang_1", "Sidang skripsi", Cond(dayFrom = Skripsi.SIDANG_1, dayTo = Skripsi.SIDANG_1, from = 8 * 60, until = 12 * 60, at = "kantor", all = LIFE + setOf("jadwal_sidang_1"), none = setOf("sidang_selesai")), sidangLines(),
            effects = sidangEnd()),
        Scene("sidang_2", "Sidang skripsi, gelombang kedua", Cond(dayFrom = Skripsi.SIDANG_2, dayTo = Skripsi.SIDANG_2, from = 8 * 60, until = 12 * 60, at = "kantor", all = LIFE + setOf("jadwal_sidang_2"), none = setOf("sidang_selesai")), sidangLines(),
            effects = sidangEnd()),
        Scene("wisuda_aira", "Wisuda Aira di Kota Pelabuhan", Cond(dayFrom = 1098, dayTo = 1098, from = 6 * 60, until = 10 * 60, at = "stasiun", all = LIFE + setOf("datang_wisuda_aira")), listOf(
            Say("", "Kereta pagi ke Kota Pelabuhan. Di pangkuanmu seikat bunga melati dari toko Bu Melati, bukan bunga plastik."),
            Say("", "Gerbang kampusnya penuh toga hitam. Aira melambai dari bawah pohon ketapang, tali toganya miring."),
            Say("Aira", "Kamu datang. Kamu benar-benar datang.", Mood.SENYUM),
            Say("", "Ibunya memotret kalian berdua. Di foto itu, Aira memegang bunga melati dan tertawa karena toganya hampir jatuh."),
            Say("", "Kereta sore membawamu kembali ke Kota Senja. Bau laut masih menempel di bajumu."),
        ), effects = listOf(love(3), Effect.Money(-120_000, "Tiket kereta dan bunga"), Effect.Need(Needs.WARAS, 20), Effect.Time(10 * 60), flag("wisuda_aira_datang"))),
        Scene("wisuda", "Wisuda", Cond(dayFrom = Skripsi.WISUDA, dayTo = Skripsi.WISUDA, from = 6 * 60, until = 12 * 60, at = "kantor", all = LIFE + setOf("lulus")), listOf(
            Say("", "Aula Universitas Senja penuh toga hitam dan keluarga yang memakai baju terbaik mereka. Ayah memakai batik baru, kerahnya masih kaku, dan di tangannya ada sekantong kacang goreng untuk dibagi kalau acaranya lama."),
            Say("", "Nadia berdiri di kursi untuk memotret, sampai petugas menyuruhnya turun. Ia turun, lalu naik lagi."),
            Say("", "Namamu dipanggil. Kamu berjalan ke panggung. Pak Seno memindahkan tali togamu dari kiri ke kanan."),
            Say("Pak Seno", "Selamat, Sarjana. Sekarang pergilah ke mana pun, dan sesekali pulang.", Mood.SENYUM),
            Say("Ibu", "Nak. Ibu tidak bisa bicara. Ibu cuma mau peluk.", Mood.SEDIH),
            Choose(listOf(
                Option("Peluk Ibu dan Ayah lama sekali", listOf(friend("ibu", 3), friend("ayah", 3)), listOf(
                    Say("", "Ayah menepuk punggungmu dua kali, seperti waktu kamu kecil dan takut ombak. Ibu menangis di bahumu sampai toganya basah."))),
                Option("Lempar toga bersama teman sekelas", listOf(friend("gilang", 2), friend("salsa", 2), friend("fikri", 1)), listOf(
                    Say("", "Tujuh toga terbang ke udara di halaman aula. Salsa memotret dari tanah, Gilang menangkap toga yang salah, dan kalian tertawa sampai sakit perut."))),
            )),
            Say("", "Di halaman, Nadia menyusun semua orang untuk satu foto keluarga. Hasilnya agak miring. Itu foto favorit Ibu sampai bertahun-tahun kemudian."),
        ), effects = listOf(friend("nadia", 2), friend("seno", 2), Effect.Need(Needs.WARAS, 30), Effect.Time(3 * 60), flag("wisuda_selesai"))),
        // After the ceremony, the one who came from Kota Pelabuhan waits at the cafe.
        Scene("wisuda_aira_hadir", "Setelah wisuda", Cond(dayFrom = Skripsi.WISUDA, dayTo = Skripsi.WISUDA, from = 10 * 60, until = 21 * 60, at = "kafe", all = LIFE + setOf("aira_datang_wisuda", "wisuda_selesai")), listOf(
            Say("", "Aira menunggu di meja dekat jendela Kafe Lentera, dengan dua gelas es teh dan seikat bunga melati. Ia ikut berdiri di aula tadi, di samping Nadia."),
            Say("Aira", "Kamu kelihatan lain pakai toga. Lebih tua dua menit.", Mood.SENYUM),
            Say("", "Nadia menyusul dengan kamera pinjaman dan memotret kalian tanpa izin. Hasilnya bagus, katanya, karena kalian tidak tahu."),
        ), effects = listOf(love(2), friend("nadia", 1), Effect.Need(Needs.WARAS, 10), flag("aira_di_wisuda"))),
        Scene("bukit_empat_tahun", "Empat tahun di Bukit Senja", Cond(dayFrom = 1110, dayTo = 1110, from = 18 * 60 + 30, until = 22 * 60, at = "bukit", all = LIFE + setOf("bukit_empat_tahun", "lulus")), listOf(
            Say("", "Tujuh toga di Bukit Senja. Toga Gilang memang kekecilan, dan ia memakainya dengan bangga."),
            Say("", "Reza memetik lagu yang sekarang punya judul: Tujuh Orang dan Satu Bukit. Fikri menuang teh ke gelas plastik yang sama sejak tahun pertama."),
            Say("Nayla", "Foto terakhir. Aku sudah bilang aku nggak siap.", Mood.SEDIH),
            Say("Putri", "Bukan foto terakhir. Foto pertama dari yang berikutnya.", Mood.SENYUM),
            Say("", "Salsa memasang kamera di atas batu yang sama, lalu berlari ke barisan. Lampu kota menyala di bawah kalian, satu per satu, seperti empat tahun lalu."),
        ), effects = listOf(friend("salsa", 2), friend("nayla", 2), friend("reza", 1), friend("putri", 1), friend("fikri", 1), friend("gilang", 1), Effect.Need(Needs.WARAS, 25), flag("foto_empat_tahun"))),
        Scene("bukit_empat_tahun_b", "Empat tahun di Bukit Senja", Cond(dayFrom = 1110, dayTo = 1110, from = 18 * 60 + 30, until = 22 * 60, at = "bukit", all = LIFE + setOf("bukit_empat_tahun"), none = setOf("lulus")), listOf(
            Say("", "Enam toga dan satu jaket di Bukit Senja. Gilang melepas toganya yang kekecilan dan memakaikannya di kepalamu untuk foto."),
            Say("Gilang", "Pinjam dulu. Semester depan kamu pakai punyamu sendiri.", Mood.SENYUM),
            Say("", "Reza memetik lagu yang sekarang punya judul: Tujuh Orang dan Satu Bukit. Fikri menuang teh ke gelas plastik yang sama sejak tahun pertama."),
            Say("Nayla", "Foto terakhir. Aku sudah bilang aku nggak siap.", Mood.SEDIH),
            Say("Putri", "Bukan foto terakhir. Foto pertama dari yang berikutnya.", Mood.SENYUM),
            Say("", "Salsa memasang kamera di atas batu yang sama, lalu berlari ke barisan. Lampu kota menyala di bawah kalian, satu per satu, seperti empat tahun lalu."),
        ), effects = listOf(friend("salsa", 2), friend("nayla", 2), friend("reza", 1), friend("putri", 1), friend("fikri", 1), friend("gilang", 1), Effect.Need(Needs.WARAS, 25), flag("foto_empat_tahun"), flag("foto_toga_pinjaman"))),
    ) + afterScenes()

    /** The proposal seminar, the same on either date. */
    private fun seminarLines(): List<Line> = listOf(
        Say("", "Ruang seminar kecil, dingin oleh AC yang terlalu kencang. Pak Seno duduk di ujung meja, Bu Wening di sebelahnya dengan pulpen merah."),
        Say("", "Sepuluh menit presentasi berlalu lebih cepat dari latihanmu. Lalu Bu Wening mengangkat tangan."),
        Say("Bu Wening", "Kenapa pertanyaan ini penting, dan untuk siapa?", Mood.BIASA),
        Choose(listOf(
            Option("\"Untuk orang-orang yang saya tanya. Mereka jarang ditanya.\"", listOf(Effect.Var(Campus.AKADEMIK, 1), flag("seminar_lancar")), listOf(
                Say("Bu Wening", "Jawaban yang baik. Pastikan skripsimu juga ditulis untuk mereka, bukan hanya untuk kami.", Mood.SENYUM))),
            Option("\"Saya belum yakin, Bu. Itu yang ingin saya cari tahu.\"", listOf(Effect.Var(Campus.AKADEMIK, 1)), listOf(
                Say("Bu Wening", "Jujur. Itu awal yang baik untuk penelitian.", Mood.SENYUM))),
        )),
        Say("Pak Seno", "Proposal diterima. Selamat. Sekarang pekerjaan sebenarnya dimulai.", Mood.SENYUM),
    )

    /** The defence, the same on either date. */
    private fun sidangLines(): List<Line> = listOf(
        Say("", "Kemeja putih, map biru, dan tangan yang dingin. Teman-temanmu menunggu di luar ruang sidang dengan bunga dan balon yang dilarang dibawa masuk."),
        Say("", "Pak Seno, Bu Wening dan Pak Danu duduk berjajar. Naskahmu di depan mereka penuh kertas tempel warna-warni."),
        Say("Pak Danu", "Datamu menarik. Tapi kalau saya ulangi penelitianmu tahun depan, apakah hasilnya sama?", Mood.BIASA),
        Choose(listOf(
            Option("Jelaskan batas penelitianmu dengan jujur", listOf(Effect.Var(Campus.AKADEMIK, 3)), listOf(
                Say("Pak Danu", "Bagus. Peneliti yang tahu batasnya lebih bisa dipercaya.", Mood.SENYUM))),
            Option("Ceritakan orang-orang di balik angka itu", listOf(Effect.Var(Campus.SOSIAL, 2), Effect.Var(Campus.AKADEMIK, 1)), listOf(
                Say("Bu Wening", "Itu sebabnya saya membaca bab empatmu dua kali.", Mood.SENYUM))),
        )),
        Say("", "Kamu diminta keluar sebentar. Lima belas menit terasa seperti satu semester."),
        Say("", "Pintu terbuka. Pak Seno berdiri dan mengulurkan tangan lebih dulu."),
    )

    private fun sidangEnd(): List<Effect> = listOf(friend("seno", 2), Effect.Need(Needs.WARAS, 20), Effect.Need(Needs.ENERGI, -15), Effect.Time(2 * 60), flag("sidang_selesai"))

    private fun n(id: String, cat: String, title: String, body: String, day: Int, place: String, at: Slot = Slot.SIANG, days: Int = 14, all: Set<String> = emptySet()) =
        News(id, cat, title, body, Cond(dayFrom = day, dayTo = day + days, all = LIFE + all), place = place, at = at)

    val news = listOf(
        n("n29_skripsi", "Kampus", "Perpustakaan kampus buka lebih lama untuk mahasiswa tingkat akhir", "Mulai semester ini, ruang baca lantai dua buka sampai pukul 20.00 setiap hari kerja.", 983, "kantor"),
        n("n29_album", "Hiburan", "Band kampus Senja Akustik luncurkan album pertama", "Lima lagu tentang kota dan teman-teman, direkam di kamar kos. Peluncuran di Kafe Lentera.", 905, "kafe", Slot.MALAM, days = 7),
        n("n30_ramadan", "Kota", "Pasar takjil keempat: lapak bertambah sampai ujung gang", "Pedagang baru dari desa sekitar ikut berjualan selama Ramadan.", R3.start, "masjid", Slot.SORE, days = 20),
        n("n31_angin", "Cuaca", "Musim angin barat tahun ini lebih panjang", "Nelayan pesisir melaporkan gelombang tinggi sampai dua minggu lebih lama dari biasanya.", 1020, "pantai"),
        n("n32_wisuda", "Kampus", "Universitas Senja gelar wisuda di aula utama", "Wisuda digelar {tgl:1105}. Keluarga wisudawan diminta datang sebelum pukul 07.30.", 1095, "kantor", days = 10),
    )

    val forum = listOf(
        ForumPost(R3.start, "Bu Ratna (RT 03)", "Ramadan lagi, warga Senja. Pasar takjil buka mulai jam tiga sore. Anak kos jangan lupa sahur.", listOf("Pak Darto" to "Yang kos di gang tiga, saya bangunkan pakai kentongan")),
        ForumPost(1106, "Pak Darto", "Selamat untuk anak-anak kos yang kemarin diwisuda. Gang jadi sepi, tapi kami bangga.", listOf("Bu Sri" to "Warung tetap buka buat yang mampir pulang")),
    )

    val calendar = listOf(
        CalEvent(Skripsi.SEMINAR, "09.00", "Seminar proposal skripsi di Kampus", Cond(all = LIFE, none = setOf("proposal_diterima")), open = "map:kantor"),
        CalEvent(885, "08.00", "UTS semester tujuh mulai", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(910, "19.00", "Peluncuran album Senja Akustik di Kafe Lentera", Cond(all = LIFE + setOf("datang_rilis_reza")), open = "map:kafe"),
        CalEvent(Skripsi.SEMINAR_2, "09.00", "Seminar proposal, jadwal kedua", Cond(all = LIFE + setOf("seminar_susulan"), none = setOf("proposal_diterima")), open = "map:kantor"),
        CalEvent(R3.lebaran - 1, "06.00", "Mudik Lebaran: kereta pagi ke Tanjung Lentera", Cond(all = LIFE + setOf("mudik_lebaran3")), open = "map:stasiun"),
        CalEvent(948, "08.00", "UAS semester tujuh mulai", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(956, "06.00", "Penelitian di Tanjung Lentera: kereta pagi (sampai {tgl:966})", Cond(all = LIFE + setOf("skripsi_pesisir", "proposal_diterima"), none = setOf("penelitian_lapangan")), open = "map:stasiun"),
        CalEvent(956, "19.00", "Wawancara pedagang Pasar Malam (sampai {tgl:966})", Cond(all = LIFE + setOf("skripsi_kota", "proposal_diterima"), none = setOf("penelitian_lapangan")), open = "map:pasar"),
        CalEvent(975, "12.00", "Bertemu {lead} di Bukit Senja (sampai {tgl:978})", Cond(all = LIFE + setOf("aira_kunjung_t4")), open = "map:bukit"),
        CalEvent(1025, "08.00", "UTS semester delapan mulai", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(1040, "13.00", "Batas naskah skripsi utuh untuk sidang gelombang pertama", Cond(all = LIFE + setOf("proposal_diterima")), open = "map:kantor"),
        CalEvent(Skripsi.SIDANG_1, "09.00", "Sidang skripsi di Kampus", Cond(all = LIFE + setOf("jadwal_sidang_1"), none = setOf("sidang_selesai")), open = "map:kantor"),
        CalEvent(Skripsi.SIDANG_2, "09.00", "Sidang skripsi gelombang kedua di Kampus", Cond(all = LIFE + setOf("jadwal_sidang_2"), none = setOf("sidang_selesai")), open = "map:kantor"),
        CalEvent(1098, "07.00", "Wisuda {lead} di Kota Pelabuhan: kereta pagi", Cond(all = LIFE + setOf("datang_wisuda_aira")), open = "map:stasiun"),
        CalEvent(Skripsi.WISUDA, "07.00", "Wisuda di aula Universitas Senja", Cond(all = LIFE + setOf("lulus")), open = "map:kantor"),
        CalEvent(Skripsi.WISUDA, "11.00", "Bertemu {lead} di Kafe Lentera setelah wisuda", Cond(all = LIFE + setOf("aira_datang_wisuda", "lulus")), open = "map:kafe"),
        CalEvent(1110, "19.00", "Foto empat tahun di Bukit Senja, pakai toga", Cond(all = LIFE + setOf("bukit_empat_tahun")), open = "map:bukit"),
    ) + afterCalendar()

    // ================================================================ after the defence dates

    private fun afterBeats(): List<Beat> {
        val out = ArrayList<Beat>()
        out += Beat("sidang_ulang_seno", "seno", Cond(dayFrom = Skripsi.SIDANG_2 + 2, from = 9 * 60, all = LIFE + setOf("jadwal_sidang_ulang"), none = setOf("sidang_selesai")), listOf(
            t("Naskahmu sudah utuh. Saya senang sekali membacanya."),
            t("Sidang ulang bisa Rabu pagi mana saja, pukul 09.00, di Kampus. Pengujinya tetap saya, Bu Wening dan Pak Danu."),
            t("Pilih Rabu yang membuatmu paling siap. Tapi jangan terlalu lama."),
        ), listOf(
            Reply("Terima kasih, Pak. Rabu ini saya datang.", listOf(friend("seno", 2)), listOf(t("Saya tunggu."), t("Kemeja putih, seperti biasa."))),
        ))
        Skripsi.WISUDA_DAYS.forEachIndexed { k, c ->
            val next = c + Campus.SEMESTER
            out += Beat("seno_yudisium_$c", "seno", Cond(dayFrom = c - Skripsi.YUDISIUM_BEFORE - 3, dayTo = c - Skripsi.YUDISIUM_BEFORE - 1, from = 9 * 60, all = LIFE + setOf("lulus"), none = setOf("yudisium_selesai")), listOf(
                t("Yudisium {tgl:${c - Skripsi.YUDISIUM_BEFORE}}, pukul 09.00, di aula Kampus."),
                t("Di sana dekan membacakan predikat kelulusan setiap wisudawan, dari IPK empat tahunmu."),
                t("Wisudanya {tgl:$c}. Daftarkan keluargamu di TU kalau mereka datang."),
            ), listOf(
                Reply("Baik, Pak. Saya datang.", listOf(friend("seno", 1)), listOf(t("Bagus."), t("Hari itu saya ikut duduk di belakang."))),
            ))
            if (k >= 1) out += Beat("gkel_wisuda_$c", "grup_keluarga", Cond(dayFrom = c - 7, dayTo = c - 1, from = 19 * 60, all = LIFE + setOf("lulus"), none = setOf("wisuda_selesai")), listOf(
                g("ibu", "Nak, wisudamu {tgl:$c}. Kami datang naik kereta subuh"),
                g("ayah", "Batik Ayah masih ada. Masih kaku juga."),
                g("nadia", "Kamera pinjaman sudah aku pinjam lagi. Kali ini aku tidak naik kursi"),
            ), listOf(
                Reply("Aku tunggu di aula. Makasih sudah sabar menunggu.", listOf(friend("ibu", 2), friend("ayah", 1), friend("nadia", 1)), listOf(g("ibu", "Ibu tidak menunggu. Ibu mendoakan"), g("nadia", "Kakak lebay edisi wisuda, akhirnya"))),
            ))
            out += Beat("gkel_wisuda_lewat_$c", "grup_keluarga", Cond(dayFrom = c, dayTo = c, from = 12 * 60 + 30, all = LIFE + setOf("lulus"), none = setOf("wisuda_selesai")), listOf(
                g("ibu", "Nak, kamu di mana? Kami di aula sejak pagi"),
                g("nadia", "Namamu dipanggil, Kak. Kursimu kosong. Aku sudah siap motret"),
                g("ayah", "Kamu baik-baik saja? Itu yang penting."),
            ), listOf(
                Reply("Maaf, Bu, Yah. Aku tidak sampai ke aula. Aku ikut wisuda berikutnya.", listOf(friend("ibu", 1), friend("ayah", 1)), listOf(g("ibu", "Ya sudah, Nak. Ijazahmu tetap sah"), g("ayah", "Wisuda berikutnya {tgl:$next}. Ayah sudah tanya petugasnya."), g("nadia", "Aku simpan baterai kameranya"))),
            ))
        }
        out += Beat("aira_wisuda_lewat", "aira", Cond(dayFrom = Skripsi.WISUDA, dayTo = Skripsi.WISUDA, from = 13 * 60, all = LIFE + setOf("lulus", "aira_datang_wisuda"), none = setOf("wisuda_selesai")), listOf(
            t("Aku sudah di aula dari jam tujuh. Berdiri di samping Nadia"),
            t("Kamu tidak naik panggung. Ada apa?"),
            t("Aku tidak marah. Aku cuma khawatir"),
        ), listOf(
            Reply("Maaf, Ra. Aku ikut wisuda berikutnya. Kamu datang lagi?", listOf(love(1)), listOf(t("Datang"), t("Tapi kali ini aku jemput kamu dari kos, biar pasti sampai"))),
        ))
        // After graduation: a job at the TU office, Ibu's transfers end, and the move you chose.
        out += Beat("harun_staf", "harun", Cond(dayFrom = Skripsi.WISUDA + 1, from = 9 * 60, all = LIFE + setOf("terima_kerja_tu", "lulus")), listOf(
            t("Selamat atas kelulusanmu."),
            t("Mulai Senin kamu staf TU. Senin sampai Jumat, pukul 08.00, tujuh jam sehari. Rp 250.000 tiap hari kerja."),
            t("Magangmu selesai. Meja di dekat jendela sekarang milikmu."),
        ), listOf(
            Reply("Terima kasih, Pak. Senin saya datang.", listOf(friend("harun", 2)), listOf(t("Jangan terlambat."), t("Dita membawakan kue. Itu rahasia."))),
        ), effects = listOf(flag("staf_tu")))
        out += Beat("ibu_kiriman_akhir", "ibu", Cond(dayFrom = Skripsi.WISUDA + 2, from = 19 * 60, all = LIFE + setOf("lulus")), listOf(
            t("Nak, mulai bulan depan Ibu tidak kirim uang bulanan lagi ya"),
            t("Kamu sudah sarjana. Ibu mau kamu belajar berdiri di kakimu sendiri"),
            t("Tapi kalau kurang, bilang. Tabungan gorengan Ibu masih ada"),
        ), listOf(
            Reply("Iya, Bu. Terima kasih untuk empat tahun kirimannya.", listOf(friend("ibu", 2)), listOf(t("Sama-sama, Nak"), t("Sekarang giliran Ibu yang ditraktir kalau Lebaran"))),
        ), effects = listOf(flag("kiriman_ibu_selesai")))
        out += Beat("aira_pindah", "aira", Cond(dayFrom = 1116, from = 20 * 60, all = LIFE + setOf("ikut_ke_pelabuhan"), none = NOT_LATE + setOf("pindah_pelabuhan")), listOf(
            t("Kos di Gang Dermaga sudah aku tanyakan. Dua pintu dari kosku, Rp 700.000 sebulan"),
            t("Bu Ratih pemiliknya galak, tapi masakannya enak"),
            t("Kapan pun kamu siap, naik kereta pagi dari Stasiun Senja. Aku jemput"),
        ), listOf(
            Reply("Aku siap. Minggu ini aku naik kereta pagi.", listOf(love(2)), listOf(t("Aku tunggu di peron"), t("Bawa barang secukupnya. Kamarnya kecil"))),
        ))
        out += Beat("ibu_pulang", "ibu", Cond(dayFrom = 1116, from = 19 * 60, all = LIFE + setOf("pulang_ke_desa"), none = setOf("pindah_desa")), listOf(
            t("Nak, kamarmu sudah Ibu bersihkan. Gambar-gambar Nadia sudah dipindah"),
            t("Ayah bilang perahunya butuh orang yang bisa menghitung. Katanya bercanda, tapi Ibu tahu Ayah serius"),
            t("Pulang naik kereta pagi kapan pun kamu siap"),
        ), listOf(
            Reply("Minggu ini aku pulang, Bu.", listOf(friend("ibu", 2)), listOf(t("Alhamdulillah"), t("Ibu masak ikan bakar"))),
        ))
        return out
    }

    private fun yudisium(c: Int, p: String): Scene {
        val day = c - Skripsi.YUDISIUM_BEFORE
        val name = Skripsi.PREDIKAT_NAMES[p] ?: p
        val reaction = when (p) {
            "pujian" -> Say("Pak Seno", "Dengan pujian. Saya sudah menebak, tapi tetap senang mendengarnya.", Mood.SENYUM)
            "sangat_memuaskan" -> Say("Pak Seno", "Sangat memuaskan. Empat tahun yang dikerjakan dengan sungguh-sungguh.", Mood.SENYUM)
            "memuaskan" -> Say("Pak Seno", "Memuaskan. Angka tidak menceritakan semuanya. Saya tahu kerjamu.", Mood.SENYUM)
            else -> Say("Pak Seno", "Lulus. Itu kata yang paling penting di kertas itu.", Mood.SENYUM)
        }
        return Scene("yudisium_${c}_$p", "Yudisium", Cond(dayFrom = day, dayTo = day, from = 8 * 60, until = 12 * 60, at = "kantor", all = LIFE + setOf("lulus", "predikat_$p"), none = setOf("yudisium_selesai")), listOf(
            Say("", "Aula kampus belum sepenuh hari wisuda. Kursi plastik berjajar, dan para calon wisudawan duduk dengan kemeja terbaik mereka."),
            Say("", "Dekan membacakan nama satu per satu, lalu IPK dan predikatnya. Setiap kali, ada tepuk tangan kecil dari teman-teman."),
            Say("", "Namamu dibacakan. Predikat: $name."),
            reaction,
        ), effects = listOf(friend("seno", 1), Effect.Need(Needs.WARAS, 10), Effect.Time(2 * 60), flag("yudisium_selesai")))
    }

    private fun afterScenes(): List<Scene> {
        val out = ArrayList<Scene>()
        out += Scene("sidang_ulang", "Sidang ulang", Cond(dayFrom = Skripsi.SIDANG_2 + 2, from = 8 * 60, until = 12 * 60, at = "kantor", all = LIFE + setOf("jadwal_sidang_ulang", Skripsi.TODAY), none = setOf("sidang_selesai")),
            listOf(Say("", "Ruang sidang yang sama, satu semester lebih lambat dari teman-temanmu. Kali ini tidak ada yang menunggu di luar, kecuali Gilang, yang kebetulan lewat dan memutuskan menunggu.")) + sidangLines(),
            effects = sidangEnd() + flag("sidang_ulang_selesai"))
        for (c in Skripsi.WISUDA_DAYS) for (p in Skripsi.PREDIKAT_NAMES.keys) out += yudisium(c, p)
        // Later graduation days: the family again, and friends who come to watch.
        for (c in Skripsi.WISUDA_DAYS.drop(1)) out += Scene("wisuda_$c", "Wisuda", Cond(dayFrom = c, dayTo = c, from = 6 * 60, until = 12 * 60, at = "kantor", all = LIFE + setOf("lulus"), none = setOf("wisuda_selesai")), listOf(
            Say("", "Aula Universitas Senja penuh toga hitam lagi, kali ini dengan wajah-wajah adik tingkat. Ayah memakai batik yang sama, kerahnya tetap kaku."),
            Say("", "Di barisan penonton ada Gilang dan Salsa, yang datang tanpa diberi tahu. Salsa membawa kamera, Gilang membawa balon."),
            Say("", "Namamu dipanggil. Pak Seno memindahkan tali togamu dari kiri ke kanan, sedikit lebih lama dari yang lain."),
            Say("Pak Seno", "Terlambat sedikit, tapi sampai. Itu yang saya minta: jangan menghilang.", Mood.SENYUM),
            Say("Ibu", "Ibu bangga, Nak. Sama bangganya dengan kalau kamu wisuda paling awal.", Mood.SEDIH),
            Say("", "Di halaman, Nadia menyusun semua orang untuk satu foto. Gilang ikut masuk barisan keluarga, dan tidak ada yang keberatan."),
        ), effects = listOf(friend("ibu", 3), friend("ayah", 3), friend("nadia", 2), friend("seno", 2), friend("gilang", 1), Effect.Need(Needs.WARAS, 30), Effect.Time(3 * 60), flag("wisuda_selesai"), flag("wisuda_" + c)))
        out += Scene("pindah_pelabuhan", "Pindah ke Kota Pelabuhan", Cond(dayFrom = 1116, from = 6 * 60, until = 12 * 60, at = "stasiun", all = LIFE + setOf("ikut_ke_pelabuhan"), none = setOf("pindah_pelabuhan")), listOf(
            Say("", "Dua kardus dan satu ransel. Empat tahun di Kota Senja ternyata muat di bagasi kereta pagi."),
            Say("", "Dari jendela kereta, Bukit Senja terlihat sebentar, lalu hilang di balik tikungan."),
            Say("Aira", "Selamat datang di Kota Pelabuhan. Kosmu yang pintunya hijau. Jangan salah masuk ke kosku.", Mood.SENYUM),
            Say("", "Bu Ratih menyerahkan kunci dan sepiring pisang goreng. Dari jendela kamar barumu, laut kelihatan sedikit, di antara dua atap."),
            Line.Do(listOf(flag("pindah_pelabuhan"), Effect.Overnight(7 * 60))),
            Say("", "Pagi pertama di Kota Pelabuhan. Bau laut, suara kapal, dan pesan dari Aira: sarapan di warung ujung gang?"),
        ), effects = listOf(love(3), Effect.Money(-150_000, "Kirim barang pindahan lewat Kilat Senja"), Effect.Need(Needs.WARAS, 15)))
        out += Scene("pindah_desa", "Pulang ke Tanjung Lentera", Cond(dayFrom = 1116, from = 6 * 60, until = 12 * 60, at = "stasiun", all = LIFE + setOf("pulang_ke_desa"), none = setOf("pindah_desa")), listOf(
            Say("", "Dua kardus dan satu ransel. Kereta pagi yang sama yang membawamu ke kota empat tahun lalu, sekarang ke arah sebaliknya."),
            Say("", "Ayah menunggu di stasiun kecil Tanjung Lentera dengan motor. Kali ini Nadia ikut, duduk di belakang, memegang toga yang kamu titipkan."),
            Say("Ayah", "Selamat datang di rumah. Kamarmu masih kamarmu.", Mood.SENYUM),
            Line.Do(listOf(flag("pindah_desa"), Effect.Overnight(7 * 60))),
            Say("", "Pagi pertama di rumah. Suara ombak, bau gorengan Ibu, dan Ayah yang bertanya apakah kamu mau ikut ke dermaga."),
        ), effects = listOf(friend("ayah", 3), friend("ibu", 2), friend("nadia", 2), Effect.Money(-100_000, "Kirim barang pindahan lewat Kilat Senja"), Effect.Need(Needs.WARAS, 20)))
        return out
    }

    private fun afterCalendar(): List<CalEvent> {
        val out = ArrayList<CalEvent>()
        // Wednesdays a second-chance defence can be held on, while it is open.
        val wednesdays = (Skripsi.SIDANG_2 + 3..Life.LIVED_DAYS).filter { Campus.dayName(it) == "Rabu" }
        for (w in wednesdays.take(40)) out += CalEvent(w, "09.00", "Sidang ulang bisa diadakan di Kampus", Cond(all = LIFE + setOf("jadwal_sidang_ulang"), none = setOf("sidang_selesai")), open = "map:kantor")
        for (c in Skripsi.WISUDA_DAYS) {
            out += CalEvent(c - Skripsi.YUDISIUM_BEFORE, "09.00", "Yudisium di aula Kampus", Cond(all = LIFE + setOf("lulus"), none = setOf("yudisium_selesai")), open = "map:kantor")
            if (c != Skripsi.WISUDA) out += CalEvent(c, "07.00", "Wisuda di aula Universitas Senja", Cond(all = LIFE + setOf("lulus"), none = setOf("wisuda_selesai")), open = "map:kantor")
        }
        out += CalEvent(1116, "06.00", "Pindah ke Kota Pelabuhan: kereta pagi", Cond(all = LIFE + setOf("ikut_ke_pelabuhan"), none = setOf("pindah_pelabuhan")), open = "map:stasiun")
        out += CalEvent(1116, "06.00", "Pulang ke Tanjung Lentera: kereta pagi", Cond(all = LIFE + setOf("pulang_ke_desa"), none = setOf("pindah_desa")), open = "map:stasiun")
        return out
    }
}
