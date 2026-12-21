package com.rudi.game.screens

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.LinearLayout
import android.widget.ScrollView
import com.rudi.game.ui.Fonts
import com.rudi.game.ui.OverlayHost
import com.rudi.game.ui.Palette
import com.rudi.game.ui.dp
import com.rudi.game.ui.label

/** Credits that scroll up by themselves, like the end of a film. Touch to stop and scroll by hand. */
object CreditsPanel {

    private val entries = listOf(
        "Langit Senja" to "",
        "Cerita & Ide" to "Rudi",
        "Pemrograman" to "Tim Langit Senja",
        "Seni & Latar" to "Digambar dengan kode",
        "Musik" to "Segera hadir",
        "Penguji" to "Kamu",
        "Huruf mudah dibaca" to "Atkinson Hyperlegible, Braille Institute (SIL Open Font License)",
        "" to "Terima kasih sudah bermain.",
    )

    @SuppressLint("ClickableViewAccessibility")
    fun open(host: OverlayHost, c: Context) {
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL }
        val spacer = { h: Int -> View(c).also { body.addView(it, LinearLayout.LayoutParams(1, c.dp(h))) } }
        spacer(260)
        for ((role, name) in entries) {
            if (role.isNotEmpty()) body.addView(c.label(role, if (name.isEmpty()) 30f else 14f,
                if (name.isEmpty()) Palette.TEXT else Palette.GOLD, if (name.isEmpty()) Fonts.title else Fonts.body, Gravity.CENTER),
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            if (name.isNotEmpty()) body.addView(c.label(name, 20f, Palette.TEXT, Fonts.medium, Gravity.CENTER),
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(4) })
            spacer(56)
        }
        spacer(260)

        val scroll = ScrollView(c).apply {
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            addView(body)
        }
        val panel = host.panel("Kredit", scroll, scroll = false)
        host.push(panel)

        var anim: ValueAnimator? = null
        scroll.post {
            val distance = body.height - scroll.height
            if (distance <= 0) return@post
            anim = ValueAnimator.ofInt(0, distance).apply {
                duration = distance * 14L
                interpolator = LinearInterpolator()
                startDelay = 400
                addUpdateListener { scroll.scrollTo(0, it.animatedValue as Int) }
                start()
            }
        }
        scroll.setOnTouchListener { _, e ->
            if (e.actionMasked == MotionEvent.ACTION_DOWN) anim?.cancel()
            false
        }
        scroll.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) {}
            override fun onViewDetachedFromWindow(v: View) { anim?.cancel() }
        })
    }
}
