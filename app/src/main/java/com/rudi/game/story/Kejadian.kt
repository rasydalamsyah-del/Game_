package com.rudi.game.story

import kotlin.random.Random

/**
 * Small things that happen on their own (taken from "kejadian acak" in Rudi's own game, Threads of
 * Destiny, and fitted to a student's life in Kota Senja). Bab 1 is a written fortnight, so these start
 * with the free life after it: each morning at most one may happen. Some only change something
 * ("you got caught in the rain"); others wait in the Rumah app with two choices until the day ends.
 * What happens depends on your kos, the weather, your money and who you know.
 */
object Kejadian {
    /** One answer. [until] is the latest minute of the day it can still be chosen (the event says "this morning"). */
    class Pick(val label: String, val result: String, val until: Int = 24 * 60,
               /** Money the choice spends; it can't be chosen without it. */
               val cost: Long = 0,
               /** An item from the bag the choice uses up. */
               val item: String? = null,
               /** Minutes the choice takes, so the phone can warn before it runs over an appointment. */
               val minutes: Int = 0,
               val act: (Engine) -> Unit)
    class Event(
        val id: String, val title: String, val text: String,
        /** Weight among the events that can happen today (bigger is likelier). */
        val weight: Int,
        val cond: (Engine) -> Boolean = { true },
        /** Happens at most once in a game. */
        val once: Boolean = false,
        /** What it does as soon as it happens. */
        val now: (Engine) -> Unit = {},
        val picks: List<Pick> = emptyList(),
        /** A note for Memo, when it is worth remembering. */
        val memo: String? = null,
    )

    /** Chance in percent that something happens on a given morning. */
    const val CHANCE = 45
    /** The same event does not come back within this many days. */
    const val REST = 10
    const val APP = "rumah"
    private const val SEED = "kej_seed"
    private const val TODAY = "kejadian:"
    private const val DONE = "kej_sudah_"
    private const val LAST = "kej_terakhir"
    private const val WHICH = "kej_nomor"

    private fun need(n: String, v: Int): (Engine) -> Unit = { Needs.add(it.w, n, v) }
    private fun knows(e: Engine, id: String) = Unlocks.contactOpen(e.w, id)
    /** Rain in the morning, when the day's event happens (an afternoon storm leaves the morning dry). */
    private fun rain(e: Engine) = Content.rainingAt(e.w.day, maxOf(e.w.minutes, 7 * 60))
    private fun rp(n: Long) = "Rp " + "%,d".format(n).replace(',', '.')

