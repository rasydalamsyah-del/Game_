package com.rudi.game.phone

import android.content.Context
import android.graphics.Typeface
import android.util.TypedValue
import android.view.Gravity
import android.widget.TextView
import com.rudi.game.data.GameSettings

enum class Wallpaper { SENJA, FAJAR, NEON, KERTAS }
enum class IconShape(val label: String) { CIRCLE("Bulat"), SQUIRCLE("Squircle"), ROUNDED("Kotak"), DROP("Tetes") }
enum class IconStyle { COLOR, LIGHT, GLASS, INK }

/** A complete look for the in-game phone. Picked in Pengaturan > Tema. */
data class PhoneTheme(
    val id: Int,
    val name: String,
    val desc: String,
    val dark: Boolean,
    val wallpaper: Wallpaper,
    val shape: IconShape,
    val style: IconStyle,
    val font: Typeface,
    val titleFont: Typeface,
    val bg: Int,
    val surface: Int,
    val surface2: Int,
    val text: Int,
    val textDim: Int,
    val accent: Int,
    val onAccent: Int,
    val bar: Int,
    val barText: Int,
    val tintBars: Boolean,
    val bubbleMe: Int,
    val bubbleMeText: Int,
    val bubbleThem: Int,
    val bubbleThemText: Int,
    val homeText: Int,
    val homeShadow: Int,
    val widget: Int,
    val widgetText: Int,
    val dock: Int,
)

object Themes {
    private val sans = Typeface.create("sans-serif", Typeface.NORMAL)
    private val medium = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    private val serif = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
    private val serifBold = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    private val condensed = Typeface.create("sans-serif-condensed", Typeface.NORMAL)
    private val condensedBold = Typeface.create("sans-serif-condensed", Typeface.BOLD)

    val all = listOf(
        PhoneTheme(0, "Senja", "Langit jingga keunguan, ikon bulat penuh warna.", true,
            Wallpaper.SENJA, IconShape.CIRCLE, IconStyle.COLOR, sans, medium,
            bg = 0xFF15112A.toInt(), surface = 0xFF221C3E.toInt(), surface2 = 0xFF2C2550.toInt(),
            text = 0xFFFFFFFF.toInt(), textDim = 0x99FFFFFF.toInt(), accent = 0xFF8C6CF0.toInt(), onAccent = 0xFFFFFFFF.toInt(),
            bar = 0xFF1E1640.toInt(), barText = 0xFFFFFFFF.toInt(), tintBars = true,
            bubbleMe = 0xFF7C5CE0.toInt(), bubbleMeText = 0xFFFFFFFF.toInt(), bubbleThem = 0xFF221C3E.toInt(), bubbleThemText = 0xFFFFFFFF.toInt(),
            homeText = 0xFFFFFFFF.toInt(), homeShadow = 0x99000000.toInt(), widget = 0xF5FFF0E6.toInt(), widgetText = 0xFF5A3C78.toInt(), dock = 0x33FFFFFF),
        PhoneTheme(1, "Fajar", "Pagi yang terang, ikon putih bersih dengan simbol berwarna.", false,
            Wallpaper.FAJAR, IconShape.SQUIRCLE, IconStyle.LIGHT, sans, medium,
            bg = 0xFFF7F4EF.toInt(), surface = 0xFFFFFFFF.toInt(), surface2 = 0xFFEFEAE2.toInt(),
            text = 0xFF2A2433.toInt(), textDim = 0xBB2A2433.toInt(), accent = 0xFFC2552E.toInt(), onAccent = 0xFFFFFFFF.toInt(),
            bar = 0xFFFFFFFF.toInt(), barText = 0xFF2A2433.toInt(), tintBars = false,
            bubbleMe = 0xFFC2552E.toInt(), bubbleMeText = 0xFFFFFFFF.toInt(), bubbleThem = 0xFFFFFFFF.toInt(), bubbleThemText = 0xFF2A2433.toInt(),
            homeText = 0xFF2A2433.toInt(), homeShadow = 0x55FFFFFF, widget = 0xE6FFFFFF.toInt(), widgetText = 0xFF2A2433.toInt(), dock = 0x66FFFFFF),
        PhoneTheme(2, "Neon Malam", "Kota malam dengan cahaya neon, ikon kaca gelap.", true,
            Wallpaper.NEON, IconShape.ROUNDED, IconStyle.GLASS, condensed, condensedBold,
            bg = 0xFF07080F.toInt(), surface = 0xFF111427.toInt(), surface2 = 0xFF1A1E38.toInt(),
            text = 0xFFE8F6FF.toInt(), textDim = 0x99E8F6FF.toInt(), accent = 0xFF2EF2D0.toInt(), onAccent = 0xFF061015.toInt(),
            bar = 0xFF0B0D1C.toInt(), barText = 0xFF2EF2D0.toInt(), tintBars = false,
            bubbleMe = 0xFF1C5E70.toInt(), bubbleMeText = 0xFFE8F6FF.toInt(), bubbleThem = 0xFF1A1E38.toInt(), bubbleThemText = 0xFFE8F6FF.toInt(),
            homeText = 0xFFE8F6FF.toInt(), homeShadow = 0xCC000000.toInt(), widget = 0xCC0B0D1C.toInt(), widgetText = 0xFF2EF2D0.toInt(), dock = 0x2A2EF2D0),
        PhoneTheme(3, "Kertas", "Tenang dan klasik seperti buku catatan, huruf serif, ikon tinta.", false,
            Wallpaper.KERTAS, IconShape.DROP, IconStyle.INK, serif, serifBold,
            bg = 0xFFF3EBDD.toInt(), surface = 0xFFFBF6EC.toInt(), surface2 = 0xFFE9DFCC.toInt(),
            text = 0xFF2E2A24.toInt(), textDim = 0xBB2E2A24.toInt(), accent = 0xFF9C3B2E.toInt(), onAccent = 0xFFFBF6EC.toInt(),
            bar = 0xFFF3EBDD.toInt(), barText = 0xFF2E2A24.toInt(), tintBars = false,
            bubbleMe = 0xFF2E2A24.toInt(), bubbleMeText = 0xFFFBF6EC.toInt(), bubbleThem = 0xFFFBF6EC.toInt(), bubbleThemText = 0xFF2E2A24.toInt(),
            homeText = 0xFF2E2A24.toInt(), homeShadow = 0x00000000, widget = 0xFFFBF6EC.toInt(), widgetText = 0xFF2E2A24.toInt(), dock = 0x33FFFFFF),
    )

