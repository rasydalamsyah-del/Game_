package com.rudi.game.phone

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.rudi.game.ui.Fonts
import com.rudi.game.ui.bounceOnPress
import com.rudi.game.ui.dp
import com.rudi.game.ui.haptic
import com.rudi.game.ui.label

/**
 * The phone's screen stack. Apps open by zooming out of their icon, inner
 * pages (like a chat) slide in from the right, and Back reverses either.
 */
class PhoneNav(private val layer: FrameLayout, private val onHomeShown: () -> Unit) {
    private class Entry(val view: View, val zoom: Boolean, val px: Float, val py: Float, val onReturn: () -> Unit)
    private val stack = ArrayList<Entry>()
    private val ctx: Context get() = layer.context

    val isHome: Boolean get() = stack.isEmpty()

    /** Open an app from its icon at screen position ([px], [py]). */
    fun openApp(view: View, px: Float, py: Float, onReturn: () -> Unit = {}) = push(Entry(view, true, px, py, onReturn))

    /** Open a page inside an app. [onReturn] runs when the user comes back to the page below. */
    fun openPage(view: View, onReturn: () -> Unit = {}) = push(Entry(view, false, 0f, 0f, onReturn))

    private fun push(e: Entry) {
        layer.addView(e.view, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        stack += e
        val v = e.view
        if (e.zoom) {
            v.pivotX = e.px; v.pivotY = e.py
            v.scaleX = 0.15f; v.scaleY = 0.15f; v.alpha = 0f
            v.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(330).setInterpolator(DecelerateInterpolator(2.2f)).start()
        } else {
            v.translationX = layer.width.toFloat()
            v.animate().translationX(0f).setDuration(300).setInterpolator(DecelerateInterpolator(2f)).start()
        }
    }

    /** Close the top screen. Returns false when already on the home screen. */
    fun back(): Boolean {
        val e = stack.removeLastOrNull() ?: return false
        val v = e.view
        val end = Runnable { layer.removeView(v) }
        if (e.zoom) {
            v.animate().scaleX(0.15f).scaleY(0.15f).alpha(0f).setDuration(260).setInterpolator(AccelerateInterpolator(1.5f)).withEndAction(end).start()
        } else {
            v.animate().translationX(layer.width.toFloat()).setDuration(240).setInterpolator(AccelerateInterpolator()).withEndAction(end).start()
        }
        e.onReturn()
        if (stack.isEmpty()) onHomeShown()
        return true
    }

    fun home() { while (back()) Unit }

    /** A full-screen app page: coloured top bar (status bar space, back arrow, title) and a body. */
    fun page(title: String, accent: Int, body: View, actions: View? = null): LinearLayout {
        val c = ctx
        val page = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(PAGE_BG)
            isClickable = true
        }
        val bar = LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(blendDark(accent))
            setPadding(c.dp(8), c.dp(34), c.dp(14), c.dp(10))
        }
        bar.addView(backArrow(c))
        bar.addView(c.label(title, 21f, 0xFFFFFFFF.toInt(), Fonts.medium), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        if (actions != null) bar.addView(actions)
        page.addView(bar, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        page.addView(body, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        return page
    }

    fun backArrow(c: Context): TextView = c.label("←", 24f, 0xFFFFFFFF.toInt(), Fonts.medium, Gravity.CENTER).apply {
        setPadding(c.dp(10), c.dp(4), c.dp(14), c.dp(4))
        contentDescription = "Kembali"
        isClickable = true
        bounceOnPress()
        setOnClickListener { haptic(); back() }
    }

    companion object {
        val PAGE_BG = 0xFF15112A.toInt()
        val CARD = 0xFF221C3E.toInt()

        /** A darker, muted version of an app's colour for its top bar. */
        fun blendDark(color: Int): Int = com.rudi.game.ui.MenuButton.blend(color, 0xFF1E1640.toInt(), 0.72f)
    }
}
