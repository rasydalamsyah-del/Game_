package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Say

/**
 * Romance: getting close to, dating and marrying an adult of the other gender.
 *
 * Safety: only adults (18+), never family, never campus staff or lecturers, never
 * someone much older. Everything stays sweet and wholesome: walks, talks, holding hands, a
 * confession and a proposal with a ring. The rule reads Contact fields, so a new
 * character fits in without changes here.
 *
 * Stages: Kenal -> Teman (closeness 2) -> Dekat (5) -> Pacaran (a confession that
 * is accepted) -> Tunangan (a proposal with a ring). The wedding is told in the
 * epilogue. Closeness is the person's World.vars value (for Aira, Content.closeness);
 * it rises with gifts, replies and dates and falls when someone is ignored.
 */
object Romance {

    enum class Stage(val label: String) { KENAL("Kenal"), TEMAN("Teman"), DEKAT("Dekat"), PACARAN("Pacaran"), TUNANGAN("Tunangan") }

    const val TEMAN_AT = 2
    const val DEKAT_AT = 5
    /** A confession is offered at Dekat and accepted from this closeness; below it, it is gently declined. */
    const val CONFESS_OK = 6
    /** Closeness a proposal needs (for Aira the story's own [Content.CLOSE_FOLLOW]). */
    const val PROPOSE_AT = 8
    /** Days without doing anything together before closeness starts to fall. */
    const val IGNORE_DAYS = 3
    /** Minutes a date (or the proposal) takes, on top of the trip. */
    const val DATE_MINUTES = 90
    /** No date starts at or after this time (22.00). */
    const val LAST_DATE = 22 * 60
    const val RING = "cincin"

    /** Aira's visits home after she moves (AiraJauh and the later chats): the flag that sets one, and its days. */
    val AIRA_VISITS = listOf("aira_bukit_siang" to 115..118, "aira_kunjung_s3" to 396..399, "aira_kunjung_t3" to 816..819, "aira_kunjung_t4" to 975..978)

    /** The player's age, for the age-gap rule (the player is a first-year university student). */
    const val PLAYER_AGE = 18
    /** No romance with someone this many years older or younger than the player (keeps out staff and lecturers). */
    const val MAX_AGE_GAP = 4
    /** Never romanceable whatever their fields say: authority figures. */
    /** Staff and lecturers: never, whatever their age. */
    private val never = setOf("harun", "seno")

    /** Places each person loves to go to: a date there brings you one step closer still. */
    val likes: Map<String, List<String>> = mapOf(
        "aira" to listOf("bukit", "pantai", "taman", "kafe", "sekolah", "toko_bunga"),
        "dita" to listOf("kafe", "bioskop", "mall"),
        "bima" to listOf("lapangan", "gym", "taman", "bioskop"),
    )

    /** Places nobody is asked out to. */
    internal val noDate = setOf("rumah", "kantor", "rumah_sakit", "masjid", "gereja", "stasiun", "minimarket")

    // ------------------------------------------------------------ who

    /** The lead is always the other gender from the player (Aira, or Arya for a female player). */
    fun genderOf(w: World, c: Contact): String =
        if (c.id == "aira") (if (w.playerGender == "P") "L" else "P") else c.gender

    /** Whether [id] can ever be romanced: an adult of the other gender, not family, not much older, not campus staff. */
    fun canRomance(w: World, id: String): Boolean {
        // Only the people with a chat of their own: never a group, never someone met only in one.
        val c = Content.contacts.firstOrNull { it.id == id } ?: return false
        if (c.id in never || c.family || c.age < 18) return false
        if (kotlin.math.abs(c.age - PLAYER_AGE) > MAX_AGE_GAP) return false
        return genderOf(w, c) != w.playerGender
    }

    /** Romanceable and already in your phone. */
    fun available(w: World, id: String): Boolean = canRomance(w, id) && Unlocks.contactOpen(w, id)

    fun name(id: String): String = Content.contact(id)?.name ?: id

