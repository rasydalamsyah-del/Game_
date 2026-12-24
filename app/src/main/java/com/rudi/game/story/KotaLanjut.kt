package com.rudi.game.story

import com.rudi.game.story.Line.Say

/**
 * The town in the later years (from the third year to Life.LIVED_DAYS): news, the neighbourhood
 * forum and Jendela posts that KotaHidup only wrote for the first two years, Iduladha every year,
 * and a forum post about once a month so the town never falls silent.
 */
object KotaLanjut {
    private val LIFE = setOf(Life.DONE)
    private val years get() = 0 until Life.LIVED_DAYS / World.YEAR_DAYS

    private fun n(id: String, cat: String, title: String, body: String, day: Int, place: String, at: Slot = Slot.SIANG, days: Int = 10, all: Set<String> = emptySet()) =
        News(id, cat, title, body, Cond(dayFrom = day, dayTo = day + days, all = LIFE + all), place = place, at = at)
    private fun <T> pick(list: List<T>, i: Int) = list[i.mod(list.size)]
    private fun g(who: String, text: String) = Msg(false, text, from = who)

    // ------------------------------------------------------------------ news

    /** Year three's own news (days 561 to 840), between the stories of ChatTahun3. */
    private val yearThree = listOf(
        n("n27_maba", "Kampus", "Universitas Senja sambut mahasiswa baru angkatan keempat", "Ospek digelar tiga hari di aula utama. Panitia himpunan memandu kampus keliling.", 565, "kantor", Slot.PAGI),
        n("n27_angin", "Cuaca", "Angin barat datang lebih awal di pesisir selatan", "Nelayan Tanjung Lentera diminta menunda melaut sampai gelombang turun.", 631, "pantai"),
        n("n28_kkn", "Kampus", "Mahasiswa KKN Universitas Senja diberangkatkan ke desa-desa", "Dua minggu tinggal bersama warga: perpustakaan anak, pembukuan nelayan dan petani kopi.", 678, "stasiun", Slot.PAGI),
        n("n28_kknpulang", "Kampus", "Kelompok KKN pulang, desa minta program dilanjutkan", "Kepala desa menulis surat terima kasih ke fakultas dan meminta kelompok berikutnya.", 695, "kantor"),
        n("n29_festival", "Hiburan", "Festival musik Kota Pelabuhan hadirkan band kampus", "Senja Akustik dari Universitas Senja tampil sore hari di panggung dekat dermaga.", 642, "stasiun", Slot.MALAM, days = 5),
        n("n30_pameran", "Hiburan", "Pameran foto Tiga Tahun di Kota Senja dibuka di Kafe Lentera", "Fotografer muda kota memotret bukit, pasar dan teman-temannya selama tiga tahun.", 760, "kafe", Slot.MALAM, days = 7),
        n("n30_badminton", "Olahraga", "Turnamen badminton antar-SMA digelar di gedung olahraga", "Delapan sekolah bertanding. Pemain dari desa pesisir jadi kejutan.", 788, "lapangan"),
        n("n31_skripsi", "Kampus", "Mahasiswa tingkat akhir mulai antre bimbingan skripsi", "Ruang dosen penuh setiap Kamis sore. Perpustakaan menambah meja di lantai dua.", 815, "kantor"),
    )

