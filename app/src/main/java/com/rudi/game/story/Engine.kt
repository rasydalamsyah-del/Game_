package com.rudi.game.story

/**
 * The rules of the game. Apps call these to read what is available now and to
 * act (pick a reply, do a job, travel, sleep...). Pure Kotlin, unit-tested.
 */
class Engine(val w: World) {

    private val pendingNotices = ArrayList<Note>()
    val newCgs = ArrayList<Int>()
    /** What the clock is being spent on, for the need bars: 0 everyday, 1 working, 2 on the road. */
    private var doing = 0

    init { if (w.needs.isEmpty()) Needs.init(w) }   // saves from before the need bars

    /** Notifications raised since the last call, newest last (the UI shows them as banners). */
    fun takeNotices(): List<Note> = pendingNotices.toList().also { pendingNotices.clear() }

    fun notify(app: String, title: String, text: String, ref: String = "") {
        val n = Note(w.nextId++, app, title, text, ref, w.day, w.minutes)
        w.notes.add(0, n)
        while (w.notes.size > 40) w.notes.removeAt(w.notes.lastIndex)
        pendingNotices += n
    }

    /** Unseen notifications for an app (chat and mail count their own unread items instead). */
    fun badge(app: String): Int = when (app) {
        "chat" -> Content.contacts.count { unread(it.id) > 0 || pendingReply(it.id) != null }
        "mail" -> unreadMail()
        "news" -> if (Unlocks.appOpen(w, "news")) newsFeed().count { it.id !in w.readNews } else 0
        else -> w.notes.count { it.app == app && !it.seen }
    }

    fun markSeen(app: String) { w.notes.filter { it.app == app }.forEach { it.seen = true } }

    // --------------------------------------------------------------- effects

    fun apply(effects: List<Effect>) {
        for (e in effects) when (e) {
            is Effect.Flag -> w.flags += e.name
            is Effect.Var -> { w.vars[e.name] = w.v(e.name) + e.add; Needs.upset(w, e.name, e.add) }
            is Effect.Money -> pay(e.amount, e.label)
            is Effect.Cg -> newCgs += e.index
            is Effect.Track -> w.flags += "track_" + e.id
            is Effect.Time -> advance(e.minutes)
            is Effect.Note -> { addMemo(e.title, e.text); notify("memo", "Catatan baru", e.title, "") }
            is Effect.Unlock -> unlock(e.key)
            is Effect.Need -> Needs.add(w, e.name, e.add)
            is Effect.Item -> { val n = (w.bag[e.id] ?: 0) + e.count; if (n > 0) w.bag[e.id] = n else w.bag.remove(e.id) }
        }
    }

    fun pay(amount: Long, label: String) {
        w.money += amount
        w.txns += Txn(w.day, w.minutes, amount, label)
        if (amount > 0) notify("pay", "Uang masuk", "+Rp ${"%,d".format(amount).replace(',', '.')} · $label")
    }

    // ------------------------------------------------------------------ time

    val weather: Weather get() = Content.weatherOn(w.day)

    private fun syncWeatherFlags() {
        if (weather.kind == "hujan") w.flags += "hujan" else w.flags -= "hujan"
    }

    /** Move the clock forward, but never past midnight (sleep moves to the next day). */
    fun advance(minutes: Int) {
        val before = w.minutes
        w.minutes = (w.minutes + minutes).coerceAtMost(23 * 60 + 59)
        Needs.decay(w, w.minutes - before, atHome = doing == 0 && w.location == "rumah", working = doing == 1)
        refresh()
    }

    val canSleep: Boolean get() = w.minutes >= 20 * 60 || w.slot == Slot.MALAM

    /** Go to the next morning. Missing the festival on the last night ends the story. */
    fun sleep() {
        if (w.ending != null) return          // the story is over; there is no next morning
        if (w.day >= World.LAST_DAY && w.ending == null) {
            w.ending = "terlambat"
            newCgs += Content.endings.first { it.id == "terlambat" }.cg
            return
        }
        w.day += 1
        Needs.sleep(w)
        w.minutes = 7 * 60
        w.location = "rumah"
        w.markDayStart()
        Romance.nightly(this)   // closeness fades with someone you have ignored for days
        refresh()
    }

