package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Do
import com.rudi.game.story.Line.Say

/** The days the big moments fall on. Day 1 is the crescent, [World.LAST_DAY] the full moon. */
object Days {
    const val FORK = 4        // 16.00: Dita's presentation or Bima's team practice
    const val GYM = 3         // Bima at the gym
    const val SCHOOL = 4      // the old school with Aira
    const val CINEMA = 5      // the cinema with Dita; the weekly report is due
    const val BEACH = 6       // the beach with Aira (Thursday, after class)
    const val RAIN = 7        // packing with Aira or the cafe with Dita
    const val AFTER_RAIN = 8  // Bima's bad news, Dita remembers your answer
    const val LIST = 9        // Aira's list of last things
    const val TRIAL = 10      // Bima's second trial at the town field
    const val FAREWELL = 11   // the farewell evening at Kafe Lentera
    const val TICKET = 12     // the station with Aira or Bima at the park
    const val EVE = 13        // the night before the full moon
}

/**
 * All story content: two weeks in a small town, from the crescent moon to the
 * full moon. Aira, a childhood friend, will move away on the night of the full
 * moon (the last day). The first week is getting to know the town again; the
 * second is Aira's packing, the farewells and the choices that decide the ending.
 */
object Content {

    // ------------------------------------------------------------------ people

    val contacts = listOf(
        Contact("aira", "Aira", 0xFFEC628C.toInt(), "online", "0812-3305-1717", gender = "P", age = 18),
        Contact("bima", "Bima", 0xFF5A96E6.toInt(), "sibuk main futsal", "0813-4420-9001", gender = "L", age = 19),
        Contact("harun", "Pak Harun", 0xFFC88C46.toInt(), "Kepala TU fakultas", "0811-2000-4567", gender = "L", age = 48),
        Contact("ibu", "Ibu", 0xFF46B482.toInt(), "Rumah", "0812-7788-2020", gender = "P", age = 46, family = true),
        Contact("dita", "Dita", 0xFFA06EDC.toInt(), "kakak tingkat", "0857-1212-3434", gender = "P", age = 20),
        // Bab 2 (story/ChatBab2): the rest of your family, and an old friend from primary school.
        Contact("ayah", "Ayah", 0xFF4A7FB5.toInt(), "Rumah", "0812-7788-1010", gender = "L", age = 49, family = true),
        Contact("nadia", "Nadia", 0xFFF08CB4.toInt(), "gambar terus", "0838-5521-0707", gender = "P", age = 14, family = true),
        Contact("damar", "Damar", 0xFF6B8E3D.toInt(), "di bengkel", "0821-6640-3311", gender = "L", age = 19),
        // Bab 3 (story/ChatBab3): Wulan from primary school, the class, and the class's academic advisor.
        Contact("wulan", "Wulan", 0xFF4FA36B.toInt(), "Pendidikan Biologi", "0852-3310-4488", gender = "P", age = 18),
        Contact("nayla", "Nayla", 0xFFE0A33A.toInt(), "menggambar", "0853-7712-2020", gender = "P", age = 18),
        Contact("fikri", "Fikri", 0xFF4D8CC8.toInt(), "ketua kelas", "0812-9090-1414", gender = "L", age = 19),
        Contact("gilang", "Gilang", 0xFFE86A3A.toInt(), "futsal dulu", "0813-2424-6565", gender = "L", age = 18),
        Contact("salsa", "Salsa", 0xFF2FA8A8.toInt(), "cari cahaya bagus", "0857-8080-3131", gender = "P", age = 19),
        Contact("reza", "Reza", 0xFF7B6CC8.toInt(), "main gitar", "0821-5151-7272", gender = "L", age = 20),
        Contact("putri", "Putri", 0xFFC85A8C.toInt(), "belajar", "0838-1919-0303", gender = "P", age = 18),
        Contact("seno", "Pak Seno", 0xFF5A7A4A.toInt(), "Dosen wali", "0811-3030-5050", gender = "L", age = 45),
    )

    /**
     * People who only write in a group chat. They have no chat of their own, no number to call
     * and no romance: Yoga from the office and Sekar, an old classmate who lives out of town.
     */
    val people = listOf(
        Contact("yoga", "Yoga", 0xFF3FB8AF.toInt(), "asisten lab komputer", "", gender = "L", age = 22),
        Contact("sekar", "Sekar", 0xFFE8A23A.toInt(), "teman SD", "", gender = "P", age = 18),
    )

    /** Group chats. They open in the story like a contact (see Unlocks.lockedContacts). */
    val groups = listOf(
        Contact("grup_kantor", "Tim TU Fakultas", 0xFFC88C46.toInt(), "Pak Harun, Dita, Yoga, kamu", "", members = listOf("harun", "dita", "yoga")),
        Contact("grup_sd", "Anak Tunas Senja", 0xFFEC628C.toInt(), "Aira, Bima, Sekar, kamu", "", members = listOf("aira", "bima", "sekar")),
        Contact("grup_keluarga", "Keluarga Kita", 0xFF46B482.toInt(), "Ayah, Ibu, Nadia, kamu", "", members = listOf("ayah", "ibu", "nadia")),
        Contact("grup_kkn", "KKN Kelompok 3", 0xFF3F9E8C.toInt(), "Nayla, Fikri, Gilang, Putri, kamu", "", members = listOf("nayla", "fikri", "gilang", "putri")),
        Contact("grup_kelompok", "Kelompok 3", 0xFF4D8CC8.toInt(), "Nayla, Fikri, Gilang, kamu", "", members = listOf("nayla", "fikri", "gilang")),
        Contact("grup_kelas", "Kelas 1A Ilmu Sosial", 0xFF2FA8A8.toInt(), "teman sekelas", "", members = listOf("salsa", "reza", "putri", "gilang", "fikri", "nayla")),
    )

    /** Every chat thread: people first, then the groups. */
    val threads: List<Contact> get() = contacts + groups

    private val beatIndex by lazy { beats.associateBy { it.id } }
    fun beatById(id: String): Beat? = beatIndex[id]

    fun contact(id: String): Contact? = contacts.firstOrNull { it.id == id } ?: groups.firstOrNull { it.id == id } ?: people.firstOrNull { it.id == id }

    // ------------------------------------------------------------------- chats

    /**
     * Every chat, in story order (docs/CERITA.md): the one-to-one chats of each week and the two
     * group chats. The engine delivers them one conversation at a time (see Engine.deliverBeats).
     */
    val beats: List<Beat> = ChatWeek1.beats + ChatWeek2.beats + GroupChats.beats + ChatBab2.beats + ChatBab3.beats + ChatBab4.beats + ChatBab5.beats + ChatBab6.beats + ChatBab7.beats + ChatSem2a.beats + ChatSem2b.beats + ChatSem3.beats + ChatSem4.beats + KotaHidup.beats + AiraJauh.beats + ChatTahun3.beats + ChatTahun4.beats + KotaLanjut.beats + Surel.beats + Susulan.beats + BelajarBareng.beats

    // ------------------------------------------------------------------ places

    /**
     * The town. [Place.x]/[Place.y] are positions on the Peta map (0..1); the
     * river runs down the middle, homes and the school are west of it, the
     * town centre east of it, the hills in the north-east and the beach along
     * the south. Hours are minutes of the day; null means always open.
     */
    val places = listOf(
        Place("rumah", "Kos", "Kamar kosmu di Kota Senja, jauh dari rumah di Desa Tanjung Lentera.", 0.17f, 0.57f, 0, Slot.values().toSet(), kind = "rumah"),
        Place("kantor", "Kampus", "Universitas Senja. Kamu kuliah di sini, dan kerja paruh waktu di ruang Tata Usaha fakultas.", 0.58f, 0.50f, 30, setOf(Slot.PAGI, Slot.SIANG, Slot.SORE), kind = "kerja"),
        Place("kafe", "Kafe Lentera", "Kafe hangat dengan lampu gantung kuning.", 0.58f, 0.30f, 20, setOf(Slot.PAGI, Slot.SIANG, Slot.SORE, Slot.MALAM), kind = "belanja"),
        Place("taman", "Taman Kota", "Lapangan futsal dan pohon-pohon tua.", 0.20f, 0.20f, 20, setOf(Slot.PAGI, Slot.SIANG, Slot.SORE, Slot.MALAM), kind = "alam"),
        Place("bukit", "Bukit Senja", "Tempat terbaik melihat matahari terbenam dan bulan.", 0.80f, 0.10f, 40, setOf(Slot.SORE, Slot.MALAM),
            closedWhen = setOf("hujan"), closedText = "Jalan ke bukit licin karena hujan.", kind = "alam"),
        Place("stasiun", "Stasiun", "Stasiun kecil di ujung kota.", 0.82f, 0.70f, 30, Slot.values().toSet(), kind = "umum"),
        Place("pasar", "Pasar Malam", "Lapak-lapak berlampu di lapangan dekat stasiun. Hanya buka malam.", 0.56f, 0.70f, 25, setOf(Slot.MALAM), kind = "belanja",
            closedWhen = setOf("hujan"), closedText = "Lapak-lapak tutup karena hujan deras."),
        Place("warung", "Warung Bu Sri", "Warung makan di depan gang. Nasi rames, teh manis, dan kabar terbaru tetangga.", 0.30f, 0.50f, 10, Slot.values().toSet(),
            hours = 6 * 60 until 22 * 60, kind = "belanja"),
        Place("minimarket", "Minimarket Sinar", "Minimarket kecil di ujung jalan. Lampunya tak pernah padam.", 0.32f, 0.63f, 10, Slot.values().toSet(), kind = "belanja"),
        Place("toko_bunga", "Toko Bunga Melati", "Toko bunga mungil yang wangi. Bu Melati hafal arti setiap bunga.", 0.10f, 0.45f, 15, Slot.values().toSet(),
            hours = 8 * 60 until 18 * 60, kind = "belanja"),
        Place("masjid", "Masjid Al-Hikmah", "Masjid berkubah hijau. Azannya terdengar sampai kamarmu.", 0.10f, 0.70f, 12, Slot.values().toSet(),
            hours = 4 * 60 until 22 * 60, kind = "ibadah"),
        Place("sekolah", "SD Tunas Senja", "Sekolah dasar tempat kamu dan Aira dulu belajar. Ayunan tuanya masih ada.", 0.30f, 0.37f, 15, Slot.values().toSet(),
            hours = 7 * 60 until 15 * 60, kind = "umum", locked = true),
        Place("lapangan", "Lapangan Kota", "Lapangan bola tempat warga berolahraga sore dan upacara.", 0.12f, 0.31f, 15, Slot.values().toSet(),
            hours = 6 * 60 until 22 * 60, kind = "hiburan"),
        Place("gereja", "Gereja Kasih", "Gereja tua berlonceng di pusat kota.", 0.84f, 0.28f, 25, Slot.values().toSet(),
            hours = 6 * 60 until 20 * 60, kind = "ibadah"),
        Place("bioskop", "Bioskop Lentera", "Bioskop tua dengan papan nama berlampu. Film baru setiap Jumat.", 0.72f, 0.40f, 30, Slot.values().toSet(),
            hours = 12 * 60 until 23 * 60, kind = "hiburan", locked = true),
        Place("gym", "Gym Raga", "Tempat angkat beban dan lari di treadmill. Musiknya keras.", 0.86f, 0.49f, 25, Slot.values().toSet(),
            hours = 6 * 60 until 21 * 60, kind = "kesehatan", locked = true),
        Place("rumah_sakit", "Rumah Sakit Harapan", "Rumah sakit kota. IGD-nya buka 24 jam.", 0.72f, 0.59f, 30, Slot.values().toSet(), kind = "kesehatan"),
        Place("mall", "Mal Pelabuhan Senja", "Mal berdinding kaca dekat pelabuhan: toko baju, buku, dan pujasera.", 0.68f, 0.80f, 45, Slot.values().toSet(),
            hours = 10 * 60 until 22 * 60, kind = "belanja", locked = true),
        Place("pantai", "Pantai Senja", "Pasir hangat dan ombak tenang di ujung selatan kota. Jauh, tapi indah.", 0.88f, 0.89f, 55, Slot.values().toSet(),
            hours = 5 * 60 until 21 * 60, kind = "alam", locked = true),
    )