    /** The theme in use plus the player's own size and shape choices. */
    data class Active(val t: PhoneTheme, val iconDp: Int, val textScale: Float, val shape: IconShape)

    var cur: Active = Active(all[0], 56, 1f, all[0].shape)
        private set

    fun load(c: Context): Active {
        val s = GameSettings(c)
        var t = all.getOrElse(s.theme) { all[0] }
        // Over a memory photo (dusk colours) light names with a shadow read in every theme.
        if (s.wallCg >= 0 && android.graphics.Color.luminance(t.homeText) < 0.5f)
            t = t.copy(homeText = 0xFFFFFFFF.toInt(), homeShadow = 0xB3000000.toInt())
        val shape = if (s.iconShape in IconShape.values().indices) IconShape.values()[s.iconShape] else t.shape
        com.rudi.game.ui.TextLook.load(c)
        // Under "Teks kontras tinggi" the theme's dim text is drawn at full strength.
        if (com.rudi.game.ui.TextLook.contrast) t = t.copy(textDim = t.text)
        cur = Active(t, ICON_SIZES[s.iconSize.coerceIn(0, 2)], TEXT_SCALES[s.textScale.coerceIn(0, 2)], shape)
        return cur
    }

    val ICON_SIZES = intArrayOf(48, 56, 64)
    val TEXT_SCALES = com.rudi.game.ui.TextLook.SCALES
    val SIZE_NAMES = com.rudi.game.ui.TextLook.SIZE_NAMES
}

/** Phone text: theme font, player's text size. Story words are fitted to the player (see Persona). */
fun Context.ptext(str: String, sp: Float, color: Int = Themes.cur.t.text, bold: Boolean = false, gravity: Int = Gravity.START): TextView =
    TextView(this).apply {
        text = com.rudi.game.story.Persona.text(str)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sp * Themes.cur.textScale)
        // "Teks kontras tinggi": a faint colour (the times in chat bubbles, "???") is drawn solid.
        setTextColor(if (com.rudi.game.ui.TextLook.contrast && android.graphics.Color.alpha(color) < 0xF0) color or 0xFF000000.toInt() else color)
        typeface = com.rudi.game.ui.TextLook.face(if (bold) Themes.cur.t.titleFont else Themes.cur.t.font, strong = bold)
        this.gravity = gravity
    }
