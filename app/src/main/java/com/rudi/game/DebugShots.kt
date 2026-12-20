package com.rudi.game

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import java.io.File

/**
 * Debug-only helpers for CI. The "shot" intent extra opens any screen directly,
 * and a "com.rudi.game.DUMP" broadcast writes what is on screen (text, label and
 * position of each visible view) to files/ui.txt, so the emulator test can tap
 * things by name. The game's animations never let Android's own UI dump settle,
 * which is why the game writes its own. Both are ignored in release builds.
 */
/** A view that draws tappable things itself (like map pins) and lists them for the dump: x, y in view pixels, and a label. */
interface DebugTargets { fun debugTargets(): List<Triple<Float, Float, String>> }

object DebugShots {
    const val EXTRA = "shot"
    private const val DUMP = "com.rudi.game.DUMP"

    fun allowed(c: Context): Boolean = (c.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    /** Start listening for dump requests while [a] is in front. Returns the receiver to pass to [stop]. */
    fun listen(a: Activity): BroadcastReceiver? {
        if (!allowed(a)) return null
        val r = object : BroadcastReceiver() {
            override fun onReceive(c: Context, i: Intent) { dump(a) }
        }
        if (Build.VERSION.SDK_INT >= 33) a.registerReceiver(r, IntentFilter(DUMP), Context.RECEIVER_EXPORTED)
        else @Suppress("UnspecifiedRegisterReceiverFlag") a.registerReceiver(r, IntentFilter(DUMP))
        return r
    }

    fun stop(a: Activity, r: BroadcastReceiver?) { if (r != null) runCatching { a.unregisterReceiver(r) } }

    private fun dump(a: Activity) {
        val out = StringBuilder()
        val loc = IntArray(2)
        fun walk(v: View) {
            if (!v.isShown || v.alpha < 0.05f) return
            val text = (v as? TextView)?.text?.toString().orEmpty()
            val desc = v.contentDescription?.toString().orEmpty()
            if (text.isNotEmpty() || desc.isNotEmpty()) {
                v.getLocationOnScreen(loc)
                val line = "${loc[0] + v.width / 2} ${loc[1] + v.height / 2}|${text.replace('\n', ' ')}|${desc.replace('\n', ' ')}"
                out.append(line).append('\n')
            }
            if (v is DebugTargets) {
                v.getLocationOnScreen(loc)
                for ((x, y, label) in v.debugTargets()) {
                    if (x < 0 || y < 0 || x > v.width || y > v.height) continue
                    out.append("${loc[0] + x.toInt()} ${loc[1] + y.toInt()}||$label").append('\n')
                }
            }
            if (v is ViewGroup) for (i in 0 until v.childCount) walk(v.getChildAt(i))
        }
        walk(a.window.decorView)
        // Views added later (dialogs, overlays) sit on top: list them first so a search finds them first.
        val lines = out.lines().filter { it.isNotBlank() }.asReversed()
        File(a.filesDir, "ui.txt").writeText(lines.joinToString("\n"))
    }
}
