package com.rudi.game.phone

import android.annotation.SuppressLint
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import com.rudi.game.ui.dpf

/**
 * Lets a notification banner be flicked up and away, as on a real phone. A plain tap still
 * reaches the banner's click listener; a drag follows the finger upwards and, past a short
 * distance, calls [dismiss]. A shorter drag springs back.
 */
@SuppressLint("ClickableViewAccessibility")
fun View.swipeUpToDismiss(dismiss: () -> Unit) {
    val slop = ViewConfiguration.get(context).scaledTouchSlop
    var y0 = 0f
    var dragging = false
    setOnTouchListener { v, ev ->
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> { y0 = ev.rawY; dragging = false; false }
            MotionEvent.ACTION_MOVE -> {
                val dy = ev.rawY - y0
                if (!dragging && dy < -slop) { dragging = true; v.isPressed = false; v.animate().cancel() }
                if (dragging) v.translationY = minOf(0f, dy)
                dragging
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (!dragging) false
                else {
                    dragging = false
                    if (ev.rawY - y0 < -v.context.dpf(28)) dismiss() else v.animate().translationY(0f).alpha(1f).setDuration(160).start()
                    true
                }
            }
            else -> false
        }
    }
}
