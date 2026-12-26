package com.rudi.game

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.rudi.game.data.GameSettings
import com.rudi.game.data.GameStore
import com.rudi.game.audio.Audio
import com.rudi.game.screens.SaveLoadPanel
import com.rudi.game.screens.SettingsPanel
import com.rudi.game.ui.Fonts
import com.rudi.game.ui.MenuButton
import com.rudi.game.ui.Ornament
import com.rudi.game.ui.OverlayHost
import com.rudi.game.ui.Palette
import com.rudi.game.ui.SkyView
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.goImmersive
import com.rudi.game.ui.keepClearOfSystemBars
import com.rudi.game.ui.label

/**
 * The title screen. It opens on a splash ("tap to start"); a tap slides the
 * title up and brings in the main menu buttons one by one.
 */
class MainActivity : Activity() {

    private enum class State { SPLASH, MENU }

    private var state = State.SPLASH
    private lateinit var root: FrameLayout
    private lateinit var sky: SkyView
    private lateinit var titleBlock: LinearLayout
    private lateinit var ornament: Ornament
    private lateinit var subtitle: TextView
    private lateinit var prompt: TextView
    private lateinit var footer: FrameLayout
    private lateinit var fade: View
    private lateinit var host: OverlayHost
    private lateinit var continueButton: MenuButton
    private val buttons = ArrayList<MenuButton>()
    private var promptPulse: ObjectAnimator? = null
    private var titleFloat: ObjectAnimator? = null
    private var introStarted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 16 (target 36) no longer calls onBackPressed: Back goes through this callback from Android 13 on.
        if (android.os.Build.VERSION.SDK_INT >= 33) onBackInvokedDispatcher.registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT) { handleBack() }
        com.rudi.game.ui.TextLook.load(this)
        root = FrameLayout(this)
        host = OverlayHost(root)
        sky = SkyView(this).apply { motion = GameSettings(this@MainActivity).backgroundMotion }
        root.addView(sky, matchParent())

        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(30), 0, dp(30), 0)
        }
        column.addView(View(this), LinearLayout.LayoutParams(1, 0, 0.55f))
        titleBlock = buildTitle()
        column.addView(titleBlock, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        column.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
        column.addView(buildMenu(), LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        footer = buildFooter()
        column.addView(footer, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)))
        root.addView(column, matchParent())

        prompt = label("Ketuk layar untuk mulai", 17f, Palette.TEXT, Fonts.medium, Gravity.CENTER).apply {
            setShadowLayer(dpf(8), 0f, 0f, 0xCCFFC896.toInt())
            background = com.rudi.game.ui.roundRect(0x661A1030, dpf(22), 0x55FFD696, dp(1))
            setPadding(dp(22), dp(10), dp(22), dp(10))
            alpha = 0f
        }
        root.addView(prompt, FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply { bottomMargin = dp(230) })

        fade = View(this).apply { setBackgroundColor(0xFF000000.toInt()) }
        root.addView(fade, matchParent())

        root.setOnClickListener { if (state == State.SPLASH) enterMenu() }
        setContentView(root)
        keepClearOfSystemBars(root)
        // Rebuilt for a new text size: straight back to the menu with Pengaturan open where it was.
        if (SettingsPanel.reopenAt >= 0) root.post { startIntro(); enterMenu(); root.postDelayed({ openSettings() }, 450) }
        else root.post { startIntro() }
        intent.getStringExtra(DebugShots.EXTRA)?.let { if (DebugShots.allowed(this)) runShot(it) }
    }

    /** Debug builds only: jump straight to a screen so CI can photograph it. */
    private fun runShot(shot: String) {
        val parts = shot.split(":")
        when (parts[0]) {
            "menu" -> {
                root.postDelayed({ enterMenu() }, 400)
                when (parts.getOrNull(1)) {
                    "settings" -> root.postDelayed({ SettingsPanel.open(host, this) { } }, 1800)
                    "load" -> root.postDelayed({ SaveLoadPanel.open(host, this, saving = false) }, 1800)
                    // menu:create, or menu:create:P with Perempuan chosen.
                    "create" -> root.postDelayed({ createCharacter(parts.getOrNull(2) ?: com.rudi.game.story.Persona.MALE) }, 1800)
                }
            }
            "phone" -> {
                // --es player P photographs the story as a perempuan player; without it the default player.
                val player = intent.getStringExtra("player") ?: com.rudi.game.story.Persona.MALE
                if (!GameStore.started(this) || GameStore.engine(this).w.playerGender != player) GameStore.newGame(this, "", player)
                startActivity(Intent(this, PhoneActivity::class.java)
                    .putExtra(DebugShots.EXTRA, parts.drop(1).joinToString(":"))
                    .putExtra("theme", intent.getIntExtra("theme", -1))
                    .putExtra("clock", intent.getIntExtra("clock", -1))
                    .putExtra("look", intent.getIntExtra("look", -1)))
            }
        }
    }

    private fun matchParent() = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)

    private fun buildTitle(): LinearLayout {
        val block = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val title = com.rudi.game.ui.ShimmerTitle(this, getString(R.string.game_title))
        block.addView(title)
        ornament = Ornament(this)
        block.addView(ornament, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(4) })
        subtitle = label("CERITA HIDUPMU SENDIRI", 13f, 0xDCFFECDC.toInt(), Fonts.medium, Gravity.CENTER).apply { letterSpacing = 0.25f }
        block.addView(subtitle, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(10) })
        return block
    }

    private fun buildMenu(): LinearLayout {
        // A soft dark panel behind the buttons keeps them clear of the city skyline.
        val menu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0x00100A1E, 0x8C100A1E.toInt(), 0xB3100A1E.toInt()),
            ).apply { cornerRadius = dpf(28) }
            setPadding(dp(10), dp(14), dp(10), dp(6))
        }
        fun add(text: String, action: () -> Unit): MenuButton {
            val b = MenuButton(this, text)
            b.setOnClickListener { if (state == State.MENU && host.isEmpty) action() }
            b.alpha = 0f
            b.visibility = View.INVISIBLE // so splash taps reach the screen behind
            menu.addView(b, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(9) })
            buttons += b
            return b
        }
        add("Mulai Baru") { newGame() }
        // Back within the hour: straight in. After longer, the "Sebelumnya" card helps you pick up the thread.
        continueButton = add("Lanjutkan") { startPhone(recap = GameStore.awayMillis(this) > 60 * 60 * 1000L) }
        add("Muat") {
            SaveLoadPanel.open(host, this, saving = false) { slot ->
                host.pop(); GameStore.load(this, slot); startPhone(recap = true, undo = slot.index != com.rudi.game.data.SaveStore.BEFORE_LOAD)
            }
        }
        add("Pengaturan") { openSettings() }
        add("Keluar") { askExit() }
        // The music is on hold (Jeda in Musik, headphones out, another app took the sound): say so, with Putar.
        musicHeld = label("Musik dijeda · ketuk untuk memutar", 13f, Palette.GOLD_SOFT, Fonts.body, Gravity.CENTER).apply {
            setPadding(dp(10), dp(8), dp(10), dp(4)); isClickable = true; visibility = View.GONE
            contentDescription = "Musik dijeda. Ketuk untuk memutar"
            setOnClickListener { Audio.userPlay(); visibility = View.GONE }
        }
        menu.addView(musicHeld, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        return menu
    }
    private var musicHeld: View? = null

    private fun buildFooter(): FrameLayout {
        val f = FrameLayout(this).apply { alpha = 0f }
        f.addView(label("© 2026 Rudi", 12f, Palette.TEXT_DIM), FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START or Gravity.CENTER_VERTICAL))
        f.addView(label(com.rudi.game.ui.versionText(), 12f, Palette.TEXT_DIM), FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.END or Gravity.CENTER_VERTICAL))
        return f
    }

    private fun openSettings() = SettingsPanel.open(host, this, onTextLook = { recreate() }) { on -> sky.motion = on; ornament.animating = on; ornament.invalidate() }

    /** Splash: fade in from black, title rises into place, then "tap to start" pulses. */
    private fun startIntro() {
        if (introStarted) return
        introStarted = true
        // Centre the title block on screen for the splash.
        val target = root.height * 0.40f
        titleBlock.translationY = target - (titleBlock.top + titleBlock.height / 2f)

        fade.animate().alpha(0f).setDuration(1000).start()
        titleBlock.alpha = 0f; titleBlock.scaleX = 0.88f; titleBlock.scaleY = 0.88f
        titleBlock.animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(300).setDuration(1400)
            .setInterpolator(DecelerateInterpolator(2f)).start()
        ornament.scaleX = 0f
        ornament.animate().scaleX(1f).setStartDelay(900).setDuration(700).setInterpolator(DecelerateInterpolator()).start()
        subtitle.alpha = 0f
        subtitle.animate().alpha(1f).setStartDelay(1200).setDuration(800).start()
        // "Ketuk layar untuk mulai" only the first time: after that the menu comes by itself once the title
        // is up (a tap anywhere still brings it sooner).
        if (GameSettings(this).splashSeen) { root.postDelayed({ if (state == State.SPLASH) enterMenu() }, 1900); return }
        prompt.animate().alpha(1f).setStartDelay(1700).setDuration(600).withEndAction {
            if (state == State.SPLASH) {
                promptPulse = ObjectAnimator.ofFloat(prompt, "alpha", 1f, 0.3f).apply {
                    duration = 1100
                    repeatMode = ValueAnimator.REVERSE
                    repeatCount = ValueAnimator.INFINITE
                    interpolator = AccelerateDecelerateInterpolator()
                    start()
                }
            }
        }.start()
    }

    /** Tap on the splash: title slides up, buttons slide in one after another. */
    private fun enterMenu() {
        state = State.MENU
        GameSettings(this).splashSeen = true
        root.isClickable = false
        promptPulse?.cancel()
        prompt.animate().cancel()
        prompt.animate().alpha(0f).setStartDelay(0).setDuration(250).start()
        fade.animate().alpha(0f).setStartDelay(0).setDuration(200).start()
        titleBlock.animate().cancel()
        titleBlock.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f).setStartDelay(0).setDuration(750)
            .setInterpolator(DecelerateInterpolator(2f)).withEndAction { startTitleFloat() }.start()
        subtitle.animate().alpha(1f).setStartDelay(0).setDuration(200).start()
        ornament.animate().scaleX(1f).setStartDelay(0).setDuration(200).start()
        buttons.forEachIndexed { i, b ->
            b.translationX = -dpf(70)
            b.visibility = View.VISIBLE
            b.animate().alpha(1f).translationX(0f).setStartDelay(250L + i * 70L).setDuration(480)
                .setInterpolator(DecelerateInterpolator(2f)).start()
        }
        footer.animate().alpha(1f).setStartDelay(800).setDuration(500).start()
    }

    /** The title bobs gently while the menu is open. */
    private fun startTitleFloat() {
        titleFloat?.cancel()
        titleFloat = ObjectAnimator.ofFloat(titleBlock, "translationY", 0f, -dpf(6)).apply {
            duration = 2600
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    private fun newGame() {
        if (GameStore.started(this)) {
            // Honest about what goes: the story in play (Lanjutkan, Simpan otomatis) is replaced. Slots stay.
            val w = GameStore.engine(this).w
            if (com.rudi.game.data.SaveStore(this).keptInSlot(w)) host.confirm("Mulai cerita dari awal?\nCerita yang sedang berjalan diganti. Simpananmu di slot tetap ada di menu Muat.", "Mulai") { createCharacter() }
            else host.confirm("Mulai cerita dari awal?\nCerita yang sedang berjalan akan diganti dan belum tersimpan di slot. Simpan dulu ke slot agar bisa dilanjutkan lagi.", "Mulai saja", "Simpan dulu", safeNo = true, onNo = {
                com.rudi.game.screens.SaveLoadPanel.open(host, this, saving = true)
            }) { createCharacter() }
        } else createCharacter()
    }

    /** Mulai Baru: make the player character (name, laki-laki or perempuan), then the story begins. */
    private fun createCharacter(preset: String = com.rudi.game.story.Persona.MALE) {
        com.rudi.game.ui.CreateCharacter.open(host, this, preset) { name, gender ->
            GameStore.newGame(this, name, gender); startPhone()
        }
    }

    /** Mulai Baru, Lanjutkan and Muat all lead to the in-game phone. */
    private fun startPhone(recap: Boolean = false, undo: Boolean = false) {
        fade.animate().alpha(1f).setStartDelay(0).setDuration(450).withEndAction {
            startActivity(Intent(this, PhoneActivity::class.java).putExtra(PhoneActivity.EXTRA_RECAP, recap).putExtra(PhoneActivity.EXTRA_UNDO, undo))
            @Suppress("DEPRECATION")
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }.start()
    }

    private fun askExit() {
        host.confirm("Keluar dari game?", "Keluar") { finishAffinity() }
    }

    private var dumpReceiver: android.content.BroadcastReceiver? = null

    override fun onResume() {
        super.onResume()
        dumpReceiver = DebugShots.listen(this)
        Audio.init(this)
        Audio.play("senja")
        Audio.resume()
        musicHeld?.visibility = if (Audio.held) View.VISIBLE else View.GONE
        sky.running = true
        val motion = GameSettings(this).backgroundMotion
        sky.motion = motion
        ornament.animating = motion
        ornament.invalidate()
        continueButton.isEnabled = GameStore.started(this)
        // Where Lanjutkan goes: the day and the place of the story in play.
        continueButton.note = if (continueButton.isEnabled) runCatching {
            val w = GameStore.engine(this).w
            if (w.ending != null) "Tamat" else "${com.rudi.game.story.Tanggal.text(w.day)} · ${com.rudi.game.story.Content.place(w.location).name}"
        }.getOrDefault("") else ""
        continueButton.disabledNote = "Belum ada simpanan"
        if (state == State.MENU) fade.animate().alpha(0f).setStartDelay(150).setDuration(500).start()
    }

    /** Android wants memory back: let go of cached pictures (they load again when shown). */
    override fun onTrimMemory(level: Int) { super.onTrimMemory(level); com.rudi.game.art.Art.trim(level) }

    override fun onPause() {
        DebugShots.stop(this, dumpReceiver); dumpReceiver = null
        sky.running = false
        if (!isChangingConfigurations) { Audio.pause(); com.rudi.game.audio.Narrator.stop() }
        super.onPause()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) goImmersive()
    }

    @SuppressLint("GestureBackNavigation")
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() { handleBack() }

    /** Back, from the key or the gesture (onBackPressed before Android 13, the callback after). */
    private fun handleBack() {
        when {
            host.pop() -> Unit
            state == State.SPLASH -> finish()
            else -> askExit()
        }
    }
}
