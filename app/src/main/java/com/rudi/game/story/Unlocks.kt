package com.rudi.game.story

/**
 * What the phone has at the start of the story, and what opens later. The story
 * starts small: a few apps and the people you already know. The rest opens in
 * chats, when someone shares a number, mentions a place or tells you about an app
 * (see the Effect.Unlock effects in Content and the beats in [beats]).
 *
 * Keys are "app:<id>", "contact:<id>", "place:<id>", "job:<id>", "shop:<id>".
 * Only what is listed here is locked; anything new that isn't listed is open.
 */
object Unlocks {

    /** Apps on the home screen from the first minute. */
    val startApps = setOf("chat", "phone", "calendar", "map", "memo", "camera", "gallery", "settings", "work")

    /** Apps that appear during the story, and the moment that opens each. */
    val lockedApps = linkedMapOf(
        "pay" to "Ibu mengirim uang jajan lewat chat (hari 2)",
        "mail" to "Pak Harun mengirim format laporan lewat surel (hari 2)",
        "news" to "Aira bertanya soal berita festival (hari 2)",
        "weather" to "Ibu mengingatkan soal hujan (hari 2)",
        "music" to "Bima mengirim lagu penyemangat (hari 2)",
        "web" to "Bima bercerita soal Forum Warga (hari 2)",
        "route" to "Setelah malam pertama di Bukit Senja",
        "belanja" to "Ibu menyarankan pesan makan lewat Belanja (hari 2)",
        "bag" to "Saat pertama kali punya barang",
        Social.APP to "Aira mengajakmu follow di Jendela (hari 2)",
    )

    /** People whose number you already have. */
    val startContacts = setOf("aira", "bima", "ibu", "harun")
    /** People you meet later: someone else shares their number in a chat. */
    val lockedContacts = setOf("dita", "grup_kantor", "grup_sd")

    /** Jobs that open when someone asks for them. */
    val lockedJobs = setOf("presentasi", "lembur")

    /** Display names of apps, for the "Terbuka" notice (the phone's own names). */
    val appNames = mapOf(
        "pay" to "Pay", "mail" to "Surel", "news" to "Berita", "weather" to "Cuaca", "music" to "Musik",
        "web" to "Jelajah", "route" to "Rute", "belanja" to "Belanja", "bag" to "Tas", Social.APP to Social.NAME,
        "chat" to "ChatApp", "phone" to "Telepon", "calendar" to "Kalender", "map" to "Peta", "memo" to "Memo",
        "camera" to "Kamera", "gallery" to "Galeri", "settings" to "Pengaturan", "work" to "Kerja",
    )

    fun appOpen(w: World, id: String): Boolean = id !in lockedApps || "app:$id" in w.unlocked
    fun contactOpen(w: World, id: String): Boolean = id !in lockedContacts || "contact:$id" in w.unlocked
    fun jobOpen(w: World, id: String): Boolean = id !in lockedJobs || "job:$id" in w.unlocked

    /** Contacts you have the number of, in the usual order. */
    fun contacts(w: World): List<Contact> = Content.contacts.filter { contactOpen(w, it.id) }

    /** Opens that follow from the state itself rather than from a chat. */
    fun auto(e: Engine) {
        val w = e.w
        if (w.bag.values.any { it > 0 }) e.unlock("app:bag")
        // Games saved before things could be locked: keep what they already reached.
        if ("bukit_1" in w.doneEvents) e.unlock("app:route")
        if (w.has("bantu_dita")) e.unlock("job:presentasi")
        if ("dita_1" in w.delivered) e.unlock("contact:dita")
    }

    /** The words of the "Terbuka" notice for [key]. */
    fun label(key: String): String {
        val kind = key.substringBefore(":")
        val id = key.substringAfter(":")
        return when (kind) {
            "contact" -> "Kontak baru: " + (Content.contact(id)?.name ?: id)
            "place" -> "Tempat baru di Peta: " + (Content.places.firstOrNull { it.id == id }?.name ?: id.replaceFirstChar { it.uppercase() })
            "app" -> "Aplikasi baru: " + (appNames[id] ?: id)
            "job" -> "Pekerjaan baru di Kerja: " + (Content.jobs.firstOrNull { it.id == id }?.title ?: id)
            "shop" -> "Toko baru: " + (Catalog.shop(id)?.name ?: id.replaceFirstChar { it.uppercase() })
            else -> "Sesuatu yang baru terbuka"
        }
    }

    private fun d(day: Int, vararg slots: Slot) = Cond(dayFrom = day, slots = slots.toSet())

