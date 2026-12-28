package com.rudi.game.phone

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import com.rudi.game.ui.CgView
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.roundRect

/**
 * A photo shown large over the app, from a chat or a Jendela post: the picture, a title and a
 * note, Tutup, and for a memory photo (Galeri > Kenangan) "Jadikan wallpaper". Back, or a tap
 * outside, closes it too.
 */
object PhotoViewer {
    fun show(h: PhoneHost, picture: View, title: String, note: String, cg: Int = -1) {
        val c = h.ctx
        val box = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
            background = roundRect(0xFF100C1E.toInt(), c.dpf(22))  // solid: no chat text shows through
            setPadding(c.dp(12), c.dp(12), c.dp(12), c.dp(14))
        }
        val frame = FrameLayout(c).apply { clipToOutline = true; background = roundRect(0xFF000000.toInt(), c.dpf(16)) }
        frame.addView(picture, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        box.addView(frame, W.lp())
        box.addView(c.ptext(title, 17f, 0xFFFFFFFF.toInt(), bold = true, gravity = Gravity.CENTER), W.lp().apply { topMargin = c.dp(12) })
        box.addView(c.ptext(note, 13f, 0xB3FFFFFF.toInt(), gravity = Gravity.CENTER), W.lp().apply { topMargin = c.dp(2) })
        val row = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        val current = cg >= 0 && com.rudi.game.data.GameSettings(c).wallCg == cg
        if (cg >= 0) row.addView(W.button(c, if (current) "Wallpaper saat ini" else "Jadikan wallpaper", filled = false) { if (!current) { h.overlay.pop(); h.setWallpaper(cg) } }.also { W.disable(it, current) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginEnd = c.dp(10) })
        row.addView(W.button(c, "Tutup") { h.overlay.pop() }.apply { contentDescription = "Tutup foto" })
        box.addView(row, W.lp().apply { topMargin = c.dp(12) })
        h.overlay.push(box, fullHeight = false)
    }

    /** A memory photo, large. */
    fun memory(h: PhoneHost, index: Int, note: String) =
        show(h, CgView(h.ctx, index, locked = false).apply { ratio = if (CgView.painting(h.ctx, index) != null) 1.5f else 0.72f }, CgView.titles.getOrElse(index) { "Foto" }, note, cg = index)
}