    /** Deliver new chat beats and record notices. Call after anything changes. */
    fun refresh() {
        syncWeatherFlags()
        checkDeliveries()   // online orders whose time has come (Shopping.kt)
        Unlocks.auto(this)
        // A beat can open a contact whose own beats come earlier in the list, so look again.
        var opened = -1
        while (opened != w.unlocked.size) { opened = w.unlocked.size; deliverBeats() }
        for (m in Content.mails) announce("mail:" + m.id, m.cond.ok(w) && Unlocks.appOpen(w, "mail")) { notify("mail", m.from, m.subject, m.id) }
        for (n in Content.news) announce("news:" + n.id, n.cond.ok(w) && Unlocks.appOpen(w, "news")) { notify("news", "Berita · " + n.category, n.title, n.id) }
        for (j in Content.jobs) announce("job:" + j.id + "@" + w.day, j.cond.copy(slots = emptySet()).ok(w) && Unlocks.jobOpen(w, j.id)) {
            notify("work", "Pekerjaan hari ini", j.title + " · " + j.place, j.id)
        }
        for (e in Content.calendar) announce("cal:" + e.day + e.title, e.day == w.day && e.cond.ok(w)) {
            notify("calendar", "Hari ini " + e.time, e.title, e.day.toString())
        }
        announce("weather:" + w.day, Unlocks.appOpen(w, "weather")) { notify("weather", "Cuaca hari ke-" + w.day, weather.text + ", " + weather.temp + "°C") }
        Profiles.checkNew(this)   // "Profil X: hal baru" when something about someone opens
        Reminders.tick(this)      // "Pengingat" about an hour before today's appointments
        Social.tick(this)         // Jendela: posts whose time has come, answers and reactions
    }

    private fun deliverBeats() {
        for (b in Content.beats) {
            if (b.id in w.delivered) continue
            if (!b.cond.ok(w)) continue
            // Someone you don't have the number of yet can't write to you.
            if (!Unlocks.contactOpen(w, b.thread)) continue
            // One conversation at a time: a question from someone else waits until the
            // open one is answered, so chats never pile up or jump between people. A question
            // left unanswered from an earlier day stops holding the others back.
            if (b.replies.isNotEmpty() && Content.contacts.any { c ->
                    c.id != b.thread && pendingReply(c.id)?.let { (w.deliveredDay[it.id] ?: w.day) >= w.day } == true }) continue
            w.delivered[b.id] = w.clock
            w.deliveredDay[b.id] = w.day
            apply(b.effects)
            val c = Content.contact(b.thread)
            // The notification shows the first bubble; the rest wait on the chat page.
            val first = b.msgs.firstOrNull { !it.fromMe }
            if (first != null) notify("chat", c?.name ?: b.thread, if (first.photo >= 0) "Mengirim foto" else first.text, b.thread)
        }
    }

    private inline fun announce(key: String, ready: Boolean, raise: () -> Unit) {
        if (ready && key !in w.announced) { w.announced += key; raise() }
    }

    // ----------------------------------------------------------------- chats

    /** A thread's delivered beats, in the order they arrived. */
    fun beats(thread: String): List<Beat> {
        val order = HashMap<String, Int>()
        for ((i, id) in w.delivered.keys.withIndex()) order[id] = i
        return Content.beats.filter { it.thread == thread && it.id in w.delivered }.sortedBy { order[it.id] }
    }

    /** Messages as shown in a conversation, with arrival times filled in. */
    /** The note on a gift parcel: "Aku kirim <name> buat kamu" (see giveItem). */
    private val giftName = Regex("^Aku kirim (.+) buat kamu$")