    val all: List<Event> = listOf(
        // --- kesehatan
        // --- Ramadan (Tanggal.ramadan): the month has its own small things.
        Event("patroli_sahur", "Patroli sahur", "Pagi ini Pak Darto mampir ke kos membawa kaleng biskuit bekas. Anak-anak kampung yang tiap dini hari patroli membangunkan sahur dengan kentongan sedang mengumpulkan uang untuk buka bersama di musala.", 6,
            cond = { Tanggal.ramadan(it.w.day) },
            picks = listOf(
                Pick("Ikut menyumbang (Rp 10.000)", "Pak Darto mengangguk senang. \"Nanti dini hari mereka pukul kentongan paling keras di depan kosmu.\"", cost = 10_000L) {
                    it.pay(-10_000, "Sumbangan patroli sahur"); Needs.add(it.w, Needs.WARAS, 6) },
                Pick("Maaf, Pak, lain kali", "Pak Darto tersenyum dan lanjut mengetuk kamar sebelah.") {})),
        // A call, not a chat: what Salsa says lives here, and the evening itself is at the warung (HomeLife "bukber_dadakan").
        Event("bukber_grup", "Ajakan bukber dadakan", "Salsa meneleponmu sebentar: \"Nanti sore bukber dadakan di Warung Bu Sri, dekat kosmu. Gilang sudah pesan tempat. Ikut?\"", 5,
            cond = { Tanggal.ramadan(it.w.day) && knows(it, "salsa") && !it.w.has("lulus") && !nearClassBukber(it.w.day) },
            picks = listOf(
                Pick("Ikut, nanti aku datang", "\"Jam setengah enam ya.\" Bukber menunggu di Warung Bu Sri antara 17.00 dan 19.30.") {
                    it.w.flags += BUKBER },
                Pick("Tidak ikut, buka di kos saja", "\"Oke, lain kali ya.\" Salsa menutup telepon.") {
                    Needs.add(it.w, Needs.WARAS, -1) })),
        // After graduation the class is scattered: the same evening becomes a small reunion.
        Event("bukber_alumni", "Ajakan bukber reuni kecil", "Salsa meneleponmu sebentar: \"Anak-anak kelas mau reuni kecil, bukber dadakan nanti sore di Warung Bu Sri. Gilang pulang kerja langsung ke sana. Ikut?\"", 5,
            cond = { Tanggal.ramadan(it.w.day) && knows(it, "salsa") && it.w.has("lulus") },
            picks = listOf(
                Pick("Ikut, nanti aku datang", "\"Jam setengah enam ya, kayak zaman kuliah.\" Bukber menunggu di Warung Bu Sri antara 17.00 dan 19.30.") {
                    it.w.flags += BUKBER },
                Pick("Tidak bisa kali ini", "\"Oke, salam dari anak-anak.\" Salsa menutup telepon.") {
                    Needs.add(it.w, Needs.WARAS, -1) })),
        Event("takjil_tetangga", "Takjil dari tetangga", "Tetangga kamar sebelah mengetuk pintu membawa sebungkus kolak pisang. \"Kebanyakan, buat buka nanti.\" Kolaknya kamu simpan di Tas.", 4,
            cond = { Tanggal.ramadan(it.w.day) },
            now = { it.apply(listOf(Effect.Item("kolak", 1))) }),
        Event("flu", "Demam dan flu", "Kepalamu berat dan badanmu panas. Sepertinya kamu kena flu.", 4,
            now = { Needs.hurt(it.w, "flu", 12); Needs.add(it.w, Needs.ENERGI, -15) },
            picks = listOf(
                Pick("Beli obat di apotek (Rp 15.000)", "Setelah minum obat dan tidur sebentar, badanmu terasa lebih ringan.", cost = 15000L) {
                    it.pay(-15_000, "Obat flu"); Needs.add(it.w, Needs.SEHAT, 12) },
                Pick("Minum obat flu dari Tas", "Obatnya bekerja. Setelah tidur sebentar, pusingmu hilang.", item = "obat_flu") {
                    it.apply(listOf(Effect.Item("obat_flu", -1))); Needs.add(it.w, Needs.SEHAT, 15) },
                Pick("Tahan saja, minum air hangat", "Kamu meringkuk di balik selimut. Semoga cepat sembuh.") {
                    Needs.add(it.w, Needs.ENERGI, 5); Needs.add(it.w, Needs.WARAS, -4) })),
        Event("kehujanan", "Kehujanan", "Hujan turun tiba-tiba waktu kamu keluar beli sarapan. Kamu basah kuyup sebelum sempat berteduh.", 6,
            cond = ::rain, now = { Needs.hurt(it.w, "hujan", 6); Needs.add(it.w, Needs.ENERGI, -6) }),
        Event("begadang", "Kurang tidur", "Tetangga kamar menyetel musik sampai lewat tengah malam. Pagi ini matamu berat.", 4,
            cond = { Kos.current(it.w)?.id != "melati" }, now = need(Needs.ENERGI, -12)),

        // --- uang dan kota
        Event("dompet_hilang", "Dompet hilang", "Di angkot yang penuh sesak, kamu baru sadar dompetmu sudah tidak ada di saku. Uang tunai dan kartu mahasiswamu ikut hilang.", 3,
            cond = { it.w.money >= 50_000 }, once = true,
            now = { val lost = (it.w.money * 3 / 10).coerceAtMost(300_000); it.pay(-lost, "Uang tunai di dompet yang hilang"); it.pay(-25_000, "Kartu mahasiswa pengganti"); Needs.add(it.w, Needs.WARAS, -12) },
            memo = "Dompet hilang di angkot. Urus kartu mahasiswa baru di TU (Rp 25.000). Lain kali taruh di saku depan."),
        Event("hp_murah", "Tawaran mencurigakan", "Sebuah akun di grup jual-beli Jendela menawarkan HP bagus seharga Rp 300.000, bayar di muka. \"Butuh uang cepat. Masih mulus.\"", 3,
            cond = { it.w.money >= 300_000 }, once = true,
            picks = listOf(
                Pick("Transfer dan beli", "Paket yang datang berisi HP mati total, dan akunnya sudah hilang. Kamu kena tipu.", cost = 300000L) {
                    it.pay(-300_000, "HP bekas di stasiun"); Needs.add(it.w, Needs.WARAS, -12) },
                Pick("Tolak dan pergi", "Kamu menggeleng dan berjalan cepat. Terlalu bagus untuk jadi kenyataan.") {
                    Needs.add(it.w, Needs.WARAS, 2) })),
        Event("dipalak", "Dipalak di gang", "Dua pemuda menghadang di gang sempit dekat rel. \"Bagi duit dong, anak baru.\"", 4,
            cond = { Kos.current(it.w)?.id == "ratmi" && it.w.money >= 20_000 },
            picks = listOf(
                Pick("Serahkan Rp 20.000", "Mereka tertawa dan pergi. Kamu gemetar sampai tiba di kos.", cost = 20000L) {
                    it.pay(-20_000, "Dipalak di Gang Rel"); Needs.add(it.w, Needs.WARAS, -8) },
                Pick("Lari ke rumah Bu Ratmi", "Bu Ratmi keluar membawa sapu, dan mereka bubar. \"Lain kali lewat jalan besar, Nak.\"") {
                    Needs.add(it.w, Needs.ENERGI, -10); Needs.add(it.w, Needs.WARAS, 2) })),
        Event("banjir", "Kamar kebanjiran", "Hujan semalam membuat air masuk dari bawah pintu. Kardus bukumu basah.", 5,
            cond = { Kos.current(it.w)?.id == "ratmi" && rain(it) },
            now = { it.pay(-25_000, "Ganti barang yang basah"); Needs.add(it.w, Needs.WARAS, -8) }),
        Event("uang_jalan", "Uang di jalan", "Waktu keluar beli sarapan, ada selembar Rp 50.000 tergeletak di depan gang kos.", 3, once = true,
            picks = listOf(
                Pick("Titipkan ke pos ronda", "Pak RT mencatat namamu. Siang itu pemiliknya datang dan mengucapkan terima kasih.") {
                    Needs.add(it.w, Needs.WARAS, 4); it.w.flags += "jujur_uang" },
                Pick("Masukkan saku", "Uangnya kamu simpan. Rasanya tidak seenak yang kamu kira.") {
                    it.pay(50_000, "Uang di jalan"); Needs.add(it.w, Needs.WARAS, -3) })),
        Event("harga_naik", "Harga naik", "Warung langgananmu menaikkan harga nasi bungkus. \"Cabai lagi mahal, {mas}.\"", 2, once = true,
            now = need(Needs.WARAS, -2), memo = "Warung langganan menaikkan harga nasi bungkus. Masak sendiri di kos lebih hemat."),

        // --- kos
        Event("teh_ratmi", "Teh dari Bu Ratmi", "Bu Ratmi mengetuk pintu membawa segelas teh manis. \"Anak rantau harus kuat, ya.\"", 4,
            cond = { Kos.current(it.w)?.id == "ratmi" && !Tanggal.ramadan(it.w.day) }, now = { Needs.add(it.w, Needs.WARAS, 4); Needs.add(it.w, Needs.MINUM, 15) }),
        // In Ramadan the same kindness comes for later: a bag of kolak to break the fast.
        Event("kolak_ratmi", "Kolak dari Bu Ratmi", "Bu Ratmi mengetuk pintu membawa sebungkus kolak. \"Buat buka nanti. Anak rantau harus kuat, ya.\" Kolaknya kamu simpan di Tas.", 4,
            cond = { Kos.current(it.w)?.id == "ratmi" && Tanggal.ramadan(it.w.day) }, now = { Needs.add(it.w, Needs.WARAS, 4); it.apply(listOf(Effect.Item("kolak", 1))) }),
        Event("listrik_padam", "Listrik padam", "Listrik di kosmu padam sejak subuh. Kipas mati dan kamarmu pengap.", 3,
            now = { Needs.add(it.w, Needs.WARAS, -4) }),
        Event("jam_malam", "Ditegur Bu Hartini", "Bu Hartini mengingatkan semua penghuni: pintu dikunci pukul 22.00, tidak ada tawar-menawar.", 2,
            cond = { Kos.current(it.w)?.id == "melati" }, once = true,
            memo = "Kos Cempaka: pintu dikunci pukul 22.00."),
        Event("galon", "Galon kos habis", "Galon di dapur kos habis, dan Mas Bram minta tolong angkat galon baru ke lantai dua.", 3,
            cond = { Kos.current(it.w)?.id == "residence" },
            picks = listOf(
                Pick("Bantu angkat", "Mas Bram memotong sedikit uang Wi-Fi bulan ini sebagai terima kasih.", until = 21 * 60) {
                    Needs.add(it.w, Needs.ENERGI, -10); it.pay(20_000, "Bantu Mas Bram") },
                Pick("Bilang sedang buru-buru", "Mas Bram mengangguk dan memanggil penghuni lain.") {})),

        // --- kerja serabutan (odd jobs in the city)
        // Life after moving: the house in Tanjung Lentera and the room in Gang Dermaga have their own days.
        Event("rumah_masakan_ibu", "Masakan Ibu", "Ibu memasak ikan bakar dan sayur asem. \"Makan dulu sebelum ke mana-mana.\" Kamu kenyang tanpa keluar uang.", 6,
            cond = { it.w.has("pindah_desa") }, now = { Needs.add(it.w, Needs.MAKAN, 45); Needs.add(it.w, Needs.WARAS, 4) }),
        Event("rumah_perahu", "Membantu Ayah di perahu", "Ayah memintamu memegang tali selagi ia menambal lambung Lentera Kecil. Tanganmu bau cat, Ayah bersiul.", 4,
            cond = { it.w.has("pindah_desa") }, now = { it.w.vars["ayah"] = it.w.v("ayah") + 1; Needs.add(it.w, Needs.ENERGI, -8); Needs.add(it.w, Needs.WARAS, 6) }),
        Event("rumah_pr_nadia", "PR Nadia", "Nadia menyodorkan buku PR di meja makan. \"Kak, rumus ini maksudnya apa?\" Setengah jam kemudian ia mengerti, dan pura-pura tidak senang.", 4,
            cond = { it.w.has("pindah_desa") }, now = { it.w.vars["nadia"] = it.w.v("nadia") + 1; Needs.add(it.w, Needs.WARAS, 3); it.advance(30) }),
        Event("dermaga_makan_ratih", "Makan malam Bu Ratih", "Bu Ratih, pemilik kos di Gang Dermaga, memasak terlalu banyak dan mengetuk pintu semua penghuni. Ada sup ikan dan kerupuk.", 5,
            cond = { it.w.has("pindah_pelabuhan") }, now = { Needs.add(it.w, Needs.MAKAN, 35); Needs.add(it.w, Needs.WARAS, 4) }),
        Event("dermaga_sore_aira", "Sore di dermaga", "Aira mengirim pesan: \"Ke dermaga yuk, mataharinya lagi bagus.\" Kalian duduk di ujung dermaga sampai lampu-lampu perahu menyala.", 5,
            cond = { it.w.has("pindah_pelabuhan") && it.w.v("aira") > 0 }, now = { it.w.vars["aira"] = it.w.v("aira") + 1; Needs.add(it.w, Needs.WARAS, 8); it.advance(60) }),
        Event("serabutan_warung", "Warung Bu Sri kekurangan orang", "Bu Sri kewalahan pagi ini. \"Bisa bantu cuci piring dua jam sebelum makan siang? Ibu bayar.\"", 4,
            picks = listOf(
                Pick("Bantu dua jam (Rp 40.000)", "Tanganmu keriput kena air sabun, tapi Bu Sri menambahkan sebungkus nasi.", until = 11 * 60, minutes = 120) {
                    it.advance(120); it.pay(40_000, "Bantu warung Bu Sri"); Needs.add(it.w, Needs.ENERGI, -12)
                    // Fasting: the rice is wrapped for magrib, into the bag; otherwise eaten at the warung.
                    if (Puasa.fasting(it.w)) it.apply(listOf(Effect.Item("nasi_bungkus", 1))) else Needs.add(it.w, Needs.MAKAN, 30) },
                Pick("Tidak bisa hari ini", "Bu Sri tersenyum. \"Lain kali ya.\"") {})),
        Event("serabutan_paket", "Titip antar paket", "Tetangga kos minta tolong antar paket ke kantor pos sebelum siang.", 3,
            picks = listOf(
                Pick("Antar (Rp 15.000)", "Paket sampai tepat waktu. Kamu dapat uang jajan dan jalan pagi.", until = 11 * 60 + 15, minutes = 45) {
                    it.advance(45); it.pay(15_000, "Antar paket tetangga"); Needs.add(it.w, Needs.ENERGI, -5) },
                Pick("Tolak dengan sopan", "Ia mengerti dan memesan kurir.") {})),

        // --- keluarga dan teman
        Event("ibu_obat", "Pesan dari Ibu", "Ibu bercerita warung gorengan sepi seminggu ini, dan obat darah tinggi Ayah sudah habis.", 3,
            cond = { it.w.money >= 100_000 }, once = true, picks = ibuPicks("obat Ayah",
                "\"Ya Allah, Nak. Terima kasih. Uangmu cukup untuk makan, kan?\"", "\"Tidak apa-apa. Ibu cuma cerita. Jaga dirimu.\"")),
        Event("ibu_genteng", "Genteng rumah bocor", "Ibu mengirim foto ember di ruang tengah. Hujan semalam membuat genteng rumah di desa bocor di tiga tempat.", 3,
            cond = { it.w.money >= 100_000 && it.w.day >= 40 }, once = true, picks = ibuPicks("genteng",
                "\"Nanti Ayah yang naik ke atap. Makasih ya, Nak.\"", "\"Iya, nanti Ayah tambal pakai plastik dulu.\"")),
        Event("ibu_nadia", "Seragam Nadia", "Ibu bilang rok seragam Nadia sobek, dan Nadia malu ke sekolah. Harga seragam baru Rp 85.000.", 3,
            cond = { it.w.money >= 100_000 && knows(it, "nadia") }, once = true, picks = ibuPicks("seragam Nadia",
                "\"Nadia pasti senang. Nanti Ibu bilang dari kakaknya.\"", "\"Nanti Ibu jahit dulu. Masih bisa dipakai.\"")),
        Event("tangkapan_besar", "Tangkapan besar Ayah", "Ayah mengirim foto perahu Lentera Kecil penuh ikan tongkol. \"Rezeki. Ini sedikit buat jajanmu.\"", 3,
            cond = { knows(it, "ayah") && it.w.day < 71 },
            now = { it.pay(100_000, "Kiriman Ayah"); it.w.vars["ayah"] = it.w.v("ayah") + 1; Needs.add(it.w, Needs.WARAS, 4) }),
        Event("angin_barat", "Musim angin barat", "Ombak di Tanjung Lentera sedang tinggi. Ayah sudah seminggu tidak melaut, dan kiriman bulan ini mungkin telat.", 6,
            cond = { knows(it, "ayah") && it.w.day >= 71 }, once = true,
            picks = listOf(
                Pick("Bilang tidak usah kirim bulan ini", "Ibu diam lama di telepon. \"Anak Ibu sudah besar.\" Kiriman bulan ini tidak datang.") {
                    it.w.vars["kiriman_berikut"]?.let { d -> it.w.vars["kiriman_berikut"] = Tanggal.plusDates(d, Kos.PERIOD) }
                    it.w.vars["ibu"] = it.w.v("ibu") + 3; it.w.vars["ayah"] = it.w.v("ayah") + 3; it.w.flags += "tolak_kiriman" },
                Pick("Bilang kamu masih butuh", "\"Iya, Ibu usahakan. Jangan khawatir.\"") { Needs.add(it.w, Needs.WARAS, -4) }),
            memo = "Musim angin barat. Ayah tidak melaut; kiriman dari rumah bisa telat."),
        Event("nadia_pulsa", "Nadia minta pulsa", "\"Kak, pulsaku habis, mau kirim tugas. Pinjam dua puluh lima ribu, nanti diganti pakai doa.\"", 3,
            cond = { knows(it, "nadia") && it.w.money >= 25_000 },
            picks = listOf(
                Pick("Kirimkan (Rp 25.000)", "\"Kakak terbaik sedunia. Bulan ini.\"", cost = 25000L) {
                    it.pay(-25_000, "Pulsa untuk Nadia"); it.w.vars["nadia"] = it.w.v("nadia") + 2 },
                Pick("Suruh minta ke Ibu", "\"Pelit.\" Lalu stiker kucing marah.") { it.w.vars["nadia"] = it.w.v("nadia") - 1 })),
        Event("damar_pinjam", "Damar butuh pinjaman", "Damar menelepon: ada pelanggan bengkel yang belum bayar, dan ia butuh Rp 50.000 untuk beli onderdil.", 3,
            cond = { knows(it, "damar") && it.w.money >= 50_000 && !it.w.has("damar_utang") },
            picks = listOf(
                Pick("Pinjamkan", "\"Minggu depan kuganti, sumpah.\" Ia terdengar lega.", cost = 50000L) {
                    it.pay(-50_000, "Pinjamkan ke Damar"); it.w.vars["damar"] = it.w.v("damar") + 2; it.w.flags += "damar_utang"; it.w.vars["damar_pinjam_hari"] = it.w.day },
                Pick("Maaf, sedang tidak ada", "\"Santai, aku cari jalan lain.\"") {})),
        Event("damar_bayar", "Damar membayar utang", "Damar mengirim Rp 50.000 dan satu foto motor yang sudah jalan lagi. \"Lunas, ya.\"", 6,
            cond = { it.w.has("damar_utang") && it.w.day >= it.w.v("damar_pinjam_hari") + 7 }, now = {
                it.pay(50_000, "Damar bayar utang"); it.w.flags -= "damar_utang"; it.w.vars["damar"] = it.w.v("damar") + 1 }),
        Event("bima_traktir", "Ditraktir Bima", "Bima menang lomba desain kecil-kecilan dan mentraktirmu bakso di depan kampus.", 3,
            cond = { knows(it, "bima") && !Tanggal.ramadan(it.w.day) }, now = {
                Needs.add(it.w, Needs.MAKAN, 35); Needs.add(it.w, Needs.WARAS, 4); it.w.vars["bima"] = it.w.v("bima") + 1 }),
        Event("bima_takjil", "Takjil dari Bima", "Bima menang lomba desain kecil-kecilan dan membelikanmu takjil untuk berbuka nanti. \"Jangan dimakan sekarang, ya.\" Takjilnya kamu simpan di Tas.", 3,
            cond = { knows(it, "bima") && Tanggal.ramadan(it.w.day) }, now = {
                it.apply(listOf(Effect.Item("takjil", 1))); Needs.add(it.w, Needs.WARAS, 4); it.w.vars["bima"] = it.w.v("bima") + 1 }),
        Event("bekal_wulan", "Bekal dari Wulan", "Wulan menitipkan sekotak nasi goreng di kantin. \"Kebanyakan masak. Jangan geer.\"", 3,
            cond = { knows(it, "wulan") && !Tanggal.ramadan(it.w.day) }, now = {
                Needs.add(it.w, Needs.MAKAN, 30); it.w.vars["wulan"] = it.w.v("wulan") + 1 }),
        Event("bekal_buka_wulan", "Bekal buka dari Wulan", "Wulan menitipkan sekotak nasi goreng di kantin. \"Buat buka puasa. Kebanyakan masak, jangan geer.\" Kotaknya kamu simpan di Tas.", 3,
            cond = { knows(it, "wulan") && Tanggal.ramadan(it.w.day) }, now = {
                it.apply(listOf(Effect.Item("nasi_goreng", 1))); it.w.vars["wulan"] = it.w.v("wulan") + 1 }),

        // --- kampus
        Event("kuliah_batal", "Kuliah dibatalkan", "Grup kelas ramai: dosen pagi ini berhalangan, kuliah diganti tugas baca.", 3,
            cond = { knows(it, "grup_kelas") && Campus.courseOn(it.w.day) != null }, now = need(Needs.WARAS, 3)),
        Event("fotokopi", "Fotokopi antre panjang", "Semua orang memfotokopi bahan kuliah di tempat yang sama. Kamu menunggu setengah jam.", 3,
            cond = { Campus.courseOn(it.w.day) != null }, now = { it.advance(30); Needs.add(it.w, Needs.WARAS, -2) }),
    )