    /** How close you are to [id] (Aira's counts her gift and the treat, as the story does). */
    fun points(w: World, id: String): Int = if (id == "aira") Content.closeness(w) else w.v(id)

    fun liked(id: String, place: String): Boolean = place in likes[id].orEmpty()

    /** Where you stand with [id], or null for someone who can't be romanced. */
    fun stage(w: World, id: String): Stage? {
        if (!canRomance(w, id)) return null
        when (w.romance[id]) { "tunangan" -> return Stage.TUNANGAN; "pacaran" -> return Stage.PACARAN }
        val p = points(w, id)
        return when { p >= DEKAT_AT -> Stage.DEKAT; p >= TEMAN_AT -> Stage.TEMAN; else -> Stage.KENAL }
    }

    /** The one person you are dating or engaged to, if any. */
    fun partner(w: World): String? = w.romance.keys.firstOrNull { canRomance(w, it) }

    fun engagedTo(w: World): String? = w.romance.entries.firstOrNull { it.value == "tunangan" && canRomance(w, it.key) }?.key

    /** One line for the profile page: the stage and what you can do next. Null for someone who can't be romanced. */
    fun statusLine(w: World, id: String): String? {
        if (!available(w, id)) return null
        val st = stage(w, id) ?: return null
        val p = points(w, id)
        val other = partner(w)?.takeIf { it != id }
        val line = when (st) {
            Stage.TUNANGAN -> "Tunangan · kalian akan menikah"
            Stage.PACARAN -> when {
                p < PROPOSE_AT -> "Pacaran · ajak kencan supaya makin dekat"
                (w.bag[RING] ?: 0) <= 0 -> "Pacaran · cari cincin di Mal untuk melamar"
                else -> "Pacaran · kamu bisa melamar lewat Ajak"
            }
            Stage.DEKAT -> when {
                other != null -> "Dekat"
                p < CONFESS_OK -> "Dekat · sedikit lagi sebelum kamu bisa menyatakan perasaan"
                else -> "Dekat · kamu bisa menyatakan perasaan"
            }
            Stage.TEMAN -> "Teman · ajak jalan supaya makin dekat"
            Stage.KENAL -> "Kenal · ngobrol dan ajak jalan"
        }
        return if (st >= Stage.TEMAN && courting(w, id) && w.day - lastTouchDay(w, id) >= IGNORE_DAYS) "$line · lama tidak kamu sapa" else line
    }

    // ------------------------------------------------------------ touch and decay

    /** Remember that you and [id] did something together today. */
    fun touch(w: World, id: String) {
        if (Content.contact(id) != null) w.lastTouch[id] = w.day
    }

    /** A scene counts as time together with everyone it names. */
    fun touchScene(w: World, s: Scene) {
        val words = ArrayList<String>()
        fun walk(lines: List<Line>) {
            for (l in lines) when (l) {
                is Line.Say -> { words += l.who; words += l.text }
                is Line.Choose -> l.options.forEach { walk(it.then) }
                is Line.Do -> Unit
            }
        }
        walk(s.lines)
        for (c in Content.contacts) if (words.any { it.contains(c.name) }) touch(w, c.id)
    }

    /** The last day you and [id] did something together: chats, gifts, photos, dates, calls, scenes. */
    fun lastTouchDay(w: World, id: String): Int {
        var d = maxOf(1, w.lastTouch[id] ?: 0)
        for (s in w.sent) if (s.thread == id && s.day > d) d = s.day
        // The lead writes to you nearly every day as the story goes; her story beats count too.
        if (id == "aira") for (b in Content.beats) if (b.thread == id) w.deliveredDay[b.id]?.let { if (it > d) d = it }
        return d
    }

    /**
     * Whether you have started courting [id]: a date (even one they turned down),
     * a confession, or being together. Only then does ignoring them hurt; the story's
     * own closeness (what the endings need) is never worn down for a player who
     * never asked anyone out.
     */
    fun courting(w: World, id: String): Boolean =
        w.romance[id] != null || listOf("kencan:", "tolak:", "jadian:").any { (it + id) in w.romanceLog }

