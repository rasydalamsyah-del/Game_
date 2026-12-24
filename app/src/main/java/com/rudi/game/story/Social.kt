package com.rudi.game.story

/**
 * Jendela: the town's photo and status app on the in-game phone (an original app
 * of this game). The people you have the number of post what their day looks like,
 * each post at its own day and hour, so the feed fills only as game time passes.
 *
 * The player can like a post once and leave one comment on it, picked from a few
 * short options like a chat reply; the author answers a little later. A warm
 * comment brings you a little closer to them ([COMMENT_CAP] times per person in
 * the whole story, so the app never decides an ending). The player can also post
 * one of their own photos; friends like and comment on it after a while, sooner and
 * more of them the closer they are.
 *
 * The app opens on day 2 when Aira asks you to follow her ([beats]). Saved in
 * World.socialLiked / socialComments / myPosts; notices use World.announced.
 */
object Social {
    const val APP = "jendela"
    const val NAME = "Jendela"
    /** Closeness a person can give through comments over the whole story. */
    const val COMMENT_CAP = 2
    /** Own posts per day, so the feed can't be flooded. */
    const val MAX_POSTS_PER_DAY = 3

    /** A comment the player can leave: what the author answers, and whether it lands well. */
    data class Option(val text: String, val answer: String, val fits: Boolean = true, val until: Int = -1)

    /**
     * What is left to say once a comment's moment has passed ([Option.until], minutes after the post):
     * friendly, but late, so it brings nobody closer.
     */
    val LATE = Option("Baru lihat, seru!", "Hehe, makasih sudah mampir", fits = false)

    /**
     * A post by [author] at [day] [time], showing [place] at that hour (drawn by the phone's
     * PlaceView) or the memory picture [cg]. It appears once its time has passed, when the
     * flags or done events in [all] hold and none in [none] do. [chatter] are comments by
     * other people, shown when the commenter is in your contacts.
     */
    data class Post(
        val id: String, val author: String, val day: Int, val time: String,
        val place: String, val caption: String, val likes: Int,
        val options: List<Option>,
        val chatter: List<Pair<String, String>> = emptyList(),
        val all: Set<String> = emptySet(), val none: Set<String> = emptySet(),
        val cg: Int = -1,
    ) {
        val minutes: Int = time.split(".").let { it[0].toInt() * 60 + it[1].toInt() }
        val slot: Slot get() = Slot.of(minutes)
        val stamp: Int = stamp(day, minutes)
    }

    /** How someone reacted to your post: a like at [likeAt], a comment at [commentAt] (-1: none). */
    data class React(val who: String, val likeAt: Int, val commentAt: Int, val comment: String)

    /** One of your own posts: a Gallery photo of [place] taken at [shotMinutes], posted on [day] at [minutes]. */
    data class MyPost(val id: Int, val photo: Int, val place: String, val shotDay: Int, val shotMinutes: Int,
                      val day: Int, val minutes: Int, val caption: String, val reacts: List<React>) {
        val stamp: Int get() = stamp(day, minutes)
    }

    /** A line of the feed, newest first. */
    sealed class Item(val stamp: Int) {
        class Theirs(val post: Post) : Item(post.stamp)
        class Mine(val post: MyPost) : Item(post.stamp)
    }

    fun stamp(day: Int, minutes: Int) = day * 24 * 60 + minutes
    fun now(w: World) = stamp(w.day, w.minutes)

    // ------------------------------------------------------------- the opening

    /** Aira asks you to follow her: the app opens (listed among Unlocks.beats). */
    val beats: List<Beat> = emptyList()   // Aira's invitation is now part of her day-2 evening chat (ChatWeek1.aira_d2d)

    // ------------------------------------------------------------------- posts

    private fun o(text: String, answer: String, fits: Boolean = true, until: Int = -1) = Option(text, answer, fits, until)