    /** Send Ibu Rp 50.000, or tell her money is tight. */
    private fun ibuPicks(what: String, thanks: String, fine: String) = listOf(
        Pick("Kirim Rp 50.000 untuk $what", thanks, cost = 50000L) {
            it.pay(-50_000, "Kirim ke Ibu ($what)"); it.w.vars["ibu"] = it.w.v("ibu") + 2; it.w.vars["ayah"] = it.w.v("ayah") + 1 },
        Pick("Bilang uangmu juga sedang seret", fine) { Needs.add(it.w, Needs.WARAS, -3) })

    fun event(id: String) = all.first { it.id == id }

    /** Why [p] can't be chosen now, or null. */
    fun pickBlocked(w: World, p: Pick): String? = when {
        w.minutes > p.until -> "Sudah lewat pukul ${World.clockText(p.until)}."
        p.cost > 0 && w.money < p.cost -> "Uangmu kurang."
        p.item != null && (w.bag[p.item] ?: 0) <= 0 -> "Tidak ada di Tas."
        else -> null
    }
    /** Which answer was given to today's [ev], if any. */
    fun picked(w: World, ev: Event): Int? = ev.picks.indices.firstOrNull { w.has("kej_pilih_${ev.id}_$it@${w.day}") }

    /** Whether [ev] happened within the last [REST] days (so it doesn't repeat too soon). */
    fun recent(w: World, ev: Event): Boolean = (w.day - REST until w.day).any { w.has("kej_hari_" + ev.id + "@" + it) }

