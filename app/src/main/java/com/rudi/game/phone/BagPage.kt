package com.rudi.game.phone

import android.view.View
import android.widget.LinearLayout
import com.rudi.game.data.SaveStore
import com.rudi.game.story.Catalog
import com.rudi.game.story.Content
import com.rudi.game.story.Item
import com.rudi.game.story.bagItems
import com.rudi.game.story.buyInPerson
import com.rudi.game.story.canUse
import com.rudi.game.story.giftContacts
import com.rudi.game.story.giftFits
import com.rudi.game.story.giftGiven
import com.rudi.game.story.giveItem
import com.rudi.game.story.courierFee
import com.rudi.game.story.isShopOpen
import com.rudi.game.story.ownedStoryItem
import com.rudi.game.story.shopHoursText
import com.rudi.game.story.shopItems
import com.rudi.game.story.shopsAt
import com.rudi.game.story.useItem
import com.rudi.game.story.usedToday
import com.rudi.game.ui.dp

/** Tas: what you own. Eat, drink or play with it (Pakai), or give it to someone (Beri). */
class BagPage(private val h: PhoneHost) {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine
    private val accent = Apps.BELANJA.color
    private val body = W.col(c)

    fun build(): View {
        fill()
        return h.nav.page("Tas", accent, W.scroll(c, body))
    }

    /** Slide the bag in as a page; [onReturn] runs when going back. */
    fun open(onReturn: () -> Unit = {}) = h.nav.openPage(build(), onReturn)

