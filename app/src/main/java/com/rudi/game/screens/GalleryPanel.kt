package com.rudi.game.screens

import android.content.Context
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import com.rudi.game.data.SaveStore
import com.rudi.game.ui.CgView
import com.rudi.game.ui.Fonts
import com.rudi.game.ui.OverlayHost
import com.rudi.game.ui.Palette
import com.rudi.game.ui.bounceOnPress
import com.rudi.game.ui.dp
import com.rudi.game.ui.haptic
import com.rudi.game.ui.label
import com.rudi.game.ui.shake

/** A 3-column grid of story pictures; locked ones show a padlock. */
object GalleryPanel {

    fun open(host: OverlayHost, c: Context) {
        val store = SaveStore(c)
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        body.addView(
            c.label("Terbuka ${store.unlockedCount()} / ${SaveStore.GALLERY_SIZE}", 15f, Palette.GOLD, Fonts.body, Gravity.CENTER),
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = c.dp(14) },
        )
        var row: LinearLayout? = null
        for (i in 0 until SaveStore.GALLERY_SIZE) {
            if (i % 3 == 0) {
                row = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL }
                body.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = c.dp(10) })
            }
            val locked = !store.isUnlocked(i)
            val cg = CgView(c, i, locked).apply {
                ratio = 1.1f
                isClickable = true
                bounceOnPress()
                setOnClickListener {
                    if (locked) { shake(); host.toast("Lanjutkan cerita untuk membuka gambar ini") }
                    else { haptic(); openPicture(host, c, i) }
                }
            }
            row!!.addView(cg, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = c.dp(5); marginEnd = c.dp(5)
            })
        }
        host.push(host.panel("Galeri", body))
    }

    private fun openPicture(host: OverlayHost, c: Context, index: Int) {
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL }
        body.addView(CgView(c, index, false).apply { ratio = 0.62f }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        body.addView(c.label("Gambar sementara. Ilustrasi asli menyusul.", 13f, Palette.TEXT_DIM, Fonts.body, Gravity.CENTER),
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(12) })
        host.push(host.panel(CgView.titles[index], body))
    }
}
