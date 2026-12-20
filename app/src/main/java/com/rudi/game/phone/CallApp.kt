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
        col.addView(ring, LinearLayout.LayoutParams(c.dp(180), c.dp(180)))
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
        b.addView(c.ptext(label, 13f, 0xDDFFFFFF.toInt(), gravity = Gravity.CENTER), W.lp(ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(8) })
        return b
    }

    /** The phone rings with a story call. */
    fun incoming(call: Call, container: FrameLayout) {
        val ct = Content.contact(call.contact) ?: return
        val (root, _) = screen(ct.name, ct.color, "Panggilan masuk · ChatApp")
        val row = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        fun close(after: () -> Unit) { h.sfx(Sfx.TAP); root.animate().alpha(0f).setDuration(250).withEndAction { container.removeView(root); after() }.start() }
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
        h.sfx(Sfx.NOTIFY)
    }

    /** The player calls someone: a short "calling" screen, then their answer. */
    fun outgoing(contact: String) {
        val ct = Content.contact(contact) ?: return
        val container = (h.nav.layerView)
        val (root, _) = screen(ct.name, ct.color, "Memanggil...")
        root.addView(roundButton("Tutup", 0xFFE5484D.toInt(), "✕") {
            container.removeView(root)
        }, FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply { bottomMargin = c.dp(90) })
        container.addView(root, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        root.alpha = 0f
        root.animate().alpha(1f).setDuration(250).start()
        root.postDelayed({
            if (root.parent == null) return@postDelayed
            container.removeView(root)
            val lines = h.engine.outgoingCall(contact)
            h.playScene("Telepon · ${ct.name}", h.engine.w.location, lines) { h.changed() }
        }, 1800)
    }
}

/** Telepon: recent calls and contacts to call. */
class PhoneApp(private val h: PhoneHost) {
    private val c = h.ctx
    private val t get() = Themes.cur.t

    fun build(): View {
        val body = W.col(c)
        body.addView(W.header(c, "Kontak"))
        for (ct in com.rudi.game.story.Unlocks.contacts(h.engine.w)) {
            val row = W.row(c).apply { setPadding(c.dp(4), c.dp(10), c.dp(4), c.dp(10)) }
            row.addView(Avatar(c, ct.name, ct.color), LinearLayout.LayoutParams(c.dp(44), c.dp(44)))
            val mid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(14), 0, 0, 0) }
            mid.addView(c.ptext(ct.name, 16f, t.text, bold = true))
            mid.addView(c.ptext(ct.phone, 13f, t.textDim))
            row.addView(mid, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(W.button(c, "Panggil", filled = false) { CallFlow(h).outgoing(ct.id) }.apply { textSize = 13f; setPadding(c.dp(14), c.dp(8), c.dp(14), c.dp(8)) })
            body.addView(row)
        }
        body.addView(W.header(c, "Riwayat panggilan"))
        val log = h.engine.w.calls.asReversed()
        if (log.isEmpty()) body.addView(W.empty(c, "Belum ada panggilan."))
        for (r in log.take(20)) {
            val ct = Content.contact(r.contact)
            val row = W.row(c).apply { setPadding(c.dp(4), c.dp(8), c.dp(4), c.dp(8)) }
            val arrow = when { !r.answered -> "↙ Tak terjawab"; r.incoming -> "↙ Masuk"; else -> "↗ Keluar" }
            val col = if (!r.answered) 0xFFE5484D.toInt() else t.textDim
            val mid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            mid.addView(c.ptext(ct?.name ?: r.contact, 15f, if (!r.answered) col else t.text, bold = true))
            mid.addView(c.ptext(arrow, 12f, col))
            row.addView(mid, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(c.ptext("Hari ${r.day} · ${World.clockText(r.minutes)}", 12f, t.textDim))
            body.addView(row)
        }
        h.engine.markSeen("phone")
        return h.nav.page(Apps.PHONE.name, Apps.PHONE.color, W.scroll(c, body))
    }
}
