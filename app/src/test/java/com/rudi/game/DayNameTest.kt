package com.rudi.game

import com.rudi.game.story.Campus
import com.rudi.game.story.Content
import com.rudi.game.story.Line
import com.rudi.game.story.Msg
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every "Kamis, hari ke-27" in the story must name the day the game's calendar gives it. */
class DayNameTest {

    private val names = "Senin|Selasa|Rabu|Kamis|Jumat|Sabtu|Minggu"
    private val near = Regex("($names)\\b[^.!?\"]{0,25}?hari ke-(\\d+)")

    private fun lines(ls: List<Line>): List<String> = ls.flatMap { l ->
        when (l) {
            is Line.Say -> listOf(l.text)
            is Line.Choose -> l.options.flatMap { listOf(it.text) + lines(it.then) }
            else -> emptyList()
        }
    }

    private fun texts(): List<String> {
        fun msgs(m: List<Msg>) = m.map { it.text }
        return Content.beats.flatMap { b -> msgs(b.msgs) + b.replies.flatMap { listOf(it.text) + msgs(it.answer) } } +
            (Content.scenes + Content.moreScenes).flatMap { lines(it.lines) } +
            Content.mails.flatMap { listOf(it.subject, it.body) + it.actions.map { a -> a.reply } } +
            Content.calendar.map { it.title }
    }

    @Test
    fun dayNamesMatchTheCalendar() {
        val wrong = texts().flatMap { t -> near.findAll(t).map { m -> Triple(t, m.groupValues[1], m.groupValues[2].toInt()) }.toList() }
            .filter { (_, name, day) -> Campus.dayName(day) != name }
            .map { (t, name, day) -> "$name tapi hari ke-$day adalah ${Campus.dayName(day)}: $t" }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    @Test
    fun eachDatedEventFallsOnASensibleDay() {
        // Campus events (lectures, group work, supervision) are on weekdays, not the weekend.
        val bad = Content.calendar.filter { it.place == Campus.PLACE && it.day > 14 && Campus.weekday(it.day) < 0 }
            .map { "${it.title} hari ke-${it.day} (${Campus.dayName(it.day)})" }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