    fun messages(thread: String): List<Msg> {
        val out = ArrayList<Msg>()
        fun sentAfter(k: Int) {
            for (s in w.sent) if (s.thread == thread && s.after == k) {
                out += if (s.photo >= 0) Msg(true, "", s.time, snap = s.photo, day = s.day) else Msg(true, s.note, s.time, day = s.day, gift = giftName.find(s.note)?.groupValues?.get(1) ?: "")
                out += s.reply.map { Msg(false, it, s.time, day = s.day) }
            }
        }
        sentAfter(0)
        for ((i, b) in beats(thread).withIndex()) {
            val t = w.delivered[b.id] ?: ""
            val d = w.deliveredDay[b.id] ?: 0
            // A written-in time stands for a message sent before it arrived; it can never be later than the arrival.
            out += b.msgs.map { it.copy(time = if (it.time.isEmpty() || laterThan(it.time, t)) t else it.time, day = d) }
            val pick = w.choices[b.id]
            if (pick != null && pick in b.replies.indices) { out += Msg(true, b.replies[pick].text, t, day = d); out += b.replies[pick].answer.map { it.copy(time = t, day = d) } }
            sentAfter(i + 1)
        }
        return out
    }

    /** True when clock text [a] ("HH.MM") is later than [b] on the same day. */
    private fun laterThan(a: String, b: String) = a.length == 5 && b.length == 5 && a > b

    /**
     * Send one of your photos in a chat. The person answers about the place in it;
     * the first photo of a place that matters to them brings you closer.
     */
    /**
     * Photos [thread] can be sent now: of a place they have something to say about ([Content.photoTopic]),
     * and of a place you haven't sent them yet. One photo per place per person, so it can't be spammed.
     */
    fun sendablePhotos(thread: String): List<Photo> {
        val sentPlaces = w.sent.filter { it.thread == thread && it.photo >= 0 }
            .mapNotNull { s -> w.photos.firstOrNull { it.id == s.photo }?.location }.toSet()
        return w.photos.filter { Content.photoTopic(thread, it.location) && it.location !in sentPlaces }.distinctBy { it.location }
    }

    fun sendPhoto(thread: String, photoId: Int): Boolean {
        val ph = w.photos.firstOrNull { it.id == photoId } ?: return false
        if (pendingReply(thread) != null) return false
        if (sendablePhotos(thread).none { it.location == ph.location }) return false
        val (lines, fx) = Content.photoReply(thread, ph, w)
        val key = "foto_${thread}_${ph.location}"
        if (key !in w.flags) { w.flags += key; apply(fx) }
        w.sent += SentPhoto(thread, ph.id, beats(thread).size, w.clock, lines, w.day)
        refresh()
        return true
    }

    fun pendingReply(thread: String): Beat? = beats(thread).firstOrNull { it.replies.isNotEmpty() && it.id !in w.choices }

    /**
     * How many of [thread]'s messages the player has seen on its chat page. Before the
     * page is opened only the next one shows (in the list and as a notification); the
     * rest are played on the page itself, at the pace chosen in the settings.
     */
    fun seen(thread: String): Int {
        val all = messages(thread)
        val n = w.seen[thread] ?: run {
            // Saves from before this was kept: everything in a read beat counts as seen.
            val unreadIn = beats(thread).filter { it.id !in w.readBeats }.sumOf { b -> b.msgs.size + (if (b.id in w.choices) 1 + b.replies[w.choices[b.id]!!].answer.size else 0) }
            all.size - unreadIn
        }
        return n.coerceIn(0, all.size)
    }

    /** The next message the player hasn't seen yet in [thread], if it's from them. */
    fun firstUnseen(thread: String): Msg? = messages(thread).drop(seen(thread)).firstOrNull { !it.fromMe }

    /** Unread conversations count once each: one new bubble shows until the chat is opened. */
    fun unread(thread: String): Int = if (messages(thread).drop(seen(thread)).any { !it.fromMe }) 1 else 0

    fun totalUnread(): Int = Content.contacts.sumOf { unread(it.id) }

