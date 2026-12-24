package com.rudi.game.story

/** Parts of the in-game day. Working and travelling move the clock forward. */
enum class Slot(val label: String, val start: Int) {
    PAGI("Pagi", 7 * 60), SIANG("Siang", 12 * 60), SORE("Sore", 16 * 60), MALAM("Malam", 19 * 60);

    companion object {
        fun of(minutes: Int): Slot = values().last { minutes >= it.start || it == PAGI }
    }
}

/** [count] > 0 marks a monthly summary (World.prune) and says how many payments it holds. */
data class Txn(val day: Int, val minutes: Int, val amount: Long, val label: String, val count: Int = 0)
data class CallRecord(val day: Int, val minutes: Int, val contact: String, val incoming: Boolean, val answered: Boolean)
data class Photo(val id: Int, val day: Int, val minutes: Int, val location: String)
/** A line of a scene as it was shown, for the dialogue log that runs across scenes (SceneView, Log). */
data class Said(val day: Int, val scene: String, val who: String, val text: String)
/** A photo the player sent in a chat, placed after the first [after] delivered beats of that chat. */
/** An online order on its way. */
/** [paid], [pointsUsed] and [pointsEarned] let an order still on its way be cancelled with a full refund. */
data class Order(val id: Int, val item: String, val shop: String, val day: Int, val minutes: Int, var arrived: Boolean = false,
                 val paid: Long = 0, val pointsUsed: Int = 0, val pointsEarned: Int = 0, val qty: Int = 1)
/** [photo] below 0 means a gift instead of a photo, with [note] as what you wrote. */
data class SentPhoto(val thread: String, val photo: Int, val after: Int, val time: String, val reply: List<String>, val day: Int = 0, val note: String = "")
data class Memo(val id: Int, var title: String, var text: String, var day: Int)

/** An in-game phone notification. [app] is the app id to open, [ref] what to show in it. */
data class Note(val id: Int, val app: String, val title: String, val text: String, val ref: String, val day: Int, val minutes: Int, var seen: Boolean = false)

/**
 * The whole game progress. Everything an app shows is read from here, and
 * every action changes it. A save slot is this object written as JSON.
 */
class World {
    var day = 1
    var minutes = START_MINUTES
    var money = START_MONEY
    var location = "rumah"
    var ending: String? = null
    var nextId = 1
    /** The player, chosen on Mulai Baru: a name and "L" (laki-laki) or "P" (perempuan). */
    var playerName = "Raka"
    var playerGender = "L"
    /** Real time spent playing, in milliseconds (counted while the phone screen is open). */
    var playMs = 0L

    val flags = LinkedHashSet<String>()
    val vars = LinkedHashMap<String, Int>()
    /** Chat beat id -> chosen reply index. */
    val choices = LinkedHashMap<String, Int>()
    /** Chat beat id -> clock text when it arrived. */
    val delivered = LinkedHashMap<String, String>()
    /** The day each beat arrived, so an old unanswered question stops holding back new ones. */
    val deliveredDay = LinkedHashMap<String, Int>()
    val readBeats = LinkedHashSet<String>()
    /** How many messages of each chat the player has seen on the chat page (the rest wait there). */
    val seen = LinkedHashMap<String, Int>()
    val doneEvents = LinkedHashSet<String>()   // scenes, calls, one-off events
    val readMail = LinkedHashSet<String>()
    val deletedMail = LinkedHashSet<String>()
    val readNews = LinkedHashSet<String>()
    val jobsDone = LinkedHashMap<String, Int>() // job id + day -> score (0..100)
    val txns = ArrayList<Txn>()
    val calls = ArrayList<CallRecord>()
    val photos = ArrayList<Photo>()
    /** Photos the Gallery shows: a photo deleted there after it was sent or posted stays only where it went. */
    val galleryPhotos: List<Photo> get() = photos.filter { HIDDEN_PHOTO + it.id !in doneEvents }
    val sent = ArrayList<SentPhoto>()
    /** Need bars, 0..100 (see Needs). */
    val needs = LinkedHashMap<String, Int>()
    /** Things opened during the story: "app:pay", "contact:dita", "place:gym", ... */
    val unlocked = LinkedHashSet<String>()
    /** Items in the bag, by id. */
    val bag = LinkedHashMap<String, Int>()
    val orders = ArrayList<Order>()
    var points = 0
    val memos = ArrayList<Memo>()
    /** The last [DIALOG_KEEP] lines shown in scenes, newest last (the Log reaches back into earlier scenes). */
    val dialog = ArrayList<Said>()
    fun said(scene: String, who: String, text: String) {
        dialog += Said(day, scene, who, text)
        if (dialog.size > DIALOG_KEEP) dialog.subList(0, dialog.size - DIALOG_KEEP).clear()
    }
    val notes = ArrayList<Note>()
    /** Mail, news, jobs and reminders already announced with a notification. */
    val announced = LinkedHashSet<String>()
    /** Choices that count (ChoiceMap branch keys) in the order they were made, for the recap card. */
    val picks = LinkedHashSet<String>()
    /** Texts of the scene and call options the player picked (for the choice map). */
    val picked = LinkedHashSet<String>()
    /** Romance (see Romance): the day of the last time you and each person did something together, */
    val lastTouch = LinkedHashMap<String, Int>()
    /** the committed stage with each person ("pacaran" or "tunangan"), */
    val romance = LinkedHashMap<String, String>()
    /** and days of romance events, keyed "<event>:<id>" (dates, declined confessions, notices). */
    val romanceLog = LinkedHashMap<String, Int>()
    /** Jendela (see Social): posts you liked, your comment on a post ([option, stamp, closeness given 0/1]) and your own posts. */
    val socialLiked = LinkedHashSet<String>()
    val socialComments = LinkedHashMap<String, List<Int>>()
    val myPosts = ArrayList<Social.MyPost>()
    /** How things stood when the current day began, for the "Akhir Hari" summary. */
    var startMoney = START_MONEY
    val startVars = LinkedHashMap<String, Int>()
    val startFlags = LinkedHashSet<String>()
    val startEvents = LinkedHashSet<String>()

