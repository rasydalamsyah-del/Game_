package com.rudi.game.story

/**
 * Shopping rules: buying in a shop on the map, ordering online in the Belanja app
 * (delivery time and points), and using or giving what is in the bag.
 * Kept as Engine extensions so the engine itself stays small.
 */

/** What a shop action did, with a short message for the player. */
data class ShopResult(val ok: Boolean, val message: String)

/**
 * The price of an online order of [qty] pieces: [discount] comes from [pointsUsed] (1 point = Rp 100).
 * Points are earned on what you pay in money ([total]), pro rata, so a small order earns a little
 * too, and [pointsWithout] is what the same order earns without using points.
 */
data class Quote(
    val price: Long, val discount: Long, val pointsUsed: Int, val total: Long,
    val pointsEarned: Int, val arriveDay: Int, val arriveMinutes: Int,
    val qty: Int = 1, val pointsWithout: Int = pointsEarned,
    /** Bab 1 is over and life goes on: nothing arrives too late any more. */
    val lifeGoesOn: Boolean = false,
) {
    /** It would arrive after the last day of Bab 1 (the story still ends there), so it can't be ordered. */
    val tooLate: Boolean get() = !lifeGoesOn && arriveDay > World.LAST_DAY
}

const val POINT_VALUE = 100L

private fun fail(msg: String) = ShopResult(false, msg)

// ------------------------------------------------------------------ shops

fun Engine.shopsAt(placeId: String): List<Shop> = Catalog.shops.filter { it.place == placeId }

fun Engine.onlineShops(): List<Shop> = Catalog.shops.filter { it.place == null }

fun Engine.shopUnlocked(s: Shop): Boolean = isUnlocked("shop:" + s.id, s.locked)

/** Online shops take orders when unlocked (some only at set hours); shops on the map follow their place. */
fun Engine.isShopOpen(s: Shop): Boolean {
    if (!shopUnlocked(s)) return false
    val placeId = s.place ?: return Catalog.onlineHours[s.id]?.let { w.minutes in it } ?: true
    val p = Content.places.firstOrNull { it.id == placeId } ?: return false
    return placeOpen(p)
}

fun Engine.isShopOpen(shopId: String): Boolean = Catalog.shop(shopId)?.let { isShopOpen(it) } ?: false

private fun range(r: IntRange): String = World.clockText(r.first) + "–" + World.clockText((r.last + 1).coerceAtMost(24 * 60 - 1))

/** Opening hours as the player reads them, e.g. "07.00–22.00" or "Malam". */
fun Engine.shopHoursText(s: Shop): String {
    val placeId = s.place ?: return Catalog.onlineHours[s.id]?.let { range(it) } ?: "24 jam"
    val p = Content.places.firstOrNull { it.id == placeId } ?: return "-"
    if (p.hours != null) return range(p.hours)
    return if (p.open.size == Slot.values().size) "24 jam" else p.open.sortedBy { it.ordinal }.joinToString(", ") { it.label }
}

fun Engine.shopItems(s: Shop): List<Item> = s.items.mapNotNull { Catalog.item(it) }

/** Whether a story item (see Catalog.story) was already bought. */
fun Engine.ownedStoryItem(itemId: String): Boolean = itemId in Catalog.story && w.has("beli_$itemId")

private fun Engine.receive(itemId: String, qty: Int = 1) {
    if (itemId in Catalog.story) w.flags += "beli_$itemId" else apply(listOf(Effect.Item(itemId, qty)))
}

// --------------------------------------------------------------- in person

