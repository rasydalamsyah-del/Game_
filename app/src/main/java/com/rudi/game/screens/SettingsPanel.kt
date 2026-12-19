package com.rudi.game.screens

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import com.rudi.game.data.GameSettings
import com.rudi.game.ui.Fonts
import com.rudi.game.ui.OverlayHost
import com.rudi.game.ui.Palette
import com.rudi.game.ui.SliderView
import com.rudi.game.ui.ToggleView
import com.rudi.game.ui.Typewriter
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.label
import com.rudi.game.ui.pillButton
import com.rudi.game.ui.roundRect

/**
 * Text speed (with a live preview), auto-play delay, music and sound volume,
 * skip-read, vibration and background motion. Saved as soon as they change.
 */
object SettingsPanel {

    private const val SAMPLE = "Beginilah kecepatan teks saat cerita berjalan."

    fun open(host: OverlayHost, c: Context, onMotionChanged: (Boolean) -> Unit) {
        val s = GameSettings(c)
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        val full = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        val preview = c.label("", 15f, Palette.TEXT, Fonts.body).apply {
            background = roundRect(0x33000000, c.dpf(12), Palette.GOLD_FAINT, c.dp(1))
            setPadding(c.dp(14), c.dp(12), c.dp(14), c.dp(12))
            minLines = 2
        }
        val typer = Typewriter(preview)
        fun replay() = typer.type(SAMPLE, GameSettings.charsPerSecond(s.textSpeed))

        val textSpeed = SliderView(c, "Kecepatan teks", 0, 100, s.textSpeed, { GameSettings.speedName(it) }) {
            s.textSpeed = it; replay()
        }
        val auto = SliderView(c, "Jeda mode auto", 1, 10, s.autoDelay, { "$it detik" }) { s.autoDelay = it }
        val music = SliderView(c, "Volume musik", 0, 100, s.musicVolume, { "$it%" }) { s.musicVolume = it }
        val sfx = SliderView(c, "Volume efek suara", 0, 100, s.sfxVolume, { "$it%" }) { s.sfxVolume = it }
        val skip = ToggleView(c, "Lewati teks yang sudah dibaca", s.skipRead) { s.skipRead = it }
        val vibrate = ToggleView(c, "Getar saat ketuk", s.vibrate) { s.vibrate = it }
        val motion = ToggleView(c, "Gerakan latar", s.backgroundMotion) { s.backgroundMotion = it; onMotionChanged(it) }

        body.addView(section(c, "Teks"))
        body.addView(textSpeed, full)
        body.addView(preview, LinearLayout.LayoutParams(full).apply { bottomMargin = c.dp(10) })
        body.addView(auto, full)
        body.addView(section(c, "Suara"))
        body.addView(music, full)
        body.addView(sfx, full)
        body.addView(section(c, "Lainnya"))
        body.addView(skip, full)
        body.addView(vibrate, full)
        body.addView(motion, full)

        val reset = c.pillButton("Kembalikan bawaan") {
            host.confirm("Kembalikan semua pengaturan ke bawaan?", "Ya") {
                s.reset()
                textSpeed.setValue(s.textSpeed); auto.setValue(s.autoDelay)
                music.setValue(s.musicVolume); sfx.setValue(s.sfxVolume)
                skip.set(s.skipRead); vibrate.set(s.vibrate); motion.set(s.backgroundMotion)
                onMotionChanged(s.backgroundMotion)
                replay()
                host.toast("Pengaturan dikembalikan")
            }
        }
        body.addView(reset, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.CENTER_HORIZONTAL; topMargin = c.dp(18); bottomMargin = c.dp(6)
        })
        body.addView(c.label("Musik dan efek suara belum ada. Pengaturannya sudah disimpan untuk nanti.",
            12f, Palette.TEXT_FAINT, Fonts.body, Gravity.CENTER), full)

        val panel = host.panel("Pengaturan", body)
        host.push(panel)
        preview.postDelayed({ replay() }, 350)
        panel.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) {}
            override fun onViewDetachedFromWindow(v: View) { typer.stop() }
        })
    }

    private fun section(c: Context, title: String) =
        c.label(title.uppercase(), 12f, Palette.GOLD, Fonts.medium).apply {
            letterSpacing = 0.15f
            setPadding(0, c.dp(12), 0, c.dp(6))
        }
}
