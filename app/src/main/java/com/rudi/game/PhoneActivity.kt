package com.rudi.game

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import com.rudi.game.data.Chats
import com.rudi.game.data.GameSettings
import com.rudi.game.data.GameState
import com.rudi.game.data.SaveStore
import com.rudi.game.phone.AppIcon
import com.rudi.game.phone.AppInfo
import com.rudi.game.phone.Apps
import com.rudi.game.phone.Avatar
import com.rudi.game.phone.ChatApp
import com.rudi.game.phone.ClockWidget
import com.rudi.game.phone.OtherApps
import com.rudi.game.phone.PhoneNav
import com.rudi.game.phone.StatusBar
import com.rudi.game.ui.Fonts
import com.rudi.game.ui.OverlayHost
import com.rudi.game.ui.SkyView
import com.rudi.game.ui.bounceOnPress
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.goImmersive
import com.rudi.game.ui.haptic
import com.rudi.game.ui.label
import com.rudi.game.ui.roundRect
import com.rudi.game.ui.shake
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The main in-game screen: a phone home screen with a status bar, date line,
 * clock widget, app icons and a dock. Apps open on top of it.
 */
class PhoneActivity : Activity() {

    private lateinit var root: FrameLayout
    private lateinit var sky: SkyView
    private lateinit var clock: ClockWidget
    private lateinit var appLayer: FrameLayout
    private lateinit var home: LinearLayout
    private lateinit var fade: View
    private lateinit var host: OverlayHost
    private lateinit var nav: PhoneNav
    private lateinit var state: GameState
    private val icons = ArrayList<AppIcon>()
    private var banner: View? = null
    private var chatApp: ChatApp? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        state = GameState(this)
        root = FrameLayout(this)
        host = OverlayHost(root)
        sky = SkyView(this).apply { dim = 50; motion = GameSettings(this@PhoneActivity).backgroundMotion }
        root.addView(sky, full())

        home = buildHome()
        root.addView(home, full())
        appLayer = FrameLayout(this)
        root.addView(appLayer, full())
        nav = PhoneNav(appLayer) { updateBadges() }

