package com.rudi.game.phone

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import com.rudi.game.story.Content
import com.rudi.game.story.Effect
import com.rudi.game.story.HomeLife
import com.rudi.game.story.Kejadian
import com.rudi.game.story.Kos
import com.rudi.game.story.Needs
import com.rudi.game.story.Reminders
import com.rudi.game.story.World
import com.rudi.game.story.isShopOpen
import com.rudi.game.story.onlineShops
import com.rudi.game.story.shopUnlocked
import com.rudi.game.ui.dp

/**
 * "Rumah": what you can do in your room, each with the time it takes and what it
 * does to the bars. Rest, a nap, TV and games bring energy and sanity back; chores
 * cost energy but calm you; cooking is cheaper than buying food.
 *
 * What can be done now comes first, the one your bars need most on top; each card says
 * when it would end and what in the Kalender it would run over. What can't be done waits
 * below with its reason in a calm colour, and a way out where there is one (wait until
 * the hour, buy the ingredients). Away from home, one "Pulang lewat Peta" button
 * replaces a red line on every card.
 */
class HomeApp(private val h: PhoneHost) {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine
    private val body = W.col(c)

    fun build(): View {
        fill()
        return h.nav.page(Apps.HOME.name, Apps.HOME.color, W.scroll(c, body))
    }

    private fun fill() {
        body.removeAllViews()
        body.addView(NeedsView(c, { e.w }, t.text, t.surface).apply { setPadding(c.dp(4), c.dp(4), c.dp(4), c.dp(8)) }, W.lp())
        kejadian()
        kos()
        val home = e.w.location == "rumah"
        if (home) {
            body.addView(c.ptext("Sekarang ${e.w.slot.label} ${e.w.clock}. Setiap kegiatan memakan waktu.", 13.5f, t.textDim), W.lp().apply { bottomMargin = c.dp(6) })
        } else {
            body.addView(c.ptext("Kamu sedang di ${Content.place(e.w.location).name}. Kegiatan di rumah bisa dilakukan setelah pulang.", 13.5f, t.textDim), W.lp().apply { bottomMargin = c.dp(6) })
            val trip = e.travelCost(Content.place("rumah"))
            body.addView(W.button(c, "Pulang lewat Peta · $trip menit", color = Apps.MAP.color) { h.openApp("map", "rumah") },
                W.lp().apply { bottomMargin = c.dp(10) })
        }
        section("Di rumah", HomeLife.at("rumah"), showAway = false)
        section("Di luar", HomeLife.all.filter { it.place != "rumah" && HomeLife.offered(e.w, it) }, showAway = true)
    }