    val posts: List<Post> = listOf(
        // Day 1: the evening the story starts.
        Post("ibu_d1", "ibu", 1, "12.30", "rumah", "Masak sayur asem kesukaan anak-anak. Yang jauh di kota, jangan lupa makan ya", 14, listOf(
            o("Kangen masakan Ibu!", "Pulang kapan-kapan, Nak. Ibu masakin lagi"),
            o("Kelihatannya enak banget, Bu", "Resepnya masih sama kayak dulu"),
            o("Nanti aja Bu, lagi sibuk", "Sesibuk apa pun, makan tetap nomor satu", fits = false))),
        Post("bima_d1", "bima", 1, "17.20", "taman", "Lapangan taman sore ini. Besok main lagi, kurang satu kiper. Kode keras buat seseorang", 23, listOf(
            o("Kodenya kebaca, bro", "Nah gitu! Jam 4 jangan telat"),
            o("Semangat cari kipernya", "Kipernya ya kamu, hahaha"),
            o("Futsal mulu, kuliah kapan?", "Kuliah jalan, futsal jalan. Hidup harus seimbang", fits = false))),
        Post("aira_d1", "aira", 1, "18.00", "bukit", "Tempat biasa. Langitnya lagi baik hati sore ini", 31, listOf(
            o("Bukit kita masih yang paling indah", "Iya. Aku bakal kangen tempat ini"),
            o("Tunggu, aku hampir sampai", "Cepat, bulannya keburu naik!", until = 60),
            o("Biasa aja sih", "Ih. Lihat langsung dulu baru komentar", fits = false)),
            chatter = listOf("bima" to "Bukit lagi? Salam buat bangku legendarisnya"), cg = 0),
        Post("dita_d1", "dita", 1, "20.15", "kafe", "Ngerjain laporan praktikum di Kafe Lentera. Kopi ketiga hari ini, jangan dihitung", 18, listOf(
            o("Halo, Kak! Jangan kebanyakan kopi", "Hehe, siap. Besok kita ngobrol di kampus ya"),
            o("Kafe Lentera memang enak buat nugas", "Kan! Meja pojoknya juara"),
            o("Kopi ketiga? Nggak bisa tidur nanti", "Tidurnya nanti aja setelah laporan beres", fits = false, until = 180))),

        // Day 2: futsal or the presentation, the night market.
        Post("ibu_d2", "ibu", 2, "07.15", "rumah", "Sarapan nasi uduk. Selamat beraktivitas, semuanya", 12, listOf(
            o("Selamat pagi, Bu!", "Pagi, Nak. Sudah sarapan belum?", until = 240),
            o("Bagi satu dong, Bu", "Sini pulang, Ibu bungkusin"))),
        Post("dita_d2", "dita", 2, "10.30", "kantor", "Besok ada maba baru yang kerja paruh waktu di TU. Semoga orangnya asyik", 20, listOf(
            o("Semangat! Kita beresin bareng", "Makasih, rekan setim!"),
            o("Pasti bisa kok", "Aamiin. Doakan ya"),
            o("Kerjain sendiri dulu aja", "...Oke deh", fits = false))),
        Post("aira_d2", "aira", 2, "13.00", "bukit", "Festival Lentera jadi digelar pas purnama. Tandai kalender kalian!", 37, listOf(
            o("Sudah aku tandai", "Janji ya, jangan lupa"),
            o("Bareng-bareng ke sana ya", "Harus! Itu malam terakhirku di sini"),
            o("Masih lama itu", "Dua minggu cepat lho", fits = false)),
            chatter = listOf("dita" to "Wah, akhirnya! Aku bikin lentera sendiri tahun ini")),
        Post("bima_d2", "bima", 2, "18.10", "taman", "Menang tipis! Kiper kita hari ini main kayak tembok", 41, listOf(
            o("Tembok ini capek juga, bro", "Hahaha, istirahat, tembok"),
            o("Timnya mantap semua", "Minggu depan main lagi ya!")),
            all = setOf("futsal_main")),
        Post("bima_d2b", "bima", 2, "19.30", "taman", "Kalah 3-2. Kiper pengganti kami masih SD, tapi nyalinya besar", 19, listOf(
            o("Maaf ya nggak bisa ikut", "Santai. Lain kali jangan kabur, hehe"),
            o("Salut buat kiper ciliknya", "Dia mau latihan tiap minggu katanya")),
            none = setOf("futsal_main")),
        Post("aira_d2b", "aira", 2, "21.00", "pasar", "Pasar malam, gulali, dan teman lama. Lengkap", 44, listOf(
            o("Malam yang seru!", "Banget. Makasih sudah nemenin"),
            o("Gulalinya masih semanis dulu", "Kayak waktu kita kecil ya"),
            o("Rame banget, pusing", "Hehe, kamu memang nggak suka ramai", fits = false)),
            all = setOf("pasar_2")),

        // Day 3: the gym.
        Post("dita_d3", "dita", 3, "12.30", "kafe", "Makan siang di Kafe Lentera. Tempat paling enak buat mikir", 16, listOf(
            o("Presentasinya kemarin keren", "Berkat kerja tim, dong"),
            o("Pesan apa hari ini?", "Nasi ayam sambal matah. Wajib coba"))),
        Post("aira_d3", "aira", 3, "16.30", "rumah", "Pulang dari kelurahan, lanjut kardus pertama. Ternyata barang kecil-kecil itu yang paling susah dibungkus", 29, listOf(
            o("Butuh bantuan? Bilang aja", "Nanti aku tagih lho"),
            o("Jangan sampai ada yang ketinggalan", "Hatiku mungkin, hehe"),
            o("Buang aja yang nggak penting", "Semuanya penting, tahu", fits = false))),
        Post("bima_d3", "bima", 3, "18.40", "gym", "Hari pertama di Gym Raga. Besok pasti pegal semua", 25, listOf(
            o("Semangat, calon atlet!", "Atlet tim kota, aamiin"),
            o("Jangan lupa pemanasan", "Siap, pelatih"))),

        // Day 4: the old school.
        Post("dita_d4", "dita", 4, "09.00", "kantor", "Kopi ruang TU rasanya makin mirip air hujan", 22, listOf(
            o("Besok aku bawain kopi Kafe Lentera", "Serius? Kamu pahlawan"),
            o("Tetap semangat!", "Hehe, makasih"))),
        Post("aira_d4", "aira", 4, "14.30", "sekolah", "SD Tunas Senja. Ayunannya masih ada, Bu Ratna juga. Ditemani teman sebangku dulu", 48, listOf(
            o("Bu Ratna masih ingat kita!", "Masih ingat juga kamu suka telat, hehe"),
            o("Ayunannya ternyata kecil ya", "Kitanya yang sudah besar")),
            all = setOf("sekolah_4")),
        Post("aira_d4b", "aira", 4, "16.10", "sekolah", "Mampir ke SD Tunas Senja. Ayunannya masih ada, Bu Ratna juga", 35, listOf(
            o("Kangen SD kita", "Lain kali ke sini bareng ya"),
            o("Salam buat Bu Ratna", "Sudah. Katanya kamu dulu suka telat, hehe"),
            o("Sekolahnya kelihatan tua", "Namanya juga kenangan", fits = false)),
            none = setOf("sekolah_4")),
        Post("ibu_d4", "ibu", 4, "19.30", "rumah", "Pulang dari pasar, ketemu teman lama. Bawa rambutan juga", 11, listOf(
            o("Rambutannya manis, Bu?", "Manis. Kayak senyummu waktu kecil"),
            o("Ketemu siapa, Bu?", "Ada deh. Nanti Ibu cerita di chat"))),

        // Day 5: the report is due, the cinema.
        Post("harun_d5", "harun", 5, "08.00", "kantor", "Hari ini batas laporan mingguan. Selamat bekerja, tim TU fakultas.", 9, listOf(
            o("Siap, Pak!", "Bagus. Saya tunggu.", until = 540),
            o("Laporannya hampir selesai, Pak", "Baik. Jangan lewat malam ini.", until = 540),
            o("Boleh minta perpanjangan, Pak?", "Tidak. Batasnya tetap hari ini.", fits = false, until = 540))),
        Post("bima_d5", "bima", 5, "17.00", "taman", "Lari sore. Lutut bilang cukup, hati bilang satu putaran lagi", 21, listOf(
            o("Dengerin lututnya, bro", "Hahaha, oke oke"),
            o("Satu putaran lagi!", "Nah, ini baru teman"))),
        Post("aira_d5", "aira", 5, "19.30", "bukit", "Bulannya makin bulat. Tinggal sembilan malam", 39, listOf(
            o("Kita manfaatkan sembilan malam itu", "Setuju. Satu-satu ya"),
            o("Jangan dihitung terus, nanti sedih", "Iya... kamu benar"))),
        Post("dita_d5", "dita", 5, "21.45", "bioskop", "Film tentang kota pelabuhan. Pulangnya jadi pengin lihat laut", 27, listOf(
            o("Filmnya bagus banget", "Kan! Makasih sudah nemenin"),
            o("Lautnya bikin kangen", "Siapa tahu nanti kita lihat yang asli")),
            all = setOf("bioskop_5")),
        Post("dita_d5b", "dita", 5, "23.30", "bioskop", "Nonton sendirian juga seru kok. Kursi sebelah buat popcorn", 15, listOf(
            o("Lain kali aku ikut", "Pegang omonganmu ya"),
            o("Popcornnya beruntung", "Hehe, dia teman nonton yang setia")),
            none = setOf("bioskop_5")),

        // Day 6: the weekend, the beach.
        Post("bima_d6", "bima", 6, "11.00", "rumah", "Libur shift: main game seharian. Jangan ganggu", 17, listOf(
            o("Mabar nanti malam?", "Gas! Aku kirim undangan", until = 660),
            o("Jangan lupa makan, bro", "Makan sambil main, tenang"))),
        Post("dita_d6", "dita", 6, "17.30", "mall", "Pulang kuliah mampir ke mal baru. Toko bukunya bahaya buat dompet", 24, listOf(
            o("Beli buku apa?", "Novel tentang kota pelabuhan, hehe"),
            o("Dompetnya selamat?", "Luka ringan"))),
        Post("aira_d6", "aira", 6, "17.30", "pantai", "Pantai Senja sore ini. Ombaknya masih sama kayak waktu kita kecil", 52, listOf(
            o("Sore terbaik minggu ini", "Buatku juga"),
            o("Tikarnya jangan lupa dibawa pulang", "Hahaha, sudah aman")),
            chatter = listOf("ibu" to "Cantik pantainya. Hati-hati pulangnya ya"), all = setOf("pantai_6")),
        Post("aira_d6b", "aira", 6, "19.10", "rumah", "Kamis malam beres-beres. Lagu lama, kardus baru", 26, listOf(
            o("Semangat beres-beresnya", "Makasih. Tinggal setengah lagi"),
            o("Lagu apa yang diputar?", "Lagu yang dulu sering kita dengar")),
            none = setOf("pantai_6")),

        // Day 7: the rainy day.
        Post("aira_d7", "aira", 7, "09.30", "rumah", "Hujan, kardus, dan teh hangat", 33, listOf(
            o("Teh hangat paling cocok buat hujan", "Kamu mau? Sini mampir"),
            o("Jangan sampai kardusnya basah", "Aman, sudah di dalam semua"))),
        Post("dita_d7", "dita", 7, "13.00", "kafe", "Hujan paling enak dinikmati dari balik kaca kafe", 23, listOf(
            o("Setuju. Apalagi sambil kopi", "Kopi susu, tentu"),
            o("Aku ke sana ya", "Ditunggu di meja pojok", until = 120))),
        Post("ibu_d7", "ibu", 7, "17.30", "rumah", "Di sini juga hujan. Jangan lupa jas hujan, Nak", 10, listOf(
            o("Iya Bu, sudah bawa payung", "Anak pintar"),
            o("Hujan bikin kangen rumah", "Rumah selalu menunggu"))),

        // Day 8: after the rain.
        Post("aira_d8", "aira", 8, "11.00", "rumah", "Nemu kaset lama. Lagunya masih hafal, sampai ke jeda-jedanya", 34, listOf(
            o("Putar lagi, aku ikut nyanyi", "Suaramu masih fals?"),
            o("Kenangannya jangan ikut dikardusin", "Nggak akan"))),
        Post("dita_d8", "dita", 8, "17.30", "kantor", "Shift sore di TU. Langit dari jendela fakultas lumayan juga", 19, listOf(
            o("Jangan pulang terlalu malam", "Siap, sebentar lagi beres"),
            o("Pemandangan terbaik di kampus", "Satu-satunya, hehe"))),
        Post("bima_d8", "bima", 8, "19.30", "lapangan", "Hasil seleksi tim kota: belum lolos. Istirahat sebentar, lalu latihan lagi", 46, listOf(
            o("Kamu jago, aku lihat sendiri", "Makasih. Itu berarti banget"),
            o("Masih ada kesempatan lain", "Iya. Aku belum selesai"),
            o("Coba tahun depan aja", "...Iya, mungkin", fits = false)),
            chatter = listOf("dita" to "Semangat, Bima! Kamu pasti bisa")),

        // Day 9: Aira's list.
        Post("aira_d9", "aira", 9, "10.00", "rumah", "Daftar sebelum pergi: empat hal. Nomor empat paling penting", 41, listOf(
            o("Nomor empat apa?", "Rahasia. Nanti kamu juga tahu"),
            o("Aku bantu coret satu-satu", "Deal!"))),
        Post("ibu_d9", "ibu", 9, "12.00", "rumah", "Panen cabai di halaman. Pedasnya juara", 13, listOf(
            o("Kirimin sambalnya, Bu", "Nanti Ibu titip ke tetangga"),
            o("Wah, tanaman Ibu subur", "Disiram tiap pagi, Nak"))),
        Post("bima_d9", "bima", 9, "16.30", "lapangan", "Latihan buat seleksi ulang. Besok penentuannya", 33, listOf(
            o("Besok aku datang", "Janji? Aku jadi lebih tenang", until = 450),
            o("Gas terus, Bim!", "Gas!")),
            all = setOf("hibur_bima")),

        // Day 10: the second trial.
        Post("dita_d10", "dita", 10, "12.30", "kantor", "Makan siang di meja TU. Bekal buatan sendiri, bangga dikit", 20, listOf(
            o("Kelihatannya enak", "Besok aku bawain satu"),
            o("Bagi resepnya dong", "Rahasia dapur, hehe"))),
        Post("bima_d10", "bima", 10, "18.40", "lapangan", "Seleksi ulang selesai. Apa pun hasilnya, aku sudah main sepenuh hati", 38, listOf(
            o("Bangga sama kamu, bro", "Makasih sudah datang"),
            o("Hasilnya pasti bagus", "Aamiin"))),
        Post("aira_d10", "aira", 10, "19.30", "bukit", "Empat malam lagi", 45, listOf(
            o("Empat malam yang bagus", "Kamu selalu tahu harus bilang apa"),
            o("Jangan sedih dulu", "Iya. Masih ada empat malam"))),

        // Day 11: the farewell evening.
        Post("bima_d11", "bima", 11, "08.00", "lapangan", "LOLOS SELEKSI ULANG! Makasih buat kiper latihan paling sabar", 67, listOf(
            o("Selamat, Bim! Kamu pantas", "Kamu juga, kiperku!"),
            o("Traktir dong", "Pasti! Nanti di Kafe Lentera")),
            chatter = listOf("aira" to "Bimaaa! Selamat!", "dita" to "Keren banget!"), all = setOf("lapangan_10")),
        Post("harun_d11", "harun", 11, "09.00", "kantor", "Rapat evaluasi pekan ini. Terima kasih atas kerja keras tim TU fakultas.", 12, listOf(
            o("Terima kasih, Pak", "Pertahankan."),
            o("Siap, Pak. Kami lanjutkan", "Bagus."))),
        Post("ibu_d11", "ibu", 11, "15.00", "rumah", "Bikin kue nastar. Ada yang mau pindah jauh, semoga betah di sana", 15, listOf(
            o("Buat Aira ya, Bu?", "Iya. Bilang Ibu sayang sama dia"),
            o("Wanginya sampai sini, Bu", "Hehe, nanti Ibu sisakan"))),
        Post("aira_d11", "aira", 11, "21.30", "kafe", "Terima kasih semuanya sudah datang malam ini. Kafe Lentera, aku bakal kangen", 58, listOf(
            o("Malam ini nggak akan aku lupa", "Aku juga"),
            o("Kafe Lentera bakal sepi tanpa kamu", "Jangan bikin aku nangis lagi")),
            chatter = listOf("dita" to "Pamitan paling hangat yang pernah aku datangi"), all = setOf("kafe_pamit")),
        Post("aira_d11b", "aira", 11, "23.30", "kafe", "Pamitan kecil di Kafe Lentera. Terima kasih yang sudah datang", 40, listOf(
            o("Maaf aku nggak bisa datang", "Nggak apa-apa. Masih ada festival"),
            o("Pasti malamnya hangat", "Iya. Hampir lengkap")),
            none = setOf("kafe_pamit")),

        // Day 12: the ticket.
        Post("ibu_d12", "ibu", 12, "10.00", "rumah", "Nastar sudah dibungkus. Titip doa juga di dalamnya", 14, listOf(
            o("Makasih, Bu. Nanti aku sampaikan", "Sampaikan salam Ibu juga"),
            o("Ibu baik banget", "Dia sudah seperti anak sendiri"))),
        Post("dita_d12", "dita", 12, "13.30", "taman", "Lentera kertas buatan sendiri. Agak miring, tapi punya karakter", 30, listOf(
            o("Miringnya justru bagus", "Hehe, makasih"),
            o("Nanti diterbangkan bareng ya", "Di festival! Deal"))),
        Post("aira_d12", "aira", 12, "17.30", "stasiun", "Tiket sudah di tangan. Ternyata kertas sekecil ini bisa seberat itu", 49, listOf(
            o("Aku antar kamu nanti", "Janji? Jangan telat ya"),
            o("Kota Pelabuhan nggak jauh kok", "Dua jam naik kereta. Iya juga ya")),
            all = setOf("stasiun_4")),
        Post("aira_d12b", "aira", 12, "19.30", "stasiun", "Tiket sudah dibeli. Berangkat pagi setelah festival", 36, listOf(
            o("Nanti aku antar", "Makasih. Itu berarti banget"),
            o("Waktu cepat banget ya", "Iya. Terlalu cepat")),
            none = setOf("stasiun_4")),
        Post("bima_d12", "bima", 12, "20.00", "taman", "Malam di taman. Kadang yang paling susah itu ngomong, bukan nendang bola", 28, listOf(
            o("Lagi mikirin apa, Bim?", "Bukan aku. Kamu yang harus mikir, bro"),
            o("Kata-kata hari ini dalam juga", "Kiper juga bisa puitis"))),

        // Day 13: the eve.
        Post("aira_d13", "aira", 13, "09.00", "warung", "Sarapan terakhir di Warung Bu Sri, ditemani teman sebangku dulu", 47, listOf(
            o("Nasi goreng terenak sekota", "Telur ceploknya juga"),
            o("Kayak dulu sebelum sekolah", "Bedanya sekarang nggak dikejar bel")),
            all = setOf("warung_sarapan")),
        Post("aira_d13b", "aira", 13, "12.30", "warung", "Nasi goreng Bu Sri, dibungkus buat di jalan. Rasanya tetap juara", 32, listOf(
            o("Bu Sri pasti kangen kamu", "Katanya aku harus sering mampir kalau pulang"),
            o("Selamat makan", "Makasih")),
            none = setOf("warung_sarapan")),
        Post("aira_d13c", "aira", 13, "15.00", "rumah", "Kardus terakhir sudah pergi. Tinggal satu koper, dan satu malam", 53, listOf(
            o("Satu malam yang paling penting", "Sampai ketemu di bukit besok"),
            o("Kamarnya jadi luas ya", "Dan sepi"))),
        Post("bima_d13", "bima", 13, "17.00", "gym", "Latihan pertama sebagai pemain tim kota. Pelatihnya galak", 35, listOf(
            o("Pemain tim kota! Keren", "Masih nggak percaya, bro"),
            o("Galak tandanya peduli", "Semoga, hahaha")),
            all = setOf("bima_lolos")),
        Post("dita_d13", "dita", 13, "20.00", "taman", "Besok festival. Lentera sudah siap. Semoga hati juga", 29, listOf(
            o("Hatiku lagi disiapkan", "Bagus. Jangan cuma jadi draf ya"),
            o("Sampai ketemu di bukit", "Sampai besok!"))),

        // The full moon.
        Post("ibu_d14", "ibu", World.LAST_DAY, "08.00", "rumah", "Malam ini purnama. Jangan lupa lihat ke atas", 16, listOf(
            o("Pasti, Bu", "Sampaikan yang mau kamu sampaikan ya, Nak"),
            o("Ibu juga lihat ya", "Dari sini juga kelihatan"))),
        Post("harun_d14", "harun", World.LAST_DAY, "12.00", "kantor", "Selamat menyambut Festival Lentera malam ini, warga Senja.", 21, listOf(
            o("Terima kasih, Pak", "Selamat menikmati malamnya."),
            o("Bapak datang juga?", "Saya lihat dari jauh saja."))),
        Post("aira_d14", "aira", World.LAST_DAY, "16.00", "bukit", "Malam terakhir di kota ini. Sampai ketemu di bukit", 71, listOf(
            o("Aku pasti datang", "Aku tunggu di bangku dekat pohon"),
            o("Aku berangkat sekarang", "Jangan telat. Kali ini jangan"))),
        Post("bima_d14", "bima", World.LAST_DAY, "19.40", "bukit", "Ratusan lentera! Kota kecil kita ternyata cantik juga", 54, listOf(
            o("Malam terbaik tahun ini", "Setuju, bro"),
            o("Lenteramu yang mana?", "Yang paling tinggi, tentu"))),
        Post("dita_d14", "dita", World.LAST_DAY, "20.10", "bukit", "Lenteraku yang miring ikut terbang juga", 43, listOf(
            o("Terbangnya paling indah", "Hehe, makasih"),
            o("Selamat festival, Dita", "Selamat festival juga!"))),
    ) + KotaHidup.posts + KotaLanjut.posts