    /** The holidays of every year that KotaHidup has no news for. */
    private val holidayNews: List<News> by lazy {
        val out = ArrayList<News>()
        for (y in years) {
            if (y >= 2) Tanggal.dayOf(24, 12, y).let { out += n("n_natal_$y", "Kota", pick(listOf("Gereja Kasih bersiap sambut Natal", "Lampu Natal menghias jalan depan Gereja Kasih", "Paduan suara Natal latihan sampai malam"), y), "Warga dari berbagai kampung datang membantu menghias. Jalan ditutup sore hari.", it, "gereja", Slot.MALAM, days = 3) }
            if (y >= 1) Tanggal.dayOf(1, 1, y).let { out += n("n_tahunbaru_$y", "Kota", pick(listOf("Kembang api tahun baru dari Pelabuhan Senja", "Malam tahun baru ramai di Bukit Senja", "Tahun baru, warga kota berkumpul di alun-alun"), y), "Pesta kembang api digelar tepat tengah malam tadi. Petugas kebersihan bekerja sejak subuh.", it, "bukit", days = 3) }
            if (y >= 1) Tanggal.dayOf(17, 8, y).let { out += n("n_merdeka_$y", "Kota", pick(listOf("Lomba tujuh belasan kembali digelar di Lapangan Kota", "Panjat pinang tahun ini berhadiah sepeda dan kipas angin", "Upacara dan lomba anak meriahkan Hari Kemerdekaan"), y), "Balap karung, makan kerupuk dan panjat pinang. Panitia RT mengundang semua warga.", it - 3, "lapangan", days = 4) }
        }
        Tanggal.ramadans.forEachIndexed { i, r ->
            if (r.start > Life.LIVED_DAYS) return@forEachIndexed
            if (i == 2 || i >= 4) out += n("n_ramadan_$i", "Kota", pick(listOf("Pasar takjil buka lagi di dekat Masjid Al-Hikmah", "Ramadan tiba, lapak takjil memenuhi gang masjid", "Bulan puasa, jam buka kantin kampus bergeser ke sore"), i), "Kolak, gorengan dan es buah jadi buruan menjelang magrib.", r.start, "masjid", Slot.SORE, days = 20)
            if (i >= 1) out += n("n_lebaran_$i", "Kota", pick(listOf("Arus mudik Lebaran: kereta tambahan ke desa pesisir", "Stasiun Senja padat pemudik menjelang Idul Fitri", "Pemudik mulai berangkat, kota mulai sepi"), i), "Stasiun Senja menambah jadwal kereta pagi dan sore selama libur Lebaran.", r.lebaran - 5, "stasiun", days = 8)
        }
        for ((id, _, day) in Tanggal.lunarHolidays.filter { it.first == "iduladha" }) out += n("n_adha_$day", "Kota", "Iduladha: Masjid Al-Hikmah bagikan daging kurban", "Panitia menyembelih kambing dan sapi sumbangan warga, lalu membagikan dagingnya ke rumah-rumah.", day - 1, "masjid", days = 3)
        out
    }

    /** After graduation: a few things that come back every year. */
    private val yearlyNews: List<News> by lazy {
        val out = ArrayList<News>()
        for (y in 4 until years.last + 1) {
            val base = y * World.YEAR_DAYS
            out += n("n_maba_$y", "Kampus", "Universitas Senja sambut mahasiswa baru", "Adik-adik tingkat memenuhi aula. Himpunan memandu kampus keliling, seperti dulu.", base + 5, "kantor", Slot.PAGI)
            out += n("n_wisuda_$y", "Kampus", "Wisuda Universitas Senja di aula utama", "Ratusan toga hitam di halaman aula. Keluarga datang dari desa-desa sekitar kota.", Skripsi.WISUDA + (y - 3) * World.YEAR_DAYS - 5, "kantor", days = 7)
            out += n("n_angin_$y", "Cuaca", "Musim angin barat datang, nelayan diminta waspada", "Gelombang tinggi diperkirakan sampai Maret.", Tanggal.dayOf(5, 11, y), "pantai")
            out += n("n_kemarau_$y", "Cuaca", "Kemarau tiba, Pantai Senja kembali ramai", "Langit cerah diperkirakan sampai September.", Tanggal.dayOf(10, 6, y), "pantai")
        }
        out
    }

    val news: List<News> get() = yearThree + holidayNews + yearlyNews

    // ------------------------------------------------------------------ forum

    private val NEIGHBOURS = listOf(
        "Bu Ratna (RT 03)" to "Kerja bakti Minggu pagi. Yang bawa sapu dapat teh manis.",
        "Pak Darto" to "Lampu jalan di gang tiga sudah diganti. Terima kasih yang sudah lapor.",
        "Mbak Lilis" to "Kafe Lentera ada menu baru minggu ini. Coba dulu, komentar belakangan.",
        "Kiki Sinema" to "Bioskop Lentera putar film lama tiap Rabu malam. Harga pelajar.",
        "Bu Sri" to "Warung buka lebih pagi mulai besok. Nasi uduk ada lagi.",
        "Pak Karyo (pos ronda)" to "Ronda malam butuh dua orang lagi. Kopi ditanggung RT.",
        "Bu Melati" to "Bibit bunga gratis untuk warga yang mau menanam di depan rumah.",
        "Mas Bram" to "Ada kamar kosong di Senja Residence mulai bulan depan.",
        "Bu Ratna (RT 03)" to "Posyandu Kamis pagi di balai RT. Bawa buku KIA.",
        "Pak Darto" to "Selokan depan pasar sudah dikeruk. Semoga musim hujan ini tidak banjir.",
    )