    /**
     * Each morning: someone romanceable at Teman or closer whom you are courting and
     * haven't been in touch with for [IGNORE_DAYS] full days loses one point (never
     * below 0), and tells you so at most once every three days. Called from Engine.sleep.
     */
    fun nightly(e: Engine) {
        val w = e.w
        for (c in Content.contacts) {
            if (!available(w, c.id)) continue
            val st = stage(w, c.id) ?: continue
            if (st < Stage.TEMAN || !courting(w, c.id)) continue
            if (w.day - lastTouchDay(w, c.id) <= IGNORE_DAYS) continue
            if (w.romanceLog["pudar:" + c.id] == w.day || w.v(c.id) <= 0) continue
            w.vars[c.id] = w.v(c.id) - 1
            w.romanceLog["pudar:" + c.id] = w.day
            val told = w.romanceLog["lupa:" + c.id]
            if (told == null || w.day - told >= 3) {
                w.romanceLog["lupa:" + c.id] = w.day
                e.notify("chat", c.name, "${c.name} merasa dilupakan. Sapa lewat chat atau ajak jalan.", c.id)
            }
        }
    }

    // ------------------------------------------------------------ the festival and the epilogue

    /** Lines for the last night at the hill, after what the week brought back. */
    fun festivalLines(w: World): List<Line> {
        val p = partner(w) ?: return emptyList()
        val lead = name("aira")
        if (p == "aira") return if (w.romance[p] == "tunangan")
            listOf(Say("", "Cincin darimu berkilau di jari $lead, tertimpa cahaya lentera."), Say(lead, "Tunanganku datang tepat waktu.", Mood.SENYUM))
        else listOf(Say("", "$lead menggenggam tanganmu erat. Malam ini kalian datang sebagai sepasang kekasih."))
        return listOf(Say(lead, "Salam buat ${name(p)} ya. Aku ikut senang kalian bersama.", Mood.SENYUM))
    }

    /** Following Aira to the harbour town isn't offered while you are with someone else. */
    fun festivalFollowOk(w: World): Boolean = partner(w).let { it == null || it == "aira" }

    /** The epilogue lines about love: dating on, or the wedding a few months later. */
    fun epilogue(w: World): List<String> {
        val p = partner(w) ?: return emptyList()
        val n = name(p)
        val engaged = w.romance[p] == "tunangan"
        if (p == "aira") return listOf(when {
            engaged && w.ending == "susul" -> "Kalian bertunangan. Semester depan kamu menyusul ke Kota Pelabuhan, dan kalian mulai membicarakan hari pernikahan."
            engaged && w.ending == "janji" -> "Kalian bertunangan jarak jauh: telepon setiap malam, bertemu setiap purnama. Kalian ingin menikah di Bukit Senja, kelak, di bawah bulan purnama."
            engaged -> "Cincinmu ikut pergi bersama $n. Jaraknya jauh, tapi kalian sudah berjanji untuk menikah kelak."
            w.ending == "susul" -> "Kalian berpacaran, dan semester depan kamu menyusul ke Kota Pelabuhan."
            w.ending == "janji" -> "Kalian berpacaran jarak jauh, dan tak pernah melewatkan satu purnama pun."
            else -> "Kalian masih saling mengirim pesan setiap malam, walau jaraknya jauh."
        })
        val place = likes[p]?.firstOrNull()?.let { Content.place(it).name } ?: "Taman Kota"
        return listOf(if (engaged) "Kamu dan $n bertunangan, dan mulai membayangkan pesta sederhana di $place, penuh lampu kecil dan teman-teman."
            else "$n dan kamu masih berpacaran, dan sedang merencanakan liburan pertama berdua.")
    }

    // ------------------------------------------------------------ voices

    private class Voice(
        val yes: String, val love: String, val no: String,
        val confessYes: List<String>, val confessNo: List<String>, val thanks: List<String>,
        val talk: String, val near: String, val sweet: String,
    )