    fun place(id: String) = places.first { it.id == id }

    /** Scenes that play when the player arrives somewhere. The first one whose condition holds plays once. */
    val scenes = listOf(
        Scene("bukit_1", "Bukit Senja", Cond(dayFrom = 1, dayTo = 1, at = "bukit"), listOf(
            Say("", "Angin sore membawa bau rumput basah. Aira berdiri di dekat bangku di bawah pohon, menatap kota di bawah."),
            Say("Aira", "Akhirnya datang juga, {nama}. Lihat, lampu-lampu kota mulai menyala."),
            Say("Aira", "Aku mau bilang sesuatu... Dua minggu lagi, pas bulan purnama, aku pindah ke Kota Pelabuhan.", Mood.SEDIH),
            Choose(listOf(
                Option("\"Kenapa baru bilang sekarang?\"", listOf(love(-1)), listOf(
                    Say("Aira", "Aku takut kamu marah. Maaf ya."))),
                Option("\"Aku pasti kangen.\"", listOf(love(1)), listOf(
                    Say("Aira", "Aku juga. Makanya aku mau dua minggu ini jadi hari-hari yang bagus."))),
                Option("Diam dan menggenggam tangannya", listOf(love(2)), listOf(
                    Say("", "Aira terdiam sebentar, lalu tersenyum kecil."))),
            )),
            Say("Aira", "Janji ya, sebelum aku pergi kita lihat bulan purnama dari sini."),
            Say("Aira", "Terus... menurutmu dua minggu ini kita harus gimana?"),
            Choose(listOf(
                // Branch A: look for a way to stay close. Opens the early job lead and a plan in Memo.
                Option("\"Aku akan cari cara supaya kita tetap dekat.\"", listOf(flag("tekad"),
                    Effect.Note("Rencana Kota Pelabuhan", "Aira pindah saat purnama ({tgl:14}).\n- Cari program pertukaran ke Universitas Pelabuhan\n- Tanya Kak Dita, dia tahu banyak info kampus\n- Jangan lupa festival di bukit")), listOf(
                    Say("Aira", "Kamu serius? ...Aku nggak mau berharap terlalu tinggi, tapi makasih."),
                    Say("", "Malam itu kamu mulai menulis rencana di Memo."))),
                // Branch B: make the most of the week. Opens the night market with Aira tomorrow.
                Option("\"Ayo kita nikmati dua minggu terakhir ini.\"", listOf(flag("nikmati"), flag("janji_pasar"), love(1)), listOf(
                    Say("Aira", "Setuju! Besok malam ada pasar malam dekat stasiun. Temani aku ya?"),
                    Say("", "Aira tersenyum lebar untuk pertama kalinya malam itu."))),
            )),
        ), listOf(flag("bukit_1"), Effect.Cg(1), unlock("app:route"))),

        // Day 2 night, only on the "nikmati" branch.
        Scene("pasar_2", "Pasar Malam", Cond(dayFrom = 2, dayTo = 2, slots = setOf(Slot.MALAM), all = setOf("janji_pasar"), at = "pasar"), listOf(
            Say("", "Lampu warna-warni bergantungan di atas lapak. Bau jagung bakar dan gulali memenuhi udara."),
            Say("Aira", "Lihat, ada lempar gelang! Hadiahnya gantungan kunci bulan.", Mood.SENYUM),
            Choose(listOf(
                Option("Mencoba sampai dapat (Rp 20.000)", listOf(Effect.Money(-20_000, "Pasar malam: lempar gelang"), flag("gantungan_bulan"), love(1)), listOf(
                    Say("", "Gelang kelima masuk tepat di leher botol. Penjaga lapak memberikan gantungan kunci bulan sabit."),
                    Say("Aira", "Buat aku? Aku pasang di tas, biar ikut ke Kota Pelabuhan.", Mood.SENYUM))),
                Option("Membelikan dua gulali (Rp 10.000)", listOf(Effect.Money(-10_000, "Pasar malam: gulali"), love(1)), listOf(
                    Say("Aira", "Manis banget. Kayak waktu kita kecil dulu, ya."))),
            )),
        ), listOf(flag("pasar_2"), Effect.Cg(12), Effect.Time(60))),

        Scene("taman_futsal", "Taman Kota", Cond(dayFrom = 2, dayTo = 2, slots = setOf(Slot.SORE), all = setOf("futsal_ya"), none = setOf("batal_futsal"), at = "taman"), listOf(
            Say("", "Lapangan futsal ramai. Bima melambai dari tengah lapangan."),
            Say("Bima", "Pas banget! Kamu jaga gawang ya."),
            Choose(listOf(
                Option("Lompat menyelamatkan bola", listOf(friend("bima", 1)), listOf(Say("", "Tanganmu menepis bola tepat di sudut gawang. Tim bersorak."))),
                Option("Main aman saja", emptyList(), listOf(Say("", "Kalian kalah tipis, tapi semua tertawa."))),
            )),
            Say("Bima", "Mantap. Minggu depan main lagi ya."),
        ), listOf(flag("futsal_main"), Effect.Cg(4), Effect.Time(90))),

        // Day 4: Bima's team practice, for players who kept their word to him instead of helping Dita.
        Scene("taman_latihan", "Taman Kota", Cond(dayFrom = Days.FORK, dayTo = Days.FORK, slots = setOf(Slot.SORE), all = setOf("latihan_ya"), none = setOf("batal_futsal"), at = "taman"), listOf(
            Say("", "Rumput lapangan masih basah bekas siraman sore. Bima sudah menaruh empat kerucut oranye di depan gawang."),
            Say("Bima", "Nah, datang beneran! Hari ini latihan kiper khusus buatmu. Pelatih tim kota katanya suka lewat sini."),
            Choose(listOf(
                Option("Latihan menangkap bola sampai magrib", listOf(friend("bima", 1), Effect.Need(Needs.ENERGI, -12)), listOf(
                    Say("", "Bola demi bola menghantam sarung tanganmu. Di tendangan terakhir kamu menangkapnya bersih, dan Bima bertepuk tangan."),
                    Say("Bima", "Gitu! Kalau aku dipanggil seleksi, kamu yang aku ajak latihan."))),
                Option("Duduk dan ngobrol di pinggir lapangan", listOf(Effect.Need(Needs.WARAS, 8)), listOf(
                    Say("Bima", "Jujur ya, aku deg-degan soal seleksi tim kota. Sabtu ini pengumumannya.", Mood.SEDIH),
                    Say("", "Kalian duduk sampai lampu taman menyala, membicarakan apa saja selain sepak bola."))),
            )),
        ), listOf(flag("latihan_4"), Effect.Time(75))),

        Scene("kafe_dita", "Kafe Lentera", Cond(dayFrom = Days.RAIN, dayTo = Days.RAIN, slots = setOf(Slot.SIANG, Slot.SORE), none = setOf("surat_lama"), at = "kafe"), listOf(
            Say("", "Hujan mengetuk kaca jendela. Dita melambaikan tangan dari meja pojok."),
            Say("Dita", "Kamu tahu kan Aira mau pindah? Dia dapat beasiswa pindah kuliah ke Universitas Pelabuhan, sambil kerja di perpustakaannya."),
            Say("Dita", "Kampusnya juga lagi buka program pertukaran mahasiswa. Cek surelmu, aku sudah teruskan infonya."),
            Choose(listOf(
                Option("\"Aku akan coba mendaftar.\"", listOf(flag("niat_lamar"), friend("dita", 1)), listOf(Say("Dita", "Nah gitu! Jangan cuma dipendam."))),
                Option("\"Aku nggak tahu harus gimana.\"", emptyList(), listOf(Say("Dita", "Pikirkan baik-baik. Yang penting jangan menyesal."))),
            )),
        ), listOf(flag("kafe_dita"), Effect.Cg(3))),

        Scene("rumah_bantu", "Rumah Aira", Cond(dayFrom = Days.RAIN, dayTo = Days.RAIN, slots = setOf(Slot.SIANG, Slot.SORE), all = setOf("bantu_aira"), none = setOf("kafe_dita"), at = "rumah"), listOf(
            Say("", "Kamu membantu Aira menempelkan label di kardus-kardus. Di salah satu kardus ada surat lama."),
            Say("Aira", "Ini surat yang kamu tulis waktu kita SD. Aku simpan terus.", Mood.SENYUM),
            Choose(listOf(
                Option("\"Masih kamu simpan?\"", listOf(love(1)), listOf(Say("Aira", "Tentu. Ini salah satu hal paling berharga yang aku punya."))),
                Option("Tertawa malu", emptyList(), listOf(Say("Aira", "Tulisanmu jelek banget waktu itu, hehe."))),
            )),
            Say("Aira", "Ini alamat rumah baruku di Kota Pelabuhan. Simpan ya, siapa tahu."),
        ), listOf(flag("surat_lama"), flag("alamat_aira"), Effect.Cg(5), Effect.Time(120),
            Effect.Note("Alamat baru Aira", "Jl. Dermaga Lama 12, Kota Pelabuhan.\nPerpustakaan kampus tempat Aira kerja paruh waktu ada di ujung jalan yang sama."))),
    )

