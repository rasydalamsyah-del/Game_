package com.rudi.game

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import com.rudi.game.audio.Audio
import com.rudi.game.data.GameSettings
import com.rudi.game.data.GameStore
import com.rudi.game.data.SaveStore
import com.rudi.game.phone.AppIcon
import com.rudi.game.phone.AppInfo
import com.rudi.game.phone.Apps
import com.rudi.game.phone.swipeUpToDismiss
import com.rudi.game.phone.CalendarApp
import com.rudi.game.phone.CallFlow
import com.rudi.game.phone.CameraApp
import com.rudi.game.phone.ChatApp
import com.rudi.game.phone.ClockWidget
import com.rudi.game.phone.GalleryApp
import com.rudi.game.phone.MailApp
import com.rudi.game.phone.MapApp
import com.rudi.game.phone.MemoApp
import com.rudi.game.phone.MusicApp
import com.rudi.game.phone.NeedsCard
import com.rudi.game.phone.NeedsView
import com.rudi.game.phone.NewsApp
import com.rudi.game.phone.PayApp
import com.rudi.game.phone.PhoneApp
import com.rudi.game.phone.PhoneHost
import com.rudi.game.phone.PhoneNav
import com.rudi.game.phone.RouteApp
import com.rudi.game.phone.RainView
import com.rudi.game.phone.SceneView
import com.rudi.game.phone.SettingsApp
import com.rudi.game.phone.ShopApp
import com.rudi.game.phone.BagPage
import com.rudi.game.phone.MenuDots
import com.rudi.game.phone.Sfx
import com.rudi.game.phone.StatusBar
import com.rudi.game.phone.Themes
import com.rudi.game.phone.W
import com.rudi.game.phone.Wallpapers
import com.rudi.game.phone.WallpaperView
import com.rudi.game.phone.WeatherApp
import com.rudi.game.phone.WebApp
import com.rudi.game.phone.WorkApp
import com.rudi.game.phone.ptext
import com.rudi.game.story.Content
import com.rudi.game.story.Effect
import com.rudi.game.story.Engine
import com.rudi.game.story.Line
import com.rudi.game.story.Note
import com.rudi.game.story.Slot
import com.rudi.game.story.Unlocks
import com.rudi.game.story.World
import com.rudi.game.ui.CgView
import com.rudi.game.ui.OverlayHost
import com.rudi.game.ui.SkyView
import com.rudi.game.ui.bounceOnPress
import com.rudi.game.ui.dp
import com.rudi.game.ui.pillButton
import com.rudi.game.ui.dpf
import com.rudi.game.ui.goImmersive
import com.rudi.game.ui.keepClearOfSystemBars
import com.rudi.game.ui.haptic
import com.rudi.game.ui.roundRect

/**
 * The main game screen: an in-game phone. Home screen with clock, hints,
 * app icons and dock; apps open on top; notifications drop in from the top.
 */
class PhoneActivity : Activity(), PhoneHost {

    companion object {
        /** Intent extra: show "Sebelumnya di mylife" on opening (Lanjutkan, Muat). */
        const val EXTRA_RECAP = "recap"
        /** Opened by a load: the Sebelumnya card offers to go back to the story from before it. */
        const val EXTRA_UNDO = "undo_load"
    }


    override val ctx get() = this
    override lateinit var nav: PhoneNav
    override lateinit var overlay: OverlayHost
    override val engine: Engine get() = GameStore.engine(this)
    /** The world as it was when the running scene began (null when no scene is running). */
    private var sceneStart: String? = null
    /** When the screen came to the front, for the play time. */
    private var resumedAt = 0L

