package com.rudi.game.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.view.animation.LinearInterpolator
import android.widget.TextView

/** Reveals text one letter at a time at a given speed. */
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
        view.text = ""
        anim = ValueAnimator.ofInt(0, text.length).apply {
            duration = (text.length / charsPerSecond * 1000f).toLong()
            interpolator = LinearInterpolator()
            addUpdateListener { view.text = full.substring(0, it.animatedValue as Int) }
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