    private fun fill() {
        body.removeAllViews()
        val owned = e.bagItems()
        body.addView(c.ptext("Pakai untuk makan, minum atau bersantai. Beri untuk jadi hadiah.", 13f, t.textDim).apply { setPadding(c.dp(4), 0, c.dp(4), c.dp(6)) })
        if (owned.isEmpty()) {
            body.addView(W.empty(c, "Tasmu masih kosong.\nBelanja di aplikasi Belanja atau datangi toko lewat Peta."))
            return
        }
        for (kind in Catalog.KINDS) {
            val group = owned.filter { it.first.kind == kind }
            if (group.isEmpty()) continue
            body.addView(W.header(c, Catalog.KIND_LABEL[kind] ?: kind))
            for ((i, n) in group) body.addView(itemRow(i, n), W.lp().apply { bottomMargin = c.dp(8) })
        }
        // Below the items: where to get more.
        val more = W.card(c, 16f)
        more.addView(c.ptext("Butuh barang lain?", 15f, t.text, bold = true))
        more.addView(c.ptext("Pesan lewat Belanja, atau datangi toko lewat Peta. Kesukaan tiap orang ada di profil mereka.", 13f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
        val go = W.row(c).apply { setPadding(0, c.dp(10), 0, 0) }
        go.addView(W.button(c, "Belanja", color = accent) { h.openApp(Apps.BELANJA.id) }, ShopUi.grow().apply { marginEnd = c.dp(6) })
        go.addView(W.button(c, "Peta", filled = false, color = accent) { h.openApp(Apps.MAP.id) }, ShopUi.grow().apply { marginStart = c.dp(6) })
        more.addView(go)
        body.addView(more, W.lp().apply { topMargin = c.dp(8) })
    }

    /** People known to like [i] (their profile line about it is open), for "Cocok untuk: …". */
    private fun fans(i: Item): List<String> = e.giftContacts().filter { ct ->
        val f = com.rudi.game.story.Profiles.itemFact(ct.id, i.id)
        f != null && f.section == com.rudi.game.story.Profiles.Section.SUKA && com.rudi.game.story.Profiles.isOpen(e.w, ct.id, f)
    }.map { it.name }

    private fun itemRow(i: Item, count: Int): View {
        val card = W.card(c, 16f)
        val top = W.row(c)
        top.addView(c.ptext(i.name, 16f, t.text, bold = true), ShopUi.grow())
        top.addView(W.pill(c, "×$count", accent), ShopUi.wrap())
        card.addView(top)
        if (com.rudi.game.story.Basi.stale(e.w, i.id)) card.addView(W.pill(c, "Basi: jangan dimakan atau diberikan", WorkApp.CLASH), ShopUi.wrap().apply { topMargin = c.dp(4) })
        else com.rudi.game.story.Basi.goodUntil(e.w, i.id)?.let { card.addView(c.ptext("Tahan sampai ${com.rudi.game.story.Tanggal.text(it)}", 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(2) }) }
        card.addView(c.ptext(i.desc + if (com.rudi.game.story.Puasa.breaks(e.w, i)) com.rudi.game.story.Puasa.NOTE else "", 13f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
        card.addView(ShopUi.effectsView(c, i, accent), W.lp().apply { topMargin = c.dp(4) })
        if (i.gift) fans(i).takeIf { it.isNotEmpty() }?.let {
            card.addView(c.ptext("♥ Cocok untuk: " + it.joinToString(", "), 12.5f, W.ink(0xFFEC628C.toInt()), bold = true), W.lp().apply { topMargin = c.dp(4) })
        }
        val buttons = W.row(c).apply { setPadding(0, c.dp(10), 0, 0) }
        if (e.canUse(i)) {
            val used = e.usedToday(i.id)
            // How long using it takes, when that's more than a moment ("Pakai · 2 jam"), and a warning first
            // when it would run over an appointment.
            val mins = com.rudi.game.story.Catalog.useMinutes(i.id)
            val dur = com.rudi.game.story.Reminders.duration(mins)
            val use = W.button(c, if (used) "Besok lagi" else if (mins > 15) "Pakai · $dur" else "Pakai", color = accent) {
                h.unlessSkipping(mins, "memakai ${i.name.lowercase()} ($dur)") {
                    val r = e.useItem(i.id)
                    h.sfx(if (r.ok) Sfx.SUCCESS else Sfx.ERROR)
                    h.toast(r.message)
                    if (r.ok) { h.changed(); fill() }
                }
            }
            W.disable(use, used)
            buttons.addView(use, ShopUi.grow().apply { marginEnd = c.dp(6) })
        }
        if (i.gift) buttons.addView(W.button(c, "Beri", filled = false, color = accent) { pickContact(i) }, ShopUi.grow().apply { marginStart = c.dp(6) })
        if (buttons.childCount > 0) card.addView(buttons)
        return card
    }

    /** Who gets the gift: unlocked contacts, with a soft hint when it suits them. */
    private fun pickContact(i: Item) {
        val box = ShopUi.sheet(c)
        box.addView(c.ptext("Beri ${i.name} ke siapa?", 18f, t.text, bold = true))
        box.addView(c.ptext("Dikirim lewat kurir (Rp 10.000 di kotamu, Rp 25.000 ke kota lain; gratis ke orang serumah), jadi tidak perlu bertemu. Balasannya muncul di ChatApp.", 13f, t.textDim), W.lp().apply { topMargin = c.dp(2); bottomMargin = c.dp(8) })
        for (ct in e.giftContacts()) {
            val row = W.row(c).apply { setPadding(c.dp(4), c.dp(8), c.dp(4), c.dp(8)) }
            row.addView(Avatar(c, ct.name, ct.color), LinearLayout.LayoutParams(c.dp(40), c.dp(40)))
            val mid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(12), 0, 0, 0) }
            mid.addView(c.ptext(ct.name, 15.5f, t.text, bold = true))
            mid.addView(c.ptext(ct.status, 12.5f, t.textDim).apply { maxLines = 1 })
            row.addView(mid, ShopUi.grow())
            // What you know about them and this thing: liked, not liked (once their profile shows it), or already given.
            val fact = com.rudi.game.story.Profiles.itemFact(ct.id, i.id)?.takeIf { com.rudi.game.story.Profiles.isOpen(e.w, ct.id, it) }
            val given = e.giftGiven(i.id, ct.id)
            when {
                given -> row.addView(W.pill(c, "sudah pernah", t.textDim), ShopUi.wrap())
                fact?.section == com.rudi.game.story.Profiles.Section.TIDAK_SUKA -> row.addView(W.pill(c, "kurang suka", 0xFFE5A93D.toInt()), ShopUi.wrap())
                // Only once their profile tells you (the profile's "Dekati lagi" keeps its meaning).
                e.giftFits(i.id, ct.id) && fact?.section == com.rudi.game.story.Profiles.Section.SUKA -> row.addView(W.pill(c, "♥ cocok", 0xFFEC628C.toInt()), ShopUi.wrap())
            }
            W.tappable(row) {
                // Ask first: a gift can't be taken back.
                val note = when {
                    given -> "\n${ct.name} sudah pernah menerima ${i.name}."
                    fact?.section == com.rudi.game.story.Profiles.Section.TIDAK_SUKA -> "\n${ct.name} kurang suka ${i.name}."
                    else -> ""
                }
                h.overlay.pop()
                h.overlay.confirm(if (e.courierFee(ct.id) == 0L) "Berikan ${i.name} langsung ke ${ct.name}?$note" else "Kirim ${i.name} ke ${ct.name} lewat kurir?\nOngkos kirim ${com.rudi.game.data.SaveStore.money(e.courierFee(ct.id))}.$note", if (e.courierFee(ct.id) == 0L) "Berikan" else "Kirim") {
                    val r = e.giveItem(i.id, ct.id)
                    h.sfx(if (r.ok) Sfx.SUCCESS else Sfx.ERROR)
                    h.toast(r.message)
                    if (r.ok) { h.changed(); fill() }
                }
            }
            box.addView(row, W.lp())
        }
        box.addView(W.button(c, "Batal", filled = false, color = accent) { h.overlay.pop() }, W.lp().apply { topMargin = c.dp(12) })
        h.overlay.push(box, fullHeight = false)
    }
}

/**
 * The shop(s) at a place on the map, for buying in person: buy buttons when you
 * are there and it is open, else a note with the opening hours.
 * Wired from the Map sheet: `openShopAt(h, p.id)`.
 */
fun openShopAt(h: PhoneHost, placeId: String) {
    val c = h.ctx
    val e = h.engine
    val t = Themes.cur.t
    val accent = Apps.BELANJA.color
    val shops = e.shopsAt(placeId)
    val placeName = Content.places.firstOrNull { it.id == placeId }?.name ?: shops.firstOrNull()?.name ?: "Toko"
    val body = W.col(c)
    fun fill() {
        body.removeAllViews()
        if (shops.isEmpty()) { body.addView(W.empty(c, "Tidak ada toko di sini.")); return }
        val here = e.w.location == placeId
        for (s in shops) {
            val open = e.isShopOpen(s)
            val info = W.card(c, 18f)
            val top = W.row(c)
            top.addView(c.ptext(s.name, 17f, t.text, bold = true), ShopUi.grow())
            top.addView(W.pill(c, if (open) "Buka" else "Tutup", if (open) 0xFF30A46C.toInt() else 0xFFE5484D.toInt()), ShopUi.wrap())
            info.addView(top)
            info.addView(c.ptext("Jam buka: ${e.shopHoursText(s)} · Saldo ${SaveStore.money(e.w.money)}", 13f, t.textDim), W.lp().apply { topMargin = c.dp(4) })
            val note = when {
                !open -> "Sedang tutup. Datang lagi saat jam buka."
                !here -> "Pergi ke $placeName lewat Peta untuk belanja langsung."
                else -> null
            }
            if (note != null) info.addView(c.ptext(note, 13f, W.ink(if (!open) 0xFFE5484D.toInt() else accent), bold = true), W.lp().apply { topMargin = c.dp(6) })
            body.addView(info, W.lp().apply { bottomMargin = c.dp(4) })
            // A long list (the mall) in the same groups as Belanja: Makanan, Minuman, Hiburan, Hadiah, Kebutuhan.
            val all = e.shopItems(s)
            val grouped = all.size > 12
            for (i in Catalog.KINDS.flatMap { k -> all.filter { it.kind == k } } + all.filter { it.kind !in Catalog.KINDS }) {
                if (grouped && all.first { it.kind == i.kind } === i) body.addView(W.header(c, Catalog.KIND_LABEL[i.kind] ?: i.kind))
                val owned = e.ownedStoryItem(i.id)
                body.addView(ShopUi.itemCard(h, i, SaveStore.money(i.price), accent, if (owned) "Sudah" else "Beli", here && open && !owned && i.price <= e.w.money) {
                    // One tap more before money changes hands, like the online order sheet.
                    h.overlay.confirm("Beli ${i.name} seharga ${SaveStore.money(i.price)}?\nSaldo Pay: ${SaveStore.money(e.w.money)}" +
                        (ShopUi.preview(h, i)?.let { "\n$it" } ?: "") + (ShopUi.owned(h, i)?.let { "\n$it" } ?: ""), "Beli") {
                        val r = e.buyInPerson(s.id, i.id)
                        h.sfx(if (r.ok) Sfx.COIN else Sfx.ERROR)
                        h.toast(r.message)
                        if (r.ok) { h.changed(); fill() }
                    }
                }, W.lp().apply { topMargin = c.dp(8) })
            }
        }
        val bag = e.w.bag.values.sum()
        body.addView(W.button(c, if (bag > 0) "Lihat tas ($bag barang)" else "Lihat tas", filled = false, color = accent) {
            BagPage(h).open { fill() }
        }, W.lp().apply { topMargin = c.dp(14) })
    }
    fill()
    h.nav.openPage(h.nav.page(placeName, accent, W.scroll(c, body)))
}