    private fun voice(id: String): Voice = when (id) {
        "aira" -> Voice(
            "Boleh! Aku siap-siap dulu ya. Ketemu di sana", "Ke %s? Itu tempat favoritku!", "Hari ini aku belum bisa. Lain kali ya",
            listOf("Aku juga... sudah lama aku berharap kamu bilang itu.", "Iya. Aku mau."),
            listOf("Makasih sudah jujur. Aku senang, sungguh.", "Tapi beri aku waktu sedikit lagi ya?"),
            listOf("Aku yang makasih. Hari ini indah."),
            "Aku suka tempat yang tenang begini. Bisa ngobrol tanpa buru-buru.",
            "Entah kenapa, aku selalu nyaman kalau jalan sama kamu.",
            "Aku senang kita begini. Pelan-pelan, tapi pasti.")
        "dita" -> Voice(
            "Wah, ayo! Aku beresin mejaku dulu", "%s? Pas banget, aku lagi pengen ke sana", "Duh, kerjaanku numpuk. Lain kali ya",
            listOf("Serius? ...Aku sudah menebak dari minggu lalu, tahu.", "Iya, aku mau. Tapi jangan bilang anak TU dulu ya"),
            listOf("Aku tersanjung. Tapi kita pelan-pelan dulu ya?"),
            listOf("Seru! Besok di kampus jangan senyum-senyum sendiri ya"),
            "Akhirnya keluar kampus juga. Kepalaku butuh udara segar.",
            "Kamu tahu nggak? Ngobrol sama kamu itu bagian favoritku tiap hari.",
            "Rasanya aneh tapi menyenangkan, punya seseorang yang selalu kutunggu kabarnya.")
        "bima" -> Voice(
            "Gas! Aku jemput ya", "%s?! Kamu tahu aja tempat kesukaanku", "Aduh, aku lagi latihan. Lain kali ya",
            listOf("Hah? Serius??", "...Aku juga. Dari dulu. Iya, ayo kita jalani."),
            listOf("Aku kaget. Kasih aku waktu mikir ya?"),
            listOf("Seru banget hari ini. Kapan-kapan lagi ya"),
            "Udah lama kita nggak jalan cuma berdua begini.",
            "Kamu tahu? Kalau lagi sama kamu, aku jadi lupa capek.",
            "Aku nggak jago ngomong manis. Tapi aku senang kamu ada.")
        else -> Voice(
            "Boleh! Ketemu di sana ya", "%s? Aku suka tempat itu!", "Hari ini belum bisa. Lain kali ya",
            listOf("Aku juga merasakan hal yang sama.", "Iya, aku mau."),
            listOf("Makasih sudah jujur. Beri aku waktu sedikit lagi ya?"),
            listOf("Makasih untuk hari ini. Seru!"),
            "Senang bisa jalan santai begini.", "Aku nyaman kalau sama kamu.", "Aku senang kita bersama.")
    }

    private val flavour = mapOf(
        "bukit" to "Langit di atas kota berwarna jingga keunguan.",
        "pantai" to "Ombak tenang menyapu pasir yang hangat.",
        "taman" to "Angin menggoyang daun-daun pohon tua.",
        "kafe" to "Lampu gantung kuning membuat semuanya terasa hangat.",
        "sekolah" to "Ayunan tua di halaman masih berdecit pelan.",
        "toko_bunga" to "Wangi melati memenuhi udara.",
        "bioskop" to "Poster film baru terpasang di dinding lobi.",
        "mall" to "Lantai kaca memantulkan lampu-lampu toko.",
        "lapangan" to "Orang-orang berlari santai mengelilingi lapangan.",
        "gym" to "Musik berdentum dari pengeras suara.",
        "pasar" to "Lampu lapak berkelip di mana-mana.",
        "warung" to "Bu Sri menyapa kalian dari balik etalase.",
    )

    /** The date scene: a few lines, then one choice of two warm options (+1 each). */
    private fun <T> pickOf(i: Int, xs: List<T>): T = xs[i.mod(xs.size)]

