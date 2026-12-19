package com.rudi.game.phone

import android.animation.ValueAnimator
import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.rudi.game.data.Chats
import com.rudi.game.data.GameSettings
import com.rudi.game.data.GameState
import com.rudi.game.data.SaveStore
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
import kotlin.math.sin

/**
 * The in-game messenger. The first page lists contacts (last message, time,
 * unread count); tapping one opens the conversation, where the player answers
 * by picking one of the offered replies.
 */
class ChatApp(
    private val c: Context,
    private val nav: PhoneNav,
    private val host: OverlayHost,
    private val onChanged: () -> Unit,
) {
    private val state = GameState(c)
    private val list = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
    private var filter = ""

    fun build(): View {
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        val search = EditText(c).apply {
            hint = "Cari kontak"
            setHintTextColor(0x70FFFFFF)
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 15f
            isSingleLine = true
            background = roundRect(PhoneNav.CARD, c.dpf(24))
            setPadding(c.dp(18), c.dp(11), c.dp(18), c.dp(11))
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, d: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, d: Int) {}
                override fun afterTextChanged(s: Editable?) { filter = s?.toString()?.trim() ?: ""; refresh() }
            })
        }
        body.addView(search, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            setMargins(c.dp(16), c.dp(14), c.dp(16), c.dp(6))
        })
        val scroll = ScrollView(c).apply { addView(list); isVerticalScrollBarEnabled = false }
        body.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        refresh()
        return nav.page(Apps.CHAT.name, Apps.CHAT.color, body)
    }

    private fun refresh() {
        list.removeAllViews()
        val shown = Chats.threads.filter { filter.isEmpty() || it.contact.name.contains(filter, ignoreCase = true) }
        if (shown.isEmpty()) {
            list.addView(c.label("Tidak ada kontak bernama \"$filter\"", 14f, 0x80FFFFFF.toInt(), Fonts.body, Gravity.CENTER),
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, c.dp(80)))
        }
        shown.forEachIndexed { i, t ->
            val row = contactRow(t)
            list.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, c.dp(76)))
            row.alpha = 0f; row.translationY = c.dpf(14)
            row.animate().alpha(1f).translationY(0f).setStartDelay(40L * i).setDuration(260).start()
        }
    }

    private fun contactRow(t: Chats.Thread): View {
        val msgs = state.messages(t)
        val last = msgs.last()
        val unread = state.unread(t)
        val row = LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(c.dp(16), 0, c.dp(16), 0)
            isClickable = true
            background = android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x30FFFFFF), null, android.graphics.drawable.ColorDrawable(0xFFFFFFFF.toInt()))
            setOnClickListener { haptic(); openChat(t) }
        }
        row.addView(Avatar(c, t.contact.name, t.contact.color), LinearLayout.LayoutParams(c.dp(50), c.dp(50)))
        val mid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(14), 0, c.dp(8), 0) }
        mid.addView(c.label(t.contact.name, 16f, 0xFFFFFFFF.toInt(), Fonts.medium))
        val preview = (if (last.fromMe) "Kamu: " else "") + (if (last.photo >= 0) "Foto" else last.text)
        mid.addView(c.label(preview, 14f, if (unread > 0) 0xDDFFFFFF.toInt() else 0x88FFFFFF.toInt()).apply {
            maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END
        })
        row.addView(mid, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val right = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.END }
        right.addView(c.label(last.time, 12f, if (unread > 0) ACCENT_LIGHT else 0x78FFFFFF))
        if (unread > 0) {
            right.addView(c.label(unread.toString(), 11f, 0xFFFFFFFF.toInt(), Fonts.medium, Gravity.CENTER).apply {
                background = roundRect(Apps.CHAT.color, c.dpf(11))
                minWidth = c.dp(22)
                setPadding(c.dp(6), c.dp(2), c.dp(6), c.dp(2))
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, c.dp(22)).apply { topMargin = c.dp(6) })
        }
        row.addView(right)
        return row
    }

    // ---------------------------------------------------------------- chat page

    /** Open a conversation by contact id (used by notifications and tests). */
    fun openThread(id: String) { Chats.thread(id)?.let { openChat(it) } }

    private fun openChat(t: Chats.Thread) {
        state.markRead(t.contact.id)
        onChanged()
        nav.openPage(ChatPage(t).view) { refresh(); onChanged() }
    }

    private inner class ChatPage(private val t: Chats.Thread) {
        private val bubbles = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(12), c.dp(8), c.dp(12), c.dp(12)) }
        private val scroll = ScrollView(c).apply { addView(bubbles); isVerticalScrollBarEnabled = false; isFillViewport = true }
        private val bottom = FrameLayout(c)
        val view: View

        init {
            val page = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(PhoneNav.PAGE_BG); isClickable = true }
            val bar = LinearLayout(c).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                setBackgroundColor(PhoneNav.blendDark(Apps.CHAT.color))
                setPadding(c.dp(8), c.dp(34), c.dp(14), c.dp(10))
            }
            bar.addView(nav.backArrow(c))
            bar.addView(Avatar(c, t.contact.name, t.contact.color), LinearLayout.LayoutParams(c.dp(40), c.dp(40)))
            val names = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(12), 0, 0, 0) }
            names.addView(c.label(t.contact.name, 17f, 0xFFFFFFFF.toInt(), Fonts.medium))
            names.addView(c.label(t.contact.status, 12f, ACCENT_LIGHT))
            bar.addView(names)
            page.addView(bar)
            page.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
            page.addView(bottom, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            view = page

            bubbles.addView(dayChip("Hari ini"))
            for (m in state.messages(t)) addBubble(m, animate = false)
            showBottom()
            scrollToEnd(false)
        }

        private fun dayChip(text: String): View {
            val wrap = FrameLayout(c)
            wrap.addView(c.label(text, 12f, 0x99FFFFFF.toInt(), Fonts.body, Gravity.CENTER).apply {
                background = roundRect(0x18FFFFFF, c.dpf(12)); setPadding(c.dp(12), c.dp(4), c.dp(12), c.dp(4))
            }, FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL))
            wrap.setPadding(0, c.dp(6), 0, c.dp(10))
            return wrap
        }

        private fun addBubble(m: Chats.Msg, animate: Boolean) {
            val wrap = FrameLayout(c)
            val bubble = LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL
                val r = c.dpf(18); val small = c.dpf(5)
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(if (m.fromMe) ME else PhoneNav.CARD)
                    cornerRadii = if (m.fromMe) floatArrayOf(r, r, r, r, small, small, r, r) else floatArrayOf(r, r, r, r, r, r, small, small)
                }
                setPadding(c.dp(14), c.dp(9), c.dp(12), c.dp(7))
            }
            if (m.photo >= 0) {
                bubble.setPadding(c.dp(6), c.dp(6), c.dp(6), c.dp(7))
                bubble.addView(CgView(c, m.photo, locked = false).apply { ratio = 1.25f }, LinearLayout.LayoutParams(c.dp(200), ViewGroup.LayoutParams.WRAP_CONTENT))
                if (SaveStore(c).unlock(m.photo)) bubble.post { host.toast("Foto disimpan ke Galeri") }
            } else {
                bubble.addView(c.label(m.text, 15.5f, 0xFFFFFFFF.toInt()).apply { setLineSpacing(0f, 1.15f) })
            }
            bubble.addView(c.label(m.time + if (m.fromMe) "  ✓✓" else "", 10.5f, 0x99FFFFFF.toInt(), Fonts.body, Gravity.END),
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(2) })
            val maxW = (c.resources.displayMetrics.widthPixels * 0.76f).toInt()
            bubble.measure(View.MeasureSpec.makeMeasureSpec(maxW, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
            wrap.addView(bubble, FrameLayout.LayoutParams(minOf(bubble.measuredWidth, maxW), ViewGroup.LayoutParams.WRAP_CONTENT,
                if (m.fromMe) Gravity.END else Gravity.START))
            bubbles.addView(wrap, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = c.dp(6) })
            if (animate) {
                bubble.alpha = 0f
                bubble.translationX = c.dpf(if (m.fromMe) 30 else -30)
                bubble.scaleX = 0.9f; bubble.scaleY = 0.9f
                bubble.pivotX = if (m.fromMe) bubble.measuredWidth.toFloat() else 0f
                bubble.animate().alpha(1f).translationX(0f).scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(DecelerateInterpolator(2f)).start()
            }
        }

        private fun scrollToEnd(smooth: Boolean) {
            scroll.post { if (smooth) scroll.smoothScrollTo(0, bubbles.height) else scroll.scrollTo(0, bubbles.height) }
        }

        /** Reply choices if there is something to answer, otherwise a (read-only) message bar. */
        private fun showBottom() {
            bottom.removeAllViews()
            val box = LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(0xFF1B1636.toInt())
                setPadding(c.dp(14), c.dp(10), c.dp(14), c.dp(30))
            }
            val pending = t.choices.isNotEmpty() && state.choice(t.contact.id) < 0
            if (pending) {
                box.addView(c.label("Pilih balasan", 12f, ACCENT_LIGHT, Fonts.medium), LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = c.dp(8) })
                t.choices.forEachIndexed { i, ch ->
                    val b = c.label(ch.text, 15f, 0xFFFFFFFF.toInt(), Fonts.medium, Gravity.CENTER).apply {
                        background = roundRect(0x337C5CE0, c.dpf(24), 0xFFB4A0FF.toInt(), c.dp(1.5f))
                        setPadding(c.dp(16), c.dp(12), c.dp(16), c.dp(12))
                        isClickable = true
                        bounceOnPress()
                        setOnClickListener { haptic(); pick(i) }
                    }
                    box.addView(b, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = c.dp(8) })
                    b.alpha = 0f; b.translationY = c.dpf(20)
                    b.animate().alpha(1f).translationY(0f).setStartDelay(120L + i * 80L).setDuration(300).start()
                }
            } else {
                val input = c.label("Ketik pesan", 15f, 0x66FFFFFF, Fonts.body).apply {
                    background = roundRect(PhoneNav.CARD, c.dpf(24))
                    setPadding(c.dp(18), c.dp(12), c.dp(18), c.dp(12))
                    isClickable = true
                    setOnClickListener { shake(); host.toast("Kamu bisa membalas saat ada pilihan balasan") }
                }
                box.addView(input, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            }
            bottom.addView(box)
        }

        private fun pick(i: Int) {
            val ch = t.choices[i]
            state.setChoice(t.contact.id, i)
            onChanged()
            bottom.removeAllViews()
            addBubble(Chats.Msg(true, ch.text, ch.time), animate = true)
            scrollToEnd(true)
            // How long the character "types" follows the text speed setting.
            val speed = GameSettings(c).textSpeed
            val typing = (2200 - speed * 16).toLong().coerceAtLeast(300)
            var delay = 600L
            for (reply in ch.replies) {
                val showTyping = delay
                bubbles.postDelayed({ showTypingDots(typing) }, showTyping)
                delay += typing
                bubbles.postDelayed({ addBubble(reply, animate = true); scrollToEnd(true) }, delay)
                delay += 350
            }
            bubbles.postDelayed({ showBottom() }, delay + 200)
        }

        private fun showTypingDots(duration: Long) {
            val wrap = FrameLayout(c)
            val dots = TypingDots(c)
            wrap.addView(dots, FrameLayout.LayoutParams(c.dp(64), c.dp(36), Gravity.START))
            bubbles.addView(wrap, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = c.dp(6) })
            scrollToEnd(true)
            bubbles.postDelayed({ bubbles.removeView(wrap) }, duration)
        }
    }

    /** "Typing…" bubble: three dots bouncing in turn. */
    private class TypingDots(context: Context) : View(context) {
        private val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        private var t = 0f
        private val anim = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 900; repeatCount = ValueAnimator.INFINITE
            addUpdateListener { t = it.animatedValue as Float; invalidate() }
        }
        init { background = roundRect(PhoneNav.CARD, context.dpf(18)) }
        override fun onAttachedToWindow() { super.onAttachedToWindow(); anim.start() }
        override fun onDetachedFromWindow() { anim.cancel(); super.onDetachedFromWindow() }
        override fun onDraw(canvas: android.graphics.Canvas) {
            val r = context.dpf(3.5f)
            for (i in 0..2) {
                val phase = ((t - i * 0.18f) * 2 * Math.PI).toFloat()
                val lift = maxOf(0f, sin(phase)) * context.dpf(4)
                p.color = 0xCCFFFFFF.toInt()
                canvas.drawCircle(width / 2f + (i - 1) * context.dpf(11), height / 2f - lift, r, p)
            }
        }
    }

    companion object {
        val ME = 0xFF7C5CE0.toInt()
        val ACCENT_LIGHT = 0xFFB4A0FF.toInt()
    }
}