    // Added after the main list so ids stay stable.
    val moreScenes = ChatBab2.scenes + ChatBab3.scenes + ChatBab4.scenes + ChatBab5.scenes + ChatBab6.scenes + ChatBab7.scenes + ChatSem2a.scenes + ChatSem2b.scenes + ChatSem3.scenes + ChatSem4.scenes + KotaHidup.scenes + AiraJauh.scenes + ChatTahun3.scenes + ChatTahun4.scenes + KotaLanjut.scenes + BelajarBareng.scenes + listOf(
        Scene("bima_4", "Taman Kota", Cond(dayFrom = Days.TICKET, dayTo = Days.TICKET, slots = setOf(Slot.SORE, Slot.MALAM), none = setOf("stasiun_4"), at = "taman", minVar = "bima" to 2), listOf(
            Say("", "Lampu taman baru menyala. Bima menendang bola ke dinding, sendirian."),
            Say("Bima", "Eh, datang juga. Aku kepikiran omonganmu soal Aira."),
            Say("Bima", "Kalau kamu memang mau menyusul, bilang. Aku punya sepupu di Kota Pelabuhan, kamu bisa numpang dulu."),
            Choose(listOf(
                Option("\"Serius? Makasih, Bim.\"", listOf(friend("bima", 1), flag("dukungan_bima")), listOf(
                    Say("Bima", "Santai. Teman itu buat saat-saat begini."))),
                Option("\"Aku belum yakin.\"", emptyList(), listOf(Say("Bima", "Pikirin aja. Tawaranku nggak kedaluwarsa."))),
            )),
        ), listOf(flag("bima_4"), Effect.Cg(2), Effect.Time(45))),
        Scene("stasiun_4", "Stasiun", Cond(dayFrom = Days.TICKET, dayTo = Days.TICKET, slots = setOf(Slot.SORE), all = setOf("temani"), none = setOf("bima_4"), at = "stasiun"), listOf(
            Say("", "Peron sore itu sepi. Aira memegang tiket kereta ke Kota Pelabuhan, membolak-baliknya pelan."),
            Say("Aira", "Rasanya baru kemarin kita naik kereta ini waktu karyawisata SD."),
            Choose(listOf(
                Option("\"Nanti aku antar kamu ke sini.\"", listOf(love(1)), listOf(Say("Aira", "Janji? Jangan telat kayak biasanya."))),
                Option("\"Kota Pelabuhan nggak jauh kok.\"", listOf(love(1), flag("bilang_dekat")), listOf(Say("Aira", "Dua jam naik kereta. Iya juga ya... nggak sejauh itu."))),
                Option("Diam saja", emptyList(), listOf(Say("", "Kereta lewat. Angin sore menerbangkan ujung rambut Aira."))),
            )),
            Say("Aira", "Keretaku berangkat jam 7 pagi, sehari setelah festival. Ini tiket peron buatmu, kalau mau mengantar."),
        ), listOf(flag("stasiun_4"), flag("tiket_peron"), Effect.Cg(13), Effect.Time(60))),

        // ---------------------------------------------------- new places, new days

        Scene("gym_3", "Gym Raga", Cond(dayFrom = Days.GYM, dayTo = Days.GYM, slots = setOf(Slot.SORE, Slot.MALAM), all = setOf("ajak_gym"), at = "gym"), listOf(
            Say("", "Musik berdentum dari pengeras suara. Bima sudah berkeringat di depan rak barbel."),
            Say("Bima", "Akhirnya! Pelatih, ini {nama}, temanku yang kiper itu."),
            Say("Bima", "Jujur ya, aku ke sini biar nggak kepikiran seleksi tim kota terus."),
            Choose(listOf(
                Option("Angkat beban bareng Bima", listOf(friend("bima", 1), Effect.Need(Needs.ENERGI, -15)), listOf(
                    Say("", "Lenganmu gemetar di set ketiga. Bima tertawa sampai hampir menjatuhkan barbelnya."),
                    Say("Bima", "Besok kita berdua pasti nggak bisa angkat sendok, hahaha."))),
                Option("Lari santai di treadmill", listOf(Effect.Need(Needs.WARAS, 8), Effect.Need(Needs.ENERGI, -8)), listOf(
                    Say("", "Kamu berlari pelan sambil melihat lampu kota dari jendela. Pikiranmu jadi lebih jernih."))),
            )),
            Say("Bima", "Makasih sudah datang. Rasanya lebih ringan kalau ada teman."),
        ), listOf(flag("gym_3"), Effect.Time(60))),

        Scene("sekolah_4", "SD Tunas Senja", Cond(dayFrom = Days.SCHOOL, dayTo = Days.SCHOOL, slots = setOf(Slot.SIANG), all = setOf("janji_sekolah"), at = "sekolah"), listOf(
            Say("", "Halaman sekolah sepi. Ayunan tua di bawah pohon mangga berderit pelan tertiup angin."),
            Say("Aira", "Masih sama ya. Bahkan cat merah di tiang benderanya masih mengelupas.", Mood.SENYUM),
            Say("Aira", "Ingat nggak, kelas lima kita mengubur kotak kenangan di bawah pohon itu? Kita janji buka waktu sudah besar."),
            Choose(listOf(
                Option("\"Ayo kita gali sekarang.\"", listOf(love(1), flag("kotak_kenangan")), listOf(
                    Say("", "Tanahnya lembap. Di dalam kotak kaleng itu ada dua kelereng, foto kelas, dan secarik kertas bertuliskan namamu dan nama Aira."),
                    Say("Aira", "Aku bawa fotonya ya. Kelerengnya buat kamu."))),
                Option("Duduk berdua di ayunan", listOf(love(1)), listOf(
                    Say("", "Kalian berayun pelan tanpa banyak bicara, seperti dua puluh tahun lalu."),
                    Say("Aira", "Kotaknya biar tetap di situ. Biar ada yang menunggu kita pulang."))),
            )),
        ), listOf(flag("sekolah_4"), Effect.Need(Needs.WARAS, 10), Effect.Time(60))),

        Scene("bioskop_5", "Bioskop Lentera", Cond(dayFrom = Days.CINEMA, dayTo = Days.CINEMA, slots = setOf(Slot.MALAM), all = setOf("nonton_dita"), at = "bioskop"), listOf(
            Say("", "Papan nama bioskop berkedip-kedip. Dita sudah menunggu di depan pintu, dua gelas teh di meja loket di sampingnya."),
            Say("Dita", "Tiketnya sudah aku beli, kamu ganti nanti aja."),
            Say("", "Filmnya tentang seorang penjaga mercusuar di kota pelabuhan. Dita menonton sambil sesekali melirikmu."),
            Say("Dita", "Universitas Pelabuhan lagi cari mahasiswa pertukaran yang mau bantu di TU mereka. Pak Harun yang pilih siapa yang direkomendasikan."),
            Choose(listOf(
                Option("\"Apa yang harus aku lakukan supaya dipilih?\"", listOf(friend("dita", 1), flag("tanya_cabang"),
                    Effect.Note("Pertukaran ke Universitas Pelabuhan", "Dari Kak Dita: Pak Harun memilih siapa yang direkomendasikan untuk pertukaran mahasiswa.\n- Kirim laporan mingguan tepat waktu\n- Kerjakan presentasi bersama Dita\nRekomendasi datang lewat Surel.")), listOf(
                    Say("Dita", "Laporan tepat waktu, dan presentasi kita kemarin. Pak Harun suka orang yang bisa dipercaya."))),
                Option("\"Aku belum kepikiran pindah.\"", emptyList(), listOf(
                    Say("Dita", "Iya, nggak apa-apa. Tapi pikirkan, sebelum terlambat."))),
            )),
        ), listOf(flag("bioskop_5"), Effect.Money(-35_000, "Tiket bioskop"), Effect.Need(Needs.WARAS, 10), Effect.Time(120))),

        Scene("pantai_6", "Pantai Senja", Cond(dayFrom = Days.BEACH, dayTo = Days.BEACH, slots = setOf(Slot.SORE), all = setOf("janji_pantai"), at = "pantai"), listOf(
            Say("", "Ombak datang pelan-pelan. Langit jingga memantul di pasir yang basah."),
            Say("Aira", "Jagung bakarnya enak banget. Di Kota Pelabuhan ada pantai juga sih, tapi pasti beda.", Mood.SENYUM),
            Say("", "Aira menulis sesuatu di pasir dengan ranting, lalu menghapusnya cepat-cepat sebelum kamu sempat membaca."),
            Choose(listOf(
                Option("\"Tadi kamu nulis apa?\"", listOf(love(1)), listOf(
                    Say("Aira", "Rahasia. Nanti aku kasih tahu, kalau waktunya pas.", Mood.SENYUM))),
                Option("\"Aku takut kehilangan kamu.\"", listOf(love(1), flag("jujur_pantai")), listOf(
                    Say("", "Aira berhenti mengunyah. Ombak menyapu kaki kalian."),
                    Say("Aira", "Aku juga. Makanya aku mau semua hari terakhir ini diingat.", Mood.SEDIH))),
                Option("Diam menikmati ombak", emptyList(), listOf(
                    Say("", "Matahari tenggelam. Kalian menunggu sampai bintang pertama muncul."))),
            )),
        ), listOf(flag("pantai_6"), Effect.Need(Needs.WARAS, 12), Effect.Time(120))),

        Scene("lapangan_10", "Lapangan Kota", Cond(dayFrom = Days.TRIAL, dayTo = Days.TRIAL, slots = setOf(Slot.SORE), all = setOf("hibur_bima"), at = "lapangan"), listOf(
            Say("", "Lapangan Kota ramai calon pemain. Bima memantul-mantulkan bola, wajahnya tegang."),
            Say("Bima", "Kamu datang! Tolong jaga gawang, aku mau latihan tendangan penalti.", Mood.SENYUM),
            Choose(listOf(
                Option("Jaga gawang sampai Bima yakin", listOf(friend("bima", 1), Effect.Need(Needs.ENERGI, -12)), listOf(
                    Say("", "Tendangan kesepuluh menghujam sudut atas. Kamu tidak bisa menjangkaunya, dan Bima berteriak kegirangan."),
                    Say("Bima", "Itu dia! Sekarang aku siap.", Mood.SENYUM))),
                Option("Semangati dari pinggir lapangan", emptyList(), listOf(
                    Say("Bima", "Oke, oke. Kalau aku gagal, kamu traktir bakso ya."))),
            )),
        ), listOf(flag("lapangan_10"), Effect.Time(90))),

        Scene("kafe_pamit", "Kafe Lentera", Cond(dayFrom = Days.FAREWELL, dayTo = Days.FAREWELL, slots = setOf(Slot.MALAM), all = setOf("undangan_pamit"), at = "kafe"), listOf(
            Say("", "Lampu gantung kuning menyala hangat. Meja pojok penuh kue, teh, dan foto-foto lama yang Aira bawa."),
            Say("Aira", "Semuanya sudah datang! Aku kira bakal sepi.", Mood.SENYUM),
            Say("Bima", "Mana mungkin. Siapa lagi yang bisa aku ledekin kalau kamu pergi?"),
            Say("Dita", "Aira, ini kenang-kenangan dari anak-anak TU. Jangan lupakan kota kecil ini ya."),
            Choose(listOf(
                Option("Bersulang untuk Aira", listOf(love(1)), listOf(
                    Say("", "Gelas-gelas teh beradu. Aira menunduk, tapi senyumnya kelihatan."),
                    Say("Aira", "Makasih. Kalian bikin aku susah pergi, tahu nggak?", Mood.SEDIH))),
                Option("Ceritakan kisah lucu kalian waktu kecil", listOf(love(1), friend("bima", 1)), listOf(
                    Say("", "Kamu bercerita soal Aira yang pernah tersangkut di pohon mangga sekolah. Satu kafe tertawa."),
                    Say("Aira", "Itu rahasia! Kamu jahat!", Mood.SENYUM))),
                // What Ibu asked you to bring, when it's in Tas.
                Option("Berikan buket bunga untuk Aira", listOf(Effect.Item("bunga", -1), love(2), flag("pamit_bawa_bunga")), listOf(
                    Say("", "Kamu menyerahkan buket mawar dan melati. Aira menciumnya lama sekali."),
                    Say("Aira", "Melati... kayak pagar rumah nenek. Kamu ingat ya.", Mood.SENYUM)), needs = "bunga"),
                Option("Berikan kue cokelat untuk Aira", listOf(Effect.Item("kue", -1), love(2), flag("pamit_bawa_kue")), listOf(
                    Say("", "Kamu menaruh sepotong kue cokelat di depan Aira. Bima langsung mengambil garpu."),
                    Say("Aira", "Bima! Ini punyaku. Makasih ya, {nama}.", Mood.SENYUM)), needs = "kue"),
            )),
            Say("Aira", "Sampai ketemu di festival ya. Jangan ada yang telat."),
        ), listOf(flag("pamit_11"), Effect.Money(-40_000, "Patungan pamitan Aira"), Effect.Time(90))),

        // Day 12: making a lantern with Dita at the park workshop. It is lit at the festival.
        Scene("taman_lentera", "Taman Kota", Cond(dayFrom = Days.TICKET, dayTo = Days.TICKET, slots = setOf(Slot.SIANG), all = setOf("janji_lentera"), at = "taman"), listOf(
            Say("", "Di bawah tenda sanggar, rangka bambu bertumpuk di atas tikar. Dita sudah memegang gunting dan kertas minyak kuning."),
            Say("Dita", "Kata ibu sanggarnya, lentera yang ditulisi harapan terbangnya lebih tinggi. Mitos sih, tapi lucu."),
            Say("", "Kalian menempel kertas pelan-pelan. Lentera Dita agak miring. Punyamu lebih parah."),
            Say("Dita", "Mau tulis apa di lenteramu?"),
            Choose(listOf(
                Option("\"Sampai jumpa lagi, Aira.\"", listOf(flag("lentera_jumpa")), listOf(
                    Say("Dita", "Singkat, tapi pas. Dia pasti senyum baca itu."))),
                Option("\"Terima kasih, kota kecil.\"", listOf(flag("lentera_kota")), listOf(
                    Say("Dita", "Buat semua orang, ya. Aku jadi ikut terharu."))),
                Option("Biarkan kosong dulu", emptyList(), listOf(
                    Say("Dita", "Oke, misterius. Tulis di bukit nanti, jangan sampai lupa."))),
            )),
            Say("Dita", "Punyaku? Rahasia. Nanti kamu lihat sendiri terbangnya."),
        ), listOf(flag("lentera_12"), friend("dita", 1), Effect.Need(Needs.WARAS, 8), Effect.Time(60))),

        // Day 13: the last breakfast with Aira at Warung Bu Sri.
        Scene("warung_sarapan", "Warung Bu Sri", Cond(dayFrom = Days.EVE, dayTo = Days.EVE, slots = setOf(Slot.PAGI), all = setOf("janji_sarapan"), at = "warung"), listOf(
            Say("", "Uap nasi goreng mengepul dari wajan. Bu Sri langsung mengenali kalian dan menaruh dua gelas teh manis tanpa ditanya."),
            Say("Aira", "Bu Sri masih ingat pesanan kita dari zaman seragam merah putih. Hebat ya.", Mood.SENYUM),
            Say("", "Bu Sri menambahkan telur ceplok di piring Aira. \"Buat bekal di kota orang,\" katanya sambil tertawa."),
            Say("Aira", "Di Kota Pelabuhan nanti, siapa yang tahu aku suka kecapnya banyak?"),
            Choose(listOf(
                Option("\"Kalau kamu pulang, kita sarapan di sini lagi.\"", listOf(flag("janji_warung")), listOf(
                    Say("Aira", "Janji? Bu Sri jadi saksinya.", Mood.SENYUM),
                    Say("", "Dari balik wajan, Bu Sri mengacungkan jempol."))),
                Option("\"Nanti aku kirim resep kecap ala Bu Sri.\"", emptyList(), listOf(
                    Say("Aira", "Mana ada resepnya. Rahasia dagang, tahu."),
                    Say("", "Kalian tertawa sampai teh manisnya hampir tumpah."))),
            )),
            Say("Aira", "Makasih ya, {nama}. Pagi ini rasanya kayak hari biasa. Aku butuh itu."),
        ), listOf(flag("sarapan_13"), Effect.Money(-25_000, "Sarapan di Warung Bu Sri"), Effect.Need(Needs.MAKAN, 35), Effect.Need(Needs.MINUM, 15),
            Effect.Need(Needs.WARAS, 8), Effect.Time(45))),
    )

