package com.rudi.game.phone

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import com.rudi.game.data.SaveStore
import com.rudi.game.screens.CreditsPanel
import com.rudi.game.screens.SaveLoadPanel
import com.rudi.game.screens.SettingsPanel
import com.rudi.game.ui.CgView
import com.rudi.game.ui.Fonts
import com.rudi.game.ui.OverlayHost
import com.rudi.game.ui.bounceOnPress
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.haptic
import com.rudi.game.ui.label
import com.rudi.game.ui.roundRect
import com.rudi.game.ui.shake

/** Gallery, Memo, the phone's Settings, and a "coming soon" page for the rest. */
object OtherApps {

    private fun scrollOf(c: Context, content: View) = ScrollView(c).apply {
        isVerticalScrollBarEnabled = false
        addView(content)
    }

    fun gallery(c: Context, nav: PhoneNav, host: OverlayHost): View {
        val store = SaveStore(c)
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(12), c.dp(14), c.dp(12), c.dp(30)) }
        body.addView(c.label("Terbuka ${store.unlockedCount()} / ${SaveStore.GALLERY_SIZE}", 14f, 0xFFFFB4C8.toInt(), Fonts.medium),
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = c.dp(4); bottomMargin = c.dp(12) })
        var row: LinearLayout? = null
        for (i in 0 until SaveStore.GALLERY_SIZE) {
            if (i % 3 == 0) {
                row = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL }
                body.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = c.dp(8) })
            }
            val locked = !store.isUnlocked(i)
            val cg = CgView(c, i, locked).apply {
                ratio = 0.8f
                isClickable = true
                bounceOnPress()
                setOnClickListener {
                    if (locked) { shake(); host.toast("Belum terbuka. Lanjutkan cerita dulu.") }
                    else { haptic(); nav.openPage(viewer(c, nav, i)) }
                }
            }
            row!!.addView(cg, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = c.dp(4); marginEnd = c.dp(4) })
            cg.alpha = 0f; cg.scaleX = 0.85f; cg.scaleY = 0.85f
            cg.animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(30L * i).setDuration(260).start()
        }
        return nav.page(Apps.GALLERY.name, Apps.GALLERY.color, scrollOf(c, body))
    }

    private fun viewer(c: Context, nav: PhoneNav, index: Int): View {
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(c.dp(16), c.dp(16), c.dp(16), c.dp(16)) }
        body.addView(CgView(c, index, false).apply { ratio = 0.62f }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        body.addView(c.label("Gambar sementara. Ilustrasi asli menyusul.", 13f, 0x99FFFFFF.toInt(), Fonts.body, Gravity.CENTER),
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(12) })
        return nav.page(CgView.titles[index], Apps.GALLERY.color, body)
    }

    fun memo(c: Context, nav: PhoneNav): View {
        val notes = listOf(
            "Janji sore ini" to "Ketemu Aira di bukit jam 19.00. Jangan telat lagi!",
            "Belanja" to "Roti, susu, kopi bubuk, baterai senter.",
            "Kantor" to "Laporan mingguan untuk Pak Harun, kirim sebelum Senin.",
        )
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(14), c.dp(14), c.dp(14), c.dp(30)) }
        notes.forEachIndexed { i, (title, text) ->
            val card = LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL
                background = roundRect(0xFF2A2240.toInt(), c.dpf(16), 0x55F0AA3C, c.dp(1))
                setPadding(c.dp(16), c.dp(14), c.dp(16), c.dp(14))
            }
            card.addView(c.label(title, 16f, 0xFFFFD28C.toInt(), Fonts.medium))
            card.addView(c.label(text, 14.5f, 0xDDFFFFFF.toInt()).apply { setLineSpacing(0f, 1.2f) },
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(6) })
            body.addView(card, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = c.dp(10) })
            card.alpha = 0f; card.translationY = c.dpf(16)
            card.animate().alpha(1f).translationY(0f).setStartDelay(60L * i).setDuration(280).start()
        }
        return nav.page(Apps.MEMO.name, Apps.MEMO.color, scrollOf(c, body))
    }

    /** The phone's Settings app: game settings, save, credits and going back to the title screen. */
    fun settings(c: Context, nav: PhoneNav, host: OverlayHost, onMotion: (Boolean) -> Unit, onQuit: () -> Unit): View {
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(14), c.dp(14), c.dp(14), c.dp(30)) }
        fun item(title: String, sub: String, action: () -> Unit) {
            val row = LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL
                background = roundRect(PhoneNav.CARD, c.dpf(16))
                setPadding(c.dp(18), c.dp(14), c.dp(18), c.dp(14))
                isClickable = true
                bounceOnPress()
                setOnClickListener { haptic(); action() }
            }
            row.addView(c.label(title, 16f, 0xFFFFFFFF.toInt(), Fonts.medium))
            row.addView(c.label(sub, 13f, 0x88FFFFFF.toInt()))
            body.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = c.dp(10) })
        }
        item("Pengaturan game", "Kecepatan teks, suara, getar, gerakan latar") { SettingsPanel.open(host, c, onMotion) }
        item("Simpan permainan", "Simpan progres ke salah satu slot") { SaveLoadPanel.open(host, c, saving = true) }
        item("Kredit", "Siapa saja yang membuat game ini") { CreditsPanel.open(host, c) }
        item("Kembali ke menu utama", "Progres disimpan otomatis") {
            host.confirm("Kembali ke menu utama?\nProgres disimpan otomatis.", "Kembali") { onQuit() }
        }
        return nav.page(Apps.SETTINGS.name, Apps.SETTINGS.color, scrollOf(c, body))
    }

    fun comingSoon(c: Context, nav: PhoneNav, app: AppInfo): View {
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(c.dp(32), 0, c.dp(32), c.dp(60)) }
        body.addView(AppIcon(c, app, showLabel = false, sizeDp = 84).apply { isClickable = false; setOnTouchListener(null) })
        body.addView(c.label(app.name, 22f, 0xFFFFFFFF.toInt(), Fonts.medium, Gravity.CENTER),
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(8) })
        body.addView(c.label(app.blurb, 15f, 0xBBFFFFFF.toInt(), Fonts.body, Gravity.CENTER).apply { setLineSpacing(0f, 1.2f) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(10) })
        body.addView(c.label("Segera hadir di cerita", 13f, 0xFFFFD696.toInt(), Fonts.medium, Gravity.CENTER).apply {
            background = roundRect(0x22FFD696, c.dpf(16)); setPadding(c.dp(14), c.dp(6), c.dp(14), c.dp(6))
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(18) })
        return nav.page(app.name, app.color, body)
    }
}
