package com.rudi.game.story

/**
 * The Saran card on the home screen: what a player could do next, most urgent first, and the app it
 * opens ("app" or "app:ref"). Kept out of the phone so it can be tested.
 */
object Saran {

    fun of(e: Engine): Pair<String, String?> {
        val w = e.w
        need(e)?.let { return it }
        val lecture = lecture(e)
        // A class about to start (or started, door still open) comes before chats that can wait an hour.
        val c = Campus.courseOn(w.day)
        if (lecture != null && c != null && w.minutes >= c.start - 60) return lecture
        val reply = Content.threads.firstOrNull { e.pendingReply(it.id) != null }
        if (reply != null) return "Balas pesan dari ${reply.name}" to "chat"
        e.callsWaiting().firstOrNull()?.let { return "Telepon ${Content.contact(it)?.name ?: it}. Dia menunggu kabarmu" to "phone" }
        // A mail read but not answered, whose reply closes soon.
        if (Unlocks.appOpen(w, "mail")) e.inbox().firstOrNull { m -> e.replyBy(m)?.let { it - w.day in 0..2 } == true }?.let { m ->
            return "Balas surel dari ${m.from} sampai ${Tanggal.text(e.replyBy(m)!!)}" to "mail:" + m.id
        }
        val here = e.sceneHere()
        if (here != null) return "Sesuatu menunggumu di ${Content.place(w.location).name}" to "map"
        if (lecture != null) return lecture
        // A makeup exam Pak Seno granted, today.
        Susulan.today(w)?.let { q -> if (w.minutes < Susulan.UNTIL) return "Ujian susulan ${Campus.course(q.course, q.day).name} hari ini, ${World.clockText(Susulan.FROM)} sampai ${World.clockText(Susulan.UNTIL)} di Kampus" to (if (w.location == Campus.PLACE) Campus.APP else "map:" + Campus.PLACE) }
        val open = (Content.scenes + Content.moreScenes).filter { it.id !in w.doneEvents && it.cond.copy(at = null).ok(w) }
            .mapNotNull { it.cond.at }.distinct().filter { e.placeOpen(Content.place(it)) && e.travelBlocked(it) == null }
        // Two places at once is a real choice: say so, the player only has time for one.
        if (open.size >= 2) return "Pilih: " + open.joinToString(" atau ") { Content.place(it).name } + ". Waktunya hanya cukup untuk satu" to "map"
        if (open.size == 1) return "Pergi ke ${Content.place(open[0]).name} lewat Peta" to "map:" + open[0]
        if (w.day == World.LAST_DAY && w.ending == null) return if (w.slot == Slot.MALAM) "Festival Lentera sudah mulai di Bukit Senja" to "map" else "Malam ini Festival Lentera. Tunggu sampai malam" to "calendar"
        // A new mail that asks for an answer, or came today (not pay slips or promotions, which only mark the icon).
        if (Unlocks.appOpen(w, "mail")) e.inbox().firstOrNull { m -> m.id !in w.readMail && (e.needsReply(m) || (e.mailDay(m) == w.day && !routineMail(m))) }?.let { m ->
            return "Ada surel baru dari ${m.from}" to "mail:" + m.id
        }
        // An assignment due today or tomorrow.
        if (Unlocks.appOpen(w, Campus.APP)) Campus.tasksOpen(w).filter { it.due - w.day in 0..1 }.minByOrNull { it.due }?.let { t ->
            return "Tugas ${t.title} batasnya ${if (t.due == w.day) "hari ini" else "besok"}. Kerjakan di rumah atau di Kampus" to Campus.APP
        }
        // The club you joined meets within the hour.
        Campus.joined(w)?.let { c ->
            if (Campus.weekday(w.day) == c.weekday && w.day >= Campus.FIRST_DAY && !Campus.met(w, c, w.day) && w.minutes in (c.start - 60)..(c.start + 30))
                return "Kegiatan ${c.name} pukul ${World.clockText(c.start)} di ${Content.place(c.place).name}" to (if (w.location == c.place) Campus.APP else "map:" + c.place)
        }
        if (Needs.workReason(w) != null) return if (w.location == "rumah") "Kamu kelelahan. Istirahat dulu, atau tidur lewat Kalender" to "calendar" else "Kamu kelelahan. Pulang dan istirahat" to "map:rumah"
        val job = e.jobsToday().firstOrNull { e.canWork(it) }
        if (job != null) return "Ada pekerjaan: ${job.title}" to "work"
        if (e.canSleep) return "Sudah malam. Tidur lewat Kalender" to "calendar"
        return "Jelajahi kota lewat Peta, atau tunggu waktu berlalu di Kalender" to "map"
    }

