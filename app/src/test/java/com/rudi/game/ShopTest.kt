package com.rudi.game

import com.rudi.game.story.Catalog
import com.rudi.game.story.Engine
import com.rudi.game.story.Needs
import com.rudi.game.story.Profiles
import com.rudi.game.story.World
import com.rudi.game.story.bagItems
import com.rudi.game.story.buyInPerson
import com.rudi.game.story.cancelOrder
import com.rudi.game.story.giftContacts
import com.rudi.game.story.giveItem
import com.rudi.game.story.giftsTo
import com.rudi.game.story.isShopOpen
import com.rudi.game.story.onlineShops
import com.rudi.game.story.orderOnline
import com.rudi.game.story.pendingOrders
import com.rudi.game.story.quote
import com.rudi.game.story.reorderFor
import com.rudi.game.story.onTheWayFor
import com.rudi.game.story.shopsAt
import com.rudi.game.story.useItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShopTest {

    private fun fresh(): Engine = Engine(Engine.newWorld()).also { it.takeNotices() }

    @Test fun catalogIsConsistent() {
        assertTrue(Catalog.items.size >= 20)
        assertEquals(Catalog.items.size, Catalog.items.map { it.id }.toSet().size)
        assertNotNull(Catalog.item("pembatas"))
        for (s in Catalog.shops) for (id in s.items) assertNotNull("${s.id} sells unknown $id", Catalog.item(id))
        for (i in Catalog.items) for (n in i.needs.keys) assertTrue("${i.id} uses unknown need $n", n in Needs.ALL)
        for ((who, ids) in Catalog.giftFits) for (id in ids) assertTrue("$id for $who must be a gift", Catalog.item(id)!!.gift)
        val e = fresh()
        assertTrue("at least two online shops open from the start", e.onlineShops().count { e.isShopOpen(it) } >= 2)
        assertFalse(e.isShopOpen("gadgetku"))
        val mall = Catalog.shop("mall")!!
        assertEquals(Catalog.items.count { it.price > 0 }, mall.items.size)
        // No shop, in person or online, sells anything for Rp 0.
        for (sh in Catalog.shops) for (id in sh.items) assertTrue("${sh.id} sells $id for nothing", Catalog.item(id)!!.price > 0)
        assertTrue(Catalog.shop("warung")!!.items.size < mall.items.size)
        assertEquals(listOf("kafe"), e.shopsAt("kafe").map { it.id })
    }

    @Test fun buyInPersonOnlyWhenThereAndOpen() {
        val e = fresh()
        val start = e.w.money
        // Not there yet.
        assertFalse(e.buyInPerson("kafe", "kopi").ok)
        assertEquals(start, e.w.money)
        e.w.location = "kafe"
        // Not sold here.
        assertFalse(e.buyInPerson("kafe", "konsol").ok)
        val r = e.buyInPerson("kafe", "kopi")
        assertTrue(r.message, r.ok)
        assertEquals(start - 15_000, e.w.money)
        assertEquals(1, e.w.bag["kopi"])
        // The night market is open only at night.
        e.w.location = "pasar"
        e.w.minutes = 17 * 60
        assertFalse(e.isShopOpen("pasar"))
        assertFalse(e.buyInPerson("pasar", "sate").ok)
        e.w.minutes = 20 * 60
        assertTrue(e.buyInPerson("pasar", "sate").ok)
        assertEquals(1, e.w.bag["sate"])
        // Not enough money.
        e.w.money = 1_000
        assertFalse(e.buyInPerson("pasar", "sate").ok)
        assertEquals(1, e.w.bag["sate"])
    }

    @Test fun anOrderOnItsWayCanBeCancelled() {
        val e = fresh()
        e.w.minutes = 12 * 60
        e.w.points = 30
        val start = e.w.money
        assertTrue(e.orderOnline("kirimcepat", "pizza", usePoints = true).ok)
        val o = e.pendingOrders().single()
        assertTrue(e.w.money < start)
        val c = e.cancelOrder(o.id)
        assertTrue(c.message, c.ok)
        assertEquals("money back", start, e.w.money)
        assertEquals("points back, earned ones gone", 30, e.w.points)
        assertTrue(e.pendingOrders().isEmpty())
        e.advance(60)
        assertEquals("nothing arrives", null, e.w.bag["pizza"])
        assertFalse(e.cancelOrder(o.id).ok)
        val back = World.fromJson(e.w.toJson())
        assertEquals(e.w.points, back.points)
    }

    @Test fun onlineOrderArrivesAfterDeliveryAndEarnsPoints() {
        val e = fresh()
        e.w.minutes = 12 * 60
        val start = e.w.money
        val r = e.orderOnline("kirimcepat", "pizza")
        assertTrue(r.message, r.ok)
        assertEquals(start - 65_000, e.w.money)
        assertEquals(6, e.w.points)               // Rp 65.000 at 1 point per Rp 10.000
        assertEquals(null, e.w.bag["pizza"])
        assertEquals(1, e.pendingOrders().size)
        e.advance(34)
        assertEquals(null, e.w.bag["pizza"])
        e.advance(1)
        assertEquals(1, e.w.bag["pizza"])
        assertTrue(e.pendingOrders().isEmpty())
        assertTrue(e.takeNotices().any { it.title == "Pesanan tiba" && it.app == "belanja" })
        // SenjaMart: 2 points per Rp 10.000, one hour.
        assertTrue(e.orderOnline("senjamart", "vitamin").ok)
        assertEquals(12, e.w.points)
        e.advance(60)
        assertEquals(1, e.w.bag["vitamin"])
    }

    @Test fun lateOrdersArriveNextMorningAndHoursAreKept() {
        val e = fresh()
        e.w.minutes = 23 * 60
        assertFalse("the food service is closed at night", e.orderOnline("kirimcepat", "sate").ok)
        assertTrue(e.orderOnline("senjamart", "roti").ok)
        e.advance(59)
        assertEquals(null, e.w.bag["roti"])
        e.sleep()
        assertEquals(1, e.w.bag["roti"])
    }

    @Test fun lockedShopOpensAndDeliversNextDay() {
        val e = fresh()
        assertFalse(e.orderOnline("gadgetku", "buku").ok)
        e.unlock("shop:gadgetku")
        val r = e.orderOnline("gadgetku", "buku")
        assertTrue(r.message, r.ok)
        e.sleep()
        assertEquals(null, e.w.bag["buku"])
        e.advance(10 * 60 - e.w.minutes)
        assertEquals(1, e.w.bag["buku"])
    }

    @Test fun pointsGiveADiscount() {
        val e = fresh()
        e.w.points = 50
        val start = e.w.money
        val q = e.quote(Catalog.shop("senjamart")!!, Catalog.item("teh")!!, usePoints = true)
        assertEquals(5_000, q.discount)
        assertEquals(3_000, q.total)
        assertTrue(e.orderOnline("senjamart", "teh", usePoints = true).ok)
        assertEquals(start - 3_000, e.w.money)
        assertEquals(0, e.w.points)
        // More points than the price: free, and the rest stays.
        e.w.points = 200
        val before = e.w.money
        assertTrue(e.orderOnline("senjamart", "teh", usePoints = true).ok)
        assertEquals(before, e.w.money)
        assertEquals(120, e.w.points)
        // Without the toggle, points are kept, and Rp 8.000 earns 1 point (2 per Rp 10.000, pro rata).
        assertTrue(e.orderOnline("senjamart", "teh", usePoints = false).ok)
        assertEquals(121, e.w.points)
        assertEquals(before - 8_000, e.w.money)
    }

    @Test fun foodRaisesHunger() {
        val e = fresh()
        Needs.set(e.w, Needs.MAKAN, 40)
        e.w.bag["nasi_goreng"] = 1
        val t0 = e.w.minutes
        val r = e.useItem("nasi_goreng")
        assertTrue(r.message, r.ok)
        assertEquals(75, Needs.get(e.w, Needs.MAKAN))
        assertEquals(null, e.w.bag["nasi_goreng"])
        assertTrue(e.w.minutes > t0)
        assertFalse(e.useItem("nasi_goreng").ok)
        // Flowers are for giving, not for using.
        e.w.bag["bunga"] = 1
        assertFalse(e.useItem("bunga").ok)
        assertEquals(1, e.w.bag["bunga"])
        // The console stays in the bag and helps once a day.
        Needs.set(e.w, Needs.WARAS, 30)
        e.w.minutes = 9 * 60
        e.w.bag["konsol"] = 1
        assertTrue(e.useItem("konsol").ok)
        assertTrue(Needs.get(e.w, Needs.WARAS) in 55..57)   // playing at home also rests a little
        assertEquals(1, e.w.bag["konsol"])
        assertFalse(e.useItem("konsol").ok)
        e.sleep()
        assertTrue(e.useItem("konsol").ok)
    }

    @Test fun giftRaisesClosenessOnce() {
        val e = fresh()
        assertTrue(e.giftContacts().any { it.id == "aira" })
        e.w.bag["bunga"] = 3
        val aira = e.w.v("aira")
        val r = e.giveItem("bunga", "aira")
        assertTrue(r.message, r.ok)
        assertEquals(aira + 1, e.w.v("aira"))
        // The gift shows in the chat with Aira, and she answers there.
        val msgs = e.messages("aira")
        assertTrue(msgs.any { it.fromMe && it.text.contains("buket bunga") })
        assertFalse(msgs.last().fromMe)
        assertEquals(e.w.toJson(), World.fromJson(e.w.toJson()).toJson())
        assertTrue(e.giveItem("bunga", "aira").ok)
        assertEquals(aira + 1, e.w.v("aira"))
        // A gift that doesn't suit Bima brings no closeness.
        val bima = e.w.v("bima")
        assertTrue(e.giveItem("bunga", "bima").ok)
        assertEquals(bima, e.w.v("bima"))
        assertEquals(null, e.w.bag["bunga"])
        assertFalse(e.giveItem("bunga", "aira").ok)
        // The console suits Bima.
        e.w.bag["konsol"] = 1
        assertTrue(e.giveItem("konsol", "bima").ok)
        assertEquals(bima + 1, e.w.v("bima"))
        // "Hadiah darimu" on their profile lists what was sent, newest first.
        val toAira = e.giftsTo("aira")
        assertEquals(2, toAira.size)
        assertTrue(toAira.all { it.liked && it.item?.id == "bunga" })
        assertEquals(listOf("konsol", "bunga"), e.giftsTo("bima").map { it.item?.id })
        assertFalse(e.giftsTo("bima").last().liked)
    }

    @Test fun saveKeepsBagOrdersAndPoints() {
        val e = fresh()
        e.w.minutes = 12 * 60
        e.w.bag["roti"] = 2
        assertTrue(e.orderOnline("kirimcepat", "pizza").ok)
        assertTrue(e.orderOnline("senjamart", "susu").ok)
        e.advance(40)  // pizza arrived, milk still on its way
        e.w.bag["bunga"] = 1
        assertTrue(e.giveItem("bunga", "aira").ok)
        val back = World.fromJson(e.w.toJson())
        assertEquals(e.w.bag, back.bag)
        assertEquals(e.w.points, back.points)
        assertEquals(e.w.orders, back.orders)
        assertEquals(1, back.bag["pizza"])
        val e2 = Engine(back)
        assertEquals(listOf("susu"), e2.pendingOrders().map { it.item })
        e2.advance(30)
        assertEquals(1, back.bag["susu"])
        // The gift was remembered: no second closeness from flowers.
        back.bag["bunga"] = 1
        val aira = back.v("aira")
        e2.giveItem("bunga", "aira")
        assertEquals(aira, back.v("aira"))
        assertEquals(listOf("roti", "pizza", "susu"), e2.bagItems().map { it.first.id }.filter { it in setOf("roti", "pizza", "susu") })
    }

    @Test fun webBookmarkStillWorks() {
        val e = fresh()
        val start = e.w.money
        assertTrue(e.buy("pembatas", 35_000, "Pembatas buku kayu"))
        assertTrue(e.w.has("beli_pembatas"))
        assertEquals(start - 35_000, e.w.money)
        assertFalse(e.buy("pembatas", 35_000, "Pembatas buku kayu"))
        assertEquals(start - 35_000, e.w.money)
        // Shops know it is already bought.
        assertFalse(e.orderOnline("senjamart", "pembatas").ok)
    }

    @Test fun giftsAreLikedNeutralOrUnwelcome() {
        val e = fresh()
        // Liked: closer, and the matching Kesukaan line opens.
        val cokelat = Profiles.itemFact("aira", "cokelat")!!
        assertFalse(Profiles.isOpen(e.w, "aira", cokelat))
        e.w.bag["cokelat"] = 1
        val before = e.w.v("aira")
        val liked = e.giveItem("cokelat", "aira")
        assertTrue(liked.message, liked.message.contains("Ternyata"))
        assertEquals(before + 1, e.w.v("aira"))
        assertTrue(Profiles.isOpen(e.w, "aira", cokelat))
        // Unwelcome: no closer, an awkward reply, and the Tidak suka line opens.
        val keripik = Profiles.itemFact("aira", "keripik")!!
        e.w.bag["keripik"] = 1
        val v = e.w.v("aira")
        val r = e.giveItem("keripik", "aira")
        assertTrue(r.ok)
        assertEquals(v, e.w.v("aira"))
        assertTrue(Profiles.isOpen(e.w, "aira", keripik))
        assertEquals(Catalog.giftAwkward("aira", "keripik singkong"), e.w.sent.last().reply)
        // Neutral: each person thanks in their own way.
        assertFalse(Catalog.giftNeutral("bima", "x") == Catalog.giftNeutral("dita", "x"))
        // Nobody both likes and dislikes the same thing.
        for (id in Profiles.all.keys) assertTrue(id, (Profiles.likedItems(id) intersect Profiles.dislikedItems(id)).isEmpty())
        // Every unwelcome gift is something you can give.
        for (id in Profiles.all.keys) for (it in Profiles.dislikedItems(id)) assertTrue(it, Catalog.item(it)?.gift == true)
    }

    @Test fun oneOrderCanCarrySeveralOfTheSameItem() {
        val e = fresh()
        e.w.minutes = 12 * 60
        val start = e.w.money
        val q = e.quote(Catalog.shop("senjamart")!!, Catalog.item("mi_instan")!!, usePoints = false, qty = 3)
        assertEquals(3, q.qty)
        assertEquals(Catalog.item("mi_instan")!!.price * 3, q.price)
        val r = e.orderOnline("senjamart", "mi_instan", qty = 3)
        assertTrue(r.message, r.ok)
        assertEquals("paid once for three", start - q.total, e.w.money)
        assertEquals(1, e.pendingOrders().size)
        e.advance(60)
        assertEquals(3, e.w.bag["mi_instan"])
        // A save keeps the count of an order still on its way.
        assertTrue(e.orderOnline("senjamart", "teh", qty = 2).ok)
        val back = World.fromJson(e.w.toJson())
        assertEquals(2, back.orders.last().qty)
        // Nine at most, and a story item comes one at a time.
        assertEquals(9, e.quote(Catalog.shop("senjamart")!!, Catalog.item("teh")!!, false, qty = 20).qty)
    }

    @Test fun pointsAreEarnedProRataAndExplained() {
        val e = fresh()
        val mart = Catalog.shop("senjamart")!!
        // Rp 8.000 at 2 points per Rp 10.000 is no longer +0.
        assertEquals(1, e.quote(mart, Catalog.item("teh")!!, false).pointsEarned)
        // Using points lowers what you pay, so it earns less; the quote says how much without them.
        e.w.points = 30
        val q = e.quote(mart, Catalog.item("vitamin")!!, usePoints = true)
        assertTrue(q.pointsEarned < q.pointsWithout)
        assertEquals(6, q.pointsWithout)
    }

    @Test fun anOrderThatWouldArriveAfterTheStoryCannotBePaid() {
        val e = fresh()
        e.w.day = World.LAST_DAY
        e.w.minutes = 20 * 60
        e.unlock("shop:gadgetku")
        val q = e.quote(Catalog.shop("gadgetku")!!, Catalog.item("buku")!!, false)
        assertTrue(q.tooLate)
        val start = e.w.money
        assertFalse(e.orderOnline("gadgetku", "buku").ok)
        assertEquals(start, e.w.money)
        // The same day's quick delivery still works.
        assertTrue(e.orderOnline("senjamart", "teh").ok)
    }

    @Test fun theNeedsCardOffersTheLastFoodAgain() {
        val e = fresh()
        e.w.minutes = 12 * 60
        assertEquals(null, e.reorderFor(Needs.MAKAN))
        assertTrue(e.orderOnline("kirimcepat", "pizza").ok)
        assertTrue(e.orderOnline("senjamart", "teh").ok)
        e.advance(60)                                  // both have arrived
        assertEquals("pizza", e.reorderFor(Needs.MAKAN)?.second?.id)
        assertEquals("teh", e.reorderFor(Needs.MINUM)?.second?.id)
        // KirimCepat stops taking orders at night: no offer for food then.
        e.w.minutes = 23 * 60 + 10
        assertEquals(null, e.reorderFor(Needs.MAKAN))
    }

    @Test fun noSecondOrderWhileTheFirstIsOnItsWay() {
        val e = fresh()
        e.w.minutes = 12 * 60
        assertTrue(e.orderOnline("senjamart", "mi_instan", qty = 2).ok)
        e.advance(60)                                  // arrived
        assertEquals(null, e.onTheWayFor(Needs.MAKAN))
        assertEquals("mi_instan", e.reorderFor(Needs.MAKAN)?.second?.id)
        assertTrue(e.orderOnline("senjamart", "mi_instan").ok)
        // On its way now: the card says when it comes and offers no second order.
        assertEquals("mi_instan", e.onTheWayFor(Needs.MAKAN)?.item)
        assertEquals(null, e.reorderFor(Needs.MAKAN))
        e.advance(60)
        assertEquals("mi_instan", e.reorderFor(Needs.MAKAN)?.second?.id)
    }
}
