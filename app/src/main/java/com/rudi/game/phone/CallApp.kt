package com.rudi.game.phone

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import com.rudi.game.story.Call
import com.rudi.game.story.Content
import com.rudi.game.story.World
import com.rudi.game.ui.bounceOnPress
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.haptic
import com.rudi.game.ui.roundRect

/** Incoming and outgoing phone calls: ringing screen, then the conversation as a scene. */
class CallFlow(private val h: PhoneHost) {
    companion object {
        /** A ring's buzz is running; onPause stops the vibrator and clears this, so the ring loop starts it again. */
        @JvmStatic var buzzing = false
        /** Rings (one every two seconds) before an unanswered call is missed: about 24 seconds. */
        const val RINGS = 12

        /** Hangs up the calling screen that is showing, if any (the Back key); false when none is. */
        var hangUp: (() -> Boolean)? = null

        /** True while a ringing or calling screen is up: banners wait instead of covering it. */
        var showing = false
            set(v) { field = v; if (v) onScreen?.invoke() }

        /** Told when a ringing or calling screen comes up, so a banner already showing is put away. */
        var onScreen: (() -> Unit)? = null
    }

    private val c: Context = h.ctx

    private fun screen(name: String, color: Int, status: String): Pair<FrameLayout, LinearLayout> {
        val root = FrameLayout(c).apply {
            isClickable = true
            background = android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(com.rudi.game.ui.MenuButton.blend(color, 0xFF0A0818.toInt(), 0.55f), 0xFF0A0818.toInt()))
        }
        val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL; setPadding(0, c.dp(120), 0, 0) }
        val ring = FrameLayout(c)
        val pulse = View(c).apply { background = roundRect((color and 0x00FFFFFF) or 0x55000000, c.dpf(80)) }
        ring.addView(pulse, FrameLayout.LayoutParams(c.dp(160), c.dp(160), Gravity.CENTER))
        ring.addView(Avatar(c, name, color), FrameLayout.LayoutParams(c.dp(110), c.dp(110), Gravity.CENTER))
        ObjectAnimator.ofFloat(pulse, "scaleX", 0.8f, 1.15f).apply { duration = 900; repeatMode = ValueAnimator.REVERSE; repeatCount = ValueAnimator.INFINITE; start() }
        ObjectAnimator.ofFloat(pulse, "scaleY", 0.8f, 1.15f).apply { duration = 900; repeatMode = ValueAnimator.REVERSE; repeatCount = ValueAnimator.INFINITE; start() }
        // Room for the pulse at its widest (160 dp grown by 15 percent), so its edge is never cut.
        ring.clipChildren = false; col.clipChildren = false
        col.addView(ring, LinearLayout.LayoutParams(c.dp(200), c.dp(200)))
        col.addView(c.ptext(name, 30f, 0xFFFFFFFF.toInt(), bold = true, gravity = Gravity.CENTER), W.lp(ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(18) })
        col.addView(c.ptext(status, 15f, 0xB3FFFFFF.toInt(), gravity = Gravity.CENTER), W.lp(ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(6) })
        root.addView(col, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP))
        return root to col
    }

    private fun roundButton(label: String, color: Int, glyph: String, onClick: () -> Unit): LinearLayout {
        val b = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL }
        val circle = c.ptext(glyph, 28f, 0xFFFFFFFF.toInt(), bold = true, gravity = Gravity.CENTER).apply {
            background = roundRect(color, c.dpf(36)); isClickable = true; bounceOnPress()
            setOnClickListener { haptic(); onClick() }
            contentDescription = label
        }
        b.addView(circle, LinearLayout.LayoutParams(c.dp(72), c.dp(72)))
        // The word under the circle works too: people tap the label as often as the button.
        b.addView(c.ptext(label, 13f, 0xDDFFFFFF.toInt(), gravity = Gravity.CENTER).apply {
            isClickable = true; setOnClickListener { haptic(); onClick() }
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }, W.lp(ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(8) })
        return b
    }

    /** The phone rings with a story call. */
    fun incoming(call: Call, container: FrameLayout) {
        val ct = Content.contact(call.contact) ?: return
        val (root, _) = screen(ct.name, com.rudi.game.story.Persona.colorOf(ct.id, ct.color), "Panggilan masuk · ChatApp")
        val row = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        var ringing = true
        showing = true
        fun close(after: () -> Unit) { ringing = false; ringBuzz(false); com.rudi.game.audio.Audio.duck(false); h.sfx(Sfx.TAP); root.animate().alpha(0f).setDuration(250).withEndAction { container.removeView(root); showing = false; after() }.start() }
        row.addView(roundButton("Tolak", 0xFFE5484D.toInt(), "✕") {
            close { h.engine.answerCall(call, false); h.changed() }
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        row.addView(roundButton("Angkat", 0xFF30A46C.toInt(), "✆") {
            close {
                h.playScene("Telepon · ${ct.name}", h.engine.w.location, call.lines) {
                    h.engine.answerCall(call, true); h.changed()
                }
            }
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        root.addView(row, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM).apply { bottomMargin = c.dp(90) })
        container.addView(root, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        root.translationY = -c.dpf(60); root.alpha = 0f
        root.animate().translationY(0f).alpha(1f).setDuration(350).start()
        // The ringtone repeats, with the music turned down, until the call is picked up or turned
        // down. Unanswered after [RINGS] rings, it becomes a missed call. While the game is in the
        // background the phone stays quiet and the rings are not counted.
        com.rudi.game.audio.Audio.duck(true)
        var rings = 1
        val ring = object : Runnable {
            override fun run() {
                if (!ringing || root.parent == null) { ringBuzz(false); com.rudi.game.audio.Audio.duck(false); return }
                if (com.rudi.game.audio.Audio.foreground) {
                    // Back from the background (onPause stopped it): the buzz starts again with the ring.
                    if (!buzzing) ringBuzz(true)
                    if (rings >= RINGS) {
                        // One notice is enough: the notification says it was missed and can be returned.
                        close { h.engine.missCall(call); h.changed() }
                        return
                    }
                    rings++
                    h.sfx(Sfx.RING)
                }
                root.postDelayed(this, 2000)
            }
        }
        h.sfx(Sfx.RING)
        ringBuzz(true)
        root.postDelayed(ring, 2000)
    }

    /**
     * The ring is felt too (Getar saat telepon masuk), so a call is not missed with the sound off: a
     * repeating pattern while it rings, stopped when it is answered, turned down or missed.
     */
    private fun ringBuzz(on: Boolean) {
        val v = c.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? android.os.Vibrator ?: return
        if (!on) { buzzing = false; runCatching { v.cancel() }; return }
        val s = com.rudi.game.data.GameSettings(c)
        // Off with the game's own Getar too, and silent when the real phone is set to Senyap.
        val am = c.getSystemService(android.content.Context.AUDIO_SERVICE) as? android.media.AudioManager
        if (am?.ringerMode == android.media.AudioManager.RINGER_MODE_SILENT) return
        if (!s.vibrate || !s.vibrateRing || !com.rudi.game.audio.Audio.foreground || !v.hasVibrator()) return
        buzzing = true
        val pattern = longArrayOf(0, 400, 800)
        runCatching {
            if (android.os.Build.VERSION.SDK_INT >= 26) v.vibrate(android.os.VibrationEffect.createWaveform(pattern, 0))
            else @Suppress("DEPRECATION") v.vibrate(pattern, 0)
        }
    }

    /** The player calls someone: a short "calling" screen, then their answer. */
    fun outgoing(contact: String) {
        val ct = Content.contact(contact) ?: return
        val container = (h.nav.layerView)
        val (root, col) = screen(ct.name, com.rudi.game.story.Persona.colorOf(ct.id, ct.color), "Memanggil...")
        fun close(): Boolean {
            if (root.parent == null) return false
            container.removeView(root); hangUp = null; showing = false; h.changed(); return true
        }
        hangUp = ::close
        showing = true
        root.addView(roundButton("Tutup", 0xFFE5484D.toInt(), "✕") { close() }, FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply { bottomMargin = c.dp(90) })
        container.addView(root, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        root.alpha = 0f
        root.animate().alpha(1f).setDuration(250).start()
        root.postDelayed({
            if (root.parent == null) return@postDelayed
            val lines = h.engine.outgoingCall(contact)
            if (h.engine.w.calls.lastOrNull()?.answered == false) {
                // Not picked up: say why on the calling screen and let the player hang up.
                (col.getChildAt(2) as? android.widget.TextView)?.text = "Tidak diangkat"
                col.addView(c.ptext((lines.firstOrNull() as? com.rudi.game.story.Line.Say)?.text ?: "", 15f, 0xE6FFFFFF.toInt(), gravity = Gravity.CENTER),
                    W.lp(ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(22); leftMargin = c.dp(32); rightMargin = c.dp(32) })
                h.changed()
                // Nobody to talk to: the screen closes by itself after a moment, as a phone does.
                root.postDelayed({ close() }, 4000)
                return@postDelayed
            }
            container.removeView(root); hangUp = null; showing = false
            h.playScene("Telepon · ${ct.name}", h.engine.w.location, lines) { h.changed() }
        }, 2600)
    }
}

/** Telepon: recent calls and contacts to call. */
class PhoneApp(private val h: PhoneHost) {
    private val c = h.ctx
    private val t get() = Themes.cur.t

    fun build(): View {
        val body = W.col(c)
        body.addView(W.header(c, "Kontak"))
        // Whoever the story is waiting on to call comes first.
        for (ct in com.rudi.game.story.Unlocks.contacts(h.engine.w).sortedByDescending { h.engine.callWaiting(it.id) != null }) {
            val row = W.row(c).apply { setPadding(c.dp(4), c.dp(10), c.dp(4), c.dp(10)) }
            val waiting = h.engine.callWaiting(ct.id) != null
            val face = FrameLayout(c)
            face.addView(Avatar(c, ct.name, com.rudi.game.story.Persona.colorOf(ct.id, ct.color)), FrameLayout.LayoutParams(c.dp(44), c.dp(44), Gravity.TOP or Gravity.START))
            if (waiting) face.addView(LitPhone(c), FrameLayout.LayoutParams(c.dp(22), c.dp(22), Gravity.BOTTOM or Gravity.END))
            row.addView(face, LinearLayout.LayoutParams(c.dp(52), c.dp(50)))
            val mid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(14), 0, 0, 0) }
            mid.addView(c.ptext(ct.name, 16f, t.text, bold = true))
            if (waiting) mid.addView(c.ptext("Menunggu teleponmu", 13f, 0xFF3DD68C.toInt(), bold = true))
            else mid.addView(c.ptext(ct.phone, 13f, t.textDim))
            row.addView(mid, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(W.button(c, "Panggil", filled = waiting) { CallFlow(h).outgoing(ct.id) }.apply { textSize = 13f * com.rudi.game.phone.Themes.cur.textScale; setPadding(c.dp(14), c.dp(8), c.dp(14), c.dp(8)) })
            body.addView(row)
        }
        body.addView(W.header(c, "Riwayat panggilan"))
        val log = h.engine.w.calls.asReversed()
        if (log.isEmpty()) body.addView(W.empty(c, "Belum ada panggilan."))
        for (r in log.take(20)) {
            val ct = Content.contact(r.contact)
            val row = W.row(c).apply { setPadding(c.dp(4), c.dp(8), c.dp(4), c.dp(8)) }
            // Red is only for a call you missed; one you made that nobody picked up is a plain grey line.
            val arrow = when { !r.answered && r.incoming -> "↙ Tak terjawab"; !r.answered -> "↗ Tidak diangkat"; r.incoming -> "↙ Masuk"; else -> "↗ Keluar" }
            val col = if (!r.answered && r.incoming) 0xFFE5484D.toInt() else t.textDim
            val mid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            mid.addView(c.ptext(ct?.name ?: r.contact, 15f, if (!r.answered) col else t.text, bold = true))
            mid.addView(c.ptext(arrow, 12f, col))
            // A missed story call can leave a short voice message; it plays from its own pill.
            h.engine.voicemailFor(r)?.let { vm ->
                val heard = h.engine.voicemailHeard(vm)
                val pill = W.pill(c, if (heard) "▶ Pesan suara" else "▶ Pesan suara baru", Apps.PHONE.color)
                pill.contentDescription = "Dengar pesan suara dari ${ct?.name ?: r.contact}"
                W.tappable(pill) { h.sfx(Sfx.TAP); voicemail(vm) }
                mid.addView(LinearLayout(c).apply { addView(pill) }, W.lp().apply { topMargin = c.dp(4) })
            }
            row.addView(mid, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(c.ptext("${com.rudi.game.story.Tanggal.text(r.day)} · ${World.clockText(r.minutes)}", 12f, t.textDim))
            // Any call in the log can be returned with a tap, a missed one above all.
            if (ct != null && com.rudi.game.story.Unlocks.contacts(h.engine.w).any { it.id == ct.id }) {
                row.contentDescription = "${ct.name}, ${arrow.drop(2)}. Ketuk untuk menelepon balik"
                W.tappable(row) { h.sfx(Sfx.TAP); CallFlow(h).outgoing(ct.id) }
            }
            body.addView(row)
        }
        h.engine.markSeen("phone")
        return h.nav.page(Apps.PHONE.name, Apps.PHONE.color, W.scroll(c, body))
    }

    /** The voice message of a missed call: who, the words, and a way to call back while it still counts. */
    private fun voicemail(call: Call) {
        val e = h.engine
        val ct = Content.contact(call.contact)
        val name = ct?.name ?: call.contact
        e.hearVoicemail(call)
        val words = e.voicemailText(call)
        val seconds = (words.split(" ").size * 0.45).toInt().coerceIn(6, 30)
        val panel = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            background = com.rudi.game.ui.roundRect(t.surface, c.dpf(22)); setPadding(c.dp(18), c.dp(18), c.dp(18), c.dp(16))
        }
        val head = W.row(c)
        head.addView(Avatar(c, name, ct?.color ?: Apps.PHONE.color), LinearLayout.LayoutParams(c.dp(44), c.dp(44)).apply { marginEnd = c.dp(12) })
        val who = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        who.addView(c.ptext("Pesan suara dari $name", 16.5f, t.text, bold = true))
        who.addView(c.ptext("0:" + seconds.toString().padStart(2, '0'), 13f, t.textDim))
        head.addView(who, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        panel.addView(head)
        panel.addView(c.ptext("\u201C$words\u201D", 15.5f, t.text).apply { setLineSpacing(0f, 1.3f) }, W.lp().apply { topMargin = c.dp(14) })
        val back = e.callWaiting(call.contact) != null
        if (back) panel.addView(W.button(c, "Telepon balik", color = Apps.PHONE.color) { h.overlay.pop(); CallFlow(h).outgoing(call.contact) },
            W.lp().apply { topMargin = c.dp(16) })
        else panel.addView(c.ptext("Waktu untuk menelepon balik sudah lewat.", 13f, t.textDim), W.lp().apply { topMargin = c.dp(14) })
        panel.addView(W.button(c, "Tutup", filled = false) { h.overlay.pop(); h.changed() }, W.lp().apply { topMargin = c.dp(10) })
        h.overlay.push(panel, fullHeight = false)
    }
}

/** A small lit phone on a contact the story is waiting for the player to call. It pulses gently. */
class LitPhone(ctx: Context) : View(ctx) {
    private val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
    private val path = android.graphics.Path()
    init {
        ObjectAnimator.ofFloat(this, "alpha", 1f, 0.55f).apply { duration = 800; repeatMode = ValueAnimator.REVERSE; repeatCount = ValueAnimator.INFINITE; start() }
    }
    override fun onDraw(c: android.graphics.Canvas) {
        val r = width / 2f
        p.color = 0xFF3DD68C.toInt(); c.drawCircle(r, r, r, p)
        p.color = 0xFF0A0818.toInt(); p.style = android.graphics.Paint.Style.STROKE; p.strokeWidth = r * 0.16f
        c.drawCircle(r, r, r - p.strokeWidth / 2, p); p.style = android.graphics.Paint.Style.FILL
        c.save(); val k = width / 48f; c.scale(k, k)
        path.reset()
        path.moveTo(15f, 11f); path.lineTo(20f, 11f); path.lineTo(22f, 18f); path.lineTo(19f, 21f)
        path.quadTo(22f, 27f, 27f, 29f); path.lineTo(30f, 26f); path.lineTo(37f, 28f); path.lineTo(37f, 33f)
        path.quadTo(36f, 37f, 32f, 37f); path.quadTo(12f, 34f, 11f, 15f); path.quadTo(11f, 11f, 15f, 11f); path.close()
        p.color = 0xFFFFFFFF.toInt(); c.drawPath(path, p)
        c.restore()
    }
}