    fun post(id: String): Post? = posts.firstOrNull { it.id == id }

    // ---------------------------------------------------------------- the feed

    private fun holds(w: World, key: String) = w.has(key) || key in w.doneEvents
    private fun shownKey(p: Post) = "$APP:p:${p.id}"

    /** Whether [p] can appear now: its time has passed, you know the author, its conditions hold. */
    fun due(w: World, p: Post): Boolean = now(w) >= p.stamp && Unlocks.contactOpen(w, p.author) &&
        p.all.all { holds(w, it) } && p.none.none { holds(w, it) }

    /** Posts that have appeared. Once shown, a post stays (it was really posted). */
    fun shown(w: World, p: Post): Boolean = shownKey(p) in w.announced

    /** The whole feed, newest first. [who] keeps one person's posts (null: everyone; "me": your own). */
    fun feed(w: World, who: String? = null): List<Item> {
        val out = ArrayList<Item>()
        if (who == null || who != "me") for (p in posts) if (shown(w, p) && (who == null || p.author == who)) out += Item.Theirs(p)
        if (who == null || who == "me") for (m in w.myPosts) out += Item.Mine(m)
        return out.sortedWith(compareByDescending<Item> { it.stamp }.thenByDescending { (it as? Item.Theirs)?.post?.let { p -> posts.indexOf(p) } ?: Int.MAX_VALUE })
    }

