package com.rudi.game.phone

import android.graphics.Canvas
import android.graphics.Paint
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.LinearLayout
import com.rudi.game.audio.Audio
import com.rudi.game.data.GameSettings
import com.rudi.game.data.SaveStore
import com.rudi.game.screens.CreditsPanel
import com.rudi.game.screens.SaveLoadPanel
import com.rudi.game.screens.SettingsPanel
import com.rudi.game.story.Content
import com.rudi.game.story.Memo
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.roundRect
import kotlin.math.sin

/** Memo: write, edit and delete notes. Notes are part of the save. */
class MemoApp(private val h: PhoneHost) {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine
    private val list = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(14), c.dp(14), c.dp(14), c.dp(30)) }

    fun build(): View {
        refresh()
        val add = c.ptext("+ Baru", 15f, PhoneNav.barTextColor(), bold = true).apply { setPadding(c.dp(10), c.dp(6), c.dp(6), c.dp(6)) }
        W.tappable(add) { edit(null) }
        return h.nav.page(Apps.MEMO.name, Apps.MEMO.color, W.scroll(c, list), actions = add)
    }

    private fun refresh() {
        list.removeAllViews()
        if (e.w.memos.isEmpty()) list.addView(W.empty(c, "Belum ada catatan. Ketuk \"+ Baru\" untuk menulis."))
        for (m in e.w.memos) {
            val card = W.card(c)
            card.addView(c.ptext(m.title.ifBlank { "Tanpa judul" }, 16f, W.ink(Apps.MEMO.color), bold = true))
            card.addView(c.ptext(m.text, 14.5f, t.text).apply { maxLines = 4; setLineSpacing(0f, 1.2f) }, W.lp().apply { topMargin = c.dp(6) })
            card.addView(c.ptext(com.rudi.game.story.Tanggal.text(m.day), 11f, t.textDim), W.lp().apply { topMargin = c.dp(6) })
            W.tappable(card) { edit(m) }
            list.addView(card, W.lp().apply { bottomMargin = c.dp(10) })
        }
    }

    private fun edit(m: Memo?) {
        val body = W.col(c)
        fun field(hint: String, value: String, big: Boolean) = EditText(c).apply {
            // Story-written memos hold the lead's name and {nama}: show them as the player reads them elsewhere.
            this.hint = hint; setText(com.rudi.game.story.Persona.text(value))
            setTextColor(t.text); setHintTextColor(t.textDim); typeface = if (big) t.titleFont else t.font
            textSize = (if (big) 20f else 16f) * Themes.cur.textScale
            background = roundRect(t.surface, c.dpf(14)); setPadding(c.dp(16), c.dp(12), c.dp(16), c.dp(12))
            if (!big) { minLines = 8; gravity = Gravity.TOP; imeOptions = EditorInfo.IME_FLAG_NO_ENTER_ACTION }
        }
        val title = field("Judul", m?.title ?: "", true)
        val text = field("Tulis catatan...", m?.text ?: "", false)
        body.addView(title, W.lp())
        body.addView(text, W.lp().apply { topMargin = c.dp(10) })
        body.addView(W.button(c, "Simpan", color = Apps.MEMO.color) {
            if (title.text.isBlank() && text.text.isBlank()) { h.toast("Catatan masih kosong"); return@button }
            if (m == null) e.addMemo(title.text.toString(), text.text.toString())
            else { m.title = title.text.toString(); m.text = text.text.toString(); m.day = e.w.day }
            h.changed(); h.toast("Catatan disimpan"); h.nav.back()
        }, W.lp().apply { topMargin = c.dp(16) })
        if (m != null) body.addView(W.button(c, "Hapus", filled = false, color = 0xFFE5484D.toInt()) {
            h.overlay.confirm("Hapus catatan \"${m.title}\"?", "Hapus") { e.deleteMemo(m.id); h.changed(); h.nav.back() }
        }, W.lp().apply { topMargin = c.dp(10) })
        h.nav.openPage(h.nav.page(if (m == null) "Catatan baru" else "Ubah catatan", Apps.MEMO.color, W.scroll(c, body))) { refresh() }
    }
}