    /** What each person loves talking about, for the answer on a date that suits them. */
    private val HOBBY = mapOf("aira" to "langit dan bintang", "bima" to "futsal", "dita" to "rencana kariernya", "nayla" to "gambar-gambarnya",
        "salsa" to "fotografi", "reza" to "lagu yang sedang ia pelajari", "putri" to "buku yang sedang ia baca", "gilang" to "pertandingan futsal",
        "fikri" to "kegiatan himpunan", "wulan" to "tanaman", "damar" to "mesin motor", "sekar" to "Kota Pelabuhan", "yoga" to "komputer")

    internal fun dateScene(w: World, id: String, place: Place, propose: Boolean): Scene {
        val n = name(id)
        val v = voice(id)
        val st = stage(w, id) ?: Stage.KENAL
        val plus = listOf(Effect.Var(id, 1))
        val lines = ArrayList<Line>()
        lines += Say("", "Kamu dan $n tiba di ${place.name}. " + (flavour[place.id] ?: ""))
        if (propose) {
            lines += Say("", "Kotak kecil di sakumu terasa berat sekali.")
            lines += Say(n, "Kamu kok diam saja dari tadi? Ada apa?")
            lines += Choose(listOf(
                Option("Berlutut dan membuka kotak cincin", plus, listOf(
                    Say("", "Kamu berlutut dan membuka kotak kecil itu. \"Maukah kamu menikah denganku?\""),
                    Say(n, "...Iya. Iya, aku mau!", Mood.SENYUM))),
                Option("Menggenggam tangannya dan bertanya pelan", plus, listOf(
                    Say("", "Kamu menggenggam tangannya dan bertanya pelan, \"Mau menikah denganku?\""),
                    Say(n, "Aku kira kamu nggak akan pernah tanya. Iya, aku mau.", Mood.SENYUM))),
            ))
            lines += Say("", "$n memakai cincin itu dan tersenyum lebar. Kalian resmi bertunangan.")
        } else {
            lines += Say(n, if (liked(id, place.id)) v.love.format(place.name) else v.talk)
            // What they say depends on how often you've gone out and where you went last time.
            val count = w.romanceLog["jumlah:$id"] ?: 0
            val lastPlace = w.romanceLog["tempat:$id"]?.let { Content.places.getOrNull(it) }
            val opener = when {
                count == 0 -> "Makasih sudah ngajak. Rasanya sudah lama kita nggak ngobrol santai begini."
                lastPlace != null && lastPlace.id != place.id -> "Kemarin kita ke ${lastPlace.name}, sekarang ${place.name} ya. Aku suka gantian begini."
                lastPlace != null -> "${place.name} lagi? Hehe, nggak apa-apa. Aku nggak bosan."
                else -> "Makasih sudah ngajak lagi."
            }
            // One answer suits who they are (their hobby, from Kontak), the other is just pleasant: you learn the person.
            val hobby = HOBBY[id]
            val fits = Option(if (hobby != null) "Bertanya soal $hobby" else "Bertanya soal kesukaannya", plus, listOf(Say(n, if (hobby != null) "Kamu mau dengar soal $hobby? Sini, aku ceritakan..." else "Kamu mau dengar? Oke, dari mana ya mulainya...", Mood.SENYUM)))
            lines += when (st) {
                Stage.KENAL, Stage.TEMAN -> listOf(
                    Say(n, opener),
                    Choose(listOf(fits, pickOf(count, listOf(
                        Option("Mengobrol soal kuliah", emptyList(), listOf(Say(n, "Iya, minggu ini padat sekali."))),
                        Option("Membelikan minuman hangat", emptyList(), listOf(Say(n, "Makasih. Lain kali gantian aku ya."))),
                        Option("Mengomentari cuaca", emptyList(), listOf(Say(n, "Hehe, iya. Semoga nggak hujan."))),
                    ))).let { if (count % 2 == 0) it else it.reversed() }))
                Stage.DEKAT -> listOf(
                    Say(n, if (count % 2 == 0) v.near else opener),
                    Choose(listOf(fits, pickOf(count, listOf(
                        Option("Berjalan pelan di sampingnya", emptyList(), listOf(Say(n, "Kita jalan pelan-pelan saja ya. Aku nggak buru-buru."))),
                        Option("Memotretnya diam-diam", emptyList(), listOf(Say(n, "Eh, kamu motret aku ya? ...Simpan saja deh."))),
                    ))).let { if (count % 2 == 0) it else it.reversed() }))
                else -> listOf(
                    Say(n, v.sweet),
                    Choose(listOf(
                        Option("Menggenggam tangannya", plus, listOf(Say("", "$n membalas genggamanmu tanpa berkata apa-apa."))),
                        Option("Bilang kamu senang ada dia", plus, listOf(Say(n, "Aku juga. Senang sekali."))),
                    )))
            }
            lines += Say("", "Waktu berlalu cepat. Kalian pulang dengan hati hangat.")
        }
        val fx = ArrayList<Effect>()
        if (liked(id, place.id)) fx += Effect.Var(id, 1)
        fx += Effect.Need(Needs.WARAS, 10)
        val title = when {
            propose -> "Lamaran"
            st >= Stage.PACARAN -> "Kencan"
            st == Stage.DEKAT -> "Jalan berdua"
            else -> "Jalan bareng"
        }
        return Scene((if (propose) "lamar:" else "kencan:") + id + ":" + place.id, "$title · ${place.name}", Cond.ALWAYS, lines, fx)
    }