    fun liked(w: World, id: String) = id in w.socialLiked
    fun likes(w: World, p: Post) = p.likes + if (liked(w, p.id)) 1 else 0

    /** Like a post, once. */
    fun like(e: Engine, id: String): Boolean {
        val p = post(id) ?: return false
        if (!shown(e.w, p) || !e.w.socialLiked.add(id)) return false
        return true
    }

    /** Comments by others that can be shown: from people you know, a little after the post. */
    fun chatter(w: World, p: Post): List<Pair<String, String>> =
        p.chatter.withIndex().filter { (i, c) -> Unlocks.contactOpen(w, c.first) && now(w) >= p.stamp + 12 * (i + 1) }.map { it.value }

    /** The option you picked on [p], or null. */
    fun myComment(w: World, p: Post): Option? = w.socialComments[p.id]?.getOrNull(0)?.let { optionAt(p, it) }

    /** Option [i] of [p]; one past the last is [LATE]. */
    fun optionAt(p: Post, i: Int): Option? = if (i == p.options.size) LATE else p.options.getOrNull(i)

    /**
     * The comments you can pick now, with their index: one tied to the moment ("Tunggu, aku hampir sampai")
     * only until its time is up, and then a late "Baru lihat" in its place.
     */
    fun options(w: World, p: Post): List<Pair<Int, Option>> {
        val age = now(w) - p.stamp
        val open = p.options.withIndex().filter { it.value.until < 0 || age <= it.value.until }.map { it.index to it.value }
        return if (open.size < p.options.size) open + (p.options.size to LATE) else open
    }