/** Buy at a shop on the map: you must be there and it must be open. No wait, no points. */
fun Engine.buyInPerson(shopId: String, itemId: String): ShopResult {
    val s = Catalog.shop(shopId) ?: return fail("Toko tidak ditemukan.")
    val placeId = s.place ?: return fail("${s.name} hanya melayani pesanan online.")
    val item = Catalog.item(itemId)?.takeIf { it.id in s.items && it.price > 0 } ?: return fail("Barang ini tidak dijual di ${s.name}.")
    if (w.location != placeId) {
        val where = Content.places.firstOrNull { it.id == placeId }?.name ?: s.name
        return fail("Kamu harus ke $where dulu.")
    }
    if (!isShopOpen(s)) return fail("${s.name} sedang tutup. Jam buka: ${shopHoursText(s)}.")
    if (ownedStoryItem(item.id)) return fail("${item.name} sudah kamu beli.")
    if (item.price > w.money) return fail("Uangmu tidak cukup untuk ${item.name}.")
    pay(-item.price, "Beli: ${item.name} · ${s.name}")
    receive(item.id)
    advance(5)
    return ShopResult(true, if (item.id in Catalog.story) "${item.name} sudah kamu simpan." else "${item.name} masuk ke tas.")
}

// ------------------------------------------------------------------ online

/** When an order placed now would arrive. Next-day shops arrive at Catalog.NEXT_DAY_AT. */
/** Minutes added to a delivery once you live out of Kota Senja: the shops are in the city, you are not. */
fun Engine.deliveryExtra(): Int = if (w.has("pindah_desa") || w.has("pindah_pelabuhan")) maxOf(Kos.commute(w), 120) else 0

/** Where orders go, for the shop's page: "Diantar ke kos di Kota Senja". */
fun Engine.deliveryTo(): String = when {
    w.has("pindah_desa") -> "Diantar ke rumah di Tanjung Lentera, ${deliveryExtra() / 60} jam lebih lama dari di kota"
    w.has("pindah_pelabuhan") -> "Diantar ke Kota Pelabuhan, ${deliveryExtra() / 60} jam lebih lama dari di kota"
    else -> "Diantar ke kosmu di Kota Senja"
}

fun Engine.arrivalOf(s: Shop): Pair<Int, Int> {
    if (s.delivery >= 24 * 60) return (w.day + s.delivery / (24 * 60)) to Catalog.NEXT_DAY_AT
    val m = w.minutes + s.delivery + deliveryExtra()
    return (w.day + m / (24 * 60)) to (m % (24 * 60))
}

/** Points earned on paying [money] at [s]: [Shop.pointsPer10k] for each Rp 10.000, counted pro rata. */
fun pointsFor(s: Shop, money: Long): Int = (money * s.pointsPer10k / 10_000L).toInt()

/** The most pieces of one item in a single order. Story items come one at a time. */
const val MAX_QTY = 9

fun maxQty(item: Item): Int = if (item.id in Catalog.story) 1 else MAX_QTY

fun Engine.quote(s: Shop, item: Item, usePoints: Boolean, qty: Int = 1): Quote {
    val n = qty.coerceIn(1, maxQty(item))
    val price = item.price * n
    val used = if (usePoints) minOf(w.points.toLong(), price / POINT_VALUE).toInt() else 0
    val discount = used * POINT_VALUE
    val total = price - discount
    val (d, m) = arrivalOf(s)
    return Quote(price, discount, used, total, pointsFor(s, total), d, m, n, pointsFor(s, price), Life.bab1Done(w))
}

