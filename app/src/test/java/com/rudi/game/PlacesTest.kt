package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.Slot
import com.rudi.game.story.World
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class PlacesTest {

    private val required = listOf(
        "rumah", "kantor", "kafe", "taman", "bukit", "stasiun", "pasar",
        "warung", "minimarket", "mall", "toko_bunga", "gym", "pantai", "rumah_sakit",
        "masjid", "gereja", "lapangan", "sekolah", "bioskop",
    )
    private val lockedAtStart = setOf("gym", "pantai", "bioskop", "mall", "sekolah")
    private val kinds = setOf("rumah", "kerja", "belanja", "hiburan", "ibadah", "kesehatan", "alam", "umum")

    private fun at(e: Engine, minutes: Int) { e.w.minutes = minutes }

    @Test
    fun idsAreUniqueAndRequiredOnesExist() {
        val ids = Content.places.map { it.id }
        assertEquals("place ids unique", ids.size, ids.toSet().size)
        for (id in required) assertTrue("missing place $id", id in ids)
    }

    @Test
    fun everyPlaceIsDescribedAndOnTheMap() {
        for (p in Content.places) {
            assertTrue("${p.id} name", p.name.isNotBlank())
            assertTrue("${p.id} desc", p.desc.isNotBlank())
            assertTrue("${p.id} x", p.x in 0f..1f)
            assertTrue("${p.id} y", p.y in 0f..1f)
            assertTrue("${p.id} kind ${p.kind}", p.kind in kinds)
            assertTrue("${p.id} travel", p.travel in 0..60)
            assertTrue("${p.id} slots", p.open.isNotEmpty())
            p.hours?.let { assertTrue("${p.id} hours", it.first >= 0 && it.last < 24 * 60 && it.first < it.last) }
        }
        assertEquals(0, Content.place("rumah").travel)
        for (id in listOf("warung", "minimarket")) assertTrue(id, Content.place(id).travel in 10..15)
        for (id in listOf("mall", "pantai")) assertTrue(id, Content.place(id).travel in 40..60)
    }

    /** Pins sit far enough apart on the town map (820 x 1180 dp in MapApp) that they and their labels can be told apart. */
    @Test
    fun pinsAreNotCrowded() {
        val ps = Content.places
        for (i in ps.indices) for (j in i + 1 until ps.size) {
            val d = hypot((ps[i].x - ps[j].x) * 820f, (ps[i].y - ps[j].y) * 1180f)
            assertTrue("${ps[i].id} and ${ps[j].id} are only ${d.toInt()} dp apart", d >= 75f)
        }
    }

    @Test
    fun lockedPlacesOpenThroughTheStory() {
        val e = Engine(Engine.newWorld())
        at(e, 14 * 60)
        for (p in Content.places) assertEquals("${p.id} locked", p.id in lockedAtStart, p.locked)
        for (id in lockedAtStart) {
            val p = Content.place(id)
            assertFalse("$id closed while locked", e.placeOpen(p))
            assertNull(e.travel(id))
            assertEquals("rumah", e.w.location)
        }
        for (id in lockedAtStart) {
            e.unlock("place:$id")
            assertTrue("$id open after unlock", e.placeOpen(Content.place(id)))
        }
        // Unlocking twice changes nothing and the key survives a save.
        e.unlock("place:gym")
        val back = World.fromJson(e.w.toJson())
        assertTrue(Engine(back).placeOpen(Content.place("gym")))
    }

    @Test
    fun unlockingAPlaceLeavesANotice() {
        val e = Engine(Engine.newWorld())
        e.unlock("place:bioskop")
        val notes = e.takeNotices()
        assertTrue(notes.any { "Bioskop Lentera" in it.text })
    }

    @Test
    fun openingHoursAreRespected() {
        val e = Engine(Engine.newWorld())
        e.unlock("place:sekolah"); e.unlock("place:mall"); e.unlock("place:bioskop")
        val sekolah = Content.place("sekolah")
        at(e, 9 * 60); assertTrue(e.placeOpen(sekolah))
        at(e, 15 * 60); assertFalse("school closes at 15.00", e.placeOpen(sekolah))
        at(e, 20 * 60); assertFalse("school closed at 20.00", e.placeOpen(sekolah))
        assertNull(e.travel("sekolah"))

        val bunga = Content.place("toko_bunga")
        at(e, 7 * 60 + 30); assertFalse(e.placeOpen(bunga))
        at(e, 8 * 60); assertTrue(e.placeOpen(bunga))
        at(e, 18 * 60); assertFalse(e.placeOpen(bunga))

        val mall = Content.place("mall")
        at(e, 9 * 60); assertFalse(e.placeOpen(mall))
        at(e, 10 * 60); assertTrue(e.placeOpen(mall))
        at(e, 22 * 60); assertFalse(e.placeOpen(mall))

        val bioskop = Content.place("bioskop")
        at(e, 11 * 60); assertFalse(e.placeOpen(bioskop))
        at(e, 22 * 60 + 30); assertTrue(e.placeOpen(bioskop))

        val warung = Content.place("warung")
        at(e, 7 * 60); assertTrue(e.placeOpen(warung))
        at(e, 22 * 60); assertFalse(e.placeOpen(warung))

        // Open day and night.
        for (id in listOf("minimarket", "rumah_sakit")) {
            assertNull("$id has no hours", Content.place(id).hours)
            for (m in listOf(7 * 60, 13 * 60, 23 * 60 + 30)) { at(e, m); assertTrue("$id at $m", e.placeOpen(Content.place(id))) }
        }
    }

    @Test
    fun travellingToAnOpenPlaceTakesItsTime() {
        val e = Engine(Engine.newWorld())
        at(e, 9 * 60)
        e.travel("warung")
        assertEquals("warung", e.w.location)
        assertEquals(9 * 60 + Content.place("warung").travel, e.w.minutes)
    }

    @Test
    fun theOldPlacesKeepTheirTimes() {
        val e = Engine(Engine.newWorld())
        at(e, 13 * 60)
        assertFalse(e.placeOpen(Content.place("pasar")))
        assertFalse(e.placeOpen(Content.place("bukit")))
        assertTrue(e.placeOpen(Content.place("kantor")))
        at(e, Slot.MALAM.start + 30)
        assertTrue(e.placeOpen(Content.place("pasar")))
        assertTrue(e.placeOpen(Content.place("bukit")))
        assertFalse(e.placeOpen(Content.place("kantor")))
        for (id in listOf("rumah", "kafe", "taman", "stasiun")) assertTrue(id, e.placeOpen(Content.place(id)))
    }

    @Test
    fun everyEndingIsStillReached() {
        val reached = HashSet<String>()
        for (st in AutoPlay.styles) {
            val e = Engine(Engine.newWorld())
            val end = AutoPlay.run(e, st.id)
            assertNotNull("style ${st.id}", end)
            assertEquals("style ${st.id}", st.ending, end)
            reached += end!!
        }
        assertEquals(Content.endings.map { it.id }.toSet(), reached)
    }
}