    /**
     * Comments close at the end of the day after the post (a post from last night can still be answered
     * in the morning), so nobody answers "I'm almost there" a week later.
     */
    fun canComment(w: World, p: Post) = shown(w, p) && p.id !in w.socialComments && w.day <= p.day + 1

    /** The post can no longer take your comment (its time is over and you didn't write one). */
    fun commentsClosed(w: World, p: Post) = shown(w, p) && p.id !in w.socialComments && w.day > p.day + 1

    /** Minutes the author takes to answer a comment. */
    fun replyDelay(who: String) = when (who) { "ibu" -> 10; "aira" -> 8; "bima" -> 15; "dita" -> 20; "harun" -> 45; else -> 15 }

    /** The author's answer to your comment, once they have had time to write it. */
    fun answer(w: World, p: Post): String? {
        val c = w.socialComments[p.id] ?: return null
        if (now(w) < c.getOrElse(1) { 0 } + replyDelay(p.author)) return null
        return optionAt(p, c[0])?.answer
    }

    /** Closeness [who] has already given for comments. */
    fun commentGain(w: World, who: String): Int =
        w.socialComments.entries.count { (id, c) -> c.getOrElse(2) { 0 } > 0 && post(id)?.author == who }

    /**
     * Comment on [id] with option [index]. A fitting comment brings you closer to the author,
     * once per post and at most [COMMENT_CAP] times per person. Returns the effects it had
     * (empty when it only added a comment), or null when it can't be done.
     */
    fun comment(e: Engine, id: String, index: Int): List<Effect>? {
        val w = e.w
        val p = post(id) ?: return null
        if (!canComment(w, p) || options(w, p).none { it.first == index }) return null
        val warm = optionAt(p, index)!!.fits && commentGain(w, p.author) < COMMENT_CAP
        w.socialComments[id] = listOf(index, now(w), if (warm) 1 else 0)
        val fx = if (warm) listOf(Effect.Var(p.author, 1)) else emptyList()
        e.apply(fx)
        e.refresh()
        return fx
    }