    /**
     * Short chat beats whose job is to open things. None asks a question, so they
     * never hold up a conversation. Their conditions are open-ended (from a day on)
     * so a skipped evening still delivers them the next time the phone looks.
     */
    val beats = listOf(
        // Day 1 evening: Pak Harun introduces Dita. If the evening was skipped, the next morning.
        Beat("harun_dita", "harun", Cond(dayFrom = 1, slots = setOf(Slot.MALAM), none = setOf("kenal_dita")), listOf(
            Msg(false, "Satu lagi. Mulai minggu ini kamu satu tim dengan Dita."),
            Msg(false, "Ini nomor Dita, rekan satu timmu: 0857-1212-3434. Tolong saling bantu ya."),
        ), effects = listOf(flag("kenal_dita"), unlock("contact:dita"))),
        Beat("harun_dita2", "harun", Cond(dayFrom = 2, none = setOf("kenal_dita")), listOf(
            Msg(false, "Kemarin saya lupa. Mulai minggu ini kamu satu tim dengan Dita."),
            Msg(false, "Ini nomor Dita, rekan satu timmu: 0857-1212-3434. Tolong saling bantu ya."),
        ), effects = listOf(flag("kenal_dita"), unlock("contact:dita"))),

        // Day 2 morning: the apps of an ordinary day.
        Beat("ibu_uang", "ibu", d(2), listOf(
            Msg(false, "Nak, Ibu kirim sedikit uang jajan ya. Sudah masuk ke Pay."),
            Msg(false, "Kalau malas masak, pesan makan lewat Belanja saja. Jangan sampai telat makan."),
        ), effects = listOf(unlock("app:pay"), unlock("app:belanja"), Effect.Money(50_000, "Kiriman dari Ibu"))),
        Beat("harun_surel", "harun", d(2), listOf(
            Msg(false, "Pagi. Format laporan yang baru saya kirim lewat surel, cek aplikasi Surel ya."),
            Msg(false, "Kalau butuh tambahan, sore hari ada lembur input data di kantor."),
        ), effects = listOf(unlock("app:mail"), unlock("job:lembur"))),
        Beat("bima_lagu", "bima", d(2), listOf(
            Msg(false, "Bro, dengerin lagu ini biar semangat. Udah aku kirim ke aplikasi Musik-mu"),
        ), effects = listOf(unlock("app:music"))),
        Beat("bima_forum", "bima", d(2, Slot.SIANG, Slot.SORE, Slot.MALAM), listOf(
            Msg(false, "Eh, Forum Warga lagi rame bahas festival lentera. Buka aja di Jelajah, forum.sj"),
        ), effects = listOf(unlock("app:web"))),
        Beat("ibu_hujan", "ibu", d(2, Slot.SORE, Slot.MALAM), listOf(
            Msg(false, "Ibu lihat di Cuaca, besok hujan seharian. Bawa payung ya, Nak."),
        ), effects = listOf(unlock("app:weather"))),

        // Places, mentioned in passing.
        Beat("bima_gym", "bima", d(2, Slot.SORE, Slot.MALAM), listOf(
            Msg(false, "Btw aku baru daftar gym dekat taman. Kapan-kapan ikut, biar refleks kiper makin tajam"),
        ), effects = listOf(unlock("place:gym"), flag("kenal_gym"))),
        Beat("aira_sekolah", "aira", d(2, Slot.PAGI, Slot.SIANG), listOf(
            Msg(false, "Tadi lewat depan SD kita. Ayunan di halamannya masih ada lho"),
            Msg(false, "Kapan-kapan mampir ke sana yuk, sebelum aku pergi"),
        ), effects = listOf(unlock("place:sekolah"), flag("kenal_sekolah"))),
        Beat("dita_mall", "dita", d(2, Slot.SORE, Slot.MALAM), listOf(
            Msg(false, "Mall baru dekat stasiun sudah buka. Bioskopnya juga, filmnya lagi bagus-bagus"),
        ), effects = listOf(unlock("place:mall"), unlock("place:bioskop"), flag("kenal_mall"))),
        Beat("aira_pantai", "aira", d(3, Slot.SORE, Slot.MALAM), listOf(
            Msg(false, "Aku baru sadar, sudah lama banget nggak ke Pantai Senja"),
            Msg(false, "Sebelum pindah aku pengin ke sana sekali lagi. Lihat ombak sambil makan jagung bakar"),
        ), effects = listOf(unlock("place:pantai"), flag("kenal_pantai"))),
        Beat("bima_gadget", "bima", d(3), listOf(
            Msg(false, "HP-mu itu casingnya udah retak, bro. Di toko Gadgetku lagi diskon, cek deh"),
        ), effects = listOf(unlock("shop:gadgetku"))),
    ) + Social.beats
}
