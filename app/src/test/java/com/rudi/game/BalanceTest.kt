package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Content
import com.rudi.game.story.Days
import com.rudi.game.story.Effect
import com.rudi.game.story.Engine
import com.rudi.game.story.HomeLife
import com.rudi.game.story.Needs
import com.rudi.game.story.World
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** How thirst and sanity move over whole days: neither should run dry nor stay pinned at 100. */
class BalanceTest {

    private fun n(e: Engine, name: String) = Needs.get(e.w, name)
    private fun act(id: String) = HomeLife.all.first { it.id == id }

    /** A new game on the morning of [day], with every place open. */
    private fun dayOf(day: Int): Engine = Engine(Engine.newWorld()).also { e ->
        while (e.w.day < day) e.sleep()
        for (p in Content.places) e.w.unlocked += "place:" + p.id
    }

    @Test
    fun thirstIsOnePointEveryFortyMinutes() {
        val e = dayOf(2)
        e.travel("taman")
        val from = e.w.minutes; val minum = n(e, Needs.MINUM)
        e.advance(240)
        assertEquals(minum - ((from + 240) / 40 - from / 40), n(e, Needs.MINUM))
        // A day out on two drinks (morning and evening at home) never runs dry.
        assertTrue(Needs.LOWERS[Needs.MINUM]!!.contains("40 menit"))
    }

    @Test
    fun sanityGainsCountLessNearTheTop() {
        assertEquals(10, Needs.soften(50, 10))
        assertEquals(10, Needs.soften(70, 10))
        assertEquals(5, Needs.soften(80, 10))      // half above 80
        assertEquals(8, Needs.soften(75, 10))      // 5 full, then 5 at half (rounded up)
        assertEquals(2, Needs.soften(90, 8))       // a quarter above 90
        assertEquals(1, Needs.soften(99, 1))
        val e = dayOf(2)
        Needs.set(e.w, Needs.WARAS, 95)
        e.apply(listOf(Effect.Need(Needs.WARAS, 15)))
        assertTrue(n(e, Needs.WARAS) in 96..99)
        // Losses are not softened.
        e.apply(listOf(Effect.Need(Needs.WARAS, -10)))
        assertTrue(n(e, Needs.WARAS) in 86..89)
    }

    @Test
    fun aGoodMoodFadesAndHardThingsWeighOnYou() {
        // Above calm, a good mood fades back on its own, but not below calm.
        val e = dayOf(2)
        e.travel("taman")
        Needs.set(e.w, Needs.WARAS, 90)
        e.advance(6 * 60)
        assertTrue("faded to ${n(e, Needs.WARAS)}", n(e, Needs.WARAS) in Needs.CALM until 90)
        e.advance(10 * 60)
        assertTrue(n(e, Needs.WARAS) >= Needs.CALM)
        // Rain wears you down when you're out in it; a dry day out does not.
        val dry = dayOf(Days.AFTER_RAIN); dry.travel("taman"); Needs.set(dry.w, Needs.WARAS, 60); dry.advance(180)
        val wet = dayOf(Days.RAIN); wet.travel("taman"); Needs.set(wet.w, Needs.WARAS, 60); wet.advance(180)
        assertEquals(60, n(dry, Needs.WARAS))
        assertTrue(n(wet, Needs.WARAS) <= 58)
        // A long trip costs a little; a short one doesn't.
        val far = dayOf(2); Needs.set(far.w, Needs.WARAS, 60); val stress = Needs.tripStress(far.travelCost(Content.place("kantor"))); far.travel("kantor")
        val near = dayOf(2); Needs.set(near.w, Needs.WARAS, 60); near.travel("taman")
        assertEquals(60 - stress, n(far, Needs.WARAS))
        assertTrue(stress >= 1)
        assertEquals(60, n(near, Needs.WARAS))
        // A quarrel or broken promise (closeness lost) weighs on the mind; other numbers don't.
        val q = dayOf(2); Needs.set(q.w, Needs.WARAS, 60)
        q.apply(listOf(Effect.Var("bima", -1)))
        assertEquals(60 - Needs.HURT, n(q, Needs.WARAS))
        q.apply(listOf(Effect.Var("bima", 1), Effect.Var("skor", -5)))
        assertEquals(60 - Needs.HURT, n(q, Needs.WARAS))
    }

    /** Every reading of the bars through [block], taken after each step. */
    private fun watch(e: Engine, block: (step: () -> Unit) -> Unit): List<Map<String, Int>> {
        val out = ArrayList<Map<String, Int>>()
        block { out += Needs.ALL.associateWith { n(e, it) } }
        return out
    }

