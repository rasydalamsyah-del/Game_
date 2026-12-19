package com.rudi.game.phone

import android.content.Context
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.RippleDrawable
import android.content.res.ColorStateList
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.rudi.game.ui.MenuButton
import com.rudi.game.ui.bounceOnPress
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.haptic
import com.rudi.game.ui.roundRect

/** Small building blocks shared by the phone apps, all in the current theme. */
object W {
    val t get() = Themes.cur.t

    fun lp(w: Int = ViewGroup.LayoutParams.MATCH_PARENT, h: Int = ViewGroup.LayoutParams.WRAP_CONTENT) = LinearLayout.LayoutParams(w, h)

    fun col(c: Context, padH: Int = 16, padV: Int = 14): LinearLayout = LinearLayout(c).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(c.dp(padH), c.dp(padV), c.dp(padH), c.dp(padV + 24))
    }

    fun row(c: Context): LinearLayout = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }

    fun scroll(c: Context, child: View): ScrollView = ScrollView(c).apply {
        isVerticalScrollBarEnabled = false
        overScrollMode = View.OVER_SCROLL_NEVER
        addView(child)
    }

    fun card(c: Context, radius: Float = 18f): LinearLayout = LinearLayout(c).apply {
        orientation = LinearLayout.VERTICAL
        background = roundRect(t.surface, c.dpf(radius), if (t.dark) 0 else 0x14000000, if (t.dark) 0 else c.dp(1))
        setPadding(c.dp(16), c.dp(14), c.dp(16), c.dp(14))
    }

    /** Make a view tappable with a ripple and haptic feedback. */
    fun tappable(v: View, onClick: () -> Unit) {
        v.isClickable = true
        val old = v.background
        v.background = RippleDrawable(ColorStateList.valueOf(if (t.dark) 0x30FFFFFF else 0x22000000), old, old ?: ColorDrawable(0xFFFFFFFF.toInt()))
        v.setOnClickListener { v.haptic(); onClick() }
    }

    fun button(c: Context, text: String, filled: Boolean = true, color: Int = t.accent, onClick: () -> Unit): TextView =
        c.ptext(text, 15f, if (filled) t.onAccent else color, bold = true, gravity = Gravity.CENTER).apply {
            background = roundRect(if (filled) color else 0x00000000, c.dpf(24), color, c.dp(1.5f))
            setPadding(c.dp(20), c.dp(12), c.dp(20), c.dp(12))
            isClickable = true
            bounceOnPress()
            setOnClickListener { haptic(); onClick() }
        }

    fun disable(v: View, off: Boolean) { v.isEnabled = !off; v.alpha = if (off) 0.4f else 1f }

    fun header(c: Context, text: String): TextView = c.ptext(text.uppercase(), 12f, t.accent, bold = true).apply {
        letterSpacing = 0.12f
        setPadding(c.dp(4), c.dp(14), 0, c.dp(8))
    }

    fun empty(c: Context, text: String): TextView = c.ptext(text, 14f, t.textDim, gravity = Gravity.CENTER).apply {
        setPadding(c.dp(24), c.dp(40), c.dp(24), c.dp(40))
    }

    fun pill(c: Context, text: String, color: Int): TextView = c.ptext(text, 12f, color, bold = true).apply {
        background = roundRect((color and 0x00FFFFFF) or 0x26000000, c.dpf(12))
        setPadding(c.dp(10), c.dp(3), c.dp(10), c.dp(3))
    }

    fun divider(c: Context): View = View(c).apply { setBackgroundColor(if (t.dark) 0x18FFFFFF else 0x14000000) }

    fun soft(color: Int) = MenuButton.blend(color, t.surface, 0.8f)
}