    val forum: List<ForumPost> by lazy {
        val out = ArrayList<ForumPost>()
        // About one post a month from the third year on, so the forum is never empty for long.
        var day = 2 * World.YEAR_DAYS + 3
        var i = 0
        while (day <= Life.LIVED_DAYS) {
            val (who, text) = NEIGHBOURS[i % NEIGHBOURS.size]
            out += ForumPost(day, who, text, emptyList())
            day = Tanggal.plusDates(day, 30); i++
        }
        for (y in years) {
            if (y >= 2) out += ForumPost(Tanggal.dayOf(25, 12, y), "Bu Ratna (RT 03)", "Selamat Natal untuk tetangga yang merayakan. Jalan depan Gereja Kasih ditutup sore ini.", emptyList())
            if (y >= 2) out += ForumPost(Tanggal.dayOf(1, 1, y), "Kiki Sinema", "Selamat tahun baru, warga Senja! Semalam kembang api pelabuhan terlihat sampai gang tiga.", emptyList())
            if (y >= 1) out += ForumPost(Tanggal.dayOf(17, 8, y) - 2, "Bu Ratna (RT 03)", "Lusa tujuh belasan! Lomba anak jam 8, panjat pinang jam 10. Sumbangan hadiah dikumpulkan di pos ronda.", emptyList())
        }
        Tanggal.ramadans.forEachIndexed { i, r ->
            if (r.start > Life.LIVED_DAYS) return@forEachIndexed
            if (i == 2 || i >= 4) out += ForumPost(r.start, "Bu Ratna (RT 03)", "Selamat menunaikan ibadah puasa, warga Senja. Pasar takjil buka mulai jam tiga sore.", emptyList())
            if (i >= 1) out += ForumPost(r.lebaran, "Pak Darto", "Mohon maaf lahir dan batin, warga Senja. Kota sepi, separuh kampung mudik.", emptyList())
        }
        for ((_, _, d) in Tanggal.lunarHolidays.filter { it.first == "iduladha" }) out += ForumPost(d, "Pak Haji Umar (takmir)", "Pembagian daging kurban di serambi Masjid Al-Hikmah mulai jam sembilan. Bawa kupon dari RT.", emptyList())
        out
    }

    // ------------------------------------------------------------------ Iduladha

    private val adhaDays get() = Tanggal.lunarHolidays.filter { it.first == "iduladha" && it.third > World.LAST_DAY }.map { it.third }

    val beats: List<Beat> by lazy {
        adhaDays.mapIndexed { i, day ->
            Beat("iduladha_$day", "grup_keluarga", Cond(dayFrom = day, dayTo = day, from = 7 * 60, all = LIFE), listOf(
                g("ibu", "Selamat Iduladha, Nak. Ayah ikut patungan kambing kurban di masjid desa tahun ini"),
                g("ayah", pick(listOf("Kambingnya Ayah yang pilih. Paling gemuk sekampung.", "Dagingnya nanti dibagi ke tetangga yang belum melaut.", "Pak Karta yang menyembelih. Ayah yang memegang."), i)),
                g("nadia", "Aku bantu bungkus daging. Tanganku bau sampai besok"),
            ), listOf(
                Reply("Selamat Iduladha. Salam untuk Pak Karta dan tetangga.", listOf(friend("ibu", 1), friend("ayah", 1)), listOf(g("ibu", "Nanti Ibu sampaikan"), g("nadia", "Di kota ada salat Id juga kan, Kak?"))),
            ))
        }
    }

    val scenes: List<Scene> by lazy {
        adhaDays.map { day ->
            Scene("salat_adha_$day", "Iduladha di Masjid Al-Hikmah", Cond(dayFrom = day, dayTo = day, from = 6 * 60, until = 11 * 60, at = "masjid", all = LIFE), listOf(
                Say("", "Halaman Masjid Al-Hikmah penuh sajadah sampai ke jalan. Takbir terdengar sejak subuh."),
                Say("", "Selesai salat, warga bergotong royong di halaman belakang. Bapak-bapak memotong, ibu-ibu membungkus, anak-anak berlarian membawa kantong plastik."),
                Say("", "Kamu ikut membagikan kantong daging ke rumah-rumah di gang kos. Bu Sri memberimu satu kantong untuk dimasak sendiri."),
            ), effects = listOf(Effect.Item("bahan_masak", 1), Effect.Need(Needs.WARAS, 10), Effect.Time(2 * 60), flag("pernah_iduladha")))
        }
    }

    // ------------------------------------------------------------------ Jendela

    private fun o(text: String, answer: String) = Social.Option(text, answer)
    private fun p(id: String, who: String, day: Int, time: String, place: String, caption: String, likes: Int, vararg opts: Social.Option, all: Set<String> = emptySet(), none: Set<String> = emptySet()) =
        Social.Post(id, who, day, time, place, caption, likes, opts.toList(), all = LIFE + all, none = none)