    // ------------------------------------------------------------ your posts

    /** Gallery photos not posted yet. */
    fun postable(w: World): List<Photo> = w.galleryPhotos.filter { ph -> w.myPosts.none { it.photo == ph.id } }

    fun postsToday(w: World) = w.myPosts.count { it.day == w.day }

    /** Why you can't post now, or null. */
    fun cantPost(w: World): String? = when {
        !Unlocks.appOpen(w, APP) -> "Jendela belum terpasang."
        postable(w).isEmpty() -> "Belum ada foto baru. Ambil foto lewat Kamera dulu."
        postsToday(w) >= MAX_POSTS_PER_DAY -> "Sudah cukup posting hari ini. Besok lagi ya."
        else -> null
    }

    private val placeCaption = mapOf(
        "bukit" to "Senja dari tempat biasa.",
        "pantai" to "Ombak, angin, dan kepala yang lebih ringan.",
        "kafe" to "Kopi dulu, mikir nanti.",
        "kantor" to "Kuliah dulu, senja nanti.",
        "taman" to "Sore di taman kota.",
        "lapangan" to "Lapangan kota, tempat semua orang jadi atlet.",
        "sekolah" to "Ayunan ini lebih kecil dari ingatanku.",
        "stasiun" to "Kereta datang dan pergi.",
        "pasar" to "Lampu warna-warni pasar malam.",
        "rumah" to "Kamar kecil, jendela ke barat.",
        "warung" to "Teh manis Bu Sri, obat segala capek.",
        "bioskop" to "Malam ini nonton dulu.",
        "gym" to "Keringat hari ini, kuat besok.",
        "mall" to "Cuci mata sebentar.",
        "toko_bunga" to "Wangi melati di ujung jalan.",
    )
    private val slotCaption = mapOf(
        Slot.PAGI to "Selamat pagi, kota kecil.", Slot.SIANG to "Siang yang terik di Senja.",
        Slot.SORE to "Langit sore selalu juara.", Slot.MALAM to "Malam yang tenang.",
    )