    private lateinit var root: FrameLayout
    private lateinit var wallpaper: View
    private var rain: RainView? = null
    private lateinit var clock: ClockWidget
    private lateinit var appLayer: FrameLayout
    private lateinit var home: LinearLayout
    private lateinit var status: StatusBar
    private lateinit var glance: LinearLayout
    private lateinit var hint: LinearLayout
    private lateinit var needsBar: NeedsView
    private lateinit var fade: View
    private val icons = ArrayList<AppIcon>()
    private var dockRow: LinearLayout? = null
    private var chatApp: ChatApp? = null
    private var webApp: WebApp? = null
    private val bannerQueue = ArrayDeque<Note>()
    /** The banner on screen now, if any. */
    private var bannerCard: View? = null
    private var bannerShowing = false
    private var bannerHide: (() -> Unit)? = null   // puts away the banner on screen
    private var bannerInChat: String? = null       // the slim in-chat banner's thread; null for a full banner
    private var busy = false          // a scene, call or ending is on screen
    private var holdBanners = false   // a card (end of day, recap) is open: banners wait until it closes
    private var endingShown = false
    private var shade: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 16 (target 36) no longer calls onBackPressed: Back goes through this callback from Android 13 on.
        if (android.os.Build.VERSION.SDK_INT >= 33) onBackInvokedDispatcher.registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT) { handleBack() }
        // A banner already up when the phone starts ringing goes away, so the caller's screen is clear.
        // It comes back once the call is over (the call's end refreshes the phone, which shows the next banner).
        CallFlow.onScreen = {
            if (bannerShowing && bannerInChat == null) (bannerCard?.tag as? Note)?.let { bannerQueue.addFirst(it) }
            bannerHide?.invoke()
        }
        Audio.init(this)
        // Android closed the game in the middle of a scene last time: say why it is not finished.
        window.decorView.post { if (GameStore.takeSceneCut()) toast("Adegan tadi terputus saat game ditutup, jadi belum dihitung. Datangi lagi tempatnya untuk memutarnya dari awal.") }
        com.rudi.game.art.Art.warm()
        if (DebugShots.allowed(this)) intent.getIntExtra("theme", -1).let { if (it >= 0) GameSettings(this).theme = it }
        if (DebugShots.allowed(this)) intent.getIntExtra("clock", -1).let { if (it >= 0) GameSettings(this).clockDigital = it == 1 }
        // look: text size (0..2) + 10 for the readable typeface + 100 for high contrast, e.g. 112.
        if (DebugShots.allowed(this)) intent.getIntExtra("look", -1).let { if (it >= 0) GameSettings(this).apply { textScale = it % 10; readableFont = (it / 10) % 10 == 1; highContrast = it / 100 == 1 } }
        Themes.load(this)
        val t = Themes.cur.t
        root = FrameLayout(this)
        overlay = OverlayHost(root)
        wallpaper = homeWallpaper()
        root.addView(wallpaper, full())
        home = buildHome()
        root.addView(home, full())
        appLayer = FrameLayout(this)
        root.addView(appLayer, full())
        nav = PhoneNav(appLayer, onCovered = { homeHidden(true) }) { homeHidden(false); refreshHome(); status.onLight = !t.dark }
        status = StatusBar(this) { Triple("${engine.w.clock}  ·  ${com.rudi.game.story.Tanggal.short(engine.w.day)}  ·  ${if (com.rudi.game.story.Life.bab1Done(engine.w)) com.rudi.game.story.Tanggal.stageShort(engine.w) else "Hari " + engine.w.day}", engine.w.notes.count { !it.seen }, engine.w.day) }
        status.onLight = !t.dark
        status.setOnClickListener { openShade() }
        root.addView(status, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP))
        val handle = FrameLayout(this).apply {
            isClickable = true
            contentDescription = "Layar utama"
            setOnClickListener { haptic(); if (!busy) nav.home() }
            addView(View(this@PhoneActivity).apply { background = roundRect(if (t.dark) 0xDDFFFFFF.toInt() else 0xAA2A2433.toInt(), dpf(3)) },
                FrameLayout.LayoutParams(dp(110), dp(5), Gravity.CENTER))
        }
        root.addView(handle, FrameLayout.LayoutParams(dp(180), dp(26), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL))
        fade = View(this).apply { setBackgroundColor(0xFF000000.toInt()) }
        root.addView(fade, full())
        setContentView(root)
        keepClearOfSystemBars(root)

        refreshHome()
        root.post { intro() }
        // Rebuilt for a new text size: back to the phone's settings with Pengaturan game open where it was.
        if (com.rudi.game.screens.SettingsPanel.reopenAt >= 0) root.postDelayed({
            openApp("settings")
            com.rudi.game.screens.SettingsPanel.open(overlay, this, onTextLook = { relook() }) { _ -> relook() }
        }, 500)
        intent.getStringExtra(DebugShots.EXTRA)?.let { if (DebugShots.allowed(this)) runShot(it) }
    }

    private fun full() = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)

    // ------------------------------------------------------------ home screen

    private fun buildHome(): LinearLayout {
        val t = Themes.cur.t
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(40), dp(14), dp(24)) }

        // Top: a menu button that drops down the need bars, and the search field beside it.
        val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        needsOpen = GameSettings(this).needsOpen
        menuButton = MenuDots(this).apply {
            open = needsOpen
            background = roundRect(if (t.dark) 0xEEFFF8F0.toInt() else 0xFFFFFFFF.toInt(), dpf(25), 0x14000000, dp(1))
            contentDescription = "Kondisi tubuh: tampilkan atau sembunyikan bar"
            isClickable = true
            bounceOnPress()
            setOnClickListener { haptic(); sfx(Sfx.TAP); toggleNeeds() }
        }
        bar.addView(menuButton, LinearLayout.LayoutParams(dp(50), dp(50)))
        val search = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            background = roundRect(if (t.dark) 0xEEFFF8F0.toInt() else 0xFFFFFFFF.toInt(), dpf(25), 0x14000000, dp(1))
            setPadding(dp(18), 0, dp(16), 0)
            isClickable = true
            bounceOnPress()
            setOnClickListener { haptic(); openSearch() }
        }
        search.addView(ptext("Cari aplikasi, kontak, tempat", 15f, 0xFF6E5A82.toInt()).apply { maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        search.addView(ptext("⌕", 22f, Apps.CHAT.color, bold = true))
        bar.addView(search, LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginStart = dp(8) })
        col.addView(bar, W.lp().apply { setMargins(dp(6), 0, dp(6), 0) })

        // Need bars (health, food, drink, energy, sanity): hidden until the menu button opens them.
        needsBar = NeedsView(this, { engine.w }, if (t.dark) 0xFFFFFFFF.toInt() else t.text, if (t.dark) 0xFF231C3A.toInt() else 0xFFF7F4EF.toInt()).apply {
            background = roundRect(if (t.dark) 0xE6231C3A.toInt() else 0xF2FFFFFF.toInt(), dpf(16), if (t.dark) 0x22FFFFFF else 0x22000000, dp(1))
            setPadding(dp(12), dp(8), dp(12), dp(8))
            isClickable = true
            bounceOnPress()
            setOnClickListener { haptic(); if (!busy) NeedsCard.open(this@PhoneActivity) }
            visibility = if (needsOpen) View.VISIBLE else View.GONE
        }
        col.addView(needsBar, W.lp().apply { setMargins(dp(6), dp(8), dp(6), 0) })

        // The middle (today's line, the clock, the apps, Saran) scrolls when a small screen or large icons
        // make it taller than the room left; the dock stays fixed at the bottom.
        val middle = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val middleScroll = android.widget.ScrollView(this).apply { isVerticalScrollBarEnabled = false; overScrollMode = View.OVER_SCROLL_NEVER; addView(middle) }
        col.addView(middleScroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        glance = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), 0, dp(10), 0) }
        middle.addView(glance, W.lp().apply { topMargin = dp(12) })

        clock = ClockWidget(this) { engine.w.minutes to "${com.rudi.game.story.Tanggal.full(engine.w.day)} · ${if (com.rudi.game.story.Life.bab1Done(engine.w)) com.rudi.game.story.Tanggal.stage(engine.w) else "Hari " + engine.w.day}" }
        W.tappable(clock) { openApp("calendar") }
        clock.background = null
        appBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        shownApps = emptyList()
        middle.addView(appBox, W.lp().apply { topMargin = dp(6) })

        // "What now?" card: a gentle hint about what can be done next, plus money and place.
        hint = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            // Dark enough to read over a bright daytime sky as well as the dusk one.
            background = roundRect(if (t.dark) 0xA6140E26.toInt() else 0xCCFFFFFF.toInt(), dpf(20), if (t.dark) 0x22FFFFFF else 0x22000000, dp(1))
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        middle.addView(hint, W.lp().apply { setMargins(dp(6), dp(10), dp(6), dp(10)) })
        val dock = iconRow(Apps.dock, labels = false).apply { background = roundRect(t.dock, dpf(30)); setPadding(dp(8), dp(4), dp(8), 0) }
        dockRow = dock
        col.addView(dock, W.lp().apply { setMargins(dp(20), 0, dp(20), 0) })
        layoutIcons()
        return col
    }

    /** Whether the need bars are shown; kept in GameSettings, so they stay open the next time the game opens. */
    private var needsOpen = false
    private lateinit var menuButton: MenuDots
    private lateinit var appBox: LinearLayout
    private var shownApps: List<AppInfo> = emptyList()
    private val homeIcons = ArrayList<AppIcon>()

    private fun toggleNeeds() {
        needsOpen = !needsOpen
        GameSettings(this).needsOpen = needsOpen
        if (needsOpen) {
            needsBar.refresh()
            needsBar.visibility = View.VISIBLE
            needsBar.alpha = 0f; needsBar.translationY = -dpf(12)
            needsBar.animate().alpha(1f).translationY(0f).setDuration(220).start()
        } else {
            needsBar.animate().alpha(0f).translationY(-dpf(12)).setDuration(160).withEndAction { needsBar.visibility = View.GONE }.start()
        }
        menuButton.open = needsOpen
    }

    /**
     * The opened apps, packed in reading order with no gaps: four beside the clock (two
     * rows of two), then rows of four. Rebuilt only when the set of opened apps changes;
     * an app that just opened pops in.
     */
    private fun layoutIcons() {
        val w = engine.w
        // Apps that were open from the start keep their places; each new one goes after them, in the
        // order it opened (as on a real phone), so nothing already on the screen moves.
        val order = w.unlocked.toList()
        val open = Apps.home.filter { Unlocks.appOpen(w, it.id) }.sortedBy { a -> order.indexOf("app:" + a.id).let { if (it < 0) -1 else it } }
        for (i in homeIcons) i.fresh = "app:" + i.app.id in w.unlocked && !w.has("dibuka_app:" + i.app.id)
        if (open == shownApps) return
        val fresh = if (shownApps.isEmpty()) emptySet() else open.toSet() - shownApps.toSet()
        shownApps = open
        icons.removeAll(homeIcons.toSet()); homeIcons.clear()
        (clock.parent as? ViewGroup)?.removeView(clock)
        appBox.removeAllViews()
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        top.addView(clock, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val block = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val beside = open.take(4)
        block.addView(iconRow(beside.take(2), slots = 2, home = true))
        block.addView(iconRow(beside.drop(2).take(2), slots = 2, home = true))
        top.addView(block, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        appBox.addView(top)
        for (row in open.drop(4).chunked(4)) appBox.addView(iconRow(row, slots = 4, home = true), W.lp().apply { topMargin = dp(4) })
        for (i in homeIcons) {
            i.badge = engine.badge(i.app.id)
            i.fresh = "app:" + i.app.id in w.unlocked && !w.has("dibuka_app:" + i.app.id)
            if (i.app in fresh) {
                i.alpha = 0f; i.scaleX = 0.2f; i.scaleY = 0.2f
                i.animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(250).setDuration(460).setInterpolator(OvershootInterpolator(2.2f)).start()
            }
        }
    }

    private fun iconRow(apps: List<AppInfo>, labels: Boolean = true, slots: Int = apps.size, home: Boolean = false): LinearLayout {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (a in apps) {
            val icon = AppIcon(this, a, showLabel = labels)
            icon.setOnClickListener { icon.haptic(); sfx(Sfx.TAP); openApp(a.id) }
            icons += icon
            if (home) homeIcons += icon
            row.addView(icon, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
        // A short row keeps its empty slots, so icons line up with the rows above.
        repeat(slots - apps.size) { row.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f)) }
        return row
    }

    /**
     * Only apps the story has opened are on the home screen. A locked app keeps its
     * slot empty (in the dock it steps aside); when it opens, its icon pops in.
     */
    private fun syncIcons() {
        layoutIcons()
        val w = engine.w
        for ((k, i) in icons.withIndex()) {
            if (i.parent !== dockRow) continue
            val open = Unlocks.appOpen(w, i.app.id)
            if (!open) { i.visibility = View.GONE; continue }
            if (i.visibility == View.VISIBLE) continue
            i.visibility = View.VISIBLE
            i.alpha = 0f; i.scaleX = 0.2f; i.scaleY = 0.2f
            i.animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(250L + k % 4 * 60L).setDuration(460)
                .setInterpolator(OvershootInterpolator(2.2f)).start()
        }
    }

    /** Date line, next event, badges and the hint card. */
    private fun refreshHome() {
        val t = Themes.cur.t
        val e = engine
        glance.removeAllViews()
        val sky = e.sky
        glance.addView(ptext("${com.rudi.game.story.Life.dayLabel(e.w)} · ${e.w.slot.label}", 24f, t.homeText, bold = true).apply {
            if (android.graphics.Color.alpha(t.homeShadow) > 0) setShadowLayer(dpf(4), 0f, dpf(1), t.homeShadow)
        })
        val next = (e.w.day..com.rudi.game.story.Life.horizon(e.w)).flatMap { d -> e.calendarFor(d).map { d to it } }.firstOrNull { (d, ev) ->
            d > e.w.day || ev.allDay || ev.time >= e.w.clock
        }
        // The next event on one line (cut with … when long), the weather on its own line under it.
        val eventLine = next?.let { (d, ev) -> (if (d == e.w.day) "" else "${com.rudi.game.story.Tanggal.text(d)} · ") + (if (ev.allDay) "Libur: ${ev.title}" else "${ev.time} ${ev.title}") } ?: "Tidak ada acara"
        for ((text, top) in listOf(eventLine to dp(4), "${sky.weather.text} · ${sky.temp}°" to dp(1))) {
            glance.addView(ptext(text, 13.5f, t.homeText).apply {
                maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END
                if (android.graphics.Color.alpha(t.homeShadow) > 0) setShadowLayer(dpf(4), 0f, dpf(1), t.homeShadow)
            }, W.lp().apply { topMargin = top })
        }
        for (i in icons) i.badge = e.badge(i.app.id)
        syncIcons()
        needsBar.refresh()
        val nd = com.rudi.game.story.Needs
        val low = nd.ALL.filter { nd.get(e.w, it) < nd.LOW }
        menuButton.alert = low.isNotEmpty()
        menuButton.levels = nd.ALL.map { nd.get(e.w, it) }
        // Read out which bar is low, not only that the button opens the bars.
        menuButton.contentDescription = if (low.isEmpty()) "Kondisi tubuh: ketuk untuk ${if (needsOpen) "menyembunyikan" else "melihat"} bar"
            else "Kondisi tubuh: " + low.joinToString(", ") { nd.LABEL[it] ?: it } + " rendah, ketuk untuk ${if (needsOpen) "menyembunyikan" else "melihat"} bar"
        // Hint card.
        hint.removeAllViews()
        val fg = if (t.dark) 0xFFFFFFFF.toInt() else t.text
        val top = W.row(this)
        top.addView(ptext("SARAN", 12f, fg, bold = true).apply { letterSpacing = 0.12f }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        top.addView(ptext("Saldo " + SaveStore.money(e.w.money) + "  ·  Di " + Content.place(e.w.location).name, 12f, (fg and 0x00FFFFFF) or 0xE6000000.toInt()))
        hint.addView(top)
        val (text, app) = suggestion()
        hint.addView(ptext(text, 15f, fg, bold = true), W.lp().apply { topMargin = dp(4) })
        hint.setOnClickListener { hint.haptic(); if (app != null) openApp(app.substringBefore(":"), app.substringAfter(":", "")) }
        hint.isClickable = app != null
        // The painted wallpaper follows the time of day.
        (wallpaper as? com.rudi.game.phone.TimedWallpaper)?.slot = sky.slot
        // Rain over the wallpaper on rainy days.
        val raining = sky.rain
        if (raining && rain == null) { rain = RainView(this); root.addView(rain, 1, full()) }
        if (!raining && rain != null) { root.removeView(rain); rain = null }
        status.invalidate()
    }

    /** What a player could do next, most urgent first (story/Saran.kt). */
    private fun suggestion(): Pair<String, String?> = com.rudi.game.story.Saran.of(engine)

    // ------------------------------------------------------------------- apps

    override fun openApp(id: String, ref: String) {
        if (busy) return
        if (Apps.home.any { it.id == id }) engine.w.flags += "dibuka_app:$id"
        // A "Panduan baru" banner opens its small guide card.
        if (id == "panduan") { com.rudi.game.story.Panduan.firsts.firstOrNull { it.key == ref }?.let { showTips(only = it) }; return }
        // A "Terbuka" notice opens what it announced.
        if (id == "unlock") {
            val what = ref.substringAfter(":")
            when (ref.substringBefore(":")) {
                "app" -> openApp(what)
                "contact" -> openApp("chat", what)
                "place" -> openApp("map", what)
                "job" -> openApp("work")
                "shop" -> com.rudi.game.story.Catalog.shop(what)?.place.let { if (it != null) openApp("map", it) else openApp("belanja", what) }
            }
            return
        }
        if (!Unlocks.appOpen(engine.w, id)) return
        val info = Apps.all.firstOrNull { it.id == id } ?: return
        closeShade()
        nav.home()
        val icon = icons.firstOrNull { it.app == info }
        val px: Float; val py: Float
        if (icon != null && icon.isShown) {
            val loc = IntArray(2); icon.getLocationInWindow(loc)
            val rl = IntArray(2); appLayer.getLocationInWindow(rl)
            px = loc[0] - rl[0] + icon.width / 2f; py = loc[1] - rl[1] + icon.iconCenterY
        } else { px = appLayer.width / 2f; py = appLayer.height / 2f }
        status.onLight = !Themes.cur.t.dark && !Themes.cur.t.tintBars
        val view = when (id) {
            "chat" -> ChatApp(this).also { chatApp = it }.build()
            "phone" -> PhoneApp(this).build()
            "pay" -> PayApp(this).build()
            "work" -> WorkApp(this).build()
            "calendar" -> CalendarApp(this).build()
            "mail" -> MailApp(this).also { m -> if (ref.isNotEmpty()) appLayer.post { m.openById(ref) } }.build()
            "news" -> NewsApp(this).also { n -> if (ref.isNotEmpty()) appLayer.post { n.openById(ref) } }.build()
            "weather" -> WeatherApp(this).build()
            "map" -> MapApp(this, ref).build()
            "camera" -> CameraApp(this).build()
            "gallery" -> GalleryApp(this).build()
            "memo" -> MemoApp(this).build()
            "web" -> WebApp(this).also { webApp = it }.build()
            "bag" -> BagPage(this).build()
            "rumah" -> com.rudi.game.phone.HomeApp(this).build()
            com.rudi.game.story.Campus.APP -> com.rudi.game.phone.KuliahApp(this).build()
            "belanja" -> ShopApp(this).also { a -> if (ref == "bag") appLayer.post { a.openBag() } }.build()
            "music" -> MusicApp(this).build()
            "settings" -> SettingsApp(this, onLook = { relook() }, onQuit = { leave() }).build()
            "route" -> RouteApp(this).build()
            com.rudi.game.story.Social.APP -> com.rudi.game.phone.JendelaApp(this, ref).build()
            else -> return
        }
        nav.openApp(view, px, py)
        // Jelajah's Back goes to the page before, like a real browser, and closes only from the first page.
        if (id == "web") webApp?.let { w -> nav.guardTop { w.goBack() } }
        if (id == "chat" && ref.isNotEmpty()) appLayer.postDelayed({ chatApp?.open(ref) }, 250)
        changed()
    }

    /** The choice map; going back to a day start re-opens the phone in that day. */
    fun openChoiceMap() {
        nav.openPage(com.rudi.game.phone.ChoiceMapPage(this) { relook() }.build())
    }

    /** Re-create the screen after a theme or size change. */
    /** The theme's wallpaper, or the memory photo chosen with "Jadikan wallpaper". */
    private fun homeWallpaper(): View {
        val cg = GameSettings(this).wallCg
        if (cg >= 0 && SaveStore(this).isUnlocked(cg)) return com.rudi.game.ui.CgView(this, cg, false).apply { fill = true }
        return Wallpapers.create(this, Themes.cur.t.wallpaper, engine.w.slot)
    }

    /** Use memory photo [cg] as the home wallpaper (-1: back to the theme's), right away. */
    override fun setWallpaper(cg: Int) {
        val before = GameSettings(this).wallCg
        GameSettings(this).wallCg = cg
        rebuildHomeInPlace()
        // Stay where you are (a chat, Jendela, Galeri); say so, with a way back.
        overlay.confirm(if (cg >= 0) "Wallpaper diganti." else "Kembali ke wallpaper tema.", "Urungkan", "Oke", safeNo = true) {
            GameSettings(this).wallCg = before; rebuildHomeInPlace()
        }
    }

    /**
     * The home screen built again behind the open app (new wallpaper, and text colours that read over it),
     * without restarting the phone.
     */
    private fun rebuildHomeInPlace() {
        Themes.load(this)
        val at = root.indexOfChild(wallpaper)
        root.removeView(wallpaper)
        wallpaper = homeWallpaper()
        root.addView(wallpaper, at, full())
        val hAt = root.indexOfChild(home)
        root.removeView(home)
        icons.clear(); homeIcons.clear(); shownApps = emptyList()
        home = buildHome()
        root.addView(home, hAt, full())
        refreshHome()
    }

    private fun relook() {
        GameStore.commit(this)
        fade.animate().alpha(1f).setDuration(200).withEndAction {
            recreate()
        }.start()
    }

    private fun openSearch() {
        val t = Themes.cur.t
        val body = W.col(this)
        val input = EditText(this).apply {
            hint = "Aplikasi, kontak, tempat, acara, catatan"; setTextColor(t.text); setHintTextColor(t.textDim)
            background = roundRect(t.surface, dpf(24)); setPadding(dp(18), dp(12), dp(18), dp(12))
        }
        val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        body.addView(input, W.lp()); body.addView(results, W.lp().apply { topMargin = dp(10) })
        fun search(q: String) {
            results.removeAllViews()
            fun item(title: String, sub: String, go: () -> Unit) {
                val card = W.card(this)
                card.addView(ptext(title, 15f, t.text, bold = true)); card.addView(ptext(sub, 12f, t.textDim))
                W.tappable(card) { go() }
                results.addView(card, W.lp().apply { bottomMargin = dp(8) })
            }
            val w = engine.w
            if (q.isBlank()) {
                // Nothing typed yet: what is coming up today and who wrote last, so the page is not empty.
                results.addView(W.header(this, "Saran"))
                engine.calendarFor(w.day).filter { it.allDay || it.time >= w.clock }.take(2).forEach { ev -> item(ev.title, "Acara hari ini · ${ev.shown}") { openApp("calendar") } }
                engine.threadsByActivity().take(3).forEach { p -> item(p.name, "Obrolan terakhir") { openApp("chat", p.id) } }
                if (results.childCount == 1) results.addView(W.empty(this, "Cari aplikasi, kontak, tempat, acara, atau catatan."))
                return
            }
            val apps = Apps.all.filter { it.name.contains(q, true) && Unlocks.appOpen(w, it.id) }
            val people = Unlocks.contacts(w).filter { com.rudi.game.story.Persona.text(it.name).contains(q, true) }
            val places = Content.places.filter { it.name.contains(q, true) && engine.isUnlocked("place:" + it.id, it.locked) }
            val events = (w.day..com.rudi.game.story.Life.horizon(w)).flatMap { d -> engine.calendarFor(d).map { d to it } }.filter { it.second.title.contains(q, true) }
            val memos = w.memos.filter { it.title.contains(q, true) || it.text.contains(q, true) }
            apps.forEach { a -> item(a.name, "Aplikasi") { openApp(a.id) } }
            people.forEach { p -> item(p.name, "Kontak · ${p.phone}") { openApp("chat", p.id) } }
            places.forEach { p -> item(p.name, "Tempat · buka di Peta") { openApp("map", p.id) } }
            events.forEach { (d, ev) -> item(ev.title, "Kalender · " + (if (d == w.day) "hari ini" else "hari $d") + " · ${ev.shown}") { openApp("calendar") } }
            memos.forEach { m -> item(m.title, "Memo") { openApp("memo") } }
            if (results.childCount == 0) results.addView(W.empty(this, "Tidak ditemukan \"$q\"."))
        }
        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) { search(s?.toString() ?: "") }
        })
        search("")
        nav.home()
        nav.openApp(nav.page("Cari", Apps.CHAT.color, W.scroll(this, body)), appLayer.width / 2f, appLayer.height * 0.9f)
    }

    // ------------------------------------------------------------ host duties

    override fun changed() {
        val fresh = GameStore.commit(this)
        if (fresh.isNotEmpty()) bannerQueue += Note(0, "gallery", "Galeri", "Kenangan baru: " + fresh.joinToString { CgView.titles[it] }, "", 0, 0)
        val news = engine.takeNotices()
        if (news.size >= 4) {
            // A burst (e.g. the morning after sleeping): one summary banner instead of a stream.
            // People's messages first by name, then what opened, then the rest as a count.
            val chats = news.filter { it.app == "chat" }.map { it.title }.distinct()
            val opened = news.count { it.app == "unlock" }
            val other = news.count { it.app != "chat" && it.app != "unlock" }
            val parts = ArrayList<String>()
            if (chats.isNotEmpty()) parts += "Pesan dari " + when (chats.size) {
                1 -> chats[0]
                2 -> chats[0] + " dan " + chats[1]
                3 -> chats[0] + ", " + chats[1] + " dan " + chats[2]
                else -> chats.take(2).joinToString(", ") + " dan ${chats.size - 2} lainnya"
            }
            if (opened > 0) parts += "$opened hal baru terbuka"
            if (other > 0) parts += "$other kabar lain"
            val head = if (engine.w.slot == Slot.PAGI) "Pagi ini" else "Kabar baru"
            bannerQueue += Note(0, "summary", head, summaryLines(news), "", 0, 0)
        } else for (n in news) bannerQueue += n
        if (nav.isHome) refreshHome() else { for (i in icons) i.badge = engine.badge(i.app.id); status.invalidate() }
        homeMusic()
        // Each new morning is kept by itself, so a day can be played again.
        SaveStore(this).let { st -> st.saveMorning(engine.w)?.let { later ->
            // Only on a morning that is really kept, and saying how far the gap runs.
            val until = st.keptUntil(engine.w) ?: engine.w.day
            val tg = com.rudi.game.story.Tanggal::text
            toast((if (until > engine.w.day) "Pagi ${tg(engine.w.day)} sampai ${tg(until)}" else "Pagi ${tg(engine.w.day)}") +
                " tidak disimpan otomatis, supaya pagi ${tg(later)} dari permainan sebelumnya tetap aman. Simpan manual kalau perlu.")
        } }
        showNextBanner()
        if (!busy) checkEvents()
        firstGuide()
    }

    private var guideOpen = false

    /** A small guide the first time something new happens, once the phone is calm (no scene, no banner). */
    private fun firstGuide() {
        if (guideOpen || busy || !GameSettings(this).tipsShown || !intent.getStringExtra(DebugShots.EXTRA).isNullOrEmpty()) return
        val g = com.rudi.game.story.Panduan.due(engine.w, GameSettings(this).guidesSeen) ?: return
        // A banner like any notice, not a card over the screen, so a tap the player is making is never lost.
        // Tapping it opens the guide; it also stays in the shade and in Pengaturan > Lihat panduan.
        GameSettings(this).let { it.guidesSeen = it.guidesSeen + g.key }
        engine.notify("panduan", "Panduan baru", g.title + ". Ketuk untuk membaca.", g.key)
        for (n in engine.takeNotices()) bannerQueue += n
        showNextBanner()
    }

    private fun checkEvents() {
        val e = engine
        if (e.w.ending != null && !endingShown) { showEnding(); return }
        // The written story ends: a look back, and the honest word that the next year isn't written yet.
        if (com.rudi.game.story.StoryEnd.due(e.w)) {
            com.rudi.game.story.StoryEnd.shown(e.w)
            SaveStore(this).recordEnding(com.rudi.game.story.StoryEnd.pathId(e.w))
            // Only its buttons close it; it can be read again in Pengaturan > Pencapaian.
            overlay.confirm(com.rudi.game.story.StoryEnd.text(e.w), "Simpan dan ke menu", "Lanjutkan hidup", safeNo = true, modal = true) { leave() }
            return
        }
        // Health at 0: you faint and wake at the hospital the next morning (Pingsan.kt).
        com.rudi.game.story.Pingsan.happen(e)?.let { s -> playScene(s.title, com.rudi.game.story.Pingsan.PLACE, s.lines, onDone = {}); return }
        val call = e.incomingCall()
        if (call != null) {
            busy = true
            root.postDelayed({
                CallFlow(this).incoming(call, root)
                busy = false
            }, 900)
        }
    }

    override fun playScene(title: String, place: String, lines: List<Line>, onEffects: (List<Effect>) -> Unit, onDone: () -> Unit) {
        busy = true
        val e = engine
        val guarded: (List<Effect>) -> Unit = { fx -> if (com.rudi.game.phone.remembers(fx) != null) saveBeforeChoice(); onEffects(fx) }
        // The game as it was when the scene began: a save made mid-scene replays the scene from its start.
        val atStart = e.w.toJson()
        sceneStart = atStart
        val label = if (title.startsWith("Telepon")) title else "$title  ·  ${com.rudi.game.story.Tanggal.text(e.w.day)}, ${e.w.clock}"
        val view = SceneView(this, place, e.sky.slot, e.sky.rain,
            e.w.day == World.LAST_DAY && e.w.slot == Slot.MALAM && place == "bukit", label, lines, guarded) {
            busy = false
            sceneStart = null
            onDone()
            changed()
        }
        view.onPick = { e.w.picked += it }
        view.canAfford = { cost -> cost <= maxOf(0L, e.w.money) }
        view.hasItem = { id -> (e.w.bag[id] ?: 0) > 0 }
        // The Log reaches back into earlier scenes; a call keeps its own title.
        val heading = title.substringBefore("  ·  ")
        view.history = { e.w.dialog }
        view.onSaid = { who, text -> e.w.said(heading, who, text) }
        view.onQuickSave = {
            SaveStore(this).put(SaveStore.AUTOSAVE, World.fromJson(atStart))
            "Disimpan di simpanan otomatis (awal adegan ini)"
        }
        root.addView(view, root.indexOfChild(fade), full())
        // "Beri tahu sebelum adegan sedih": a quiet note on top of a scene full of sad faces, before it begins.
        val sad = lines.count { it is Line.Say && it.mood == com.rudi.game.story.Mood.SEDIH } +
            lines.filterIsInstance<Line.Choose>().sumOf { ch -> ch.options.sumOf { o -> o.then.count { it is Line.Say && it.mood == com.rudi.game.story.Mood.SEDIH } } }
        if (GameSettings(this).sadNotice && sad >= 2) overlay.confirm("Adegan berikut bernuansa sedih.", "Lanjutkan", "") {}
        // Each place has its own music during its scene; the phone's track comes back after.
        if (!title.startsWith("Telepon")) {
            sfx(Sfx.SCENE)
            inScene = true
            homeHidden(true)   // the scene covers the home screen
            Audio.play(Content.sceneTrack(place, e.sky.slot, e.sky.rain, lines))
            view.onEnd = { inScene = false; homeHidden(!nav.isHome); if (!endingShown) homeMusic() }
        }
    }

    override fun sfx(kind: Sfx) = Audio.sfx(kind)

    /** True while a scene or call plays its own music. */
    private var inScene = false

    /** The phone's music follows the time of day: pagi, siang, senja, malam (rain has its own). A song picked in Musik keeps playing instead. */
    private fun homeMusic() {
        if (inScene || endingShown) return
        val slot = engine.w.slot
        Audio.play(Audio.chosen ?: Content.homeTrack(slot, engine.sky.rain))
    }

    // ------------------------------------------------------------ notifications

    private fun showNextBanner() {
        val open = chatApp?.openThread?.takeIf { appLayer.childCount > 0 }
        // A full banner still up when a chat opens would cover the chat's name: put it away (it stays
        // in the shade). So does a slim one about the chat now open, whose message is on screen.
        if (bannerShowing) { if (open != null && (bannerInChat == null || bannerInChat == open)) bannerHide?.invoke(); return }
        if (busy || holdBanners || CallFlow.showing || shade != null) return
        // Inside a conversation: its own messages show in the chat, not as banners, and other
        // apps' notices wait until you leave it. Messages from other people still come through.
        if (open != null) bannerQueue.removeAll { it.app == "chat" && it.ref == open }
        val idx = if (open == null) 0 else bannerQueue.indexOfFirst { it.app == "chat" }
        if (idx < 0 || idx >= bannerQueue.size) return
        val n = bannerQueue.removeAt(idx)
        bannerShowing = true
        sfx(if (n.app == "chat") Sfx.MESSAGE else Sfx.NOTIFY)
        val t = Themes.cur.t
        // In a chat, someone else's message drops in as a slim pill under the chat's top bar.
        if (open != null) { showChatPill(n); return }
        bannerInChat = null
        val app = noteApp(n)
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            background = roundRect(if (t.dark) 0xF2241C44.toInt() else 0xF8FFFFFF.toInt(), dpf(20), (t.accent and 0x00FFFFFF) or 0x55000000, dp(1))
            setPadding(dp(12), dp(10), dp(16), dp(10))
            elevation = dpf(10)
            isClickable = true
        }
        if (app != null) card.addView(AppIcon(this, app, showLabel = false, sizeDp = 34).apply { isClickable = false; setOnTouchListener(null) },
            LinearLayout.LayoutParams(dp(50), dp(46)))
        val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(8), 0, 0, 0) }
        texts.addView(ptext(if (n.app == "unlock" || n.app == "summary") n.title else noteTitle(app?.name, n.title), 12.5f, t.accent, bold = true).apply { maxLines = 1 })
        if (n.app == "summary") {
            // One line each, cut with … when long, so the last line ("Ketuk untuk melihat semua") always shows.
            val lines = n.text.split("\n")
            lines.forEachIndexed { i, line ->
                texts.addView(ptext(line, 13.5f, if (i == lines.lastIndex) t.textDim else t.text).apply {
                    maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END
                })
            }
        } else texts.addView(ptext(n.text, 14.5f, t.text).apply { maxLines = 2 })
        card.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        root.addView(card, root.indexOfChild(fade), FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP).apply {
            setMargins(dp(10), dp(36), dp(10), 0)
        })
        card.tag = n
        card.contentDescription = noteTitle(app?.name, n.title) + ": " + n.text
        animateBanner(card, bannerMs(n.title + n.text, 2600), -dpf(160)) { if (n.app == "summary") openShade() else openApp(n.app, n.ref) }
    }

    /**
     * A few short lines for a summary banner, newest first: who or what, and the start of what it says,
     * then how many more. The banner opens the full list of notifications.
     */
    private fun summaryLines(notes: List<Note>): String {
        // People's messages first (one line per person, their newest), then everything else; newest first.
        val person = { n: Note -> n.app == "chat" || (n.app == "phone" && n.ref.isNotEmpty()) }
        val chats = notes.filter(person).sortedByDescending { it.id }.distinctBy { it.app + ":" + it.title + ":" + it.ref }
        val rest = notes.filterNot(person).sortedByDescending { it.id }
        val shown = (chats + rest).take(3)
        val lines = shown.map { n ->
            // A person's line starts with their name ("Bima: ..."), anything else with its app ("Cuaca: ...").
            val who = when (n.app) { "chat", "unlock" -> n.title; "phone" -> n.text.substringBefore(".").substringBefore(" meninggalkan"); else -> noteApp(n)?.name ?: n.title }
            if (n.app == "phone") return@map "$who: panggilan tak terjawab" + if ("pesan suara" in n.text) ", ada pesan suara" else ""
            val what = n.text.let { if (it.length > 42) it.take(40).trimEnd() + "…" else it }
            "$who: $what"
        }
        val more = notes.size - shown.size
        return (lines + if (more > 0) listOf("dan $more lainnya. Ketuk untuk melihat semua.") else listOf("Ketuk untuk melihat semua.")).joinToString("\n")
    }

    /** A slim banner shown inside a conversation, below its top bar so the name stays readable. */
    private fun showChatPill(n: Note) {
        val t = Themes.cur.t
        bannerInChat = n.ref
        val ct = Content.contact(n.ref)
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            background = roundRect(if (t.dark) 0xF2241C44.toInt() else 0xF8FFFFFF.toInt(), dpf(18), (t.accent and 0x00FFFFFF) or 0x55000000, dp(1))
            setPadding(dp(8), dp(6), dp(14), dp(6))
            elevation = dpf(8)
            isClickable = true
            contentDescription = "Pesan dari ${n.title}"
        }
        card.addView(com.rudi.game.phone.Avatar(this, ct?.name ?: n.title, ct?.color ?: t.accent), LinearLayout.LayoutParams(dp(28), dp(28)))
        card.addView(ptext(n.title + ": " + n.text, 13.5f, t.text).apply {
            maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END; setPadding(dp(8), 0, 0, 0)
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val top = (chatApp?.headerBottom(root) ?: dp(84)) + dp(6)
        root.addView(card, root.indexOfChild(fade), FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP).apply {
            setMargins(dp(24), top, dp(24), 0)
        })
        card.tag = n
        // Fades in close to its place, rather than sliding down over the chat's top bar.
        animateBanner(card, bannerMs(n.title + n.text, 2000), -dpf(16)) { openApp("chat", n.ref) }
    }

    /**
     * How long a banner stays: long enough to read its words (50 ms a letter on top of [base], more with
     * larger text, at most 6 seconds), and never less than Android's own "time to take action" setting.
     */
    private fun bannerMs(text: String, base: Long): Long {
        val own = ((base + 50L * text.length) * maxOf(1f, com.rudi.game.ui.TextLook.scale)).toLong().coerceAtMost(6000L)
        val am = getSystemService(android.content.Context.ACCESSIBILITY_SERVICE) as? android.view.accessibility.AccessibilityManager
        val sys = if (am != null && android.os.Build.VERSION.SDK_INT >= 29)
            am.getRecommendedTimeoutMillis(own.toInt(), android.view.accessibility.AccessibilityManager.FLAG_CONTENT_TEXT).toLong() else own
        return maxOf(own, sys)
    }

    /** Slides a banner in from [from] px, hides it after [ms]; a tap runs [onTap], a flick upwards puts it away. */
    private fun animateBanner(card: View, ms: Long, from: Float, onTap: () -> Unit) {
        var gone = false
        fun hide(after: () -> Unit = {}) {
            if (gone || card.parent == null) return
            gone = true
            card.animate().translationY(minOf(card.translationY, from)).alpha(0f).setDuration(220).start()
            // Removed on a timer, not at the animation's end: a drag can cancel the animation.
            root.postDelayed({ root.removeView(card); bannerShowing = false; bannerHide = null; bannerInChat = null; after(); showNextBanner() }, 230)
        }
        bannerHide = { hide() }
        bannerCard = card
        // While the phone rings, a tap only puts the banner away: nothing opens over the call.
        card.setOnClickListener { if (!gone) { card.haptic(); if (CallFlow.showing) hide() else { (card.tag as? Note)?.seen = true; hide(onTap) } } }
        card.swipeUpToDismiss { hide() }
        card.translationY = from; card.alpha = 0f
        card.animate().translationY(0f).alpha(1f).setDuration(380).setInterpolator(DecelerateInterpolator(2f)).start()
        // Screen readers hear it once as it arrives (a live region; no second announcement on top).
        card.accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        // TalkBack: "Tutup" in its actions menu (no swipe needed), and the banner stays while it has focus.
        var focused = false
        card.accessibilityDelegate = object : View.AccessibilityDelegate() {
            override fun onInitializeAccessibilityNodeInfo(host: View, info: android.view.accessibility.AccessibilityNodeInfo) {
                super.onInitializeAccessibilityNodeInfo(host, info)
                info.addAction(android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_DISMISS, "Tutup"))
                info.isDismissable = true
            }
            override fun performAccessibilityAction(host: View, action: Int, args: Bundle?): Boolean {
                if (action == android.view.accessibility.AccessibilityNodeInfo.ACTION_DISMISS) { hide(); return true }
                return super.performAccessibilityAction(host, action, args)
            }
            override fun sendAccessibilityEvent(host: View, eventType: Int) {
                if (eventType == android.view.accessibility.AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED) focused = true
                if (eventType == android.view.accessibility.AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUS_CLEARED) focused = false
                super.sendAccessibilityEvent(host, eventType)
            }
        }
        // A finger resting on the banner, or TalkBack's focus, keeps it up.
        fun later() { card.postDelayed({ if (card.isPressed || focused) later() else hide() }, ms) }
        later()
    }

    /** The app whose icon a notice shows; a "Terbuka" notice shows what it opened. */
    private fun noteApp(n: Note): AppInfo? {
        val id = if (n.app == "summary") "chat" else if (n.app != "unlock") n.app else when (n.ref.substringBefore(":")) {
            "app" -> n.ref.substringAfter(":")
            "contact" -> "chat"
            "place" -> "map"
            "job" -> "work"
            else -> ""
        }.let { if (it == "panduan") "settings" else it }   // a Panduan baru notice: the guide lives in Pengaturan
        return Apps.all.firstOrNull { it.id == id }
    }

    /** "ChatApp · Aira", without repeating the app name when the title already starts with it. */
    private fun noteTitle(app: String?, title: String): String =
        if (app == null) title else if (title.startsWith(app)) title else "$app · $title"

    /** The notification shade, pulled down from the status bar. */
    private fun openShade() {
        if (shade != null || busy) return
        // Everything a banner would say is in the shade: put the banner away and don't queue more over it.
        bannerQueue.clear(); bannerHide?.invoke()
        val t = Themes.cur.t
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundRect(if (t.dark) 0xF0120E26.toInt() else 0xF5F7F4EF.toInt(), dpf(26))
            setPadding(dp(16), dp(44), dp(16), dp(16))
            isClickable = true
            elevation = dpf(12)
        }
        val head = W.row(this)
        head.addView(ptext("Notifikasi", 20f, t.text, bold = true), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val quick = ptext("Simpan cepat", 13f, W.ink(t.accent, t.bg), bold = true, gravity = Gravity.CENTER).apply { setPadding(dp(10), dp(8), dp(10), dp(8)); minHeight = dp(48) }
        W.tappable(quick) { quickSave() }
        head.addView(quick)
        // Clears only what was already read: unread notices (and the numbers on the icons) stay, so nothing is lost
        // by a slip of the finger. Grey, a gap from Simpan cepat, and read out in full.
        val clear = ptext("Hapus yang dibaca", 13f, t.textDim, bold = true, gravity = Gravity.CENTER).apply {
            setPadding(dp(10), dp(8), dp(4), dp(8)); minHeight = dp(48); contentDescription = "Hapus notifikasi yang sudah dibaca"
        }
        W.tappable(clear) {
            val n = engine.w.notes.count { it.seen }
            engine.w.notes.removeAll { it.seen }; changed(); closeShade()
            toast(if (n > 0) "$n notifikasi yang sudah dibaca dihapus" else "Belum ada notifikasi yang sudah dibaca")
        }
        head.addView(clear, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(8) })
        panel.addView(head)
        panel.addView(ptext("${com.rudi.game.story.Tanggal.now(engine.w)} · ${engine.w.slot.label} ${engine.w.clock} · ${SaveStore.money(engine.w.money)}", 13f, t.textDim), W.lp().apply { bottomMargin = dp(4) })
        // After Bab 1, a countdown to the next full moon (the night Aira's calls go through, once agreed).
        if (com.rudi.game.story.Life.bab1Done(engine.w)) com.rudi.game.story.Life.daysToFull(engine.w.day)?.let { n ->
            panel.addView(ptext(if (n == 0) "Purnama malam ini" else "Purnama $n hari lagi", 13f, t.textDim))
        }
        panel.addView(android.view.View(this), W.lp().apply { height = dp(6) })
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val notes = engine.w.notes
        if (notes.isEmpty()) list.addView(W.empty(this, "Tidak ada notifikasi."))
        // Percakapan first: each person's newest message, so a message from Aira is never under the news.
        // Percakapan: one card per person with something new (unread, or from today), newest first, their
        // messages stacked in it. What was read on an earlier day goes under Lainnya.
        val person = { n: Note -> n.app == "chat" || (n.app == "phone" && n.ref.isNotEmpty()) }
        val talk = notes.filter(person).groupBy { if (it.app == "chat") "chat:" + it.ref.ifEmpty { it.title } else "phone:" + it.ref }
            .values.filter { g -> g.any { !it.seen || it.day == engine.w.day } }
            .sortedByDescending { g -> g.maxOf { it.id } }.take(6)
        val inTalk = talk.flatten().toSet()
        val others = notes.filter { it !in inTalk }.take(25)
        fun section(name: String) = list.addView(ptext(name.uppercase(), 12f, t.textDim, bold = true).apply { letterSpacing = 0.1f; setPadding(dp(4), dp(6), 0, dp(6)) })
        if (talk.isNotEmpty()) section("Percakapan")
        for (g in talk) {
            val newest = g.maxByOrNull { it.id }!!
            val name = if (newest.app == "phone") Content.contact(newest.ref)?.name ?: newest.text.substringBefore(".") else newest.title
            val unread = g.any { !it.seen }
            val row = W.card(this, 16f)
            val top = W.row(this)
            val what = if (newest.app == "phone") "Panggilan tak terjawab" else if (g.size > 1) "${g.size} pesan" else "Pesan"
            // Their small portrait in front, as in a phone's conversation notifications.
            val ct = Content.contact(newest.ref) ?: Content.contacts.firstOrNull { it.name == name }
            top.addView(com.rudi.game.phone.Avatar(this, ct?.name ?: name, ct?.color ?: t.accent), LinearLayout.LayoutParams(dp(24), dp(24)).apply { marginEnd = dp(8) })
            top.addView(ptext("$name · $what", 12.5f, if (unread) t.accent else t.textDim, bold = true), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            top.addView(ptext("H${newest.day} ${World.clockText(newest.minutes)}", 11f, t.textDim))
            row.addView(top)
            // Up to three of their latest, oldest of them first, as in a chat.
            for (n in g.sortedByDescending { it.id }.take(3).reversed())
                row.addView(ptext(n.text, 14f, t.text).apply { maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END })
            W.tappable(row) { g.forEach { it.seen = true }; closeShade(); openApp(newest.app, newest.ref) }
            list.addView(row, W.lp().apply { bottomMargin = dp(8) })
        }
        for (n in others) {
            if (n === others.firstOrNull() && talk.isNotEmpty()) section("Lainnya")
            val app = Apps.all.firstOrNull { it.id == n.app }
            val row = W.card(this, 16f)
            val top = W.row(this)
            top.addView(ptext(noteTitle(app?.name, n.title), 12.5f, if (n.seen) t.textDim else t.accent, bold = true), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            top.addView(ptext("H${n.day} ${World.clockText(n.minutes)}", 11f, t.textDim))
            row.addView(top)
            row.addView(ptext(n.text, 14f, t.text).apply { maxLines = 2 })
            W.tappable(row) { n.seen = true; closeShade(); openApp(n.app, n.ref) }
            list.addView(row, W.lp().apply { bottomMargin = dp(8) })
        }
        panel.addView(W.scroll(this, list), LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        val wrap = FrameLayout(this).apply { setBackgroundColor(0x66000000); isClickable = true; setOnClickListener { closeShade() } }
        wrap.addView(panel, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (resources.displayMetrics.heightPixels * 0.72f).toInt(), Gravity.TOP))
        root.addView(wrap, root.indexOfChild(fade), full())
        shade = wrap
        panel.translationY = -resources.displayMetrics.heightPixels * 0.72f
        panel.animate().translationY(0f).setDuration(320).setInterpolator(DecelerateInterpolator(2f)).start()
        wrap.alpha = 0f; wrap.animate().alpha(1f).setDuration(200).start()
    }

    /**
     * Pengaturan > Muat permainan: the chosen save replaces the story in play, after a yes. The story in
     * play is kept in "Sebelum memuat", and the phone opens again with the Sebelumnya card and Urungkan.
     */
    fun loadSlot(slot: com.rudi.game.data.SaveSlot) {
        overlay.confirm("Muat simpanan ini?\n${slot.label}\nCerita yang sedang berjalan disimpan di Sebelum memuat, jadi bisa diurungkan.", "Muat") {
            GameStore.load(this, slot)
            intent.putExtra(EXTRA_RECAP, true).putExtra(EXTRA_UNDO, slot.index != SaveStore.BEFORE_LOAD)
            recreate()
        }
    }

    // ------------------------------------------------------------ export and import (Pengaturan)

    private val EXPORT = 41
    private val IMPORT = 42

    /** Ekspor simpanan: Android's own file picker asks where to keep it (no storage permission needed). */
    fun exportSaves() {
        GameStore.commit(this)
        val name = "mylife-simpanan-" + java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date()) + ".json"
        val i = android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT).addCategory(android.content.Intent.CATEGORY_OPENABLE)
            .setType("application/json").putExtra(android.content.Intent.EXTRA_TITLE, name)
        runCatching { @Suppress("DEPRECATION") startActivityForResult(i, EXPORT) }.onFailure { toast("HP ini tidak punya pemilih file") }
    }

    /** Impor simpanan: pick a file made by Ekspor; it is shown before it replaces anything. */
    fun importSaves() {
        val i = android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT).addCategory(android.content.Intent.CATEGORY_OPENABLE)
            .setType("*/*").putExtra(android.content.Intent.EXTRA_MIME_TYPES, arrayOf("application/json", "text/plain", "application/octet-stream"))
        runCatching { @Suppress("DEPRECATION") startActivityForResult(i, IMPORT) }.onFailure { toast("HP ini tidak punya pemilih file") }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        @Suppress("DEPRECATION") super.onActivityResult(requestCode, resultCode, data)
        val uri = data?.data
        if (resultCode != RESULT_OK || uri == null) return
        when (requestCode) {
            EXPORT -> {
                val ok = runCatching { contentResolver.openOutputStream(uri)?.use { it.write(com.rudi.game.data.SaveTransfer.export(this).toByteArray()) } != null }.getOrDefault(false)
                toast(if (ok) "Simpanan diekspor. Simpan file itu baik-baik." else "Simpanan gagal diekspor")
            }
            IMPORT -> {
                val text = runCatching { contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) } }.getOrNull()
                val about = text?.let { com.rudi.game.data.SaveTransfer.summary(this, it) }
                if (text == null || about == null) { toast("File ini bukan simpanan mylife"); return }
                askImport(text, about)
            }
        }
    }

    /**
     * The question before an Impor: what the file holds next to what this phone holds, whether to bring the
     * file's settings too (off: this phone keeps its own text size, contrast and sound), Timpa or Batal.
     */
    private fun askImport(text: String, about: String) {
        val t = Themes.cur.t
        val body = W.col(this)
        body.addView(ptext(about, 14.5f, t.text).apply { setLineSpacing(0f, 1.25f) })
        body.addView(ptext("Semua simpanan di HP ini diganti. Keadaan HP ini disimpan dulu, jadi bisa dikembalikan lewat Pengaturan > Kembalikan simpanan sebelum impor.", 13f, t.textDim), W.lp().apply { topMargin = dp(10) })
        var withSettings = false
        body.addView(android.widget.CheckBox(this).apply {
            this.text = "Bawa juga pengaturan dari file (ukuran teks, suara, getar)"; isChecked = false; setTextColor(t.text); textSize = 14f * Themes.cur.textScale
            setOnCheckedChangeListener { _, on -> withSettings = on }
        }, W.lp().apply { topMargin = dp(8) })
        body.addView(W.button(this, "Timpa dengan file ini") {
            overlay.pop()
            if (com.rudi.game.data.SaveTransfer.import(this, text, withSettings)) {
                com.rudi.game.ui.TextLook.load(this); Themes.load(this)
                intent.putExtra(EXTRA_RECAP, true).putExtra(EXTRA_UNDO, false)
                recreate()
            } else toast("Simpanan gagal diimpor")
        }, W.lp().apply { topMargin = dp(12) })
        body.addView(W.button(this, "Batal", filled = false) { overlay.pop() }, W.lp().apply { topMargin = dp(6) })
        overlay.push(overlay.panel("Impor simpanan", body), fullHeight = false)
    }

    /** Pengaturan > Kembalikan simpanan sebelum impor. */
    fun undoImport() {
        overlay.confirm("Kembalikan simpanan dan pengaturan seperti sebelum impor terakhir?", "Kembalikan") {
            if (com.rudi.game.data.SaveTransfer.restoreBackup(this)) {
                com.rudi.game.ui.TextLook.load(this); Themes.load(this)
                intent.putExtra(EXTRA_RECAP, true).putExtra(EXTRA_UNDO, false)
                recreate()
            } else toast("Cadangan sebelum impor tidak ada")
        }
    }

    /** Save to the autosave slot right now. */
    private fun quickSave() {
        SaveStore(this).put(SaveStore.AUTOSAVE, engine.w)
        GameStore.commit(this)
        sfx(Sfx.SUCCESS)
        toast("Tersimpan. Bisa dimuat lewat Pengaturan > Muat permainan > Simpan otomatis.")
    }

    /** Before a choice that changes how someone feels, keep a copy so the player can go back. */
    fun saveBeforeChoice() { SaveStore(this).put(SaveStore.AUTOSAVE, engine.w) }

    private fun closeShade() {
        val s = shade ?: return
        shade = null
        s.animate().alpha(0f).setDuration(200).withEndAction { root.removeView(s) }.start()
        engine.w.notes.forEach { it.seen = true }
        GameStore.commit(this)
        status.invalidate()
    }

    // ------------------------------------------------------------------ ending

    private fun showEnding() {
        endingShown = true
        busy = true
        val e = engine
        val end = Content.endings.first { it.id == e.w.ending }
        val view = FrameLayout(this).apply { setBackgroundColor(0xFF07060F.toInt()); isClickable = true; alpha = 0f }
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL; setPadding(dp(24), dp(70), dp(24), dp(40)) }
        col.addView(CgView(this, end.cg, false).apply { ratio = 1.25f })
        col.addView(ptext("AKHIR BAB 1", 13f, 0xFFFFD696.toInt(), bold = true, gravity = Gravity.CENTER).apply { letterSpacing = 0.3f }, W.lp().apply { topMargin = dp(20) })
        col.addView(ptext(end.title, 32f, 0xFFFFF8EC.toInt(), bold = true, gravity = Gravity.CENTER).apply { typeface = com.rudi.game.ui.Fonts.title }, W.lp().apply { topMargin = dp(6) })
        col.addView(ptext(end.text, 16f, 0xCCFFFFFF.toInt(), gravity = Gravity.CENTER).apply { setLineSpacing(0f, 1.35f) }, W.lp().apply { topMargin = dp(12) })
        // The way out stays in view, right under the ending text.
        val buttons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        // Bab 1 is over, life is not: the main way on.
        col.addView(pillButton("Lanjutkan hidup: Bab 2", filled = true) {
            view.animate().alpha(0f).setDuration(300).withEndAction {
                root.removeView(view); busy = false; endingShown = false
                com.rudi.game.story.Life.goOn(engine); changed(); refreshHome(); homeMusic()
                toast("Bab 2: Setelah festival · ${com.rudi.game.story.Tanggal.label(engine.w.day)}")
            }.start()
        }, W.lp().apply { topMargin = dp(20) })
        buttons.addView(pillButton("Peta Pilihan") {
            view.animate().alpha(0f).setDuration(300).withEndAction { root.removeView(view); busy = false; openChoiceMap() }.start()
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(6) })
        buttons.addView(pillButton("Menu utama") { leave() }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(6) })
        col.addView(buttons, W.lp().apply { topMargin = dp(10) })
        val epi = Content.epilogue(e.w)
        if (epi.isNotEmpty()) {
            col.addView(ptext("EPILOG", 12f, 0xFFFFD696.toInt(), bold = true, gravity = Gravity.CENTER).apply { letterSpacing = 0.25f }, W.lp().apply { topMargin = dp(26) })
            for (line in epi) {
                // "Bima: ..." shows the name in bold; lines read left-aligned.
                // The name is found in the raw line; the line is shown fitted to the player (Aira may read Arya).
                val name = Content.contacts.firstOrNull { line.startsWith(it.name) || line.startsWith("Pak " + it.name) }
                val span = android.text.SpannableString(com.rudi.game.story.Persona.text(line))
                if (name != null) {
                    val shown = com.rudi.game.story.Persona.text(name.name).length
                    val n = minOf(span.length, if (line.startsWith(name.name)) shown else "Pak ".length + shown)
                    span.setSpan(android.text.style.StyleSpan(android.graphics.Typeface.BOLD), 0, n, 0)
                    span.setSpan(android.text.style.ForegroundColorSpan(0xFFFFF8EC.toInt()), 0, n, 0)
                }
                col.addView(ptext("", 14.5f, 0xC8FFFFFF.toInt()).apply { text = span; setLineSpacing(0f, 1.25f) }, W.lp().apply { topMargin = dp(8) })
            }
        }
        // All four endings: found ones by name, the rest as a silhouette with a soft clue.
        val store = SaveStore(this)
        val seen = Content.endings.count { store.endingSeen(it.id) }
        col.addView(ptext("AKHIR BAB 1 DITEMUKAN · $seen / ${Content.endings.size}", 12f, 0xFFFFD696.toInt(), bold = true, gravity = Gravity.CENTER).apply { letterSpacing = 0.2f }, W.lp().apply { topMargin = dp(26) })
        for (en in Content.endings) {
            val found = store.endingSeen(en.id)
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                background = roundRect(if (en.id == end.id) 0x26FFD696 else 0x14FFFFFF, dpf(16), if (en.id == end.id) 0x88FFD696.toInt() else 0x22FFFFFF, dp(1))
                setPadding(dp(10), dp(10), dp(14), dp(10))
            }
            val thumb = CgView(this, en.cg, !found).apply { ratio = 1f }
            row.addView(thumb, LinearLayout.LayoutParams(dp(56), dp(56)))
            val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            texts.addView(ptext(if (found) en.title else "???", 15f, if (found) 0xFFFFF8EC.toInt() else 0x99FFFFFF.toInt(), bold = true))
            texts.addView(ptext(if (found) (if (en.id == end.id) "Akhir yang baru kamu capai" else "Sudah ditemukan") else en.hint, 13f, 0xA6FFFFFF.toInt()))
            row.addView(texts, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(12) })
            col.addView(row, W.lp().apply { topMargin = dp(8) })
        }
        view.addView(W.scroll(this, col))
        root.addView(view, root.indexOfChild(fade), full())
        view.animate().alpha(1f).setDuration(1200).start()
        sfx(Sfx.SUCCESS)
        Audio.play("lentera")
    }

    // ------------------------------------------------------------ intro & life

    /**
     * The guide. With no argument: the three first cards (first time the phone opens). From Pengaturan
     * ([all]): every card, the small first-time ones too. With [only]: one small first-time card.
     */
    fun showTips(all: Boolean = false, only: com.rudi.game.story.Panduan.Guide? = null) {
        val t = Themes.cur.t
        val tips = (if (only != null) listOf(only) else if (all) com.rudi.game.story.Panduan.all else com.rudi.game.story.Panduan.intro).map { it.title to it.body }
        guideOpen = true
        var i = 0
        val wrap = FrameLayout(this).apply { setBackgroundColor(0xAA05030C.toInt()); isClickable = true; alpha = 0f }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundRect(t.surface, dpf(24)); setPadding(dp(22), dp(22), dp(22), dp(18)); elevation = dpf(12)
        }
        val step = ptext("", 12f, W.ink(t.accent), bold = true)
        val title = ptext("", 20f, t.text, bold = true)
        val body = ptext("", 15f, t.text).apply { setLineSpacing(0f, 1.3f) }
        card.addView(step); card.addView(title, W.lp().apply { topMargin = dp(6) }); card.addView(body, W.lp().apply { topMargin = dp(8) })
        val row = W.row(this).apply { setPadding(0, dp(18), 0, 0) }
        val skip = W.button(this, "Lewati", filled = false) {}
        val next = W.button(this, "Lanjut") {}
        row.addView(skip, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(6) })
        row.addView(next, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(6) })
        card.addView(row)
        fun close() {
            if (only == null && !all) GameSettings(this).tipsShown = true
            if (only != null) GameSettings(this).let { it.guidesSeen = it.guidesSeen + only.key }
            wrap.animate().alpha(0f).setDuration(200).withEndAction { root.removeView(wrap); guideOpen = false }.start()
        }
        if (only != null) skip.visibility = View.GONE
        fun show() {
            val (a, b) = tips[i]
            step.text = if (only != null) "PANDUAN BARU" else "PANDUAN ${i + 1} / ${tips.size}"; title.text = a; body.text = b
            next.text = if (only != null) "Mengerti" else if (i == tips.lastIndex) (if (all) "Selesai" else "Mulai") else "Lanjut"
            card.alpha = 0f; card.translationY = dpf(16); card.animate().alpha(1f).translationY(0f).setDuration(250).start()
        }
        skip.setOnClickListener { close() }
        next.setOnClickListener { if (i < tips.lastIndex) { i++; show() } else close() }
        wrap.addView(card, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER).apply { setMargins(dp(24), 0, dp(24), 0) })
        root.addView(wrap, root.indexOfChild(fade), full())
        wrap.animate().alpha(1f).setDuration(250).start()
        show()
    }

    /** "Akhir Hari N": what changed today, then sleep. */
    fun showDaySummary(onSleep: () -> Unit) {
        val t = Themes.cur.t
        val parts = com.rudi.game.story.DaySummary.parts(engine)
        val warnings = com.rudi.game.story.DaySummary.warnings(engine)
        val wrap = FrameLayout(this).apply { setBackgroundColor(0xCC05030C.toInt()); isClickable = true; alpha = 0f }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundRect(t.surface, dpf(24)); setPadding(dp(22), dp(22), dp(22), dp(18)); elevation = dpf(12)
        }
        card.addView(ptext("AKHIR HARI ${engine.w.day}", 12f, W.ink(t.accent), bold = true).apply { letterSpacing = 0.2f })
        card.addView(ptext("Yang terjadi hari ini", 20f, t.text, bold = true), W.lp().apply { topMargin = dp(6) })
        holdBanners = true
        fun close(after: () -> Unit) { wrap.animate().alpha(0f).setDuration(200).withEndAction { root.removeView(wrap); holdBanners = false; after(); showNextBanner() }.start() }
        // Fixed parts, each with a small coloured mark: people, work and money, body, routes.
        val marks = mapOf("Orang" to 0xFFE8739A.toInt(), "Kerja dan uang" to Apps.PAY.color, "Tubuh" to 0xFF3CAA78.toInt(), "Rute" to Apps.ROUTE.color)
        for (p in parts) {
            val head = W.row(this).apply { setPadding(0, dp(12), 0, 0) }
            head.addView(View(this).apply { background = roundRect(marks[p.title] ?: t.accent, dpf(5)) }, LinearLayout.LayoutParams(dp(10), dp(10)).apply { marginEnd = dp(8) })
            head.addView(ptext(p.title.uppercase(), 11.5f, t.textDim, bold = true).apply { letterSpacing = 0.12f })
            card.addView(head)
            for (l in p.lines) card.addView(ptext(l, 15f, t.text).apply { setLineSpacing(0f, 1.25f) }, W.lp().apply { topMargin = dp(4) })
        }
        com.rudi.game.story.DaySummary.tomorrow(engine)?.let { card.addView(ptext(it, 14f, t.textDim), W.lp().apply { topMargin = dp(12) }) }
        // What sleeping now would cost, in amber, each with a way to act on it first.
        for (wn in warnings) {
            val box = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = roundRect((0xFFD98A00.toInt() and 0x00FFFFFF) or 0x22000000, dpf(14), 0xFFD98A00.toInt(), dp(1))
                setPadding(dp(12), dp(10), dp(12), dp(10))
            }
            box.addView(ptext(wn.text, 14f, t.text))
            box.addView(W.button(this, wn.action, filled = false, color = 0xFFD98A00.toInt()) {
                close { if (wn.open == "needs") com.rudi.game.phone.NeedsCard.open(this) else openApp(wn.open.substringBefore(":"), wn.open.substringAfter(":", "")) }
            }.apply { textSize = 13f * com.rudi.game.phone.Themes.cur.textScale; setPadding(dp(14), dp(6), dp(14), dp(6)); minHeight = dp(40) }, W.lp(ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(6) })
            card.addView(box, W.lp().apply { topMargin = dp(12) })
        }
        val row = W.row(this).apply { setPadding(0, dp(18), 0, 0) }
        row.addView(W.button(this, "Nanti dulu", filled = false) { close {} }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(6) })
        row.addView(W.button(this, "Tidur") { close(onSleep) }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(6) })
        card.addView(row)
        wrap.addView(W.scroll(this, card).apply { isFillViewport = false }, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER).apply { setMargins(dp(24), dp(60), dp(24), dp(40)) })
        root.addView(wrap, root.indexOfChild(fade), full())
        wrap.animate().alpha(1f).setDuration(250).start()
    }

    /** "Sebelumnya di mylife": a short reminder when coming back to a saved game. */
    fun showRecap() {
        val t = Themes.cur.t
        val lines = com.rudi.game.story.Recap.lines(engine)
        val wrap = FrameLayout(this).apply { setBackgroundColor(0xAA05030C.toInt()); isClickable = true; alpha = 0f }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundRect(t.surface, dpf(24)); setPadding(dp(22), dp(22), dp(22), dp(18)); elevation = dpf(12)
        }
        card.addView(ptext("SEBELUMNYA DI MYLIFE", 12f, W.ink(t.accent), bold = true).apply { letterSpacing = 0.15f })
        holdBanners = true
        fun close(after: () -> Unit = {}) { wrap.animate().alpha(0f).setDuration(200).withEndAction { root.removeView(wrap); holdBanners = false; after(); showNextBanner() }.start() }
        for ((i, l) in lines.withIndex()) {
            val line = ptext(l, if (i == 0) 17f else 15f, t.text, bold = i == 0).apply { setLineSpacing(0f, 1.25f) }
            // "Menunggumu" opens what waits: the chats, or the body card when a bar is low.
            if (l.startsWith("Menunggumu")) {
                line.setTextColor(W.ink(t.accent)); line.text = "$l  ›"
                W.tappable(line) { close { if (l.contains("chat")) openApp("chat") else if (l.contains("telepon")) openApp("phone") else if (l.contains("surel")) openApp("mail") else com.rudi.game.phone.NeedsCard.open(this) } }
            }
            card.addView(line, W.lp().apply { topMargin = dp(if (i == 0) 8 else 10) })
        }
        card.addView(W.button(this, "Lanjutkan cerita") { close() }, W.lp().apply { topMargin = dp(18) })
        // Just loaded: one tap takes the player back to the story they were in (kept in Sebelum memuat).
        val before = SaveStore(this).get(SaveStore.BEFORE_LOAD)
        if (intent.getBooleanExtra(EXTRA_UNDO, false) && before != null) {
            card.addView(W.button(this, "Urungkan muat", filled = false) {
                close {
                    GameStore.load(this, before)
                    intent.putExtra(EXTRA_RECAP, false).putExtra(EXTRA_UNDO, false)
                    recreate()
                }
            }, W.lp().apply { topMargin = dp(8) })
            card.addView(ptext("Kembali ke cerita sebelum memuat: ${before.label}", 12.5f, t.textDim, gravity = Gravity.CENTER), W.lp().apply { topMargin = dp(6) })
        }
        wrap.addView(card, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER).apply { setMargins(dp(24), 0, dp(24), 0) })
        wrap.setOnClickListener { close() }
        root.addView(wrap, root.indexOfChild(fade), full())
        wrap.animate().alpha(1f).setDuration(250).start()
    }

    private fun intro() {
        if (!GameSettings(this).tipsShown && intent.getStringExtra(DebugShots.EXTRA).isNullOrEmpty()) root.postDelayed({ showTips() }, 900)
        else if (intent.getBooleanExtra(EXTRA_RECAP, false) && engine.w.ending == null) root.postDelayed({ showRecap() }, 700)
        fade.animate().alpha(0f).setDuration(600).start()
        clock.scaleX = 0.6f; clock.scaleY = 0.6f; clock.alpha = 0f
        clock.animate().scaleX(1f).scaleY(1f).alpha(1f).setStartDelay(150).setDuration(500).setInterpolator(OvershootInterpolator(1.4f)).start()
        icons.forEachIndexed { i, ic ->
            ic.alpha = 0f; ic.scaleX = 0.5f; ic.scaleY = 0.5f
            ic.animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(200L + i * 35L).setDuration(380).setInterpolator(OvershootInterpolator(1.6f)).start()
        }
        hint.alpha = 0f; hint.animate().alpha(1f).setStartDelay(700).setDuration(500).start()
        root.postDelayed({
            // On opening the phone, sum up what's new in one banner instead of replaying each one.
            val unseen = engine.w.notes.filter { !it.seen }
            if (unseen.size == 1) bannerQueue += unseen[0]
            // A tap opens the list of all of them (not just the newest), so none is missed.
            else if (unseen.size > 1) bannerQueue += Note(0, "summary", "${unseen.size} notifikasi baru", summaryLines(unseen), "", 0, 0)
            changed()
        }, 1300)
    }

    private fun leave() {
        SaveStore(this).put(SaveStore.AUTOSAVE, engine.w)
        GameStore.commit(this)
        fade.animate().alpha(1f).setDuration(400).withEndAction {
            finish()
            @Suppress("DEPRECATION")
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }.start()
    }

    private var dumpReceiver: android.content.BroadcastReceiver? = null

    /**
     * The home screen under an open app is not seen: stop drawing its wallpaper, rain and clock every frame
     * (the phone stays cool and the app in front stays smooth); start again when home shows.
     */
    private fun homeHidden(hidden: Boolean) {
        val on = !hidden && hasWindowFocusOrResumed()
        (wallpaper as? SkyView)?.running = on
        (wallpaper as? WallpaperView)?.running = on
        rain?.running = on
        clock.animating = on && GameSettings(this).backgroundMotion; clock.invalidate()
    }
    private var resumed = false
    private fun hasWindowFocusOrResumed() = resumed

    override fun onResume() {
        super.onResume()
        resumed = true
        resumedAt = android.os.SystemClock.elapsedRealtime()
        dumpReceiver = DebugShots.listen(this)
        val motion = GameSettings(this).backgroundMotion
        (wallpaper as? SkyView)?.motion = motion
        (wallpaper as? WallpaperView)?.motion = motion
        homeHidden(!nav.isHome || inScene)
        Audio.foreground = true
        if (Audio.current == null || !inScene) homeMusic() else Audio.resume()
        if (!Audio.playing) Audio.resume()
        Audio.refreshVolume()
    }

    override fun onDestroy() {
        if (CallFlow.onScreen != null) CallFlow.onScreen = null
        if (isFinishing) com.rudi.game.audio.Narrator.shutdown()
        super.onDestroy()
    }

    /** Android wants memory back: let go of cached pictures (they load again when shown). */
    override fun onTrimMemory(level: Int) { super.onTrimMemory(level); com.rudi.game.art.Art.trim(level) }

    override fun onPause() {
        resumed = false
        // A ringing call's vibration stops with the game in the background (its ring is quiet there too).
        runCatching { (getSystemService(VIBRATOR_SERVICE) as? android.os.Vibrator)?.cancel() }
        com.rudi.game.phone.CallFlow.buzzing = false
        DebugShots.stop(this, dumpReceiver); dumpReceiver = null
        (wallpaper as? SkyView)?.running = false
        (wallpaper as? WallpaperView)?.running = false
        rain?.running = false
        if (resumedAt > 0) { engine.w.playMs += android.os.SystemClock.elapsedRealtime() - resumedAt; resumedAt = 0 }
        // In the middle of a scene the saves keep the moment before it, so a scene Android cuts off plays again whole.
        val start = sceneStart
        if (start != null) {
            SaveStore(this).put(SaveStore.AUTOSAVE, World.fromJson(start))
            GameStore.saveSceneStart(this, start)
        } else {
            SaveStore(this).put(SaveStore.AUTOSAVE, engine.w)
            GameStore.commit(this)
        }
        Audio.foreground = false
        Audio.pause()
        // "Bacakan teks cerita" stops reading the moment the game leaves the screen.
        com.rudi.game.audio.Narrator.stop()
        super.onPause()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) goImmersive()
    }

    @SuppressLint("GestureBackNavigation")
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() { handleBack() }

    /** Back, from the key or the gesture: Android 13 and later through [backCallback], older ones through onBackPressed. */
    private fun handleBack() {
        when {
            shade != null -> closeShade()
            com.rudi.game.phone.CallFlow.hangUp?.invoke() == true -> Unit
            overlay.pop() -> Unit
            busy -> Unit
            nav.userBack() -> Unit
            else -> overlay.confirm("Kembali ke menu utama?\nProgres disimpan otomatis.", "Kembali") { leave() }
        }
    }

    // ------------------------------------------------------------ debug shots

    /** Debug builds only: open a screen so CI can photograph it. */
    private fun runShot(shot: String) {
        val parts = shot.split(":").filter { it.isNotEmpty() }
        root.postDelayed({
            when (parts.firstOrNull()) {
                null -> Unit
                "shade" -> openShade()
                "scene" -> {
                    val s = (Content.scenes + Content.moreScenes).first { it.id == parts.getOrNull(1) }
                    // A fresh game moved to the scene's own day and time, so the label reads true.
                    GameStore.newGame(this)
                    engine.w.day = s.cond.dayFrom
                    s.cond.slots.minByOrNull { it.ordinal }?.let { engine.w.minutes = it.start + 30 }
                    // A scene with its own hours (a morning ceremony) is shown inside them.
                    if (s.cond.from > 0) engine.w.minutes = s.cond.from + 60
                    engine.w.location = s.cond.at ?: "rumah"
                    // The day's own weather, so a rainy-day scene shows its rain.
                    if (Content.weatherOn(engine.w.day).kind == "hujan") engine.w.flags += "hujan"
                    playScene(s.title, com.rudi.game.story.Content.backdrop(s.id, engine.w.location), s.lines) {}
                }
                "call" -> Content.calls.firstOrNull { it.contact == parts.getOrNull(1) }?.let { CallFlow(this).incoming(it, root) }
                "search" -> openSearch()
                "route" -> {
                    // Two days played the Bima way, so the routes show done, next and hidden steps.
                    GameStore.newGame(this)
                    com.rudi.game.story.AutoPlay.run(engine, "bima", days = 2)
                    changed()
                    openApp("route")
                }
                "tips" -> showTips()
                "tema" -> {
                    // Pengaturan > Tema HP: the preview of another theme before it is put on.
                    openApp("settings")
                    root.postDelayed({ SettingsApp(this, onLook = { relook() }, onQuit = {}).previewThemeById(parts.getOrNull(1)?.toIntOrNull() ?: 3) }, 400)
                }
                "panduan" -> {
                    // A small first-time guide card on the home screen.
                    com.rudi.game.story.Panduan.firsts.firstOrNull { it.key == parts.getOrNull(1) }?.let { g -> root.postDelayed({ showTips(only = g) }, 400) }
                }
                "play" -> {
                    // A whole week played by the engine on the device, then its ending screen.
                    GameStore.newGame(this)
                    com.rudi.game.story.AutoPlay.run(engine, parts.getOrNull(1) ?: "susul")
                    changed()
                }
                "chatphoto" -> {
                    // A photo of the hill sent to Aira, and her answer.
                    GameStore.newGame(this)
                    val e = engine
                    e.reply(e.pendingReply("aira")!!, 0)
                    e.w.location = "bukit"
                    val ph = e.takePhoto()
                    e.sendPhoto("aira", ph.id)
                    openApp("chat", "aira")
                }
                "profile" -> {
                    GameStore.newGame(this)
                    val who = Content.contact(parts.getOrNull(1) ?: "aira") ?: Content.contact("aira")!!
                    openApp("chat", who.id)
                    root.postDelayed({ nav.openPage(com.rudi.game.phone.ProfilePage(this, who).build()) }, 900)
                }
                "fresh" -> { GameStore.newGame(this); refreshHome() }   // the home screen at the very start
                "played" -> {
                    // played:<day>[@<hour>]:<app>[:<ref>]: a game played the "janji" way up to that day (and hour),
                    // so chats, groups and calls show as the story has them by then.
                    GameStore.newGame(this)
                    val e = engine
                    val (dayText, hourText) = (parts.getOrNull(1) ?: "2").split("@").let { it[0] to it.getOrNull(1) }
                    val day = dayText.toIntOrNull() ?: 2
                    if (hourText == null) com.rudi.game.story.AutoPlay.run(e, "janji", day)
                    else {
                        com.rudi.game.story.AutoPlay.run(e, "janji", day - 1)
                        e.sleep()
                        // Up to just before the hour, then the last minutes untouched: a call the story
                        // waits for at that hour is still waiting (the lit phone, the Saran card).
                        com.rudi.game.story.AutoPlay.passTo(e, (hourText.toIntOrNull() ?: 12) * 60 - 10)
                        e.advance(15)
                    }
                    for (t in Content.threads) e.markRead(t.id)   // the chats show whole, not bubble by bubble
                    e.takeNotices()
                    refreshHome()
                    parts.getOrNull(2)?.let { openApp(it, parts.getOrNull(3) ?: "") }
                }
                "life", "ramadan" -> {
                    // life:<day>:<hhmm>:<place>:<what>[:<ref>] after Bab 1, or ramadan:<n>:... on the first Ramadan's
                    // day n. <what> is an app, "home", or "scene" with <ref> a scene id that the Ramadan's start completes.
                    GameStore.newGame(this)
                    val e = engine
                    com.rudi.game.story.AutoPlay.run(e, "janji")
                    com.rudi.game.story.Life.goOn(e)
                    val r = com.rudi.game.story.Tanggal.ramadans[0]
                    val n = parts.getOrNull(1)?.toIntOrNull() ?: 0
                    e.w.day = if (parts[0] == "ramadan") r.start + n
                        // life:kelas:...: the first class day after Bab 1, for the Saran card's lecture line.
                        else if (parts.getOrNull(1) == "kelas") (World.LAST_DAY + 1..400).first { com.rudi.game.story.Campus.courseOn(it) != null }
                        else maxOf(n, World.LAST_DAY + 1)
                    val hhmm = parts.getOrNull(2)?.toIntOrNull() ?: 900
                    e.w.minutes = hhmm / 100 * 60 + hhmm % 100
                    for (p in Content.places) e.w.unlocked += "place:" + p.id
                    for (a in Apps.all) e.w.unlocked += "app:" + a.id
                    e.w.location = parts.getOrNull(3) ?: "rumah"
                    e.w.money = maxOf(e.w.money, 500_000)
                    e.refresh()
                    for (call in Content.calls.filter { it.incoming && it.cond.ok(e.w) }) e.w.doneEvents += call.id
                    for (t in Content.threads) e.markRead(t.id)
                    e.takeNotices()
                    // Months of notices from the story so far are old news here; the picture shows the screen, not a banner over it.
                    e.w.notes.forEach { it.seen = true }
                    refreshHome()
                    when (val what = parts.getOrNull(4) ?: "home") {
                        "home" -> {}
                        "scene" -> {
                            val id = (parts.getOrNull(5) ?: "bukber") + "_" + r.start
                            (Content.scenes + Content.moreScenes).firstOrNull { it.id == id }?.let { s ->
                                playScene(s.title, Content.backdrop(s.id, e.w.location), s.lines) {}
                            }
                        }
                        else -> openApp(what, parts.getOrNull(5) ?: "")
                    }
                }
                "at" -> {
                    // Standing at a place at a given hour, with the camera open: shows its background.
                    GameStore.newGame(this)
                    engine.w.location = parts.getOrNull(1) ?: "rumah"
                    engine.w.minutes = (parts.getOrNull(2)?.toIntOrNull() ?: 17) * 60
                    if (parts.getOrNull(3) == "hujan") engine.w.flags += "hujan"   // a rainy day
                    refreshHome()
                    openApp("camera", "")
                }
                "town" -> {
                    // A game with the whole town known, for screenshots of the map, shops and bag.
                    GameStore.newGame(this)
                    val e = engine
                    for (p in Content.places) e.w.unlocked += "place:" + p.id
                    for (a in Apps.all) e.w.unlocked += "app:" + a.id
                    e.w.unlocked += setOf("app:bag", "shop:gadgetku")
                    e.w.bag["pizza"] = 1; e.w.bag["bunga"] = 1; e.w.bag["konsol"] = 1
                    e.w.points = 42
                    e.advance(4 * 60)
                    // A call ringing over the app would hide it in the picture: the day's calls count as taken,
                    // and the notices of four hours are cleared.
                    for (call in Content.calls.filter { it.incoming && it.cond.ok(e.w) }) e.w.doneEvents += call.id
                    e.takeNotices()
                    refreshHome()
                    when (val what = parts.getOrNull(1) ?: "map") {
                        "needs" -> NeedsCard.open(this)
                        "home" -> {}
                        else -> openApp(what, parts.getOrNull(2) ?: "")
                    }
                }
                "daysum" -> {
                    // Day 2 played the Dita way, then the summary before sleeping.
                    GameStore.newGame(this)
                    val e = engine
                    e.sleep()
                    e.w.choices["dita_2f"] = 0; e.w.flags += setOf("bantu_dita", "batal_futsal", "presentasi")
                    e.w.vars["dita"] = 1; e.w.vars["bima"] = 0; e.w.startVars["bima"] = 1
                    e.pay(80_000, "Gaji: Presentasi bersama Dita")
                    e.advance(13 * 60)
                    showDaySummary {}
                }
                "recap" -> {
                    // A sample game on day 3 for the screenshot.
                    GameStore.newGame(this)
                    val e = engine
                    e.w.choices["aira_1"] = 0
                    e.w.picked += "Diam dan menggenggam tangannya"
                    e.w.doneEvents += "bukit_1"
                    repeat(2) { e.sleep() }
                    e.advance(7 * 60)
                    showRecap()
                }
                "tour" -> {
                    // For the old-phone test: every place at noon and at night in one run of the app (so pictures
                    // pile up as in a long game), then Galeri with every memory.
                    GameStore.newGame(this)
                    val store = SaveStore(this)
                    for (i in 0 until SaveStore.GALLERY_SIZE) store.unlock(i)
                    val stops = Content.places.flatMap { p -> listOf(p.id to 12, p.id to 20) }
                    stops.forEachIndexed { i, (place, hour) ->
                        root.postDelayed({
                            nav.home(); engine.w.location = place; engine.w.minutes = hour * 60; refreshHome(); openApp("camera", "")
                        }, 600L + i * 1200L)
                    }
                    root.postDelayed({ nav.home(); openApp("gallery") }, 600L + stops.size * 1200L)
                }
                "cgs" -> {
                    val store = SaveStore(this)
                    for (i in 0 until SaveStore.GALLERY_SIZE) store.unlock(i)
                    openApp("gallery")
                }
                "choices" -> {
                    // Pretend an earlier game found the first branch of every decision.
                    val store = SaveStore(this)
                    store.recordEnding("janji")
                    store.markFound(com.rudi.game.story.ChoiceMap.forks.map { it.branches.first().key })
                    openChoiceMap()
                }
                "ending" -> {
                    val w = engine.w
                    w.vars["bima"] = 3; w.vars["dita"] = 2; w.flags += "laporan"; w.vars["ibu"] = 1
                    w.ending = parts.getOrNull(1) ?: "susul"
                    showEnding()
                }
                else -> {
                    // A screenshot of an app the story opens later: open it in this game first.
                    if (parts[0] in Unlocks.lockedApps) engine.w.unlocked += "app:" + parts[0]
                    if (parts[0] == "chat" && parts.size > 1) engine.w.unlocked += "contact:" + parts[1]
                    refreshHome()
                    openApp(parts[0], parts.getOrNull(1) ?: "")
                }
            }
        }, 1600)
    }
}
