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
import com.rudi.game.ui.dpf
import com.rudi.game.ui.haptic
import com.rudi.game.ui.label

/**
 * The phone's screen stack. Apps open by zooming out of their icon, inner
 * pages (like a chat) slide in from the right, and Back reverses either.
 */
class PhoneNav(private val layer: FrameLayout, private val onCovered: () -> Unit = {}, private val onHomeShown: () -> Unit) {
    private class Entry(val view: View, val zoom: Boolean, val px: Float, val py: Float, val onReturn: () -> Unit) {
        /** Asked before the player leaves this screen with Back; return true to stay (it then calls back() itself). */
        var guard: (() -> Boolean)? = null
    }
    private val stack = ArrayList<Entry>()
    private val ctx: Context get() = layer.context

    val isHome: Boolean get() = stack.isEmpty()

    /** The layer apps are drawn in (also used for call screens). */
    val layerView: FrameLayout get() = layer

    /** Open an app from its icon at screen position ([px], [py]). */
    fun openApp(view: View, px: Float, py: Float, onReturn: () -> Unit = {}) = push(Entry(view, true, px, py, onReturn))

    /** Open a page inside an app. [onReturn] runs when the user comes back to the page below. */
    fun openPage(view: View, onReturn: () -> Unit = {}) = push(Entry(view, false, 0f, 0f, onReturn))

    /** A keyboard left open on a page that is going (Memo, Pay, Cari) would cover the next one. */
    private fun hideKeyboard() {
        layer.findFocus()?.clearFocus()
        (layer.context.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager)
            ?.hideSoftInputFromWindow(layer.windowToken, 0)
    }

    private fun push(e: Entry) {
        hideKeyboard()
        // The first app over the home screen: once its opening animation ends, home stops drawing.
        if (stack.isEmpty()) layer.postDelayed({ if (stack.isNotEmpty()) onCovered() }, 360)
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

    /** Ask [guard] before the player leaves the top screen with the back arrow or the Back key. */
    fun guardTop(guard: (() -> Boolean)?) { stack.lastOrNull()?.guard = guard }

    /** Back from the player (arrow or key): the top screen's guard may keep it open. */
    fun userBack(): Boolean {
        val g = stack.lastOrNull()?.guard
        if (g != null && g()) return true
        return back()
    }

    /** Close the top screen. Returns false when already on the home screen. */
    fun back(): Boolean {
        val e = stack.removeLastOrNull() ?: return false
        hideKeyboard()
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

    /** A full-screen app page in the current theme: top bar (status bar space, back arrow, title) and a body. */
    fun page(title: String, accent: Int, body: View, actions: View? = null): LinearLayout {
        val c = ctx
        val t = Themes.cur.t
        val page = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(t.bg)
            isClickable = true
        }
        page.addView(bar(c, accent, title, actions), LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        page.addView(body, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        return page
    }

    /** The top bar used by every app page. */
    fun bar(c: Context, accent: Int, title: String, actions: View? = null, lead: View? = null): LinearLayout {
        val t = Themes.cur.t
        val bar = LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(barColor(accent))
            setPadding(c.dp(8), c.dp(34), c.dp(14), c.dp(10))
            elevation = c.dpf(2)
        }
        bar.addView(backArrow(c))
        if (lead != null) bar.addView(lead)
        bar.addView(c.ptext(title, 20f, barTextColor(), bold = true).apply { maxLines = 1 }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        if (actions != null) bar.addView(actions)
        return bar
    }

    fun backArrow(c: Context): TextView = c.label("←", 24f, barTextColor(), Fonts.medium, Gravity.CENTER).apply {
        setPadding(c.dp(10), c.dp(4), c.dp(14), c.dp(4))
        contentDescription = "Kembali"
        isClickable = true
        bounceOnPress()
        setOnClickListener { haptic(); userBack() }
    }

    companion object {
        /** Top bar colour: tinted with the app's colour in themes that do that. */
        fun barColor(accent: Int): Int {
            val t = Themes.cur.t
            return if (t.tintBars) com.rudi.game.ui.MenuButton.blend(accent, t.bar, 0.72f) else t.bar
        }

        fun barTextColor(): Int = Themes.cur.t.barText
    }
}
