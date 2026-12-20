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
        val place = ev.place
        if (place != null) {
            if (ev.day == World.LAST_DAY && place == "bukit" && "festival" in w.doneEvents) return true
            return (Content.scenes + Content.moreScenes).any { s ->
                s.cond.at == place && ev.day in s.cond.dayFrom..s.cond.dayTo && s.id in w.doneEvents
            }
        }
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
        return e.calendarFor(w.day).filter { it.waitable && it.minutes > w.minutes && !attended(w, it) }
    }

    private fun key(ev: CalEvent) = "pengingat:" + ev.day + "@" + ev.time + ":" + ev.title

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
            e.notify("calendar", "Pengingat", ev.title + " pukul " + ev.time + " (" + duration(ev.minutes - w.minutes) + " lagi)", ev.day.toString())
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
            ev.minutes < end && ev.open != "work" && (ev.place == null || ev.place != dest)
        }
    }

    /** The appointment that sleeping now would miss, or null. */
    fun wouldSkipSleep(e: Engine): CalEvent? = wouldSkip(e, 24 * 60, dest = "rumah")

    /**
     * The question before going ahead, e.g. "Kalau bekerja 3 jam, kamu akan melewatkan
     * Ketemu Aira di Bukit Senja pukul 19.00. Tetap lanjut?". [what] says what the
     * player is about to do ("bekerja 3 jam", "tidur sekarang").
     */
    fun question(what: String, ev: CalEvent): String =
        "Kalau $what, kamu akan melewatkan ${ev.title} pukul ${ev.time}. Tetap lanjut?"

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
