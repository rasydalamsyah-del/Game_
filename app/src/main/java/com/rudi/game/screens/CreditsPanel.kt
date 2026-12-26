package com.rudi.game.screens

import android.annotation.SuppressLint
import android.content.Context
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import com.rudi.game.ui.Fonts
import com.rudi.game.ui.OverlayHost
import com.rudi.game.ui.Palette
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.label

/** Credits that scroll up by themselves, like the end of a film. Touch to stop and scroll by hand. */
object CreditsPanel {

    private val entries = listOf(
        "mylife" to "",
        "Cerita & Ide" to "Rudi",
        "Pemrograman" to "Tim mylife",
        "Seni & Latar" to "Digambar dengan kode",
        "Musik" to "Segera hadir",
        "Penguji" to "Kamu",
        "Huruf mudah dibaca" to "Atkinson Hyperlegible, Braille Institute (SIL Open Font License)",
        "" to "Terima kasih sudah bermain.",
    )

    @SuppressLint("ClickableViewAccessibility")
    fun open(host: OverlayHost, c: Context) {
        // Rolling on its own only when the player allows motion (Gerakan latar, which follows Android's
        // animation setting) and no screen reader is reading: otherwise a plain list, from the top.
        val a11y = c.getSystemService(Context.ACCESSIBILITY_SERVICE) as? android.view.accessibility.AccessibilityManager
        val roll = com.rudi.game.data.GameSettings(c).backgroundMotion && a11y?.isTouchExplorationEnabled != true
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL }
        val spacer = { h: Int -> View(c).also { body.addView(it, LinearLayout.LayoutParams(1, c.dp(h))) } }
        spacer(if (roll) 260 else 24)
        for ((role, name) in entries) {
            if (role.isNotEmpty()) body.addView(c.label(role, if (name.isEmpty()) 30f else 14f,
                if (name.isEmpty()) Palette.TEXT else Palette.GOLD, if (name.isEmpty()) Fonts.title else Fonts.body, Gravity.CENTER),
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            if (name.isNotEmpty()) body.addView(c.label(name, 20f, Palette.TEXT, Fonts.medium, Gravity.CENTER),
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(4) })
            spacer(56)
        }
        spacer(if (roll) 260 else 24)

        val scroll = ScrollView(c).apply {
            isVerticalScrollBarEnabled = !roll
            overScrollMode = View.OVER_SCROLL_NEVER
            addView(body)
        }
        val panel = host.panel("Kredit", scroll, scroll = false)
        host.push(panel)
        if (!roll) return

        // A step every frame (not an Animator, which Android's "remove animations" setting would skip to the end).
        // A finger stops it; two seconds after it lifts, it rolls on from where the player left it.
        var rolling = false
        val speed = c.dpf(1f).coerceAtLeast(1f)
        var carry = 0f
        val step = object : Runnable {
            override fun run() {
                if (!rolling || !scroll.isAttachedToWindow) return
                val end = body.height - scroll.height
                if (scroll.scrollY >= end) { rolling = false; return }
                carry += speed
                val px = carry.toInt(); carry -= px
                if (px > 0) scroll.scrollBy(0, px)
                scroll.postOnAnimation(this)
            }
        }
        val resume = Runnable { if (!rolling) { rolling = true; scroll.postOnAnimation(step) } }
        scroll.postDelayed(resume, 400)
        scroll.setOnTouchListener { _, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> { rolling = false; scroll.removeCallbacks(resume) }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { scroll.removeCallbacks(resume); scroll.postDelayed(resume, 2000) }
            }
            false
        }
        scroll.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) {}
            override fun onViewDetachedFromWindow(v: View) { rolling = false; scroll.removeCallbacks(resume) }
        })
    }
}