/** Order from an online shop: pay now (less a points discount), earn points, and wait for delivery. */
fun Engine.orderOnline(shopId: String, itemId: String, usePoints: Boolean = false, qty: Int = 1): ShopResult {
    val s = Catalog.shop(shopId) ?: return fail("Toko tidak ditemukan.")
    if (s.place != null) return fail("${s.name} tidak menerima pesanan online.")
    if (!shopUnlocked(s)) return fail("${s.name} belum terbuka.")
    if (!isShopOpen(s)) return fail("${s.name} hanya menerima pesanan ${shopHoursText(s)}.")
    val item = Catalog.item(itemId)?.takeIf { it.id in s.items } ?: return fail("Barang ini tidak dijual di ${s.name}.")
    if (ownedStoryItem(item.id)) return fail("${item.name} sudah kamu beli.")
    val q = quote(s, item, usePoints, qty)
    if (q.tooLate) return fail("Pesanan ini baru tiba setelah cerita berakhir.")
    if (q.total > w.money) return fail("Uangmu tidak cukup untuk ${item.name}.")
    val label = if (q.qty > 1) "${item.name} ×${q.qty}" else item.name
    if (q.total > 0) pay(-q.total, "Belanja online: $label · ${s.name}")
    w.points += q.pointsEarned - q.pointsUsed
    w.orders += Order(w.nextId++, item.id, s.id, q.arriveDay, q.arriveMinutes, paid = q.total, pointsUsed = q.pointsUsed, pointsEarned = q.pointsEarned, qty = q.qty)
    val whenText = (if (q.arriveDay == w.day) "hari ini" else "${Tanggal.text(q.arriveDay)}") + " pukul " + World.clockText(q.arriveMinutes)
    return ShopResult(true, "Pesanan dibuat. Tiba $whenText.")
}

/**
 * Cancel an order that hasn't arrived yet: the money and the points used come back,
 * the points it earned go. Returns false when it already arrived or doesn't exist.
 */
fun Engine.cancelOrder(orderId: Int): ShopResult {
    val o = w.orders.firstOrNull { it.id == orderId && !it.arrived } ?: return fail("Pesanan ini sudah tiba atau tidak ada.")
    w.orders.remove(o)
    if (o.paid > 0) pay(o.paid, "Pengembalian: " + (Catalog.item(o.item)?.name ?: o.item))
    w.points = (w.points - o.pointsEarned + o.pointsUsed).coerceAtLeast(0)
    return ShopResult(true, "Pesanan dibatalkan. Uangmu kembali.")
}

/** The soonest order still on its way that raises [need], or null. */
fun Engine.onTheWayFor(need: String): Order? =
    pendingOrders().firstOrNull { o -> (Catalog.item(o.item)?.needs?.get(need) ?: 0) > 0 }

/**
 * What to order again for [need] (Catalog's Needs.MAKAN or MINUM): the newest online order of
 * an item that raises it, at a shop that takes orders now and would deliver before the story ends.
 */
fun Engine.reorderFor(need: String): Pair<Shop, Item>? = if (onTheWayFor(need) != null) null else w.orders.asReversed().asSequence()
    .mapNotNull { o -> val s = Catalog.shop(o.shop); val i = Catalog.item(o.item); if (s != null && i != null) s to i else null }
    .firstOrNull { (s, i) -> (i.needs[need] ?: 0) > 0 && i.id !in Catalog.story && s.place == null && isShopOpen(s) && !quote(s, i, false).tooLate }

fun Order.isDue(w: World): Boolean = w.day > day || (w.day == day && w.minutes >= minutes)

/** Orders on their way, soonest first. */
fun Engine.pendingOrders(): List<Order> = w.orders.filter { !it.arrived }.sortedWith(compareBy({ it.day }, { it.minutes }))

/** Hand over every order whose time has come: into the bag, with a notice. Called from Engine.refresh. */
fun Engine.checkDeliveries() {
    for (o in w.orders) {
        if (o.arrived || !o.isDue(w)) continue
        o.arrived = true
        receive(o.item, o.qty)
        val name = (Catalog.item(o.item)?.name ?: o.item) + if (o.qty > 1) " ×${o.qty}" else ""
        val shop = Catalog.shop(o.shop)?.name ?: o.shop
        notify("belanja", "Pesanan tiba", "$name dari $shop sudah di tas", "bag")
    }
    // Keep the save small: forget old arrived orders beyond the last 30.
    val done = w.orders.filter { it.arrived }
    if (done.size > 30) w.orders.removeAll(done.take(done.size - 30).toSet())
}

// --------------------------------------------------------------------- bag

