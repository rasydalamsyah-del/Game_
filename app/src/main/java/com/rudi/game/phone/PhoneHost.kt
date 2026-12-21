package com.rudi.game.phone

import android.content.Context
import com.rudi.game.story.Effect
import com.rudi.game.story.Engine
import com.rudi.game.story.Line
import com.rudi.game.ui.OverlayHost

/** What every in-phone app can use. Implemented by PhoneActivity. */
interface PhoneHost {
    val ctx: Context
    val nav: PhoneNav
    val overlay: OverlayHost
    val engine: Engine

    /** Call after any change to the game: saves, updates badges, shows notifications, checks calls and endings. */
    fun changed()

    /** Play visual-novel lines over a drawn place. */
    fun playScene(title: String, place: String, lines: List<Line>, onEffects: (List<Effect>) -> Unit = { engine.apply(it) }, onDone: () -> Unit)

    /** Open an app (and something inside it), e.g. from a notification. */
    fun openApp(id: String, ref: String = "")

    fun toast(msg: String) = overlay.toast(msg)
    /** Use memory photo [cg] as the home wallpaper; -1 for the theme's own. */
    fun setWallpaper(cg: Int) {}

    fun sfx(kind: Sfx)
}

enum class Sfx { TAP, POP, NOTIFY, SHUTTER, SUCCESS, ERROR, COIN, SCENE, MESSAGE, RING }
