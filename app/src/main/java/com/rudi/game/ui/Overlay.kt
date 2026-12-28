package com.rudi.game.ui

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * Shows panels and dialogs on top of a screen, one above the other,
 * with a dimmed backdrop. Opening slides and fades a panel in; closing reverses it.
 */
class OverlayHost(private val root: FrameLayout) {
    private val stack = ArrayList<View>()
    private val ctx: Context get() = root.context

    val isEmpty: Boolean get() = stack.isEmpty()
    private val onClose = HashMap<View, () -> Unit>()

    /** Runs [then] once the panel just pushed is closed (by its back arrow, the backdrop or Back). */
    fun whenTopCloses(then: () -> Unit) { stack.lastOrNull()?.let { onClose[it] = then } }

    /** [fullHeight] panels fill the screen with margins; others are centred dialogs. */
    /** [modal]: a tap on the dark around the panel does not close it (a card that can't be read again). */
    fun push(content: View, fullHeight: Boolean = true, modal: Boolean = false) {
        val scrim = FrameLayout(ctx).apply {
            setBackgroundColor(Palette.SCRIM)
            isClickable = true
            setOnClickListener { if (!modal && stack.lastOrNull() === this) pop() }
        }
        val m = ctx.dp(18)
        val lp = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            if (fullHeight) ViewGroup.LayoutParams.MATCH_PARENT else ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER,
        ).apply { setMargins(m, if (fullHeight) ctx.dp(40) else m, m, if (fullHeight) ctx.dp(40) else m) }
        content.isClickable = true // taps on the panel itself don't close it
        scrim.addView(content, lp)
        root.addView(scrim, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        stack += scrim

        scrim.alpha = 0f
        scrim.animate().alpha(1f).setDuration(220).start()
        content.translationY = ctx.dpf(40)
        content.scaleX = 0.96f; content.scaleY = 0.96f
        content.animate().translationY(0f).scaleX(1f).scaleY(1f)
            .setInterpolator(if (fullHeight) DecelerateInterpolator(2f) else OvershootInterpolator(1.2f))
            .setDuration(320).start()
    }

    /** Close the top panel. Returns false if nothing was open. */
    fun pop(): Boolean {
        val scrim = stack.removeLastOrNull() ?: return false
        onClose.remove(scrim)?.let { root.post(it) }
        val content = (scrim as ViewGroup).getChildAt(0)
        content.animate().translationY(ctx.dpf(30)).scaleX(0.97f).scaleY(0.97f)
            .setInterpolator(AccelerateInterpolator()).setDuration(180).start()
        scrim.animate().alpha(0f).setDuration(200).withEndAction { root.removeView(scrim) }.start()
        return true
    }

    /** A titled panel with a back arrow and (optionally scrolling) body. */
    fun panel(title: String, body: View, scroll: Boolean = true): LinearLayout {
        val c = ctx
        val box = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            background = roundRect(Palette.PANEL, c.dpf(22), Palette.GOLD_SOFT, c.dp(1.5f))
            setPadding(c.dp(18), c.dp(10), c.dp(18), c.dp(18))
        }
        val header = FrameLayout(c)
        val back = c.label("‹", 38f, Palette.GOLD, Fonts.medium, Gravity.CENTER).apply {
            setPadding(c.dp(4), 0, c.dp(16), c.dp(4))
            contentDescription = "Kembali"
            isClickable = true
            bounceOnPress()
            setOnClickListener { haptic(); pop() }
        }
        header.addView(back, FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START or Gravity.CENTER_VERTICAL))
        header.addView(
            c.label(title, 26f, Palette.TEXT, Fonts.title, Gravity.CENTER),
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER),
        )
        box.addView(header, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, c.dp(64)))
        box.addView(View(c).apply { setBackgroundColor(Palette.GOLD_FAINT) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, c.dp(1)).apply { bottomMargin = c.dp(14) })
        val content = if (scroll) ScrollView(c).apply {
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            addView(body)
        } else body
        box.addView(content, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        return box
    }

    /**
     * A small yes/no dialog. With [safeNo] the "no" button is the bright main one, for a "yes"
     * that costs the player something (leaving a job halfway), so a quick tap keeps them safe.
     */
    fun confirm(message: String, yes: String, no: String = "Batal", safeNo: Boolean = false, modal: Boolean = false, onNo: (() -> Unit)? = null, onYes: () -> Unit) {
        val c = ctx
        val box = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = roundRect(Palette.PANEL, c.dpf(22), Palette.GOLD_SOFT, c.dp(1.5f))
            setPadding(c.dp(22), c.dp(26), c.dp(22), c.dp(22))
        }
        // A long message scrolls inside the box, so the buttons below always stay on screen.
        val msg = c.label(message, 18f, Palette.TEXT, Fonts.medium, Gravity.CENTER).apply { setLineSpacing(0f, 1.2f) }
        val maxH = (c.resources.displayMetrics.heightPixels * 0.62f).toInt()
        val scroll = object : android.widget.ScrollView(c) {
            override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(maxH, MeasureSpec.AT_MOST))
            }
        }.apply { isFillViewport = false; addView(msg) }
        box.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        val row = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        // An empty [no] gives a single button: a notice, not a question.
        if (no.isNotEmpty()) row.addView(c.pillButton(no, filled = safeNo) { pop(); onNo?.invoke() }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = c.dp(8) })
        row.addView(c.pillButton(yes, filled = !safeNo || no.isEmpty()) { pop(); onYes() }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = if (no.isNotEmpty()) c.dp(8) else 0 })
        box.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(22) })
        push(box, fullHeight = false, modal = modal)
    }

    /** A short message that floats up near the bottom and fades away. */
    fun toast(message: String) {
        val c = ctx
        val t: TextView = c.label(message, 15f, Palette.TEXT, Fonts.medium, Gravity.CENTER).apply {
            background = roundRect(0xE6281A40.toInt(), c.dpf(20), Palette.GOLD_SOFT, c.dp(1))
            setPadding(c.dp(18), c.dp(10), c.dp(18), c.dp(10))
            alpha = 0f
            translationY = c.dpf(16)
        }
        root.addView(t, FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply { bottomMargin = c.dp(70) })
        t.animate().alpha(1f).translationY(0f).setDuration(200).withEndAction {
            t.animate().alpha(0f).setStartDelay(1400).setDuration(300).withEndAction { root.removeView(t) }.start()
        }.start()
    }
}