    /** Remember the current state as the start of the day. */
    fun markDayStart() {
        vars.keys.removeAll { it.startsWith(Needs.FELL) }   // why Kesehatan fell is told per day
        startMoney = money
        startVars.clear(); startVars.putAll(vars)
        startFlags.clear(); startFlags.addAll(flags)
        startEvents.clear(); startEvents.addAll(doneEvents)
    }

    val slot: Slot get() = Slot.of(minutes)
    val clock: String get() = clockText(minutes)

    fun v(name: String): Int = vars[name] ?: 0
    fun has(flag: String) = flag in flags
    /** Every time money came in, those already folded into monthly summaries included. */
    fun paydays(): Int = txns.count { it.amount > 0 && !it.label.startsWith(SUMMARY) } + v(PAYDAYS_MERGED)

    /**
     * Keep the save small over years of play: Pay entries older than [TXN_DAYS] days become two lines
     * per month (money in, money out), notifications already seen and older than [NOTE_DAYS] go, and the day-stamped marks
     * of announcements and daily activities from before yesterday are dropped.
     */
    fun prune() {
        val cut = day - TXN_DAYS
        // Summaries an earlier version wrote one a night ("Ringkasan Maret: uang keluar, 3 transaksi") join in too.
        val legacy = Regex(": uang (masuk|keluar), (\\d+) transaksi$")
        val old = txns.filter { (it.day < cut && !it.label.startsWith(SUMMARY)) || (it.count == 0 && it.label.startsWith(SUMMARY) && legacy.containsMatchIn(it.label)) }
        if (old.isNotEmpty()) {
            txns.removeAll(old.toSet())
            // Money in and money out stay apart, so the history still shows what came in and what went
            // out that month, and the number of paydays is kept for the Achievements card. Each night only
            // a day or two grows old, so they join the month's summary that is already there.
            vars[PAYDAYS_MERGED] = v(PAYDAYS_MERGED) + old.count { it.amount > 0 && !it.label.startsWith(SUMMARY) }
            fun month(d: Int) = Tanggal.of(d).let { it.third * 12 + it.second }
            for (tx in old) {
                if (tx.amount == 0L) continue
                val inn = tx.amount > 0
                val key = month(tx.day)
                val i = txns.indexOfFirst { it.label.startsWith(SUMMARY) && it.count > 0 && (it.amount > 0) == inn && month(it.day) == key }
                val n = legacy.find(tx.label)?.groupValues?.get(2)?.toIntOrNull() ?: 1
                if (i >= 0) txns[i] = txns[i].let { it.copy(amount = it.amount + tx.amount, count = it.count + n) }
                else {
                    var first = tx.day
                    while (first > 1 && month(first - 1) == key) first--
                    val name = Tanggal.MONTHS[Tanggal.of(tx.day).second - 1]
                    txns += Txn(first, if (inn) 0 else 1, tx.amount, "$SUMMARY $name: ${if (inn) "uang masuk" else "uang keluar"}", count = n)
                }
            }
            txns.sortBy { it.day * 1440 + it.minutes }
        }
        notes.removeAll { it.seen && it.day < day - NOTE_DAYS }
        fun stamped(key: String): Int? = Regex("@(\\d+)").find(key)?.groupValues?.get(1)?.toIntOrNull()
            ?: Regex("^(?:cal:|weather:)(\\d+)").find(key)?.groupValues?.get(1)?.toIntOrNull()
        announced.removeAll { k -> stamped(k)?.let { it < day - 2 } == true }
        flags.removeAll { k -> k.startsWith("aksi_") && (stamped(k)?.let { it < day - 1 } == true) }
        flags.removeAll { k -> k.startsWith("puasa_tuntas@") && (stamped(k)?.let { it < day - 40 } == true) }   // a Ramadan's tally, kept past Lebaran
    }

