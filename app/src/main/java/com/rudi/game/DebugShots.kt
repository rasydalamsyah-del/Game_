package com.rudi.game

import android.content.Context
import android.content.pm.ApplicationInfo

/** The "shot" intent extra lets CI open any screen directly. Ignored in release builds. */
object DebugShots {
    const val EXTRA = "shot"

    fun allowed(c: Context): Boolean = (c.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
}
