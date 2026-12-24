package com.rudi.game

import com.rudi.game.story.Campus
import com.rudi.game.story.Life
import com.rudi.game.story.Tanggal
import com.rudi.game.story.Txn
import com.rudi.game.story.World
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Review of 24 December: church holidays on their weekdays, one Imlek, Nyepi and Waisak a year, Pay history kept apart. */
class MovingHolidayTest {

    private fun of(id: String) = Tanggal.lunarHolidays.filter { it.first == id }.map { it.third }

    @Test fun goodFridayIsAFridayAndAscensionAThursday() {
        val friday = of("jumat_agung"); val ascension = of("kenaikan")
        assertTrue("every spring has Good Friday: $friday", friday.size >= 7)
        for (d in friday) assertEquals("Jumat Agung on day $d", "Jumat", Campus.dayName(d))
        for (d in ascension) assertEquals("Kenaikan on day $d", "Kamis", Campus.dayName(d))
        for (d in friday) {
            val (_, m, _) = Tanggal.of(d)
            assertTrue("Good Friday in March or April (day $d, month $m)", m in 3..4)
            assertTrue("Ascension 41 days after Good Friday", (d + 41) in ascension)
        }
        // On the calendar too, Easter Sunday follows the first full moon from 21 March.
        for (d in friday) assertTrue("full moon in the week before Easter (day $d)", (d - 5..d + 2).any { Life.moonPhase(it) in 0.45..0.55 })
    }

    @Test fun imlekNyepiWaisakOnceEveryYear() {
        for (id in listOf("imlek", "nyepi", "waisak")) {
            val years = of(id).map { Tanggal.firstOf(it).third }
            assertEquals("$id once a year: $years", years.distinct(), years)
            assertEquals("$id in each of the eight calendar years: $years", (1..8).toList(), years)
        }
    }

    @Test fun payHistoryKeepsMoneyInAndOutApart() {
        val w = World()
        w.day = 200
        var balance = 0L
        for (d in 20..120 step 2) {
            w.txns += Txn(d, 600, 50_000, "Gaji kafe"); balance += 50_000
            w.txns += Txn(d, 700, -20_000, "Makan siang"); balance -= 20_000
        }
        val paydays = w.paydays()
        val sum = w.txns.sumOf { it.amount }
        w.prune()
        assertEquals("paydays counted after folding", paydays, w.paydays())
        assertEquals("balance unchanged", sum, w.txns.sumOf { it.amount })
        val summaries = w.txns.filter { it.label.startsWith(World.SUMMARY) }
        assertTrue(summaries.isNotEmpty())
        assertTrue(summaries.any { it.amount > 0 && "uang masuk" in it.label })
        assertTrue(summaries.any { it.amount < 0 && "uang keluar" in it.label })
        w.day = 400; w.prune()
        assertEquals("paydays still counted", paydays, w.paydays())
        assertEquals(sum, w.txns.sumOf { it.amount })
    }

    @Test fun nightlyPruneKeepsTwoSummariesAMonth() {
        val w = World()
        val start = 300
        for (d in start until start + 180) {
            w.day = d
            w.txns += Txn(d, 600, 40_000, "Gaji kafe")
            w.txns += Txn(d, 700, -15_000, "Beli: Mi instan")
            w.prune()
        }
        val summaries = w.txns.filter { it.count > 0 }
        assertTrue("summaries made", summaries.size >= 4)
        val perMonth = summaries.groupBy { com.rudi.game.story.Tanggal.of(it.day).let { d -> d.third * 12 + d.second } }
        for ((m, l) in perMonth) assertTrue("month $m has ${l.size} summaries", l.size <= 2)
        assertEquals("every payday counted", 180, w.paydays())
        assertEquals("balance kept", 180L * 25_000, w.txns.sumOf { it.amount })
        assertEquals("folded payments counted", w.txns.filter { it.count > 0 }.sumOf { it.count } + w.txns.count { it.count == 0 }, 360)
        // The save keeps the count: a reload reads the same summaries back.
        val back = World.fromJson(w.toJson())
        assertEquals(w.txns, back.txns)
    }

    @Test fun lastMonthRecap() {
        val w = World()
        w.day = 300
        val (_, m, _) = com.rudi.game.story.Tanggal.of(300)
        var d = 300
        while (com.rudi.game.story.Tanggal.of(d).second == m) d++
        w.day = d + 2
        w.txns += Txn(300, 600, 500_000, "Kiriman Ibu")
        w.txns += Txn(300, 700, -350_000, "Sewa Kos Melati")
        w.txns += Txn(301, 700, -20_000, "Beli: Mi instan")
        val r = com.rudi.game.story.PayRecap.lastMonth(w)!!
        assertEquals(500_000L, r.income)
        assertEquals(370_000L, r.spending)
        assertEquals("Sewa kos", r.top.first().first)
    }
}