    fun toJson(): String = Json.write(mapOf(
        "v" to 1,
        "day" to day, "minutes" to minutes, "money" to money, "location" to location,
        "ending" to ending, "nextId" to nextId,
        "flags" to flags.toList(), "vars" to vars, "choices" to choices, "delivered" to delivered, "deliveredDay" to deliveredDay,
        "readBeats" to readBeats.toList(), "doneEvents" to doneEvents.toList(),
        "readMail" to readMail.toList(), "deletedMail" to deletedMail.toList(), "readNews" to readNews.toList(),
        "jobsDone" to jobsDone,
        "txns" to txns.map { if (it.count > 0) listOf(it.day, it.minutes, it.amount, it.label, it.count) else listOf(it.day, it.minutes, it.amount, it.label) },
        "calls" to calls.map { listOf(it.day, it.minutes, it.contact, it.incoming, it.answered) },
        "photos" to photos.map { listOf(it.id, it.day, it.minutes, it.location) },
        "needs" to needs, "unlocked" to unlocked.toList(), "bag" to bag, "points" to points,
        "orders" to orders.map { listOf(it.id, it.item, it.shop, it.day, it.minutes, it.arrived, it.paid, it.pointsUsed, it.pointsEarned, it.qty) },
        "sent" to sent.map { listOf(it.thread, it.photo, it.after, it.time, it.reply, it.day, it.note) },
        "memos" to memos.map { listOf(it.id, it.title, it.text, it.day) },
        "dialog" to dialog.map { listOf(it.day, it.scene, it.who, it.text) },
        "notes" to notes.map { listOf(it.id, it.app, it.title, it.text, it.ref, it.day, it.minutes, it.seen) },
        "announced" to announced.toList(),
        "picks" to picks.toList(),
        "picked" to picked.toList(),
        "playerName" to playerName, "playerGender" to playerGender, "seen" to seen,
        "lastTouch" to lastTouch, "romance" to romance, "romanceLog" to romanceLog,
        "socialLiked" to socialLiked.toList(), "socialComments" to socialComments, "myPosts" to Social.writeMine(this),
        "startMoney" to startMoney, "startVars" to startVars, "startFlags" to startFlags.toList(), "startEvents" to startEvents.toList(), "playMs" to playMs,
    ))