    /** Captions you can pick for a photo of [place] taken at [minutes]. */
    fun captions(place: String, minutes: Int): List<String> {
        val slot = Slot.of(minutes)
        // A place's own line only at an hour it fits ("Senja dari tempat biasa." is a dusk photo); else a plain one.
        val own = placeCaption[place]?.takeIf { fits(it, slot) } ?: plainCaption[place]
        return listOfNotNull(own, slotCaption[slot], "Kota kecil, cerita panjang.").distinct()
    }

    /** Whether caption [text] suits a photo taken at [slot]. */
    private fun fits(text: String, slot: Slot): Boolean {
        val t = text.lowercase()
        return when {
            t.startsWith("kuliah dulu") -> slot == Slot.PAGI || slot == Slot.SIANG
            "malam" in t -> slot == Slot.MALAM
            "senja" in t || "sore" in t -> slot == Slot.SORE
            "pagi" in t -> slot == Slot.PAGI
            else -> true
        }
    }

    /** A line for each place that fits any hour. */
    private val plainCaption = mapOf(
        "bukit" to "Bukit Senja, tempat yang selalu menunggu.",
        "kantor" to "Masih di kampus.",
        "taman" to "Di taman kota.",
        "pasar" to "Jalan-jalan di pasar.",
        "bioskop" to "Mampir ke bioskop.",
    )

    /** Minutes before [who] sees your post, sooner the closer they are. */
    private fun seeDelay(who: String, close: Int): Int {
        val base = when (who) { "ibu" -> 15; "aira" -> 20; "bima" -> 35; "dita" -> 45; "harun" -> 120; else -> 60 }
        return (base - 3 * close.coerceIn(0, 6)).coerceAtLeast(5)
    }