/** Jelajah: an in-game web browser with an address bar, links, history and a small shop. */
class WebApp(private val h: PhoneHost) {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine
    private val history = ArrayList<String>()
    private val content = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(18), c.dp(16), c.dp(18), c.dp(30)) }
    private lateinit var address: EditText

    fun build(): View {
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        val bar = W.row(c).apply { setPadding(c.dp(12), c.dp(10), c.dp(12), c.dp(6)) }
        address = EditText(c).apply {
            isSingleLine = true; textSize = 14f * com.rudi.game.phone.Themes.cur.textScale; setTextColor(t.text)
            imeOptions = EditorInfo.IME_ACTION_GO
            background = roundRect(t.surface, c.dpf(20)); setPadding(c.dp(14), c.dp(9), c.dp(14), c.dp(9))
            setOnEditorActionListener { _, _, _ -> load(text.toString()); true }
        }
        bar.addView(address, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        body.addView(bar)
        body.addView(W.scroll(c, content), W.lp(h = 0).apply { weight = 1f })
        load("beranda.sj")
        return h.nav.page(Apps.WEB.name, Apps.WEB.color, body)
    }

    private fun load(url: String) {
        val clean = url.trim().lowercase().removePrefix("https://").removePrefix("http://").removeSuffix("/")
        history += clean
        address.setText(clean)
        content.removeAllViews()
        val page = e.page(clean)
        if (page == null) {
            content.addView(c.ptext("Halaman tidak ditemukan", 20f, t.text, bold = true))
            content.addView(c.ptext("Alamat \"$clean\" tidak ada. Coba beranda.sj", 14f, t.textDim), W.lp().apply { topMargin = c.dp(8) })
            content.addView(link("Ke beranda", "beranda.sj"))
            return
        }
        content.addView(c.ptext(page.title, 24f, t.text, bold = true), W.lp().apply { bottomMargin = c.dp(12) })
        when (clean) {
            "beranda.sj" -> { home(); return }
            "berita.sj" -> { headlines(); return }
            "forum.sj" -> { forum(); return }
            "kenanga.sj" -> { kenanga(); return }
            "kerja.sj" -> { jobs(); return }
        }
        for (para in page.body.split("\n\n")) {
            val buy = Regex("\\[\\[beli:([^:]+):(\\d+):([^\\]]+)]]").find(para)
            if (buy != null) {
                val (id, price, label) = buy.destructured
                val owned = e.w.has("beli_$id")
                val btn = W.button(c, if (owned) "Sudah dibeli" else "Beli $label · ${SaveStore.money(price.toLong())}", color = Apps.WEB.color) {
                    h.overlay.confirm("Beli $label seharga ${SaveStore.money(price.toLong())} dengan Pay?", "Beli") {
                        if (e.buy(id, price.toLong(), label)) { h.sfx(Sfx.COIN); h.changed(); h.toast("Pembelian berhasil"); history.removeAt(history.lastIndex); load(clean) }
                        else { h.sfx(Sfx.ERROR); h.toast("Saldo Pay tidak cukup") }
                    }
                }
                W.disable(btn, owned)
                content.addView(btn, W.lp().apply { bottomMargin = c.dp(12) })
                continue
            }
            val sb = SpannableStringBuilder()
            var last = 0
            for (m in Regex("\\[([^\\]]+)]\\(([^)]+)\\)").findAll(para)) {
                sb.append(para.substring(last, m.range.first))
                val start = sb.length
                sb.append(m.groupValues[1])
                val target = m.groupValues[2]
                sb.setSpan(object : ClickableSpan() { override fun onClick(widget: View) { h.sfx(Sfx.TAP); load(target) } }, start, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                last = m.range.last + 1
            }
            sb.append(para.substring(last))
            content.addView(c.ptext("", 16f, t.text).apply {
                text = sb; movementMethod = LinkMovementMethod.getInstance(); setLinkTextColor(W.ink(Apps.WEB.color, t.bg)); setLineSpacing(0f, 1.35f)
            }, W.lp().apply { bottomMargin = c.dp(12) })
        }
    }

    /** Back inside Jelajah (the bar's arrow and Android's Back): the page before, while there is one. */
    fun goBack(): Boolean {
        if (history.size <= 1) return false
        history.removeAt(history.lastIndex); load(history.removeAt(history.lastIndex)); return true
    }

    private fun buyButton(id: String, price: Long, label: String, item: String? = null) {
        val owned = e.w.has("beli_$id")
        val btn = W.button(c, if (owned) "Sudah dibeli" else "Beli $label · ${SaveStore.money(price)}", color = Apps.WEB.color) {
            h.overlay.confirm("Beli $label seharga ${SaveStore.money(price)} dengan Pay?", "Beli") {
                if (e.buy(id, price, label)) {
                    item?.let { e.apply(listOf(com.rudi.game.story.Effect.Item(it, 1))) }
                    h.sfx(Sfx.COIN); h.changed(); h.toast(if (item != null) "Pembelian berhasil, ada di Tas" else "Pembelian berhasil")
                    history.removeAt(history.lastIndex); load("kenanga.sj")
                } else { h.sfx(Sfx.ERROR); h.toast("Saldo Pay tidak cukup") }
            }
        }
        W.disable(btn, owned)
        content.addView(btn, W.lp().apply { bottomMargin = c.dp(12) })
    }

    /** Toko Buku Kenanga: the carved bookmark, and what the season brings (Lebaran cards, a new year's diary). */
    private fun kenanga() {
        val day = e.w.day
        content.addView(c.ptext("Pembatas buku kayu ukir tangan. Rp 35.000.", 16f, t.text), W.lp().apply { bottomMargin = c.dp(8) })
        buyButton("pembatas", 35_000, "Pembatas buku kayu")
        com.rudi.game.story.Tanggal.ramadans.firstOrNull { day in (it.lebaran - 20)..(it.lebaran + 2) }?.let { r ->
            content.addView(c.ptext("Musim Lebaran: kartu bergambar ketupat dan lentera. Rp 12.000.", 16f, t.text), W.lp().apply { bottomMargin = c.dp(8) })
            buyButton("kartu_lebaran_${r.start}", 12_000, "Kartu Lebaran", "kartu_lebaran")
        }
        val date = com.rudi.game.story.Tanggal.datesOf(day).first()
        if (date.second == 12 || (date.second == 1 && date.first <= 10)) {
            val year = if (date.second == 12) date.third + 1 else date.third
            content.addView(c.ptext("Agenda tahun baru bersampul kain. Rp 28.000.", 16f, t.text), W.lp().apply { bottomMargin = c.dp(8) })
            buyButton("agenda_$year", 28_000, "Agenda tahun baru", "agenda")
        }
        content.addView(link("Kembali ke beranda", "beranda.sj"))
    }

    /** Lowongan Kerja: the openings the Kerja app takes applications for, so the site and the app agree. */
    private fun jobs() {
        val open = com.rudi.game.story.Lowongan.visible(e.w)
        content.addView(c.ptext("Lowongan yang sedang dibuka di Kota Senja. Lamaran dikirim lewat aplikasi Kerja.", 14f, t.textDim), W.lp().apply { bottomMargin = c.dp(10) })
        if (open.isEmpty()) content.addView(W.empty(c, "Belum ada lowongan baru minggu ini."))
        for (o in open) {
            val card = W.card(c)
            card.addView(c.ptext(o.employer, 16f, t.text, bold = true))
            card.addView(c.ptext(o.test, 13f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
            content.addView(card, W.lp().apply { bottomMargin = c.dp(10) })
        }
        content.addView(W.button(c, "Buka aplikasi Kerja", filled = false, color = Apps.WORK.color) { h.openApp("work") })
        content.addView(link("Kembali ke beranda", "beranda.sj"))
    }

    /** Beranda: a card for each site you can open, with a line on what it is. */
    private fun home() {
        content.addView(c.ptext("Situs yang sering dibuka warga Kota Senja.", 14f, t.textDim), W.lp().apply { bottomMargin = c.dp(10) })
        val sites = listOf(
            Triple("berita.sj", "Berita Kota", "Kabar terbaru dari Kota Senja"),
            Triple("forum.sj", "Forum Warga", "Obrolan dan info dari tetangga"),
            Triple("kenanga.sj", "Toko Buku Kenanga", "Buku dan pernak-pernik kayu"),
            Triple("kereta.sj", "Kereta Stasiun Senja", "Jadwal kereta dan loket tiket"),
            Triple("lowongan.sj", "Info Pertukaran Mahasiswa", "Program pertukaran dan beasiswa kampus"),
            Triple("kerja.sj", "Lowongan Kerja Kota Senja", "Kerja paruh waktu dan lowongan untuk lulusan"),
        ).filter { e.page(it.first) != null }
        for ((url, title, desc) in sites) {
            val card = W.card(c)
            card.addView(c.ptext(title, 16f, t.text, bold = true))
            card.addView(c.ptext(desc, 13f, t.textDim))
            card.addView(c.ptext(url, 12f, W.ink(Apps.WEB.color)), W.lp().apply { topMargin = c.dp(2) })
            W.tappable(card) { h.sfx(Sfx.TAP); load(url) }
            content.addView(card, W.lp().apply { bottomMargin = c.dp(10) })
        }
    }

    /** Berita Kota: the two newest headlines, and the way to the Berita app for the rest. */
    private fun headlines() {
        val feed = e.newsFeed().take(2)
        if (feed.isEmpty()) content.addView(W.empty(c, "Belum ada berita hari ini."))
        for (n in feed) {
            val card = W.card(c)
            card.addView(c.ptext(n.category.uppercase(), 11f, W.ink(Apps.NEWS.color), bold = true).apply { letterSpacing = 0.1f })
            card.addView(c.ptext(n.title, 16f, t.text, bold = true), W.lp().apply { topMargin = c.dp(2) })
            card.addView(c.ptext(n.body, 13.5f, t.textDim).apply { maxLines = 2; ellipsize = android.text.TextUtils.TruncateAt.END }, W.lp().apply { topMargin = c.dp(2) })
            W.tappable(card) { h.openApp("news", n.id) }
            content.addView(card, W.lp().apply { bottomMargin = c.dp(10) })
        }
        content.addView(W.button(c, "Semua berita di aplikasi Berita", filled = false, color = Apps.NEWS.color) { h.openApp("news") })
        content.addView(link("Kembali ke beranda", "beranda.sj"))
    }

    /** Forum Warga: threads from townspeople, newest first, only those up to today. */
    private fun forum() {
        for (f in Content.forum.filter { it.day <= e.w.day }.asReversed()) {
            val card = W.card(c)
            val top = W.row(c)
            top.addView(c.ptext(f.author, 14f, t.text, bold = true), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            top.addView(c.ptext(if (f.day == e.w.day) "Hari ini" else com.rudi.game.story.Tanggal.text(f.day), 12f, t.textDim))
            card.addView(top)
            card.addView(c.ptext(f.text, 14.5f, t.text).apply { setLineSpacing(0f, 1.25f) }, W.lp().apply { topMargin = c.dp(4) })
            for ((who, what) in f.replies) {
                card.addView(c.ptext("$who: $what", 13f, t.textDim).apply { setPadding(c.dp(12), 0, 0, 0) }, W.lp().apply { topMargin = c.dp(6) })
            }
            content.addView(card, W.lp().apply { bottomMargin = c.dp(10) })
        }
        content.addView(link("Kembali ke beranda", "beranda.sj"))
    }

    private fun link(label: String, url: String): View = c.ptext(label, 16f, Apps.WEB.color, bold = true).apply {
        setPadding(0, c.dp(12), 0, 0); W.tappable(this) { load(url) }
    }
}

/** Musik: play the game's songs. New songs unlock through the story. */
class MusicApp(private val h: PhoneHost) {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine

    fun build(): View {
        val body = W.col(c)
        val now = Content.tracks.firstOrNull { it.id == Audio.current?.substringBefore('+') }
        val hero = W.card(c, 24f).apply { gravity = Gravity.CENTER_HORIZONTAL }
        hero.addView(Equalizer(c), LinearLayout.LayoutParams(c.dp(160), c.dp(80)))
        hero.addView(c.ptext(now?.title ?: "Tidak ada lagu", 22f, t.text, bold = true, gravity = Gravity.CENTER), W.lp().apply { topMargin = c.dp(10) })
        hero.addView(c.ptext(now?.mood ?: "Pilih lagu di bawah", 14f, t.textDim, gravity = Gravity.CENTER))
        val controls = W.row(c).apply { gravity = Gravity.CENTER; setPadding(0, c.dp(14), 0, 0) }
        val play = W.button(c, if (Audio.playing) "Jeda" else "Putar", color = Apps.MUSIC.color) {
            if (Audio.playing) Audio.userPause() else if (Audio.current != null) Audio.userPlay() else Content.tracks.first().id.let { Audio.chosen = it; Audio.userPlay(); Audio.play(it) }
            refresh()
        }
        controls.addView(play)
        controls.addView(W.button(c, "Berikutnya", filled = false, color = Apps.MUSIC.color) {
            val open = Content.tracks.filter { e.trackUnlocked(it) }
            val i = open.indexOfFirst { it.id == Audio.current?.substringBefore('+') }
            open[(i + 1) % open.size].id.let { Audio.chosen = it; Audio.userPlay(); Audio.play(it) }; refresh()
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = c.dp(10) })
        hero.addView(controls)
        body.addView(hero)
        body.addView(c.ptext("Volume musik: ${GameSettings(c).musicVolume}% (ubah di Pengaturan)", 12f, t.textDim, gravity = Gravity.CENTER), W.lp().apply { topMargin = c.dp(8) })
        body.addView(W.header(c, "Daftar lagu"))
        // Back to the phone's own music, which follows the time of day.
        val auto = W.row(c).apply { setPadding(c.dp(12), c.dp(12), c.dp(12), c.dp(12)) }
        auto.addView(c.ptext(if (Audio.chosen == null) "♪" else "◷", 18f, W.ink(Apps.MUSIC.color, t.bg), gravity = Gravity.CENTER), LinearLayout.LayoutParams(c.dp(36), ViewGroup.LayoutParams.WRAP_CONTENT))
        val autoText = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        autoText.addView(c.ptext("Ikut waktu", 16f, t.text, bold = Audio.chosen == null))
        autoText.addView(c.ptext("Lagu berganti sendiri: pagi, siang, senja, malam", 12f, t.textDim))
        auto.addView(autoText, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        W.tappable(auto) {
            Audio.chosen = null
            Audio.play(Content.homeTrack(e.w.slot, e.w.has("hujan")))
            h.toast("Musik ikut waktu"); auto.postDelayed({ refresh() }, 300)
        }
        body.addView(auto)
        for (tr in Content.tracks) {
            val open = e.trackUnlocked(tr)
            val row = W.row(c).apply { setPadding(c.dp(12), c.dp(12), c.dp(12), c.dp(12)) }
            val playingThis = tr.id == Audio.current?.substringBefore('+')
            row.addView(c.ptext(if (playingThis && Audio.playing) "♪" else if (open) "▶" else "🔒", 18f, if (open) W.ink(Apps.MUSIC.color, t.bg) else t.textDim, gravity = Gravity.CENTER), LinearLayout.LayoutParams(c.dp(36), ViewGroup.LayoutParams.WRAP_CONTENT))
            val mid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            mid.addView(c.ptext(tr.title, 16f, if (open) t.text else t.textDim, bold = playingThis))
            mid.addView(c.ptext(if (open) "${tr.mood} · ${tr.bpm} bpm" else hint(tr.unlock), 12f, t.textDim))
            row.addView(mid, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            if (open) W.tappable(row) { Audio.chosen = tr.id; Audio.userPlay(); Audio.play(tr.id); h.toast("Memutar ${tr.title}"); row.postDelayed({ refresh() }, 300) }
            body.addView(row)
        }
        return h.nav.page(Apps.MUSIC.name, Apps.MUSIC.color, W.scroll(c, body))
    }

    private fun refresh() { h.nav.back(); h.openApp("music") }

    /** A light hint at where a locked song is heard first, without telling the scene. */
    private fun hint(flag: String?): String = when (flag) {
        "kafe_dita" -> "Terdengar di kafe saat hujan"
        "bukit_1" -> "Terdengar di Bukit Senja"
        "futsal_main" -> "Terdengar saat main futsal sore"
        "laporan" -> "Terbuka setelah laporan mingguan selesai"
        "stasiun_4" -> "Terdengar di peron stasiun"
        else -> "Terbuka lewat cerita"
    }

    private class Equalizer(context: android.content.Context) : View(context) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Apps.MUSIC.color }
        override fun onDraw(cv: Canvas) {
            val tt = android.os.SystemClock.uptimeMillis() / 1000f
            val n = 9; val bw = width / (n * 1.6f)
            for (i in 0 until n) {
                val level = if (Audio.playing) 0.25f + 0.75f * (0.5f + 0.5f * sin(tt * (3 + i * 0.7f) + i)) else 0.15f
                val bh = height * level
                cv.drawRoundRect(i * bw * 1.6f, height - bh, i * bw * 1.6f + bw, height.toFloat(), bw / 2, bw / 2, p)
            }
            postInvalidateOnAnimation()
        }
    }
}

/** The phone's Pengaturan: themes and sizes, game settings, save and load, credits, back to the title. */
class SettingsApp(private val h: PhoneHost, private val onLook: () -> Unit, private val onQuit: () -> Unit) {
    private val c = h.ctx
    private val t get() = Themes.cur.t

    /**
     * A theme before it is put on: a small home screen in it (wallpaper, four icons in its shape, a chat
     * bubble, the clock), "Pakai tema ini" and "Batal". The memory wallpaper and a chosen icon shape stay,
     * unless the player unticks the wallpaper.
     */
    /** For the debug pictures: the preview of theme [id] by itself. */
    fun previewThemeById(id: Int) { Themes.all.firstOrNull { it.id == id }?.let { previewTheme(it, GameSettings(c)) } }

    private fun previewTheme(th: PhoneTheme, s: GameSettings) {
        val look = Themes.Active(th, Themes.cur.iconDp, Themes.cur.textScale,
            if (s.iconShape in IconShape.values().indices) IconShape.values()[s.iconShape] else th.shape)
        val body = W.col(c)
        val screen = android.widget.FrameLayout(c).apply { clipToOutline = true; background = roundRect(0xFF000000.toInt(), c.dpf(18)) }
        val keepCg = s.wallCg >= 0 && com.rudi.game.data.SaveStore(c).isUnlocked(s.wallCg)
        screen.addView(if (keepCg) com.rudi.game.ui.CgView(c, s.wallCg, false).apply { fill = true }
            else Wallpapers.create(c, th.wallpaper).also { (it as? WallpaperView)?.motion = false; (it as? com.rudi.game.ui.SkyView)?.motion = false })
        val front = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL; setPadding(c.dp(10), c.dp(14), c.dp(10), c.dp(10)) }
        front.addView(android.widget.TextView(c).apply {
            text = h.engine.w.clock; textSize = 30f * com.rudi.game.phone.Themes.cur.textScale; typeface = th.font; setTextColor(th.homeText); gravity = Gravity.CENTER
            if (android.graphics.Color.alpha(th.homeShadow) > 0) setShadowLayer(c.dpf(3), 0f, c.dpf(1), th.homeShadow)
        })
        val icons = LinearLayout(c).apply { gravity = Gravity.CENTER }
        for (a in Apps.all.take(4)) icons.addView(AppIcon(c, a, showLabel = true, sizeDp = 40, look = look), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        front.addView(icons, W.lp().apply { topMargin = c.dp(10) })
        val bubble = android.widget.TextView(c).apply {
            text = "Nanti sore ke Bukit Senja?"; textSize = 13f * com.rudi.game.phone.Themes.cur.textScale; typeface = th.font; setTextColor(th.bubbleThemText)
            background = roundRect(th.bubbleThem, c.dpf(14)); setPadding(c.dp(12), c.dp(8), c.dp(12), c.dp(8))
        }
        val mine = android.widget.TextView(c).apply {
            text = "Ayo!"; textSize = 13f * com.rudi.game.phone.Themes.cur.textScale; typeface = th.font; setTextColor(th.bubbleMeText)
            background = roundRect(th.bubbleMe, c.dpf(14)); setPadding(c.dp(12), c.dp(8), c.dp(12), c.dp(8))
        }
        front.addView(bubble, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(14); gravity = Gravity.START })
        front.addView(mine, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(6); gravity = Gravity.END })
        screen.addView(front)
        screen.contentDescription = "Pratinjau tema ${th.name}: layar utama, ikon dan gelembung chat"
        body.addView(screen, W.lp(h = c.dp(260)))
        body.addView(c.ptext(th.desc, 13f, t.textDim), W.lp().apply { topMargin = c.dp(8) })
        var keep = keepCg
        if (keepCg) body.addView(android.widget.CheckBox(c).apply {
            text = "Tetap pakai wallpaper kenangan"; isChecked = true; setTextColor(t.text); textSize = 14f * com.rudi.game.phone.Themes.cur.textScale
            setOnCheckedChangeListener { _, on -> keep = on }
        }, W.lp().apply { topMargin = c.dp(6) })
        body.addView(W.button(c, "Pakai tema ini", color = t.accent) {
            val beforeTheme = s.theme; val beforeCg = s.wallCg
            s.theme = th.id
            if (!keep) s.wallCg = -1
            h.overlay.pop()
            onLook()
            h.toast("Tema ${th.name} dipakai")
            if (beforeCg >= 0 && !keep) h.overlay.confirm("Tema diganti. Wallpaper kenangan dilepas.", "Urungkan", "Oke", safeNo = true) {
                s.theme = beforeTheme; s.wallCg = beforeCg; onLook()
            }
        }, W.lp().apply { topMargin = c.dp(10) })
        body.addView(W.button(c, "Batal", filled = false, color = t.accent) { h.overlay.pop() }, W.lp().apply { topMargin = c.dp(6) })
        h.overlay.push(h.overlay.panel("Tema ${th.name}", body), fullHeight = true)
    }

    fun build(): View {
        val s = GameSettings(c)
        val body = W.col(c)
        // Whose phone this is: your portrait and name, as on Tokohmu.
        val me = W.card(c)
        val meRow = W.row(c)
        meRow.addView(PlayerAvatar(c), LinearLayout.LayoutParams(c.dp(56), c.dp(56)))
        val meText = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(14), 0, 0, 0) }
        meText.addView(c.ptext(h.engine.w.playerName, 18f, t.text, bold = true))
        meText.addView(c.ptext("HP-mu · ${com.rudi.game.story.Tanggal.now(h.engine.w)}", 13f, t.textDim))
        meText.addView(c.ptext("Lama bermain: ${com.rudi.game.data.SaveStore.playTime(h.engine.w.playMs)}", 13f, t.textDim))
        meRow.addView(meText, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        me.addView(meRow)
        body.addView(me, W.lp().apply { bottomMargin = c.dp(6) })
        body.addView(W.header(c, "Tema HP"))
        val themes = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL }
        for (th in Themes.all) {
            val card = LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
                val on = th.id == Themes.cur.t.id
                background = roundRect(t.surface, c.dpf(16), if (on) t.accent else 0x00000000, c.dp(2.5f))
                setPadding(c.dp(6), c.dp(6), c.dp(6), c.dp(10))
                // Not by colour alone: a tick, and TalkBack hears which theme is on.
                isSelected = on
                contentDescription = "Tema ${th.name}" + if (on) ", sedang dipakai" else ", ketuk untuk melihat pratinjau"
            }
            val preview = android.widget.FrameLayout(c).apply { clipToOutline = true; background = roundRect(0xFF000000.toInt(), c.dpf(12)) }
            preview.addView(Wallpapers.create(c, th.wallpaper).also { (it as? WallpaperView)?.motion = false; (it as? com.rudi.game.ui.SkyView)?.motion = false })
            card.addView(preview, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, c.dp(110)))
            card.addView(c.ptext((if (th.id == Themes.cur.t.id) "✓ " else "") + th.name, 13f, t.text, bold = true, gravity = Gravity.CENTER).apply { importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO }, W.lp().apply { topMargin = c.dp(6) })
            // The theme on now: nothing to change. Another: a preview first, with the memory wallpaper and icon shape kept.
            W.tappable(card) { if (th.id == Themes.cur.t.id) h.toast("Tema ${th.name} sedang dipakai") else previewTheme(th, s) }
            themes.addView(card, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(c.dp(3), 0, c.dp(3), 0) })
        }
        body.addView(themes)
        body.addView(c.ptext(Themes.cur.t.desc, 13f, t.textDim), W.lp().apply { topMargin = c.dp(8) })

        fun chooser(title: String, options: List<String>, selected: Int, set: (Int) -> Unit) {
            val onBg = com.rudi.game.ui.Contrast.ensure(t.accent, t.onAccent, 4.5)   // white on it reads at 4.5:1 or more
            body.addView(W.header(c, title))
            val row = W.row(c)
            options.forEachIndexed { i, o ->
                val on = i == selected
                // Five choices share one row: a smaller label keeps each on one line at Besar.
                val many = options.size > 4
                val chip = c.ptext(o, if (many) maxOf(11f, 12f / Themes.cur.textScale) else 13.5f, if (on) t.onAccent else t.text, bold = true, gravity = Gravity.CENTER).apply {
                    maxLines = 1
                    background = roundRect(if (on) onBg else t.surface, c.dpf(18))
                    if (many) setPadding(c.dp(3), c.dp(11), c.dp(3), c.dp(11)) else setPadding(c.dp(8), c.dp(10), c.dp(8), c.dp(10))
                }
                W.tappable(chip) { set(i); onLook() }
                row.addView(chip, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(c.dp(3), 0, c.dp(3), 0) })
            }
            body.addView(row)
        }
        chooser("Ukuran ikon", Themes.SIZE_NAMES, s.iconSize) { s.iconSize = it }
        chooser("Ukuran teks", Themes.SIZE_NAMES, s.textScale) { s.textScale = it }
        chooser("Bentuk ikon", listOf("Tema") + IconShape.values().map { it.label }, s.iconShape + 1) { s.iconShape = it - 1 }
        chooser("Jam layar utama", listOf("Analog", "Digital"), if (s.clockDigital) 1 else 0) { s.clockDigital = it == 1 }

        body.addView(W.header(c, "Pencapaian"))
        val store = SaveStore(c)
        val ach = W.card(c)
        ach.addView(c.ptext("Kenangan terbuka: ${store.unlockedCount()} / ${SaveStore.GALLERY_SIZE}", 15f, t.text))
        ach.addView(c.ptext("Akhir cerita ditemukan: ${Content.endings.count { store.endingSeen(it.id) }} / ${Content.endings.size}", 15f, t.text), W.lp().apply { topMargin = c.dp(4) })
        // After a first ending, the ones not found yet show their hint instead of a bare "???".
        val any = store.anyEndingSeen()
        for (en in Content.endings) {
            val seen = store.endingSeen(en.id)
            val label = if (seen) en.title else if (any && en.hint.isNotEmpty()) "??? · ${en.hint}" else "???"
            ach.addView(c.ptext((if (seen) "✓ " else "• ") + label, 13.5f, if (seen) W.ink(t.accent) else t.textDim), W.lp().apply { topMargin = c.dp(2) })
        }
        val paths = com.rudi.game.story.StoryEnd.paths
        ach.addView(c.ptext("Akhir empat tahun: ${paths.count { store.endingSeen(it.id) }} / ${paths.size}", 15f, t.text), W.lp().apply { topMargin = c.dp(8) })
        for (p in paths) {
            val seen = store.endingSeen(p.id)
            ach.addView(c.ptext((if (seen) "✓ " else "• ") + (if (seen) p.title else "??? · ${p.hint}"), 13.5f, if (seen) W.ink(t.accent) else t.textDim), W.lp().apply { topMargin = c.dp(2) })
        }
        val w = h.engine.w
        ach.addView(c.ptext("Permainan ini: ${com.rudi.game.story.Tanggal.now(w)}, ${w.galleryPhotos.size} foto, ${w.paydays()} kali gajian, ${w.calls.size} panggilan", 13f, t.textDim), W.lp().apply { topMargin = c.dp(8) })
        body.addView(ach)
        // The four-year card, once shown, can be read again here.
        if (w.has(com.rudi.game.story.StoryEnd.SHOWN)) body.addView(W.button(c, "Baca lagi kartu empat tahun", filled = false, color = t.accent) {
            h.overlay.confirm(com.rudi.game.story.StoryEnd.text(w), "Tutup", "") {}
        }, W.lp().apply { topMargin = c.dp(8) })

        body.addView(W.header(c, "Permainan"))
        fun item(title: String, sub: String, action: () -> Unit) {
            val row = W.card(c)
            row.addView(c.ptext(title, 16f, t.text, bold = true))
            row.addView(c.ptext(sub, 13f, t.textDim))
            W.tappable(row) { action() }
            body.addView(row, W.lp().apply { bottomMargin = c.dp(8) })
        }
        item("Pengaturan game", "Ukuran dan huruf teks, kecepatan teks, obrolan, mini game santai, suara, pengingat acara") {
            SettingsPanel.open(h.overlay, c, onTextLook = { onLook() }) { _ -> onLook() }
        }
        item("Simpan permainan", "Simpan progres ke salah satu dari 5 slot") { SaveLoadPanel.open(h.overlay, c, saving = true) }
        item("Muat permainan", "Lanjutkan dari slot, simpan otomatis atau awal hari") {
            SaveLoadPanel.open(h.overlay, c, saving = false) { slot -> (h as? com.rudi.game.PhoneActivity)?.loadSlot(slot) }
        }
        item("Peta Pilihan", if (store.anyEndingSeen()) "Keputusan dua minggu pertama, dan ulangi dari awal hari atau awal bab" else "Lihat keputusan minggu ini. Mengulang hari terbuka setelah satu akhir cerita") {
            (h as? com.rudi.game.PhoneActivity)?.openChoiceMap()
        }
        item("Lihat panduan", "Cara bermain, kebutuhan, kuliah, Tas, puasa dan simpanan pagi") { (h as? com.rudi.game.PhoneActivity)?.showTips(all = true) }
        item("Ekspor simpanan", "Semua simpanan dalam satu file, untuk pindah HP atau berjaga-jaga") { (h as? com.rudi.game.PhoneActivity)?.exportSaves() }
        item("Impor simpanan", "Lanjutkan dari file simpanan yang pernah diekspor") { (h as? com.rudi.game.PhoneActivity)?.importSaves() }
        if (com.rudi.game.data.SaveTransfer.backup(c).exists())
            item("Kembalikan simpanan sebelum impor", "Simpanan dan pengaturan HP ini seperti sebelum impor terakhir") { (h as? com.rudi.game.PhoneActivity)?.undoImport() }
        item("Kredit", "Siapa saja yang membuat game ini") { CreditsPanel.open(h.overlay, c) }
        item("Kembali ke menu utama", "Progres disimpan otomatis") {
            h.overlay.confirm("Kembali ke menu utama?\nProgres disimpan otomatis.", "Kembali") { onQuit() }
        }
        // Which APK this is, for a bug report.
        body.addView(c.ptext(com.rudi.game.ui.versionText(), 12f, t.textDim, gravity = Gravity.CENTER), W.lp().apply { topMargin = c.dp(14); bottomMargin = c.dp(10) })
        return h.nav.page(Apps.SETTINGS.name, Apps.SETTINGS.color, W.scroll(c, body))
    }
}