    // ------------------------------------------------------------------- calls

    /** Every phone call of the story (StoryCalls); outside these nobody picks up (see busyReason). */
    val calls: List<Call> by lazy { StoryCalls.calls + AiraJauh.calls + Surel.lebaranCalls }

    /**
     * Why [contact] does not pick up a call the story has not asked for. It fits the person and the
     * hour: at work, on the road, in a meeting, asleep. Nothing else happens.
     */
    fun busyReason(contact: String, w: World): String {
        val name = contact(contact)?.name ?: return "Nomor yang kamu tuju tidak menjawab."
        val m = w.minutes
        if (m >= 22 * 60 || m < 6 * 60) return when (contact) {
            "harun" -> "Pak Harun tidak mengangkat. Di luar jam kerja beliau tidak menerima telepon."
            "ibu" -> "Ibu tidak mengangkat. Ibu biasa tidur sebelum jam sepuluh."
            else -> "$name tidak mengangkat. Sudah larut, mungkin sudah tidur."
        }
        val pick = (w.day + m / 90) % 2
        return when (contact) {
            // After the festival Aira lives in Kota Pelabuhan: lectures, the harbour library, the night bus home.
            "aira" -> if (w.day > World.LAST_DAY) when (w.slot) {
                Slot.PAGI -> if (pick == 0) "Aira tidak mengangkat. Pagi begini dia ada kuliah di kampusnya di Kota Pelabuhan." else "Aira tidak mengangkat. Mungkin dia sedang di angkot ke kampus."
                Slot.SIANG -> if (pick == 0) "Aira tidak mengangkat. Dia sedang praktikum, HP-nya di loker." else "Aira tidak mengangkat. Mungkin dia sedang makan siang bersama teman sekelasnya."
                Slot.SORE -> if (pick == 0) "Aira tidak mengangkat. Sore begini dia biasa membaca di perpustakaan dekat pelabuhan." else "Aira tidak mengangkat. Mungkin dia sedang jalan di dermaga, katanya sinyal di sana lemah."
                Slot.MALAM -> "Aira tidak mengangkat. Mungkin dia sedang mengerjakan tugas. Nanti dia chat."
            } else when (w.slot) {
                Slot.PAGI -> if (pick == 0) "Aira tidak mengangkat. Pagi begini dia sedang mengepak kardus di rumah." else "Aira tidak mengangkat. Mungkin dia sedang di jalan ke kantor pos."
                Slot.SIANG -> if (pick == 0) "Aira tidak mengangkat. Dia sedang mengurus surat pindah, nanti dia chat." else "Aira tidak mengangkat. Mungkin sedang membantu ibunya memilah barang."
                Slot.SORE -> "Aira tidak mengangkat. Sore begini dia suka jalan sendiri tanpa melihat HP."
                Slot.MALAM -> "Aira tidak mengangkat. Mungkin dia sedang makan malam bersama keluarganya."
            }
            "bima" -> when (w.slot) {
                Slot.PAGI, Slot.SIANG, Slot.SORE -> if (pick == 0) "Bima tidak mengangkat. Jam segini dia latihan di lapangan." else "Bima tidak mengangkat. HP-nya pasti di dalam tas, dia sedang latihan."
                Slot.MALAM -> "Bima tidak mengangkat. Mungkin dia masih di gym."
            }
            "dita" -> when (w.slot) {
                Slot.PAGI, Slot.SIANG -> if (pick == 0) "Dita menolak panggilan. Dia sedang rapat dengan tim." else "Dita tidak mengangkat. Mungkin sedang di depan klien."
                Slot.SORE -> "Dita tidak mengangkat. Dia sedang mengejar tenggat sebelum jam pulang."
                Slot.MALAM -> "Dita tidak mengangkat. Mungkin dia masih di jalan pulang."
            }
            "harun" -> when (w.slot) {
                Slot.PAGI, Slot.SIANG, Slot.SORE -> "Pak Harun tidak mengangkat. Beliau sedang rapat fakultas. Urusan TU lebih baik lewat surel."
                Slot.MALAM -> "Pak Harun tidak mengangkat. Di luar jam kerja beliau tidak menerima telepon."
            }
            "ibu" -> when (w.slot) {
                Slot.PAGI -> "Ibu tidak mengangkat. Pagi begini Ibu biasanya ke pasar."
                Slot.SIANG -> "Ibu tidak mengangkat. Mungkin Ibu sedang tidur siang."
                Slot.SORE -> "Ibu tidak mengangkat. Sore begini Ibu biasanya menyiram tanaman di halaman."
                Slot.MALAM -> "Ibu tidak mengangkat. Mungkin Ibu sedang di rumah tetangga."
            }
            else -> "$name tidak mengangkat."
        }
    }

    // -------------------------------------------------------------------- mail

    /** Newest last: the inbox shows them newest first, so later chapters' mail is added at the end. */
    val mails: List<Mail> by lazy { baseMails + ChatBab2.mails + Surel.mails }
    private val baseMails = listOf(
        Mail("m_selamat", "Toko HP Senja Seluler", "layanan@senjaseluler.sj", "Selamat datang di HP barumu",
            "Terima kasih sudah membeli HP di Senja Seluler. Beberapa tips agar HP barumu terasa akrab:\n\n" +
                "Aplikasi lain akan muncul di HP ini seiring cerita, lewat obrolan dengan orang-orang di sekitarmu. Waktu berjalan saat kamu kuliah, kerja paruh waktu, bepergian, atau tidur.\n\n" +
                "Jaga makan, minum, dan energimu: bepergian jauh itu melelahkan. Kerja paruh waktu memberi uang di Pay. Peta membawamu ke tempat-tempat di kota. Kalender mencatat janji penting. Jadwal kuliah, tugas, kuis dan nilaimu ada di aplikasi Kuliah. Tidur lewat Kalender untuk lanjut ke hari berikutnya.",
            Cond.ALWAYS),
        // Day 2: what Pak Harun's chat at 10.00 says he sent.
        Mail("m_harun_sambutan", "Pak Harun", "harun@unsenja.sj", "Selamat bergabung di Tata Usaha",
            "Selamat datang di Universitas Senja.\n\nMulai Senin, selain kuliah, kamu membantu Dita di ruang Tata Usaha fakultas. Jadwal shift dan tugas harianmu ada di aplikasi Kerja; setiap tugas tertulis jam mulai dan bayarannya. Bila ingin tambahan uang saku, ada shift input data pada sore hari.\n\nSemoga betah.\nHarun",
            Cond(dayFrom = 2)),
        Mail("m_harun_format", "Pak Harun", "harun@unsenja.sj", "Format laporan mingguan",
            "Selamat pagi.\n\nTolong laporan mingguan memakai format baru. Datanya ada di aplikasi Kerja, tugas \"Laporan mingguan\". Batas waktunya {tgl:5}.\n\nTerima kasih,\nHarun",
            Cond(dayFrom = 3), listOf(MailAction("Balas: Siap, Pak", "Siap, Pak. Akan saya kerjakan.", listOf(friend("harun", 1)), dayTo = 5))),
        Mail("m_lowongan_awal", "Dita", "dita@unsenja.sj", "Info yang kamu cari",
            "Aira cerita kamu lagi cari jalan ke Kota Pelabuhan. Kebetulan aku dapat ini.\n\n---\nUniversitas Pelabuhan membuka program pertukaran mahasiswa baru untuk satu semester. Pendaftaran lewat surel paling lambat malam bulan purnama.",
            Cond(dayFrom = 3, all = setOf("tekad", "kenal_dita")),
            listOf(MailAction("Kirim pendaftaran", "Dengan hormat, bersama surel ini saya mendaftar program pertukaran mahasiswa ke Universitas Pelabuhan untuk satu semester.", listOf(flag("lamaran")), dayTo = World.LAST_DAY))),
        Mail("m_lowongan", "Dita", "dita@unsenja.sj", "Fwd: Pertukaran Universitas Pelabuhan",
            "Ini infonya ya.\n\n---\nUniversitas Pelabuhan membuka program pertukaran mahasiswa baru untuk satu semester. Pendaftaran lewat surel paling lambat malam bulan purnama.",
            Cond(dayFrom = Days.RAIN, all = setOf("kafe_dita"), none = setOf("tekad")),
            listOf(MailAction("Kirim pendaftaran", "Dengan hormat, bersama surel ini saya mendaftar program pertukaran mahasiswa ke Universitas Pelabuhan untuk satu semester.", listOf(flag("lamaran")), dayTo = World.LAST_DAY))),
        Mail("m_rekomendasi", "Pak Harun", "harun@unsenja.sj", "Rekomendasi pertukaran mahasiswa",
            "Selamat pagi.\n\nSesuai pembicaraan kita di telepon kemarin: Universitas Pelabuhan mencari mahasiswa pertukaran yang bisa membantu di tata usaha mereka. Laporan dan presentasimu minggu lalu rapi, jadi saya bersedia merekomendasikan kamu. Balas sebelum malam bulan purnama.\n\nHarun",
            Cond(dayFrom = Days.TRIAL, all = setOf("presentasi", "laporan")),
            listOf(MailAction("Terima rekomendasi", "Terima kasih, Pak. Saya bersedia direkomendasikan untuk pertukaran ke Universitas Pelabuhan.", listOf(flag("rekomendasi"), Effect.Cg(11)), dayTo = World.LAST_DAY))),
        Mail("m_harun_marah", "Pak Harun", "harun@unsenja.sj", "Laporan mingguan belum masuk",
            "Laporan mingguan belum saya terima sampai batas waktu. Tolong lebih disiplin.",
            Cond(dayFrom = Days.BEACH, none = setOf("laporan"))),
        Mail("m_toko", "Toko Buku Kenanga", "info@kenanga.sj", "Promo pembatas buku",
            "Pembatas buku kayu ukir tangan, cocok untuk hadiah. Harga Rp 35.000. Bisa dibeli lewat Jelajah di kenanga.sj.",
            Cond(dayFrom = 2)),
    )

    // -------------------------------------------------------------------- news