    private val reactLines = mapOf(
        "aira" to mapOf("bukit" to "Bukit kita! Bangkunya masih di situ kan?", "pantai" to "Ombaknya kelihatan adem banget",
            "sekolah" to "SD kita! Kangen", "kafe" to "Kopi susunya jangan lupa", "taman" to "Taman tempat main kita dulu",
            "stasiun" to "Stasiun... jangan bikin sedih dong", "pasar" to "Pasar malam! Seru banget", "" to "Fotomu bagus, {nama}!"),
        "bima" to mapOf("lapangan" to "Lapangan kita! Kapan main lagi?", "taman" to "Lapangan kita! Kapan main lagi?",
            "gym" to "Rajin bener, bro", "" to "Fotografer dadakan nih, bro"),
        "dita" to mapOf("kafe" to "Itu meja favoritku!", "kantor" to "Jangan ambil shift terus ya", "bioskop" to "Filmnya bagus kan?",
            "" to "Komposisinya rapi! Kamu ada bakat motret"),
        "ibu" to mapOf("rumah" to "Kamarnya dirapikan ya, Nak", "" to "Fotonya bagus, Nak. Jaga kesehatan ya"),
    )

    /** The comment [who] writes under a photo of [place]. */
    fun reactLine(who: String, place: String): String? = reactLines[who]?.let { it[place] ?: it[""] }

    /**
     * How each person you know will react to a post made now, decided when you post
     * (closeness at that moment): a like after a while, and a comment from those close
     * to you. Pak Harun only likes, and only once you've earned it.
     */
    fun planReacts(w: World, place: String): List<React> {
        val t = now(w)
        val out = ArrayList<React>()
        for (c in Unlocks.contacts(w)) {
            val close = w.v(c.id)
            val likes = when (c.id) { "harun" -> close >= 1; "ibu" -> true; else -> close >= 0 }
            if (!likes) continue
            val comments = c.id != "harun" && (c.id == "ibu" || close >= 2)
            val at = t + seeDelay(c.id, close)
            val line = if (comments) reactLine(c.id, place) else null
            out += React(c.id, at, if (line != null) at + 6 else -1, line ?: "")
        }
        return out
    }

    /** Post Gallery photo [photoId] with [caption]. Returns the post, or null when it can't be done. */
    fun postPhoto(e: Engine, photoId: Int, caption: String): MyPost? {
        val w = e.w
        if (cantPost(w) != null) return null
        val ph = postable(w).firstOrNull { it.id == photoId } ?: return null
        val mp = MyPost(w.nextId++, ph.id, ph.location, ph.day, ph.minutes, w.day, w.minutes, caption, planReacts(w, ph.location))
        w.myPosts += mp
        e.refresh()
        return mp
    }

    fun likesNow(w: World, m: MyPost) = m.reacts.count { it.likeAt <= now(w) }
    fun commentsNow(w: World, m: MyPost) = m.reacts.filter { it.commentAt in 0..now(w) }

    // -------------------------------------------------------------- notices

    /** A post older than this (minutes) when it appears comes without a notice, e.g. overnight or in an old save. */
    const val FRESH = 3 * 60

    /** Close enough that their new posts raise a notice. Aira asked you to follow her. */
    fun close(w: World, who: String) = who == "aira" || w.v(who) >= 2

    /**
     * Called on every refresh: posts whose time has come appear, and notices go out for
     * posts by close people, answers to your comments and comments on your posts. While
     * the app is still locked, posts appear quietly (you'll see them once you follow).
     */
    fun tick(e: Engine) {
        val w = e.w
        val open = Unlocks.appOpen(w, APP)
        val name = { id: String -> Content.contact(id)?.name ?: id }
        for (p in posts) {
            val key = shownKey(p)
            if (key in w.announced || !due(w, p)) continue
            w.announced += key
            if (open && close(w, p.author) && now(w) - p.stamp <= FRESH) e.notify(APP, name(p.author), "Posting baru: " + p.caption, p.id)
        }
        if (!open) return
        for ((id, c) in w.socialComments) {
            val p = post(id) ?: continue
            val key = "$APP:a:$id"
            if (key in w.announced) continue
            val a = answer(w, p) ?: continue
            w.announced += key
            e.notify(APP, name(p.author), "Membalas komentarmu: $a", p.id)
        }
        val t = now(w)
        for (m in w.myPosts) for (r in m.reacts) {
            if (r.commentAt < 0 || r.commentAt > t) continue
            val key = "$APP:r:${m.id}:${r.who}"
            if (key in w.announced) continue
            w.announced += key
            e.notify(APP, name(r.who), "Mengomentari fotomu: ${r.comment}", "me:${m.id}")
        }
    }

    // ---------------------------------------------------------------- saving

    fun writeMine(w: World): List<Any> = w.myPosts.map { m ->
        listOf(m.id, m.photo, m.place, m.shotDay, m.shotMinutes, m.day, m.minutes, m.caption,
            m.reacts.map { listOf(it.who, it.likeAt, it.commentAt, it.comment) })
    }

    fun readMine(w: World, raw: Any?) {
        raw.asList().forEach { x ->
            val l = x.asList()
            if (l.size < 8) return@forEach
            w.myPosts += MyPost(l[0].asInt(), l[1].asInt(), l[2].asStr(), l[3].asInt(), l[4].asInt(), l[5].asInt(), l[6].asInt(), l[7].asStr(),
                l.getOrNull(8).asList().map { r -> val q = r.asList(); React(q.getOrNull(0).asStr(), q.getOrNull(1).asInt(), q.getOrNull(2).asInt(-1), q.getOrNull(3).asStr()) })
        }
    }
}
