package com.rudi.game

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.rudi.game.data.GameSettings
import com.rudi.game.data.SaveStore
import com.rudi.game.data.Story
import com.rudi.game.screens.SaveLoadPanel
import com.rudi.game.ui.Fonts
import com.rudi.game.ui.OverlayHost
import com.rudi.game.ui.Palette
import com.rudi.game.ui.SkyView
import com.rudi.game.ui.Typewriter
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.goImmersive
import com.rudi.game.ui.label
import com.rudi.game.ui.pillButton
import com.rudi.game.ui.roundRect
import com.rudi.game.ui.setActivePill

/**
 * A short placeholder prologue in classic visual novel style: name tag,
 * text box with typewriter text, and Auto / Skip / Save / Menu buttons.
 * It exists so New Game, Continue, Save and Load can be tried for real.
 */
class StoryActivity : Activity() {

    private lateinit var root: FrameLayout
    private lateinit var sky: SkyView
    private lateinit var host: OverlayHost
    private lateinit var nameTag: TextView
    private lateinit var body: TextView
    private lateinit var arrow: TextView
    private lateinit var box: LinearLayout
    private lateinit var autoBtn: TextView
    private lateinit var skipBtn: TextView
    private lateinit var fade: View
    private lateinit var typer: Typewriter
    private lateinit var settings: GameSettings
    private lateinit var store: SaveStore