        root.addView(StatusBar(this), FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP))
        // Home handle: tap to go back to the home screen.
        val handle = FrameLayout(this).apply {
            isClickable = true
            setOnClickListener { haptic(); nav.home() }
            addView(View(this@PhoneActivity).apply { background = roundRect(0xDDFFFFFF.toInt(), dpf(3)) },
                FrameLayout.LayoutParams(dp(110), dp(5), Gravity.CENTER))
        }
        root.addView(handle, FrameLayout.LayoutParams(dp(180), dp(26), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL))

        fade = View(this).apply { setBackgroundColor(0xFF000000.toInt()) }
        root.addView(fade, full())
        setContentView(root)

        updateBadges()
        root.post { intro() }
        intent.getStringExtra(DebugShots.EXTRA)?.let { if (DebugShots.allowed(this)) runShot(it) }
    }

    /** Debug builds only: open an app (and optionally a page in it) so CI can photograph it. */
    private fun runShot(shot: String) {
        val parts = shot.split(":").filter { it.isNotEmpty() }
        val app = parts.firstOrNull() ?: return
        val info = (Apps.besideClock + Apps.grid.flatten() + Apps.dock).firstOrNull { it.id == app } ?: return
        root.postDelayed({
            val icon = icons.first { it.app == info }
            open(info, icon)
            val page = parts.getOrNull(1)
            if (page != null) root.postDelayed({ chatApp?.openThread(page) }, 700)
        }, 1200)
    }

    private fun full() = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)

    // ------------------------------------------------------------ home screen

    private fun buildHome(): LinearLayout {
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(50), dp(14), dp(30))
        }
        val date = SimpleDateFormat("EEEE, d MMMM", Locale("id", "ID")).format(Date())
        col.addView(label(date.replaceFirstChar { it.uppercase() }, 24f, 0xFFFFFFFF.toInt(), Fonts.medium).apply {
            setShadowLayer(dpf(4), 0f, dpf(1), 0x88000000.toInt())
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(10) })
        col.addView(label("Janji dengan Aira · 19.00   ·   Cerah 24°C", 14f, 0xEEFFECDC.toInt()).apply {
            setShadowLayer(dpf(4), 0f, dpf(1), 0x88000000.toInt())
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(10); topMargin = dp(4) })

        // Clock widget beside a 2 x 2 block of icons.
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        clock = ClockWidget(this)
        top.addView(clock, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val block = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        block.addView(iconRow(Apps.besideClock.subList(0, 2)))
        block.addView(iconRow(Apps.besideClock.subList(2, 4)))
        top.addView(block, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        col.addView(top, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(16) })

        for (r in Apps.grid) col.addView(iconRow(r), LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(6) })
        col.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
        col.addView(iconRow(Apps.dock, labels = false), LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            setMargins(dp(30), 0, dp(30), dp(8))
        })

        // Search bar (decorative for now).
        val search = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            background = roundRect(0xEEFFF8F0.toInt(), dpf(26))
            setPadding(dp(22), 0, dp(18), 0)
            isClickable = true
            bounceOnPress()
            setOnClickListener { shake(); host.toast("Pencarian belum aktif") }
        }
        search.addView(label("Cari di HP", 16f, 0xFF6E5A82.toInt()), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        search.addView(label("⌕", 24f, Apps.CHAT.color, Fonts.medium))
        col.addView(search, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)).apply { setMargins(dp(10), dp(4), dp(10), 0) })
        return col
    }

    private fun iconRow(apps: List<AppInfo>, labels: Boolean = true): LinearLayout {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (a in apps) {
            val icon = AppIcon(this, a, showLabel = labels)
            icon.setOnClickListener { icon.haptic(); open(a, icon) }
            icons += icon
            row.addView(icon, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
        return row
    }

    private fun updateBadges() {
        val unread = state.totalUnread()
        for (i in icons) if (i.app == Apps.CHAT) i.badge = unread
    }

    // ------------------------------------------------------------------ apps

    private fun open(app: AppInfo, from: View) {
        if (!nav.isHome) return
        hideBanner()
        val loc = IntArray(2); from.getLocationInWindow(loc)
        val rootLoc = IntArray(2); appLayer.getLocationInWindow(rootLoc)
        val px = loc[0] - rootLoc[0] + from.width / 2f
        val py = loc[1] - rootLoc[1] + if (from is AppIcon) from.iconCenterY else from.height / 2f
        val view = when (app) {
            Apps.CHAT -> ChatApp(this, nav, host) { updateBadges() }.also { chatApp = it }.build()
            Apps.GALLERY -> OtherApps.gallery(this, nav, host)
            Apps.MEMO -> OtherApps.memo(this, nav)
            Apps.SETTINGS -> OtherApps.settings(this, nav, host, { on -> setMotion(on) }) { leave() }
            else -> OtherApps.comingSoon(this, nav, app)
        }
        nav.openApp(view, px, py)
    }

    private fun setMotion(on: Boolean) {
        sky.motion = on
        clock.animating = on
        clock.invalidate()
    }

    // ------------------------------------------------------------ intro & banner

    /** Fade in, icons pop in one by one, then (on a fresh game) Aira's message drops in. */
    private fun intro() {
        fade.animate().alpha(0f).setDuration(600).start()
        clock.scaleX = 0.6f; clock.scaleY = 0.6f; clock.alpha = 0f
        clock.animate().scaleX(1f).scaleY(1f).alpha(1f).setStartDelay(150).setDuration(500).setInterpolator(OvershootInterpolator(1.4f)).start()
        icons.forEachIndexed { i, ic ->
            ic.alpha = 0f; ic.scaleX = 0.5f; ic.scaleY = 0.5f
            ic.animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(200L + i * 35L).setDuration(380)
                .setInterpolator(OvershootInterpolator(1.6f)).start()
        }
        val aira = Chats.thread("aira")
        if (aira != null && state.unread(aira) > 0) root.postDelayed({ showBanner(aira) }, 1600)
    }

    private fun showBanner(t: Chats.Thread) {
        if (!nav.isHome || banner != null) return
        val msgs = state.messages(t)
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            background = roundRect(0xF2241C44.toInt(), dpf(20), 0x55B4A0FF, dp(1))
            setPadding(dp(14), dp(12), dp(16), dp(12))
            elevation = dpf(8)
            isClickable = true
            setOnClickListener {
                haptic(); hideBanner()
                val chatIcon = icons.first { it.app == Apps.CHAT }
                open(Apps.CHAT, chatIcon)
            }
        }
        card.addView(Avatar(this, t.contact.name, t.contact.color), LinearLayout.LayoutParams(dp(40), dp(40)))
        val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
        texts.addView(label("${Apps.CHAT.name} · ${t.contact.name}", 13f, 0xFFB4A0FF.toInt(), Fonts.medium))
        texts.addView(label(msgs.last().text, 15f, 0xFFFFFFFF.toInt()))
        card.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        root.addView(card, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP).apply {
            setMargins(dp(10), dp(36), dp(10), 0)
        })
        banner = card
        card.translationY = -dpf(140)
        card.animate().translationY(0f).setDuration(420).setInterpolator(DecelerateInterpolator(2f)).start()
        card.postDelayed({ hideBanner() }, 5000)
    }

    private fun hideBanner() {
        val b = banner ?: return
        banner = null
        b.animate().translationY(-dpf(140)).setDuration(280).withEndAction { root.removeView(b) }.start()
    }

    // ------------------------------------------------------------ lifecycle

    private fun leave() {
        SaveStore(this).put(SaveStore.AUTOSAVE, state)
        fade.animate().alpha(1f).setDuration(400).withEndAction {
            finish()
            @Suppress("DEPRECATION")
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }.start()
    }

    override fun onResume() {
        super.onResume()
        sky.running = true
    }

    override fun onPause() {
        sky.running = false
        SaveStore(this).put(SaveStore.AUTOSAVE, state)
        super.onPause()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) goImmersive()
    }

    @SuppressLint("GestureBackNavigation")
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        when {
            host.pop() -> Unit
            nav.back() -> Unit
            else -> host.confirm("Kembali ke menu utama?\nProgres disimpan otomatis.", "Kembali") { leave() }
        }
    }
}
