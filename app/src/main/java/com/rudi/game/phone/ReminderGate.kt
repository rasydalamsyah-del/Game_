package com.rudi.game.phone

import com.rudi.game.story.Reminders

/**
 * Before something that takes [minutes] (work, a trip, waiting, a Rumah activity):
 * when it would carry the clock past one of today's appointments in the Kalender,
 * ask first ("Kalau [what], kamu akan melewatkan ... Tetap lanjut?"), else just [go].
 * [dest] is where the player ends up. Off with the "Pengingat acara" setting.
 */
fun PhoneHost.unlessSkipping(minutes: Int, what: String, dest: String? = engine.w.location, go: () -> Unit) =
    ask(Reminders.wouldSkip(engine, minutes, dest)?.let { Reminders.question(what, it, engine.w.minutes) }, go)

/** The same before sleeping: every appointment still ahead today would be missed. */
fun PhoneHost.unlessSkippingSleep(go: () -> Unit) =
    ask(Reminders.wouldSkipSleep(engine)?.let { Reminders.question("tidur sekarang", it, engine.w.minutes) }, go)

private fun PhoneHost.ask(question: String?, go: () -> Unit) {
    if (question == null) go() else overlay.confirm(question, "Tetap lanjut", "Batal") { go() }
}