    val news = listOf(
        News("n_warung", "Kota", "Warung Bu Sri kini buka sejak pukul enam", "Pelanggan pagi tidak perlu menunggu lagi. Nasi uduk dan teh manis sudah siap sebelum orang berangkat kerja dan kuliah.", Cond(dayTo = 3), 20),
        News("n_kereta", "Kota", "Kereta sore ke Kota Pelabuhan ditambah", "Mulai minggu depan ada keberangkatan tambahan setiap sore dari Stasiun Senja. Tiket dibeli di loket stasiun, dan jadwalnya bisa dilihat di kereta.sj lewat Jelajah.", Cond(dayTo = 4), 21),
        News("n_cerah", "Cuaca", "Senja paling cerah bulan ini", "Warga memadati Bukit Senja untuk menikmati matahari terbenam yang jingga keunguan.", Cond(dayTo = 2), 0),   // the hill at dusk, nobody in it
        News("n_festival", "Kota", "Festival Lentera digelar malam bulan purnama", "Panitia memastikan Festival Lentera tahun ini digelar di Bukit Senja pada malam bulan purnama, {tgl:14}, mulai pukul 19.00.", Cond(dayFrom = 2, dayTo = World.LAST_DAY), 6, place = "bukit", at = Slot.MALAM, festival = true),
        News("n_bioskop", "Hiburan", "Bioskop Lentera putar film kota pelabuhan", "Film tentang penjaga mercusuar di kota pelabuhan diputar setiap malam pukul 19.00 sepanjang minggu ini.", Cond(dayFrom = Days.SCHOOL, dayTo = Days.BEACH), 4, place = "bioskop", at = Slot.MALAM),
        News("n_pantai", "Cuaca", "Dua hari cerah, Pantai Senja ramai sore hari", "Ombak tenang dan langit cerah diperkirakan sampai Kamis. Pedagang jagung bakar kembali buka.", Cond(dayFrom = Days.CINEMA, dayTo = Days.BEACH), 5, place = "pantai", at = Slot.SIANG),
        News("n_seleksi", "Olahraga", "Seleksi ulang tim futsal kota digelar {tgl:10}", "Panitia membuka seleksi ulang di Lapangan Kota untuk pemain yang belum lolos tahap pertama.", Cond(dayFrom = Days.AFTER_RAIN, dayTo = Days.TRIAL), 7, place = "lapangan", at = Slot.SORE),
        News("n_lentera", "Kota", "Warga mulai membuat lentera kertas", "Sanggar di taman kota membagikan rangka bambu gratis bagi warga yang ingin membuat lentera sendiri untuk festival.", Cond(dayFrom = Days.FAREWELL, dayTo = World.LAST_DAY), 8, place = "taman", at = Slot.SORE),
        News("n_hujan", "Cuaca", "Hujan seharian, jalan ke bukit ditutup", "Jalur menuju Bukit Senja ditutup sementara karena licin. Diperkirakan dibuka kembali besok.", Cond(dayFrom = Days.RAIN, dayTo = Days.RAIN), 3, place = "bukit", at = Slot.SIANG, rainy = true),
        News("n_pelabuhan", "Ekonomi", "Universitas Pelabuhan perluas program pertukaran", "Kampus di kota sebelah membuka kuota baru untuk mahasiswa dari kota-kota kecil, lengkap dengan kerja paruh waktu di kampus.", Cond(dayFrom = Days.RAIN, dayTo = 25), 8, place = "stasiun", at = Slot.SIANG),
        // Small items that follow what the player did: the town notices.
        News("n_alumni", "Kota", "Alumni mampir sebelum SD Tunas Senja dicat ulang", "Beberapa alumni datang melihat kelas lama mereka. Coretan di meja kelas 6B ternyata masih ada.", Cond(dayFrom = Days.SCHOOL + 1, dayTo = Days.SCHOOL + 3, all = setOf("sekolah_4")), 0, place = "sekolah", at = Slot.SIANG),
        News("n_kiper", "Olahraga", "Seleksi ulang futsal: satu nama baru masuk tim kota", "Seorang pemain yang sempat gagal di seleksi pertama akhirnya lolos seleksi ulang. Katanya ia berlatih tiap sore bersama seorang teman yang jadi kipernya.", Cond(dayFrom = Days.TRIAL + 1, all = setOf("bima_lolos"), dayTo = 30), 7, place = "lapangan", at = Slot.SORE),
        News("n_cabang", "Ekonomi", "Universitas Pelabuhan menyambut mahasiswa pertukaran dari Kota Senja", "Rekomendasi dari Universitas Senja membuka jalan bagi beberapa mahasiswa baru untuk kuliah satu semester di sana.", Cond(dayFrom = Days.TRIAL, all = setOf("rekomendasi"), dayTo = 30), 8, place = "stasiun", at = Slot.PAGI),
        News("n_purnama", "Kota", "Malam ini bulan purnama", "Langit diperkirakan cerah. Festival Lentera siap menerbangkan ratusan lentera kertas.", Cond(dayFrom = World.LAST_DAY, dayTo = World.LAST_DAY + 1), 9, place = "bukit", at = Slot.MALAM, festival = true),
    ) + (KotaHidup.news + ChatTahun4.news + KotaLanjut.news).sortedBy { it.day }

    // -------------------------------------------------------------------- jobs

    val jobs = listOf(
        Job("rekap", "Rekap data penjualan koperasi", "Ruang TU", "Urutkan angka penjualan dari terkecil ke terbesar.", 75_000, 180, JobGame.SORT, 1,
            Cond(dayFrom = 3, slots = setOf(Slot.PAGI))),
        Job("arsip", "Arsip berkas mahasiswa", "Ruang TU", "Cocokkan pasangan dokumen yang sama.", 60_000, 150, JobGame.MATCH, 1,
            Cond(dayFrom = 3, slots = setOf(Slot.SIANG))),
        Job("laporan", "Laporan mingguan", "Ruang TU", "Susun angka laporan dengan teliti. Untuk Pak Harun.", 100_000, 180, JobGame.SORT, 2,
            Cond(dayFrom = 3, dayTo = Days.CINEMA, slots = setOf(Slot.PAGI, Slot.SIANG), none = setOf("laporan")), listOf(flag("laporan"))),
        Job("presentasi", "Presentasi bersama Dita", "Ruang TU", "Cocokkan data presentasi untuk rapat fakultas Pak Harun.", 80_000, 120, JobGame.MATCH, 2,
            Cond(dayFrom = Days.FORK, dayTo = Days.FORK, slots = setOf(Slot.SORE), all = setOf("bantu_dita"), none = setOf("presentasi")),
            listOf(flag("presentasi"), friend("dita", 1))),
        Job("lembur", "Shift tambahan input data", "Ruang TU", "Cocokkan kode berkas. Dibayar per shift.", 90_000, 120, JobGame.MATCH, 2,
            Cond(dayFrom = 3, slots = setOf(Slot.SORE))),
        // Around the city after Bab 1, once you are hired through Lowongan (see Lowongan.kt).
        Job("warung_tenda", "Jaga warung tenda", "Pasar Malam", "Catat dan cocokkan pesanan pembeli di warung tenda ibu Fikri.", 60_000, 150, JobGame.MATCH, 1,
            Cond(slots = setOf(Slot.MALAM), all = setOf(Life.DONE)), at = "pasar", shifts = setOf(6, 0, 1)),
        Job("bengkel", "Bantu di bengkel", "Bengkel dekat Lapangan Kota", "Urutkan baut dan onderdil dari yang terkecil.", 65_000, 150, JobGame.SORT, 1,
            Cond(slots = setOf(Slot.SORE), all = setOf(Life.DONE)), listOf(friend("damar", 1)), at = "lapangan", shifts = setOf(2, 4, 6)),
        Job("kurir", "Antar paket", "Kilat Senja, dekat Stasiun", "Susun urutan antar paket dari yang terdekat.", 55_000, 150, JobGame.SORT, 1,
            Cond(slots = setOf(Slot.SIANG), all = setOf(Life.DONE)), listOf(Effect.Need(Needs.ENERGI, -5)), at = "stasiun", shifts = setOf(3, 5, 0)),
        Job("barista", "Shift barista", "Kafe Lentera", "Cocokkan pesanan dengan cangkir yang benar.", 75_000, 180, JobGame.MATCH, 2,
            Cond(slots = setOf(Slot.SORE), all = setOf(Life.DONE)), at = "kafe", shifts = setOf(0, 1, 4)),
        // Year three: the TU office takes you back as an intern, two afternoons a week (ChatTahun3).
        Job("magang_tu", "Magang administrasi TU", "Ruang TU", "Cocokkan berkas skripsi mahasiswa tingkat akhir.", 70_000, 150, JobGame.MATCH, 2,
            Cond(dayFrom = 711, slots = setOf(Slot.SORE), all = setOf("magang_tu"), none = setOf("lulus")), listOf(friend("harun", 1)), at = "kantor", shifts = setOf(3, 5)),
        // After graduation (ChatTahun4): staff at the TU office, five mornings a week, for those who took Pak Harun's offer.
        Job("staf_tu", "Staf administrasi TU", "Ruang TU", "Kerja tetap: arsip, surat dan berkas fakultas. Senin sampai Jumat, tujuh jam.", 250_000, 420, JobGame.MATCH, 2,
            Cond(slots = setOf(Slot.PAGI), all = setOf("staf_tu")), listOf(friend("harun", 1)), at = "kantor", shifts = setOf(2, 3, 4, 5, 6)),
        // And for any graduate: Pak Seno's research project (Lowongan).
        Job("asisten_peneliti", "Asisten peneliti Pak Seno", "Kampus", "Urutkan data wawancara dari lapangan untuk proyek penelitian.", 150_000, 240, JobGame.SORT, 2,
            Cond(slots = setOf(Slot.SIANG), all = setOf(Life.DONE, "lulus")), listOf(friend("seno", 1)), at = "kantor", shifts = setOf(2, 4, 6)),
        Job("les_privat", "Les privat anak SD", "Dekat SD Tunas Senja", "Urutkan soal latihan dari yang termudah.", 80_000, 120, JobGame.SORT, 2,
            Cond(slots = setOf(Slot.SORE), all = setOf(Life.DONE)), at = "sekolah", shifts = setOf(2, 5)),
    )

    // ----------------------------------------------------------------- weather

    val weather = listOf(
        Weather(1, "cerah", 27, "Cerah, senja jingga"),
        Weather(2, "berawan", 26, "Cerah berawan"),
        Weather(3, "cerah", 28, "Cerah dan hangat"),
        Weather(4, "berawan", 27, "Berawan tipis"),
        Weather(5, "cerah", 28, "Cerah"),
        Weather(6, "cerah", 29, "Cerah, cocok ke pantai"),
        Weather(Days.RAIN, "hujan", 22, "Hujan seharian"),
        Weather(8, "berawan", 24, "Berawan, sisa hujan"),
        Weather(9, "cerah", 26, "Cerah berangin"),
        Weather(10, "berawan", 26, "Berawan"),
        Weather(11, "cerah", 27, "Cerah, malam berbintang"),
        Weather(12, "berawan", 25, "Cerah berawan"),
        Weather(13, "cerah", 26, "Cerah, bulan hampir bulat"),
        Weather(World.LAST_DAY, "cerah", 25, "Cerah, bulan purnama"),
    )

    /** Seasons after Bab 1, by day of the 280-day study year. */
    enum class Season(val label: String, val rain: Int, val cloud: Int) {
        // Chance in 100 of rain, and of clouds (the rest is clear).
        ANGIN_BARAT("Musim angin barat", 45, 35),
        PERALIHAN("Musim pancaroba", 18, 37),
        KEMARAU("Musim kemarau", 6, 26),
    }

    /** The west-wind season covers Bab 6 (days 71 to 91) and the same weeks each year after. */
    /** The season follows the calendar month (Tanggal): the west wind from November to March, the dry season June to September. */
    fun seasonOn(day: Int): Season = when (Tanggal.of(day).second) {
        11, 12, 1, 2, 3 -> Season.ANGIN_BARAT
        6, 7, 8, 9 -> Season.KEMARAU
        else -> Season.PERALIHAN
    }