/** Items in the bag with their counts, in catalog order. */
fun Engine.bagItems(): List<Pair<Item, Int>> = Catalog.items.mapNotNull { i -> w.bag[i.id]?.takeIf { it > 0 }?.let { i to it } }

fun Engine.canUse(item: Item): Boolean = item.needs.isNotEmpty()

fun Engine.usedToday(itemId: String): Boolean = itemId in Catalog.durable && w.has("pakai_${itemId}@${w.day}")

/** Eat, drink, play or take something from the bag. Durable things stay and work once a day. */
fun Engine.useItem(itemId: String): ShopResult {
    val item = Catalog.item(itemId) ?: return fail("Barang tidak dikenal.")
    if ((w.bag[itemId] ?: 0) <= 0) return fail("${item.name} tidak ada di tas.")
    if (item.id == "bahan_masak") return fail("Bahan masakan dimasak lewat aplikasi Rumah, saat kamu di rumah.")
    if (item.id == Needs.UMBRELLA) return fail("Payung tinggal di Tas. Selama ada di sana, hujan tidak membuat suasana hatimu turun.")
    if (item.id == "cincin") return fail("Cincin ini untuk melamar. Pilih \"Lamar\" lewat Ajak di chat orang yang kamu pacari.")
    if (!canUse(item)) return fail("${item.name} tidak bisa dipakai sendiri. Mungkin cocok jadi hadiah.")
    if (usedToday(itemId)) return fail("${item.name} sudah dipakai hari ini. Besok lagi ya.")
    // A cinema ticket is used at the cinema, while it is open.
    if (itemId == "tiket_bioskop" && (w.location != "bioskop" || !placeOpen(Content.place("bioskop"))))
        return fail("Tiket dipakai di Bioskop Lentera, pukul 12.00 sampai 23.00. Berangkat lewat Peta.")
    if (Basi.stale(w, itemId)) return ShopResult(true, Basi.eatStale(this, itemId))
    apply(item.needs.map { (k, v) -> Effect.Need(k, v) })
    if (itemId in Catalog.durable) w.flags += "pakai_${itemId}@${w.day}" else apply(listOf(Effect.Item(itemId, -1)))
    advance(Catalog.useMinutes(itemId))
    val verb = when (item.kind) {
        "makanan" -> "Kamu makan"
        "minuman" -> "Kamu minum"
        "hiburan" -> if (itemId == "buku") "Kamu membaca" else if (itemId == "konsol") "Kamu bermain dengan" else "Kamu memakai"
        else -> "Kamu memakai"
    }
    return ShopResult(true, "$verb ${item.name.replaceFirstChar { it.lowercase() }}.")
}

/** The people a gift can go to: the first five, plus anyone unlocked or already chatting. */
/** People you can send a gift to: everyone whose number you have. */
fun Engine.giftContacts(): List<Contact> = Unlocks.contacts(w)

fun Engine.giftFits(itemId: String, contactId: String): Boolean = itemId in (Catalog.giftFits[contactId] ?: emptySet())

/** Whether this gift already brought the two of you closer once. */
/** A gift you sent: on [day], [name] (and the item, when it is still in the catalog), and how it landed. */
data class GiftNote(val day: Int, val name: String, val item: Item?, val liked: Boolean, val disliked: Boolean)

/** The gifts you have sent [contactId], newest first, read from your chat with them. */
fun Engine.giftsTo(contactId: String): List<GiftNote> = w.sent
    .filter { it.thread == contactId && it.photo == -1 && it.note.startsWith(GIFT_NOTE) && it.note.endsWith(GIFT_END) }
    .map { s ->
        val thing = s.note.removePrefix(GIFT_NOTE).removeSuffix(GIFT_END)
        val item = Catalog.items.firstOrNull { it.name.equals(thing, ignoreCase = true) }
        GiftNote(s.day, item?.name ?: thing.replaceFirstChar { it.uppercase() }, item,
            item != null && giftFits(item.id, contactId), item != null && item.id in Profiles.dislikedItems(contactId))
    }.asReversed()