    val posts: List<Social.Post> by lazy { listOf(
        p("salsa_kkn", "salsa", 694, "19.00", "stasiun", "Pulang KKN. Dua minggu, satu desa, satu kelompok yang sekarang seperti keluarga", 48,
            o("Rindu balai desanya", "Aku juga. Anak-anak itu!"), o("Fotomu bagus semua", "Modelnya yang bagus"), all = setOf("kkn_selesai")),
        p("salsa_17an2", "salsa", Tanggal.dayOf(17, 8, 1), "12.30", "lapangan", "Tim ember juara panjat pinang. Kipas anginnya kecil, bangganya besar", 52,
            o("Kita legenda", "Legenda berlumur oli"), o("Tahun depan sepeda", "Amin!"), all = setOf("lomba_17an_2")),
        p("nadia_turnamen", "nadia", 792, "15.00", "lapangan", "Semifinal. Kalah tiga set. Tahun depan menang. Spanduk Kakak terbalik", 31,
            o("Kakak bangga", "Makasih, Kak. Tapi spanduknya!"), o("Kamu hebat, Dik", "Hehe"), all = setOf("turnamen_nadia_ditonton")),
        p("salsa_tigatahun", "salsa", 826, "21.30", "bukit", "Foto keempat di Bukit Senja. Tiga tahun, orang yang sama, gelas plastik yang sama", 61,
            o("Tahun depan pakai toga", "Janji ya!"), o("Aku masih di tengah", "Tempatmu memang di tengah"), all = setOf("foto_tiga_tahun")),
        p("gilang_sidang", "gilang", Skripsi.SIDANG_1, "13.00", "kantor", "Kelas kita lulus sidang satu per satu. Aku menunggu di luar ruang sidang dengan balon yang dilarang masuk", 44,
            o("Makasih sudah menunggu", "Untukmu, balonnya aku tiup sendiri"), o("Giliranmu kapan, Lang?", "Doakan minggu depan"), all = setOf("sidang_selesai", "jadwal_sidang_1")),
        p("ibu_wisuda", "ibu", Skripsi.WISUDA, "13.00", "kantor", "Anak Ibu sarjana. Empat tahun naik kereta sendirian, hari ini pulang membawa toga", 87,
            o("Makasih, Bu. Ini buat Ibu", "Ibu menangis lagi, Nak"), o("Ibu paling cantik hari ini", "Bajunya pinjaman Bu RT, jangan bilang-bilang"), all = setOf("wisuda_selesai"), none = setOf("wisuda_terlewat", "wisuda_tertunda")),
        p("salsa_wisuda", "salsa", Skripsi.WISUDA, "14.00", "kantor", "Tujuh toga di udara. Gilang menangkap toga yang salah, seperti biasa", 73,
            o("Fotomu juara", "Kamu juga di foto itu!"), o("Toga Gilang kekecilan", "Itu sudah tradisi"), all = setOf("wisuda_selesai"), none = setOf("wisuda_terlewat", "wisuda_tertunda")),
        p("aira_wisuda", "aira", Skripsi.WISUDA, "16.00", "kafe", "Datang dari Kota Pelabuhan untuk satu toga. Sepadan", 39,
            o("Makasih sudah datang", "Kapan pun"), o("Toganya mau dipinjam?", "Nanti, waktu fotonya di Bukit Senja"), all = setOf("aira_di_wisuda")),
        p("aira_pindah", "aira", 1120, "18.00", "stasiun", "Tetangga baru di Gang Dermaga. Pintunya hijau, pemiliknya kucing", 42,
            o("Pemiliknya Bu Ratih", "Kucingnya yang berkuasa"), o("Sarapan di ujung gang?", "Jam tujuh. Jangan telat"), all = setOf("pindah_pelabuhan")),
        p("nadia_pulang", "nadia", 1120, "18.00", "rumah", "Kakak pulang ke rumah. Kamarku pindah ke ruang tengah lagi. Tidak apa-apa", 28,
            o("Makasih, Dik", "Tapi meja gambarku tetap di situ"), o("Kakak traktir es kelapa", "Dua. Satu buat Ayah"), all = setOf("pindah_desa")),
    ) + Skripsi.WISUDA_DAYS.drop(1).map { c ->
        p("ibu_wisuda_$c", "ibu", c, "13.00", "kantor", "Akhirnya. Anak Ibu sarjana. Sedikit terlambat, tapi sampai", 64,
            o("Makasih sudah sabar, Bu", "Ibu tidak menunggu, Ibu mendoakan"), o("Fotonya miring lagi", "Nadia yang pegang kamera"), all = setOf("wisuda_$c"))
    } }
}
