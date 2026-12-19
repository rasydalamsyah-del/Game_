package com.rudi.game.story

/**
 * The rules of the game. Apps call these to read what is available now and to
 * act (pick a reply, do a job, travel, sleep...). Pure Kotlin, unit-tested.
 */
class Engine(val w: World) {

    /** Things the UI should tell the player about after an action. */
    data class Notice(val kind: String, val title: String, val text: String, val ref: String = "")

    private val pendingNotices = ArrayList<Notice>()
    val newCgs = ArrayList<Int>()

    fun takeNotices(): List<Notice> = pendingNotices.toList().also { pendingNotices.clear() }

    // --------------------------------------------------------------- effects

    fun apply(effects: List<Effect>) {
        for (e in effects) when (e) {
            is Effect.Flag -> w.flags += e.name
            is Effect.Var -> w.vars[e.name] = w.v(e.name) + e.add
            is Effect.Money -> pay(e.amount, e.label)
            is Effect.Cg -> newCgs += e.index
            is Effect.Track -> w.flags += "track_" + e.id
            is Effect.Time -> advance(e.minutes)
        }
    }

    fun pay(amount: Long, label: String) {
        w.money += amount
        w.txns += Txn(w.day, w.minutes, amount, label)
    }

    // ------------------------------------------------------------------ time

    val weather: Weather get() = Content.weatherOn(w.day)

    private fun syncWeatherFlags() {
        if (weather.kind == "hujan") w.flags += "hujan" else w.flags -= "hujan"
    }

    /** Move the clock forward, but never past midnight (sleep moves to the next day). */
    fun advance(minutes: Int) {
        w.minutes = (w.minutes + minutes).coerceAtMost(23 * 60 + 59)
        refresh()
    }

    val canSleep: Boolean get() = w.minutes >= 20 * 60 || w.slot == Slot.MALAM

    /** Go to the next morning. Missing the festival on the last night ends the story. */
    fun sleep() {
        if (w.day >= World.LAST_DAY && w.ending == null) {
            w.ending = "terlambat"
            newCgs += Content.endings.first { it.id == "terlambat" }.cg
            return
        }
        w.day += 1
        w.minutes = 7 * 60
        w.location = "rumah"
        refresh()
    }

    /** Deliver new chat beats and record notices. Call after anything changes. */
    fun refresh() {
        syncWeatherFlags()
        for (b in Content.beats) {
            if (b.id in w.delivered) continue
            if (!b.cond.ok(w)) continue
            w.delivered[b.id] = w.clock
            apply(b.effects)
            val c = Content.contact(b.thread)
            pendingNotices += Notice("chat", c?.name ?: b.thread, b.msgs.lastOrNull { !it.fromMe }?.text ?: "", b.thread)
        }
    }

    // ----------------------------------------------------------------- chats

    fun beats(thread: String): List<Beat> = Content.beats.filter { it.thread == thread && it.id in w.delivered }

    /** Messages as shown in a conversation, with arrival times filled in. */
    fun messages(thread: String): List<Msg> = beats(thread).flatMap { b ->
        val t = w.delivered[b.id] ?: ""
        val base = b.msgs.map { if (it.time.isEmpty()) it.copy(time = t) else it }
        val pick = w.choices[b.id]
        if (pick == null || pick !in b.replies.indices) base
        else base + Msg(true, b.replies[pick].text, t) + b.replies[pick].answer.map { it.copy(time = t) }
    }

    fun pendingReply(thread: String): Beat? = beats(thread).firstOrNull { it.replies.isNotEmpty() && it.id !in w.choices }

    fun unread(thread: String): Int = beats(thread).filter { it.id !in w.readBeats }.sumOf { b -> b.msgs.count { !it.fromMe } }

    fun totalUnread(): Int = Content.contacts.sumOf { unread(it.id) }

    fun markRead(thread: String) { beats(thread).forEach { w.readBeats += it.id } }

    fun reply(beat: Beat, index: Int) {
        if (beat.id in w.choices || index !in beat.replies.indices) return
        w.choices[beat.id] = index
        apply(beat.replies[index].effects)
        refresh()
    }