    companion object {
        const val START_MINUTES = 18 * 60 + 10
        const val START_MONEY = 150_000L
        const val LAST_DAY = 14
        const val TXN_DAYS = 60
        const val NOTE_DAYS = 30
        const val SUMMARY = "Ringkasan"
        /** Lines the cross-scene Log keeps: about 30 KB in the save. */
        const val DIALOG_KEEP = 200
        /** Paydays folded into monthly summaries by [prune]. */
        const val PAYDAYS_MERGED = "gajian_diringkas"
        /** One study year: two semesters of 140 days. */
        const val YEAR_DAYS = 280
        /** Marks a photo deleted from the Gallery that stays in the chat or post it was sent to ([doneEvents]). */
        const val HIDDEN_PHOTO = "hidden_photo:"

        fun clockText(m: Int): String = String.format("%02d.%02d", (m / 60) % 24, m % 60)

        fun fromJson(text: String): World {
            val w = World()
            val m = runCatching { Json.parse(text).asMap() }.getOrDefault(emptyMap())
            if (m.isEmpty()) return w
            w.day = m["day"].asInt(1); w.minutes = m["minutes"].asInt(START_MINUTES)
            w.money = m["money"].asLong(START_MONEY); w.location = m["location"].asStr("rumah")
            w.ending = m["ending"] as? String; w.nextId = m["nextId"].asInt(1)
            m["flags"].asList().forEach { w.flags += it.asStr() }
            m["vars"].asMap().forEach { (k, x) -> w.vars[k] = x.asInt() }
            m["choices"].asMap().forEach { (k, x) -> w.choices[k] = x.asInt() }
            m["delivered"].asMap().forEach { (k, x) -> w.delivered[k] = x.asStr() }
            m["deliveredDay"].asMap().forEach { (k, x) -> w.deliveredDay[k] = x.asInt() }
            m["readBeats"].asList().forEach { w.readBeats += it.asStr() }
            m["doneEvents"].asList().forEach { w.doneEvents += it.asStr() }
            m["readMail"].asList().forEach { w.readMail += it.asStr() }
            m["deletedMail"].asList().forEach { w.deletedMail += it.asStr() }
            m["readNews"].asList().forEach { w.readNews += it.asStr() }
            m["picked"].asList().forEach { w.picked += it.asStr() }
            (m["playerName"] as? String)?.let { w.playerName = it }
            m["seen"].asMap().forEach { (k, x) -> w.seen[k] = x.asInt() }
            (m["playerGender"] as? String)?.let { w.playerGender = it }
            m["lastTouch"].asMap().forEach { (k, x) -> w.lastTouch[k] = x.asInt() }
            m["romance"].asMap().forEach { (k, x) -> w.romance[k] = x.asStr() }
            m["romanceLog"].asMap().forEach { (k, x) -> w.romanceLog[k] = x.asInt() }
            m["socialLiked"].asList().forEach { w.socialLiked += it.asStr() }
            m["socialComments"].asMap().forEach { (k, x) -> w.socialComments[k] = x.asList().map { n -> n.asInt() } }
            Social.readMine(w, m["myPosts"])
            w.startMoney = m["startMoney"].asLong(w.money)
            m["startVars"].asMap().forEach { (k, x) -> w.startVars[k] = x.asInt() }
            m["startFlags"].asList().forEach { w.startFlags += it.asStr() }
            m["startEvents"].asList().forEach { w.startEvents += it.asStr() }
            (m["playMs"] as? Number)?.let { w.playMs = it.toLong() }
            m["jobsDone"].asMap().forEach { (k, x) -> w.jobsDone[k] = x.asInt() }
            m["txns"].asList().forEach { val l = it.asList(); w.txns += Txn(l[0].asInt(), l[1].asInt(), l[2].asLong(), l[3].asStr(), l.getOrNull(4)?.asInt() ?: 0) }
            m["calls"].asList().forEach { val l = it.asList(); w.calls += CallRecord(l[0].asInt(), l[1].asInt(), l[2].asStr(), l[3].asBool(), l[4].asBool()) }
            m["photos"].asList().forEach { val l = it.asList(); w.photos += Photo(l[0].asInt(), l[1].asInt(), l[2].asInt(), l[3].asStr()) }
            m["needs"].asMap().forEach { (k, x) -> w.needs[k] = x.asInt() }
            m["unlocked"].asList().forEach { w.unlocked += it.asStr() }
            m["bag"].asMap().forEach { (k, x) -> w.bag[k] = x.asInt() }
            w.points = m["points"].asInt(0)
            m["orders"].asList().forEach { val l = it.asList(); w.orders += Order(l[0].asInt(), l[1].asStr(), l[2].asStr(), l[3].asInt(), l[4].asInt(), l[5].asBool(),
                (l.getOrNull(6) as? Number)?.toLong() ?: 0L, l.getOrNull(7).asInt(), l.getOrNull(8).asInt(), l.getOrNull(9).asInt(1)) }
            m["sent"].asList().forEach { val l = it.asList(); w.sent += SentPhoto(l[0].asStr(), l[1].asInt(), l[2].asInt(), l[3].asStr(), l[4].asList().map { x -> x.asStr() }, l.getOrNull(5).asInt(), l.getOrNull(6)?.asStr() ?: "") }
            m["memos"].asList().forEach { val l = it.asList(); w.memos += Memo(l[0].asInt(), l[1].asStr(), l[2].asStr(), l[3].asInt()) }
            m["dialog"].asList().forEach { val l = it.asList(); w.dialog += Said(l[0].asInt(), l[1].asStr(), l[2].asStr(), l[3].asStr()) }
            m["notes"].asList().forEach { val l = it.asList(); w.notes += Note(l[0].asInt(), l[1].asStr(), l[2].asStr(), l[3].asStr(), l[4].asStr(), l[5].asInt(), l[6].asInt(), l[7].asBool()) }
            m["announced"].asList().forEach { w.announced += it.asStr() }
            m["picks"].asList().forEach { w.picks += it.asStr() }
            return w
        }
    }
}

