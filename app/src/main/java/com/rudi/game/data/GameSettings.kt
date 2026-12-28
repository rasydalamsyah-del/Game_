package com.rudi.game.data

import android.content.Context

/** Player preferences, kept on the phone between sessions. */
class GameSettings(private val context: Context) {
    private val p = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    /** 0 = slowest, 100 = instant. */
    var textSpeed: Int
        get() = p.getInt("textSpeed", 60)
        set(v) = p.edit().putInt("textSpeed", v).apply()

    /** Seconds to wait on a finished line in Auto mode (1..10). */
    var autoDelay: Int
        get() = p.getInt("autoDelay", 3)
        set(v) = p.edit().putInt("autoDelay", v).apply()

    var musicVolume: Int
        get() = p.getInt("musicVolume", 70)
        set(v) = p.edit().putInt("musicVolume", v).apply()

    var sfxVolume: Int
        get() = p.getInt("sfxVolume", 80)
        set(v) = p.edit().putInt("sfxVolume", v).apply()

    /** How solid the scene text box is, 50..100 percent. */
    var boxOpacity: Int
        get() = p.getInt("boxOpacity", 92)
        set(v) = p.edit().putInt("boxOpacity", v.coerceIn(50, 100)).apply()

    /**
     * How chat messages appear once a chat is opened: 0 all play by themselves, 1 a tap
     * for each bubble, 2 one tap plays on until your own message (a tap sends it),
     * 3 one tap plays on until your choice.
     */
    var chatMode: Int
        get() = p.getInt("chatMode", 3)
        set(v) = p.edit().putInt("chatMode", v.coerceIn(0, 3)).apply()

    /** The home-screen clock: analog (the default) or digital. */
    var clockDigital: Boolean
        get() = p.getBoolean("clockDigital", false)
        set(v) = p.edit().putBoolean("clockDigital", v).apply()

    var skipRead: Boolean
        get() = p.getBoolean("skipRead", false)
        set(v) = p.edit().putBoolean("skipRead", v).apply()

    var vibrate: Boolean
        get() = p.getBoolean("vibrate", true)
        set(v) = p.edit().putBoolean("vibrate", v).apply()

    /** The need bars on the home screen, left open or folded away by the player. */
    var needsOpen: Boolean
        get() = p.getBoolean("needsOpen", false)
        set(v) = p.edit().putBoolean("needsOpen", v).apply()

    /** Getar saat telepon masuk: the phone in the game vibrates while it rings (on from the start). */
    var vibrateRing: Boolean
        get() = p.getBoolean("vibrateRing", true)
        set(v) = p.edit().putBoolean("vibrateRing", v).apply()