private const val GIFT_NOTE = "Aku kirim "
private const val GIFT_END = " buat kamu"

fun Engine.giftGiven(itemId: String, contactId: String): Boolean = w.has("hadiah_${itemId}_$contactId")

/**
 * What the courier charges to take a gift to [contactId]: Rp 10.000 in town, Rp 25.000 out of town
 * (the family in Desa Tanjung Lentera, Aira in Kota Pelabuhan after she moves).
 */
fun Engine.courierFee(contactId: String): Long {
    val mine = when { w.has("pindah_desa") -> "desa"; w.has("pindah_pelabuhan") -> "pelabuhan"; else -> "senja" }
    val theirs = when {
        contactId in setOf("ibu", "ayah", "nadia") -> "desa"
        contactId == "sekar" || (contactId == "aira" && w.day > World.LAST_DAY) -> "pelabuhan"
        else -> "senja"
    }
    return when {
        // Living with the family again: you just hand it over.
        mine == "desa" && contactId in setOf("ibu", "ayah", "nadia") -> 0
        mine == theirs -> 10_000
        else -> 25_000
    }
}

/** Give one item to a contact. A gift that suits them brings you closer, once per item per person. */
fun Engine.giveItem(itemId: String, contactId: String): ShopResult {
    val item = Catalog.item(itemId) ?: return fail("Barang tidak dikenal.")
    val c = Content.contact(contactId) ?: return fail("Kontak tidak dikenal.")
    if ((w.bag[itemId] ?: 0) <= 0) return fail("${item.name} tidak ada di tas.")
    if (!item.gift) return fail("${item.name} kurang pas jadi hadiah.")
    val fee = courierFee(contactId)
    if (w.money < fee) return fail("Uangmu kurang untuk ongkos kurir ${Kos.rp(fee)}.")
    pay(-fee, "Ongkos kurir ke ${c.name}")
    if (Basi.stale(w, itemId)) {
        apply(listOf(Effect.Item(itemId, -1), Effect.Var(contactId, -1)))
        return ShopResult(true, "${c.name} membuka ${item.name.lowercase()} darimu, lalu diam. Sudah basi. Kedekatan berkurang.")
    }
    apply(listOf(Effect.Item(itemId, -1)))
    val thing = item.name.replaceFirstChar { it.lowercase() }
    val fits = giftFits(itemId, contactId)
    val first = fits && !giftGiven(itemId, contactId)
    val unwelcome = itemId in Profiles.dislikedItems(contactId)
    // A gift also tells you something about them: the matching profile line opens if it was still locked.
    val fact = Profiles.itemFact(contactId, itemId)
    val learned = fact != null && !Profiles.isOpen(w, contactId, fact)
    val msg = when {
        first -> {
            w.flags += "hadiah_${itemId}_$contactId"
            apply(listOf(Effect.Var(contactId, 1)))
            "${c.name} senang sekali dengan $thing darimu." + if (learned) " Ternyata ${c.name} suka $thing." else ""
        }
        fits -> "${c.name} berterima kasih lagi untuk $thing."
        unwelcome -> {
            w.flags += "tidaksuka_${itemId}_$contactId"
            "${c.name} kurang suka $thing. Kedekatan tidak bertambah." + if (learned) " Sekarang kamu tahu." else ""
        }
        else -> "${c.name} menerima $thing dengan senang."
    }
    // The gift goes by courier and shows in your chat with them, with their answer.
    val reply = when {
        first -> Catalog.giftThanks(contactId, thing)
        fits -> listOf("Wah, $thing lagi? Makasih ya")
        unwelcome -> Catalog.giftAwkward(contactId, thing)
        else -> Catalog.giftNeutral(contactId, thing)
    }
    w.sent += SentPhoto(contactId, -1, beats(contactId).size, w.clock, reply, w.day, GIFT_NOTE + thing + GIFT_END)
    refresh()
    return ShopResult(true, msg)
}
