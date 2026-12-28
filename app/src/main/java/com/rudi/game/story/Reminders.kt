package com.rudi.game.story

/**
 * Reminders for today's appointments in the Kalender: a notice about an hour before
 * each one, and a check the apps make before work, a trip, waiting, sleeping or a
 * Rumah activity would carry the clock past one ([wouldSkip]).
 *
 * Only appointments count: events that can be waited for ([CalEvent.waitable]) that
 * the player hasn't attended yet. Deadlines (the weekly report) don't. The apps turn
 * both parts off with the "Pengingat acara" setting through [enabled].
 */
object Reminders {

    /** Off: no reminder notices and no confirm before skipping an appointment. */
    var enabled = true

    /** How long before an appointment the reminder comes. */
    const val LEAD = 60

    /** Whether the scene that belongs to [ev] has been played (or its job done). */
    fun attended(w: World, ev: CalEvent): Boolean {
        // The club's afternoon: attended once you went (Campus.met), not by a scene at its place.
        if (ev.title.startsWith("UKM: ")) return Campus.clubs.any { "UKM: " + it.name == ev.title && Campus.met(w, it, ev.day) }
        // A city job's shift counts as attended once today's shift is done (jobsDone), not by a scene at its place.
        if (ev.title.startsWith("Shift: ")) {
            val job = Content.jobs.firstOrNull { "Shift: " + it.title == ev.title } ?: return false
            return w.jobsDone.keys.any { it.startsWith(job.id + "@" + ev.day) || it == job.id + "@" + ev.day }
        }
        val place = ev.place
        if (place != null) {
            if (ev.day == World.LAST_DAY && place == "bukit" && "festival" in w.doneEvents) return true
            return (Content.scenes + Content.moreScenes).any { s ->
                s.cond.at == place && ev.day in s.cond.dayFrom..s.cond.dayTo && s.id in w.doneEvents
            }
        }
        if (Susulan.isMakeup(ev)) return false     // its line leaves Kalender once taken (Cond none = done)
        if (ev.open == "work") {
            // "Susun presentasi bersama Dita (Kerja)" is the job "Presentasi bersama Dita".
            val title = ev.title.lowercase()
            val job = Content.jobs.firstOrNull { title.contains(it.title.lowercase()) } ?: return false
            return w.jobsDone.keys.any { it.startsWith(job.id + "@") }
        }
        return false
    }

    /** Today's appointments still ahead, earliest first. */
    fun upcoming(e: Engine): List<CalEvent> {
        val w = e.w
        if (w.ending != null) return emptyList()
        // An appointment whose hour has come still counts while its scene can be played.
        return e.calendarFor(w.day).filter { it.waitable && (it.minutes > w.minutes || (it.place != null && w.minutes < it.until)) && !attended(w, it) }
    }

    fun key(ev: CalEvent) = "pengingat:" + ev.day + "@" + ev.time + ":" + ev.title

    /**
     * Raise the reminder for each appointment that is [LEAD] minutes away or less, once
     * each (also when the clock jumped past the one-hour mark). Called from [Engine.refresh].
     */
    fun tick(e: Engine) {
        if (!enabled) return
        val w = e.w
        for (ev in upcoming(e)) {
            if (w.minutes < ev.minutes - LEAD) continue
            val k = key(ev)
            if (k in w.announced) continue
            w.announced += k
            e.notify("calendar", "Pengingat", ev.title + " pukul " + ev.time + (if (ev.minutes > w.minutes) " (" + duration(ev.minutes - w.minutes) + " lagi)" else " (sudah mulai, masih sempat sampai " + World.clockText(ev.until) + ")"), ev.day.toString())
        }
    }

    /**
     * The appointment that spending [minutes] now would carry the clock past, or null.
     * [dest] is where the player will be afterwards: an appointment there isn't missed
     * (going to it, or waiting where it happens). Work appointments ("... (Kerja)") are
     * left out: the job can be done from anywhere while it is offered.
     */
    fun wouldSkip(e: Engine, minutes: Int, dest: String? = e.w.location): CalEvent? {
        if (!enabled || minutes <= 0) return null
        val w = e.w
        val end = (w.minutes + minutes).coerceAtMost(24 * 60)
        return upcoming(e).firstOrNull { ev ->
            // One not started yet is missed once the clock passes its hour; one under way, once its scene has closed.
            val missAt = if (ev.minutes > w.minutes) ev.minutes else ev.until
            missAt < end && ev.open != "work" && (ev.place == null || ev.place != dest)
        }
    }

    /** The appointment that sleeping now would miss, or null. */
    fun wouldSkipSleep(e: Engine): CalEvent? = wouldSkip(e, 24 * 60, dest = "rumah")

    /**
     * The question before going ahead, e.g. "Kalau bekerja 3 jam, kamu akan melewatkan
     * Ketemu Aira di Bukit Senja pukul 19.00. Tetap lanjut?". [what] says what the
     * player is about to do ("bekerja 3 jam", "tidur sekarang").
     */
    fun question(what: String, ev: CalEvent, now: Int = 0): String =
        if (now >= ev.minutes) "Kalau $what, kamu akan melewatkan ${ev.title}. Acaranya sudah mulai pukul ${ev.time}, tapi masih sempat sampai ${World.clockText(ev.until)}. Tetap lanjut?"
        else "Kalau $what, kamu akan melewatkan ${ev.title} pukul ${ev.time}. Tetap lanjut?"

    /** "1 jam", "1 jam 30 menit", "45 menit". */
    fun duration(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h == 0 -> "$m menit"
            m == 0 -> "$h jam"
            else -> "$h jam $m menit"
        }
    }
}