    /**
     * Gerakan latar. Until the player sets it, it follows the phone: off when Android's animations are
     * turned off (Hapus animasi, often for motion sickness) or Penghemat baterai is on.
     */
    var backgroundMotion: Boolean
        get() = if (p.contains("bgMotion")) p.getBoolean("bgMotion", true) else phoneAllowsMotion()
        set(v) = p.edit().putBoolean("bgMotion", v).apply()
    /** Whether Gerakan latar is still left to the phone's own settings. */
    val motionFollowsPhone: Boolean get() = !p.contains("bgMotion")
    private fun phoneAllowsMotion(): Boolean {
        val animators = if (android.os.Build.VERSION.SDK_INT >= 26) android.animation.ValueAnimator.areAnimatorsEnabled()
            else runCatching { android.provider.Settings.Global.getFloat(context.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f }.getOrDefault(true)
        val saver = (context.getSystemService(Context.POWER_SERVICE) as? android.os.PowerManager)?.isPowerSaveMode == true
        return animators && !saver
    }

    /** Kecepatan suara pembaca, in percent (50 = half speed, 200 = twice). */
    var voiceRate: Int
        get() = p.getInt("voiceRate", 100)
        set(v) = p.edit().putInt("voiceRate", v).apply()
    /** Volume suara pembaca, in percent of the phone's media volume. */
    var voiceVolume: Int
        get() = p.getInt("voiceVolume", 100)
        set(v) = p.edit().putInt("voiceVolume", v).apply()

    /** "Bacakan teks cerita": story lines are read aloud by the phone's own voice (id-ID). */
    var readAloud: Boolean
        get() = p.getBoolean("readAloud", false)
        set(v) = p.edit().putBoolean("readAloud", v).apply()

    /** "Beri tahu sebelum adegan sedih": a short notice before a scene full of goodbyes. Off by default. */
    var sadNotice: Boolean
        get() = p.getBoolean("sadNotice", false)
        set(v) = p.edit().putBoolean("sadNotice", v).apply()

    /** "Pengingat acara": a notice before today's appointments and a question before skipping one. */
    var reminders: Boolean
        get() = p.getBoolean("reminders", true)
        set(v) = p.edit().putBoolean("reminders", v).apply()

    /** "Huruf mudah dibaca": Atkinson Hyperlegible for all text. */
    var readableFont: Boolean
        get() = p.getBoolean("readableFont", false)
        set(v) = p.edit().putBoolean("readableFont", v).apply()

    /** "Teks kontras tinggi": dim text at full strength, a solid story box and outlined story text. */
    var highContrast: Boolean
        get() = p.getBoolean("highContrast", false)
        set(v) = p.edit().putBoolean("highContrast", v).apply()

    /** "Mini game santai": the Kerja mini games run without a clock and always score 80. */
    var relaxedGames: Boolean
        get() = p.getBoolean("relaxedGames", false)
        set(v) = p.edit().putBoolean("relaxedGames", v).apply()

    /** Phone theme index (see phone.Themes). */
    var theme: Int
        get() = p.getInt("theme", 0)
        set(v) = p.edit().putInt("theme", v).apply()

    /** A memory photo (Galeri > Kenangan) used as the home wallpaper; -1 for the theme's own. */
    var wallCg: Int
        get() = p.getInt("wallCg", -1)
        set(v) = p.edit().putInt("wallCg", v).apply()

    /** 0 small, 1 medium, 2 large. */
    var iconSize: Int
        get() = p.getInt("iconSize", 1)
        set(v) = p.edit().putInt("iconSize", v).apply()

    /** Pilihan yang pernah diambil: a small "✓ pernah dipilih" on answers taken in any game (on from the start). */
    var markPicked: Boolean
        get() = p.getBoolean("markPicked", true)
        set(v) = p.edit().putBoolean("markPicked", v).apply()

    /** 0 small, 1 normal, 2 large. */
    var textScale: Int
        get() = p.getInt("textScale", 1)
        set(v) = p.edit().putInt("textScale", v).apply()

    /** -1 follows the theme, otherwise an IconShape index. */
    var iconShape: Int
        get() = p.getInt("iconShape", -1)
        set(v) = p.edit().putInt("iconShape", v).apply()

    /** The title's "Ketuk layar untuk mulai" was tapped once; later the menu comes by itself. */
    var splashSeen: Boolean
        get() = p.getBoolean("splashSeen", false)
        set(v) = p.edit().putBoolean("splashSeen", v).apply()

    var tipsShown: Boolean
        get() = p.getBoolean("tipsShown", false)
        set(v) = p.edit().putBoolean("tipsShown", v).apply()

    /** The small first-time guides already shown (story/Panduan.kt). */
    var guidesSeen: Set<String>
        get() = p.getStringSet("guidesSeen", emptySet())?.toSet() ?: emptySet()
        set(v) = p.edit().putStringSet("guidesSeen", v.toSet()).apply()

    fun reset() = p.edit().clear().apply()

    companion object {
        /** Characters per second for a text-speed value; infinity means show at once. */
        fun charsPerSecond(speed: Int): Float =
            if (speed >= 100) Float.POSITIVE_INFINITY else 8f + speed * 0.9f

        fun speedName(speed: Int): String = when {
            speed >= 100 -> "Instan"
            speed >= 75 -> "Cepat"
            speed >= 40 -> "Sedang"
            speed >= 15 -> "Lambat"
            else -> "Sangat lambat"
        }
    }
}
