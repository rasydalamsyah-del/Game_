package com.rudi.game.engine

import android.annotation.SuppressLint
import android.content.Context
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView

/**
 * A SurfaceView that runs a fixed game loop on its own thread and forwards
 * size, update, draw and touch calls to a [Game].
 */
@SuppressLint("ViewConstructor")
class GameView(context: Context, private val game: Game) :
    SurfaceView(context), SurfaceHolder.Callback {

    @Volatile private var running = false
    @Volatile private var surfaceReady = false
    private var loopThread: Thread? = null
    private val lock = Any()

    init {
        holder.addCallback(this)
        isFocusable = true
    }

    fun resume() {
        if (running) return
        running = true
        loopThread = Thread(::loop, "GameLoop").also { it.start() }
    }

    fun pause() {
        running = false
        try {
            loopThread?.join(500)
        } catch (_: InterruptedException) {
        }
        loopThread = null
    }

    private fun loop() {
        var last = System.nanoTime()
        while (running) {
            val now = System.nanoTime()
            // Clamp dt so a long pause doesn't make objects jump.
            val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
            last = now

            if (!surfaceReady) {
                Thread.sleep(16)
                continue
            }

            synchronized(lock) { game.update(dt) }

            val canvas = try { holder.lockCanvas() } catch (_: Exception) { null }
            if (canvas != null) {
                try {
                    synchronized(lock) { game.draw(canvas) }
                } finally {
                    holder.unlockCanvasAndPost(canvas)
                }
            }

            val frameMs = (System.nanoTime() - now) / 1_000_000
            val sleep = 16 - frameMs
            if (sleep > 0) Thread.sleep(sleep)
        }
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        surfaceReady = true
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        synchronized(lock) { game.onSizeChanged(width, height) }
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        surfaceReady = false
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        synchronized(lock) {
            if (game.onTouch(event)) return true
        }
        return super.onTouchEvent(event)
    }
}