    /** Days a story scene waits at Bukit Senja (closed in the rain): those stay dry. */
    private val dryDays: Set<Int> by lazy {
        (scenes + moreScenes).filter { it.cond.at == "bukit" }
            .flatMap { s -> maxOf(World.LAST_DAY + 1, s.cond.dayFrom)..minOf(s.cond.dayTo, s.cond.dayFrom + 6) }.toSet()
    }

    private val texts = mapOf(
        "hujan" to listOf("Hujan seharian", "Hujan deras sore hari", "Gerimis pagi sampai siang", "Hujan disertai angin", "Hujan ringan, jalanan basah"),
        "berawan" to listOf("Berawan", "Cerah berawan", "Mendung tipis", "Berawan, angin sejuk", "Langit kelabu, belum hujan"),
        "cerah" to listOf("Cerah", "Cerah dan hangat", "Cerah, senja jingga", "Cerah, malam berbintang", "Cerah berangin", "Cerah, cocok ke pantai"),
    )

    /**
     * Bab 1 has its own fourteen days. After that each day draws its weather from the
     * season (see [seasonOn]) by a fixed roll per day, so a save always sees the same sky.
     */
    /** The parts of a rainy day it actually rains, read from the day's words ("sore hari" is the afternoon and evening). */
    fun rainSlots(w: Weather): Set<Slot> = when {
        w.kind != "hujan" -> emptySet()
        w.text.startsWith("Hujan deras sore hari") -> setOf(Slot.SORE, Slot.MALAM)
        w.text.startsWith("Gerimis pagi sampai siang") -> setOf(Slot.PAGI, Slot.SIANG)
        else -> Slot.values().toSet()
    }

    /** Rain at this time on [day]. */
    fun rainingAt(day: Int, minutes: Int): Boolean = Slot.of(minutes) in rainSlots(weatherOn(day))

    fun weatherOn(day: Int): Weather {
        weather.firstOrNull { it.day == day }?.let { return it }
        val season = seasonOn(day)
        val roll = ((day.toLong() * 2654435761L + 97L) ushr 7).mod(100L).toInt()
        var kind = when {
            roll < season.rain -> "hujan"
            roll < season.rain + season.cloud -> "berawan"
            else -> "cerah"
        }
        if (kind == "hujan" && day in dryDays) kind = "berawan"
        val pool = texts.getValue(kind)
        val text = pool[((day.toLong() * 40503L) ushr 3).mod(pool.size.toLong()).toInt()]
        val temp = when (kind) { "hujan" -> 22 + day % 3; "berawan" -> 25 + day % 3; else -> 27 + day % 4 } -
            (if (season == Season.ANGIN_BARAT) 1 else 0)
        val label = if (season == Season.PERALIHAN) text else "$text · ${season.label}"
        return Weather(day, kind, temp, label)
    }

    // ------------------------------------------------------------------- music

    val tracks = listOf(
        Track("senja", "Langit Senja", "Tema utama", 7, 76),
        Track("pagi", "Pagi di Kota", "Ringan", 21, 96),
        Track("hujan", "Sudut Kafe", "Tenang", 33, 64, unlock = "kafe_dita"),
        Track("lentera", "Lentera", "Hangat", 45, 84, unlock = "bukit_1"),
        Track("taman", "Sore di Taman", "Ceria", 63, 104, unlock = "futsal_main"),
        Track("kantor", "Jam Kuliah", "Rapi", 71, 90, unlock = "laporan"),
        Track("peron", "Peron Sore", "Sendu", 57, 60, unlock = "stasiun_4"),
        Track("siang", "Siang Terik", "Cerah", 88, 100),
        Track("malam", "Malam Tenang", "Lembut", 52, 58),
    )

    // --------------------------------------------------------------------- web

    /**
     * Forum Warga: threads by townspeople, each shown from its day on (newest first), some of them
     * gentle hints about what is happening in town that day.
     */
    val forum = listOf(
        ForumPost(1, "Bu Ratna (RT 03)", "Festival Lentera tahun ini di Bukit Senja, malam purnama. Siapa yang mau bantu panitia?",
            listOf("Pak Darto" to "Saya bisa bantu angkat bambu, Bu.", "Nining" to "Katanya mulai jam 7 malam ya?")),
        ForumPost(2, "Yoga Futsal", "Ada yang lihat tim futsal kota latihan di Taman Kota? Ramai banget sore tadi.",
            listOf("Ardi" to "Iya, katanya sebentar lagi ada seleksi tim kota.")),
        ForumPost(3, "Mbak Lilis", "Warung Bu Sri sekarang buka dari jam 6 pagi. Nasi gorengnya masih juara.", emptyList()),
        ForumPost(Days.SCHOOL, "Pak Guru Hendra", "SD Tunas Senja mau dicat ulang. Kalau ada alumni yang mau mampir sebelum dicat, silakan siang ini.",
            listOf("Nining" to "Wah, kelas 6B masih ada nggak ya coretan di mejanya?")),
        ForumPost(Days.CINEMA, "Kiki Sinema", "Bioskop Lentera putar film lama malam ini. Tiketnya murah, cocok buat pulang kuliah.", emptyList()),
        ForumPost(Days.BEACH, "Pak Darto", "Pantai Senja cerah sore ini, jagung bakar sudah buka dari jam 4.", emptyList()),
        ForumPost(Days.RAIN, "Bu Ratna (RT 03)", "Hujan dari pagi. Jalan ke Bukit Senja licin, jangan naik dulu ya.",
            listOf("Mbak Lilis" to "Kafe Lentera tetap buka kok, hangat di dalam.")),
        ForumPost(Days.TRIAL, "Yoga Futsal", "Seleksi ulang tim futsal kota jam 4 sore di Lapangan Kota. Ayo dukung!",
            listOf("Ardi" to "Semoga yang gagal kemarin bisa lolos kali ini.")),
        ForumPost(Days.FAREWELL, "Mbak Lilis", "Kafe Lentera ramai malam ini, ada yang bikin acara perpisahan katanya.", emptyList()),
        ForumPost(Days.TICKET, "Nining", "Ada yang lihat lentera kertas dijual? Toko Bunga katanya sudah stok.",
            listOf("Bu Ratna (RT 03)" to "Bikin sendiri juga bisa, kertasnya ada di minimarket.")),
        ForumPost(World.LAST_DAY, "Bu Ratna (RT 03)", "Malam ini purnama! Festival Lentera mulai jam 7 di Bukit Senja. Sampai jumpa di sana.",
            listOf("Pak Darto" to "Jangan lupa bawa jaket, angin bukit dingin.")),
    ) + (KotaHidup.forum + ChatTahun4.forum + KotaLanjut.forum).sortedBy { it.day }

    val pages = listOf(
        WebPage("beranda.sj", "Beranda", "Selamat datang di Jelajah.\n\n[Berita Kota](berita.sj)\n[Toko Buku Kenanga](kenanga.sj)\n[Info Pertukaran Mahasiswa](lowongan.sj)\n[Forum Warga](forum.sj)"),
        WebPage("berita.sj", "Berita Kota", "Semua berita terbaru ada di aplikasi Berita.\n\n[Kembali ke beranda](beranda.sj)"),
        WebPage("kenanga.sj", "Toko Buku Kenanga", "Pembatas buku kayu ukir tangan. Rp 35.000.\n\n[[beli:pembatas:35000:Pembatas buku kayu]]\n\n[Kembali ke beranda](beranda.sj)", Cond(dayFrom = 2)),
        // Only while the exchange is still news (Bab 1); afterwards the jobs site takes its place on Beranda.
        WebPage("lowongan.sj", "Info Pertukaran Mahasiswa", "Universitas Pelabuhan membuka program pertukaran mahasiswa baru untuk satu semester. Pendaftaran lewat surel.\n\n[Kembali ke beranda](beranda.sj)", Cond(dayFrom = 3, dayTo = World.LAST_DAY)),
        WebPage("kerja.sj", "Lowongan Kerja Kota Senja", "", Cond(dayFrom = World.LAST_DAY + 1)),
        WebPage("kereta.sj", "Kereta Stasiun Senja", "Jadwal dari Stasiun Senja, kecil tapi tepat waktu.\n\nKe Kota Pelabuhan: pagi, siang dan sore. Ada keberangkatan tambahan setiap sore.\nKe Tanjung Lentera: pagi dan sore, lewat pesisir.\n\nTiket dijual di loket stasiun, buka pukul 05.30 sampai 21.00. Menjelang Lebaran tiket mudik cepat habis, jadi pesan di loket sejak dua minggu sebelumnya.\n\n[Kembali ke beranda](beranda.sj)"),
        WebPage("forum.sj", "Forum Warga", "Papan kabar warga Kota Senja.\n\n[Kembali ke beranda](beranda.sj)"),
    )

    // ---------------------------------------------------------------- calendar

    /** Places with a roof: rain does not wear the mood down there (only on the way, and in parks, beach and hill). */
    val ROOFED = setOf("rumah", "kantor", "kafe", "warung", "minimarket", "toko_bunga", "mall", "rumah_sakit", "gym", "bioskop", "masjid", "gereja", "stasiun")

    val calendar = ChatBab2.calendar + ChatBab3.calendar + ChatBab4.calendar + ChatBab5.calendar + ChatBab6.calendar + ChatBab7.calendar + ChatSem2a.calendar + ChatSem2b.calendar + ChatSem3.calendar + ChatSem4.calendar + KotaHidup.calendar + AiraJauh.calendar + Susulan.calendar + ChatTahun3.calendar + ChatTahun4.calendar + BelajarBareng.calendar + listOf(
        CalEvent(1, "19.00", "Ketemu Aira di Bukit Senja", open = "map:bukit"),
        CalEvent(2, "16.00", "Futsal di Taman Kota", Cond(all = setOf("futsal_ya")), open = "map:taman"),
        CalEvent(Days.TICKET, "16.00", "Temani Aira beli tiket di Stasiun", Cond(all = setOf("temani")), open = "map:stasiun"),
        CalEvent(2, "19.30", "Pasar malam bersama Aira", Cond(all = setOf("janji_pasar")), open = "map:pasar"),
        CalEvent(Days.FORK, "16.00", "Susun presentasi bersama Dita (Kerja)", Cond(all = setOf("bantu_dita")), open = "work"),
        CalEvent(Days.FORK, "16.00", "Latihan futsal bersama Bima di Taman Kota", Cond(all = setOf("latihan_ya"), none = setOf("batal_futsal")), open = "map:taman"),
        CalEvent(Days.AFTER_RAIN, "20.00", "Telepon Bima, dia butuh teman bicara", Cond(all = setOf("bima_minta_telepon")), open = "phone"),
        CalEvent(Days.LIST, "20.30", "Telepon Aira, dia mau membacakan daftarnya", Cond(all = setOf("aira_minta_telepon")), open = "phone"),
        CalEvent(Days.TICKET, "16.00", "Bima latihan di Taman Kota", Cond(minVar = "bima" to 2), open = "map:taman"),
        CalEvent(Days.CINEMA, "23.59", "Batas laporan mingguan Pak Harun", open = "work", waitable = false),
        CalEvent(Days.GYM, "18.00", "Ke Gym Raga bersama Bima", Cond(all = setOf("ajak_gym")), open = "map:gym"),
        CalEvent(Days.SCHOOL, "13.00", "Ke SD Tunas Senja bersama Aira", Cond(all = setOf("janji_sekolah")), open = "map:sekolah"),
        CalEvent(Days.CINEMA, "19.00", "Nonton bersama Dita di Bioskop Lentera", Cond(all = setOf("nonton_dita")), open = "map:bioskop"),
        CalEvent(Days.BEACH, "17.00", "Ke Pantai Senja bersama Aira", Cond(all = setOf("janji_pantai")), open = "map:pantai"),
        CalEvent(Days.TRIAL, "16.00", "Temani Bima latihan seleksi di Lapangan Kota", Cond(all = setOf("hibur_bima")), open = "map:lapangan"),
        CalEvent(Days.FAREWELL, "19.00", "Pamitan Aira di Kafe Lentera", Cond(all = setOf("undangan_pamit")), open = "map:kafe"),
        CalEvent(Days.TICKET, "13.00", "Bikin lentera bersama Dita di Taman Kota", Cond(all = setOf("janji_lentera")), open = "map:taman"),
        CalEvent(Days.EVE, "08.00", "Sarapan bersama Aira di Warung Bu Sri", Cond(all = setOf("janji_sarapan")), open = "map:warung"),
        CalEvent(World.LAST_DAY, "19.00", "Festival Lentera di Bukit Senja (bulan purnama)", open = "map:bukit"),
    )