    /** Something that happened today: what it did, and two choices when it waits for you. */
    private fun kejadian() {
        val ev = Kejadian.today(e.w) ?: return
        val box = W.card(c)
        box.addView(c.ptext("Hari ini: " + ev.title, 16f, t.text, bold = true))
        box.addView(c.ptext(ev.text, 13f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
        val waiting = Kejadian.pending(e.w)
        if (waiting?.id == ev.id) {
            box.addView(c.ptext("Bisa dijawab sampai malam ini. Besok pagi kejadian ini lewat.", 12f, t.textDim), W.lp().apply { topMargin = c.dp(4) })
            ev.picks.forEachIndexed { i, p ->
                val why = Kejadian.pickBlocked(e.w, p)
                if (why != null) box.addView(c.ptext(p.label + ": " + why, 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(8) })
                else box.addView(W.button(c, p.label, filled = i == 0, color = Apps.HOME.color) {
                    h.unlessSkipping(p.minutes, p.label.lowercase() + " (" + com.rudi.game.story.Reminders.duration(p.minutes) + ")") {
                        val r = Kejadian.choose(e, i) ?: return@unlessSkipping
                        h.sfx(Sfx.POP); h.toast(r); h.changed(); fill()
                    }
                }, W.lp().apply { topMargin = c.dp(8) })
            }
        } else {
            val i = Kejadian.picked(e.w, ev)
            if (i != null) box.addView(c.ptext(ev.picks[i].result, 13f, t.text), W.lp().apply { topMargin = c.dp(6) })
        }
        body.addView(box, W.lp().apply { bottomMargin = c.dp(10) })
    }

    /** Your room in the city: where, what it costs, when rent is next, and a way to look for another. */
    private fun kos() {
        val w = e.w
        val cur = Kos.current(w)
        val box = W.card(c)
        when {
            cur != null -> {
                box.addView(c.ptext(cur.name, 16f, t.text, bold = true))
                val due = Kos.dueDay(w)
                box.addView(c.ptext("Sewa ${Kos.rp(Kos.price(w, cur))} per bulan · ${cur.toCampus} menit ke kampus" + (due?.let { " · berikutnya ${com.rudi.game.story.Tanggal.text(it)}" } ?: ""), 13f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
                box.addView(c.ptext(cur.nights, 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
                if (cur.id == "melati") box.addView(c.ptext("Pintu dikunci pukul 22.00. Pulang lebih malam, kamu tidur di teras.", 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
                if (Kos.owed(w) > 0) {
                    box.addView(W.pill(c, "Tunggakan ${Kos.rp(Kos.owed(w))}. Telat sekali lagi, kamu harus keluar.", WorkApp.CLASH), ShopUi.wrap().apply { topMargin = c.dp(6) })
                    if (w.money >= Kos.owed(w)) box.addView(W.button(c, "Bayar sewa ${Kos.rp(Kos.owed(w))}", color = Apps.HOME.color) {
                        val r = Kos.payOwed(e) ?: return@button
                        h.sfx(Sfx.COIN); h.toast(r); h.changed(); fill()
                    }, W.lp().apply { topMargin = c.dp(8) })
                    else box.addView(c.ptext("Uangmu belum cukup untuk melunasinya. Cari kerja di aplikasi Kerja.", 12.5f, WorkApp.CLASH), W.lp().apply { topMargin = c.dp(6) })
                }
            }
            w.has(Kos.EVICTED) -> box.addView(c.ptext("Kamu tidak punya kamar. Tidur di mana saja membuat badan remuk: cari kos baru.", 14f, t.text, bold = true))
            else -> box.addView(c.ptext("Kamu baru tiba dari Desa Tanjung Lentera dan belum punya kos. Pilih satu, Ibu membantu sewa pertamanya.", 14f, t.text, bold = true))
        }
        box.addView(W.button(c, if (cur == null) "Cari kos" else "Pindah kos", filled = cur == null, color = Apps.HOME.color) { kosSheet() }, W.lp().apply { topMargin = c.dp(8) })
        body.addView(box, W.lp().apply { bottomMargin = c.dp(10) })
    }

    private fun kosSheet() {
        val list = W.col(c)
        list.addView(c.ptext("Survei tiga kos di Kota Senja. Sewa dibayar di muka untuk 30 hari, lalu ditagih tiap 30 hari dari uangmu.", 13f, t.textDim), W.lp().apply { bottomMargin = c.dp(8) })
        for (o in Kos.forRent) {
            val box = W.card(c)
            box.addView(c.ptext(o.name, 16f, t.text, bold = true))
            box.addView(c.ptext("${Kos.rp(o.price)} per bulan" + (if (o.deposit > 0) " + deposit ${Kos.rp(o.deposit)}, kembali saat pindah" else "") + " · ${o.toCampus} menit ke kampus", 13f, t.text), W.lp().apply { topMargin = c.dp(2) })
            box.addView(c.ptext(o.desc, 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
            box.addView(c.ptext(o.nights, 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
            val why = Kos.whyNot(e, o)
            if (why != null) box.addView(c.ptext(why, 12.5f, WorkApp.CLASH), W.lp().apply { topMargin = c.dp(6) })
            else box.addView(W.button(c, "Sewa", color = Apps.HOME.color) { take(o, false) }, W.lp().apply { topMargin = c.dp(8) })
            if (Kos.canNego(e.w, o) && Kos.whyNot(e, o, true) == null)
                box.addView(W.button(c, "Tawar: bantu sapu halaman, ${Kos.rp(Kos.NEGO_PRICE)}", filled = false, color = Apps.HOME.color) { take(o, true) }, W.lp().apply { topMargin = c.dp(6) })
            list.addView(box, W.lp().apply { bottomMargin = c.dp(8) })
        }
        h.overlay.push(h.overlay.panel("Cari kos", list))
    }

    private fun take(o: Kos.Option, nego: Boolean) {
        val cost = Kos.moveCost(e.w, o, nego)
        val help = Kos.firstHelp(e.w)
        val back = Kos.refund(e.w)
        val net = cost - help - back
        val text = buildString {
            append("Sewa ${o.name}? Biayanya ${Kos.rp(cost)}")
            if (o.deposit > 0) append(" termasuk deposit")
            append(".")
            if (help > 0) append("\nIbu membantu ${Kos.rp(help)}.")
            if (back > 0) append("\nDeposit kos lamamu ${Kos.rp(back)} kembali.")
            append(if (net >= 0) "\nUangmu berkurang ${Kos.rp(net)}." else "\nUangmu bertambah ${Kos.rp(-net)}.")
        }
        h.overlay.confirm(text, "Sewa") {
            val r = Kos.choose(e, o, nego) ?: return@confirm
            h.overlay.pop(); h.sfx(Sfx.COIN); h.toast(r); h.changed(); fill()
        }
    }

    /** One group of cards: the ones you can do now first (most needed on top), the rest after them. */
    private fun section(title: String, list: List<HomeLife.Activity>, showAway: Boolean) {
        body.addView(W.header(c, title))
        val (now, later) = list.partition { HomeLife.blocked(e, it) == null }
        for (a in now.sortedByDescending { need(it) }) body.addView(card(a, null), W.lp().apply { bottomMargin = c.dp(8) })
        for (a in later) {
            val why = HomeLife.blocked(e, a)
            // Away from home, every room card would say the same thing: the button above already says it once.
            val away = !showAway && e.w.location != a.place
            body.addView(card(a, if (away) null else why, dim = true), W.lp().apply { bottomMargin = c.dp(8) })
        }
    }

    /** How much the bars want [a] right now: what it adds, weighted by how low each bar is. */
    private fun need(a: HomeLife.Activity): Int = a.effects.filterIsInstance<Effect.Need>().filter { it.add > 0 }
        .sumOf { it.add * (100 - Needs.get(e.w, it.name)) }

    private fun card(a: HomeLife.Activity, why: String?, dim: Boolean = false): View {
        val box = W.card(c)
        val top = W.row(c)
        // No padding of its own (W.col adds a screen's worth at the bottom): the card's padding is enough.
        val text = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        val head = W.row(c)
        head.addView(c.ptext(a.label, 16f, t.text, bold = true), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        text.addView(head)
        text.addView(c.ptext(a.desc + if (com.rudi.game.story.Puasa.breaks(e.w, a.effects)) com.rudi.game.story.Puasa.NOTE else "", 13f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
        // How long, and (when it can start now) when it would end, in one pill under the title, so the card stays low.
        val end = World.clockText((e.w.minutes + a.minutes).coerceAtMost(24 * 60 - 1))
        text.addView(W.pill(c, Reminders.duration(a.minutes) + if (dim) "" else " · selesai $end", Apps.HOME.color), ShopUi.wrap().apply { topMargin = c.dp(6) })
        top.addView(text, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        if (!dim) {
            // A compact button on the right, named for what it does, so more cards fit on the screen.
            val go = W.button(c, verb(a), color = Apps.HOME.color) {
                h.unlessSkipping(a.minutes, a.label.replaceFirstChar { it.lowercase() } + " (" + Reminders.duration(a.minutes) + ")", dest = a.place) {
                    val r = HomeLife.doIt(e, a) ?: return@unlessSkipping
                    h.sfx(Sfx.POP); h.toast(r); h.changed(); fill()
                }
            }.apply { setPadding(c.dp(14), c.dp(8), c.dp(14), c.dp(8)); minHeight = c.dp(44) }
            top.addView(go, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = c.dp(10) })
        }
        box.addView(top)
        if (!dim) {
            // What in the Kalender it would run over.
            Reminders.wouldSkip(e, a.minutes, a.place)?.let { ev ->
                box.addView(W.pill(c, "Bentrok dengan ${ev.title} pukul ${ev.time}", WorkApp.CLASH), W.lp().apply { topMargin = c.dp(6) })
            }
        }
        if (why != null) {
            val reason = W.row(c).apply { setPadding(0, c.dp(6), 0, 0); gravity = Gravity.CENTER_VERTICAL }
            reason.addView(c.ptext(why, 12.5f, t.textDim), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            way(a)?.let { reason.addView(it, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = c.dp(8) }) }
            box.addView(reason)
        }
        if (dim) box.alpha = 0.82f
        return box
    }

    /** The button's own word: what pressing it does. */
    private fun verb(a: HomeLife.Activity): String = when (a.id) {
        "minum" -> "Minum"; "masak" -> "Masak"; "mi" -> "Masak mi"; "tidur_siang" -> "Tidur"; "mandi" -> "Mandi"
        "tv" -> "Nonton"; "konsol" -> "Main"; "bersih" -> "Bersihkan"; "latihan" -> "Latihan"; else -> "Lakukan"
    }

    /** A way past what blocks [a], when there is one: wait for its hour, or buy what it needs. */
    private fun way(a: HomeLife.Activity): View? {
        val w = e.w
        if (w.location != a.place) return null
        if (w.minutes < a.from && HomeLife.blocked(e, a)?.startsWith("Bisa mulai") == true) {
            val wait = a.from - w.minutes
            val how = Reminders.duration(wait)
            return small("Tunggu sampai ${World.clockText(a.from)} ($how)") {
                // A wait of hours is asked about first, with how long it is (and any appointment it would skip).
                val go = { e.advance(wait); e.refresh(); h.changed(); fill() }
                if (Reminders.wouldSkip(e, wait, a.place) != null) h.unlessSkipping(wait, "menunggu $how sampai ${World.clockText(a.from)}", dest = a.place) { go() }
                else h.overlay.confirm("Tunggu $how sampai pukul ${World.clockText(a.from)}?", "Tunggu") { go() }
            }
        }
        val item = a.needs
        if (item != null && !a.keeps && (w.bag[item] ?: 0) <= 0) {
            val shop = e.onlineShops().firstOrNull { item in it.items && e.shopUnlocked(it) && e.isShopOpen(it) }
            if (shop != null) return small("Beli bahan") { ShopApp(h).orderSheet(shop.id, item) }
        }
        return null
    }

    private fun small(text: String, go: () -> Unit) = W.button(c, text, filled = false, color = Apps.HOME.color) { go() }.apply {
        textSize = 13f * com.rudi.game.phone.Themes.cur.textScale; setPadding(c.dp(12), c.dp(6), c.dp(12), c.dp(6)); minHeight = c.dp(40)
    }
}
