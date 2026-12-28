package com.rudi.game.phone

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.rudi.game.data.SaveStore
import com.rudi.game.story.deliveryTo
import com.rudi.game.story.Catalog
import com.rudi.game.story.Item
import com.rudi.game.story.Needs
import com.rudi.game.story.POINT_VALUE
import com.rudi.game.story.Shop
import com.rudi.game.story.World
import com.rudi.game.story.isShopOpen
import com.rudi.game.story.maxQty
import com.rudi.game.story.onlineShops
import com.rudi.game.story.orderOnline
import com.rudi.game.story.ownedStoryItem
import com.rudi.game.story.pendingOrders
import com.rudi.game.story.cancelOrder
import com.rudi.game.story.quote
import com.rudi.game.story.shopHoursText
import com.rudi.game.story.shopItems
import com.rudi.game.story.shopUnlocked
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.roundRect

/** Small pieces shared by the Belanja app, the bag and the shops on the map. */
internal object ShopUi {
    private val t get() = Themes.cur.t

    /** "Makan +35 · Kewarasan +5", or what the item is for when it changes no bar. */
    fun effects(i: Item): String {
        val parts = i.needs.entries.map { (k, v) -> (Needs.LABEL[k] ?: k) + " " + (if (v > 0) "+" else "−") + kotlin.math.abs(v) }
        val base = if (parts.isEmpty()) (if (i.gift) "Untuk hadiah" else "Barang keperluan") else parts.joinToString(" · ")
        return if (i.id in Catalog.durable) "$base · bisa dipakai tiap hari" else base
    }

    /** Colour for a bad effect (a minus), apart from the shop's own colour used for good ones. */
    const val BAD = 0xFFE5484D.toInt()

