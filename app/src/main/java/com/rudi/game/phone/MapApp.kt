package com.rudi.game.phone

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.view.Gravity
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.VelocityTracker
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.OverScroller
import com.rudi.game.story.Content
import com.rudi.game.story.Place
import com.rudi.game.story.Slot
import com.rudi.game.story.World
import com.rudi.game.story.shopsAt
import com.rudi.game.ui.bounceOnPress
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.haptic
import com.rudi.game.ui.roundRect
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Peta: the drawn town, bigger than the screen. Drag to move around, pinch to
 * zoom, tap a pin to see if the place is open and how long the trip takes,
 * then go there to trigger its scenes.
 */
class MapApp(private val h: PhoneHost, private val focus: String = "") {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine
    private var selected: Place? = null
    private var filter = "semua"
    private lateinit var sheet: LinearLayout
    private lateinit var chips: LinearLayout
    private lateinit var map: TownMap
    private lateinit var legend: View

    fun build(): View {
        val root = FrameLayout(c)
        map = TownMap(c) { p -> pick(p) }
        root.addView(map, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))

        // Filter chips along the top.
        chips = W.row(c).apply { setPadding(c.dp(12), c.dp(10), c.dp(12), c.dp(10)) }
        val chipScroll = HorizontalScrollView(c).apply {
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            addView(chips)
        }
        root.addView(chipScroll, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP))
        chipScroll.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ -> map.setPads(v.height.toFloat(), map.padBottom) }
        buildChips()

        // A round button that brings the map back to where you are.
        val me = MeButton(c).apply {
            background = roundRect(t.surface, c.dpf(22), if (t.dark) 0x30FFFFFF else 0x22000000, c.dp(1))
            elevation = c.dpf(4)
            contentDescription = "Posisiku"
            isClickable = true
            bounceOnPress()
            setOnClickListener {
                haptic(); h.sfx(Sfx.TAP)
                val here = Content.places.firstOrNull { it.id == e.w.location } ?: return@setOnClickListener
                selected = here; showSheet(); map.centerOn(here, animate = true)
            }
        }
        root.addView(me, FrameLayout.LayoutParams(c.dp(44), c.dp(44), Gravity.TOP or Gravity.END).apply {
            setMargins(0, c.dp(60), c.dp(12), 0)
        })

        // "Keterangan": what the pin colours and marks mean. Opens a small card; a tap anywhere closes it.
        // A round "i" the size of the locate button, so it hides as little of the map as it can.
        val legendBtn = c.ptext("i", 20f, W.ink(Apps.MAP.color), bold = true, gravity = Gravity.CENTER).apply {
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD_ITALIC)
            background = roundRect(t.surface, c.dpf(22), if (t.dark) 0x30FFFFFF else 0x22000000, c.dp(1))
            contentDescription = "Keterangan peta"
            elevation = c.dpf(4)
            isClickable = true
            bounceOnPress()
            setOnClickListener { haptic(); h.sfx(Sfx.TAP); legend.visibility = if (legend.visibility == View.VISIBLE) View.GONE else View.VISIBLE }
        }
        root.addView(legendBtn, FrameLayout.LayoutParams(c.dp(44), c.dp(44), Gravity.TOP or Gravity.END).apply {
            setMargins(0, c.dp(112), c.dp(12), 0)
        })
        // "Daftar tempat": every place as a plain list, for TalkBack (the map itself is drawn) and for
        // anyone who would rather pick by name or see what is open now.
        val listBtn = c.ptext("☰", 19f, W.ink(Apps.MAP.color), bold = true, gravity = Gravity.CENTER).apply {
            background = roundRect(t.surface, c.dpf(22), if (t.dark) 0x30FFFFFF else 0x22000000, c.dp(1))
            contentDescription = "Daftar tempat"
            elevation = c.dpf(4)
            isClickable = true
            bounceOnPress()
            setOnClickListener { haptic(); h.sfx(Sfx.TAP); legend.visibility = View.GONE; openPlaceList() }
        }
        root.addView(listBtn, FrameLayout.LayoutParams(c.dp(44), c.dp(44), Gravity.TOP or Gravity.END).apply {
            setMargins(0, c.dp(164), c.dp(12), 0)
        })
        map.contentDescription = "Peta kota. Untuk memilih tempat dengan pembaca layar, pakai tombol Daftar tempat."
        legend = android.widget.ScrollView(c).apply {
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            visibility = View.GONE
            background = roundRect(t.surface, c.dpf(18))   // gives the shadow its shape
            clipToOutline = true
            elevation = c.dpf(10)
            addView(buildLegend())
        }
        root.addView(legend, FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.END).apply {
            setMargins(c.dp(12), c.dp(148), c.dp(64), c.dp(24))
        })

        sheet = W.card(c, 22f).apply { elevation = c.dpf(8) }
        root.addView(sheet, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM).apply {
            setMargins(c.dp(12), 0, c.dp(12), c.dp(30))
        })
        sheet.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ -> map.setPads(map.padTop, v.height + c.dpf(30 + 12)) }

        selected = Content.places.firstOrNull { it.id == focus } ?: Content.places.firstOrNull { it.id == e.w.location } ?: Content.places.first()
        map.follow(selected!!)
        showSheet()
        return h.nav.page(Apps.MAP.name, Apps.MAP.color, root)
    }

    /** The places you know (in the chosen filter), open ones first, each with its kind, hours and the trip. */
    private fun openPlaceList() {
        val list = W.col(c)
        val places = Content.places.filter { known(it) && (filter == "semua" || it.kind == filter) }
            .sortedWith(compareBy<Place>({ !e.placeOpen(it) }, { it.name }))
        for (p in places) {
            val here = p.id == e.w.location
            val open = e.placeOpen(p)
            val row = W.col(c).apply {
                background = roundRect(t.surface, c.dpf(14)); setPadding(c.dp(14), c.dp(10), c.dp(14), c.dp(10))
            }
            row.addView(c.ptext(p.name, 15.5f, t.text, bold = true))
            val info = listOfNotNull(KIND_LABELS[p.kind], if (here) "Kamu di sini" else if (open) "Buka" else "Tutup",
                if (!here) "${e.travelCost(p)} menit perjalanan" else null).joinToString(" · ")
            row.addView(c.ptext(info, 13f, if (open || here) t.textDim else W.ink(0xFFC0563A.toInt(), t.surface)))
            row.contentDescription = p.name + ". " + info
            W.tappable(row) { h.overlay.pop(); pick(p); map.centerOn(p, animate = true) }
            list.addView(row, W.lp().apply { bottomMargin = c.dp(8) })
        }
        if (places.isEmpty()) list.addView(c.ptext("Belum ada tempat di pilihan ini.", 14f, t.textDim))
        h.overlay.push(h.overlay.panel("Daftar tempat", list), fullHeight = true)
    }

    private fun pick(p: Place) {
        legend.visibility = View.GONE
        selected = p
        showSheet()
        map.reveal(p)
    }

    /** A crosshair: "show me where I am". */
    @SuppressLint("ViewConstructor")
    private inner class MeButton(context: Context) : View(context) {
        private val mp = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(cv: Canvas) {
            val cx = width / 2f; val cy = height / 2f
            mp.color = W.ink(Apps.MAP.color); mp.style = Paint.Style.STROKE; mp.strokeWidth = c.dpf(2); mp.strokeCap = Paint.Cap.ROUND
            cv.drawCircle(cx, cy, c.dpf(8), mp)
            val a = c.dpf(5); val b = c.dpf(12)
            cv.drawLine(cx, cy - b, cx, cy - a, mp); cv.drawLine(cx, cy + a, cx, cy + b, mp)
            cv.drawLine(cx - b, cy, cx - a, cy, mp); cv.drawLine(cx + a, cy, cx + b, cy, mp)
            mp.style = Paint.Style.FILL; cv.drawCircle(cx, cy, c.dpf(3), mp)
        }
    }

    // ------------------------------------------------------------------ legend

    /** A small drawn sample beside a legend line: a pin colour, a badge, the route or the "you" dot. */
    @SuppressLint("ViewConstructor")
    private inner class Swatch(context: Context, val paint: (Canvas, Float, Float, Paint) -> Unit) : View(context) {
        private val sp = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(cv: Canvas) { sp.reset(); sp.isAntiAlias = true; paint(cv, width / 2f, height / 2f, sp) }
    }

    /** The legend card: one line per pin colour the town really uses, then the states and marks. */
    private fun buildLegend(): View {
        val card = W.card(c, 18f).apply { setPadding(c.dp(14), c.dp(12), c.dp(16), c.dp(12)) }
        card.addView(c.ptext("Keterangan peta", 14.5f, t.text, bold = true))
        fun line(label: String, draw: (Canvas, Float, Float, Paint) -> Unit) {
            val r = W.row(c)
            r.addView(Swatch(c, draw), LinearLayout.LayoutParams(c.dp(38), c.dp(22)))
            r.addView(c.ptext(label, 13f, t.text), LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { leftMargin = c.dp(6) })
            card.addView(r, W.lp().apply { topMargin = c.dp(4) })
        }
        fun sub(text: String) = card.addView(c.ptext(text.uppercase(), 11f, t.textDim, bold = true).apply { letterSpacing = 0.1f }, W.lp().apply { topMargin = c.dp(10) })
        fun dot(color: Int) = { cv: Canvas, x: Float, y: Float, p: Paint -> p.color = color; cv.drawCircle(x, y, c.dpf(7), p) }

        sub("Warna pin")
        val kinds = Content.places.map { it.kind }.distinct()
        for (k in KIND_ORDER.filter { it in kinds } + kinds.filter { it !in KIND_ORDER }) line(KIND_LABELS[k] ?: "Lainnya", dot(kindColor(k)))
        sub("Keadaan")
        line("Tutup sekarang", dot(CLOSED))
        line(UNKNOWN) { cv, x, y, p ->
            p.color = if (t.dark) LOCKED_DARK else LOCKED_LIGHT; cv.drawCircle(x, y, c.dpf(7), p)
            p.color = 0xFFE8E4F2.toInt(); p.textSize = c.dpf(10); p.typeface = Typeface.DEFAULT_BOLD; p.textAlign = Paint.Align.CENTER
            cv.drawText("?", x, y + c.dpf(3.6f), p)
        }
        sub("Tanda")
        line(HERE) { cv, x, y, p -> hereDot(cv, x, y, p, 1f) }
        line("Rute dari tempatmu") { cv, x, y, p ->
            p.style = Paint.Style.STROKE; p.strokeWidth = c.dpf(3); p.strokeCap = Paint.Cap.ROUND; p.color = Apps.MAP.color
            p.pathEffect = android.graphics.DashPathEffect(floatArrayOf(c.dpf(5), c.dpf(4)), 0f)
            cv.drawLine(x - c.dpf(15), y, x + c.dpf(15), y, p)
        }
        line("Ada kejadian di sana sekarang") { cv, x, y, p -> badge(cv, x, y, p, "★", 0xFFE8A33D.toInt(), 0xFF1E1230.toInt()) }
        line("Jam acara hari ini") { cv, x, y, p -> badge(cv, x, y, p, "19.00", Apps.CALENDAR.color, 0xFFFFFFFF.toInt()) }

        card.isClickable = true
        card.setOnClickListener { legend.visibility = View.GONE }
        return card
    }

    private fun badge(cv: Canvas, x: Float, y: Float, p: Paint, text: String, fill: Int, ink: Int) {
        p.color = fill
        cv.drawRoundRect(RectF(x - c.dpf(17), y - c.dpf(8), x + c.dpf(17), y + c.dpf(8)), c.dpf(8), c.dpf(8), p)
        p.color = ink; p.textSize = c.dpf(9.5f); p.typeface = Typeface.DEFAULT_BOLD; p.textAlign = Paint.Align.CENTER
        cv.drawText(text, x, y + c.dpf(3.6f), p)
    }

    /** The "you are here" dot: a white ring around the map colour, scaled by [k]. */
    private fun hereDot(cv: Canvas, x: Float, y: Float, p: Paint, k: Float) {
        p.style = Paint.Style.FILL
        p.color = (Apps.MAP.color and 0x00FFFFFF) or 0x44000000; cv.drawCircle(x, y, c.dpf(10f * k), p)
        p.color = 0xFFFFFFFF.toInt(); cv.drawCircle(x, y, c.dpf(6.5f * k), p)
        p.color = Apps.MAP.color; cv.drawCircle(x, y, c.dpf(4.5f * k), p)
    }

    // ------------------------------------------------------------------ filters

    private val filters = listOf(
        "semua" to "Semua", "belanja" to "Belanja", "hiburan" to "Hiburan",
        "ibadah" to "Ibadah", "kesehatan" to "Kesehatan", "alam" to "Alam",
    )

    /** Whether [p] shows under the current filter. A place not yet known keeps its kind a secret. */
    private fun matches(p: Place) = filter == "semua" || (p.kind == filter && known(p))

    private fun buildChips() {
        chips.removeAllViews()
        for ((id, label) in filters) {
            val on = id == filter
            val fill = if (on) W.darkenFor(Apps.MAP.color) else t.surface
            val chip = c.ptext(label, 13f, if (on) 0xFFFFFFFF.toInt() else t.text, bold = true, gravity = Gravity.CENTER).apply {
                background = roundRect(fill, c.dpf(16), if (on) fill else (if (t.dark) 0x30FFFFFF else 0x22000000), c.dp(1))
                setPadding(c.dp(14), c.dp(7), c.dp(14), c.dp(7))
                elevation = c.dpf(2)
                isClickable = true
                bounceOnPress()
                setOnClickListener {
                    haptic(); h.sfx(Sfx.TAP)
                    filter = id; buildChips(); map.invalidate()
                }
            }
            chips.addView(chip, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { rightMargin = c.dp(8) })
        }
    }

    // -------------------------------------------------------------------- hours

    private fun known(p: Place) = e.isUnlocked("place:" + p.id, p.locked)

    private fun slotEnd(s: Slot): Int = Slot.values().getOrNull(s.ordinal + 1)?.start ?: 24 * 60

    private fun clock(m: Int) = if (m >= 24 * 60) "24.00" else World.clockText(m)

    /** Would [p] be open at minute [m] of the day, by its slots and hours alone? */
    private fun openAt(p: Place, m: Int) = Slot.of(m) in p.open && p.hours.let { it == null || m in it }

    /** "Jam buka 06.00–22.00", "Buka 24 jam", or null for home. */
    private fun hoursText(p: Place): String? {
        if (p.kind == "rumah" || p.open.isEmpty()) return null
        val slotFrom = p.open.minOf { if (it == Slot.PAGI) 0 else it.start }
        val slotTo = p.open.maxOf { slotEnd(it) }
        val hrs = p.hours
        var from = max(hrs?.first ?: 0, slotFrom)
        val to = min(if (hrs != null) hrs.last + 1 else 24 * 60, slotTo)
        if (from == 0 && to == 24 * 60) return "Buka 24 jam"
        if (from == 0) from = Slot.PAGI.start
        return "Jam buka ${clock(from)}–${clock(to)}"
    }

    /** When [p] opens next: "buka 08.00" today or "buka besok 07.00". */
    private fun nextOpening(p: Place): String {
        val now = e.w.minutes
        val starts = (p.open.map { it.start } + listOfNotNull(p.hours?.first)).distinct().sorted()
        starts.firstOrNull { it > now && openAt(p, it) }?.let { return "buka ${clock(it)}" }
        val first = starts.firstOrNull { openAt(p, it) } ?: return "belum tahu kapan buka"
        return "buka besok ${clock(first)}"
    }

    // -------------------------------------------------------------------- sheet

    /**
     * The card at the bottom, top to bottom: name and state, description,
     * opening hours, travel info, [travelNote], today's events, then the
     * actions row with "Pergi ke sini" and any [extraActions] beside it.
     */
    private fun showSheet() {
        val p = selected ?: return
        map.invalidate()
        sheet.removeAllViews()
        val isKnown = known(p)
        val here = p.id == e.w.location
        val open = e.placeOpen(p)
        val green = 0xFF30A46C.toInt(); val red = 0xFFE5484D.toInt()

        val top = W.row(c)
        top.addView(c.ptext(if (isKnown) p.name else UNKNOWN, 19f, t.text, bold = true), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        top.addView(when {
            !isKnown -> W.pill(c, "Terkunci", 0xFF6E6A80.toInt())
            here -> W.pill(c, HERE, Apps.MAP.color)
            open -> W.pill(c, "Buka", green)
            else -> W.pill(c, "Tutup", red)
        })
        sheet.addView(top)

        if (!isKnown) {
            sheet.addView(c.ptext("Tempat ini belum kamu ketahui. Ia akan terbuka seiring cerita.", 14f, t.textDim), W.lp().apply { topMargin = c.dp(4) })
            val go = W.button(c, "Pergi ke sini", color = Apps.MAP.color) {}
            W.disable(go, true)
            sheet.addView(go, W.lp().apply { topMargin = c.dp(12) })
            return
        }

        sheet.addView(c.ptext(p.desc, 14f, t.textDim), W.lp().apply { topMargin = c.dp(4) })
        hoursText(p)?.let { sheet.addView(c.ptext(it, 13f, t.textDim), W.lp().apply { topMargin = c.dp(6) }) }

        val info = when {
            !open && p.closedWhen.any { e.w.has(it) } -> p.closedText
            !open -> "Tutup · " + nextOpening(p)
            here -> "Sekarang ${e.w.slot.label} ${e.w.clock}"
            else -> {
                val arrive = e.w.minutes + e.travelCost(p)
                val from = Content.places.firstOrNull { it.id == e.w.location }?.name
                (if (from != null) "Dari $from: " else "Perjalanan ") +
                    "${e.travelCost(p)} menit · tiba ${clock(arrive)}" + if (!openAt(p, arrive)) " (sudah tutup)" else if (p.id == "rumah" && com.rudi.game.story.Kos.locksAt(e.w, arrive)) " (pintu kos sudah dikunci)" else ""
            }
        }
        sheet.addView(c.ptext(info, 13f, if (open) t.textDim else W.ink(red), bold = !open), W.lp().apply { topMargin = c.dp(2) })
        val tired = if (here) null else e.travelBlocked(p.id)
        if (!here && open) travelNote(p)?.let { sheet.addView(c.ptext(it, 13f, if (tired != null) W.ink(red) else t.textDim, bold = tired != null), W.lp().apply { topMargin = c.dp(2) }) }

        val events = e.calendarFor(e.w.day).filter { it.place == p.id }
        for (ev in events) sheet.addView(c.ptext("Hari ini ${ev.time}: ${ev.title}", 13.5f, W.ink(Apps.CALENDAR.color), bold = true), W.lp().apply { topMargin = c.dp(4) })

        val hasScene = if (here) e.sceneHere() != null else false
        val actions = W.row(c)
        val go = W.button(c, if (here) (if (hasScene) "Lihat yang terjadi" else "Kamu sudah di sini") else "Pergi ke sini", color = Apps.MAP.color) { go(p) }
        W.disable(go, !open || (here && !hasScene) || tired != null)
        actions.addView(go, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        for (b in extraActions(p)) actions.addView(b, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { leftMargin = c.dp(8) })
        sheet.addView(actions, W.lp().apply { topMargin = c.dp(12) })
    }

    // Two spots that other parts of the game fill in; the sheet above lays them out.

    /** One extra line under the travel info for a trip to [p], e.g. "Energi -N". Null shows nothing. */
    private fun travelNote(p: Place): String? =
        "Energi -${e.travelEnergy(p)}" + (e.travelBlocked(p.id)?.let { "\n$it" } ?: "")

    /**
     * Extra buttons in the actions row beside "Pergi ke sini", each taking an
     * equal share of the width, e.g. "Belanja di sini" while a shop at [p] is open.
     * Call [showSheet] after anything they change.
     */
    private fun extraActions(p: Place): List<View> {
        val out = ArrayList<View>()
        if (e.shopsAt(p.id).isNotEmpty()) out += W.button(c, "Lihat toko", filled = false, color = Apps.BELANJA.color) { openShopAt(h, p.id) }
        // Things to do here (e.g. a workout at the gym), once you are there.
        // At home there are many: one button opens the Rumah app instead of a crowded row.
        if (p.id == "rumah" && p.id == e.w.location) {
            out += W.button(c, "Kegiatan di rumah", filled = false, color = Apps.HOME.color) { h.openApp(Apps.HOME.id) }
            return out
        }
        if (p.id == e.w.location) for (a in com.rudi.game.story.HomeLife.at(p.id).filter { com.rudi.game.story.HomeLife.offered(e.w, it) }) {
            val b = W.button(c, a.label.removeSuffix(" di gym"), filled = false, color = Apps.HOME.color) {
                h.unlessSkipping(a.minutes, a.label.replaceFirstChar { it.lowercase() } + " (" + com.rudi.game.story.Reminders.duration(a.minutes) + ")", dest = a.place) {
                    val r = com.rudi.game.story.HomeLife.doIt(e, a)
                    h.toast(r ?: com.rudi.game.story.HomeLife.blocked(e, a) ?: ""); h.changed(); showSheet()
                }
            }
            W.disable(b, com.rudi.game.story.HomeLife.blocked(e, a) != null)
            out += b
        }
        return out
    }

    private fun go(p: Place) {
        // A trip that would make you miss one of today's appointments asks first.
        if (p.id != e.w.location && e.placeOpen(p) && e.travelBlocked(p.id) == null) {
            h.unlessSkipping(e.travelCost(p), "pergi ke ${p.name} (${com.rudi.game.story.Reminders.duration(e.travelCost(p))})", dest = p.id) { trip(p) }
        } else trip(p)
    }

    private fun trip(p: Place) {
        val from = Content.places.firstOrNull { it.id == e.w.location }
        if (from != null && p.id != e.w.location && e.placeOpen(p) && e.travelBlocked(p.id) == null) {
            // Show the trip first: your marker moves across the town, then you arrive.
            sheet.animate().alpha(0f).setDuration(150).withEndAction { sheet.visibility = View.INVISIBLE }.start()
            h.toast("Menuju ${p.name}... (ketuk peta untuk langsung tiba)")
            map.animateTrip(from, p, e.travelCost(p)) {
                sheet.visibility = View.VISIBLE; sheet.alpha = 0f; sheet.animate().alpha(1f).setDuration(200).start()
                arrive(p)
            }
            return
        }
        arrive(p)
    }

    private fun arrive(p: Place) {
        val scene = if (p.id == e.w.location) e.sceneHere() else e.travel(p.id)
        h.changed()
        if (scene != null) {
            h.playScene(scene.title, Content.backdrop(scene.id, p.id), scene.lines) { e.finishScene(scene); h.changed(); showSheet() }
        } else {
            h.toast("Kamu tiba di ${p.name}")
            showSheet()
        }
    }

    // ---------------------------------------------------------------- the map

    private class Badge(val text: String, val waiting: Boolean, val rect: RectF)

    /**
     * The drawn town, [MAP_W] x [MAP_H] dp at zoom 1: hills in the north-east,
     * the river down the middle, homes west of it, the town centre east of
     * it, the railway and the beach in the south. Pins and labels are drawn at
     * screen size on top, and labels are placed so they never cover a pin, a
     * badge or each other (a label with no free spot waits for a closer zoom).
     */
    @SuppressLint("ViewConstructor")
    private inner class TownMap(context: Context, val onPick: (Place) -> Unit) : View(context), com.rudi.game.DebugTargets {

        /** Pins on screen for the emulator tap test: "Pin <name>" at the point a tap picks it. */
        override fun debugTargets() = Content.places
            .filter { (matches(it) || it.id == selected?.id || it.id == e.w.location) && known(it) }
            .map { Triple(sx(it.x), sy(it.y) - c.dpf(14), "Pin " + it.name) }

        private val d = context.resources.displayMetrics.density
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private val tp = Paint(Paint.ANTI_ALIAS_FLAG)
        private val path = Path()
        private val r = RectF()
        private val spur = FloatArray(2)
        private var pulse = 0f
        private val anim = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1400; repeatCount = ValueAnimator.INFINITE
            addUpdateListener { pulse = it.animatedValue as Float; invalidate() }
        }

        // View state: the zoom (1 = one map dp per screen dp) and the scroll offset in pixels.
        private var zoom = 0.72f   // opens a little zoomed out, so more of the town shows at first
        private var ox = 0f
        private var oy = 0f
        var padTop = 0f; private set
        var padBottom = 0f; private set
        private var followPlace: Place? = null
        private var revealPlace: Place? = null
        private var panAnim: ValueAnimator? = null

        private val scroller = OverScroller(context)
        private var velocity: VelocityTracker? = null
        private val slop = ViewConfiguration.get(context).scaledTouchSlop.toFloat()
        private var downX = 0f
        private var downY = 0f
        private var lastX = 0f
        private var lastY = 0f
        private var dragging = false
        private var multi = false
        private val scaler = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(det: ScaleGestureDetector): Boolean {
                zoomBy(det.scaleFactor, det.focusX, det.focusY); return true
            }
        })
        private val labels = HashMap<Place, RectF>()

        override fun onAttachedToWindow() { super.onAttachedToWindow(); anim.start() }
        override fun onDetachedFromWindow() { anim.cancel(); panAnim?.cancel(); tripEnd?.invoke(); super.onDetachedFromWindow() }

        // ------------------------------------------------------------ geometry

        private val unit get() = d * zoom
        private fun sx(nx: Float) = nx * MAP_W * unit - ox
        private fun sy(ny: Float) = ny * MAP_H * unit - oy
        private val minZoom get() = if (width == 0) 0.5f else max(width / (MAP_W * d), height / (MAP_H * d)).coerceIn(0.35f, 1f)
        private val maxZoom = 1.8f

        private fun clampX(x: Float): Float {
            val mw = MAP_W * unit
            return if (mw <= width) (mw - width) / 2 else x.coerceIn(0f, mw - width)
        }
        private fun clampY(y: Float): Float {
            val lo = -padTop; val hi = MAP_H * unit - height + padBottom
            return if (hi < lo) (lo + hi) / 2 else y.coerceIn(lo, hi)
        }
        private fun clamp() { ox = clampX(ox); oy = clampY(oy) }

        /** Room the chips (top) and the sheet (bottom) take over the map. */
        fun setPads(top: Float, bottom: Float) {
            if (top == padTop && bottom == padBottom) return
            padTop = top; padBottom = bottom
            val f = followPlace
            if (f != null) centerOn(f, animate = false, keepFollow = true) else clamp()
            revealPlace?.let { reveal(it) }
            invalidate()
        }

        /** Keep [pl] centred until the player moves the map or picks a pin. */
        // A trip in progress: from, to and how far along (0..1); a tap skips to the end.
        private var tripFrom: Place? = null
        private var tripTo: Place? = null
        private var tripT = 0f
        private var tripAnim: ValueAnimator? = null
        private var tripEnd: (() -> Unit)? = null

        /** Move your marker from [from] to [to] along a gentle curve, longer for longer trips; then [done]. */
        fun animateTrip(from: Place, to: Place, minutes: Int, done: () -> Unit) {
            tripAnim?.cancel()
            tripFrom = from; tripTo = to; tripT = 0f
            var finished = false
            val end = { if (!finished) { finished = true; tripAnim?.cancel(); tripFrom = null; tripTo = null; tripEnd = null; invalidate(); done() } }
            tripEnd = end
            tripAnim = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = (900L + minutes * 30L).coerceAtMost(2800L)
                interpolator = android.view.animation.AccelerateDecelerateInterpolator()
                addUpdateListener {
                    tripT = it.animatedValue as Float
                    val (nx, ny) = tripPoint(tripT)
                    ox = clampX(nx * MAP_W * unit - width / 2f)
                    oy = clampY(ny * MAP_H * unit - (padTop + height - padBottom) / 2f)
                    invalidate()
                }
                addListener(object : android.animation.AnimatorListenerAdapter() {
                    override fun onAnimationEnd(a: android.animation.Animator) { if (tripFrom != null) end() }
                })
                start()
            }
        }

        /** Where the trip is at [k], in map fractions: a quadratic curve bowed a little to one side. */
        private fun tripPoint(k: Float): Pair<Float, Float> {
            val a = tripFrom ?: return 0f to 0f; val b = tripTo ?: return 0f to 0f
            return curvePoint(a, b, k)
        }

        /** A point [k] (0..1) along the gentle curve from [a] to [b], in map fractions; trips and the route preview share it. */
        private fun curvePoint(a: Place, b: Place, k: Float): Pair<Float, Float> {
            val mx = (a.x + b.x) / 2 - (b.y - a.y) * 0.18f
            val my = (a.y + b.y) / 2 + (b.x - a.x) * 0.18f * (MAP_W / MAP_H)
            val u = 1 - k
            return (u * u * a.x + 2 * u * k * mx + k * k * b.x) to (u * u * a.y + 2 * u * k * my + k * k * b.y)
        }

        private fun drawTrip(cv: Canvas) {
            if (tripFrom == null) return
            val path = Path(); val done = Path()
            val steps = 40
            for (i in 0..steps) {
                val (nx, ny) = tripPoint(i / steps.toFloat())
                if (i == 0) path.moveTo(sx(nx), sy(ny)) else path.lineTo(sx(nx), sy(ny))
                if (i / steps.toFloat() <= tripT) { if (i == 0) done.moveTo(sx(nx), sy(ny)) else done.lineTo(sx(nx), sy(ny)) }
            }
            p.style = Paint.Style.STROKE; p.strokeCap = Paint.Cap.ROUND
            p.strokeWidth = c.dpf(4); p.color = (Apps.MAP.color and 0x00FFFFFF) or 0x55000000
            p.pathEffect = android.graphics.DashPathEffect(floatArrayOf(c.dpf(2), c.dpf(9)), 0f); cv.drawPath(path, p)
            p.pathEffect = null; p.color = Apps.MAP.color; p.strokeWidth = c.dpf(5); cv.drawPath(done, p)
            p.style = Paint.Style.FILL
            val (nx, ny) = tripPoint(tripT)
            val x = sx(nx); val y = sy(ny)
            p.color = 0x44000000; cv.drawCircle(x, y + c.dpf(3), c.dpf(13), p)
            p.color = 0xFFFFFFFF.toInt(); cv.drawCircle(x, y, c.dpf(13), p)
            p.color = Apps.MAP.color; cv.drawCircle(x, y, c.dpf(10), p)
            // A tiny walking figure inside the marker.
            p.color = 0xFFFFFFFF.toInt(); cv.drawCircle(x, y - c.dpf(4.5f), c.dpf(2.4f), p)
            p.style = Paint.Style.STROKE; p.strokeWidth = c.dpf(2f)
            val swing = kotlin.math.sin(tripT * 40f) * c.dpf(2.5f)
            cv.drawLine(x, y - c.dpf(2f), x, y + c.dpf(2.5f), p)
            cv.drawLine(x, y + c.dpf(2.5f), x - c.dpf(2f) + swing, y + c.dpf(6.5f), p)
            cv.drawLine(x, y + c.dpf(2.5f), x + c.dpf(2f) - swing, y + c.dpf(6.5f), p)
            p.style = Paint.Style.FILL
        }

        fun follow(pl: Place) { followPlace = pl; if (width > 0) centerOn(pl, animate = false, keepFollow = true) }

        /** Bring [pl] into the part of the map the sheet and chips don't cover, if it isn't already. */
        fun reveal(pl: Place) {
            followPlace = null
            revealPlace = pl
            if (width == 0) return
            val x = sx(pl.x); val y = sy(pl.y)
            val ok = x in c.dpf(36)..(width - c.dpf(36)) && y in (padTop + c.dpf(56))..(height - padBottom - c.dpf(16))
            if (!ok) centerOn(pl, animate = true)
        }

        fun centerOn(pl: Place, animate: Boolean, keepFollow: Boolean = false) {
            if (!keepFollow) followPlace = null
            if (width == 0) { followPlace = pl; return }
            val tx = clampX(pl.x * MAP_W * unit - width / 2f)
            val band = (padTop + height - padBottom) / 2f
            val ty = clampY(pl.y * MAP_H * unit - band + c.dpf(18))
            panAnim?.cancel(); scroller.forceFinished(true)
            if (!animate) { ox = tx; oy = ty; invalidate(); return }
            val x0 = ox; val y0 = oy
            panAnim = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 380
                interpolator = DecelerateInterpolator()
                addUpdateListener { val k = it.animatedValue as Float; ox = x0 + (tx - x0) * k; oy = y0 + (ty - y0) * k; invalidate() }
                start()
            }
        }

        private fun zoomBy(f: Float, fx: Float, fy: Float) {
            val nz = (zoom * f).coerceIn(minZoom, maxZoom)
            if (nz == zoom) return
            val k = nz / zoom
            ox = (ox + fx) * k - fx; oy = (oy + fy) * k - fy
            zoom = nz; clamp(); invalidate()
        }

        override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
            super.onSizeChanged(w, h, oldw, oldh)
            zoom = zoom.coerceIn(minZoom, maxZoom)
            val f = followPlace
            if (f != null) centerOn(f, animate = false, keepFollow = true) else clamp()
        }

        override fun computeScroll() {
            if (scroller.computeScrollOffset()) {
                ox = clampX(scroller.currX.toFloat()); oy = clampY(scroller.currY.toFloat())
                postInvalidateOnAnimation()
            }
        }

        // ---------------------------------------------------------------- touch

        @SuppressLint("ClickableViewAccessibility")
        override fun onTouchEvent(ev: MotionEvent): Boolean {
            scaler.onTouchEvent(ev)
            val vt = velocity ?: VelocityTracker.obtain().also { velocity = it }
            vt.addMovement(ev)
            when (ev.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    tripEnd?.let { it(); return true }   // a tap during a trip arrives at once
                    legend.visibility = View.GONE
                    scroller.forceFinished(true); panAnim?.cancel()
                    downX = ev.x; downY = ev.y; lastX = ev.x; lastY = ev.y
                    dragging = false; multi = false
                    parent?.requestDisallowInterceptTouchEvent(true)
                }
                MotionEvent.ACTION_POINTER_DOWN -> { multi = true; dragging = true; followPlace = null; revealPlace = null }
                MotionEvent.ACTION_POINTER_UP -> {
                    val keep = if (ev.actionIndex == 0) 1 else 0
                    lastX = ev.getX(keep); lastY = ev.getY(keep)
                }
                MotionEvent.ACTION_MOVE -> {
                    val x = ev.getX(0); val y = ev.getY(0)
                    if (!dragging && hypot(x - downX, y - downY) > slop) { dragging = true; followPlace = null; revealPlace = null; lastX = x; lastY = y }
                    if (dragging && ev.pointerCount == 1 && !scaler.isInProgress) {
                        ox = clampX(ox - (x - lastX)); oy = clampY(oy - (y - lastY)); invalidate()
                    }
                    lastX = x; lastY = y
                }
                MotionEvent.ACTION_UP -> {
                    if (!dragging && !multi) tap(ev.x, ev.y)
                    else if (!multi) {
                        vt.computeCurrentVelocity(1000)
                        val mw = MAP_W * unit; val mh = MAP_H * unit
                        scroller.fling(ox.toInt(), oy.toInt(), -vt.xVelocity.toInt(), -vt.yVelocity.toInt(),
                            min(0f, clampX(0f)).toInt(), max(0f, mw - width).toInt(),
                            (-padTop).toInt(), max(-padTop, mh - height + padBottom).toInt())
                        postInvalidateOnAnimation()
                    }
                    vt.recycle(); velocity = null
                }
                MotionEvent.ACTION_CANCEL -> { vt.recycle(); velocity = null }
            }
            return true
        }

        private fun tap(x: Float, y: Float) {
            var best: Place? = null
            var bestD = c.dpf(34)
            for (pl in Content.places) {
                if (!matches(pl) && pl.id != selected?.id && pl.id != e.w.location) continue
                val dd = hypot(sx(pl.x) - x, sy(pl.y) - c.dpf(14) - y)
                if (dd < bestD) { bestD = dd; best = pl }
            }
            if (best == null) best = labels.entries.firstOrNull { it.value.contains(x, y) }?.key
            if (best != null) { h.sfx(Sfx.TAP); onPick(best) }
        }

        // ------------------------------------------------------------- terrain

        private fun col(light: Long, dark: Long) = (if (t.dark) dark else light).toInt()

        /** Main roads as polylines in map fractions (x, y, x, y, ...). */
        private val roads = listOf(
            floatArrayOf(0.22f, 0.10f, 0.22f, 0.40f, 0.21f, 0.66f, 0.24f, 0.835f),
            floatArrayOf(0.00f, 0.545f, 0.40f, 0.545f, 0.52f, 0.53f, 1.00f, 0.53f),
            floatArrayOf(0.03f, 0.25f, 0.40f, 0.25f, 0.52f, 0.245f, 0.97f, 0.22f),
            floatArrayOf(0.65f, 0.22f, 0.65f, 0.60f, 0.63f, 0.83f),
            floatArrayOf(0.00f, 0.835f, 0.45f, 0.835f, 1.00f, 0.82f),
            floatArrayOf(0.65f, 0.22f, 0.72f, 0.17f, 0.80f, 0.115f),
            floatArrayOf(0.03f, 0.40f, 0.38f, 0.42f),
            floatArrayOf(0.65f, 0.655f, 0.96f, 0.655f),
        )
        private val river = floatArrayOf(0.44f, -0.02f, 0.48f, 0.16f, 0.42f, 0.34f, 0.47f, 0.52f, 0.44f, 0.70f, 0.47f, 0.86f, 0.46f, 0.96f)
        private val rivers = listOf(river)
        private val rail = floatArrayOf(0.50f, 0.745f, 1.02f, 0.745f)

        /** A polyline in map fractions as a smooth path in map dp. */
        private fun smooth(pts: FloatArray, out: Path) {
            out.reset(); out.moveTo(pts[0] * MAP_W, pts[1] * MAP_H)
            val n = pts.size / 2
            for (i in 1 until n - 1) {
                val x = pts[2 * i] * MAP_W; val y = pts[2 * i + 1] * MAP_H
                val mx = (x + pts[2 * i + 2] * MAP_W) / 2; val my = (y + pts[2 * i + 3] * MAP_H) / 2
                out.quadTo(x, y, mx, my)
            }
            out.lineTo(pts[2 * n - 2] * MAP_W, pts[2 * n - 1] * MAP_H)
        }

        /** Distance in map dp from (x, y) to the nearest point of [lines]; that point lands in [out]. */
        private fun nearest(lines: List<FloatArray>, x: Float, y: Float, out: FloatArray? = null): Float {
            var best = Float.MAX_VALUE
            for (l in lines) for (i in 0 until l.size / 2 - 1) {
                val ax = l[2 * i] * MAP_W; val ay = l[2 * i + 1] * MAP_H
                val bx = l[2 * i + 2] * MAP_W; val by = l[2 * i + 3] * MAP_H
                val dx = bx - ax; val dy = by - ay; val len2 = dx * dx + dy * dy
                val k = if (len2 == 0f) 0f else (((x - ax) * dx + (y - ay) * dy) / len2).coerceIn(0f, 1f)
                val qx = ax + k * dx; val qy = ay + k * dy
                val dd = hypot(x - qx, y - qy)
                if (dd < best) { best = dd; if (out != null) { out[0] = qx; out[1] = qy } }
            }
            return best
        }

        private fun nearPin(x: Float, y: Float, gap: Float) = Content.places.any { hypot(it.x * MAP_W - x, it.y * MAP_H - y) < gap }

        /** Houses west of the river, bigger blocks in the town centre; kept off roads, the river and pins. */
        private val blocks: List<RectF> by lazy {
            val rnd = Random(11)
            val out = ArrayList<RectF>()
            fun fill(x0: Float, y0: Float, x1: Float, y1: Float, cell: Float, sMin: Float, sMax: Float) {
                var y = y0 * MAP_H
                while (y < y1 * MAP_H) {
                    var x = x0 * MAP_W
                    while (x < x1 * MAP_W) {
                        val bw = sMin + rnd.nextFloat() * (sMax - sMin); val bh = sMin + rnd.nextFloat() * (sMax - sMin)
                        val cx = x + cell / 2 + (rnd.nextFloat() - 0.5f) * cell * 0.3f
                        val cy = y + cell / 2 + (rnd.nextFloat() - 0.5f) * cell * 0.3f
                        val half = max(bw, bh) / 2
                        val keep = rnd.nextFloat() < 0.85f
                        if (keep && nearest(roads, cx, cy) > 9 + half && nearest(rivers, cx, cy) > 30 + half && !nearPin(cx, cy, 30 + half))
                            out += RectF(cx - bw / 2, cy - bh / 2, cx + bw / 2, cy + bh / 2)
                        x += cell
                    }
                    y += cell
                }
            }
            fill(0.01f, 0.37f, 0.40f, 0.80f, 32f, 13f, 19f)
            fill(0.51f, 0.27f, 0.99f, 0.64f, 44f, 22f, 34f)
            fill(0.51f, 0.64f, 0.99f, 0.73f, 44f, 20f, 30f)
            out
        }

        /** Trees on the hills and in the park: (x, y, radius) in map dp. */
        private val trees: FloatArray by lazy {
            val rnd = Random(5)
            val out = ArrayList<Float>()
            fun scatter(x0: Float, y0: Float, x1: Float, y1: Float, n: Int, rMin: Float, rMax: Float) {
                repeat(n) {
                    val x = (x0 + rnd.nextFloat() * (x1 - x0)) * MAP_W; val y = (y0 + rnd.nextFloat() * (y1 - y0)) * MAP_H
                    val rad = rMin + rnd.nextFloat() * (rMax - rMin)
                    if (nearest(roads, x, y) > 14 && nearest(rivers, x, y) > 30 && !nearPin(x, y, 34f)) { out += x; out += y; out += rad }
                }
            }
            scatter(0.55f, 0.0f, 1.0f, 0.19f, 46, 6f, 11f)
            scatter(0.06f, 0.13f, 0.36f, 0.27f, 22, 6f, 10f)
            scatter(0.0f, 0.0f, 0.36f, 0.12f, 16, 7f, 12f)
            out.toFloatArray()
        }

        private fun drawTerrain(cv: Canvas) {
            val green = col(0xFFCDE5C4, 0xFF1F3B32)
            val hill = col(0xFFBFDCAE, 0xFF223F30)
            val hillTop = col(0xFFA9CF96, 0xFF2A4C39)
            val tree = col(0xFF8DBF7A, 0xFF2F5A42)
            val water = col(0xFFB9DDF3, 0xFF183A5A)
            val sea = col(0xFF9CCDEB, 0xFF14304C)
            val sand = col(0xFFF3DFB2, 0xFF4A4232)
            val house = col(0xFFE2D6C2, 0xFF283043)
            val roof = col(0xFFCDBEA6, 0xFF323B52)
            val tower = col(0xFFD5CEC4, 0xFF2D3550)
            val road = col(0xFFFFFFFF, 0xFF3A4260)
            val casing = col(0xFFDCD3C0, 0xFF262C40)
            p.shader = null; p.style = Paint.Style.FILL

            // Hills in the north-east (and a lower one in the north-west), with contour rings.
            p.color = hill
            cv.drawOval(0.50f * MAP_W, -0.08f * MAP_H, 1.08f * MAP_W, 0.21f * MAP_H, p)
            cv.drawOval(-0.06f * MAP_W, -0.05f * MAP_H, 0.40f * MAP_W, 0.12f * MAP_H, p)
            p.color = hillTop
            cv.drawOval(0.66f * MAP_W, -0.02f * MAP_H, 0.98f * MAP_W, 0.16f * MAP_H, p)
            p.style = Paint.Style.STROKE; p.strokeWidth = 1.5f; p.color = (hillTop and 0x00FFFFFF) or 0x99000000.toInt()
            cv.drawOval(0.58f * MAP_W, -0.05f * MAP_H, 1.04f * MAP_W, 0.19f * MAP_H, p)
            cv.drawOval(0.72f * MAP_W, 0.01f * MAP_H, 0.92f * MAP_W, 0.135f * MAP_H, p)
            p.style = Paint.Style.FILL

            // The park and the town field.
            p.color = green
            r.set(0.06f * MAP_W, 0.13f * MAP_H, 0.36f * MAP_W, 0.28f * MAP_H); cv.drawRoundRect(r, 28f, 28f, p)
            r.set(0.045f * MAP_W, 0.285f * MAP_H, 0.195f * MAP_W, 0.345f * MAP_H); cv.drawRoundRect(r, 8f, 8f, p)
            p.style = Paint.Style.STROKE; p.strokeWidth = 1.6f; p.color = col(0xCCFFFFFF, 0x66FFFFFF)
            r.inset(6f, 6f); cv.drawRect(r, p)
            cv.drawLine(r.centerX(), r.top, r.centerX(), r.bottom, p); cv.drawCircle(r.centerX(), r.centerY(), 9f, p)
            p.style = Paint.Style.FILL

            // Beach and sea along the south.
            p.color = sand
            // Sea and sand run on past the map's edges, so no bare ground shows below it.
            val far = 4000f
            path.reset(); path.moveTo(-far, 0.86f * MAP_H); path.lineTo(0f, 0.86f * MAP_H)
            var x = 0f
            while (x < MAP_W) { path.quadTo(x + 40f, 0.852f * MAP_H, x + 80f, 0.858f * MAP_H); x += 80f }
            path.lineTo(MAP_W + far, 0.858f * MAP_H); path.lineTo(MAP_W + far, MAP_H + far); path.lineTo(-far, MAP_H + far); path.close(); cv.drawPath(path, p)
            p.color = sea
            path.reset(); path.moveTo(-far, 0.915f * MAP_H); path.lineTo(0f, 0.915f * MAP_H); x = 0f
            while (x < MAP_W) { path.quadTo(x + 30f, 0.905f * MAP_H, x + 60f, 0.913f * MAP_H); x += 60f }
            path.lineTo(MAP_W + far, 0.913f * MAP_H); path.lineTo(MAP_W + far, MAP_H + far); path.lineTo(-far, MAP_H + far); path.close(); cv.drawPath(path, p)
            p.style = Paint.Style.STROKE; p.strokeWidth = 2f; p.color = col(0xAAFFFFFF, 0x55FFFFFF)
            for (i in 0 until 14) {
                val wx = (i * 137 % 780).toFloat() + 20f; val wy = (0.935f + (i % 4) * 0.014f) * MAP_H
                path.reset(); path.moveTo(wx, wy); path.quadTo(wx + 8f, wy - 5f, wx + 16f, wy); path.quadTo(wx + 24f, wy + 5f, wx + 32f, wy); cv.drawPath(path, p)
            }
            p.style = Paint.Style.FILL
            // The harbour pier and two boats below the mall.
            p.color = col(0xFFB08A66, 0xFF5A4A3A)
            cv.drawRect(0.585f * MAP_W, 0.90f * MAP_H, 0.60f * MAP_W, 0.975f * MAP_H, p)
            cv.drawRect(0.56f * MAP_W, 0.965f * MAP_H, 0.63f * MAP_W, 0.975f * MAP_H, p)
            for ((bx, by) in listOf(0.66f to 0.95f, 0.52f to 0.945f)) {
                val px = bx * MAP_W; val py = by * MAP_H
                p.color = col(0xFFFFFFFF, 0xFFB8C0D8)
                path.reset(); path.moveTo(px - 14f, py); path.lineTo(px + 14f, py); path.lineTo(px + 9f, py + 7f); path.lineTo(px - 9f, py + 7f); path.close(); cv.drawPath(path, p)
                p.color = 0xFFE5484D.toInt()
                path.reset(); path.moveTo(px, py - 2f); path.lineTo(px, py - 20f); path.lineTo(px + 11f, py - 4f); path.close(); cv.drawPath(path, p)
            }

            // The river, winding into the sea.
            p.style = Paint.Style.STROKE; p.strokeCap = Paint.Cap.ROUND; p.strokeJoin = Paint.Join.ROUND
            smooth(river, path)
            p.color = water; p.strokeWidth = 44f; cv.drawPath(path, p)
            p.color = col(0x55FFFFFF, 0x22FFFFFF); p.strokeWidth = 3f; cv.drawPath(path, p)

            // Buildings: houses with a darker roof band, plain blocks in town.
            p.style = Paint.Style.FILL
            for (b in blocks) {
                val big = b.width() > 21f || b.height() > 21f
                p.color = if (big) tower else house
                cv.drawRoundRect(b, 3f, 3f, p)
                if (!big) { p.color = roof; cv.drawRect(b.left, b.top, b.right, b.top + b.height() * 0.35f, p) }
            }
            // Trees.
            p.color = tree
            var i = 0
            while (i + 2 < trees.size) { cv.drawCircle(trees[i], trees[i + 1], trees[i + 2], p); i += 3 }

            // The railway, rails over sleepers.
            p.style = Paint.Style.STROKE; p.strokeCap = Paint.Cap.BUTT
            p.color = col(0xFF9A8F80, 0xFF5A607A)
            p.strokeWidth = 2f
            val ry = rail[1] * MAP_H
            cv.drawLine(rail[0] * MAP_W, ry - 4f, rail[2] * MAP_W, ry - 4f, p); cv.drawLine(rail[0] * MAP_W, ry + 4f, rail[2] * MAP_W, ry + 4f, p)
            var tx = rail[0] * MAP_W
            while (tx < rail[2] * MAP_W) { cv.drawLine(tx, ry - 7f, tx, ry + 7f, p); tx += 11f }

            // Roads: a darker casing under a light surface, and a short lane to every place.
            p.strokeCap = Paint.Cap.ROUND; p.strokeJoin = Paint.Join.ROUND
            for (pass in 0..1) {
                p.color = if (pass == 0) casing else road
                p.strokeWidth = if (pass == 0) 17f else 13f
                for (rd in roads) { smooth(rd, path); cv.drawPath(path, p) }
                p.strokeWidth = if (pass == 0) 9f else 6f
                for (pl in Content.places) {
                    val px = pl.x * MAP_W; val py = pl.y * MAP_H
                    if (nearest(roads, px, py, spur) > 6f) cv.drawLine(px, py, spur[0], spur[1], p)
                }
            }
            p.style = Paint.Style.FILL; p.strokeCap = Paint.Cap.BUTT
        }

        // ------------------------------------------------------------- drawing

        private fun free(rect: RectF, taken: List<RectF>) = taken.none { RectF.intersects(it, rect) }

        override fun onDraw(cv: Canvas) {
            cv.drawColor(col(0xFFEDE8DC, 0xFF1C2333))
            cv.save(); cv.translate(-ox, -oy); cv.scale(unit, unit)
            drawTerrain(cv)
            cv.restore()

            val sel = selected
            val ts = Themes.cur.textScale
            val dayEvents = e.calendarFor(e.w.day)
            // Your own place always shows, whatever the filter.
            val shown = Content.places.filter { matches(it) || it.id == sel?.id || it.id == e.w.location }
            val herePl = if (tripFrom == null) shown.firstOrNull { it.id == e.w.location } else null
            val route = if (herePl != null && sel != null && sel.id != herePl.id && known(sel)) sel else null

            // 1. Lay out pins, badges and labels first, so no label covers a pin, a badge or another label.
            val taken = ArrayList<RectF>()
            for (pl in shown) {
                val x = sx(pl.x); val y = sy(pl.y); val rad = c.dpf(if (pl.id == sel?.id) 15 else 12)
                taken += RectF(x - rad - c.dpf(3), y - c.dpf(18) - rad - c.dpf(3), x + rad + c.dpf(3), y + c.dpf(3))
            }
            tp.textSize = c.dpf(11 * ts); tp.typeface = Typeface.DEFAULT_BOLD; tp.letterSpacing = 0f
            // "Kamu di sini" sits right under your pin, before anything else claims the spot.
            var herePill: RectF? = null
            if (herePl != null) {
                val x = sx(herePl.x); val y = sy(herePl.y); val hw = tp.measureText(HERE) / 2 + c.dpf(8)
                herePill = RectF(x - hw, y + c.dpf(10), x + hw, y + c.dpf(30)).also { taken += it }
            }
            // The trip time, on the route line where it covers nothing.
            var routeTag: Pair<String, RectF>? = null
            if (route != null && herePl != null && e.placeOpen(route)) {
                val text = "${e.travelCost(route)} menit"
                val rw = tp.measureText(text) / 2 + c.dpf(8)
                for (k in floatArrayOf(0.5f, 0.4f, 0.6f, 0.3f, 0.7f)) {
                    val (nx, ny) = curvePoint(herePl, route, k)
                    val rect = RectF(sx(nx) - rw, sy(ny) - c.dpf(10), sx(nx) + rw, sy(ny) + c.dpf(10))
                    if (free(rect, taken)) { routeTag = text to rect; taken += rect; break }
                }
            }
            val badges = HashMap<Place, Badge>()
            for (pl in shown) {
                if (!known(pl)) continue
                val ev = dayEvents.firstOrNull { it.place == pl.id && e.w.minutes < it.until }
                val waiting = e.placeOpen(pl) && e.sceneAt(pl.id) != null
                if (ev == null && !waiting) continue
                val text = if (waiting) "★ Sekarang" else ev!!.time
                val bx = sx(pl.x) + c.dpf(12); val by = sy(pl.y) - c.dpf(40)
                val rect = RectF(bx, by, bx + tp.measureText(text) + c.dpf(12), by + c.dpf(20))
                badges[pl] = Badge(text, waiting, rect); taken += rect
            }
            labels.clear()
            tp.textSize = c.dpf(12.5f * ts); tp.typeface = t.titleFont
            val lh = c.dpf(19)
            val order = shown.sortedBy { when { it.id == sel?.id -> 0; it.id == e.w.location -> 1; it in badges -> 2; else -> 3 } }
            for (pl in order) {
                val text = if (known(pl)) pl.name else UNKNOWN
                val lw = tp.measureText(text) + c.dpf(12)
                val x = sx(pl.x); val y = sy(pl.y); val headY = y - c.dpf(18)
                val spots = arrayOf(
                    RectF(x - lw / 2, y + c.dpf(4), x + lw / 2, y + c.dpf(4) + lh),
                    RectF(x + c.dpf(18), headY - lh / 2, x + c.dpf(18) + lw, headY + lh / 2),
                    RectF(x - c.dpf(18) - lw, headY - lh / 2, x - c.dpf(18), headY + lh / 2),
                    RectF(x - lw / 2, headY - c.dpf(19) - lh, x + lw / 2, headY - c.dpf(19)),
                    RectF(x - lw / 2, y + c.dpf(32), x + lw / 2, y + c.dpf(32) + lh),   // under "Kamu di sini"
                )
                val spot = spots.firstOrNull { free(it, taken) } ?: continue
                labels[pl] = spot; taken += spot
            }
            // District names, only where nothing else is.
            tp.textSize = c.dpf(11 * ts); tp.typeface = Typeface.DEFAULT_BOLD; tp.letterSpacing = 0.18f
            val districts = ArrayList<Pair<String, RectF>>()
            for ((name, spots) in DISTRICTS) {
                val dw = tp.measureText(name); val dh = c.dpf(14)
                for ((nx, ny) in spots) {
                    val rect = RectF(sx(nx) - dw / 2, sy(ny) - dh / 2, sx(nx) + dw / 2, sy(ny) + dh / 2)
                    if (free(rect, taken)) { districts += name to rect; taken += rect; break }
                }
            }

            // 2. Draw: district names, pins, labels, badges.
            tp.textAlign = Paint.Align.CENTER; tp.color = col(0x99706048, 0x88A8B0C8)
            for ((name, rect) in districts) cv.drawText(name, rect.centerX(), rect.bottom - c.dpf(3), tp)
            tp.letterSpacing = 0f

            p.style = Paint.Style.FILL
            for (pl in Content.places) {
                if (pl in shown) continue
                // Filtered out: a faint dot, so the town still reads.
                p.color = col(0x55807A70, 0x55A0A8C0); cv.drawCircle(sx(pl.x), sy(pl.y) - c.dpf(6), c.dpf(4), p)
            }
            if (route != null && herePl != null) drawRoute(cv, herePl, route)
            for (pl in shown) drawPin(cv, pl, pl.id == sel?.id)
            if (herePl != null) hereDot(cv, sx(herePl.x), sy(herePl.y), p, 1.15f)
            drawTrip(cv)

            tp.textSize = c.dpf(12.5f * ts); tp.typeface = t.titleFont; tp.textAlign = Paint.Align.CENTER
            for ((pl, rect) in labels) {
                val k = known(pl)
                p.color = (t.surface and 0x00FFFFFF) or (if (pl.id == sel?.id) 0xF2000000 else 0xD9000000).toInt()
                cv.drawRoundRect(rect, rect.height() / 2, rect.height() / 2, p)
                tp.color = if (k) t.text else t.textDim
                cv.drawText(if (k) pl.name else UNKNOWN, rect.centerX(), rect.centerY() + tp.textSize * 0.35f, tp)
            }

            tp.textSize = c.dpf(11 * ts); tp.typeface = Typeface.DEFAULT_BOLD; tp.textAlign = Paint.Align.LEFT
            for (b in badges.values) {
                p.color = if (b.waiting) 0xFFE8A33D.toInt() else Apps.CALENDAR.color
                cv.drawRoundRect(b.rect, c.dpf(10), c.dpf(10), p)
                tp.color = if (b.waiting) 0xFF1E1230.toInt() else 0xFFFFFFFF.toInt()
                cv.drawText(b.text, b.rect.left + c.dpf(6), b.rect.top + c.dpf(14), tp)
            }

            tp.textAlign = Paint.Align.CENTER
            herePill?.let { rect ->
                p.color = W.darkenFor(Apps.MAP.color); cv.drawRoundRect(rect, rect.height() / 2, rect.height() / 2, p)
                tp.color = 0xFFFFFFFF.toInt(); cv.drawText(HERE, rect.centerX(), rect.centerY() + tp.textSize * 0.35f, tp)
            }
            routeTag?.let { (text, rect) ->
                p.color = (t.surface and 0x00FFFFFF) or 0xF2000000.toInt(); cv.drawRoundRect(rect, rect.height() / 2, rect.height() / 2, p)
                p.style = Paint.Style.STROKE; p.strokeWidth = c.dpf(1.5f); p.color = Apps.MAP.color
                cv.drawRoundRect(rect, rect.height() / 2, rect.height() / 2, p); p.style = Paint.Style.FILL
                tp.color = W.ink(Apps.MAP.color); cv.drawText(text, rect.centerX(), rect.centerY() + tp.textSize * 0.35f, tp)
            }
            tp.textAlign = Paint.Align.LEFT
        }

        /** The way from where you are to the picked place: a dashed line that drifts toward it. */
        private fun drawRoute(cv: Canvas, from: Place, to: Place) {
            val line = Path()
            val steps = 40
            for (i in 0..steps) {
                val (nx, ny) = curvePoint(from, to, i / steps.toFloat())
                if (i == 0) line.moveTo(sx(nx), sy(ny)) else line.lineTo(sx(nx), sy(ny))
            }
            val open = e.placeOpen(to)
            p.style = Paint.Style.STROKE; p.strokeCap = Paint.Cap.ROUND
            p.strokeWidth = c.dpf(7); p.color = (t.surface and 0x00FFFFFF) or 0x99000000.toInt(); cv.drawPath(line, p)
            p.strokeWidth = c.dpf(4); p.color = if (open) Apps.MAP.color else CLOSED
            p.pathEffect = android.graphics.DashPathEffect(floatArrayOf(c.dpf(9), c.dpf(7)), -pulse * c.dpf(16))
            cv.drawPath(line, p)
            p.pathEffect = null; p.style = Paint.Style.FILL
        }

        /** Open: the kind's colour. Closed: grey. Locked: a dark silhouette with "?". */
        private fun drawPin(cv: Canvas, pl: Place, sel: Boolean) {
            val x = sx(pl.x); val y = sy(pl.y)
            val isKnown = known(pl); val open = isKnown && e.placeOpen(pl)
            val here = pl.id == e.w.location && tripFrom == null
            val rad = c.dpf(if (sel) 15f else 12f); val hy = y - c.dpf(18)
            p.style = Paint.Style.FILL
            if (here) { p.color = (Apps.MAP.color and 0x00FFFFFF) or (((1 - pulse) * 120).toInt() shl 24); cv.drawCircle(x, y, c.dpf(14 + 22 * pulse), p) }
            p.color = 0x33000000; cv.drawOval(x - c.dpf(6), y - c.dpf(2), x + c.dpf(6), y + c.dpf(2), p)
            val body = when { !isKnown -> if (t.dark) LOCKED_DARK else LOCKED_LIGHT; !open -> CLOSED; else -> kindColor(pl.kind) }
            if (sel) { p.color = 0xFFFFFFFF.toInt(); cv.drawCircle(x, hy, rad + c.dpf(3), p) }
            p.color = body
            cv.drawCircle(x, hy, rad, p)
            path.reset(); path.moveTo(x - rad * 0.72f, hy + rad * 0.6f); path.lineTo(x, y); path.lineTo(x + rad * 0.72f, hy + rad * 0.6f); path.close(); cv.drawPath(path, p)
            if (!isKnown) {
                tp.textSize = rad * 1.25f; tp.typeface = Typeface.DEFAULT_BOLD; tp.textAlign = Paint.Align.CENTER; tp.color = 0xFFE8E4F2.toInt()
                cv.drawText("?", x, hy + tp.textSize * 0.36f, tp)
            } else glyph(cv, pl.kind, x, hy, rad * 0.52f)
        }

        /** A tiny white sign inside the pin for each kind of place. */
        private fun glyph(cv: Canvas, kind: String, x: Float, y: Float, s: Float) {
            p.color = 0xFFFFFFFF.toInt(); p.style = Paint.Style.FILL
            when (kind) {
                "rumah" -> {
                    path.reset(); path.moveTo(x - s, y - s * 0.05f); path.lineTo(x, y - s); path.lineTo(x + s, y - s * 0.05f); path.close(); cv.drawPath(path, p)
                    cv.drawRect(x - s * 0.65f, y - s * 0.1f, x + s * 0.65f, y + s * 0.8f, p)
                }
                "kerja" -> {
                    r.set(x - s, y - s * 0.45f, x + s, y + s * 0.75f); cv.drawRoundRect(r, s * 0.2f, s * 0.2f, p)
                    p.style = Paint.Style.STROKE; p.strokeWidth = s * 0.25f
                    r.set(x - s * 0.4f, y - s * 0.85f, x + s * 0.4f, y - s * 0.3f); cv.drawRoundRect(r, s * 0.15f, s * 0.15f, p)
                    p.style = Paint.Style.FILL
                }
                "belanja" -> {
                    path.reset(); path.moveTo(x - s * 0.8f, y - s * 0.3f); path.lineTo(x + s * 0.8f, y - s * 0.3f)
                    path.lineTo(x + s * 0.65f, y + s * 0.85f); path.lineTo(x - s * 0.65f, y + s * 0.85f); path.close(); cv.drawPath(path, p)
                    p.style = Paint.Style.STROKE; p.strokeWidth = s * 0.22f
                    r.set(x - s * 0.42f, y - s * 0.95f, x + s * 0.42f, y + s * 0.1f); cv.drawArc(r, 180f, 180f, false, p)
                    p.style = Paint.Style.FILL
                }
                "hiburan" -> {
                    path.reset()
                    for (k in 0 until 10) {
                        val a = Math.PI * (k / 5.0) - Math.PI / 2; val rr = if (k % 2 == 0) s else s * 0.45f
                        val px = x + (rr * cos(a)).toFloat(); val py = y + (rr * sin(a)).toFloat()
                        if (k == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    path.close(); cv.drawPath(path, p)
                }
                "ibadah" -> {
                    r.set(x - s * 0.7f, y - s * 0.95f, x + s * 0.7f, y + s * 0.45f); cv.drawArc(r, 180f, 180f, true, p)
                    cv.drawRect(x - s * 0.7f, y - s * 0.26f, x + s * 0.7f, y + s * 0.85f, p)
                }
                "kesehatan" -> {
                    cv.drawRect(x - s * 0.28f, y - s * 0.85f, x + s * 0.28f, y + s * 0.85f, p)
                    cv.drawRect(x - s * 0.85f, y - s * 0.28f, x + s * 0.85f, y + s * 0.28f, p)
                }
                "alam" -> {
                    path.reset(); path.moveTo(x, y - s); path.lineTo(x + s * 0.8f, y + s * 0.45f); path.lineTo(x - s * 0.8f, y + s * 0.45f); path.close(); cv.drawPath(path, p)
                    cv.drawRect(x - s * 0.15f, y + s * 0.4f, x + s * 0.15f, y + s * 0.9f, p)
                }
                else -> cv.drawCircle(x, y, s * 0.55f, p)
            }
        }
    }

    companion object {
        /** The drawn town's size in dp at zoom 1 (PlacesTest checks pin spacing against it). */
        const val MAP_W = 820f
        const val MAP_H = 1180f
        const val UNKNOWN = "Belum diketahui"
        const val HERE = "Kamu di sini"

        /** A pin's colour by the kind of place (the legend lists the same colours). */
        fun kindColor(kind: String): Int = when (kind) {
            "rumah" -> 0xFFEC628C; "kerja" -> 0xFF5A78C8; "belanja" -> 0xFFE09A2E; "hiburan" -> 0xFF9B6BD6
            "ibadah" -> 0xFF2F9E66; "kesehatan" -> 0xFFE5484D; "alam" -> 0xFF2FA58F; else -> 0xFF7A8699
        }.toInt()
        private val CLOSED = 0xFF8A8A9A.toInt()
        private val LOCKED_LIGHT = 0xFF2E2A3C.toInt()
        private val LOCKED_DARK = 0xFF0E0C16.toInt()

        /** Legend order and names for the place kinds; "belanja" also covers the cafe, the warung and the night market. */
        private val KIND_ORDER = listOf("rumah", "kerja", "belanja", "hiburan", "ibadah", "kesehatan", "alam", "umum")
        private val KIND_LABELS = mapOf(
            "rumah" to "Rumah", "kerja" to "Kampus dan kerja", "belanja" to "Makan, minum, belanja", "hiburan" to "Hiburan",
            "ibadah" to "Ibadah", "kesehatan" to "Kesehatan", "alam" to "Alam dan taman", "umum" to "Tempat umum",
        )

        /** District names, each with spots to try in map fractions. */
        private val DISTRICTS = listOf(
            "PERBUKITAN" to listOf(0.66f to 0.045f, 0.62f to 0.17f),
            "PUSAT KOTA" to listOf(0.78f to 0.355f, 0.86f to 0.42f, 0.62f to 0.42f),
            "KAMPUNG MELATI" to listOf(0.22f to 0.785f, 0.20f to 0.47f),
            "SUNGAI SENJA" to listOf(0.46f to 0.10f, 0.45f to 0.62f),
            "PESISIR" to listOf(0.24f to 0.885f, 0.40f to 0.89f),
            "PELABUHAN" to listOf(0.59f to 0.995f, 0.66f to 0.985f),
        )
    }
}
