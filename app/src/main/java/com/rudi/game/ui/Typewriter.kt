package com.rudi.game.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.view.animation.LinearInterpolator
import android.widget.TextView

/**
 * Reveals text one letter at a time at a given speed. The whole line is laid out from the start and
 * the part not yet typed is drawn transparent, so a word never starts on one line and jumps to the
 * next, and a cut never falls inside an emoji or other two-part character.
 */
class Typewriter(private val view: TextView) {
    private var anim: ValueAnimator? = null
    private var full = ""
    private var done: () -> Unit = {}

    val isTyping: Boolean get() = anim?.isRunning == true

    fun type(text: String, charsPerSecond: Float, onDone: () -> Unit = {}) {
        stop()
        full = text
        done = onDone
        if (charsPerSecond.isInfinite() || text.isEmpty()) {
            view.text = text
            onDone()
            return
        }
        val clear = android.text.style.ForegroundColorSpan(0x00000000)
        val shown = android.text.SpannableString(text)
        shown.setSpan(clear, 0, text.length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        view.setText(shown, TextView.BufferType.SPANNABLE)
        val count = text.codePointCount(0, text.length)
        anim = ValueAnimator.ofInt(0, count).apply {
            duration = (count / charsPerSecond * 1000f).toLong()
            interpolator = LinearInterpolator()
            addUpdateListener {
                val end = text.offsetByCodePoints(0, it.animatedValue as Int)
                val sp = view.text as? android.text.Spannable ?: return@addUpdateListener
                sp.removeSpan(clear)
                if (end < text.length) sp.setSpan(clear, end, text.length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            addListener(object : AnimatorListenerAdapter() {
                private var cancelled = false
                override fun onAnimationCancel(animation: Animator) { cancelled = true }
                override fun onAnimationEnd(animation: Animator) {
                    if (!cancelled) { view.text = full; done() }
                }
            })
            start()
        }
    }

    /** Show the rest of the current line at once. */
    fun finish() {
        if (!isTyping) return
        stop()
        view.text = full
        done()
    }

    fun stop() {
        anim?.cancel()
        anim = null
    }
}