    /** Mark the first [n] messages of [thread] as seen (never fewer than before). */
    fun markSeen(thread: String, n: Int) {
        val size = messages(thread).size
        w.seen[thread] = maxOf(w.seen[thread] ?: 0, n.coerceAtMost(size))
        if (n >= size) beats(thread).forEach { w.readBeats += it.id }
    }

    fun markRead(thread: String) { beats(thread).forEach { w.readBeats += it.id }; w.seen[thread] = messages(thread).size }

    fun reply(beat: Beat, index: Int) {
        if (beat.id in w.choices || index !in beat.replies.indices) return
        w.choices[beat.id] = index
        Romance.touch(w, beat.thread)
        apply(beat.replies[index].effects)
        refresh()
    }

    /** Threads in the order the contact list shows them: newest activity first. */
    fun threadsByActivity(): List<Contact> = Content.contacts.sortedWith(
        compareByDescending<Contact> { if (pendingReply(it.id) != null) 2 else if (unread(it.id) > 0) 1 else 0 }
            .thenByDescending { c -> beats(c.id).maxOfOrNull { b -> if (b.msgs.first().time.isEmpty()) Content.beats.indexOf(b) else -1 } ?: -2 }
            .thenBy { Content.contacts.indexOf(it) }
    )

    // ---------------------------------------------------------------- places

    fun placeOpen(p: Place): Boolean = w.slot in p.open && p.closedWhen.none { w.has(it) } &&
        (p.hours == null || w.minutes in p.hours) && isUnlocked("place:" + p.id, p.locked)

    // ---------------------------------------------------------------- unlocks

    /** Whether [key] is open: always when it was never [locked], else once unlocked in the story. */
    fun isUnlocked(key: String, locked: Boolean = true): Boolean = !locked || key in w.unlocked

    /** Open something that was locked, with a notice saying what appeared. */
    fun unlock(key: String) {
        if (!w.unlocked.add(key)) return
        notify("unlock", "Terbuka", Unlocks.label(key), key)
    }

    fun travelCost(p: Place): Int = if (p.id == w.location) 0 else p.travel

    /** Energy the trip to [p] costs (0 when already there). */
    fun travelEnergy(p: Place): Int = if (p.id == w.location) 0 else Needs.travelEnergy(p)

    /** Why the trip to [placeId] can't be made right now (too tired for a far place), or null. */
    fun travelBlocked(placeId: String): String? = Needs.travelReason(w, Content.place(placeId))

    /** Travel somewhere. Returns the scene that plays there, if any. */
    fun travel(placeId: String): Scene? {
        val p = Content.place(placeId)
        if (!placeOpen(p) || travelBlocked(placeId) != null) return null
        Needs.add(w, Needs.ENERGI, -travelEnergy(p))
        if (p.id != w.location) Needs.add(w, Needs.WARAS, -Needs.tripStress(p))
        doing = 2
        try { advance(travelCost(p)) } finally { doing = 0 }
        w.location = placeId
        refresh()
        return sceneHere()
    }

    fun sceneHere(): Scene? {
        if (w.ending == null && w.day == World.LAST_DAY && w.location == "bukit" && w.slot == Slot.MALAM && "festival" !in w.doneEvents) {
            return Content.festivalScene(w)
        }
        return (Content.scenes + Content.moreScenes).firstOrNull { it.id !in w.doneEvents && it.cond.ok(w) }
    }

    fun finishScene(s: Scene) {
        w.doneEvents += s.id
        Romance.touchScene(w, s)
        apply(s.effects)
        if (s.id == "festival") Content.pickEnding(w).let { w.ending = it.id; newCgs += it.cg }
        refresh()
    }

    // ----------------------------------------------------------------- calls

    fun incomingCall(): Call? = Content.calls.firstOrNull { it.incoming && it.id !in w.doneEvents && it.cond.ok(w) }

    fun answerCall(c: Call, answered: Boolean) {
        w.doneEvents += c.id
        w.calls += CallRecord(w.day, w.minutes, c.contact, incoming = true, answered = answered)
        if (answered) Romance.touch(w, c.contact)
        if (answered) apply(c.effects) else {
            w.vars[c.contact] = w.v(c.contact) - 1
            Needs.upset(w, c.contact, -1)
            notify("phone", "Panggilan tak terjawab", Content.contact(c.contact)?.name ?: c.contact, c.contact)
        }
        refresh()
    }