    /** Mail that only marks the icon: pay slips and shop promotions. */
    private fun routineMail(m: Mail) = "slip" in m.id || m.subject.startsWith("Promo") || m.subject.startsWith("Slip")

    /**
     * Health, food and drink before anything else, in the words of the Needs warnings, with where to fix it.
     * While fasting in daylight hunger is expected: the card says when magrib is instead of sending you to eat.
     */
    fun need(e: Engine): Pair<String, String?>? {
        val w = e.w
        if (w.ending != null) return null
        val sehat = Needs.get(w, Needs.SEHAT); val makan = Needs.get(w, Needs.MAKAN); val minum = Needs.get(w, Needs.MINUM)
        val home = w.location == "rumah"
        val warungOpen = e.placeOpen(Content.place("warung"))
        fun eatAt(what: String): Pair<String, String?> = when {
            // Too ill to go on: the sick may break the fast, so the card sends you to eat (fainting costs more).
            Puasa.tooIll(w) -> "Kesehatanmu hampir habis. Boleh berbuka karena sakit, lalu ganti di hari lain. " + (if (home) "Makan dan minum di Rumah" else if (warungOpen) "Beli di Warung Bu Sri" else "Pulang dan makan di Rumah") to
                (if (home) "rumah" else if (warungOpen) "map:warung" else "map:rumah")
            Puasa.fasting(w) -> "$what Tahan sampai magrib, ${World.clockText(Puasa.MAGRIB)}" to "calendar"
            home -> "$what Makan di Rumah, atau beli di Warung Bu Sri" to "rumah"
            warungOpen -> "$what Beli di Warung Bu Sri, atau pulang dan makan di Rumah" to "map:warung"
            else -> "$what Pulang dan makan di Rumah" to "map:rumah"
        }
        if (makan < 20 || minum < 20) {
            val what = when {
                makan == 0 -> "Kamu kelaparan. Kesehatanmu turun pelan-pelan."
                minum == 0 -> "Kamu kehausan. Kesehatanmu turun pelan-pelan."
                makan < 20 && minum < 20 -> "Kamu lapar dan haus."
                makan < 20 -> "Kamu lapar."
                else -> "Kamu haus."
            }
            return eatAt(what)
        }
        if (sehat < 30) return (if (sehat <= 10) "Kesehatanmu hampir habis. Kalau sampai 0, kamu pingsan. " else "Badanmu kurang sehat. ") +
            (if (home) "Istirahat atau tidur lewat Kalender" else "Pulang dan istirahat") to (if (home) "calendar" else "map:rumah")
        return null
    }

    /** Today's class while you can still go in: where, when, and whether there is a quiz. */
    fun lecture(e: Engine): Pair<String, String?>? {
        val w = e.w
        if (w.ending != null || !Unlocks.appOpen(w, Campus.APP)) return null
        val c = Campus.courseOn(w.day) ?: return null
        if (Campus.attended(w, c, w.day) || w.minutes > c.start + Campus.LATE) return null
        val quiz = if (Campus.quizzes.any { it.course == c.id && it.day == w.day }) ", ada kuis" else ""
        val there = w.location == Campus.PLACE
        val text = if (w.minutes > c.start) "Kuliah ${c.name} sudah mulai$quiz. Masih boleh masuk sampai ${World.clockText(c.start + Campus.LATE)}"
            else "Kuliah ${c.name} pukul ${World.clockText(c.start)} di ${Content.place(Campus.PLACE).name}$quiz"
        return (if (there) "$text. Buka Kuliah" else text) to (if (there) Campus.APP else "map:" + Campus.PLACE)
    }
}