    /** Work, lunch out, a walk in the park, home for TV: water only at home, morning and night. */
    private fun normalDays(e: Engine) = watch(e) { look ->
        for (day in 2..World.LAST_DAY) {
            e.sleep(); look()
            HomeLife.doIt(e, act("minum")); e.apply(Needs.HOME_ACTIONS[1].effects); look()
            e.travel("kantor"); look()
            e.jobsToday().firstOrNull { e.canWork(it) }?.let { e.finishJob(it, 80) } ?: e.advance(180); look()
            e.travel("warung"); e.apply(listOf(Effect.Need(Needs.MAKAN, 35))); look()
            e.travel("kantor")
            e.jobsToday().firstOrNull { e.canWork(it) }?.let { e.finishJob(it, 80) } ?: e.advance(150); look()
            e.travel("taman"); e.advance(60); look()
            e.travel("rumah"); HomeLife.doIt(e, act("minum")); e.apply(listOf(Effect.Need(Needs.MAKAN, 25))); look()
            HomeLife.doIt(e, act("tv")); HomeLife.doIt(e, act("mandi")); look()
            if (e.w.minutes < 22 * 60) e.advance(22 * 60 - e.w.minutes); look()
        }
    }

    @Test
    fun aNormalDayKeepsSanityInTheMiddleAndWaterLasts() {
        val seen = normalDays(dayOf(1))
        val waras = seen.map { it[Needs.WARAS]!! }
        assertTrue("sanity ${waras.min()}..${waras.max()}", waras.all { it in 40..85 })
        assertTrue("never pinned at 100", waras.none { it >= 100 })
        assertTrue("work days cost something", waras.min() < Needs.CALM)
        assertTrue("water lasts: ${seen.minOf { it[Needs.MINUM]!! }}", seen.all { it[Needs.MINUM]!! > 0 })
    }

    @Test
    fun aDayFullOfFunStaysBelowTheTop() {
        val e = dayOf(1)
        e.w.bag["konsol"] = 1
        val seen = watch(e) { look ->
            for (day in 2..World.LAST_DAY) {
                e.sleep()
                HomeLife.doIt(e, act("minum")); e.apply(Needs.HOME_ACTIONS[1].effects)
                for (id in listOf("tv", "konsol", "bersih", "mandi")) { HomeLife.doIt(e, act(id)); look() }
                e.travel("gym"); HomeLife.doIt(e, act("latihan")); look()
                e.travel("kafe"); e.apply(listOf(Effect.Need(Needs.MINUM, 20), Effect.Need(Needs.WARAS, 5))); e.advance(60); look()
                e.travel("rumah"); HomeLife.doIt(e, act("minum")); HomeLife.doIt(e, act("tv")); look()
                if (e.w.minutes < 22 * 60) e.advance(22 * 60 - e.w.minutes); look()
            }
        }
        val waras = seen.map { it[Needs.WARAS]!! }
        assertTrue("fun lifts you: ${waras.max()}", waras.max() > 85)
        assertTrue("but not to 100: ${waras.max()}", waras.max() < 100)
    }

    @Test
    fun autoPlayDaysNeitherPinSanityNorRunDry() {
        for (st in AutoPlay.styles) for (days in 1 until World.LAST_DAY) {
            val e = Engine(Engine.newWorld())
            AutoPlay.run(e, st.id, days)
            assertTrue("${st.id} day $days sanity ${n(e, Needs.WARAS)}", n(e, Needs.WARAS) < 100)
            assertTrue("${st.id} day $days drink ${n(e, Needs.MINUM)}", n(e, Needs.MINUM) > 0)
            assertTrue("${st.id} day $days health ${n(e, Needs.SEHAT)}", n(e, Needs.SEHAT) > 50)
        }
    }

    @Test
    fun wornOutBodyAndMindWearHealthAndSleepHealsSlowly() {
        // Worn out in mind: one point of health every two hours.
        val e = dayOf(2)
        e.travel("taman")
        Needs.set(e.w, Needs.SEHAT, 80); Needs.set(e.w, Needs.WARAS, 10)
        val from = e.w.minutes
        e.advance(240)
        assertEquals(80 - ((from + 240) / 120 - from / 120), n(e, Needs.SEHAT))
        // Rested and calm: health stays.
        val ok = dayOf(2); ok.travel("taman"); Needs.set(ok.w, Needs.SEHAT, 80); ok.advance(240)
        assertEquals(80, n(ok, Needs.SEHAT))
        // A fed night heals three points, so a sick body takes a few nights to recover.
        val s = dayOf(2); Needs.set(s.w, Needs.SEHAT, 60); Needs.set(s.w, Needs.MAKAN, 60); Needs.set(s.w, Needs.MINUM, 60)
        Needs.sleep(s.w)
        assertEquals(63, n(s, Needs.SEHAT))
    }
}
