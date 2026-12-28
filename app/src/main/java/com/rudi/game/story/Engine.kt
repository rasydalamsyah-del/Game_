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
        "chat" -> Content.threads.count { unread(it.id) > 0 || pendingReply(it.id) != null }
        "mail" -> unreadMail()
        "phone" -> w.notes.count { it.app == "phone" && !it.seen } + callsWaiting().size
        "news" -> if (Unlocks.appOpen(w, "news")) newsFeed().count { it.id !in w.readNews } else 0
        else -> w.notes.count { it.app == app && !it.seen }
    }

    fun markSeen(app: String) { w.notes.filter { it.app == app }.forEach { it.seen = true } }

    // --------------------------------------------------------------- effects

    fun apply(effects: List<Effect>) {
        for (e in effects) when (e) {
            is Effect.Flag -> w.flags += e.name
            is Effect.Var -> {
                w.vars[e.name] = w.v(e.name) + e.add; Needs.upset(w, e.name, e.add)
                // Trust moving is told, like closeness on a gift: a lie found out, or an honest answer.
                if (e.name.startsWith("percaya_") && e.add != 0) Content.contact(e.name.removePrefix("percaya_"))?.let { c ->
                    notify("chat", "Kepercayaan", if (e.add < 0) "${c.name} mulai ragu padamu. Kepercayaan turun." else "${c.name} menghargai kejujuranmu. Kepercayaan naik.", "")
                }
            }
            is Effect.Money -> pay(e.amount, e.label)
            is Effect.Cg -> newCgs += e.index
            is Effect.Track -> w.flags += "track_" + e.id
            is Effect.Time -> advance(e.minutes)
            is Effect.Note -> { addMemo(e.title, e.text); notify("memo", "Catatan baru", e.title, "") }
            is Effect.Unlock -> unlock(e.key)
            is Effect.Need -> Needs.add(w, e.name, e.add)
            is Effect.Overnight -> {
                val here = w.location; sleep(); w.minutes = e.wakeAt; w.location = here
                // A night away that wakes on Idulfitri is Lebaran at home (Surel: Ibu writes when you're back).
                Tanggal.ramadans.firstOrNull { it.lebaran == w.day }?.let { w.flags += Surel.homeFlag(it) }
            }
            is Effect.Item -> { val n = (w.bag[e.id] ?: 0) + e.count; if (n > 0) w.bag[e.id] = n else w.bag.remove(e.id); Basi.changed(this, e.id, e.count) }
        }
    }

    fun pay(amount: Long, label: String) {
        w.money += amount
        w.txns += Txn(w.day, w.minutes, amount, label)
        if (amount > 0) notify("pay", "Uang masuk", "+Rp ${"%,d".format(amount).replace(',', '.')} · $label")
    }

    // ------------------------------------------------------------------ time

    /** The sky now: every screen's weather, rain, night and temperature come from here. */
    val sky: Sky get() = Sky.of(w)

    val weather: Weather get() = Content.weatherOn(w.day)

    /** The temperature at [slot] of a day whose midday reading is [wx]. */
    fun tempAt(wx: Weather, slot: Slot): Int = Sky(w.day, w.minutes, wx).tempAt(slot)

    /** The temperature now. */
    val tempNow: Int get() = sky.temp

    private fun syncWeatherFlags() {
        // Rain only in the parts of the day it falls ("Hujan deras sore hari" leaves the morning dry, and the hill open).
        if (Content.rainingAt(w.day, w.minutes)) w.flags += "hujan" else w.flags -= "hujan"
    }

    /** Move the clock forward, but never past midnight (sleep moves to the next day). */
    fun advance(minutes: Int) {
        val before = w.minutes
        w.minutes = (w.minutes + minutes).coerceAtMost(23 * 60 + 59)
        Needs.decay(w, w.minutes - before, atHome = doing == 0 && w.location == "rumah" && !Kos.lockedOut(w), working = doing == 1,
            sheltered = doing != 2 && w.location in Content.ROOFED && !(w.location == "rumah" && Kos.lockedOut(w)))
        refresh()
    }

    val canSleep: Boolean get() = w.minutes >= 20 * 60 || w.slot == Slot.MALAM

    /** Go to the next morning. Missing the festival on the last night ends Bab 1 (see Life for what comes after). */
    fun sleep() {
        if (w.ending != null) return          // the story is over; there is no next morning
        if (w.day >= World.LAST_DAY && w.ending == null && !Life.bab1Done(w)) {
            w.ending = "terlambat"
            newCgs += Content.endings.first { it.id == "terlambat" }.cg
            return
        }
        missedShifts()
        w.day += 1
        w.prune()               // older Pay lines, notifications and marks, so the save stays small
        Needs.sleep(w)
        Kos.night(w)
        w.minutes = 7 * 60
        // Ramadan with the sahur alarm on (HomeLife): up at 03.30 to eat before dawn, a little more tired.
        if (w.has(ALARM_SAHUR) && Tanggal.ramadan(w.day)) { w.minutes = 3 * 60 + 30; Needs.add(w, Needs.ENERGI, -5) }
        earlyAlarm()
        w.location = "rumah"
        Puasa.morning(w)
        w.markDayStart()
        Romance.nightly(this)   // closeness fades with someone you have ignored for days
        AiraJauh.nightly(this)  // Aira, far away, writes first after two quiet weeks
        Kos.morning(this)       // rent and Ibu's monthly transfer
        thr()                   // the Lebaran bonus from each job, three days before Idulfitri
        // The first morning of a break: a word that the days now run faster than the dates.
        if (Life.bab1Done(w) && Campus.onBreak(w.day) && !Campus.lecturesOver(w.day) && Tanggal.datesOf(w.day).size > 1)
            announce("libur_cepat:" + Campus.semester(w.day), true) {
                notify("calendar", "Libur berjalan cepat", "Selama libur, satu hari di HP mencakup dua atau tiga tanggal: hari ini ${Tanggal.span(w.day)}. Kuliah mulai lagi ${Tanggal.full(Campus.nextSemesterStart(w.day))}.")
            }
        Lowongan.morning(this)  // answers to job applications
        Basi.morning(this)      // food that went off overnight
        Mimpi.morning(this)     // a dream of the path not taken, now and then
        Susulan.morning(this)   // a makeup exam tomorrow
        Kejadian.morning(this)  // after Bab 1, maybe one small event (Kejadian.kt)
        refresh()
    }

    /**
     * A city job's shift that passed without you: after two in a row the employer writes, after
     * three they find someone else (you can apply again later through Lowongan).
     */
    private fun missedShifts() {
        for (j in Content.jobs) {
            if (j.shifts.isEmpty() || !Lowongan.hired(w, j.id) || !j.onShift(w.day) || jobKey(j) in w.jobsDone) continue
            val since = w.vars["kerja_mulai_" + j.id] ?: 0
            if (w.day <= since) continue
            val boss0 = Lowongan.openings.firstOrNull { it.job == j.id }?.employer ?: j.place
            // A shift missed because you fainted is not skipping work: the employer covers it.
            if (w.has("pingsan@${w.day}")) {
                announce("sakit_shift:${j.id}@${w.day}", true) { notify("work", boss0, "Semoga cepat sembuh. Shift ${j.title.lowercase()} hari ini kami ganti dulu, tidak dihitung bolos.") }
                continue
            }
            // Lebaran: city jobs close from the eve of Idulfitri (the mudik trains) to the day after, so no shift is skipped.
            val r = Tanggal.ramadans.firstOrNull { w.day in (it.lebaran - 1)..(it.lebaran + 1) }
            if (r != null) {
                announce("lebaran_shift:${j.id}@${r.lebaran}", true) {
                    notify("work", boss0, "Selamat Idulfitri, mohon maaf lahir dan batin. Shift ${j.title.lowercase()} libur sampai ${Tanggal.text(r.lebaran + 1)}, tidak dihitung bolos.")
                }
                continue
            }
            val n = w.v("shift_lewat_" + j.id) + 1
            w.vars["shift_lewat_" + j.id] = n
            val boss = Lowongan.openings.firstOrNull { it.job == j.id }?.employer ?: j.place
            when (n) {
                2 -> notify("work", boss, "Dua shift ${j.title.lowercase()} kamu terlewat. Kalau sekali lagi, kami terpaksa cari pengganti.")
                3 -> {
                    w.unlocked -= "job:" + j.id
                    w.vars.remove("shift_lewat_" + j.id)
                    w.vars["lamar_" + j.id] = w.day
                    notify("work", boss, "Maaf, kami sudah mencari pengganti untuk ${j.title.lowercase()}. Terima kasih atas bantuanmu selama ini.")
                }
            }
        }
    }

    /** Deliver new chat beats and record notices. Call after anything changes. */
    fun refresh() {
        Kejadian.later(this)   // the day's small event, held back while you were up for sahur
        Puasa.check(this)      // magrib ends a fast held all day
        // Note any choice made since the last look, in order: the recap names the newest one.
        for (k in ChoiceMap.keysTaken(w)) if (k !in w.picks) w.picks += k
        syncWeatherFlags()
        checkDeliveries()   // online orders whose time has come (Shopping.kt)
        Unlocks.auto(this)
        // Ramadan days open sahur, takjil and breaking the fast (HomeLife).
        if (Tanggal.ramadan(w.day)) w.flags += RAMADAN else w.flags -= RAMADAN
        if (Tanggal.ramadan(w.day) || Tanggal.ramadan(w.day + 1)) w.flags += RAMADAN_NIGHTS else w.flags -= RAMADAN_NIGHTS
        Lomba.tick(this); Skripsi.tick(this)   // the election and the essay contest of semester four
        // A beat can open a contact whose own beats come earlier in the list, so look again.
        var opened = -1
        while (opened != w.unlocked.size) { opened = w.unlocked.size; deliverBeats() }
        for (m in Content.mails) announce("mail:" + m.id, mailHere(m) && Unlocks.appOpen(w, "mail")) { notify("mail", m.from, m.subject, m.id); w.vars[MAIL_DAY + m.id] = w.day }
        for (n in Content.news) announce("news:" + n.id, n.cond.ok(w) && Unlocks.appOpen(w, "news")) { notify("news", "Berita · " + n.category, n.title, n.id) }
        for (j in Content.jobs) announce("job:" + j.id + "@" + w.day, j.cond.copy(slots = emptySet()).ok(w) && j.onShift(w.day) && Unlocks.jobOpen(w, j.id)) {
            notify("work", "Pekerjaan hari ini", j.title + " · " + j.place, j.id)
        }
        for (e in Content.calendar) announce("cal:" + e.day + e.title, e.day == w.day && e.cond.ok(w)) {
            // One line for an appointment that is already less than an hour away (no second "Pengingat").
            // (Only with Pengingat on: turned off, it stays a plain "Hari ini".)
            val soon = Reminders.enabled && e.waitable && !e.allDay && e.minutes > w.minutes && e.minutes - w.minutes <= Reminders.LEAD
            if (soon) w.announced += Reminders.key(e)
            notify("calendar", "Hari ini " + e.shown + if (soon) " (" + Reminders.duration(e.minutes - w.minutes) + " lagi)" else "", e.title, e.day.toString())
        }
        announce("weather:" + w.day, Unlocks.appOpen(w, "weather")) { notify("weather", "Cuaca " + Tanggal.full(w.day), weather.text + ", " + weather.temp + "°C") }
        Profiles.checkNew(this)   // "Profil X: hal baru" when something about someone opens
        Reminders.tick(this)      // "Pengingat" about an hour before today's appointments
        // Kos Cempaka's 22.00 lock: one word at 21.00 when you're out and the way home is getting close to it.
        if (w.location != "rumah" && w.minutes >= 21 * 60 && w.minutes < Kos.CURFEW) {
            val home = travelCost(Content.place("rumah"))
            announce("jam_malam:" + w.day, Kos.locksAt(this.w, w.minutes + home + 30)) {
                notify("rumah", "Pintu kos dikunci pukul 22.00", "Pulang dari ${Content.place(w.location).name} makan $home menit. Berangkat sebelum ${World.clockText(Kos.CURFEW - home)} supaya tidak tidur di teras.")
            }
        }
        Social.tick(this)         // Jendela: posts whose time has come, answers and reactions
        Campus.tick(this)         // Kuliah: new assignments, tomorrow's quiz
    }

    /**
     * Deliver the chats whose time has come, one conversation at a time, as a story is told:
     * - a chat waits while someone else's question from today is still unanswered;
     * - a person's next chat waits until you have answered their last question;
     * - after one person writes, someone else writes only [CHAT_GAP] minutes later.
     * So the phone never fills with five people talking about five things at once.
     */
    private fun deliverBeats() {
        var last = lastDelivery()
        for (b in Content.beats) {
            if (b.id in w.delivered) continue
            if (!b.cond.ok(w)) continue
            // Someone you don't have the number of yet can't write to you, unless this is how they
            // introduce themselves (the beat opens its own contact or group).
            if (!Unlocks.contactOpen(w, b.thread) && b.effects.none { it == Effect.Unlock("contact:" + b.thread) }) continue
            if (pendingReply(b.thread) != null) continue
            // An unanswered chat holds other people back for an hour at most, so one missed reply can't
            // swallow the rest of the day's messages.
            if (Content.threads.any { c -> c.id != b.thread && pendingReply(c.id)?.let { holding(it) } == true }) continue
            if (last != null && last.first != b.thread && w.minutes - last.second < CHAT_GAP) continue
            w.delivered[b.id] = w.clock
            w.deliveredDay[b.id] = w.day
            last = b.thread to w.minutes
            apply(b.effects)
            val c = Content.contact(b.thread)
            // The notification shows the first bubble; the rest wait on the chat page.
            val first = b.msgs.firstOrNull { !it.fromMe }
            if (first != null) {
                val who = if (c?.isGroup == true && first.from.isNotEmpty()) (Content.contact(first.from)?.name ?: first.from) + ": " else ""
                notify("chat", c?.name ?: b.thread, who + (if (first.photo >= 0) "Mengirim foto" else first.text), b.thread)
            }
        }
    }

    /** The thread and the minute of the latest chat delivered today, or null. */
    private fun lastDelivery(): Pair<String, Int>? {
        var best: Pair<String, Int>? = null
        for ((id, t) in w.delivered) {
            if ((w.deliveredDay[id] ?: -1) != w.day || t.length != 5) continue
            val m = (t.substring(0, 2).toIntOrNull() ?: continue) * 60 + (t.substring(3).toIntOrNull() ?: continue)
            if (best == null || m >= best.second) best = (Content.beats.firstOrNull { it.id == id }?.thread ?: continue) to m
        }
        return best
    }

    /**
     * THR (tunjangan hari raya): three days before Idulfitri each job you hold pays a Lebaran bonus,
     * twice a shift's pay; the TU staff job a month's worth.
     */
    private fun thr() {
        if (!Life.bab1Done(w)) return
        val r = Tanggal.ramadans.firstOrNull { it.lebaran - 3 == w.day } ?: return
        val held = Content.jobs.filter { j ->
            when (j.id) {
                "staf_tu" -> w.has("staf_tu")
                "magang_tu" -> w.has("magang_tu") && !w.has("lulus")
                else -> j.id in Lowongan.ids && Lowongan.hired(w, j.id)
            }
        }
        for (j in held) announce("thr:" + r.lebaran + ":" + j.id, true) {
            val bonus = if (j.id == "staf_tu") j.pay * 20 else j.pay * 2
            pay(bonus, "THR Lebaran · " + j.title)
            notify("pay", "THR Lebaran", "${j.title}: ${Kos.rp(bonus)}. Selamat Idulfitri.")
        }
    }

    internal inline fun announce(key: String, ready: Boolean, raise: () -> Unit) {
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
                // In a group a line may name who says it: "@sekar:Cantik banget".
                out += s.reply.map { line ->
                    val who = if (line.startsWith("@") && ':' in line) line.substring(1, line.indexOf(':')) else null
                    Msg(false, if (who != null) line.substringAfter(':') else line, s.time, day = s.day, from = who ?: "")
                }
            }
        }
        sentAfter(0)
        for ((i, b) in beats(thread).withIndex()) {
            val t = w.delivered[b.id] ?: ""
            val d = w.deliveredDay[b.id] ?: 0
            // A written-in time stands for a message sent before it arrived; it can never be later than the arrival.
            // Messages without one follow each other a minute apart (a group's back-and-forth doesn't all land at 21.15),
            // never later than now on the day they came.
            var step = 0
            out += b.msgs.map { m ->
                val time = if (m.time.isEmpty()) stepClock(t, step++, d) else if (laterThan(m.time, t)) t else m.time
                m.copy(time = time, day = d)
            }
            val pick = w.choices[b.id]
            if (pick != null && pick in b.replies.indices) { out += Msg(true, b.replies[pick].text, t, day = d); out += b.replies[pick].answer.map { it.copy(time = t, day = d) } }
            sentAfter(i + 1)
        }
        return out
    }

    /** True while unanswered beat [p] still holds other chats back: sent today, less than [HOLD_MAX] minutes ago. */
    private fun holding(p: Beat): Boolean {
        if ((w.deliveredDay[p.id] ?: w.day) < w.day) return false
        val t = w.delivered[p.id] ?: return true
        val m = (t.substring(0, 2).toIntOrNull() ?: return true) * 60 + (t.substring(3).toIntOrNull() ?: 0)
        return w.minutes - m < HOLD_MAX
    }

    /** Clock text [t] moved on [k] minutes, but not past now when [day] is today. */
    private fun stepClock(t: String, k: Int, day: Int): String {
        if (k == 0 || t.length != 5) return t
        val m = (t.substring(0, 2).toIntOrNull() ?: return t) * 60 + (t.substring(3).toIntOrNull() ?: return t) + k
        val cap = if (day == w.day) w.minutes else 23 * 60 + 59
        return World.clockText(minOf(m, maxOf(cap, m - k)))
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
        return w.galleryPhotos.filter { Content.photoTopic(thread, it.location) && it.location !in sentPlaces }.distinctBy { it.location }
    }

    fun sendPhoto(thread: String, photoId: Int): Boolean {
        val ph = w.galleryPhotos.firstOrNull { it.id == photoId } ?: return false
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
    /** How many messages from others in [thread] are not read yet, for the number on its row. */
    fun unreadCount(thread: String): Int = messages(thread).drop(seen(thread)).count { !it.fromMe }

    /** When a message came, as a chat list says it: the time today, "Kemarin", a weekday this week, else the date. */
    fun whenText(day: Int, time: String): String = when {
        day <= 0 || day == w.day -> time
        day == w.day - 1 -> "Kemarin"
        w.day - day < 7 -> Campus.DAY_NAMES[(day - 1).mod(7)]
        else -> Tanggal.text(day)
    }

    fun totalUnread(): Int = Content.threads.sumOf { unread(it.id) }

    /** Mark the first [n] messages of [thread] as seen (never fewer than before). */
    fun markSeen(thread: String, n: Int) {
        val size = messages(thread).size
        w.seen[thread] = maxOf(w.seen[thread] ?: 0, n.coerceAtMost(size))
        if (n >= size) beats(thread).forEach { w.readBeats += it.id }
    }

    fun markRead(thread: String) { beats(thread).forEach { w.readBeats += it.id }; w.seen[thread] = messages(thread).size }

    /** Money a reply would send or spend (positive), 0 if none. */
    fun replyCost(r: Reply): Long = -r.effects.filterIsInstance<Effect.Money>().sumOf { it.amount }.coerceAtMost(0)
    /** Whether you have the money a reply would spend ("Kakak kirim" with an empty wallet can't be picked). */
    fun canAfford(r: Reply): Boolean = replyCost(r) <= maxOf(0L, w.money)

    fun reply(beat: Beat, index: Int) {
        if (beat.id in w.choices || index !in beat.replies.indices) return
        if (!canAfford(beat.replies[index])) return
        w.choices[beat.id] = index
        Romance.touch(w, beat.thread)
        apply(beat.replies[index].effects)
        refresh()
    }

    /** When [thread] last had a message, as day * 1440 + minutes of arrival; -1 for none. */
    private fun lastActivity(thread: String): Int = beats(thread).maxOfOrNull { b ->
        val t = w.delivered[b.id] ?: ""
        val m = if (t.length == 5) (t.substring(0, 2).toIntOrNull() ?: 0) * 60 + (t.substring(3).toIntOrNull() ?: 0) else 0
        (w.deliveredDay[b.id] ?: 0) * 1440 + m
    } ?: -1

    /** Threads in the order the contact list shows them: newest activity first. */
    fun threadsByActivity(): List<Contact> = Content.threads.sortedWith(
        compareByDescending<Contact> { if (pendingReply(it.id) != null) 2 else if (unread(it.id) > 0) 1 else 0 }
            .thenByDescending { c -> lastActivity(c.id) }
            .thenBy { Content.threads.indexOf(it) }
    )

    // ---------------------------------------------------------------- places

    fun placeOpen(p: Place): Boolean = p.closedWhen.none { w.has(it) } && isUnlocked("place:" + p.id, p.locked) &&
        ((w.slot in p.open && (p.hours == null || w.minutes in p.hours)) || sceneWaitsAt(p.id))

    /**
     * A scene the story set at [placeId] can be played now, so the place lets you in outside its
     * usual hours (meeting Aira at Bukit Senja at noon, though the hill is for sunsets).
     */
    fun sceneWaitsAt(placeId: String): Boolean {
        val old = w.location
        w.location = placeId
        // Only a scene with its own hours on a set day (a meeting), not one that plays whenever you happen to come.
        val ok = (Content.scenes + Content.moreScenes).any { it.cond.at == placeId && it.cond.dayTo != Int.MAX_VALUE && it.cond.from > 0 && it.id !in w.doneEvents && it.cond.ok(w) }
        w.location = old
        return ok
    }

    // ---------------------------------------------------------------- unlocks

    /** Whether [key] is open: always when it was never [locked], else once unlocked in the story. */
    fun isUnlocked(key: String, locked: Boolean = true): Boolean = !locked || key in w.unlocked

    /** Open something that was locked, with a notice saying what appeared. */
    fun unlock(key: String) {
        if (!w.unlocked.add(key)) return
        notify("unlock", "Terbuka", Unlocks.label(key), key)
    }

    /** Minutes from your kos to [p]: the place's own number, or for the campus, as far as the kos you chose (see Kos.toCampus). */
    fun fromKos(p: Place): Int = if (p.id == Campus.PLACE) Kos.toCampus(w) ?: p.travel else p.travel + Kos.commute(w)

    /**
     * Minutes on the road from [a] to [b]. To or from your kos it is the place's own
     * number; between two other places it follows the distance on the Map (about 70
     * minutes per map unit, at least 5), never longer than going home and out again.
     */
    fun minutesBetween(a: Place, b: Place): Int = when {
        a.id == b.id -> 0
        a.id == "rumah" -> fromKos(b)
        b.id == "rumah" -> fromKos(a)
        else -> {
            val d = kotlin.math.hypot((a.x - b.x).toDouble(), (a.y - b.y).toDouble())
            minOf(maxOf(5, Math.round(70 * d).toInt()), fromKos(a) + fromKos(b))
        }
    }

    /** Minutes from where you are now to [p]. */
    fun travelCost(p: Place): Int = minutesBetween(Content.place(w.location), p)

    /** Energy the trip to [p] costs (0 when already there). */
    fun travelEnergy(p: Place): Int = if (p.id == w.location) 0 else Needs.travelEnergy(travelCost(p))

    /** Why the trip to [placeId] can't be made right now (too tired for a far place), or null. */
    fun travelBlocked(placeId: String): String? = Content.place(placeId).let { Needs.travelReason(w, it, travelCost(it)) }

    /**
     * Before sleeping away from your room: the trip home first (however tired), so the kos door and its
     * 22.00 lock apply. Returns the minutes it took.
     */
    fun goHomeToSleep(): Int {
        if (w.location == "rumah") return 0
        val p = Content.place("rumah")
        val m = travelCost(p)
        Needs.add(w, Needs.ENERGI, -travelEnergy(p))
        doing = 2
        try { advance(m) } finally { doing = 0 }
        w.location = "rumah"
        Kos.arriveHome(w)
        if (w.has(Kos.LOCKED_OUT)) notify("rumah", "Pintu kos sudah dikunci", "Lewat pukul 22.00, Bu Hartini sudah mengunci pintu. Malam ini kamu tidur di teras.")
        return m
    }

    /** Travel somewhere. Returns the scene that plays there, if any. */
    fun travel(placeId: String): Scene? {
        val p = Content.place(placeId)
        if (!placeOpen(p) || travelBlocked(placeId) != null) return null
        Needs.add(w, Needs.ENERGI, -travelEnergy(p))
        if (p.id != w.location) Needs.add(w, Needs.WARAS, -Needs.tripStress(travelCost(p)))
        doing = 2
        try { advance(travelCost(p)) } finally { doing = 0 }
        w.location = placeId
        if (placeId == "rumah") {
            Kos.arriveHome(w)
            if (w.has(Kos.LOCKED_OUT)) notify("rumah", "Pintu kos sudah dikunci", "Lewat pukul 22.00, Bu Hartini sudah mengunci pintu. Malam ini kamu tidur di teras.")
        }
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
        // A cost at the end of a scene (a shared bill, a ticket) that you can't pay: a friend covers it, and says so.
        val (owed, rest) = s.effects.partition { it is Effect.Money && it.amount < 0 && w.money < -it.amount }
        for (m in owed.filterIsInstance<Effect.Money>()) {
            val who = listOf("Bima", "Dita", "Nayla").first { name -> Content.contacts.any { it.name == name && Unlocks.contactOpen(w, it.id) } }
            notify("pay", "$who menalangi", "Uangmu kurang untuk ${m.label.lowercase()} (${Kos.rp(-m.amount)}). $who membayarkannya dulu: \"Santai, kapan-kapan saja.\"")
        }
        apply(rest)
        Content.laterMemory(s.id)?.let { newCgs += it }   // years two to four in Galeri > Kenangan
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

    /**
     * The phone rang out (nobody picked up in time): unlike turning a call down, this costs
     * nothing. The caller can be called back for the rest of that day and the call plays then.
     */
    fun missCall(c: Call) {
        w.doneEvents += c.id
        w.vars[MISSED + c.id] = w.day
        w.calls += CallRecord(w.day, w.minutes, c.contact, incoming = true, answered = false)
        val who = Content.contact(c.contact)?.name ?: c.contact
        notify("phone", "Panggilan tak terjawab", who + (if (c.id in StoryCalls.voicemail) " meninggalkan pesan suara." else ".") + " Telepon balik hari ini.", c.contact)
        refresh()
    }

    /** The story call behind a missed call in the log, when its caller left a voice message. */
    fun voicemailFor(r: CallRecord): Call? = if (r.answered || !r.incoming) null else Content.calls.firstOrNull {
        it.incoming && it.contact == r.contact && w.vars[MISSED + it.id] == r.day && it.id in StoryCalls.voicemail
    }

    /** The words of [c]'s voice message, made to fit the player. */
    fun voicemailText(c: Call): String = Persona.text(StoryCalls.voicemail[c.id] ?: "")

    /** Whether the voice message of [c] has been played. */
    fun voicemailHeard(c: Call): Boolean = (HEARD + c.id) in w.vars
    fun hearVoicemail(c: Call) { w.vars[HEARD + c.id] = w.day }

    /** A story call the player missed today and has not yet returned. */
    private fun missedToday(contact: String): Call? = Content.calls.firstOrNull {
        it.incoming && it.contact == contact && w.vars[MISSED + it.id] == w.day && (BACK + it.id) !in w.doneEvents
    }

    /** A call the story has waiting for the player to make to [contact] right now, if any (a missed call to return counts). */
    fun callWaiting(contact: String): Call? =
        Content.calls.firstOrNull { !it.incoming && it.contact == contact && it.id !in w.doneEvents && it.cond.ok(w) }
            ?: missedToday(contact)

    /** People the story is waiting for the player to call right now. */
    fun callsWaiting(): List<String> = (Content.calls.filter { !it.incoming && it.id !in w.doneEvents && it.cond.ok(w) }.map { it.contact } +
        Content.contacts.map { it.id }.filter { missedToday(it) != null }).distinct()

    /**
     * Call [contact]. Only a call the story has waiting goes through; it takes [STORY_CALL] minutes.
     * Any other call is not picked up, with a reason that fits the person and the hour, and
     * changes nothing: no time passes and nobody grows closer.
     */
    fun outgoingCall(contact: String): List<Line> {
        val story = callWaiting(contact)
        if (story != null) {
            w.calls += CallRecord(w.day, w.minutes, contact, incoming = false, answered = true)
            Romance.touch(w, contact)
            w.doneEvents += story.id
            if (story.incoming) w.doneEvents += BACK + story.id
            apply(story.effects)
            advance(STORY_CALL)
            return story.lines
        }
        w.calls += CallRecord(w.day, w.minutes, contact, incoming = false, answered = false)
        return listOf(Line.Say("", Content.busyReason(contact, w)))
    }

    // ------------------------------------------------------------- mail, news

    /** Newest first, by the day each mail came. */
    fun inbox(): List<Mail> = Content.mails.filter { mailHere(it) && it.id !in w.deletedMail }.reversed().sortedByDescending { mailDay(it) }
        // A mail whose reply closes within two days comes back to the top, so it isn't forgotten.
        .sortedByDescending { m -> replyBy(m)?.let { it - w.day <= 2 } == true }
    /** Deleted mails that arrived (Surel > Sampah), newest first; they can be put back. */
    fun trash(): List<Mail> = Content.mails.filter { mailHere(it) && it.id in w.deletedMail }.sortedByDescending { mailDay(it) }
    /** A mail by id, deleted or not: Kuliah's "Buka surel" still finds it. */
    fun mailById(id: String): Mail? = Content.mails.firstOrNull { it.id == id && mailHere(it) }
    /** A mail still waiting for your reply (some answer is still open). */
    fun needsReply(m: Mail): Boolean = m.actions.isNotEmpty() && !mailDone(m) && m.actions.any { w.day <= it.dayTo }
    /** The last day a reply can go, when there is a limit; null when none or no reply is waiting. */
    fun replyBy(m: Mail): Int? = if (!needsReply(m)) null else m.actions.filter { w.day <= it.dayTo }.maxOf { it.dayTo }.takeIf { it != Int.MAX_VALUE }
    /** A mail stays in the inbox once it arrived; it arrives while its cond (and its [Mail.show] test) holds. */
    private fun mailHere(m: Mail): Boolean = (MAIL_DAY + m.id) in w.vars || (m.cond.ok(w) && (m.show?.invoke(w) ?: true))
    /** What a mail says, for this save. */
    fun mailBody(m: Mail): String = m.live?.invoke(w) ?: m.body
    /** Surel's filter: Kampus (the university), Pay, or Pribadi (friends and shops). */
    fun mailKind(m: Mail): String = when {
        m.address.endsWith("@pay.sj") -> "Pay"
        m.address.endsWith("@unsenja.sj") && m.from != "Dita" -> "Kampus"
        else -> "Pribadi"
    }
    /** Tandai semua dibaca: every mail in the inbox, or of one kind. */
    fun markAllMailRead(kind: String? = null) { w.readMail += inbox().filter { kind == null || mailKind(it) == kind }.map { it.id } }

    fun unreadMail(): Int = if (!Unlocks.appOpen(w, "mail")) 0 else inbox().count { it.id !in w.readMail }
    fun mailDone(m: Mail): Boolean = "mail:" + m.id in w.doneEvents
    /** The day a mail arrived (older saves: its first possible day). */
    fun mailDay(m: Mail): Int = w.vars[MAIL_DAY + m.id] ?: maxOf(1, m.cond.dayFrom)

    fun mailAction(m: Mail, a: MailAction) {
        if (mailDone(m) || w.day > a.dayTo) return
        w.doneEvents += "mail:" + m.id
        apply(a.effects)
        refresh()
    }

    fun newsFeed(): List<News> = Content.news.filter { it.cond.ok(w) }.reversed()
    /** Kabar sebelumnya: the last five items no longer on the front page, so Berita is never empty. */
    fun newsEarlier(n: Int = 5): List<News> = Content.news.filter { it.cond.dayTo < w.day && it.cond.copy(dayTo = Int.MAX_VALUE).ok(w) }
        .sortedByDescending { it.cond.dayTo }.take(n)

    // ------------------------------------------------------------------ jobs

    fun jobKey(j: Job) = j.id + "@" + w.day
    /** Jobs offered today, whatever the time; [canWork] says which can be done right now. */
    fun jobsToday(): List<Job> = Content.jobs.filter { (it.cond.copy(slots = emptySet()).ok(w) && it.onShift(w.day) && Unlocks.jobOpen(w, it.id)) || jobKey(it) in w.jobsDone }
    /** Jobs that will be offered on a later [day], as far as can be told now. */
    fun jobsOn(day: Int): List<Job> = Content.jobs.filter { j ->
        day in j.cond.dayFrom..j.cond.dayTo && j.onShift(day) && j.cond.all.all { w.has(it) } && j.cond.none.none { w.has(it) } && Unlocks.jobOpen(w, j.id)
    }
    fun canWork(j: Job): Boolean = workBlocked(j) == null

    /** Why [j] can't be started now, or null. Jobs in the city are done where they are; nothing runs past midnight. */
    fun workBlocked(j: Job): String? = when {
        !j.onShift(w.day) && Unlocks.jobOpen(w, j.id) -> "Shift ${j.title}: ${j.shiftText}."
        !(j.cond.ok(w) && Unlocks.jobOpen(w, j.id)) || jobKey(j) in w.jobsDone -> "Bisa dikerjakan saat: " + j.cond.slots.joinToString(", ") { it.label }.ifEmpty { "kapan saja" }
        w.location == "bukit" -> "Tidak bisa bekerja dari sini."
        j.at != Campus.PLACE && w.location != j.at -> "Datang dulu ke ${Content.place(j.at).name} lewat Peta."
        w.minutes + j.minutes > 24 * 60 -> "Sudah terlalu malam untuk shift ${Reminders.duration(j.minutes)}."
        else -> Needs.workReason(w)
    }

    /** How many times today's [j] was started (see [startJob]). */
    fun jobTries(j: Job): Int = w.flags.count { it.startsWith(JOB_TRY + jobKey(j) + "#") }

    /** Note that [j] was started, so leaving halfway and starting over isn't free. */
    fun startJob(j: Job) { w.flags += JOB_TRY + jobKey(j) + "#" + (jobTries(j) + 1) }

    /** The best score [j] can still get today: 100, less 20 for each try left halfway, at least 50. */
    fun jobCap(j: Job): Int = (100 - 20 * (jobTries(j) - 1).coerceAtLeast(0)).coerceAtLeast(50)

    /**
     * Whether to offer "Mini game santai": the last two jobs both scored under 50 and it was
     * never offered before (once is enough; the player can still turn it on in Pengaturan).
     */
    fun shouldOfferRelaxed(): Boolean =
        !w.has(RELAXED_OFFERED) && w.jobsDone.values.toList().takeLast(2).let { it.size == 2 && it.all { s -> s < 50 } }

    fun markRelaxedOffered() { w.flags += RELAXED_OFFERED }

    /** The pay for [score]: 50% plus half the score, so 55% at the lowest score and 100% at 100. */
    fun jobPay(j: Job, score: Int): Long = j.pay * (50 + score.coerceIn(0, 100) / 2) / 100

    /** Finish a job with a score 0..100 (held to [jobCap]). Pay scales from 50% to 100%. */
    fun finishJob(j: Job, score: Int): Long {
        val s = score.coerceIn(0, jobCap(j))
        w.jobsDone[jobKey(j)] = s
        w.vars.remove("shift_lewat_" + j.id)
        val earned = jobPay(j, s)
        pay(earned, "Gaji: " + j.title)
        Surel.countWage(w, earned)   // the month's payslip in Surel
        apply(j.effects)
        w.location = j.at
        Needs.work(w, j.minutes)
        doing = 1
        try { advance(j.minutes) } finally { doing = 0 }
        return earned
    }

    // ------------------------------------------------------------------- pay

    fun send(to: String, amount: Long, note: String): Boolean {
        if (amount <= 0 || amount > w.money) return false
        val name = Content.contact(to)?.name ?: to
        val treat = Kiriman.isTreat(to, amount, w)
        pay(-amount, "Kirim ke $name" + if (note.isNotBlank()) " ($note)" else "")
        // The person answers in their chat, once a day each; Ibu and Ayah send it back when you are short.
        if (Content.threads.any { it.id == to }) {
            val key = "kiriman_${to}@${w.day}"
            val lines = if (key in w.flags) emptyList() else Kiriman.reply(to, amount, w.money, w)
            w.flags += key
            w.sent += SentPhoto(to, -1, beats(to).size, w.clock, lines, w.day, note = "Mengirim ${Kos.rp(amount)} lewat Pay" + if (note.isNotBlank()) ": $note" else "")
            if (lines.isNotEmpty()) notify("chat", name, lines.first(), to)
            // Ibu and Ayah send back every transfer while you are short, with a short word after the first.
            if (Kiriman.returns(to, w.money)) {
                pay(amount, "Dikembalikan $name")
                if (lines.isEmpty()) {
                    val again = if (to == "ibu") "Nak, yang ini juga Ibu kembalikan ya" else "Yang ini juga Ayah kembalikan, Nak"
                    w.sent[w.sent.lastIndex] = w.sent.last().copy(reply = listOf(again))
                    notify("chat", name, again, to)
                }
            }
            // Closeness: at most once a month for each person you send money to (not when it comes back).
            val month = "kiriman_dekat_${to}@" + Tanggal.calendarIndex(w.day) / 30
            if (!Kiriman.returns(to, w.money) && month !in w.flags && Content.contact(to) != null) { w.flags += month; apply(listOf(Effect.Var(to, 1))) }
        }
        if (treat) { w.flags += "traktir"; w.flags += "traktir_dibalas" }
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
        photoMemoryHere()?.let { newCgs += it }
        return p
    }

    /** The memory a photo taken here and now would open (Kamera hints at it), or null. */
    fun photoMemoryHere(): Int? = when {
        w.location == "taman" && w.slot == Slot.MALAM -> 2
        w.location == "bukit" && w.slot == Slot.MALAM && w.day == World.LAST_DAY -> 10
        else -> null
    }

    // ------------------------------------------------------------------ memo

    fun addMemo(title: String, text: String): Memo = Memo(w.nextId++, title, text, w.day).also { w.memos.add(0, it) }
    fun deleteMemo(id: Int) { w.memos.removeAll { it.id == id } }

    // ---------------------------------------------------------------- music

    fun trackUnlocked(t: Track): Boolean = t.unlock == null || w.has(t.unlock)

    // ------------------------------------------------------------------ web

    fun page(url: String): WebPage? = Content.pages.firstOrNull { it.url == url.trim().removePrefix("https://").removePrefix("http://").removeSuffix("/") && it.cond.ok(w) }

    // ------------------------------------------------------------- calendar

    fun calendarFor(day: Int): List<CalEvent> = (Content.calendar.filter { it.day == day && it.cond.ok(w) } + shiftsOn(day) + campusOn(day)).sortedBy { it.minutes }

    /** Kuliah in Kalender: quizzes and exams, assignment deadlines, and the club you joined (from Bab 1's end). */
    fun campusOn(day: Int): List<CalEvent> {
        if (!Life.bab1Done(w) || !Unlocks.appOpen(w, Campus.APP) || day < w.day) return emptyList()
        val out = ArrayList<CalEvent>()
        for (q in Campus.quizzes) if (q.day == day && Campus.quizKey(q) !in w.vars)
            out += CalEvent(day, World.clockText(Campus.course(q.course, q.day).start), "${q.title} ${Campus.course(q.course, q.day).name}", open = Campus.APP, waitable = false)
        for (t in Campus.tasks) if (t.due == day && t.given <= w.day && !Campus.taskDone(w, t))
            out += CalEvent(day, "23.59", "Batas tugas: ${t.title}", open = Campus.APP, waitable = false)
        Campus.joined(w)?.let { c ->
            if (Campus.weekday(day) == c.weekday && day >= Campus.FIRST_DAY && day >= Campus.clubFrom(w) && Campus.inLectures(day) && !Tanggal.noClass(day) && !Campus.met(w, c, day))
                out += CalEvent(day, World.clockText(c.start), "UKM: ${c.name}", open = "map:" + c.place)
        }
        return out
    }

    /** The shifts of the city jobs you have, on [day] (shown in the Calendar). */
    fun shiftsOn(day: Int): List<CalEvent> = Content.jobs.filter { it.shifts.isNotEmpty() && Lowongan.hired(w, it.id) && it.onShift(day) && day >= w.day }
        .map { j -> CalEvent(day, World.clockText(j.cond.slots.firstOrNull()?.start ?: (16 * 60)), "Shift: " + j.title, open = "map:" + j.at) }

    /** The next event today worth waiting for, at least [lead] minutes away. */
    fun nextEvent(): CalEvent? = calendarFor(w.day).firstOrNull { it.waitable && it.arrive > w.minutes }

    /** Pass the time until [ev] can be joined: ten minutes early, or on the hour when its scene starts then. */
    fun waitFor(ev: CalEvent) { if (ev.arrive > w.minutes) advance(ev.arrive - w.minutes) }

    /**
     * A plan before 07.00 (Salsa's dawn photos at 05.00, an early train): the phone wakes you half an
     * hour before, plus the trip there, like the sahur alarm. Never before 03.00.
     */
    private fun earlyAlarm() {
        val ev = calendarFor(w.day).firstOrNull { it.waitable && !it.allDay && it.minutes < 7 * 60 } ?: return
        val trip = ev.place?.let { id -> Content.places.firstOrNull { it.id == id }?.travel } ?: 0
        val at = (ev.minutes - 30 - trip).coerceAtLeast(3 * 60)
        if (at >= w.minutes) return
        w.minutes = at
        notify("calendar", "Alarm pagi", "Bangun %02d.%02d untuk ${Persona.text(ev.title)} pukul ${ev.time}.".format(at / 60, at % 60))
    }

    /** The scene that would play at [placeId] right now, without going there. */
    fun sceneAt(placeId: String): Scene? {
        val old = w.location
        w.location = placeId
        val s = sceneHere()
        w.location = old
        return s
    }

    companion object {
        /** Money a list of effects spends (positive), 0 if none. */
        fun costOf(fx: List<Effect>): Long = -fx.filterIsInstance<Effect.Money>().sumOf { it.amount }.coerceAtMost(0)
        const val MAIL_DAY = "surel_hari_"
        /** The sahur alarm, set at home during Ramadan: sleeping then wakes you at 03.30. */
        const val ALARM_SAHUR = "alarm_sahur"
        /** Set on Ramadan days and the eve of the first: the sahur alarm can be set then. */
        const val RAMADAN_NIGHTS = "malam_ramadan"
        /** Set on every day of Ramadan (Tanggal.ramadan). */
        const val RAMADAN = "bulan_ramadan"
        /** Minutes a phone call takes: one the story has waiting, and a short chat. */
        const val STORY_CALL = 10
        /** Keys for a story call that rang out ([vars]: the day) and for one returned ([doneEvents]). */
        const val MISSED = "missed:"
        const val BACK = "callback:"
        const val HEARD = "voicemail:"
        /** Minutes between one person's chat and someone else's (see deliverBeats). */
        const val CHAT_GAP = 20
        /** The longest an unanswered chat holds other people's messages back, in minutes. */
        const val HOLD_MAX = 60
        /** From this time on, a call with nothing to say goes unanswered. */
        /** A new game: starter memos and the first deliveries. */
        fun newWorld(): World {
            val w = World()
            val e = Engine(w)
            Needs.init(w)
            w.markDayStart()
            e.addMemo("Cari kos", "Survei kos lewat aplikasi Rumah: Bu Ratmi (murah, dekat rel), Kos Cempaka milik Bu Hartini (dekat kampus), Senja Residence (mahal). Kalau sampai hari 3 belum pilih, Ibu yang pesankan.")
            e.addMemo("Janji hari 1, jam 7 malam", "Ketemu Aira di Bukit Senja. Jangan telat lagi!")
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

/** Flag prefix for each start of a job: "kerja_coba:<job>@<day>#<n>". */
private const val JOB_TRY = "kerja_coba:"

/** Set once "Mini game santai" was offered after two low scores. */
private const val RELAXED_OFFERED = "tawar_santai"