    /** [effects] as text where good effects take [accent] and bad ones a red with a clear minus. */
    fun effectsView(c: android.content.Context, i: Item, accent: Int, size: Float = 12.5f): TextView {
        val tv = c.ptext("", size, W.ink(accent), bold = true)
        if (i.needs.isEmpty()) { tv.text = effects(i); return tv }
        val sb = android.text.SpannableStringBuilder()
        for ((k, v) in i.needs) {
            if (sb.isNotEmpty()) sb.append(" · ")
            val start = sb.length
            sb.append((Needs.LABEL[k] ?: k) + " " + (if (v > 0) "+" else "−") + kotlin.math.abs(v))
            if (v < 0) sb.setSpan(android.text.style.ForegroundColorSpan(W.ink(BAD)), start, sb.length, android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        if (i.id in Catalog.durable) sb.append(" · bisa dipakai tiap hari")
        tv.text = sb
        return tv
    }

    /** "Di tas: 2", or null when you have none. */
    fun owned(h: PhoneHost, i: Item): String? = (h.engine.w.bag[i.id] ?: 0).takeIf { it > 0 }?.let { "Di tas: $it" }

    /** "Kalau dipakai: Makan 42 → 77 · Kesehatan 90 → 88", or null for an item that changes no bar. */
    fun preview(h: PhoneHost, i: Item): String? {
        if (i.needs.isEmpty()) return null
        val w = h.engine.w
        return "Kalau dipakai: " + i.needs.entries.joinToString(" · ") { (k, v) ->
            val now = Needs.get(w, k)
            (Needs.LABEL[k] ?: k) + " $now → ${(now + v).coerceIn(0, 100)}"
        }
    }

    /** "hari ini 19.10", "besok 10.00" or "{tgl:4} 10.00". */
    fun arrival(day: Int, minutes: Int, today: Int): String =
        (when (day) { today -> "hari ini"; today + 1 -> "besok"; else -> "${com.rudi.game.story.Tanggal.text(day)}" }) + " " + World.clockText(minutes)

    fun delivery(s: Shop): String = if (s.delivery >= 24 * 60) "Tiba besok ${World.clockText(Catalog.NEXT_DAY_AT)}" else "Antar ${s.delivery} menit"

    fun grow(): LinearLayout.LayoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    fun wrap(): LinearLayout.LayoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)

    /** One item as a card: name, description, effects, and a button on the right. */
    fun itemCard(h: PhoneHost, i: Item, price: String, accent: Int, action: String, enabled: Boolean, onTap: () -> Unit): LinearLayout {
        val c = h.ctx
        val card = W.card(c, 16f)
        val row = W.row(c)
        val mid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        mid.addView(c.ptext(i.name, 16f, t.text, bold = true))
        mid.addView(c.ptext(i.desc, 13f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
        mid.addView(effectsView(c, i, accent), W.lp().apply { topMargin = c.dp(4) })
        owned(h, i)?.let { mid.addView(c.ptext(it, 12f, t.textDim), W.lp().apply { topMargin = c.dp(2) }) }
        row.addView(mid, grow())
        val right = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.END }
        right.addView(c.ptext(price, 14f, t.text, bold = true, gravity = Gravity.END), wrap())
        val btn = W.button(c, action, color = accent) { onTap() }.apply { minHeight = c.dp(38); setPadding(c.dp(16), c.dp(7), c.dp(16), c.dp(7)) }
        W.disable(btn, !enabled)
        right.addView(btn, wrap().apply { topMargin = c.dp(6) })
        row.addView(right, wrap().apply { marginStart = c.dp(10) })
        card.addView(row)
        return card
    }

    /** A sheet in the phone's theme, shown over everything. */
    fun sheet(c: android.content.Context): LinearLayout = LinearLayout(c).apply {
        orientation = LinearLayout.VERTICAL
        background = roundRect(t.surface, c.dpf(22), if (t.dark) 0x22FFFFFF else 0x14000000, c.dp(1))
        setPadding(c.dp(20), c.dp(18), c.dp(20), c.dp(18))
    }

    /** A label on the left and a value on the right. */
    fun line(c: android.content.Context, label: String, value: String, strong: Boolean = false, color: Int = t.text): LinearLayout {
        val row = W.row(c).apply { setPadding(0, c.dp(4), 0, c.dp(4)) }
        row.addView(c.ptext(label, if (strong) 16f else 14f, if (strong) t.text else t.textDim, bold = strong), grow())
        row.addView(c.ptext(value, if (strong) 17f else 14f, color, bold = true), wrap())
        return row
    }

    /** A two-way choice of chips; [on] is drawn filled. */
    fun chip(c: android.content.Context, text: String, on: Boolean, accent: Int): TextView {
        // Selected: white label on the accent darkened to 4.5:1. Not selected: outline in a readable accent.
        val fill = if (on) W.darkenFor(accent) else 0x00000000
        val label = if (on) 0xFFFFFFFF.toInt() else W.ink(accent)
        return c.ptext(text, 13.5f, label, bold = true, gravity = Gravity.CENTER).apply {
            background = roundRect(fill, c.dpf(18), if (on) fill else label, c.dp(1.5f))
            setPadding(c.dp(12), c.dp(8), c.dp(12), c.dp(8))
            isClickable = true
        }
    }
}

/**
 * Belanja: online shops with delivery to your home. Each shop has its own goods,
 * delivery time and points; points pay part of a later order (1 poin = Rp 100).
 */
class ShopApp(private val h: PhoneHost) {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine
    private val accent = Apps.BELANJA.color
    private lateinit var main: LinearLayout
    private lateinit var bagLabel: TextView

    fun build(): View {
        e.markSeen("belanja")
        main = W.col(c)
        bagLabel = c.ptext("Tas", 15f, PhoneNav.barTextColor(), bold = true).apply { setPadding(c.dp(12), c.dp(6), c.dp(4), c.dp(6)); contentDescription = "Buka tas" }
        W.tappable(bagLabel) { openBag() }
        fillMain()
        return h.nav.page(Apps.BELANJA.name, accent, W.scroll(c, main), bagLabel)
    }

    /** Open the bag on top of the shop list. */
    fun openBag() = BagPage(h).open { fillMain() }

    private fun fillMain() {
        main.removeAllViews()
        val bagCount = e.w.bag.values.sum()
        bagLabel.text = if (bagCount > 0) "Tas · $bagCount" else "Tas"

        // Wallet and points.
        val top = W.card(c, 20f)
        val row = W.row(c)
        val left = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        left.addView(c.ptext("Poin Belanja", 13f, t.textDim))
        left.addView(c.ptext("${e.w.points} poin", 24f, W.ink(accent), bold = true))
        left.addView(c.ptext("= ${SaveStore.money(e.w.points * POINT_VALUE)} potongan", 12f, t.textDim))
        row.addView(left, ShopUi.grow())
        val right = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.END }
        right.addView(c.ptext("Saldo Pay", 13f, t.textDim, gravity = Gravity.END), ShopUi.wrap())
        right.addView(c.ptext(SaveStore.money(e.w.money), 17f, t.text, bold = true, gravity = Gravity.END), ShopUi.wrap())
        row.addView(right, ShopUi.wrap())
        top.addView(row)
        val bagBtn = W.button(c, if (bagCount > 0) "Buka tas ($bagCount barang)" else "Buka tas", filled = false, color = accent) { openBag() }
        top.addView(bagBtn, W.lp().apply { topMargin = c.dp(12) })
        main.addView(top)

        // Orders on their way.
        val pending = e.pendingOrders()
        main.addView(W.header(c, "Pesanan"))
        if (pending.isEmpty()) {
            main.addView(c.ptext("Belum ada pesanan dalam perjalanan.", 14f, t.textDim).apply { setPadding(c.dp(4), 0, 0, c.dp(4)) })
        } else {
            val box = W.card(c, 16f)
            pending.forEachIndexed { k, o ->
                if (k > 0) box.addView(W.divider(c), W.lp(h = c.dp(1)).apply { topMargin = c.dp(8); bottomMargin = c.dp(8) })
                val r = W.row(c)
                val mid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
                mid.addView(c.ptext((Catalog.item(o.item)?.name ?: o.item) + if (o.qty > 1) " ×${o.qty}" else "", 15f, t.text, bold = true))
                mid.addView(c.ptext(Catalog.shop(o.shop)?.name ?: o.shop, 12.5f, t.textDim))
                r.addView(mid, ShopUi.grow())
                val late = o.day > World.LAST_DAY
                r.addView(W.pill(c, "Tiba " + ShopUi.arrival(o.day, o.minutes, e.w.day), if (late) 0xFFE5484D.toInt() else accent), ShopUi.wrap())
                box.addView(r)
                // Changed your mind, or tapped by mistake: cancel while it's still on its way.
                box.addView(W.button(c, "Batalkan pesanan" + if (o.paid > 0) " (uang kembali ${SaveStore.money(o.paid)})" else "", filled = false, color = accent) {
                    h.overlay.confirm("Batalkan pesanan ${Catalog.item(o.item)?.name ?: o.item}?", "Batalkan", "Tidak") {
                        val res = e.cancelOrder(o.id)
                        h.toast(res.message); if (res.ok) { h.sfx(Sfx.COIN); h.changed(); fillMain() }
                    }
                }, W.lp().apply { topMargin = c.dp(8) })
            }
            main.addView(box)
        }
        // Only what came today or yesterday is "new"; older parcels are just things you own.
        val recent = e.w.orders.filter { it.arrived && it.day >= e.w.day - 1 }.takeLast(3).asReversed()
        if (recent.isNotEmpty()) {
            main.addView(c.ptext("Baru tiba: " + recent.joinToString(", ") { Catalog.item(it.item)?.name ?: it.item }, 12.5f, t.textDim).apply {
                setPadding(c.dp(4), c.dp(6), 0, 0)
            })
        }

        // The shops.
        main.addView(W.header(c, "Toko online"))
        for (s in e.onlineShops()) main.addView(shopCard(s), W.lp().apply { bottomMargin = c.dp(10) })
        main.addView(c.ptext("Mau langsung dapat? Datangi warung, minimarket atau mal lewat Peta. Toko dekat hemat tenaga, mal punya semuanya.", 12.5f, t.textDim).apply {
            setPadding(c.dp(4), c.dp(6), c.dp(4), 0)
        })
    }

    private fun shopCard(s: Shop): View {
        val card = W.card(c, 18f)
        val unlocked = e.shopUnlocked(s)
        val open = e.isShopOpen(s)
        val top = W.row(c)
        top.addView(c.ptext(s.name, 17f, t.text, bold = true), ShopUi.grow())
        val (state, color) = when {
            !unlocked -> "Terkunci" to 0xFF8A8A9A.toInt()
            open -> "Buka" to 0xFF30A46C.toInt()
            else -> "Tutup" to 0xFFE5484D.toInt()
        }
        top.addView(W.pill(c, state, color), ShopUi.wrap())
        card.addView(top)
        if (!unlocked) {
            card.addView(c.ptext(Catalog.lockedHint[s.id] ?: "Toko ini belum bisa dipakai.", 13f, t.textDim), W.lp().apply { topMargin = c.dp(4) })
            card.alpha = 0.75f
            W.tappable(card) { h.sfx(Sfx.ERROR); h.toast("${s.name} masih terkunci") }
            return card
        }
        card.addView(c.ptext(Catalog.blurb[s.id] ?: "${s.items.size} barang", 13f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
        val pills = W.row(c).apply { setPadding(0, c.dp(8), 0, 0) }
        pills.addView(W.pill(c, ShopUi.delivery(s), accent), ShopUi.wrap().apply { marginEnd = c.dp(6) })
        pills.addView(W.pill(c, "${s.pointsPer10k} poin / Rp 10.000", accent), ShopUi.wrap().apply { marginEnd = c.dp(6) })
        card.addView(pills)
        if (!open) card.addView(c.ptext("Menerima pesanan ${e.shopHoursText(s)}", 12.5f, W.ink(0xFFE5484D.toInt())), W.lp().apply { topMargin = c.dp(6) })
        W.tappable(card) { h.sfx(Sfx.TAP); shopPage(s) }
        return card
    }

    private fun shopPage(s: Shop) {
        val body = W.col(c)
        fun fill() {
            body.removeAllViews()
            val open = e.isShopOpen(s)
            val info = W.card(c, 18f)
            info.addView(c.ptext(Catalog.blurb[s.id] ?: s.name, 15f, t.text, bold = true))
            info.addView(c.ptext("${ShopUi.delivery(s)} · ${s.pointsPer10k} poin tiap Rp 10.000 · pesanan ${e.shopHoursText(s)}", 13f, t.textDim), W.lp().apply { topMargin = c.dp(4) })
            if (s.place == null) info.addView(c.ptext(e.deliveryTo() + ".", 13f, t.textDim), W.lp().apply { topMargin = c.dp(4) })
            info.addView(c.ptext("Poinmu: ${e.w.points} · Saldo: ${SaveStore.money(e.w.money)}", 13f, W.ink(accent), bold = true), W.lp().apply { topMargin = c.dp(6) })
            if (!open) info.addView(c.ptext("Sedang tutup. Pesan lagi saat jam buka.", 13f, W.ink(0xFFE5484D.toInt()), bold = true), W.lp().apply { topMargin = c.dp(6) })
            body.addView(info)
            val items = e.shopItems(s)
            for (kind in Catalog.KINDS) {
                val group = items.filter { it.kind == kind }
                if (group.isEmpty()) continue
                body.addView(W.header(c, Catalog.KIND_LABEL[kind] ?: kind))
                for (i in group) {
                    val owned = e.ownedStoryItem(i.id)
                    body.addView(ShopUi.itemCard(h, i, SaveStore.money(i.price), accent, if (owned) "Sudah" else "Pesan", open && !owned) {
                        confirm(s, i) { fill() }
                    }, W.lp().apply { bottomMargin = c.dp(8) })
                }
            }
        }
        fill()
        h.nav.openPage(h.nav.page(s.name, accent, W.scroll(c, body))) { fillMain() }
    }

    /** Open the order sheet for [itemId] at [shopId] straight away, e.g. "Pesan lagi" from the needs card. */
    fun orderSheet(shopId: String, itemId: String) {
        val s = Catalog.shop(shopId) ?: return
        val i = Catalog.item(itemId) ?: return
        confirm(s, i) {}
    }

    /** The order sheet: how many, price, points toggle, total and arrival time. */
    private fun confirm(s: Shop, i: Item, after: () -> Unit) {
        val box = ShopUi.sheet(c)
        var usePoints = false
        var qty = 1
        fun fill() {
            box.removeAllViews()
            val q = e.quote(s, i, usePoints, qty)
            box.addView(c.ptext("Pesan ${i.name}", 19f, t.text, bold = true))
            box.addView(c.ptext(s.name, 13f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
            box.addView(ShopUi.effectsView(c, i, accent, 13f), W.lp().apply { topMargin = c.dp(2) })
            ShopUi.preview(h, i)?.let { box.addView(c.ptext(it, 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(2) }) }
            ShopUi.owned(h, i)?.let { box.addView(c.ptext(it, 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(2) }) }
            box.addView(View(c), W.lp(h = c.dp(10)))
            // How many: one order can carry up to nine of the same thing.
            if (maxQty(i) > 1) {
                val qrow = W.row(c).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(0, 0, 0, c.dp(6)) }
                qrow.addView(c.ptext("Jumlah", 14f, t.textDim), ShopUi.grow())
                val minus = ShopUi.chip(c, "−", false, accent).apply { contentDescription = "Kurangi jumlah"; minWidth = c.dp(44) }
                val plus = ShopUi.chip(c, "+", false, accent).apply { contentDescription = "Tambah jumlah"; minWidth = c.dp(44) }
                minus.setOnClickListener { if (qty > 1) { qty--; h.sfx(Sfx.TAP); fill() } }
                plus.setOnClickListener { if (qty < maxQty(i)) { qty++; h.sfx(Sfx.TAP); fill() } }
                if (qty <= 1) minus.alpha = 0.4f
                if (qty >= maxQty(i)) plus.alpha = 0.4f
                qrow.addView(minus, ShopUi.wrap())
                qrow.addView(c.ptext("$qty", 17f, t.text, bold = true, gravity = Gravity.CENTER), LinearLayout.LayoutParams(c.dp(44), ViewGroup.LayoutParams.WRAP_CONTENT))
                qrow.addView(plus, ShopUi.wrap())
                box.addView(qrow)
            }
            box.addView(ShopUi.line(c, if (q.qty > 1) "Harga (${q.qty} × ${SaveStore.money(i.price)})" else "Harga", SaveStore.money(q.price)))
            if (q.discount > 0) box.addView(ShopUi.line(c, "Potongan ${q.pointsUsed} poin", "−" + SaveStore.money(q.discount), color = W.ink(0xFF30A46C.toInt())))
            box.addView(W.divider(c), W.lp(h = c.dp(1)).apply { topMargin = c.dp(6); bottomMargin = c.dp(6) })
            box.addView(ShopUi.line(c, "Total", SaveStore.money(q.total), strong = true))

            val toggle = W.row(c).apply { setPadding(0, c.dp(10), 0, c.dp(4)) }
            val off = ShopUi.chip(c, "Tanpa poin", !usePoints, accent)
            val on = ShopUi.chip(c, if (e.w.points > 0) "Pakai poin (${e.w.points})" else "Belum ada poin", usePoints, accent)
            off.setOnClickListener { if (usePoints) { usePoints = false; h.sfx(Sfx.TAP); fill() } }
            on.setOnClickListener { if (!usePoints && e.w.points > 0) { usePoints = true; h.sfx(Sfx.TAP); fill() } }
            if (e.w.points == 0) on.alpha = 0.5f
            toggle.addView(off, ShopUi.grow().apply { marginEnd = c.dp(6) })
            toggle.addView(on, ShopUi.grow().apply { marginStart = c.dp(6) })
            box.addView(toggle)

            box.addView(c.ptext("Tiba " + ShopUi.arrival(q.arriveDay, q.arriveMinutes, e.w.day) + " · dapat +${q.pointsEarned} poin", 13.5f, t.text), W.lp().apply { topMargin = c.dp(8) })
            // How points are earned, so +0 or a smaller number never comes as a surprise.
            val rule = "Poin dihitung dari uang yang kamu bayar: ${s.pointsPer10k} poin tiap Rp 10.000." +
                if (q.pointsUsed > 0 && q.pointsWithout > q.pointsEarned) " Tanpa poin, pesanan ini memberi +${q.pointsWithout} poin." else ""
            box.addView(c.ptext(rule, 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
            if (q.tooLate) box.addView(c.ptext("Pesanan ini baru tiba setelah cerita berakhir, jadi tidak bisa dipesan.", 13f, W.ink(0xFFE5484D.toInt()), bold = true), W.lp().apply { topMargin = c.dp(4) })
            val short = q.total > e.w.money
            if (short) box.addView(c.ptext("Saldo Pay tidak cukup (${SaveStore.money(e.w.money)}).", 13f, W.ink(0xFFE5484D.toInt()), bold = true), W.lp().apply { topMargin = c.dp(4) })

            val buttons = W.row(c).apply { setPadding(0, c.dp(16), 0, 0) }
            buttons.addView(W.button(c, "Batal", filled = false, color = accent) { h.overlay.pop() }, ShopUi.grow().apply { marginEnd = c.dp(6) })
            val pay = W.button(c, if (q.total > 0) "Bayar ${SaveStore.money(q.total)}" else "Pesan gratis", color = accent) {
                val r = e.orderOnline(s.id, i.id, usePoints, qty)
                if (r.ok) {
                    h.overlay.pop(); h.sfx(Sfx.COIN); h.changed(); after()
                } else h.sfx(Sfx.ERROR)
                h.toast(r.message)
            }
            W.disable(pay, short || q.tooLate)
            buttons.addView(pay, ShopUi.grow().apply { marginStart = c.dp(6) })
            box.addView(buttons)
        }
        fill()
        h.overlay.push(box, fullHeight = false)
    }
}