    internal fun voiceYes(id: String, place: Place) = if (liked(id, place.id)) voice(id).love.format(place.name) else voice(id).yes
    internal fun voiceNo(id: String) = voice(id).no
    internal fun voiceConfess(id: String, ok: Boolean) = if (ok) voice(id).confessYes else voice(id).confessNo
    internal fun voiceThanks(id: String) = voice(id).thanks
}

/** What a romance action did, with a short message for the player. */
data class DateResult(val ok: Boolean, val accepted: Boolean, val message: String, val scene: Scene? = null, val then: Scene? = null)

private fun Engine.chatLine(id: String, mine: String, answer: List<String>) {
    w.sent += SentPhoto(id, -1, beats(id).size, w.clock, answer, w.day, mine)
}

// ------------------------------------------------------------------ dates

/** Places you could ask [id] out to right now: open, unlocked, nothing else happening there. Liked ones first. */
fun Engine.datePlaces(id: String): List<Place> {
    if (!Romance.available(w, id)) return emptyList()
    return Content.places.filter { p ->
        p.id !in Romance.noDate && placeOpen(p) && sceneAt(p.id) == null
    }.sortedBy { if (Romance.liked(id, it.id)) 0 else 1 }
}

/** True on a work day (Monday to Friday). Day 1 is a Saturday. */
fun workDay(day: Int): Boolean = (day - 1) % 7 in 2..6

/**
 * Why [id] can't go out right now because of their own day or the story: at work, busy with what
 * the story has them doing, or already meeting you later today. Null when they are free.
 */