    /** Lines for a call the player makes. */
    /**
     * Call [contact]. A call the story has waiting always goes through and takes [STORY_CALL] minutes.
     * Otherwise it is a short chat ([IDLE_CALL] minutes), once per part of the day for each person;
     * calling again then, or late at night, goes unanswered and changes nothing.
     */
    fun outgoingCall(contact: String): List<Line> {
        val story = Content.calls.firstOrNull { !it.incoming && it.contact == contact && it.id !in w.doneEvents && it.cond.ok(w) }
        if (story != null) {
            w.calls += CallRecord(w.day, w.minutes, contact, incoming = false, answered = true)
            Romance.touch(w, contact)
            w.doneEvents += story.id
            advance(STORY_CALL)
            return story.lines
        }
        idleCallBlocked(contact)?.let { why ->
            w.calls += CallRecord(w.day, w.minutes, contact, incoming = false, answered = false)
            return listOf(Line.Say("", why))
        }
        w.calls += CallRecord(w.day, w.minutes, contact, incoming = false, answered = true)
        w.flags += idleKey(contact)
        Romance.touch(w, contact)
        advance(IDLE_CALL)
        return Content.idleCall(contact)
    }

    private fun idleKey(contact: String) = "telepon_${contact}@${w.day}_${w.slot.name}"

    /** Why a call to [contact] with nothing to say would go unanswered now, or null. */
    fun idleCallBlocked(contact: String): String? {
        val name = Content.contact(contact)?.name ?: "Nomor ini"
        return when {
            w.minutes >= LATE_CALL || w.minutes < 6 * 60 -> "$name tidak mengangkat. Sudah larut, mungkin sudah tidur."
            w.has(idleKey(contact)) -> "$name tidak mengangkat. Kalian baru saja bicara, mungkin sedang sibuk."
            else -> null
        }
    }

    // ------------------------------------------------------------- mail, news

    fun inbox(): List<Mail> = Content.mails.filter { it.cond.ok(w) && it.id !in w.deletedMail }.reversed()
    fun unreadMail(): Int = if (!Unlocks.appOpen(w, "mail")) 0 else inbox().count { it.id !in w.readMail }
    fun mailDone(m: Mail): Boolean = "mail:" + m.id in w.doneEvents

    fun mailAction(m: Mail, a: MailAction) {
        if (mailDone(m)) return
        w.doneEvents += "mail:" + m.id
        apply(a.effects)
        refresh()
    }

    fun newsFeed(): List<News> = Content.news.filter { it.cond.ok(w) }.reversed()

    // ------------------------------------------------------------------ jobs

    fun jobKey(j: Job) = j.id + "@" + w.day
    /** Jobs offered today, whatever the time; [canWork] says which can be done right now. */
    fun jobsToday(): List<Job> = Content.jobs.filter { (it.cond.copy(slots = emptySet()).ok(w) && Unlocks.jobOpen(w, it.id)) || jobKey(it) in w.jobsDone }
    /** Jobs that will be offered on a later [day], as far as can be told now. */
    fun jobsOn(day: Int): List<Job> = Content.jobs.filter { j ->
        day in j.cond.dayFrom..j.cond.dayTo && j.cond.all.all { w.has(it) } && j.cond.none.none { w.has(it) } && Unlocks.jobOpen(w, j.id)
    }
    fun canWork(j: Job): Boolean = j.cond.ok(w) && Unlocks.jobOpen(w, j.id) && jobKey(j) !in w.jobsDone && w.location != "bukit" && Needs.workReason(w) == null

