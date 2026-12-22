package com.rudi.game.phone

import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.StyleSpan
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.rudi.game.story.Content
import com.rudi.game.story.Persona
import com.rudi.game.story.Slot
import com.rudi.game.story.Social
import com.rudi.game.story.World
import com.rudi.game.ui.CgView
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.roundRect

/**
 * Jendela: the town's photo and status feed (story/Social). Posts appear as game
 * time passes; like one once, leave one comment picked from a few options, and post
 * your own Gallery photos with a short caption. [ref] is a post to open (a notice):
 * a post id, or "me:<id>" for one of yours.
 */
class JendelaApp(private val h: PhoneHost, private val ref: String = "") {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine
    private val accent = Apps.JENDELA.color
    private val heart = 0xFFE5484D.toInt()
    private val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(12), c.dp(10), c.dp(12), c.dp(30)) }
    /** null: everyone; "me": your own posts. */
    private var tab: String? = null
    /** Pages showing one person or one post, refilled after a like or comment. */
    private val refills = ArrayList<() -> Unit>()

    fun build(): View {
        e.markSeen(Social.APP)
        fill()
        val add = c.ptext("+ Posting", 15f, PhoneNav.barTextColor(), bold = true).apply {
            setPadding(c.dp(10), c.dp(6), c.dp(6), c.dp(6)); contentDescription = "Posting foto"
        }
        W.tappable(add) { startPost() }
        if (ref.isNotEmpty()) body.post { openRef(ref) }
        return h.nav.page(Apps.JENDELA.name, accent, W.scroll(c, body), actions = add)
    }

    private fun refresh() { fill(); refills.forEach { it() } }

    private fun fill() {
        body.removeAllViews()
        body.addView(brand())
        body.addView(tabs(), W.lp().apply { topMargin = c.dp(8); bottomMargin = c.dp(6) })
        val items = Social.feed(e.w, tab)
        if (items.isEmpty()) {
            body.addView(W.empty(c, if (tab == "me") "Kamu belum posting. Ambil foto lewat Kamera, lalu tekan + Posting."
                else "Belum ada kabar. Kabar dari teman-temanmu akan muncul seiring waktu."))
            return
        }
        for (it in items) body.addView(card(it), W.lp().apply { topMargin = c.dp(8) })
    }

    /** The wordmark: the window glyph and a tagline. */
    private fun brand(): View {
        val row = W.row(c).apply { setPadding(c.dp(4), c.dp(4), c.dp(4), 0) }
        row.addView(AppIcon(c, Apps.JENDELA, showLabel = false, sizeDp = 30).apply { isClickable = false; importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO },
            LinearLayout.LayoutParams(c.dp(48), c.dp(44)))
        val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        col.addView(c.ptext(Social.NAME, 20f, W.ink(accent, t.bg), bold = true).apply { letterSpacing = 0.04f })
        col.addView(c.ptext("Kabar kecil dari kota Senja", 12.5f, t.textDim))
        row.addView(col, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        return row
    }

    private fun tabs(): View {
        val row = W.row(c)
        fun chip(label: String, key: String?) {
            val on = tab == key
            val v = c.ptext(label, 14f, if (on) W.ink(accent) else t.textDim, bold = on, gravity = Gravity.CENTER).apply {
                background = roundRect(if (on) W.soft(accent) else 0x00000000, c.dpf(16), if (on) 0 else (if (t.dark) 0x30FFFFFF else 0x22000000), c.dp(1))
                setPadding(c.dp(14), c.dp(7), c.dp(14), c.dp(7))
            }
            W.tappable(v) { tab = key; fill() }
            row.addView(v, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginEnd = c.dp(8) })
        }
        chip("Beranda", null)
        chip("Postinganku", "me")
        return row
    }

    // ------------------------------------------------------------------ cards

    private fun card(item: Social.Item): View = when (item) {
        is Social.Item.Theirs -> theirCard(item.post)
        is Social.Item.Mine -> myCard(item.post)
    }

    private fun stampText(day: Int, minutes: Int, place: String): String {
        val name = Content.places.firstOrNull { it.id == place }?.name ?: place
        val d = when (val ago = e.w.day - day) { 0 -> "Hari ini"; 1 -> "Kemarin"; else -> "$ago hari lalu" }
        return "$d · ${World.clockText(minutes)} · $name"
    }

    /** A post's top line. [me]: the player, whose name is shown as typed and drawn as an initial. */
    private fun head(name: String, color: Int, sub: String, me: Boolean, onTap: (() -> Unit)?): View {
        val row = W.row(c).apply { setPadding(0, 0, 0, c.dp(10)) }
        val face: View = if (!me) Avatar(c, name, color) else c.ptext("", 16f, 0xFFFFFFFF.toInt(), bold = true, gravity = Gravity.CENTER).apply {
            text = name.take(1).uppercase(); background = roundRect(W.darkenFor(color), c.dpf(19))
        }
        row.addView(face, LinearLayout.LayoutParams(c.dp(38), c.dp(38)))
        val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(10), 0, 0, 0) }
        col.addView(c.ptext("", 15f, t.text, bold = true).apply { text = if (me) name else Persona.text(name) })
        col.addView(c.ptext(sub, 12f, t.textDim).apply { maxLines = 1 })
        row.addView(col, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        if (onTap != null) W.tappable(row, onTap)
        return row
    }

    /** The picture of a post, with rounded corners. */
    private fun picture(place: String, day: Int, minutes: Int, cg: Int = -1, by: String? = null): View {
        val frame = FrameLayout(c).apply { background = roundRect(t.surface2, c.dpf(14)); clipToOutline = true }
        val slot = Slot.of(minutes)
        val pic: View = if (cg >= 0) CgView(c, cg, false).apply { ratio = 1.25f } else PlaceView(c).apply {
            this.place = place; this.slot = slot; ratio = 1.25f
            rain = Content.weatherOn(day).kind == "hujan"
            festival = day == World.LAST_DAY && place == "bukit" && slot == Slot.MALAM
        }
        pic.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        frame.contentDescription = "Foto " + (Content.places.firstOrNull { it.id == place }?.name ?: place)
        frame.addView(pic, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        // A post's photo opens large when tapped.
        if (by != null) {
            frame.contentDescription = frame.contentDescription.toString() + ". Ketuk untuk melihat"
            W.tappable(frame) {
                h.sfx(Sfx.TAP)
                val name = Content.places.firstOrNull { it.id == place }?.name ?: place
                if (cg >= 0) PhotoViewer.memory(h, cg, "Posting $by · Hari $day")
                else PhotoViewer.show(h, PlaceView(c).apply {
                    this.place = place; this.slot = slot; ratio = 0.72f
                    rain = Content.weatherOn(day).kind == "hujan"
                    festival = day == World.LAST_DAY && place == "bukit" && slot == Slot.MALAM
                }, name, "Posting $by · Hari $day · ${World.clockText(minutes)}")
            }
        }
        return frame
    }

    /** "Name text", the name in bold, fitted to the player. */
    private fun line(name: String, text: String, size: Float = 14f, color: Int = t.text, me: Boolean = false): TextView {
        val n = if (me) name else Persona.text(name)
        val sb = SpannableStringBuilder(n).append("  ").append(Persona.text(text))
        sb.setSpan(StyleSpan(Typeface.BOLD), 0, n.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        return c.ptext("", size, color).apply { this.text = sb; setLineSpacing(0f, 1.1f) }
    }

    private fun nameOf(id: String) = Content.contact(id)?.name ?: id

    private fun theirCard(p: Social.Post): View {
        val w = e.w
        val ct = Content.contact(p.author)
        val card = W.card(c, 18f)
        card.addView(head(ct?.name ?: p.author, ct?.color ?: accent, stampText(p.day, p.minutes, p.place), me = false) { openPerson(p.author) })
        card.addView(picture(p.place, p.day, p.minutes, p.cg, by = Persona.text(Content.contact(p.author)?.name ?: Content.people.firstOrNull { it.id == p.author }?.name ?: p.author)))
        // Like (once) and the comment count.
        val acts = W.row(c).apply { setPadding(0, c.dp(8), 0, c.dp(4)) }
        val liked = Social.liked(w, p.id)
        val like = c.ptext((if (liked) "♥ " else "♡ ") + Social.likes(w, p), 15f, if (liked) W.ink(heart) else t.text, bold = true).apply {
            setPadding(c.dp(6), c.dp(6), c.dp(14), c.dp(6))
            contentDescription = if (liked) "Disukai, ${Social.likes(w, p)} suka" else "Suka, ${Social.likes(w, p)} suka"
        }
        if (!liked) W.tappable(like) { if (Social.like(e, p.id)) { h.sfx(Sfx.POP); h.changed(); refresh() } }
        acts.addView(like)
        val chatter = Social.chatter(w, p)
        val mine = Social.myComment(w, p)
        val answer = Social.answer(w, p)
        val count = chatter.size + (if (mine != null) 1 else 0) + (if (answer != null) 1 else 0)
        if (count > 0) acts.addView(c.ptext("$count komentar", 13.5f, t.textDim))
        card.addView(acts)
        card.addView(line(ct?.name ?: p.author, p.caption))
        val comments = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(0, c.dp(4), 0, 0) }
        for ((who, text) in chatter) comments.addView(line(nameOf(who), text, 13.5f), W.lp().apply { topMargin = c.dp(4) })
        if (mine != null) comments.addView(line("Kamu", mine.text, 13.5f), W.lp().apply { topMargin = c.dp(4) })
        if (answer != null) comments.addView(line(ct?.name ?: p.author, answer, 13.5f), W.lp().apply { topMargin = c.dp(4) })
        if (comments.childCount > 0) card.addView(comments)
        if (Social.canComment(w, p)) card.addView(W.button(c, "Komentar", filled = false, color = accent) { commentSheet(p) }.apply {
            minHeight = c.dp(40); setPadding(c.dp(16), c.dp(8), c.dp(16), c.dp(8))
        }, W.lp(ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(10) })
        else if (Social.commentsClosed(w, p)) card.addView(c.ptext("Komentar ditutup", 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(8) })
        return card
    }

    private fun myCard(m: Social.MyPost): View {
        val w = e.w
        val card = W.card(c, 18f)
        card.addView(head(w.playerName, accent, stampText(m.day, m.minutes, m.place), me = true, onTap = null))
        card.addView(picture(m.place, m.shotDay, m.shotMinutes, by = "kamu"))
        val n = Social.likesNow(w, m)
        card.addView(c.ptext("♥ $n", 15f, if (n > 0) W.ink(heart) else t.textDim, bold = true).apply {
            setPadding(c.dp(6), c.dp(10), c.dp(6), c.dp(6)); contentDescription = "$n suka"
        })
        card.addView(line(w.playerName, m.caption, me = true))
        val got = Social.commentsNow(w, m)
        for (r in got) card.addView(line(nameOf(r.who), r.comment, 13.5f), W.lp().apply { topMargin = c.dp(4) })
        if (n == 0 && got.isEmpty()) card.addView(c.ptext("Belum ada yang melihat. Teman-temanmu akan mampir nanti.", 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(6) })
        return card
    }

    // ------------------------------------------------------------- commenting

    private fun commentSheet(p: Social.Post) {
        val box = ShopUi.sheet(c)
        val name = nameOf(p.author)
        box.addView(c.ptext("Komentar untuk $name", 18f, t.text, bold = true))
        val capped = Social.commentGain(e.w, p.author) >= Social.COMMENT_CAP
        box.addView(c.ptext("Satu komentar untuk setiap posting." + if (capped) " $name tetap senang membacanya, tapi komentar tidak lagi menambah kedekatan." else "",
            13f, t.textDim), W.lp().apply { topMargin = c.dp(2); bottomMargin = c.dp(10) })
        for ((i, o) in p.options.withIndex()) {
            box.addView(W.button(c, o.text, filled = false, color = accent) {
                h.overlay.pop()
                val fx = Social.comment(e, p.id, i) ?: return@button
                h.sfx(Sfx.POP)
                h.toast(Content.consequence(fx) ?: if (capped && o.fits) "$name senang membacanya." else "Komentar terkirim. $name akan membalas nanti.")
                h.changed()
                refresh()
            }, W.lp().apply { topMargin = c.dp(6) })
        }
        box.addView(c.ptext("Batal", 14f, t.textDim, gravity = Gravity.CENTER).apply {
            setPadding(0, c.dp(12), 0, c.dp(4)); W.tappable(this) { h.overlay.pop() }
        }, W.lp())
        h.overlay.push(box, fullHeight = false)
    }

    // ---------------------------------------------------------------- posting

    private fun startPost() {
        Social.cantPost(e.w)?.let { why ->
            if (Social.postable(e.w).isEmpty()) h.overlay.confirm(why, "Buka Kamera") { h.openApp("camera") } else h.toast(why)
            return
        }
        val photos = Social.postable(e.w).asReversed().take(9)
        val box = ShopUi.sheet(c)
        box.addView(c.ptext("Pilih foto", 18f, t.text, bold = true))
        box.addView(c.ptext("Dari Galeri. Setiap foto bisa diposting sekali.", 13f, t.textDim), W.lp().apply { topMargin = c.dp(2); bottomMargin = c.dp(10) })
        var row: LinearLayout? = null
        photos.forEachIndexed { i, ph ->
            if (i % 3 == 0) { row = W.row(c); box.addView(row, W.lp().apply { bottomMargin = c.dp(8) }) }
            val cell = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            val frame = FrameLayout(c).apply { background = roundRect(t.surface2, c.dpf(10)); clipToOutline = true }
            frame.addView(PlaceView(c).apply { place = ph.location; slot = Slot.of(ph.minutes); ratio = 0.8f })
            cell.addView(frame)
            val pname = Content.places.firstOrNull { it.id == ph.location }?.name ?: ph.location
            cell.addView(c.ptext("$pname · H${ph.day}", 11.5f, t.textDim, gravity = Gravity.CENTER).apply { maxLines = 1 })
            cell.contentDescription = "Foto $pname hari ${ph.day}"
            W.tappable(cell) { h.overlay.pop(); captionSheet(ph.id, ph.location, ph.minutes) }
            row!!.addView(cell, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(c.dp(3), 0, c.dp(3), 0) })
        }
        if (photos.size % 3 != 0) repeat(3 - photos.size % 3) { row?.addView(View(c), LinearLayout.LayoutParams(0, 1, 1f)) }
        h.overlay.push(box, fullHeight = false)
    }

    private fun captionSheet(photo: Int, place: String, minutes: Int) {
        val box = ShopUi.sheet(c)
        box.addView(c.ptext("Tulis keterangan", 18f, t.text, bold = true))
        box.addView(picture(place, e.w.photos.firstOrNull { it.id == photo }?.day ?: e.w.day, minutes), W.lp().apply { topMargin = c.dp(10); bottomMargin = c.dp(6) })
        for (cap in Social.captions(place, minutes)) {
            box.addView(W.button(c, cap, filled = false, color = accent) {
                h.overlay.pop()
                if (Social.postPhoto(e, photo, cap) == null) { h.sfx(Sfx.ERROR); return@button }
                h.sfx(Sfx.SUCCESS)
                h.toast("Diunggah ke Jendela. Teman-temanmu akan melihatnya nanti.")
                h.changed()
                tab = "me"
                refresh()
            }, W.lp().apply { topMargin = c.dp(6) })
        }
        box.addView(c.ptext("Batal", 14f, t.textDim, gravity = Gravity.CENTER).apply {
            setPadding(0, c.dp(12), 0, c.dp(4)); W.tappable(this) { h.overlay.pop() }
        }, W.lp())
        h.overlay.push(box, fullHeight = false)
    }

    // ------------------------------------------------------------ other pages

    /** One person's posts. */
    private fun openPerson(who: String) {
        val ct = Content.contact(who) ?: return
        val page = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(12), c.dp(14), c.dp(12), c.dp(30)) }
        val fillPage = {
            page.removeAllViews()
            val top = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL }
            top.addView(Avatar(c, ct.name, ct.color), LinearLayout.LayoutParams(c.dp(72), c.dp(72)))
            top.addView(c.ptext(ct.name, 19f, t.text, bold = true, gravity = Gravity.CENTER), W.lp().apply { topMargin = c.dp(8) })
            val posts = Social.feed(e.w, who)
            top.addView(c.ptext("${posts.size} posting · ${ct.status}", 13f, t.textDim, gravity = Gravity.CENTER))
            page.addView(top, W.lp().apply { bottomMargin = c.dp(6) })
            for (it in posts) page.addView(card(it), W.lp().apply { topMargin = c.dp(8) })
        }
        fillPage()
        refills += fillPage
        h.nav.openPage(h.nav.page(ct.name, accent, W.scroll(c, page))) { refills.remove(fillPage); fill() }
    }

    /** A post opened from a notice. */
    private fun openRef(r: String) {
        val item = if (r.startsWith("me:")) e.w.myPosts.firstOrNull { it.id == r.removePrefix("me:").toIntOrNull() }?.let { Social.Item.Mine(it) }
            else Social.post(r)?.takeIf { Social.shown(e.w, it) }?.let { Social.Item.Theirs(it) }
        item ?: return
        val page = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(12), c.dp(14), c.dp(12), c.dp(30)) }
        val fillPage = {
            page.removeAllViews()
            val fresh = when (item) {
                is Social.Item.Theirs -> item
                is Social.Item.Mine -> e.w.myPosts.firstOrNull { it.id == item.post.id }?.let { Social.Item.Mine(it) } ?: item
            }
            page.addView(card(fresh))
        }
        fillPage()
        refills += fillPage
        h.nav.openPage(h.nav.page("Posting", accent, W.scroll(c, page))) { refills.remove(fillPage); fill() }
    }
}
