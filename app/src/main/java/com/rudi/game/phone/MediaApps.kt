package com.rudi.game.phone

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import com.rudi.game.data.SaveStore
import com.rudi.game.story.Content
import com.rudi.game.story.Photo
import com.rudi.game.story.Slot
import com.rudi.game.story.World
import com.rudi.game.ui.CgView
import com.rudi.game.ui.bounceOnPress
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.haptic
import com.rudi.game.ui.roundRect
import com.rudi.game.ui.shake

/** Kamera: a live view of where the player is. Photos go to Galeri; some moments unlock memories. */
class CameraApp(private val h: PhoneHost) {
    private val c = h.ctx
    private val e get() = h.engine

    fun build(): View {
        val root = FrameLayout(c).apply { setBackgroundColor(0xFF000000.toInt()) }
        val view = PlaceView(c).apply {
            place = e.w.location; slot = e.sky.slot; rain = e.sky.rain
            festival = e.w.day == World.LAST_DAY && e.w.slot == Slot.MALAM && e.w.location == "bukit"
        }
        // The viewfinder fills the screen, like a phone camera; the controls sit on a soft shade at the bottom.
        root.addView(view, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        root.addView(GridOverlay(c), FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        root.addView(View(c).apply {
            background = android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.BOTTOM_TOP, intArrayOf(0xB3000000.toInt(), 0x00000000))
        }, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, c.dp(190), Gravity.BOTTOM))
        val here = Content.place(e.w.location)
        root.addView(c.ptext("${here.name} · ${e.w.slot.label} ${e.w.clock}", 13f, 0xDDFFFFFF.toInt(), gravity = Gravity.CENTER).apply {
            background = roundRect(0x66000000, c.dpf(14)); setPadding(c.dp(12), c.dp(5), c.dp(12), c.dp(5))
        }, FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply { topMargin = c.dp(14) })
        // A photo here would open a memory not seen yet: say so softly, without telling which.
        val memory = e.photoMemoryHere()
        if (memory != null && !SaveStore(c).isUnlocked(memory)) {
            root.addView(c.ptext("Tempat ini terasa akrab... coba abadikan", 13f, 0xFFFFE7B0.toInt(), gravity = Gravity.CENTER).apply {
                background = roundRect(0x88000000.toInt(), c.dpf(14)); setPadding(c.dp(12), c.dp(6), c.dp(12), c.dp(6))
            }, FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply { bottomMargin = c.dp(150) })
        }
        val flash = View(c).apply { setBackgroundColor(0xFFFFFFFF.toInt()); alpha = 0f }
        root.addView(flash, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        val last = FrameLayout(c).apply { background = roundRect(0x66000000, c.dpf(12), 0xFFFFFFFF.toInt(), c.dp(2)) }
        fun showLast() {
            last.removeAllViews()
            val ph = e.w.galleryPhotos.lastOrNull()
            if (ph == null) {
                // No photo yet: say what the square is for instead of an empty box.
                last.addView(c.ptext("Galeri", 11f, 0xCCFFFFFF.toInt(), bold = true, gravity = Gravity.CENTER),
                    FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
                last.contentDescription = "Belum ada foto"
                return
            }
            last.contentDescription = "Buka Galeri"
            last.addView(PlaceView(c).apply { photo(ph) }, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
            last.clipToOutline = true
        }
        showLast()
        last.setOnClickListener { if (e.w.galleryPhotos.isNotEmpty()) { h.nav.back(); h.openApp("gallery") } }
        root.addView(last, FrameLayout.LayoutParams(c.dp(56), c.dp(56), Gravity.BOTTOM or Gravity.START).apply { setMargins(c.dp(36), 0, 0, c.dp(62)) })
        val shutter = View(c).apply {
            background = roundRect(0xFFFFFFFF.toInt(), c.dpf(38), 0x88FFFFFF.toInt(), c.dp(6))
            contentDescription = "Ambil foto"
            isClickable = true; bounceOnPress()
            setOnClickListener {
                haptic(); h.sfx(Sfx.SHUTTER)
                flash.alpha = 0.9f; flash.animate().alpha(0f).setDuration(350).start()
                e.takePhoto()
                val fresh = e.newCgs.isNotEmpty()
                h.changed()
                showLast()
                h.toast(if (fresh) "Foto tersimpan · kenangan baru terbuka di Galeri" else "Foto tersimpan di Galeri")
            }
        }
        root.addView(shutter, FrameLayout.LayoutParams(c.dp(76), c.dp(76), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply { bottomMargin = c.dp(52) })
        return h.nav.page(Apps.CAMERA.name, Apps.CAMERA.color, root)
    }

    private class GridOverlay(context: android.content.Context) : View(context) {
        private val p = android.graphics.Paint().apply { color = 0x44FFFFFF; strokeWidth = 2f }
        override fun onDraw(cv: android.graphics.Canvas) {
            for (i in 1..2) {
                cv.drawLine(width * i / 3f, 0f, width * i / 3f, height.toFloat(), p)
                cv.drawLine(0f, height * i / 3f, width.toFloat(), height * i / 3f, p)
            }
        }
    }
}

/** Galeri: the player's own photos, and story memories unlocked across all games. */
class GalleryApp(private val h: PhoneHost) {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine

    fun build(): View {
        val body = W.col(c, padH = 12)
        body.addView(W.header(c, "Foto saya (${e.w.galleryPhotos.size})"))
        if (e.w.galleryPhotos.isEmpty()) body.addView(c.ptext("Belum ada foto. Buka Kamera untuk memotret tempat kamu berada.", 14f, t.textDim).apply { setPadding(c.dp(4), 0, 0, c.dp(6)) })
        grid(body, e.w.galleryPhotos.asReversed().map { ph ->
            PlaceView(c).apply { photo(ph); ratio = 0.8f; isClickable = true; bounceOnPress()
                setOnClickListener { haptic(); openPhoto(ph) } }
        })
        val store = SaveStore(c)
        body.addView(W.header(c, "Kenangan (${store.unlockedCount()} / ${SaveStore.GALLERY_SIZE})"))
        // An album for each year of college; each memory tile carries its title, and a locked one shows
        // "???" and a small hint at where (and roughly when) it waits.
        for ((year, items) in (0 until SaveStore.GALLERY_SIZE).groupBy { CgView.year(it) }) {
        body.addView(c.ptext("Tahun $year · ${items.count { store.isUnlocked(it) }} / ${items.size}", 13f, t.textDim, bold = true).apply { setPadding(c.dp(6), c.dp(10), 0, c.dp(2)) })
        grid(body, items.map { i ->
            val locked = !store.isUnlocked(i)
            val tile = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            val pic = CgView(c, i, locked).apply { ratio = 0.8f; clipToOutline = true }
            tile.addView(pic, W.lp())
            tile.addView(c.ptext(if (locked) "???" else CgView.titles[i], 12f, if (locked) t.textDim else t.text, bold = !locked, gravity = Gravity.CENTER).apply {
                maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END }, W.lp().apply { topMargin = c.dp(4) })
            if (locked) tile.addView(c.ptext(CgView.hints.getOrElse(i) { "" }, 10.5f, t.textDim, gravity = Gravity.CENTER).apply { maxLines = 2 })
            tile.contentDescription = if (locked) "Kenangan belum terbuka. ${CgView.hints.getOrElse(i) { "" }}" else "Kenangan ${CgView.titles[i]}"
            tile.isClickable = true; tile.bounceOnPress()
            tile.setOnClickListener { if (locked) { tile.shake(); h.toast("Belum terbuka. ${CgView.hints.getOrElse(i) { "Lanjutkan cerita dulu." }}") } else { tile.haptic(); openCg(i) } }
            tile
        })
        }
        return h.nav.page(Apps.GALLERY.name, Apps.GALLERY.color, W.scroll(c, body))
    }

    /** A memory full screen: a wide painting turned on its side so it fills the tall phone. Any tap closes it. */
    private fun zoom(i: Int, wide: Boolean) {
        val frame = android.widget.FrameLayout(c).apply { setBackgroundColor(0xFF000000.toInt()) }
        val dm = c.resources.displayMetrics
        val pic = CgView(c, i, false).apply { ratio = if (wide) 1.5f else 0.62f }
        if (wide) {
            // Laid out at the screen's height as width, then turned a quarter round to fill it.
            val w = dm.heightPixels - c.dp(80); val hgt = (w / 1.5f).toInt()
            frame.addView(pic, android.widget.FrameLayout.LayoutParams(w, hgt, Gravity.CENTER))
            pic.rotation = 90f
        } else frame.addView(pic, android.widget.FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER))
        frame.contentDescription = "${CgView.titles[i]}, ketuk untuk menutup"
        W.tappable(frame) { h.overlay.pop() }
        h.overlay.push(frame, fullHeight = true)
    }

    private fun grid(body: LinearLayout, views: List<View>) {
        views.chunked(3).forEach { chunk ->
            val row = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL }
            chunk.forEach { v ->
                v.clipToOutline = true
                row.addView(v, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(c.dp(4), c.dp(4), c.dp(4), c.dp(4)) })
            }
            repeat(3 - chunk.size) { row.addView(View(c), LinearLayout.LayoutParams(0, 1, 1f).apply { setMargins(c.dp(4), 0, c.dp(4), 0) }) }
            body.addView(row)
        }
    }

    private fun openPhoto(ph: Photo) {
        val body = W.col(c)
        body.addView(PlaceView(c).apply { photo(ph); ratio = 0.7f })
        body.addView(c.ptext("${Content.place(ph.location).name} · ${com.rudi.game.story.Tanggal.text(ph.day)} · ${World.clockText(ph.minutes)}", 14f, t.textDim, gravity = Gravity.CENTER), W.lp().apply { topMargin = c.dp(10) })
        body.addView(W.button(c, "Hapus foto", filled = false, color = 0xFFE5484D.toInt()) {
            h.overlay.confirm("Hapus foto ini?", "Hapus") {
                // A photo already sent in a chat or posted on Jendela leaves the Gallery but stays there.
                if (e.w.sent.any { it.photo == ph.id } || e.w.myPosts.any { it.photo == ph.id }) e.w.doneEvents += World.HIDDEN_PHOTO + ph.id
                else e.w.photos.removeAll { it.id == ph.id }
                h.changed(); h.nav.back(); h.nav.back(); h.openApp("gallery") }
        }, W.lp().apply { topMargin = c.dp(16) })
        h.nav.openPage(h.nav.page("Foto", Apps.GALLERY.color, W.scroll(c, body)))
    }

    private fun openCg(i: Int) {
        val body = W.col(c)
        val wide = CgView.painting(c, i) != null
        val pic = CgView(c, i, false).apply { ratio = if (wide) 1.5f else 0.62f; contentDescription = "${CgView.titles[i]}, ketuk untuk memperbesar" }
        body.addView(pic)
        // Tap: the painting on its side across the whole screen, as large as the phone allows.
        W.tappable(pic) { zoom(i, wide) }
        // Swipe left or right, or the buttons below, for the next unlocked memory.
        val open = SaveStore(c).let { st -> (0 until SaveStore.GALLERY_SIZE).filter { st.isUnlocked(it) } }
        val pos = open.indexOf(i)
        fun go(d: Int) { open.getOrNull(pos + d)?.let { h.nav.back(); openCg(it) } }
        var downX = 0f
        pic.setOnTouchListener { v, ev ->
            when (ev.actionMasked) {
                android.view.MotionEvent.ACTION_DOWN -> downX = ev.x
                android.view.MotionEvent.ACTION_UP -> { val dx = ev.x - downX; if (kotlin.math.abs(dx) > c.dp(60)) { go(if (dx < 0) 1 else -1); return@setOnTouchListener true } else v.performClick() }
            }
            true
        }
        if (open.size > 1) {
            val nav = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
            nav.addView(W.button(c, "‹ Sebelumnya", filled = false) { go(-1) }.also { W.disable(it, pos <= 0) }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = c.dp(6) })
            nav.addView(W.button(c, "Berikutnya ›", filled = false) { go(1) }.also { W.disable(it, pos >= open.lastIndex) }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = c.dp(6) })
            body.addView(nav, W.lp().apply { topMargin = c.dp(10) })
        }
        body.addView(c.ptext(CgView.titles[i], 18f, t.text, bold = true, gravity = Gravity.CENTER), W.lp().apply { topMargin = c.dp(12) })
        // One handwritten-style line from the moment itself.
        CgView.notes.getOrNull(i)?.let { note ->
            body.addView(c.ptext("\u201C$note\u201D", 15f, t.textDim, gravity = Gravity.CENTER).apply {
                setTypeface(typeface, android.graphics.Typeface.ITALIC); setPadding(c.dp(24), c.dp(6), c.dp(24), 0) })
        }
        val own = com.rudi.game.data.GameSettings(c).wallCg == i
        body.addView(W.button(c, if (own) "Kembali ke wallpaper tema" else "Jadikan wallpaper", filled = !own) {
            h.setWallpaper(if (own) -1 else i); h.nav.back()
        }, W.lp(ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(14); gravity = Gravity.CENTER_HORIZONTAL })
        h.nav.openPage(h.nav.page(CgView.titles[i], Apps.GALLERY.color, W.scroll(c, body)))
    }
}