    // ----------------------------------------------------------------- endings

    val endings = listOf(
        Ending("susul", "Menyusul", "Kamu memutuskan menyusul ke Kota Pelabuhan. Di bawah bulan purnama, Aira menangis sambil tertawa.", 9, "Bagaimana kalau kamu ikut pindah ke Kota Pelabuhan?"),
        Ending("janji", "Janji di Bawah Bulan", "Kalian menerbangkan lentera bersama dan berjanji bertemu lagi di bulan purnama berikutnya.", 6, "Dekati Aira sepanjang minggu, walau kamu tetap tinggal."),
        Ending("pisah", "Perpisahan", "Kalian melihat lentera dalam diam. Esok paginya, Aira berangkat dari stasiun kecil.", 8, "Apa yang terjadi kalau kamu menjaga jarak?"),
        Ending("terlambat", "Terlambat", "Kamu tidak datang ke festival. Pagi itu hanya ada satu pesan dari Aira: \"Aku berangkat ya.\"", 7, "Bagaimana kalau kamu tidak datang ke festival?"),
    )

    /** How someone answers a photo of [ph], and what the first such photo does. */
    /**
     * Places each person has something to say about in a photo. A photo of anywhere else gets no
     * Foto button: there is nothing for them to answer. Ibu likes any photo of where you are.
     */
    val photoTopics: Map<String, Set<String>> = mapOf(
        "aira" to setOf("bukit", "stasiun", "taman", "kafe", "pasar", "kantor", "sekolah", "pantai", "rumah"),
        "bima" to setOf("taman", "lapangan", "gym"),
        "dita" to setOf("kafe", "bioskop", "kantor"),
        // Anak Tunas Senja: the lanterns Sekar asked for on day 14, and the places they grew up around.
        "grup_sd" to setOf("bukit", "sekolah", "taman"),
        "sekar" to setOf("bukit", "sekolah"),
    )

    /** Whether [who] would answer a photo of [place] with something of their own. */
    fun photoTopic(who: String, place: String): Boolean = if (who == "ibu") true else place in photoTopics[who].orEmpty()

    fun photoReply(who: String, ph: Photo, w: World): Pair<List<String>, List<Effect>> {
        val night = Slot.of(ph.minutes) == Slot.MALAM
        val festival = ph.location == "bukit" && night && ph.day == World.LAST_DAY
        return when (who) {
            "aira" -> when (ph.location) {
                "bukit" -> (if (festival) listOf("Lenteranya cantik banget", "Aku simpan foto ini ya") else listOf("Bukit kita!", "Aku bakal kangen bangku itu")) to listOf(love(1))
                "stasiun" -> listOf("Stasiun...", "Jangan bikin aku sedih dong, hehe") to emptyList()
                "taman" -> listOf("Taman kota! Dulu kita sering main ayunan di situ") to listOf(love(1))
                "kafe" -> listOf("Kafe Lentera! Kopi susunya juara") to emptyList()
                "pasar" -> listOf("Pasar malam! Seru banget kemarin") to listOf(love(1))
                "kantor" -> listOf("Semangat kuliahnya!") to emptyList()
                "sekolah" -> listOf("SD kita!", "Ayunannya masih ada ya") to listOf(love(1))
                "pantai" -> listOf("Pantai Senja...", "Nanti aku kirim foto pantai Kota Pelabuhan, biar kamu bandingin") to listOf(love(1))
                "rumah" -> listOf("Kamarmu kelihatan rapi, tumben, hehe") to emptyList()
                else -> listOf("Wah, kamu lagi jalan-jalan ya?") to emptyList()
            }
            "bima" -> when (ph.location) {
                "taman", "lapangan" -> listOf("Lapangan kita!", "Sore ini main lagi?") to listOf(friend("bima", 1))
                "gym" -> listOf("Wah, rajin! Aku nyusul") to listOf(friend("bima", 1))
                else -> listOf("Mantap fotonya, bro") to emptyList()
            }
            "dita" -> when (ph.location) {
                "kafe" -> listOf("Itu meja favoritku!") to listOf(friend("dita", 1))
                "bioskop" -> listOf("Filmnya masih diputar? Bagus kan") to emptyList()
                "kantor" -> listOf("Di kampus jam segini? Kamu ambil shift tambahan ya") to emptyList()
                else -> listOf("Bagus! Kamu ada bakat motret") to emptyList()
            }
            "grup_sd" -> when (ph.location) {
                "bukit" -> (if (festival) listOf("@sekar:Lenteranya!! Makasih, kamu ingat", "@sekar:Aku jadikan wallpaper", "@bima:Fotoku sembilan puluhnya burem, punyamu yang paling bagus") else listOf("@sekar:Bukit Senja! Kangen", "@bima:Kapan kita kumpul lagi di sana")) to listOf(friend("sekar", 1))
                "sekolah" -> listOf("@sekar:SD kita! Pohon ketapangnya masih ada", "@bima:Dulu aku jatuh dari situ, ingat?") to listOf(friend("sekar", 1))
                "taman" -> listOf("@bima:Taman kota, lapangan kita", "@sekar:Dulu kita main petak umpet di sana") to emptyList()
                else -> listOf("@sekar:Bagus!") to emptyList()
            }
            "sekar" -> when (ph.location) {
                "bukit" -> (if (festival) listOf("Lentera paling tinggi! Makasih, kamu menepati janji", "Aku simpan ya") else listOf("Bukit Senja, kangen")) to listOf(friend("sekar", 1))
                else -> listOf("SD kita! Kangen jajan cilok di depan gerbang") to listOf(friend("sekar", 1))
            }
            "harun" -> listOf("Terima kasih. Tolong tetap fokus pada kuliah dan pekerjaan.") to emptyList()
            "ibu" -> listOf("Fotonya bagus, Nak.", "Jaga kesehatan ya.") to listOf(friend("ibu", 1))
            else -> listOf("Bagus!") to emptyList()
        }
    }

    /** What a choice opens up, told to the player right after they make it. */
    private val flagNotes = mapOf(
        "tekad" to "Rencana baru di Memo. Info pertukaran bisa datang lebih cepat",
        "nikmati" to "Aira mengajakmu ke Pasar Malam besok malam",
        "gantungan_bulan" to "Kamu mendapat gantungan kunci bulan untuk Aira",
        "batal_futsal" to "Dita terbantu, tapi Bima kecewa",
        "pilih_futsal" to "Kamu memilih latihan bersama Bima sore ini",
        "janji_pasar" to "Pasar malam bersama Aira jam 19.30 tercatat di Kalender",
        "latihan_ya" to "Latihan futsal jam 16.00 tercatat di Kalender",
        "futsal_ya" to "Futsal jam 16.00 di Taman Kota tercatat di Kalender",
        "minat_cabang" to "Pak Harun akan mengirim surat rekomendasi lewat Surel",
        "bantu_dita" to "Tugas Presentasi muncul di Kerja",
        "niat_lamar" to "Info pertukaran Universitas Pelabuhan ada di Surel",
        "dukungan_bima" to "Bima menawarkan tempat tinggal di Kota Pelabuhan",
        "temani" to "Janji ke Stasiun besok sore tercatat di Kalender",
        "janji_festival" to "Aira memegang janjimu untuk festival",
        "lamaran" to "Lamaranmu terkirim. Jalan ke Kota Pelabuhan terbuka",
        "rekomendasi" to "Pak Harun merekomendasikanmu untuk pertukaran mahasiswa",
        "final_susul" to "Kamu memilih menyusul Aira",
        "final_janji" to "Kamu memilih janji di bawah bulan",
        "suka_laut" to "Dita mengingat kamu suka laut",
        "suka_hutan" to "Dita mengingat kamu suka hutan",
        "ajak_gym" to "Janji ke Gym Raga sore ini tercatat di Kalender",
        "janji_sekolah" to "Janji ke SD bersama Aira besok siang tercatat di Kalender",
        "nonton_dita" to "Janji nonton bersama Dita besok malam tercatat di Kalender",
        "janji_pantai" to "Janji ke Pantai Senja besok sore tercatat di Kalender",
        "hibur_bima" to "Bima menunggumu di Lapangan Kota, {tgl:10} sore",
        "undangan_pamit" to "Pamitan Aira besok malam di Kafe Lentera tercatat di Kalender",
        "tanya_cabang" to "Cara mendapat rekomendasi tercatat di Memo",
        "kotak_kenangan" to "Kamu menyimpan kelereng dari kotak kenangan",
        "jujur_pantai" to "Aira mendengar isi hatimu",
        "janji_lentera" to "Janji bikin lentera bersama Dita siang ini tercatat di Kalender",
        "lentera_jumpa" to "Lentera buatanmu akan menyala di festival",
        "lentera_kota" to "Lentera buatanmu akan menyala di festival",
        "janji_sarapan" to "Janji sarapan bersama Aira pagi ini tercatat di Kalender",
        "janji_warung" to "Aira memegang janji sarapan kalian berikutnya",
    )

    fun flagNote(name: String): String? = flagNotes[name]

    /** One short line on what [effects] change, or null if nothing worth telling. */
    fun consequence(effects: List<Effect>): String? {
        // As the player reads it: a perempuan player's lead is Arya, never Aira (Persona).
        effects.filterIsInstance<Effect.Flag>().firstNotNullOfOrNull { flagNotes[it.name] }?.let { return Persona.text(it) }
        val v = effects.filterIsInstance<Effect.Var>().firstOrNull { it.add != 0 } ?: return null
        val name = contact(v.name)?.name ?: return null
        return Persona.text(if (v.add > 0) "$name akan mengingat ini" else "$name kecewa")
    }

    /** The contact a narration line names first, as their name stands in scenes ("Ayah", "Pak Seno"), or null. */
    fun namedIn(text: String): String? = nameWords.mapNotNull { (name, re) -> re.find(text)?.let { it.range.first to name } }.minByOrNull { it.first }?.second
    // "Ibu kos" is the landlady, not Ibu.
    private val nameWords by lazy {
        contacts.filter { it.name.isNotEmpty() && !it.id.startsWith("grup_") }
            .map { c -> c.name to Regex("(?<![\\p{L}])" + Regex.escape(c.name) + "(?![\\p{L}])(?! kos)") }
    }

    /** Another painting of [artId] for a scene's backdrop: Ayah wears his new batik in the graduation hall. */
    fun outfit(backdrop: String, artId: String): String? = if (backdrop == "aula_wisuda" && artId == "ayah") "ayah_batik" else null

    /**
     * The memory picture (Galeri > Kenangan) a scene of years two to four leaves, by scene id. Year one's
     * pictures are Effect.Cg in the scenes themselves.
     */
    fun laterMemory(sceneId: String): Int? = when {
        sceneId == "bukit_dua_tahun" -> 14
        sceneId == "mudik_lebaran_t2" -> 15
        sceneId.startsWith("kkn_") -> 16
        sceneId == "bukit_tiga_tahun" -> 17
        sceneId in setOf("sidang_1", "sidang_2", "sidang_ulang") -> 18
        sceneId == "wisuda" || Regex("wisuda_\\d+").matches(sceneId) -> 19
        sceneId.startsWith("bukit_empat_tahun") -> 20
        sceneId == "wisuda_aira" -> 21
        else -> null
    }

    /**
     * The backdrop of a scene: its place on the map, or a room of its own where the place's picture would
     * contradict the story (the campus courtyard at dusk for a morning ceremony in the hall).
     */
    fun backdrop(sceneId: String, place: String): String = when {
        sceneId == "wisuda" || Regex("wisuda_\\d+").matches(sceneId) -> "aula_wisuda"
        sceneId.startsWith("yudisium_") -> "aula"
        sceneId.startsWith("seminar_proposal") || sceneId.startsWith("sidang_") -> "ruang_sidang"
        else -> place
    }

