package com.rudi.game.engine

import android.graphics.Canvas
import android.view.MotionEvent

/**
 * The contract every game implements. The engine ([GameView]) calls these
 * methods; the game itself never deals with threads or surfaces.
 */
interface Game {
    /** Called once the screen size is known, and again if it changes. */
    fun onSizeChanged(width: Int, height: Int)

    /** Advance the game by [dt] seconds. */
    fun update(dt: Float)

    /** Draw the current frame. */
    fun draw(canvas: Canvas)

    /** Handle a touch event. Return true if it was consumed. */
    fun onTouch(event: MotionEvent): Boolean
}
