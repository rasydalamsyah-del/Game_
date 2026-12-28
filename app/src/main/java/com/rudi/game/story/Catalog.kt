package com.rudi.game.story

/** Items and shops of the town. Filled in by the shops part; kept apart from Content so parts don't collide. */
object Catalog {
    private fun n(vararg p: Pair<String, Int>) = mapOf(*p)

    val items: List<Item> = listOf(
        // Makanan
        Item("nasi_goreng", "Nasi goreng", 18_000, "makanan", "Nasi goreng telur, pedasnya pas.", n(Needs.MAKAN to 35)),
        Item("roti", "Roti tawar", 8_000, "makanan", "Roti lembut untuk sarapan.", n(Needs.MAKAN to 15)),
        Item("pizza", "Pizza keju", 65_000, "makanan", "Satu loyang hangat, kejunya meleleh.", n(Needs.MAKAN to 45, Needs.WARAS to 5), gift = true),
        Item("mi_instan", "Mi instan", 4_000, "makanan", "Cepat dan murah. Jangan tiap hari.", n(Needs.MAKAN to 20, Needs.SEHAT to -1)),
        Item("sate", "Sate ayam", 25_000, "makanan", "Sepuluh tusuk dengan bumbu kacang.", n(Needs.MAKAN to 30)),
        Item("kue", "Kue cokelat", 22_000, "makanan", "Sepotong kue lembap dari etalase.", n(Needs.MAKAN to 10, Needs.WARAS to 5), gift = true),
        Item("keripik", "Keripik singkong", 6_000, "makanan", "Camilan renyah, gurih pedas.", n(Needs.MAKAN to 8, Needs.WARAS to 2), gift = true),
        // Minuman
        Item("air_mineral", "Air mineral", 4_000, "minuman", "Botol dingin 600 ml.", n(Needs.MINUM to 30)),
        Item("kopi", "Kopi susu", 15_000, "minuman", "Bikin melek sampai sore.", n(Needs.MINUM to 10, Needs.ENERGI to 15), gift = true),
        Item("teh", "Teh manis", 8_000, "minuman", "Teh hangat, manisnya pas.", n(Needs.MINUM to 20)),
        Item("jus", "Jus jeruk", 14_000, "minuman", "Segar dan penuh vitamin.", n(Needs.MINUM to 20, Needs.SEHAT to 3)),
        Item("susu", "Susu kotak", 9_000, "minuman", "Susu dingin untuk menutup hari.", n(Needs.MINUM to 15, Needs.SEHAT to 3)),
        // Hiburan
        Item("konsol", "Konsol game genggam", 350_000, "hiburan", "Main sebentar tiap hari supaya pikiran tetap waras.", n(Needs.WARAS to 25, Needs.ENERGI to -5), gift = true),
        Item("buku", "Novel", 55_000, "hiburan", "Novel tentang kota pelabuhan. Bisa dibaca tiap malam.", n(Needs.WARAS to 12), gift = true),
        Item("tiket_bioskop", "Tiket bioskop", 50_000, "hiburan", "Berlaku untuk satu film kapan saja di Bioskop Lentera.", n(Needs.WARAS to 20), gift = true),
        // Hadiah
        Item("bunga", "Buket bunga", 45_000, "hadiah", "Mawar dan melati dibungkus kertas cokelat. Kata Bu Melati: untuk yang ingin kamu buat tersenyum hari ini.", gift = true),
        // Toko Bunga Melati's own: plants that keep growing, each with what Bu Melati says it means.
        Item("pot_melati", "Melati dalam pot", 40_000, "hadiah", "Melati putih di pot tanah liat. Kata Bu Melati: untuk rumah dan ketulusan, wanginya keluar tiap malam.", gift = true),
        Item("tanaman_pot", "Tanaman pot kecil", 30_000, "hadiah", "Sirih gading di pot kecil, gampang dirawat. Kata Bu Melati: untuk yang mau merawat sesuatu bersama.", gift = true),
        Item("bunga_matahari", "Bunga matahari", 35_000, "hadiah", "Tiga tangkai bunga matahari. Kata Bu Melati: untuk semangat, cocok sebelum ujian.", gift = true),
        Item("cokelat", "Cokelat batangan", 25_000, "hadiah", "Cokelat susu dengan pita kecil.", n(Needs.MAKAN to 5, Needs.WARAS to 5), gift = true),
        Item("pembatas", "Pembatas buku kayu", 35_000, "hadiah", "Ukiran tangan. Disimpan untuk Aira di malam festival.", gift = true),
        // Only the mall sells it (its shop lists every item); "Lamar" in a chat's Ajak uses it.
        Item("cincin", "Cincin perak", 300_000, "hadiah", "Cincin perak sederhana dalam kotak beludru. Untuk melamar orang yang kamu sayangi."),
        // Kebutuhan
        // Not sold anywhere: Ibu sends it from home (Pingsan), to cook in your room for free.
        Item("kartu_lebaran", "Kartu Lebaran", 12_000, "hadiah", "Kartu bergambar ketupat dan lentera dari Toko Buku Kenanga.", gift = true),
        Item("agenda", "Agenda tahun baru", 28_000, "hadiah", "Agenda bersampul kain dari Toko Buku Kenanga, untuk tahun yang baru.", gift = true),
        Item("nasi_bungkus", "Nasi bungkus Bu Sri", 0, "makanan", "Nasi, sayur dan tempe dalam daun pisang, dari Warung Bu Sri.", n(Needs.MAKAN to 30)),
        Item("nasi_kotak", "Nasi kotak Rumah Sakit Harapan", 0, "makanan", "Nasi, sayur bening dan telur rebus dari IGD, disimpan untuk berbuka.", n(Needs.MAKAN to 30, Needs.MINUM to 5)),
        Item("takjil", "Takjil dari pasar takjil", 0, "makanan", "Kolak pisang, dua gorengan dan es buah dalam plastik, untuk berbuka.", n(Needs.MAKAN to 15, Needs.MINUM to 20, Needs.WARAS to 3)),
        Item("kolak", "Kolak pisang dari tetangga", 0, "makanan", "Sebungkus kolak pisang hangat dari kamar sebelah, untuk berbuka.", n(Needs.MAKAN to 10, Needs.MINUM to 10, Needs.WARAS to 3)),
        Item("beras", "Beras kiriman Ibu", 0, "kebutuhan", "Sekantong kecil beras dari rumah, cukup untuk sekali masak nasi di kos.", emptyMap()),
        // Keepsakes from the story (not sold): they stay in Tas.
        Item("gantungan_kerang", "Gantungan kunci kerang", 0, "hadiah", "Kerang kecil berwarna langit senja, dari Dita. Bunyinya pelan seperti ombak.", emptyMap()),
        Item("peta_hutan", "Peta jalan setapak hutan pinus", 0, "hadiah", "Gambar tangan Dita: jalan setapak dari Kota Pelabuhan ke menara pandang.", emptyMap()),
        Item("bahan_masak", "Bahan masakan", 20_000, "kebutuhan", "Beras, telur, sayur dan bumbu untuk sekali masak di rumah. Lebih hemat dari beli jadi.", emptyMap()),
        Item("obat_flu", "Obat flu", 18_000, "kebutuhan", "Meredakan pilek dan pusing.", n(Needs.SEHAT to 25)),
        Item("vitamin", "Vitamin C", 30_000, "kebutuhan", "Satu tablet sehari, badan lebih segar.", n(Needs.SEHAT to 10, Needs.ENERGI to 5), gift = true),
        Item("baterai", "Baterai senter", 12_000, "kebutuhan", "Dua baterai untuk senter di rumah."),
        // Kept in the bag: with it, rain no longer dampens the mood out of doors (Needs.decay).
        Item(Needs.UMBRELLA, "Payung lipat", 35_000, "kebutuhan", "Payung kecil yang muat di tas. Selama ada di Tas, hujan tidak membuat suasana hatimu turun."),
    )

