package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.Persona
import com.rudi.game.story.Social
import com.rudi.game.story.Unlocks
import com.rudi.game.story.World
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SocialTest {

    @After fun back() = Persona.reset()

    /** A new game on the morning of day 2, with Jendela open (Aira's chat opens it that evening). */
    private fun day2(): Engine {
        val e = Engine(Engine.newWorld())
        e.sleep()
        e.unlock("app:" + Social.APP)
        assertTrue(Unlocks.appOpen(e.w, Social.APP))
        return e
    }

    private fun ids(w: World) = Social.feed(w).mapNotNull { (it as? Social.Item.Theirs)?.post?.id }

    @Test
    fun theAppOpensThroughTheStory() {
        val e = Engine(Engine.newWorld())
        assertFalse(Unlocks.appOpen(e.w, Social.APP))
        assertTrue("posts made before you follow are there once you do", "aira_d1" in ids(e.w))
        assertTrue("no notices while the app is locked", e.w.notes.none { it.app == Social.APP })
        e.sleep()
        AutoPlay.passTo(e, 22 * 60 + 30)
        assertTrue(Unlocks.appOpen(e.w, Social.APP))
        assertTrue("Aira's evening chat asks you to follow her", "aira_d2d" in e.w.delivered)
    }

    @Test
    fun postsAppearOnlyByTheirTime() {
        val e = Engine(Engine.newWorld())
        val w = e.w
        val feed = ids(w)
        assertTrue("ibu_d1" in feed && "bima_d1" in feed && "aira_d1" in feed)
        assertFalse("Dita's evening post waits for its time and her number", "dita_d1" in feed)
        for (p in Social.posts) if (p.id in feed) assertTrue(p.id, p.stamp <= Social.now(w))
        e.advance(3 * 60)   // 21.10: you don't know Dita yet, she joins your team on Monday
        assertFalse("dita_d1" in ids(w))
        assertFalse("nothing from tomorrow", ids(w).any { id -> Social.post(id)!!.day > 1 })
        e.sleep()
        assertTrue("ibu_d2" !in ids(w))   // 07.15, the clock says 07.00
        e.advance(20)
        assertTrue("ibu_d2" in ids(w))
        assertTrue("dita_d2" !in ids(w))
        // Once Dita introduces herself on the first work day, her earlier posts are there too.
        AutoPlay.passTo(e, 22 * 60 + 30); e.sleep(); AutoPlay.passTo(e, 9 * 60)
        assertTrue("dita_d1" in ids(w))
        // A post shown stays shown; the feed is newest first.
        val stamps = Social.feed(w).map { it.stamp }
        assertEquals(stamps.sortedDescending(), stamps)
    }

    @Test
    fun postsFollowTheStory() {
        val e = day2()
        while (e.w.minutes < 20 * 60) e.advance(60)
        val feed = ids(e.w)
        // Futsal was not played: the lost game shows, not the won one.
        assertTrue("bima_d2b" in feed)
        assertFalse("bima_d2" in feed)
        assertFalse("the night market post needs the night market", "aira_d2b" in feed)
    }

    @Test
    fun closePeopleRaiseNotices() {
        val e = day2()
        val w = e.w
        assertTrue("nothing old is announced when the app opens", w.notes.none { it.app == Social.APP })
        while (w.minutes < 14 * 60) e.advance(30)
        assertTrue("Aira's post comes with a notice", w.notes.any { it.app == Social.APP && it.ref == "aira_d2" })
        assertTrue("someone you don't know yet isn't in your feed", "dita_d2" !in ids(w) && w.notes.none { it.ref == "dita_d2" })
        assertTrue(e.badge(Social.APP) > 0)
        e.markSeen(Social.APP)
        assertEquals(0, e.badge(Social.APP))
    }

    @Test
    fun likingOnce() {
        val e = day2()
        val p = Social.post("aira_d1")!!
        assertEquals(p.likes, Social.likes(e.w, p))
        assertTrue(Social.like(e, p.id))
        assertFalse(Social.like(e, p.id))
        assertEquals(p.likes + 1, Social.likes(e.w, p))
        assertFalse("a post not shown yet can't be liked", Social.like(e, "aira_d14"))
    }

    @Test
    fun aCommentGivesClosenessOnce() {
        val e = day2()
        val w = e.w
        val before = w.v("ibu")
        val fx = Social.comment(e, "ibu_d1", 0)
        assertNotNull(fx)
        assertEquals(before + 1, w.v("ibu"))
        assertNull("one comment per post", Social.comment(e, "ibu_d1", 1))
        assertEquals(before + 1, w.v("ibu"))
        // The answer comes a little later, with a notice.
        val p = Social.post("ibu_d1")!!
        assertNull(Social.answer(w, p))
        e.advance(Social.replyDelay("ibu"))
        assertEquals(p.options[0].answer, Social.answer(w, p))
        assertTrue(w.notes.any { it.app == Social.APP && it.text.startsWith("Membalas") })
        // An unkind comment gives nothing.
        val bima = w.v("bima")
        Social.comment(e, "bima_d1", 2)
        assertEquals(bima, w.v("bima"))
    }

    @Test
    fun commentsGiveAtMostTheCapPerPerson() {
        val e = Engine(Engine.newWorld())
        val before = e.w.v("aira")
        var commented = 0
        // A week of evenings, answering each of Aira's posts warmly while comments are still open.
        repeat(7) {
            e.advance(22 * 60 - e.w.minutes)
            for (p in Social.feed(e.w).mapNotNull { (it as? Social.Item.Theirs)?.post }.filter { it.author == "aira" && Social.canComment(e.w, it) }) {
                if (Social.comment(e, p.id, p.options.indexOfFirst { it.fits }) != null) commented++
            }
            e.sleep()
        }
        assertTrue("more comments than the cap: $commented", commented > Social.COMMENT_CAP)
        assertEquals(before + Social.COMMENT_CAP, e.w.v("aira"))
    }

    @Test
    fun commentsCloseAfterTheDayAfterThePost() {
        val e = Engine(Engine.newWorld())
        repeat(5) { e.sleep() }
        val p = Social.post("ibu_d1")!!
        assertFalse(Social.canComment(e.w, p))
        assertTrue(Social.commentsClosed(e.w, p))
    }

    @Test
    fun aCommentForTheMomentIsGoneOnceItsTimeIsUp() {
        val p = Social.post("aira_d1")!!
        val w = Engine.newWorld()
        w.day = 1; w.minutes = p.minutes + 30
        val early = Social.options(w, p).map { it.second.text }
        assertTrue(early.contains("Tunggu, aku hampir sampai"))
        assertFalse(early.contains(Social.LATE.text))
        w.minutes = p.minutes + 90
        val late = Social.options(w, p)
        assertFalse(late.any { it.second.text == "Tunggu, aku hampir sampai" })
        assertEquals(Social.LATE, late.last().second)
        assertEquals("the late option has its own index", p.options.size, late.last().first)
        assertEquals(Social.LATE, Social.optionAt(p, p.options.size))
    }

    @Test
    fun yourPostGetsReactionsLater() {
        val e = day2()
        val w = e.w
        assertNotNull(Social.cantPost(w))   // no photo yet
        w.vars["aira"] = 3
        w.vars["bima"] = -1
        val ph = e.takePhoto()
        val cap = Social.captions(ph.location, ph.minutes)
        assertTrue(cap.size in 2..3)
        val mp = Social.postPhoto(e, ph.id, cap[0])!!
        assertNull("one post per photo", Social.postPhoto(e, ph.id, cap[1]))
        assertEquals(0, Social.likesNow(w, mp))
        e.advance(60)
        assertTrue(Social.likesNow(w, mp) >= 2)                     // Ibu and Aira at least
        val who = Social.commentsNow(w, mp).map { it.who }
        assertTrue("close people comment", "aira" in who && "ibu" in who)
        assertFalse("someone upset with you doesn't react", mp.reacts.any { it.who == "bima" })
        assertTrue(mp.reacts.first { it.who == "aira" }.likeAt < mp.reacts.first { it.who == "ibu" }.likeAt)
        assertFalse("someone you haven't met yet doesn't see it", mp.reacts.any { it.who == "dita" })
        assertTrue(w.notes.any { it.app == Social.APP && it.ref == "me:${mp.id}" })
        assertTrue(Social.feed(w).any { it is Social.Item.Mine && it.post.id == mp.id })
    }

    @Test
    fun postingIsLimitedPerDay() {
        val e = day2()
        repeat(Social.MAX_POSTS_PER_DAY + 1) { e.takePhoto() }
        repeat(Social.MAX_POSTS_PER_DAY) { assertNotNull(Social.postPhoto(e, Social.postable(e.w).first().id, "x")) }
        assertNotNull(Social.cantPost(e.w))
        assertNull(Social.postPhoto(e, Social.postable(e.w).first().id, "x"))
    }

    @Test
    fun saveAndLoad() {
        val e = day2()
        Social.like(e, "aira_d1")
        Social.comment(e, "aira_d1", 0)
        Social.postPhoto(e, e.takePhoto().id, "Halo \"kota\"")
        e.advance(90)
        val back = World.fromJson(e.w.toJson())
        assertEquals(e.w.socialLiked, back.socialLiked)
        assertEquals(e.w.socialComments, back.socialComments)
        assertEquals(e.w.myPosts, back.myPosts)
        assertEquals(ids(e.w), ids(back))
        // A save from before Jendela loads with nothing in it.
        val old = World.fromJson("{\"day\":3}")
        assertTrue(old.myPosts.isEmpty() && old.socialLiked.isEmpty() && old.socialComments.isEmpty())
    }

    @Test
    fun contentIsValid() {
        val ids = Social.posts.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        val places = Content.places.map { it.id }.toSet()
        val people = Content.contacts.map { it.id }.toSet()
        for (p in Social.posts) {
            assertTrue(p.id, p.author in people && p.place in places && p.day in 1..com.rudi.game.story.Life.WRITTEN_DAYS)
            assertTrue(p.id, p.options.size in 2..3 && p.options.any { it.fits })
            assertTrue(p.id, p.chatter.all { it.first in people && it.first != p.author })
            assertTrue(p.id, p.cg < 14)
        }
        for (d in 1..World.LAST_DAY) assertTrue("day $d", Social.posts.count { it.day == d } >= 2)
    }

    @Test
    fun textsFitAPerempuanPlayer() {
        Persona.set("Rani", Persona.FEMALE)
        val texts = Social.posts.flatMap { p -> listOf(p.caption) + p.chatter.map { it.second } + p.options.flatMap { listOf(it.text, it.answer) } } +
            Social.beats.flatMap { b -> b.msgs.map { it.text } } +
            Content.contacts.flatMap { c -> Content.places.mapNotNull { Social.reactLine(c.id, it.id) } } +
            Content.places.flatMap { Social.captions(it.id, 18 * 60) }
        for (t in texts) {
            val shown = Persona.text(t)
            assertFalse(shown, Regex("\\{[a-z]+\\}").containsMatchIn(shown))
            assertFalse(shown, Regex("\\bAira").containsMatchIn(shown))
            assertFalse(shown, Regex("(?i)\\bbro\\b").containsMatchIn(shown))
        }
    }

    @Test
    fun endingsAreUnaffected() {
        for (st in AutoPlay.styles) {
            val e = Engine(Engine.newWorld())
            assertEquals(st.id, st.ending, AutoPlay.run(e, st.id))
            assertTrue(st.id, Unlocks.appOpen(e.w, Social.APP))
            assertTrue("the feed filled over the story", Social.feed(e.w).size > 20)
        }
    }
}