    private var line = 0
    private var auto = false
    private var skipping = false
    private var ended = false
    private val advance = Runnable { next() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        settings = GameSettings(this)
        store = SaveStore(this)
        line = intent.getIntExtra(EXTRA_LINE, 0).coerceIn(0, Story.lines.lastIndex)

        root = FrameLayout(this)
        host = OverlayHost(root)
        sky = SkyView(this).apply { dim = 70; motion = settings.backgroundMotion }
        root.addView(sky, full())

        // Top bar.
        val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.END }
        fun small(tv: TextView) = tv.apply { textSize = 13f; setPadding(dp(14), dp(8), dp(14), dp(8)) }
        autoBtn = small(pillButton("Auto") { toggleAuto() })
        skipBtn = small(pillButton("Lewati") { toggleSkip() })
        val saveBtn = small(pillButton("Simpan") { stopModes(); SaveLoadPanel.open(host, this, saving = true, currentLine = line) })
        val menuBtn = small(pillButton("Menu") { stopModes(); askMenu() })
        for (b in listOf(autoBtn, skipBtn, saveBtn, menuBtn)) {
            bar.addView(b, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(6) })
        }
        root.addView(bar, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP).apply {
            setMargins(dp(12), dp(16), dp(12), 0)
        })

        // Text box with name tag.
        box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        nameTag = label("", 15f, 0xFF1E1230.toInt(), Fonts.medium).apply {
            background = roundRect(Palette.GOLD, dpf(14))
            setPadding(dp(16), dp(6), dp(16), dp(6))
        }
        box.addView(nameTag, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            marginStart = dp(14); bottomMargin = -dp(10)
        })
        val panel = FrameLayout(this).apply {
            background = roundRect(Palette.PANEL, dpf(20), Palette.GOLD_SOFT, dp(1.5f))
            setPadding(dp(20), dp(24), dp(20), dp(20))
            minimumHeight = dp(170)
        }
        body = label("", 17f, Palette.TEXT, Fonts.body).apply { setLineSpacing(0f, 1.3f) }
        panel.addView(body, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        arrow = label("▼", 12f, Palette.GOLD).apply { alpha = 0f }
        panel.addView(arrow, FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.END))
        box.addView(panel, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        nameTag.elevation = 1f
        root.addView(box, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM).apply {
            setMargins(dp(12), 0, dp(12), dp(28))
        })

        fade = View(this).apply { setBackgroundColor(0xFF000000.toInt()) }
        root.addView(fade, full())

        root.setOnClickListener { onTap() }
        setContentView(root)
        typer = Typewriter(body)
        root.post { intro() }
    }

    private fun full() = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)

    /** Chapter card ("Prolog"), then the text box rises and the first line types out. */
    private fun intro() {
        val chapter = label(Story.CHAPTER, 34f, Palette.TEXT, Fonts.title, Gravity.CENTER).apply {
            setShadowLayer(dpf(14), 0f, 0f, 0xD2FFAA78.toInt()); alpha = 0f
        }
        root.addView(chapter, FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER))
        box.alpha = 0f; box.translationY = dpf(60)
        fade.animate().alpha(0f).setDuration(700).start()
        chapter.animate().alpha(1f).setStartDelay(300).setDuration(700).withEndAction {
            chapter.animate().alpha(0f).setStartDelay(900).setDuration(600).withEndAction {
                root.removeView(chapter)
                box.animate().alpha(1f).translationY(0f).setDuration(450).setInterpolator(DecelerateInterpolator(2f))
                    .withEndAction { show(line) }.start()
            }.start()
        }.start()
    }

    private fun show(i: Int) {
        line = i
        val l = Story.lines[i]
        val wasRead = i <= store.readUpTo
        if (i > store.readUpTo) store.readUpTo = i
        nameTag.visibility = if (l.speaker.isEmpty()) View.INVISIBLE else View.VISIBLE
        nameTag.text = l.speaker
        arrow.animate().cancel(); arrow.alpha = 0f
        if (skipping && settings.skipRead && !wasRead) {
            skipping = false
            skipBtn.setActivePill(false)
            host.toast("Berhenti di teks baru")
        }
        val cps = if (skipping) Float.POSITIVE_INFINITY else GameSettings.charsPerSecond(settings.textSpeed)
        typer.type(l.text, cps) { lineDone() }
    }

    private fun lineDone() {
        arrow.animate().alpha(1f).setDuration(250).withEndAction { blinkArrow() }.start()
        root.removeCallbacks(advance)
        when {
            skipping -> root.postDelayed(advance, 140)
            auto -> root.postDelayed(advance, settings.autoDelay * 1000L)
        }
    }

    private fun blinkArrow() {
        if (typer.isTyping) return
        arrow.animate().alpha(0.25f).setDuration(500).withEndAction {
            arrow.animate().alpha(1f).setDuration(500).withEndAction { blinkArrow() }.start()
        }.start()
    }

    private fun onTap() {
        if (ended || box.alpha < 1f) return
        if (skipping) { stopModes(); return }
        if (typer.isTyping) typer.finish() else next()
    }

    private fun next() {
        root.removeCallbacks(advance)
        if (line < Story.lines.lastIndex) show(line + 1) else end()
    }

    private fun end() {
        if (ended) return
        ended = true
        stopModes()
        store.put(SaveStore.AUTOSAVE, line)
        val fresh = !store.isUnlocked(0)
        store.unlock(0)
        if (fresh) host.toast("Gambar baru terbuka di Galeri")
        root.postDelayed({ leave() }, if (fresh) 1600L else 300L)
    }

    private fun toggleAuto() {
        auto = !auto
        autoBtn.setActivePill(auto)
        if (auto) { skipping = false; skipBtn.setActivePill(false); if (!typer.isTyping) lineDone() }
        else root.removeCallbacks(advance)
    }

    private fun toggleSkip() {
        skipping = !skipping
        skipBtn.setActivePill(skipping)
        if (skipping) {
            auto = false; autoBtn.setActivePill(false)
            if (typer.isTyping) typer.finish() else next()
        } else root.removeCallbacks(advance)
    }

    private fun stopModes() {
        auto = false; skipping = false
        autoBtn.setActivePill(false); skipBtn.setActivePill(false)
        root.removeCallbacks(advance)
    }

    private fun askMenu() {
        host.confirm("Kembali ke menu utama?\nProgres disimpan otomatis.", "Kembali") { leave() }
    }

    private fun leave() {
        store.put(SaveStore.AUTOSAVE, line)
        fade.animate().alpha(1f).setStartDelay(0).setDuration(400).withEndAction {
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
        root.removeCallbacks(advance)
        if (!isFinishing) store.put(SaveStore.AUTOSAVE, line)
        super.onPause()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) goImmersive()
    }

    @SuppressLint("GestureBackNavigation")
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (!host.pop()) { stopModes(); askMenu() }
    }

    companion object {
        const val EXTRA_LINE = "line"
    }
}