    /** Finish a job with a score 0..100. Pay scales from 50% to 100%. */
    fun finishJob(j: Job, score: Int): Long {
        val s = score.coerceIn(0, 100)
        w.jobsDone[jobKey(j)] = s
        val earned = j.pay * (50 + s / 2) / 100
        pay(earned, "Gaji: " + j.title)
        apply(j.effects)
        w.location = "kantor"
        Needs.work(w, j.minutes)
        doing = 1
        try { advance(j.minutes) } finally { doing = 0 }
        return earned
    }

    // ------------------------------------------------------------------- pay

    fun send(to: String, amount: Long, note: String): Boolean {
        if (amount <= 0 || amount > w.money) return false
        val name = Content.contact(to)?.name ?: to
        pay(-amount, "Kirim ke $name" + if (note.isNotBlank()) " ($note)" else "")
        if (to == "aira" && amount >= 15_000) {
            if (!w.has("traktir")) w.flags += "traktir"
        }
        refresh()
        return true
    }

    fun buy(itemId: String, price: Long, label: String): Boolean {
        if (price > w.money || w.has("beli_$itemId")) return false
        pay(-price, "Beli: $label")
        w.flags += "beli_$itemId"
        refresh()
        return true
    }

    // ---------------------------------------------------------------- camera

    /** Take a photo where the player is. Some places and times unlock gallery pictures. */
    fun takePhoto(): Photo {
        val p = Photo(w.nextId++, w.day, w.minutes, w.location)
        w.photos += p
        if (w.location == "taman" && w.slot == Slot.MALAM) newCgs += 2
        if (w.location == "bukit" && w.slot == Slot.MALAM && w.day == World.LAST_DAY) newCgs += 10
        return p
    }

    // ------------------------------------------------------------------ memo

    fun addMemo(title: String, text: String): Memo = Memo(w.nextId++, title, text, w.day).also { w.memos.add(0, it) }
    fun deleteMemo(id: Int) { w.memos.removeAll { it.id == id } }

    // ---------------------------------------------------------------- music

    fun trackUnlocked(t: Track): Boolean = t.unlock == null || w.has(t.unlock)

    // ------------------------------------------------------------------ web

    fun page(url: String): WebPage? = Content.pages.firstOrNull { it.url == url.trim().removePrefix("https://").removePrefix("http://").removeSuffix("/") && it.cond.ok(w) }

    // ------------------------------------------------------------- calendar

    fun calendarFor(day: Int): List<CalEvent> = Content.calendar.filter { it.day == day && it.cond.ok(w) }.sortedBy { it.minutes }

    /** The next event today worth waiting for, at least [lead] minutes away. */
    fun nextEvent(lead: Int = 10): CalEvent? = calendarFor(w.day).firstOrNull { it.waitable && it.minutes - lead > w.minutes }

    /** Pass the time until [lead] minutes before [ev]. */
    fun waitFor(ev: CalEvent, lead: Int = 10) { if (ev.minutes - lead > w.minutes) advance(ev.minutes - lead - w.minutes) }

    /** The scene that would play at [placeId] right now, without going there. */
    fun sceneAt(placeId: String): Scene? {
        val old = w.location
        w.location = placeId
        val s = sceneHere()
        w.location = old
        return s
    }

    companion object {
        /** Minutes a phone call takes: one the story has waiting, and a short chat. */
        const val STORY_CALL = 10
        const val IDLE_CALL = 3
        /** From this time on, a call with nothing to say goes unanswered. */
        const val LATE_CALL = 22 * 60
        /** A new game: starter memos and the first deliveries. */
        fun newWorld(): World {
            val w = World()
            val e = Engine(w)
            Needs.init(w)
            w.markDayStart()
            e.addMemo("Janji sore ini", "Ketemu Aira di Bukit Senja. Jangan telat lagi!")
            e.addMemo("Belanja", "Roti, susu, kopi bubuk, baterai senter.")
            e.refresh()
            // Older conversations from before the story starts count as already read.
            // (Dita's first chat waits until Pak Harun shares her number.)
            w.readBeats += setOf("harun_1")
            w.notes.removeAll { it.app == "chat" && it.ref == "harun" }
            e.takeNotices()
            return w
        }
    }
}