fun Engine.busyFor(id: String): String? {
    val n = Romance.name(id)
    val m = w.minutes
    // Already meeting you later today in the story: that comes first.
    calendarFor(w.day).firstOrNull { n in it.title && it.minutes + 60 > m && it.minutes - m < 10 * 60 }?.let {
        return "Kalian sudah janjian jam ${it.time}: ${it.title.substringBefore(" (")}. Tunggu sampai saat itu."
    }
    if (w.day == World.LAST_DAY) return "Hari ini purnama. $n menunggumu di festival nanti malam."
    when (id) {
        "aira" -> {
            // After the festival Aira lives in Kota Pelabuhan: only on the days she comes back (AiraJauh visits),
            // or when you moved there too, can you go out together.
            if (w.day > World.LAST_DAY && !w.has("pindah_pelabuhan") && Romance.AIRA_VISITS.none { (f, r) -> w.has(f) && w.day in r })
                return "Aira sekarang tinggal di Kota Pelabuhan. Telepon dia, atau tunggu dia pulang saat libur."
            if (w.day == 1 && "bukit_1" !in w.doneEvents) return "Aira menunggumu di Bukit Senja jam 7 malam."
            if (m < 10 * 60) return "Pagi begini Aira masih sibuk berkemas. Ajak lagi nanti siang."
            if (w.day == Days.RAIN && !w.has("bantu_aira") && m < 17 * 60) return "Aira sedang berkemas di rumah, kardusnya banyak sekali hari ini."
            if (w.day == Days.EVE && m < 15 * 60) return "Hari ini barang Aira diangkut truk. Dia sibuk sampai sore."
        }
        "dita" -> if (workDay(w.day) && m < 16 * 60) return "Dita masih di kampus sampai jam 16.00."
        "bima" -> {
            if (w.day == Days.AFTER_RAIN && !w.has("hibur_bima")) return "Bima sedang tidak ingin keluar setelah kabar seleksi tadi."
            if (w.day == Days.TRIAL && m < 19 * 60) return "Hari ini Bima seleksi ulang. Jangan ganggu persiapannya."
            if (workDay(w.day) && m < 15 * 60) return "Bima sedang kerja shift sampai jam 15.00."
        }
    }
    return null
}

/** Why you can't ask [id] out now, or null. */
fun Engine.dateBlocked(id: String): String? {
    if (!Romance.available(w, id)) return "Tidak bisa mengajak ${Romance.name(id)}."
    if (w.ending != null) return "Ceritanya sudah selesai."
    if (w.romanceLog["kencan:$id"] == w.day) return "Kalian sudah jalan bareng hari ini. Besok lagi ya."
    // One invitation a day, whatever the answer was: no asking again and again.
    if (w.romanceLog["ajak:$id"] == w.day) return "Kamu sudah mengajak ${Romance.name(id)} hari ini. Coba lagi besok."
    busyFor(id)?.let { return it }
    // A date takes an hour and a half: too late in the evening and the day would end in the middle of it.
    if (w.minutes >= Romance.LAST_DATE) return "Sudah terlalu malam untuk jalan. Ajak besok ya."
    if (pendingReply(id) != null) return "Balas dulu pesan ${Romance.name(id)}."
    return null
}

fun Engine.canPropose(id: String): Boolean =
    Romance.stage(w, id) == Romance.Stage.PACARAN && Romance.points(w, id) >= Romance.PROPOSE_AT && (w.bag[Romance.RING] ?: 0) > 0

/**
 * Ask [id] out to [placeId] (or, with [propose], to the place where you'll propose).
 * They answer in the chat. When they say yes you travel there at once and the
 * returned scene plays; call [finishDate] when it ends. [DateResult.then] is a
 * story scene that became due at the place, to play after the date.
 */
fun Engine.invite(id: String, placeId: String, propose: Boolean = false): DateResult {
    dateBlocked(id)?.let { return DateResult(false, false, it) }
    val place = Content.places.firstOrNull { it.id == placeId } ?: return DateResult(false, false, "Tempat tidak dikenal.")
    if (place !in datePlaces(id)) return DateResult(false, false, "${place.name} tidak bisa dikunjungi sekarang.")
    travelBlocked(placeId)?.let { return DateResult(false, false, it) }
    if (propose && !canPropose(id)) return DateResult(false, false, "Belum waktunya melamar.")
    val n = Romance.name(id)
    w.romanceLog["ajak:$id"] = w.day
    val ask = if (propose) "Bisa ketemu di ${place.name} sekarang? Ada yang mau aku bilang" else "Mau jalan ke ${place.name} sekarang?"
    if (Romance.points(w, id) < 1) {
        chatLine(id, ask, listOf(Romance.voiceNo(id)))
        Romance.touch(w, id)
        refresh()
        return DateResult(true, false, "$n belum bisa. Coba lagi setelah kalian lebih akrab.")
    }
    chatLine(id, ask, listOf(Romance.voiceYes(id, place)))
    w.romanceLog["kencan:$id"] = w.day
    Romance.touch(w, id)
    val story = travel(placeId)
    val scene = Romance.dateScene(w, id, place, propose)
    return DateResult(true, true, "$n setuju. Kalian berangkat ke ${place.name}.", scene, story)
}

/** After the date scene: the place bonus, time passes, a proposal gives the ring, and a thank-you in the chat. */
fun Engine.finishDate(scene: Scene) {
    val parts = scene.id.split(":")
    if (parts.size < 3 || (parts[0] != "kencan" && parts[0] != "lamar")) return
    val id = parts[1]
    if (w.romanceLog["selesai:$id"] == w.day) return
    w.romanceLog["selesai:$id"] = w.day
    // Remembered for the next date's opening line ("Kemarin kita ke Kafe, sekarang Pantai ya").
    w.romanceLog["jumlah:$id"] = (w.romanceLog["jumlah:$id"] ?: 0) + 1
    Content.places.indexOfFirst { it.id == parts[2] }.takeIf { it >= 0 }?.let { w.romanceLog["tempat:$id"] = it }
    apply(scene.effects)
    if (parts[0] == "lamar" && Romance.stage(w, id) == Romance.Stage.PACARAN && (w.bag[Romance.RING] ?: 0) > 0) {
        apply(listOf(Effect.Item(Romance.RING, -1)))
        w.romance[id] = "tunangan"
        w.romanceLog["tunangan:$id"] = w.day
        notify("chat", "Bertunangan", "Kamu dan ${Romance.name(id)} bertunangan", id)
    }
    Campus.raise(w, Campus.SOSIAL, 3)
    advance(Romance.DATE_MINUTES)
    Romance.touch(w, id)
    chatLine(id, "Makasih untuk hari ini ya", Romance.voiceThanks(id))
    refresh()
}

// ------------------------------------------------------------ confession

/**
 * Whether "Nyatakan perasaan" is offered for [id]: Dekat and close enough to be accepted
 * ([Romance.CONFESS_OK], the same line the profile's "sedikit lagi" counts to), nobody else,
 * not declined today.
 */
fun Engine.canConfess(id: String): Boolean {
    if (!Romance.available(w, id) || w.ending != null) return false
    if (Romance.stage(w, id) != Romance.Stage.DEKAT || Romance.partner(w) != null) return false
    if (Romance.points(w, id) < Romance.CONFESS_OK) return false
    val no = w.romanceLog["tolak:$id"]
    return no == null || w.day > no
}

/**
 * Tell [id] how you feel, in the chat. Accepted from [Romance.CONFESS_OK]; else it is
 * gently declined, closeness -1, and you can try again from the next day.
 */
fun Engine.confess(id: String): DateResult {
    if (!canConfess(id)) return DateResult(false, false, "Belum saatnya menyatakan perasaan.")
    val n = Romance.name(id)
    // Close is not enough: someone who doesn't trust you says no (Percaya.kt).
    val ok = Romance.points(w, id) >= Romance.CONFESS_OK && Percaya.trust(w, id) >= Percaya.CONFESS_MIN
    Romance.touch(w, id)
    chatLine(id, "Aku mau jujur. Aku suka kamu. Mau jadi pacarku?", Romance.voiceConfess(id, ok))
    val msg = if (ok) {
        w.romance[id] = "pacaran"
        w.romanceLog["jadian:$id"] = w.day
        "Kamu dan $n resmi berpacaran"
    } else {
        w.vars[id] = w.v(id) - 1
        w.romanceLog["tolak:$id"] = w.day
        if (Percaya.trust(w, id) < Percaya.CONFESS_MIN) "$n belum bisa percaya padamu. Jujurlah dulu, lalu coba lagi" else "$n butuh waktu. Dekati lagi, lalu coba besok"
    }
    refresh()
    return DateResult(true, ok, msg)
}
