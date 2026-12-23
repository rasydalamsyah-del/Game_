package com.rudi.game.phone

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.text.TextUtils
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.rudi.game.story.Route
import com.rudi.game.story.RouteTree
import com.rudi.game.story.World
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.roundRect

/**
 * The story as a tree, like roots: Aira's line is the trunk running down from day 1, the other
 * routes grow out of it where they begin, and at the bottom it splits into the endings. Boxes not
 * reached yet are dim with "???", missed ones are struck out, the next step is ringed ("Sekarang"),
 * and the endings are green (together), amber (apart in peace) or red (missed). Days run down the
 * left edge, today's band is lit. Columns keep a readable width: with large text the tree grows
 * wider than the screen and scrolls sideways.
 */
class RouteTreeView(context: Context, private val tree: RouteTree.Tree, private val today: Int,
                    private val endingFound: (String) -> Boolean, private val reached: String?,
                    private val onStep: (Route.Path, Route.Shown) -> Unit) : ViewGroup(context) {
    private val t get() = Themes.cur.t
    private val scale = com.rudi.game.ui.TextLook.scale
    private val gutter = context.dp(34)
    /** The width of the visible page (set by the Rute app), so four routes fit without scrolling. */
    var pageWidth = 0
    /** How far the tree is scrolled sideways: the day numbers stay pinned to the left edge. */
    var panX = 0
        set(v) { if (field != v) { field = v; invalidate() } }
    private val gapY = context.dp(18)
    private val pad = context.dp(5)
    private val boxes = HashMap<String, View>()
    private val heads = ArrayList<View>()
    private var rowTop = IntArray(0)
    private var rowH = IntArray(0)
    private var headH = 0
    private var colW = 0

    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val label = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER; isFakeBoldText = true }
    private val path = Path()
    private val dash = DashPathEffect(floatArrayOf(context.dpf(4), context.dpf(5)), 0f)

    init {
        setWillNotDraw(false)
        for ((i, p) in tree.cols.withIndex()) {
            val name = if (tree.known[i]) p.name else "???"
            heads += context.ptext(name, 13f, if (tree.known[i]) W.ink(routeColor(p)) else t.textDim, bold = true, gravity = android.view.Gravity.CENTER).also { addView(it) }
        }
        for (n in tree.nodes) boxes[n.key] = (if (n.ending != null) endingBox(n.ending) else stepBox(n)).also { addView(it) }
    }

    private fun tone(e: String) = when (RouteTree.tone(e)) {
        RouteTree.Tone.GOOD -> 0xFF3CAA78.toInt(); RouteTree.Tone.NEUTRAL -> 0xFFE0A030.toInt(); RouteTree.Tone.BAD -> 0xFFE5484D.toInt()
    }

    private fun stepBox(n: RouteTree.Node): View {
        val s = n.shown!!; val p = n.path!!
        val col = routeColor(p)
        val box = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(context.dp(8), context.dp(6), context.dp(8), context.dp(7)) }
        val dim = s.state == Route.State.HIDDEN || s.state == Route.State.MISSED
        val (bg, border, bw) = when (s.state) {
            Route.State.DONE -> Triple((col and 0x00FFFFFF) or 0x40000000, col, 1.5f)
            Route.State.NEXT -> Triple(t.surface, col, 3f)
            Route.State.LATER -> Triple(t.surface, (col and 0x00FFFFFF) or 0x99000000.toInt(), 1.5f)
            else -> Triple((t.surface and 0x00FFFFFF) or 0x99000000.toInt(), (t.textDim and 0x00FFFFFF) or 0x44000000, 1f)
        }
        box.background = roundRect(bg, context.dpf(12), border, context.dp(bw))
        if (s.state == Route.State.NEXT) box.addView(context.ptext("Sekarang", 10.5f, W.ink(col), bold = true))
        box.addView(context.ptext(s.title, 12f, if (dim) t.textDim else t.text, bold = s.state == Route.State.NEXT).apply {
            maxLines = 4; ellipsize = TextUtils.TruncateAt.END
            if (s.state == Route.State.MISSED) paintFlags = paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        })
        val sub = when (s.state) {
            Route.State.DONE -> "✓ Selesai"
            Route.State.MISSED -> "Terlewat"
            Route.State.HIDDEN -> "Hari ${s.step.dayFrom}"
            else -> "Hari ${s.step.dayFrom}" + (s.step.slot?.let { " · " + it.label.lowercase() } ?: "")
        }
        box.addView(context.ptext(sub, 10.5f, if (s.state == Route.State.DONE) W.ink(0xFF3CAA78.toInt()) else t.textDim))
        if (s.state == Route.State.HIDDEN || s.state == Route.State.MISSED) box.alpha = 0.7f
        box.contentDescription = "${p.name}: ${s.title}. $sub"
        if ((s.state == Route.State.NEXT || s.state == Route.State.LATER) && s.step.dayFrom <= today) W.tappable(box) { onStep(p, s) }
        return box
    }

    private fun endingBox(id: String): View {
        val found = endingFound(id)
        val c = tone(id)
        val here = reached == id
        val box = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; gravity = android.view.Gravity.CENTER_HORIZONTAL; setPadding(context.dp(6), context.dp(8), context.dp(6), context.dp(8)) }
        box.background = roundRect(if (found) (c and 0x00FFFFFF) or 0x55000000 else t.surface, context.dpf(16), if (found || here) c else (c and 0x00FFFFFF) or 0x66000000, context.dp(if (here) 3f else 1.5f))
        box.addView(context.ptext(Route.endingLabel(id, found), 12f, if (found) t.text else t.textDim, bold = true, gravity = android.view.Gravity.CENTER).apply { maxLines = 3; ellipsize = TextUtils.TruncateAt.END })
        val kind = when (RouteTree.tone(id)) { RouteTree.Tone.GOOD -> "Akhir baik"; RouteTree.Tone.NEUTRAL -> "Akhir netral"; RouteTree.Tone.BAD -> "Akhir buruk" }
        box.addView(context.ptext(if (here) "Akhir kali ini" else kind, 10.5f, W.ink(c), bold = here, gravity = android.view.Gravity.CENTER))
        box.contentDescription = Route.endingLabel(id, found) + ", " + kind.lowercase()
        return box
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        // Inside a HorizontalScrollView the width comes as 0: fit the page that is visible instead.
        val avail = MeasureSpec.getSize(widthMeasureSpec).let { if (it == 0) pageWidth.takeIf { w -> w > 0 } ?: resources.displayMetrics.widthPixels else it }
        val n = tree.cols.size
        // A box keeps about 80dp (more with large text); only past that the tree scrolls sideways.
        colW = maxOf((avail - gutter) / n, (context.dp(80) * scale).toInt())
        val totalW = gutter + colW * n
        val boxSpec = MeasureSpec.makeMeasureSpec(colW - pad * 2, MeasureSpec.EXACTLY)
        val any = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        headH = 0
        for (hv in heads) { hv.measure(boxSpec, any); headH = maxOf(headH, hv.measuredHeight) }
        headH += context.dp(8)
        rowH = IntArray(tree.rows)
        val endW = (totalW - gutter) / maxOf(1, tree.nodes.count { it.ending != null })
        for (node in tree.nodes) {
            val v = boxes.getValue(node.key)
            v.measure(if (node.ending != null) MeasureSpec.makeMeasureSpec(endW - pad * 2, MeasureSpec.EXACTLY) else boxSpec, any)
            rowH[node.row] = maxOf(rowH[node.row], v.measuredHeight)
        }
        rowTop = IntArray(tree.rows)
        var y = headH
        for (r in 0 until tree.rows) { rowTop[r] = y; y += rowH[r] + if (r == tree.rows - 2) gapY * 2 else gapY }
        setMeasuredDimension(totalW, y + context.dp(8))
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        for ((i, hv) in heads.withIndex()) hv.layout(gutter + i * colW + pad, 0, gutter + i * colW + pad + hv.measuredWidth, hv.measuredHeight)
        val endW = (width - gutter) / maxOf(1, tree.nodes.count { it.ending != null })
        for (node in tree.nodes) {
            val v = boxes.getValue(node.key)
            val x = if (node.ending != null) gutter + node.col * endW + pad else gutter + node.col * colW + pad
            val y = rowTop[node.row]
            v.layout(x, y, x + v.measuredWidth, y + v.measuredHeight)
        }
    }

    override fun dispatchDraw(canvas: Canvas) {
        // Today's band and the day numbers down the left edge.
        val todayRows = tree.nodes.filter { it.ending == null && it.day == today }.map { it.row }
        if (todayRows.isNotEmpty()) {
            fill.color = (t.accent and 0x00FFFFFF) or 0x1A000000
            val top = rowTop[todayRows.min()] - gapY / 2f; val bottom = rowTop[todayRows.max()] + rowH[todayRows.max()] + gapY / 2f
            canvas.drawRoundRect(RectF(context.dpf(2), top, width - context.dpf(2), bottom), context.dpf(10), context.dpf(10), fill)
        }
        // The roots: from the bottom of one box to the top of the next, curving when they change column.
        for (e in tree.edges) {
            val a = boxes.getValue(e.from); val b = boxes.getValue(e.to)
            val from = tree.node(e.from); val to = tree.node(e.to)
            val col = from.path?.let { routeColor(if (e.trunk || to.ending != null) it else to.path ?: it) } ?: t.textDim
            val reached = to.shown?.state.let { it == Route.State.DONE || it == Route.State.NEXT } || (to.ending != null && to.ending == this.reached)
            val x1 = (a.left + a.right) / 2f; val y1 = a.bottom.toFloat()
            val x2 = (b.left + b.right) / 2f; val y2 = b.top.toFloat()
            path.reset(); path.moveTo(x1, y1)
            if (Math.abs(x1 - x2) < 1f) path.lineTo(x2, y2)
            else { val my = (y1 + y2) / 2; path.cubicTo(x1, my, x2, my, x2, y2) }
            line.strokeWidth = context.dpf(if (e.trunk) 3.5f else 2.2f)
            line.color = if (reached) col else (col and 0x00FFFFFF) or 0x55000000
            line.pathEffect = if (reached) null else dash
            canvas.drawPath(path, line)
        }
        line.pathEffect = null
        super.dispatchDraw(canvas)
        // Day numbers last, on their own strip that stays at the left edge when the tree scrolls.
        if (panX > 0) { fill.color = t.bg; canvas.drawRect(panX.toFloat(), 0f, panX + gutter.toFloat(), height.toFloat(), fill) }
        var lastDay = -1
        label.textSize = context.dpf(11) * scale
        for (node in tree.nodes.filter { it.ending == null }.sortedBy { it.row }) {
            if (node.day == lastDay) continue
            lastDay = node.day
            val y = rowTop[node.row].toFloat()
            label.color = if (node.day == today) W.ink(t.accent) else t.textDim
            canvas.drawText("H${node.day}", panX + gutter / 2f, y + context.dpf(14), label)
        }
    }
}
