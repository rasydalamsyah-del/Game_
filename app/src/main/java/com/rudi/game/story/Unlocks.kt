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
        "pay" to "Ibu mengirim uang jajan lewat chat (hari 2 pagi)",
        "mail" to "Pak Harun mengaktifkan surel kampus (hari 2)",
        "news" to "Aira bertanya soal berita festival (hari 2)",
        "weather" to "Ibu menyuruh cek Cuaca (hari 2 pagi)",
        "music" to "Bima mengirim lagu setelah futsal (hari 2 sore)",
        "web" to "Bima membuat grup teman SD dan menyebut Forum Warga (hari 2 malam)",
        "route" to "Setelah malam pertama di Bukit Senja",
        "belanja" to "Ibu menyarankan pesan makan lewat Belanja (hari 2 pagi)",
        "bag" to "Saat pertama kali punya barang",
        Social.APP to "Aira mengajakmu follow di Jendela (hari 2 malam)",
        Campus.APP to "Kak Dita mengirim jadwal kuliahmu (hari 3 pagi)",
    )

    /** People whose number you already have. */
    val startContacts = setOf("aira", "bima", "ibu", "harun")
    /** People you meet later: someone else shares their number in a chat. */
    val lockedContacts = setOf("grup_kkn", "dita", "grup_kantor", "grup_sd", "ayah", "nadia", "damar", "grup_keluarga",
        "wulan", "nayla", "fikri", "gilang", "salsa", "reza", "putri", "seno", "grup_kelompok", "grup_kelas")

    /** Jobs that open when someone asks for them. */
    val lockedJobs = setOf("presentasi", "lembur")

    /** Display names of apps, for the "Terbuka" notice (the phone's own names). */
    val appNames = mapOf(
        "pay" to "Pay", "mail" to "Surel", "news" to "Berita", "weather" to "Cuaca", "music" to "Musik",
        "web" to "Jelajah", "route" to "Rute", "belanja" to "Belanja", "bag" to "Tas", Social.APP to Social.NAME,
        "chat" to "ChatApp", "phone" to "Telepon", "calendar" to "Kalender", "map" to "Peta", "memo" to "Memo",
        "camera" to "Kamera", "gallery" to "Galeri", "settings" to "Pengaturan", "work" to "Kerja", Campus.APP to "Kuliah",
    )

    fun appOpen(w: World, id: String): Boolean = id !in lockedApps || "app:$id" in w.unlocked
    fun contactOpen(w: World, id: String): Boolean = id !in lockedContacts || "contact:$id" in w.unlocked
    fun jobOpen(w: World, id: String): Boolean = (id !in lockedJobs && id !in Lowongan.ids) || "job:$id" in w.unlocked

    /** Contacts you have the number of, in the usual order. */
    fun contacts(w: World): List<Contact> = Content.contacts.filter { contactOpen(w, it.id) }

    /** Opens that follow from the state itself rather than from a chat. */
    fun auto(e: Engine) {
        val w = e.w
        if (w.bag.values.any { it > 0 }) e.unlock("app:bag")
        // Games saved before things could be locked: keep what they already reached.
        if ("bukit_1" in w.doneEvents) e.unlock("app:route")
        if (w.has("bantu_dita")) e.unlock("job:presentasi")
        // A chat that was missed (asleep, or busy past its hour) still opens what it would have opened
        // the next day, so no app, person or place stays locked for good.
        for ((day, keys) in fallback) if (w.day > day) for (k in keys) if (k !in w.unlocked) e.unlock(k)
        // The same for every chat that opens something on one day only (Ayah, Nadia and the family group,
        // Pak Seno, Kelompok 3, the class group, Wulan, KKN): once its last day is over and it never came
        // (you slept, or fainted), what it opens opens anyway, if the story got there.
        for ((b, keys) in openers) {
            if (w.day <= b.cond.dayTo || b.id in w.delivered || keys.all { it in w.unlocked }) continue
            val c = b.cond
            if (!w.flags.containsAll(c.all) || c.none.any { w.has(it) } || (c.minVar != null && w.v(c.minVar.first) < c.minVar.second)) continue
            for (k in keys) if (k !in w.unlocked) e.unlock(k)
        }
    }

    /** Chats with a last day that open something (a contact, app or place), with what they open. */
    private val openers: List<Pair<Beat, List<String>>> by lazy {
        Content.beats.filter { it.cond.dayTo != Int.MAX_VALUE }.mapNotNull { b ->
            val keys = b.effects.filterIsInstance<Effect.Unlock>().map { it.key }
            if (keys.isEmpty()) null else b to keys
        }
    }

    /** What each day's chats open, by day: opened anyway once that day is over. */
    private val fallback = listOf(
        1 to listOf("app:route"),
        2 to listOf("app:pay", "app:belanja", "app:weather", "app:news", "app:mail", "job:lembur", "app:music", "app:web", "app:jendela", "contact:grup_sd"),
        3 to listOf("contact:dita", "contact:grup_kantor", "place:gym", "place:sekolah", "app:kuliah"),
        4 to listOf("place:bioskop", "place:mall"),
        5 to listOf("place:pantai"),
        6 to listOf("shop:gadgetku"),
    )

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

    /** Chats that open things now live in the story chats themselves (ChatWeek1, GroupChats). */
    val beats: List<Beat> = emptyList()
}