    val KINDS = listOf("makanan", "minuman", "hiburan", "hadiah", "kebutuhan")
    val KIND_LABEL = mapOf("makanan" to "Makanan", "minuman" to "Minuman", "hiburan" to "Hiburan", "hadiah" to "Hadiah", "kebutuhan" to "Kebutuhan")

    /** Items that stay in the bag after use (played or read); each can be used once a day. */
    val durable = setOf("konsol", "buku")

    /**
     * Story items: buying one sets the flag "beli_<id>" (like the web shop's Engine.buy)
     * instead of going into the bag, because a scene hands it over later.
     */
    val story = setOf("pembatas")

    /** Minutes it takes to use an item (eating, playing, reading). */
    fun useMinutes(id: String): Int = when (id) {
        "konsol" -> 60; "buku" -> 45; "tiket_bioskop" -> 120
        else -> if (item(id)?.kind == "makanan") 15 else 5
    }

    /** How someone thanks you, by chat, the first time a gift suits them. */
    fun giftThanks(contact: String, thing: String): List<String> = when (contact) {
        "aira" -> listOf("Hah, $thing?? Kamu ingat aku suka ini?", "Makasih banyak. Aku jadi senyum-senyum sendiri")
        "bima" -> listOf("BRO. $thing!", "Kamu memang teman terbaik. Nanti aku traktir balik")
        "ibu" -> listOf("Nak, $thing-nya sudah sampai", "Ibu senang sekali. Terima kasih ya, sayang")
        "dita" -> listOf("Ada kiriman $thing di mejaku! Dari kamu ya?", "Makasih, pas banget buat begadang nugas")
        "harun" -> listOf("Terima kasih untuk $thing-nya. Tidak perlu repot, tapi saya hargai.")
        else -> listOf("Makasih untuk $thing-nya!")
    }