    /** Today's event that still waits for your choice, or null. */
    fun pending(w: World): Event? = w.flags.filter { it.startsWith(TODAY) }.firstNotNullOfOrNull { f -> all.firstOrNull { TODAY + it.id == f } }

    /** What happened today, for the Rumah app, or null. */
    fun today(w: World): Event? = if (w.vars[LAST] == w.day) all.getOrNull(w.v(WHICH)) else null

    /** Each morning after Bab 1: maybe one event. Yesterday's unanswered choice goes away. */
    fun morning(e: Engine, rng: Random? = null) {
        val w = e.w
        w.flags.removeAll { it.startsWith(TODAY) }
        if (!Life.bab1Done(w)) return
        // Up at 03.30 for sahur: the day's small event waits for daylight (later()), not the dark before dawn.
        if (w.minutes < DAWN) { w.flags += WAITING; return }
        roll(e, rng)
    }

    /** After sahur and Tidur lagi (or any time past [DAWN]): the day's chance of an event, once. */
    fun later(e: Engine) {
        val w = e.w
        if (WAITING !in w.flags || w.minutes < DAWN) return
        w.flags -= WAITING
        roll(e, null)
    }
    const val DAWN = 5 * 60
    /** Said yes to Salsa's call: tonight's bukber at the warung (cleared with the day's other event flags). */
    const val BUKBER = TODAY + "bukber_dadakan"
    /** Already broke the fast this evening (mosque, warung or the class at Kafe Lentera): one iftar a night. */
    const val BERBUKA = TODAY + "sudah_berbuka"
    /** The class's own bukber at Kafe Lentera (KotaHidup, Ramadan start + 10): no second bukber on the days around it. */
    fun nearClassBukber(day: Int) = Tanggal.ramadans.any { kotlin.math.abs(day - (it.start + 10)) <= 2 }
    private const val WAITING = TODAY + "menunggu_pagi"

