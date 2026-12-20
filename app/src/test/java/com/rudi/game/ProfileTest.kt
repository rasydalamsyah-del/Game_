package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.CallRecord
import com.rudi.game.story.Catalog
import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.Profiles
import com.rudi.game.story.Unlocks
import com.rudi.game.story.World
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileTest {

    private fun fresh(): Engine = Engine(Engine.newWorld()).also { it.takeNotices() }

    private fun fact(id: String, text: String): Profiles.Fact = Profiles.all.getValue(id).facts.first { it.text.startsWith(text) }

    /** Answer a beat (someone else's open question may still hold it back in the chat list). */
    private fun answer(e: Engine, beat: String, pick: Int) = e.reply(Content.beats.first { it.id == beat }, pick)

    private fun open(e: Engine, id: String, text: String) = Profiles.isOpen(e.w, id, fact(id, text))

    @Test fun everyoneHasAProfileWithValidIds() {
        val places = Content.places.map { it.id }.toSet()
        for (c in Content.contacts) assertTrue("profile for ${c.id}", c.id in Profiles.all)
        for ((id, p) in Profiles.all) {
            assertTrue(Content.contact(id) != null)
            val keys = p.facts.map { it.key }
            assertEquals("fact keys unique for $id", keys.size, keys.toSet().size)
            for (f in p.facts) {
                f.item?.let { assertTrue("item $it for $id", Catalog.item(it) != null) }
                f.place?.let { assertTrue("place $it for $id", it in places) }
                if (!f.gate.start) assertTrue("hint for ${f.key}", f.gate.hint.isNotBlank())
            }
            // Every part of a profile has something in it.
            for (s in Profiles.Section.values()) if (s != Profiles.Section.CERITA) assertTrue("$id ${s.title}", p.facts.any { it.section == s })
        }
    }

    @Test fun giftFitsAreTheProfileLikes() {
        assertEquals(Profiles.all.keys, Catalog.giftFits.keys)
        for ((id, ids) in Catalog.giftFits) {
            assertEquals(id, Profiles.likedItems(id), ids)
            assertTrue("$id likes something", ids.isNotEmpty())
            for (i in ids) assertTrue("$i for $id is a gift", Catalog.item(i)!!.gift)
        }
        // The gifts the story already relies on.
        assertTrue("bunga" in Catalog.giftFits.getValue("aira"))
        assertTrue("konsol" in Catalog.giftFits.getValue("bima"))
        assertFalse("bunga" in Catalog.giftFits.getValue("bima"))
        assertTrue(Profiles.likedPlaces("aira").contains("bukit"))
    }

    @Test fun lockedAtTheStart() {
        val e = fresh()
        for ((id, p) in Profiles.all) {
            val (known, total) = Profiles.known(e.w, id)
            assertTrue("$id starts mostly locked: $known of $total", known * 3 < total)
            for (f in p.facts) assertEquals("${f.key} for $id", f.gate.start, Profiles.isOpen(e.w, id, f))
        }
        assertTrue(e.w.notes.none { it.title.startsWith("Profil") })
    }

    @Test fun closenessOpensFacts() {
        val e = fresh()
        assertFalse(open(e, "dita", "Dulu ingin jadi wartawan"))
        e.w.vars["dita"] = 3
        assertTrue(open(e, "dita", "Dulu ingin jadi wartawan"))
        assertFalse(open(e, "dita", "Pernah ditawari"))
        // Aira counts the story's closeness, gifts and the treat included.
        assertFalse(open(e, "aira", "Janji yang tidak ditepati"))
        e.w.vars["aira"] = 3
        e.w.flags += "traktir"
        assertTrue(open(e, "aira", "Janji yang tidak ditepati"))
    }

    @Test fun chatsOpenFacts() {
        val e = fresh()
        val pizza = Profiles.all.getValue("bima").facts.first { it.item == "pizza" }
        assertFalse(Profiles.isOpen(e.w, "bima", pizza))
        assertEquals(0, Profiles.talks(e.w, "bima"))
        answer(e, "bima_d2c", 0)
        assertEquals(1, Profiles.talks(e.w, "bima"))
        assertTrue(Profiles.isOpen(e.w, "bima", pizza))
        // A call nobody picks up is not a talk; an answered one counts once a day.
        e.outgoingCall("bima")
        assertEquals(1, Profiles.talks(e.w, "bima"))
        e.w.calls += CallRecord(e.w.day, e.w.minutes, "bima", incoming = true, answered = true)
        e.w.calls += CallRecord(e.w.day, e.w.minutes, "bima", incoming = true, answered = true)
        assertEquals(2, Profiles.talks(e.w, "bima"))
    }

    @Test fun flagsScenesAndChatsOpenFacts() {
        val e = fresh()
        assertFalse(open(e, "aira", "Sejak kecil ingin bekerja"))
        e.w.flags += "kafe_dita"
        assertTrue(open(e, "aira", "Sejak kecil ingin bekerja"))
        val school = Profiles.all.getValue("aira").facts.first { it.place == "sekolah" }
        assertFalse(Profiles.isOpen(e.w, "aira", school))
        e.w.doneEvents += "sekolah_4"
        assertTrue(Profiles.isOpen(e.w, "aira", school))
        assertTrue("sekolah" in Profiles.knownPlaces(e.w, "aira"))
        val beach = Profiles.all.getValue("aira").facts.first { it.place == "pantai" }
        assertFalse(Profiles.isOpen(e.w, "aira", beach))
        e.w.delivered["aira_pantai"] = "17.00"
        assertTrue(Profiles.isOpen(e.w, "aira", beach))
    }

    @Test fun likedRepliesAreLearned() {
        val e = fresh()
        assertFalse(open(e, "ibu", "Senang kalau kamu mengabari"))
        answer(e, "ibu_d2a", 0)      // "Makasih banyak, Bu. Nanti aku sarapan."
        assertEquals(1, Profiles.liked(e.w, "ibu"))
        assertTrue(open(e, "ibu", "Senang kalau kamu mengabari"))
        // A cold answer is remembered too.
        val b = fresh()
        answer(b, "aira_d2a", 1)     // "Nanti kita lihat dulu ya." about the festival
        assertEquals(1, Profiles.disliked(b.w, "aira"))
        assertEquals(-1, b.w.v("aira"))
    }

    @Test fun noticeOncePerFact() {
        val e = fresh()
        e.w.vars["bima"] = 2
        e.refresh()
        val first = e.takeNotices().filter { it.title == "Profil Bima: hal baru" }
        assertEquals(1, first.size)
        assertEquals("unlock", first[0].app)
        assertEquals("contact:bima", first[0].ref)
        e.refresh(); e.advance(30)
        assertTrue(e.takeNotices().none { it.title.startsWith("Profil Bima") })
        // A save remembers what was announced.
        val back = Engine(World.fromJson(e.w.toJson()))
        back.refresh()
        assertTrue(back.takeNotices().none { it.title.startsWith("Profil") })
        // One more fact: one more notice, naming it.
        back.w.vars["bima"] = 3
        back.refresh()
        val next = back.takeNotices().filter { it.title == "Profil Bima: hal baru" }
        assertEquals(1, next.size)
        // A person whose number you don't have yet gets no notice.
        val d = fresh()
        d.w.unlocked -= "contact:dita"
        d.w.flags += "suka_laut"
        assertFalse(Unlocks.contactOpen(d.w, "dita"))
        d.refresh()
        assertTrue(d.takeNotices().none { it.title.startsWith("Profil Dita") })
    }

    @Test fun endingsStillReachedAndProfilesFillUp() {
        for (st in AutoPlay.styles) {
            val e = Engine(Engine.newWorld())
            assertEquals("style ${st.id}", st.ending, AutoPlay.run(e, st.id))
            if (st.id == "janji") {
                val (known, total) = Profiles.known(e.w, "aira")
                assertTrue("Aira mostly known after a close week: $known of $total", known * 4 >= total * 3)
            }
            if (st.id == "pisah") {
                val (known, total) = Profiles.known(e.w, "aira")
                assertTrue("a distant week leaves Aira half unknown: $known of $total", known * 2 < total + 4)
            }
        }
    }
}
