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
            place = e.w.location; slot = e.w.slot; rain = e.w.has("hujan")
            festival = e.w.day == World.LAST_DAY && e.w.slot == Slot.MALAM && e.w.location == "bukit"
        }
        root.addView(view, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT).apply { setMargins(0, c.dp(80), 0, c.dp(170)) })
        root.addView(GridOverlay(c), FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT).apply { setMargins(0, c.dp(80), 0, c.dp(170)) })
        val place = Content.place(e.w.location)
        root.addView(c.ptext("${place.name} · ${e.w.slot.label} ${e.w.clock}", 13f, 0xDDFFFFFF.toInt(), gravity = Gravity.CENTER).apply {
            background = roundRect(0x66000000, c.dpf(14)); setPadding(c.dp(12), c.dp(5), c.dp(12), c.dp(5))
        }, FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply { topMargin = c.dp(92) })
        val flash = View(c).apply { setBackgroundColor(0xFFFFFFFF.toInt()); alpha = 0f }
        root.addView(flash, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        val last = FrameLayout(c).apply { background = roundRect(0xFF222222.toInt(), c.dpf(12), 0xFFFFFFFF.toInt(), c.dp(2)) }
        fun showLast() {
            last.removeAllViews()
            val ph = e.w.photos.lastOrNull() ?: return
            last.addView(PlaceView(c).apply { place = ph.location; slot = Slot.of(ph.minutes) }, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
            last.clipToOutline = true
        }
        showLast()
        last.setOnClickListener { if (e.w.photos.isNotEmpty()) { h.nav.back(); h.openApp("gallery") } }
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
        body.addView(W.header(c, "Foto saya (${e.w.photos.size})"))
        if (e.w.photos.isEmpty()) body.addView(c.ptext("Belum ada foto. Buka Kamera untuk memotret tempat kamu berada.", 14f, t.textDim).apply { setPadding(c.dp(4), 0, 0, c.dp(6)) })
        grid(body, e.w.photos.asReversed().map { ph ->
            PlaceView(c).apply { place = ph.location; slot = Slot.of(ph.minutes); ratio = 0.8f; isClickable = true; bounceOnPress()
                setOnClickListener { haptic(); openPhoto(ph) } }
        })
        val store = SaveStore(c)
        body.addView(W.header(c, "Kenangan (${store.unlockedCount()} / ${SaveStore.GALLERY_SIZE})"))
        grid(body, (0 until SaveStore.GALLERY_SIZE).map { i ->
            val locked = !store.isUnlocked(i)
            CgView(c, i, locked).apply { ratio = 0.8f; isClickable = true; bounceOnPress()
                setOnClickListener { if (locked) { shake(); h.toast("Belum terbuka. Lanjutkan cerita dulu.") } else { haptic(); openCg(i) } } }
        })
        return h.nav.page(Apps.GALLERY.name, Apps.GALLERY.color, W.scroll(c, body))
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
        body.addView(PlaceView(c).apply { place = ph.location; slot = Slot.of(ph.minutes); ratio = 0.7f })
        body.addView(c.ptext("${Content.place(ph.location).name} · Hari ${ph.day} · ${World.clockText(ph.minutes)}", 14f, t.textDim, gravity = Gravity.CENTER), W.lp().apply { topMargin = c.dp(10) })
        body.addView(W.button(c, "Hapus foto", filled = false, color = 0xFFE5484D.toInt()) {
            h.overlay.confirm("Hapus foto ini?", "Hapus") { e.w.photos.removeAll { it.id == ph.id }; h.changed(); h.nav.back(); h.nav.back(); h.openApp("gallery") }
        }, W.lp().apply { topMargin = c.dp(16) })
        h.nav.openPage(h.nav.page("Foto", Apps.GALLERY.color, W.scroll(c, body)))
    }

    private fun openCg(i: Int) {
        val body = W.col(c)
        body.addView(CgView(c, i, false).apply { ratio = 0.62f })
        body.addView(c.ptext(CgView.titles[i], 18f, t.text, bold = true, gravity = Gravity.CENTER), W.lp().apply { topMargin = c.dp(12) })
        h.nav.openPage(h.nav.page(CgView.titles[i], Apps.GALLERY.color, W.scroll(c, body)))
    }
}