    /** Ways to follow Aira to Kota Pelabuhan that the week opened up. */
    fun canFollow(w: World): Boolean = w.has("lamaran") || w.has("rekomendasi") || w.has("dukungan_bima")

    /**
     * The festival on the last night. Earlier choices come back here (the keychain,
     * the bookmark, the address, the platform ticket), and the last choice decides
     * between the endings that the week left open.
     */
    fun festivalScene(w: World): Scene {
        val lines = mutableListOf<Line>(
            Say("", "Ratusan lentera kertas menyala di Bukit Senja. Bulan purnama bulat sempurna di atas kota."),
            Say("Aira", "Kamu datang, {nama}.", Mood.SENYUM),
        )
        if (w.has("gantungan_bulan")) lines += Say("", "Gantungan kunci bulan dari pasar malam bergoyang di tas Aira.")
        if (w.has("beli_pembatas")) lines += listOf(
            Say("", "Kamu memberikan pembatas buku kayu. Aira memandanginya lama sekali."),
            Say("Aira", "Aku pakai di buku pertama yang aku baca di sana. Janji."))
        if (w.has("tiket_peron")) lines += Say("Aira", "Besok jam 7 pagi, ya. Tiket peronnya jangan hilang.")
        if (w.has("kotak_kenangan")) lines += Say("Aira", "Foto kelas dari kotak kenangan itu aku selipkan di dompet. Kelerengnya masih kamu simpan?")
        if (w.has("jujur_pantai")) lines += listOf(
            Say("Aira", "Waktu di pantai, aku menulis sesuatu di pasir. Kamu mau tahu apa?"),
            Say("Aira", "\"Semoga dia ikut.\" Itu tulisanku. Bodoh ya.", Mood.SEDIH))
        if (w.has("pesan_buku")) lines += Say("Aira", "Kalimatmu sudah aku salin di halaman pertama buku kenanganku.", Mood.SENYUM)
        if (w.has("pamit_11")) lines += Say("", "Bima dan Dita melambai dari kejauhan, lalu sengaja menjauh supaya kalian berdua saja.")
        if (w.has("lentera_12")) lines += when {
            w.has("lentera_jumpa") -> listOf(
                Say("", "Kamu menyalakan lentera buatanmu sendiri. Aira membaca tulisannya pelan: \"Sampai jumpa lagi, Aira.\""),
                Say("Aira", "Kamu bikin sendiri? Miring, tapi aku suka.", Mood.SENYUM))
            w.has("lentera_kota") -> listOf(Say("", "Kamu menyalakan lentera buatanmu sendiri. Tulisan \"Terima kasih, kota kecil\" bergoyang tertiup angin."))
            else -> listOf(Say("", "Kamu menyalakan lentera buatanmu sendiri dan menulis satu kalimat di kertasnya, yang hanya kamu yang tahu."))
        }
        if (w.has("janji_warung")) lines += Say("Aira", "Ingat ya, sarapan di Bu Sri tiap aku pulang. Bu Sri sudah jadi saksi.", Mood.SENYUM)
        else if (w.has("sarapan_13")) lines += Say("Aira", "Nasi goreng Bu Sri tadi pagi masih terasa. Makasih sudah menemani.")
        lines += Romance.festivalLines(w)   // a sweetheart's hand, a ring, or kind words for your partner
        val close = closeness(w)
        val ending = mutableListOf<Option>()
        if (close >= CLOSE_PROMISE) {
            if (canFollow(w) && Romance.festivalFollowOk(w) && close >= CLOSE_FOLLOW) {
                val how = when {
                    w.has("rekomendasi") -> "Pak Harun merekomendasikanku ikut pertukaran mahasiswa ke kampusmu."
                    w.has("lamaran") -> "Aku sudah mendaftar pertukaran ke Universitas Pelabuhan."
                    else -> "Bima punya sepupu di sana. Aku bisa menumpang dulu sambil mengurus pindah kuliah."
                }
                ending += Option("\"Aku akan menyusulmu ke Kota Pelabuhan.\"", listOf(flag("final_susul")), listOf(
                    Say("Aira", "Hah? Kamu serius? Gimana caranya?", Mood.KAGET),
                    Say("", "Kamu menjelaskan pelan-pelan. " + how),
                    Say("", "Aira menutup mulutnya, matanya berkaca-kaca."),
                    Say("Aira", if (w.has("alamat_aira")) "Kamu sudah tahu alamatku. Jadi ini bukan perpisahan, cuma sampai jumpa sebentar." else "Kalau begitu ini bukan perpisahan. Ini cuma... sampai jumpa sebentar.", Mood.SENYUM)))
            } else if (canFollow(w) && Romance.festivalFollowOk(w)) {
                // Close, but not yet close enough for her to let you uproot your life: she answers
                // with a promise instead, which is the ending this leads to.
                ending += Option("\"Aku akan menyusulmu ke Kota Pelabuhan.\"", listOf(flag("final_janji"), flag("tawar_susul")), listOf(
                    Say("Aira", "Kamu serius?", Mood.KAGET),
                    Say("", "Aira tersenyum, tapi matanya ragu."),
                    Say("Aira", "Aku senang mendengarnya. Tapi aku belum bisa minta kamu pindah sejauh itu demi aku."),
                    Say("Aira", "Kita mulai dari janji dulu, ya? Bulan purnama berikutnya, kita lihat lagi. Di mana pun kita berada.", Mood.SENYUM)))
            }
            ending += Option("\"Purnama berikutnya, kita lihat bulan lagi.\"", listOf(flag("final_janji")), listOf(
                Say("Aira", "Ayo terbangkan lentera kita bareng."),
                Say("Aira", "Bulan purnama berikutnya, kita lihat lagi ya. Di mana pun kita berada.", Mood.SENYUM)))
        } else {
            ending += Option("\"Terima kasih untuk dua minggu ini.\"", listOf(flag("final_pisah")), listOf(
                Say("", "Kalian berdiri berdampingan tanpa banyak kata."),
                Say("Aira", "Terima kasih untuk semuanya, {nama}. Jaga dirimu ya.")))
            ending += Option("\"Jangan pergi.\"", listOf(flag("final_tahan")), listOf(
                Say("Aira", "...Maaf. Aku sudah memutuskan.", Mood.SEDIH),
                Say("", "Lentera kalian terbang terpisah, ke arah yang berbeda.")))
        }
        lines += Say("Aira", if (close >= CLOSE_PROMISE) "Sebelum lenteranya terbang... ada yang mau kamu bilang?" else "Lenteranya sudah mau diterbangkan.")
        lines += Line.Choose(ending)
        return Scene("festival", "Festival Lentera", Cond.ALWAYS, lines, listOf(Effect.Cg(10)))
    }

    /** Short epilogue lines for the friends, shown under the ending. */
    fun epilogue(w: World): List<String> {
        val out = ArrayList<String>()
        if (w.v("bima") >= 3) out += "Bima: \"Kabari aku kalau sampai. Sepupuku sudah siapkan kamar.\""
        else if (w.v("bima") >= 1) out += "Bima masih latihan setiap sore di taman, dan kadang mengirim video golnya."
        if (w.v("dita") >= 2) out += "Dita: \"Presentasi berikutnya kita kerjakan bareng lagi ya, di mana pun kampusnya.\""
        if (w.has("bima_lolos")) out += "Bima main di pertandingan pertamanya bersama tim kota, dan memasang fotomu di grup tim sebagai \"kiper latihan terbaik\"."
        if (w.has("laporan")) out += "Pak Harun menyimpan laporanmu sebagai contoh untuk mahasiswa kerja paruh waktu yang baru."
        if (w.v("ibu") >= 1) out += "Ibu memasak opor kesukaanmu akhir pekan itu."
        if (w.has("tiket_peron") && w.ending != "terlambat") out += "Pagi itu kamu mengantar Aira di peron, tepat jam 7."
        if (w.has("gantungan_bulan")) out += "Aira mengirim foto tasnya di kereta. Gantungan bulan itu ikut pergi."
        if (w.has("kotak_kenangan")) out += "Kelereng dari kotak kenangan kini ada di meja belajarmu."
        if (w.has("alamat_aira") && w.ending == "susul") out += "Alamat di Memo itu kamu simpan baik-baik. Semester depan kamu akan ke sana."
        if (w.ending == "susul" && w.has("suka_laut")) out += "Kalian sudah berjanji: akhir pekan pertama di Kota Pelabuhan nanti, duduk di dermaga mendengar ombak."
        if (w.ending == "susul" && w.has("suka_hutan")) out += "Kalian sudah berjanji: akhir pekan pertama di Kota Pelabuhan nanti, mendaki hutan pinus di atas kota."
        if (w.has("lentera_12") && w.ending != "terlambat") out += "Kata Dita, lentera buatan kalian terbang paling tinggi malam itu. Mitos sanggar itu ternyata benar."
        if (w.has("janji_warung")) out += when (w.ending) {
            "susul" -> "Di Kota Pelabuhan, kalian mencari warung yang nasi gorengnya seenak buatan Bu Sri. Belum ketemu juga."
            "janji" -> "Setiap Aira pulang, kalian sarapan di Warung Bu Sri. Bu Sri selalu ingat: kecapnya yang banyak."
            else -> "Kadang kamu sarapan sendiri di Warung Bu Sri. Bu Sri selalu menanyakan kabar Aira."
        }
        out += Romance.epilogue(w)   // where the two of you stand as life goes on
        return out
    }

    /** The music for a scene at [place]: each place has its own piece, rain has its own. */
    /** Added to a track id: the same music with rain under it. */
    const val RAIN_LAYER = "+rintik"

    /** The phone's own music for the time of day (on the home screen and in its apps). */
    fun homeTrack(slot: Slot, rain: Boolean): String = when {
        rain -> "hujan$RAIN_LAYER"
        slot == Slot.PAGI -> "pagi"
        slot == Slot.SIANG -> "siang"
        slot == Slot.SORE -> "senja"
        else -> "malam"
    }

    /**
     * A scene's music: by place and hour, and a quiet song when the scene itself is sad (two or more sad
     * faces, as at the hospital), whatever the place.
     */
    fun sceneTrack(place: String, slot: Slot, rain: Boolean, lines: List<Line> = emptyList()): String {
        val sad = lines.count { it is Line.Say && Mood.of(it) == Mood.SEDIH }
        return when {
            rain -> "hujan$RAIN_LAYER"
            sad >= 2 || place == "rumah_sakit" -> if (slot == Slot.MALAM) "malam" else "peron"
            place == "bukit" -> if (slot == Slot.MALAM) "lentera" else "senja"
            place == "taman" -> "taman"
            place == "kantor" -> "kantor"
            place == "stasiun" -> "peron"
            // Kafe Lentera's own song, "Sudut Kafe" (it used to be called Hari Hujan).
            place == "kafe" -> "hujan"
            place == "lapangan" || place == "gym" -> if (slot == Slot.SORE) "taman" else homeTrack(slot, false)
            place == "pantai" || place == "sekolah" -> "senja"
            else -> homeTrack(slot, false)
        }
    }

    /** How close to Aira the last night needs: a promise needs [CLOSE_PROMISE], following her [CLOSE_FOLLOW]. */
    const val CLOSE_PROMISE = 5
    const val CLOSE_FOLLOW = 8

    /** Aira's feelings, counting a gift and the ice cream treat. */
    fun closeness(w: World): Int = w.v("aira") + (if (w.has("beli_pembatas")) 1 else 0) + (if (w.has("traktir")) 1 else 0)

    fun pickEnding(w: World): Ending = when {
        w.has("final_susul") && canFollow(w) && closeness(w) >= CLOSE_FOLLOW -> endings[0]
        w.has("final_susul") || w.has("final_janji") -> endings[1]
        else -> endings[2]
    }
}