    /** A gift that is fine but not special: each person thanks in their own way. */
    fun giftNeutral(contact: String, thing: String): List<String> = when (contact) {
        "aira" -> listOf("Eh, $thing? Makasih ya, kamu baik banget")
        "bima" -> listOf("Wih, kiriman! Makasih bro, $thing-nya aku habisin")
        "ibu" -> listOf("Nak, kirimanmu sudah sampai. Lain kali uangnya ditabung saja ya")
        "dita" -> listOf("Makasih kirimannya! Aku taruh di meja dulu ya")
        "harun" -> listOf("Kirimannya sudah saya terima. Terima kasih.")
        else -> listOf("Makasih kirimannya!")
    }

    /** A gift they would rather not get: polite, a little awkward. */
    fun giftAwkward(contact: String, thing: String): List<String> = when (contact) {
        "aira" -> listOf("Oh, $thing... makasih ya", "Aku nggak terlalu kuat sama yang pedas sih, hehe. Tapi aku hargai kok")
        "bima" -> listOf("Hah, $thing? Buat aku?", "Makasih bro... nanti aku kasih ke ibuku aja ya, dia pasti suka")
        "ibu" -> listOf("Nak, kok beli $thing?", "Makasih ya. Tapi lain kali makan masakan rumah saja, lebih sehat")
        "dita" -> listOf("Wah, $thing ya. Makasih", "Aku lagi jaga makan sih, nanti aku bagi ke anak-anak TU")
        "harun" -> listOf("Terima kasih. Tapi tolong jangan dibawa ke ruang rapat, ya.")
        else -> listOf("Oh, makasih ya")
    }

    /**
     * Which gifts each person is glad to get (closeness +1, once per item): the items
     * they like in their profile (Profiles, section Kesukaan), so the two never drift apart.
     */
    val giftFits: Map<String, Set<String>> by lazy { Profiles.giftFits() }

    val shops: List<Shop> = listOf(
        // In person: shops in places on the map.
        Shop("warung", "Warung Bu Sri", "warung", listOf("nasi_goreng", "mi_instan", "teh", "air_mineral", "keripik", "roti", "bahan_masak")),
        Shop("minimarket", "Minimarket 24 Jam", "minimarket", listOf("roti", "mi_instan", "keripik", "air_mineral", "teh", "susu", "jus", "cokelat", "obat_flu", "vitamin", "baterai", "bahan_masak", Needs.UMBRELLA)),
        // Everything with a price (not what friends, family or the hospital give for nothing).
        Shop("mall", "Mal Pelabuhan Senja", "mall", items.filter { it.price > 0 }.map { it.id }),
        Shop("toko_bunga", "Toko Bunga Melati", "toko_bunga", listOf("bunga", "pot_melati", "tanaman_pot", "bunga_matahari", "cokelat")),
        Shop("kafe", "Kafe Lentera", "kafe", listOf("kopi", "teh", "jus", "kue")),
        Shop("pasar", "Lapak Pasar Malam", "pasar", listOf("sate", "keripik", "teh", "air_mineral")),
        // Online: the Belanja app.
        Shop("senjamart", "SenjaMart", null, listOf("roti", "mi_instan", "keripik", "air_mineral", "teh", "susu", "jus", "cokelat", "vitamin", "obat_flu", "baterai", "bahan_masak", Needs.UMBRELLA),
            delivery = 60, pointsPer10k = 2),
        Shop("kirimcepat", "KirimCepat Makan", null, listOf("nasi_goreng", "pizza", "sate", "kue", "kopi", "teh"),
            delivery = 35, pointsPer10k = 1),
        Shop("gadgetku", "GadgetKu", null, listOf("konsol", "buku", "tiket_bioskop", "baterai"),
            delivery = 24 * 60, pointsPer10k = 3, locked = true),
    )

    /** Online shops that take orders only at some hours (minutes of the day). The rest take orders all day. */
    val onlineHours: Map<String, IntRange> = mapOf("kirimcepat" to (7 * 60 until 22 * 60))

    /** A short line about each online shop. */
    val blurb: Map<String, String> = mapOf(
        "senjamart" to "Belanja harian diantar ke rumah",
        "kirimcepat" to "Makanan hangat dari dapur kota",
        "gadgetku" to "Konsol, buku, dan tiket. Tiba besok",
        "toko_bunga" to "Bu Melati menyapa dari balik ember bunga: \"Mau untuk siapa? Tiap bunga punya artinya, ketuk saja untuk tahu.\"",
    )

    /** A clue shown on a locked online shop. */
    val lockedHint: Map<String, String> = mapOf("gadgetku" to "Bima tahu toko gawai yang bagus. Ngobrol dengannya dulu.")

    /** Next-day deliveries arrive at this time. */
    const val NEXT_DAY_AT = 10 * 60

    fun item(id: String): Item? = items.firstOrNull { it.id == id }
    fun shop(id: String): Shop? = shops.firstOrNull { it.id == id }
}
