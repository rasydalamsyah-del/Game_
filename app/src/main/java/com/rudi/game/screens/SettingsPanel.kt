package com.rudi.game.screens

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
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
 * Text speed (with a live preview; it also sets how fast chat replies arrive),
 * music and sound volume, vibration and background motion, plus Credits.
 * Saved as soon as they change.
 */
object SettingsPanel {
    /**
     * Set just before a text change rebuilds the screen: the scroll position to reopen the panel at
     * (-1: nothing to reopen). The title screen then skips its splash and the phone goes back to its
     * settings, so trying Besar and then the readable typeface doesn't mean opening Pengaturan again.
     */
    var reopenAt = -1


    private const val SAMPLE = "Beginilah kecepatan teks dan balasan chat di dalam cerita."

    /**
     * [onTextLook] runs after the text size, typeface or contrast changed, so the screen behind
     * can redraw itself with the new look (the phone reopens; the title screen rebuilds).
     */
    fun open(host: OverlayHost, c: Context, onTextLook: () -> Unit = {}, onMotionChanged: (Boolean) -> Unit) {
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
        val auto = SliderView(c, "Jeda mode Auto", 1, 10, s.autoDelay, { "$it detik" }) { s.autoDelay = it }
        val skip = ToggleView(c, "Lewati hanya teks yang sudah dibaca", s.skipRead) { s.skipRead = it }
        val box = SliderView(c, "Kepekatan kotak teks", 50, 100, s.boxOpacity, { "$it%" }) { s.boxOpacity = it }
        val music = SliderView(c, "Volume musik", 0, 100, s.musicVolume, { "$it%" }) { s.musicVolume = it; com.rudi.game.audio.Audio.refreshVolume() }
        val sfx = SliderView(c, "Volume efek suara", 0, 100, s.sfxVolume, { "$it%" }) { s.sfxVolume = it; com.rudi.game.audio.Audio.sfx(com.rudi.game.phone.Sfx.TAP) }
        val vibrate = ToggleView(c, "Getar saat ketuk", s.vibrate) { s.vibrate = it }
        val motion = ToggleView(c, "Gerakan latar", s.backgroundMotion) { s.backgroundMotion = it; onMotionChanged(it) }
        val reminders = ToggleView(c, "Pengingat acara", s.reminders) { s.reminders = it; com.rudi.game.story.Reminders.enabled = it }
        // Shown when the phone has no Indonesian voice: the switch turns itself off and says why.
        val voiceNote = c.label(com.rudi.game.audio.Narrator.MISSING, 12.5f, Palette.TEXT_DIM, Fonts.body).apply {
            visibility = if (com.rudi.game.audio.Narrator.hasIndonesian == false) View.VISIBLE else View.GONE
        }
        lateinit var readAloud: ToggleView
        readAloud = ToggleView(c, "Bacakan teks cerita", s.readAloud) { on ->
            s.readAloud = on
            if (!on) com.rudi.game.audio.Narrator.stop()
            else com.rudi.game.audio.Narrator.check(c) { ok ->
                voiceNote.visibility = if (ok) View.GONE else View.VISIBLE
                if (!ok) { s.readAloud = false; readAloud.set(false); voiceNote.announceForAccessibility(com.rudi.game.audio.Narrator.MISSING) }
            }
        }
        val sadNotice = ToggleView(c, "Beri tahu sebelum adegan sedih", s.sadNotice) { s.sadNotice = it }
        val relaxed = ToggleView(c, "Mini game santai", s.relaxedGames) { s.relaxedGames = it }
        var boxPainter: () -> Unit = {}
        fun textLookChanged() {
            com.rudi.game.ui.TextLook.load(c)
            reopenAt = (body.parent as? android.widget.ScrollView)?.scrollY ?: 0
            onTextLook()
        }
        val readable = ToggleView(c, "Huruf mudah dibaca", s.readableFont) { s.readableFont = it; textLookChanged() }
        val contrast = ToggleView(c, "Teks kontras tinggi", s.highContrast) { s.highContrast = it; boxPainter(); textLookChanged() }
        // Ukuran teks: the same setting as Pengaturan HP > Tema, for every screen of the game.
        val sizeRow = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL }
        fun paintSizes() {
            sizeRow.removeAllViews()
            com.rudi.game.ui.TextLook.SIZE_NAMES.forEachIndexed { i, name ->
                sizeRow.addView(c.pillButton(name, filled = i == s.textScale) {
                    if (s.textScale != i) { s.textScale = i; paintSizes(); textLookChanged() }
                }.apply { setPadding(c.dp(8), c.dp(10), c.dp(8), c.dp(10)) },
                    LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(c.dp(3), 0, c.dp(3), 0) })
            }
        }
        paintSizes()

        body.addView(section(c, "Teks"))
        body.addView(c.label("Ukuran teks", 15f, Palette.TEXT, Fonts.medium), LinearLayout.LayoutParams(full).apply { bottomMargin = c.dp(6) })
        body.addView(sizeRow, LinearLayout.LayoutParams(full).apply { bottomMargin = c.dp(10) })
        body.addView(readable, full)
        body.addView(contrast, full)
        body.addView(c.label("Ukuran dan huruf berlaku untuk cerita, pilihan, telepon dan semua aplikasi HP. Kontras tinggi membuat kotak teks cerita pekat dan teks redup jadi terang.", 12.5f, Palette.TEXT_DIM, Fonts.body),
            LinearLayout.LayoutParams(full).apply { bottomMargin = c.dp(10) })
        body.addView(textSpeed, full)
        body.addView(preview, LinearLayout.LayoutParams(full).apply { bottomMargin = c.dp(10) })
        body.addView(auto, full)
        body.addView(skip, full)
        body.addView(box, full)
        // High contrast makes the text box solid, so this slider has nothing to change while it is on.
        val boxNote = c.label("Diatur oleh Teks kontras tinggi", 12.5f, Palette.TEXT_DIM, Fonts.body).apply { setPadding(c.dp(4), 0, 0, c.dp(6)) }
        body.addView(boxNote, full)
        fun paintBox() { box.isEnabled = !s.highContrast; box.alpha = if (s.highContrast) 0.4f else 1f; boxNote.visibility = if (s.highContrast) View.VISIBLE else View.GONE }
        paintBox()
        boxPainter = ::paintBox
        // How a chat's new messages appear once it is opened.
        body.addView(section(c, "Obrolan"))
        val modes = listOf(
            "Otomatis" to "Semua pesan muncul sendiri sampai pilihan balasanmu.",
            "Ketuk tiap pesan" to "Setiap pesan, dari mereka atau darimu, muncul saat kamu ketuk.",
            "Ketuk sampai pesanku" to "Sekali ketuk, pesan mengalir sampai pesanmu; ketuk lagi untuk mengirimnya.",
            "Ketuk sampai pilihan" to "Sekali ketuk, pesan mengalir sampai pilihan balasanmu.",
        )
        val modeRows = ArrayList<TextView>()
        fun paintModes() = modeRows.forEachIndexed { i, v ->
            val on = i == s.chatMode
            v.background = roundRect(if (on) 0x33FFD696 else 0x14FFFFFF, c.dpf(14), if (on) Palette.GOLD else Palette.GOLD_FAINT, c.dp(if (on) 2 else 1))
        }
        modes.forEachIndexed { i, (name, desc) ->
            val v = c.label("", 14f, Palette.TEXT, Fonts.body).apply {
                text = android.text.SpannableStringBuilder().apply {
                    append(name, android.text.style.StyleSpan(android.graphics.Typeface.BOLD), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    append("\n"); append(desc)
                }
                setPadding(c.dp(14), c.dp(10), c.dp(14), c.dp(10))
                isClickable = true
                setOnClickListener { s.chatMode = i; paintModes(); com.rudi.game.audio.Audio.sfx(com.rudi.game.phone.Sfx.TAP) }
            }
            modeRows += v
            body.addView(v, LinearLayout.LayoutParams(full).apply { bottomMargin = c.dp(6) })
        }
        paintModes()
        body.addView(section(c, "Mini game kerja"))
        body.addView(relaxed, full)
        body.addView(c.label("Tanpa hitungan waktu dan tanpa pengurangan karena salah ketuk. Nilainya selalu 80, jadi gaji 90%.", 12.5f, Palette.TEXT_DIM, Fonts.body),
            LinearLayout.LayoutParams(full).apply { bottomMargin = c.dp(6) })
        body.addView(section(c, "Suara"))
        body.addView(music, full)
        body.addView(sfx, full)
        body.addView(section(c, "Lainnya"))
        body.addView(vibrate, full)
        body.addView(motion, full)
        body.addView(reminders, full)
        body.addView(readAloud, full)
        body.addView(voiceNote, LinearLayout.LayoutParams(full).apply { bottomMargin = c.dp(6) })
        body.addView(sadNotice, full)
        body.addView(c.label("Kabar sejam sebelum janji di Kalender, dan pertanyaan dulu kalau kerja, jalan, menunggu atau tidur akan melewatkannya.", 12.5f, Palette.TEXT_DIM, Fonts.body),
            LinearLayout.LayoutParams(full).apply { bottomMargin = c.dp(6) })

        val reset = c.pillButton("Kembalikan bawaan") {
            host.confirm("Kembalikan semua pengaturan ke bawaan?", "Ya") {
                s.reset()
                paintModes()
                textSpeed.setValue(s.textSpeed); auto.setValue(s.autoDelay); skip.set(s.skipRead); box.setValue(s.boxOpacity)
                music.setValue(s.musicVolume); sfx.setValue(s.sfxVolume)
                vibrate.set(s.vibrate); motion.set(s.backgroundMotion)
                reminders.set(s.reminders); com.rudi.game.story.Reminders.enabled = s.reminders
                readAloud.set(s.readAloud); sadNotice.set(s.sadNotice)
                relaxed.set(s.relaxedGames)
                readable.set(s.readableFont); contrast.set(s.highContrast); paintSizes()
                com.rudi.game.ui.TextLook.load(c)
                onMotionChanged(s.backgroundMotion)
                replay()
                host.toast("Pengaturan dikembalikan")
            }
        }
        body.addView(reset, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.CENTER_HORIZONTAL; topMargin = c.dp(18); bottomMargin = c.dp(6)
        })
        body.addView(c.pillButton("Kredit") { CreditsPanel.open(host, c) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                gravity = Gravity.CENTER_HORIZONTAL; bottomMargin = c.dp(14)
            })
        

        val panel = host.panel("Pengaturan", body)
        host.push(panel)
        if (reopenAt >= 0) { val y = reopenAt; reopenAt = -1; body.post { (body.parent as? android.widget.ScrollView)?.scrollTo(0, y) } }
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