    /** Threads in the order the contact list shows them: newest activity first. */
    fun threadsByActivity(): List<Contact> = Content.contacts.sortedByDescending { c ->
        val last = beats(c.id).lastOrNull() ?: return@sortedByDescending -1
        Content.beats.indexOf(last) + (if (unread(c.id) > 0) 1000 else 0)
    }

    // ---------------------------------------------------------------- places

    fun placeOpen(p: Place): Boolean = w.slot in p.open && p.closedWhen.none { w.has(it) }

    fun travelCost(p: Place): Int = if (p.id == w.location) 0 else p.travel

    /** Travel somewhere. Returns the scene that plays there, if any. */
    fun travel(placeId: String): Scene? {
        val p = Content.place(placeId)
        if (!placeOpen(p)) return null
        advance(travelCost(p))
        w.location = placeId
        refresh()
        return sceneHere()
    }

    fun sceneHere(): Scene? {
        if (w.ending == null && w.day == World.LAST_DAY && w.location == "bukit" && w.slot == Slot.MALAM && "festival" !in w.doneEvents) {
            return Content.festivalScene(w)
        }
        return Content.scenes.firstOrNull { it.id !in w.doneEvents && it.cond.ok(w) }
    }

    fun finishScene(s: Scene) {
        w.doneEvents += s.id
        apply(s.effects)
        if (s.id == "festival") w.ending = Content.pickEnding(w).id
        refresh()
    }

    // ----------------------------------------------------------------- calls

    fun incomingCall(): Call? = Content.calls.firstOrNull { it.incoming && it.id !in w.doneEvents && it.cond.ok(w) }

    fun answerCall(c: Call, answered: Boolean) {
        w.doneEvents += c.id
        w.calls += CallRecord(w.day, w.minutes, c.contact, incoming = true, answered = answered)
        if (answered) apply(c.effects) else w.vars[c.contact] = w.v(c.contact) - 1
        refresh()
    }

    /** Lines for a call the player makes. */
    fun outgoingCall(contact: String): List<Line> {
        w.calls += CallRecord(w.day, w.minutes, contact, incoming = false, answered = true)
        val story = Content.calls.firstOrNull { !it.incoming && it.contact == contact && it.id !in w.doneEvents && it.cond.ok(w) }
        if (story != null) { w.doneEvents += story.id; return story.lines }
        return Content.idleCall(contact)
    }

    // ------------------------------------------------------------- mail, news

    fun inbox(): List<Mail> = Content.mails.filter { it.cond.ok(w) && it.id !in w.deletedMail }.reversed()
    fun unreadMail(): Int = inbox().count { it.id !in w.readMail }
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
    fun jobsToday(): List<Job> = Content.jobs.filter { it.cond.copy(slots = emptySet()).ok(w) || jobKey(it) in w.jobsDone }
    fun canWork(j: Job): Boolean = j.cond.ok(w) && jobKey(j) !in w.jobsDone && w.location != "bukit"

    /** Finish a job with a score 0..100. Pay scales from 50% to 100%. */
    fun finishJob(j: Job, score: Int): Long {
        val s = score.coerceIn(0, 100)
        w.jobsDone[jobKey(j)] = s
        val earned = j.pay * (50 + s / 2) / 100
        pay(earned, "Gaji: " + j.title)
        apply(j.effects)
        w.location = "kantor"
        advance(j.minutes)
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

    fun calendarFor(day: Int): List<CalEvent> = Content.calendar.filter { it.day == day && it.cond.ok(w) }

    companion object {
        /** A new game: starter memos and the first deliveries. */
        fun newWorld(): World {
            val w = World()
            val e = Engine(w)
            e.addMemo("Janji sore ini", "Ketemu Aira di Bukit Senja. Jangan telat lagi!")
            e.addMemo("Belanja", "Roti, susu, kopi bubuk, baterai senter.")
            e.refresh()
            e.takeNotices()
            return w
        }
    }
}