    /** Tests that count money to the rupiah switch the morning's chance off. */
    @JvmField var quiet = false

    private fun roll(e: Engine, rng: Random?) {
        if (quiet) return
        val w = e.w
        val seed = w.vars.getOrPut(SEED) { Random.nextInt() }
        val r = rng ?: Random(seed * 31 + w.day)
        if (r.nextInt(100) >= CHANCE) return
        val can = all.filter { (!it.once || !w.has(DONE + it.id)) && !recent(w, it) && it.cond(e) }
        if (can.isEmpty()) return
        var n = r.nextInt(can.sumOf { it.weight })
        val ev = can.first { n -= it.weight; n < 0 }
        happen(e, ev)
    }

    /** Make [ev] happen now (also used by tests). */
    fun happen(e: Engine, ev: Event) {
        val w = e.w
        w.flags += DONE + ev.id
        w.flags += "kej_hari_" + ev.id + "@" + w.day
        w.vars[LAST] = w.day
        w.vars[WHICH] = all.indexOf(ev)
        // Only an earlier event's waiting choice goes; the evening's plans (BUKBER, BERBUKA) stay.
        w.flags.removeAll { f -> all.any { TODAY + it.id == f } }
        ev.now(e)
        ev.memo?.let { e.addMemo(ev.title, it) }
        if (ev.picks.isNotEmpty()) w.flags += TODAY + ev.id
        e.notify(APP, ev.title, ev.text, ev.id)
    }

    /** Answer today's event with its [index]th choice. Returns the result line, or null. */
    fun choose(e: Engine, index: Int): String? {
        val ev = pending(e.w) ?: return null
        val p = ev.picks.getOrNull(index) ?: return null
        if (pickBlocked(e.w, p) != null) return null
        e.w.flags -= TODAY + ev.id
        p.act(e)
        e.w.flags += "kej_pilih_${ev.id}_$index@${e.w.day}"
        e.refresh()
        return p.result
    }

    fun cost(n: Long) = rp(n)
}
