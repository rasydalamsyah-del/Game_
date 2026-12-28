package com.rudi.game.phone

import android.graphics.Canvas
import android.graphics.Paint
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import com.rudi.game.story.Content
import com.rudi.game.story.Sky
import com.rudi.game.story.Slot
import com.rudi.game.story.Mail
import com.rudi.game.story.News
import com.rudi.game.story.World
import com.rudi.game.ui.CgView
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.roundRect

/** Kalender: the five days of the story, events, and resting until the next day. */
class CalendarApp(private val h: PhoneHost) {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine

    fun build(): View {
        e.markSeen("calendar")
        val body = W.col(c)
        val life = com.rudi.game.story.Life.bab1Done(e.w)
        body.addView(c.ptext(if (life) "Bab ${com.rudi.game.story.Life.chapter(e.w.day).number}: ${com.rudi.game.story.Life.chapter(e.w.day).title}" else "Menuju bulan purnama", 22f, t.text, bold = true))
        body.addView(c.ptext("Sekarang: ${com.rudi.game.story.Life.dayLabel(e.w)} · ${e.w.slot.label} ${e.w.clock}", 14f, t.textDim), W.lp().apply { bottomMargin = c.dp(12) })
        // Two weeks, seven days to a row, so every day stays readable on a phone. After Bab 1: this week and the next.
        val first = if (life) e.w.day - (e.w.day - 1) % 7 else 1
        val last = if (life) first + 13 else World.LAST_DAY
        // The months the grid covers, and a row of day names over the columns.
        val months = (first..last).flatMap { com.rudi.game.story.Tanggal.datesOf(it) }.map { com.rudi.game.story.Tanggal.MONTHS[it.second - 1] }.distinct()
        body.addView(c.ptext(months.joinToString(" – "), 15f, t.text, bold = true), W.lp().apply { bottomMargin = c.dp(4) })
        val names = W.row(c)
        for (i in 0 until 7) names.addView(c.ptext(com.rudi.game.story.Campus.dayName(first + i).take(3), 12f, t.textDim, gravity = Gravity.CENTER), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(c.dp(2), 0, c.dp(2), c.dp(2)) })
        body.addView(names)
        for (week in 0 until (last - first + 7) / 7) {
            val strip = W.row(c)
            for (i in 0 until 7) {
                val d = first + week * 7 + i
                if (d > last) { strip.addView(View(c), LinearLayout.LayoutParams(0, 1, 1f)); continue }
                val today = d == e.w.day
                // Today's cell shows the sky now (a moon at night); other days their weather.
                val sky = if (today) e.sky else Sky.at(d, 12 * 60)
                val cell = LinearLayout(c).apply {
                    orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                    background = roundRect(if (today) Apps.CALENDAR.color else t.surface, c.dpf(12))
                    setPadding(0, c.dp(6), 0, c.dp(6))
                    if (d < e.w.day) alpha = 0.55f
                }
                val fg = if (today) 0xFFFFFFFF.toInt() else t.text
                // A break day covers two or three dates ("13–14"); the first of a month carries its name ("1 Sep").
                val dates = com.rudi.game.story.Tanggal.datesOf(d)
                val one = dates.firstOrNull { it.first == 1 }
                val label = when {
                    one != null -> "1 " + com.rudi.game.story.Tanggal.MONTHS[one.second - 1].take(3)
                    dates.size > 1 -> "${dates.first().first}–${dates.last().first}"
                    else -> "${dates.first().first}"
                }
                cell.addView(c.ptext(label, if (label.length > 3) 12.5f else 17f, fg, bold = true, gravity = Gravity.CENTER).apply { maxLines = 1 })
                cell.addView(WeatherIcon(c, sky.kind, night = today && sky.night).apply { layoutParams = LinearLayout.LayoutParams(c.dp(20), c.dp(20)) })
                // A dot under days that have something planned; full-moon nights say Purnama (the festival, then each month).
                val full = com.rudi.game.story.Life.fullOn(d) && (life || d == World.LAST_DAY)
                val mark = if (full) "Purnama" else if (e.calendarFor(d).isNotEmpty()) "•" else " "
                cell.addView(c.ptext(mark, if (full) 8.5f else 12f, fg, bold = !full, gravity = Gravity.CENTER).apply { maxLines = 1; layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, c.dp(16)) })
                // A thin band in each route's color on the days one of its open steps can be taken.
                val bands = com.rudi.game.story.Route.openOn(e.w, d).map { routeColor(it.first) }.distinct()
                cell.addView(RouteBands(c, bands), LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, c.dp(4)).apply { setMargins(c.dp(5), c.dp(2), c.dp(5), 0) })
                if (bands.isNotEmpty()) cell.contentDescription = com.rudi.game.story.Tanggal.text(d) + ", langkah rute " +
                    com.rudi.game.story.Route.openOn(e.w, d).map { it.first.name }.distinct().joinToString(", ") + " bisa dijalani"
                strip.addView(cell, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(c.dp(2), 0, c.dp(2), 0) })
            }
            body.addView(strip, W.lp().apply { bottomMargin = c.dp(4) })
        }
        // What each band colour means: a dot and the route's name.
        val legend = W.row(c).apply { setPadding(c.dp(4), c.dp(2), 0, c.dp(6)) }
        legend.addView(c.ptext("• ada acara", 12f, t.text), LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginEnd = c.dp(12) })
        legend.addView(c.ptext("Pita rute:", 12f, t.textDim), LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginEnd = c.dp(6) })
        for (p in com.rudi.game.story.Route.paths.filter { com.rudi.game.story.Route.visible(e.w, it) }) {
            legend.addView(View(c).apply { background = roundRect(routeColor(p), c.dpf(5)) }, LinearLayout.LayoutParams(c.dp(10), c.dp(10)).apply { marginEnd = c.dp(4) })
            legend.addView(c.ptext(p.name, 12f, t.text), LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginEnd = c.dp(10) })
        }
        body.addView(android.widget.HorizontalScrollView(c).apply { isHorizontalScrollBarEnabled = false; addView(legend) })
        for (d in e.w.day..com.rudi.game.story.Life.horizon(e.w)) {
            val events = e.calendarFor(d)
            // Route steps show on the first day they can be taken from now, and on their last day.
            val all = com.rudi.game.story.Route.openOn(e.w, d).filter { (_, s) -> d == maxOf(e.w.day, s.step.dayFrom) || d == s.step.dayTo }
            // A step that has its own appointment that day is shown once, on the appointment, with its route's colour.
            fun stepOf(ev: com.rudi.game.story.CalEvent) = all.firstOrNull { (_, s) -> ev.open.isNotEmpty() && s.step.open == ev.open }
            val steps = all.filter { st -> events.none { stepOf(it) == st } }
            // Later days with nothing planned are left out, so the list stays short.
            if (events.isEmpty() && steps.isEmpty() && d != e.w.day) continue
            body.addView(W.header(c, (if (d == e.w.day) "Hari ini · " else "") + com.rudi.game.story.Campus.dayName(d) + ", " + com.rudi.game.story.Tanggal.span(d) +
                (com.rudi.game.story.Tanggal.holidayOn(d)?.let { " · " + it.name } ?: "")))
            // Ramadan days: the times of the fast, the same as the sahur and buka puasa windows.
            com.rudi.game.story.Puasa.schedule(d)?.let { body.addView(c.ptext("Jadwal puasa: $it", 13.5f, W.ink(Apps.CALENDAR.color), bold = true).apply { setPadding(c.dp(4), 0, 0, c.dp(4)) }) }
            // Today: where the fast stands, and the month so far.
            if (d == e.w.day) listOfNotNull(com.rudi.game.story.Puasa.status(e.w), com.rudi.game.story.Puasa.tally(e.w)).takeIf { it.isNotEmpty() }?.let {
                body.addView(c.ptext(it.joinToString(" · "), 13.5f, t.textDim).apply { setPadding(c.dp(4), 0, 0, c.dp(4)) })
            }
            if (events.isEmpty() && steps.isEmpty()) body.addView(c.ptext("Tidak ada acara.", 14f, t.textDim).apply { setPadding(c.dp(4), 0, 0, c.dp(4)) })
            // Steps and appointments in one list by time: a step without an hour goes first, one with a part of
            // the day sits where that part begins.
            val items = ArrayList<Pair<Int, View>>()
            for ((p, s) in steps) items += (s.step.slot?.start ?: 0) to routeRow(d, p, s)
            for (ev in events) {
                val card = W.card(c)
                val row = W.row(c)
                // Earlier today and over (its scene can no longer be played): shown as past.
                if (d == e.w.day && e.w.minutes >= ev.until) card.alpha = 0.5f
                val route = stepOf(ev)
                if (route != null) row.addView(View(c).apply { background = roundRect(routeColor(route.first), c.dpf(3)) }, LinearLayout.LayoutParams(c.dp(5), c.dp(34)).apply { marginEnd = c.dp(8) })
                row.addView(c.ptext(ev.shown, 15f, W.ink(Apps.CALENDAR.color), bold = true), LinearLayout.LayoutParams(c.dp(56), ViewGroup.LayoutParams.WRAP_CONTENT))
                val mid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
                mid.addView(c.ptext(ev.title, 15f, t.text))
                if (route != null) mid.addView(LinearLayout(c).apply { addView(W.pill(c, "Rute ${route.first.name}", routeColor(route.first))) }, W.lp().apply { topMargin = c.dp(3) })
                row.addView(mid, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                if (ev.open.isNotEmpty() && d == e.w.day) {
                    // Today's events open where they happen: the place on the map, or the Kerja app.
                    row.addView(c.ptext("›", 22f, t.textDim))
                    val (app, ref) = if (ev.place != null) "map" to ev.place!! else ev.open to ""
                    card.contentDescription = ev.shown + " " + ev.title + ", ketuk untuk membuka"
                    W.tappable(card) { h.nav.back(); h.openApp(app, ref) }
                }
                card.addView(row)
                items += ev.minutes to card
            }
            for ((_, v) in items.sortedBy { it.first }) body.addView(v, W.lp().apply { bottomMargin = c.dp(8) })
        }
        body.addView(W.header(c, "Waktu"))
        e.nextEvent()?.let { ev ->
            val until = W.button(c, "Tunggu sampai ${ev.time} (${ev.title.substringBefore(" (")})", color = Apps.CALENDAR.color) {
                // One question: about the appointment it would skip, or else the usual one.
                val skip = com.rudi.game.story.Reminders.wouldSkip(e, ev.arrive - e.w.minutes)
                if (skip != null) h.unlessSkipping(ev.arrive - e.w.minutes, "menunggu sampai pukul ${World.clockText(ev.arrive)}") { e.waitFor(ev); h.changed(); refresh() }
                else h.overlay.confirm(if (ev.arrive == ev.minutes) "Tunggu sampai pukul ${ev.time}, saat acara dimulai?" else "Tunggu sampai pukul ${World.clockText(ev.arrive)}, 10 menit sebelum acara?", "Tunggu") {
                    e.waitFor(ev); h.changed(); refresh()
                }
            }
            body.addView(until, W.lp().apply { bottomMargin = c.dp(8) })
        }
        val wait = W.button(c, "Tunggu 1 jam", filled = false, color = Apps.CALENDAR.color) {
            h.unlessSkipping(60, "menunggu 1 jam") { e.advance(60); h.changed(); refresh() }
        }
        W.disable(wait, e.w.minutes >= 23 * 60)
        body.addView(wait, W.lp().apply { bottomMargin = c.dp(8) })
        val festivalNight = e.w.day >= World.LAST_DAY && !com.rudi.game.story.Life.bab1Done(e.w)
        val away = e.w.location != "rumah"
        val homeMin = if (away) e.travelCost(com.rudi.game.story.Content.place("rumah")) else 0
        val sleep = W.button(c, if (festivalNight) "Tidur (malam terakhir)" else if (away) "Pulang lalu tidur ($homeMin menit)" else "Tidur sampai besok pagi", color = Apps.CALENDAR.color) {
            val msg = if (festivalNight && e.w.ending == null) "Ini malam bulan purnama. Kalau tidur sekarang, kamu melewatkan Festival Lentera. Tetap tidur?" else "Tidur dan lanjut ke hari ${e.w.day + 1}?"
            if (festivalNight && e.w.ending == null) h.overlay.confirm(msg, "Tidur") { h.nav.back(); e.sleep(); h.changed() }
            else h.unlessSkippingSleep {
                (h as? com.rudi.game.PhoneActivity)?.showDaySummary { h.nav.back(); e.goHomeToSleep(); e.sleep(); h.changed() }
                    ?: h.overlay.confirm(msg, "Tidur") { h.nav.back(); e.goHomeToSleep(); e.sleep(); h.changed() }
            }
        }
        W.disable(sleep, !e.canSleep)
        body.addView(sleep, W.lp())
        if (!e.canSleep) body.addView(c.ptext("Kamu baru bisa tidur mulai pukul 20.00.", 12f, t.textDim, gravity = Gravity.CENTER), W.lp().apply { topMargin = c.dp(6) })
        return h.nav.page(Apps.CALENDAR.name, Apps.CALENDAR.color, W.scroll(c, body))
    }

    private fun refresh() { h.nav.back(); h.openApp("calendar") }

    /** A route step in the day list: its route's color, the step, and its window of days. */
    private fun routeRow(d: Int, p: com.rudi.game.story.Route.Path, s: com.rudi.game.story.Route.Shown): View {
        val col = routeColor(p)
        val card = W.card(c)
        val row = W.row(c)
        row.addView(View(c).apply { background = roundRect(col, c.dpf(3)) }, LinearLayout.LayoutParams(c.dp(5), c.dp(34)).apply { marginEnd = c.dp(10) })
        val mid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        mid.addView(c.ptext(s.title, 15f, t.text))
        val st = s.step
        val window = when {
            d != st.dayTo -> "bisa hari ${st.dayFrom}–${st.dayTo}"
            st.dayFrom != st.dayTo -> "hari terakhir"
            d == e.w.day -> "hanya hari ini"
            else -> "hanya hari $d"
        }
        mid.addView(c.ptext("Rute ${p.name} · $window" + (st.slot?.let { " · " + it.label.lowercase() } ?: ""), 12.5f,
            if (d == st.dayTo) W.ink(0xFFE5484D.toInt()) else W.ink(col), bold = d == st.dayTo))
        row.addView(mid, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        card.addView(row)
        card.contentDescription = "${s.title}. Rute ${p.name}, $window"
        return card
    }
}

/** Thin bands under a day in the Kalender, one per route with a step open that day. */
private class RouteBands(context: android.content.Context, val colors: List<Int>) : View(context) {
    private val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
    override fun onDraw(cv: android.graphics.Canvas) {
        if (colors.isEmpty()) return
        val gap = height * 0.5f
        val w = (width - gap * (colors.size - 1)) / colors.size
        for ((i, col) in colors.withIndex()) {
            p.color = col
            val x = i * (w + gap)
            cv.drawRoundRect(x, 0f, x + w, height.toFloat(), height / 2f, height / 2f, p)
        }
    }
}

/** Surel: inbox, reading, and replying with the offered action. */
class MailApp(private val h: PhoneHost) {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine
    private val list = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
    /** The filter pill that is on (null: Semua), and the earlier years opened below the fold. */
    private var kind: String? = null
    private val openYears = HashSet<Int>()

    fun build(): View {
        refresh()
        return h.nav.page(Apps.MAIL.name, Apps.MAIL.color, W.scroll(c, list))
    }

    private fun refresh() {
        list.removeAllViews()
        list.setPadding(0, c.dp(6), 0, c.dp(30))
        val all = e.inbox()
        val inbox = all.filter { kind == null || e.mailKind(it) == kind }
        // Semua, Kampus, Pay, Pribadi; and Tandai semua dibaca when something is unread.
        if (all.isNotEmpty()) {
            val pills = W.row(c).apply { setPadding(c.dp(14), c.dp(4), c.dp(14), c.dp(8)) }
            for (k in listOf(null, "Kampus", "Pay", "Pribadi")) {
                val n = all.count { (k == null || e.mailKind(it) == k) && it.id !in e.w.readMail }
                pills.addView(ShopUi.chip(c, (k ?: "Semua") + if (n > 0) " $n" else "", kind == k, Apps.MAIL.color).apply {
                    contentDescription = (k ?: "Semua surel") + if (n > 0) ", $n belum dibaca" else ""
                    setOnClickListener { kind = k; refresh() }
                }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginEnd = c.dp(6) })
            }
            list.addView(android.widget.HorizontalScrollView(c).apply { isHorizontalScrollBarEnabled = false; addView(pills) })
            if (inbox.any { it.id !in e.w.readMail }) list.addView(W.button(c, "Tandai semua dibaca", filled = false, color = Apps.MAIL.color) {
                e.markAllMailRead(kind); h.changed(); refresh()
            }, W.lp(ViewGroup.LayoutParams.WRAP_CONTENT).apply { setMargins(c.dp(14), 0, c.dp(14), c.dp(6)) })
        }
        if (inbox.isEmpty()) list.addView(W.empty(c, if (all.isEmpty()) "Kotak masuk kosong." else "Tidak ada surel di sini."))
        // This year's mail in full; each earlier year folds into one row that opens on a tap.
        val tg = com.rudi.game.story.Tanggal
        val nowYear = tg.yearNo(e.w.day)
        var lastYear = nowYear
        for (m in inbox) {
            val y = tg.yearNo(e.mailDay(m))
            if (y != lastYear) {
                lastYear = y
                val count = inbox.count { tg.yearNo(e.mailDay(it)) == y }
                val fold = W.row(c).apply { setPadding(c.dp(16), c.dp(14), c.dp(16), c.dp(10)) }
                fold.addView(c.ptext("Tahun ke-$y", 14f, t.text, bold = true), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                fold.addView(c.ptext("$count surel  " + if (y in openYears) "▲" else "▼", 13f, t.textDim))
                fold.contentDescription = "Surel tahun ke-$y, $count surel, ketuk untuk ${if (y in openYears) "melipat" else "membuka"}"
                W.tappable(fold) { if (!openYears.remove(y)) openYears += y; refresh() }
                list.addView(fold)
            }
            if (y != nowYear && y !in openYears) continue
            val unread = m.id !in e.w.readMail
            val row = W.row(c).apply { setPadding(c.dp(16), c.dp(12), c.dp(16), c.dp(12)) }
            W.tappable(row) { open(m) }
            row.addView(Avatar(c, m.from, Apps.MAIL.color), LinearLayout.LayoutParams(c.dp(42), c.dp(42)))
            val mid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(14), 0, 0, 0) }
            val top = W.row(c)
            top.addView(c.ptext(m.from, 15f, t.text, bold = unread), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            top.addView(c.ptext(com.rudi.game.story.Tanggal.textFrom(e.mailDay(m), e.w.day), 12f, t.textDim))
            mid.addView(top)
            mid.addView(c.ptext(m.subject, 14f, if (unread) t.text else t.textDim, bold = unread).apply { maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END })
            mid.addView(c.ptext(com.rudi.game.story.Persona.text(e.mailBody(m)).replace("\n", " "), 12.5f, t.textDim).apply { maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END })
            row.addView(mid, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            // Read but not answered yet: a pill says so, with the last day when there is one.
            if (e.needsReply(m)) mid.addView(W.pill(c, "Perlu dibalas" + (e.replyBy(m)?.let { " · sampai " + com.rudi.game.story.Tanggal.text(it) } ?: ""), Apps.MAIL.color),
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(4) })
            if (unread) row.addView(View(c).apply { background = roundRect(Apps.MAIL.color, c.dpf(5)) }, LinearLayout.LayoutParams(c.dp(10), c.dp(10)))
            list.addView(row)
            list.addView(W.divider(c), W.lp(h = c.dp(1)))
        }
        // Deleted mail is kept: Sampah, at the foot of the inbox, puts it back.
        val trash = e.trash()
        if (trash.isNotEmpty()) {
            val row = W.row(c).apply { setPadding(c.dp(16), c.dp(14), c.dp(16), c.dp(14)) }
            row.addView(c.ptext("Sampah", 15f, t.text, bold = true), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(c.ptext("${trash.size} surel", 13f, t.textDim))
            row.contentDescription = "Sampah, ${trash.size} surel yang dihapus"
            W.tappable(row) { openTrash() }
            list.addView(row)
        }
    }

    private fun openTrash() {
        val body = W.col(c, padH = 14)
        body.addView(c.ptext("Surel yang dihapus. Ketuk Kembalikan untuk menaruhnya lagi di kotak masuk.", 13.5f, t.textDim), W.lp().apply { bottomMargin = c.dp(10) })
        for (m in e.trash()) {
            val card = W.card(c).apply { setPadding(c.dp(14), c.dp(12), c.dp(14), c.dp(12)) }
            card.addView(c.ptext(m.subject, 15f, t.text, bold = true))
            card.addView(c.ptext(m.from + " · " + com.rudi.game.story.Tanggal.text(e.mailDay(m)), 12.5f, t.textDim))
            card.addView(W.button(c, "Kembalikan", filled = false, color = Apps.MAIL.color) {
                e.w.deletedMail -= m.id; h.changed(); h.toast("Surel dikembalikan"); h.nav.back(); openTrash()
            }, W.lp().apply { topMargin = c.dp(8) })
            body.addView(card, W.lp().apply { bottomMargin = c.dp(10) })
        }
        if (e.trash().isEmpty()) body.addView(W.empty(c, "Sampah kosong."))
        h.nav.openPage(h.nav.page("Sampah", Apps.MAIL.color, W.scroll(c, body))) { refresh() }
    }

    /** Opens a mail by id; one that was deleted (a Kuliah button points to it) comes back to the inbox first. */
    fun openById(id: String) { e.mailById(id)?.let { m -> if (m.id in e.w.deletedMail) { e.w.deletedMail -= m.id; h.changed() }; open(m) } }

    private fun open(m: Mail) {
        e.w.readMail += m.id
        h.changed()
        val body = W.col(c)
        body.addView(c.ptext(m.subject, 21f, t.text, bold = true))
        body.addView(c.ptext("${m.from} <${m.address}>\n${com.rudi.game.story.Campus.dayName(e.mailDay(m))}, ${com.rudi.game.story.Tanggal.textFrom(e.mailDay(m), e.w.day)}", 13f, t.textDim), W.lp().apply { topMargin = c.dp(4); bottomMargin = c.dp(14) })
        body.addView(c.ptext(com.rudi.game.story.Persona.text(e.mailBody(m)), 15.5f, t.text).apply { setLineSpacing(0f, 1.3f) })
        // Official mail points to where the thing lives: Kuliah, Pay or Kalender.
        m.open?.let { app -> Apps.all.firstOrNull { it.id == app }?.let { info ->
            body.addView(W.button(c, "Buka di ${info.name}", filled = false, color = Apps.MAIL.color) { h.nav.back(); h.openApp(app) }, W.lp().apply { topMargin = c.dp(14) })
        } }
        if (m.actions.isNotEmpty()) {
            body.addView(W.header(c, "Balas"))
            if (e.mailDone(m)) body.addView(c.ptext("Kamu sudah membalas surel ini.", 14f, W.ink(Apps.MAIL.color, t.bg), bold = true))
            else if (m.actions.all { e.w.day > it.dayTo }) body.addView(c.ptext("Batas waktunya sudah lewat, ${com.rudi.game.story.Tanggal.full(m.actions.maxOf { it.dayTo })}.", 14f, t.textDim, bold = true))
            else for (a in m.actions.filter { e.w.day <= it.dayTo }) {
                body.addView(W.button(c, a.label, color = Apps.MAIL.color) {
                    h.overlay.confirm("Kirim balasan ini?\n\n\"${a.reply}\"", "Kirim") {
                        e.mailAction(m, a); h.sfx(Sfx.SUCCESS); h.changed(); h.toast("Balasan terkirim")
                        h.nav.back(); open(m)
                    }
                }, W.lp().apply { bottomMargin = c.dp(8) })
            }
        }
        val del = W.button(c, "Hapus surel", filled = false, color = 0xFFE5484D.toInt()) {
            val ask = if (e.needsReply(m)) "Surel ini masih menunggu balasanmu" + (e.replyBy(m)?.let { " sampai " + com.rudi.game.story.Tanggal.full(it) } ?: "") + ". Hapus juga?"
                else "Hapus surel ini?"
            h.overlay.confirm(ask, "Hapus", safeNo = e.needsReply(m)) {
                e.w.deletedMail += m.id; h.changed(); h.nav.back()
                // One tap brings it back; later it waits in Sampah.
                h.overlay.confirm("Surel dihapus. Bisa dikembalikan dari Sampah di bawah kotak masuk.", "Urungkan", "Oke", safeNo = true) {
                    e.w.deletedMail -= m.id; h.changed(); refresh()
                }
            }
        }
        body.addView(del, W.lp().apply { topMargin = c.dp(20) })
        h.nav.openPage(h.nav.page("Surel", Apps.MAIL.color, W.scroll(c, body))) { refresh() }
    }
}

/** Berita: the town's news feed. */
class NewsApp(private val h: PhoneHost) {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine

    fun build(): View {
        val body = W.col(c, padH = 14)
        val feed = e.newsFeed().sortedByDescending { it.day }
        val earlier = e.newsEarlier()
        if (feed.isEmpty() && earlier.isEmpty()) body.addView(W.empty(c, "Belum ada berita."))
        (feed + earlier).forEachIndexed { i, n ->
            val old = i >= feed.size
            if (i == feed.size) body.addView(W.header(c, "Kabar sebelumnya"))
            val card = W.card(c).apply { setPadding(0, 0, 0, c.dp(14)) }
            card.clipToOutline = true
            card.addView(picture(n, if (i == 0 && !old) 1.9f else 2.6f))
            val inner = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(16), c.dp(12), c.dp(16), 0) }
            val tag = W.row(c)
            tag.addView(W.pill(c, n.category, Apps.NEWS.color))
            if (!old && n.id !in e.w.readNews) tag.addView(W.pill(c, "Baru", 0xFFE5484D.toInt()), LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = c.dp(6) })
            tag.addView(c.ptext(published(n), 12f, t.textDim), LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = c.dp(8) })
            inner.addView(tag)
            inner.addView(c.ptext(n.title, if (i == 0 && !old) 19f else 16f, t.text, bold = true), W.lp().apply { topMargin = c.dp(8) })
            card.addView(inner)
            W.tappable(card) { open(n) }
            body.addView(card, W.lp().apply { bottomMargin = c.dp(12) })
        }
        return h.nav.page(Apps.NEWS.name, Apps.NEWS.color, W.scroll(c, body))
    }

    /** "Hari ini" or "Hari 2": the day the item came out, not today. */
    private fun published(n: News) = if (n.day >= e.w.day) "Hari ini" else com.rudi.game.story.Tanggal.text(n.day)

    /** The item's picture: a painting of its place with nobody in it, or its own picture. */
    private fun picture(n: News, r: Float): View = if (n.place != null)
        PlaceView(c).apply { place = n.place; slot = n.at; rain = n.rainy; festival = n.festival; ratio = r }
    else CgView(c, n.picture, false).apply { ratio = r }

    fun openById(id: String) { (e.newsFeed() + e.newsEarlier()).firstOrNull { it.id == id }?.let { open(it) } }

    private fun open(n: News) {
        e.w.readNews += n.id
        h.changed()
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        body.addView(picture(n, 1.6f))
        val inner = W.col(c)
        inner.addView(W.pill(c, n.category, Apps.NEWS.color), W.lp(ViewGroup.LayoutParams.WRAP_CONTENT))
        inner.addView(c.ptext(n.title, 22f, t.text, bold = true), W.lp().apply { topMargin = c.dp(10) })
        inner.addView(c.ptext("Kabar Senja · " + published(n), 12f, t.textDim), W.lp().apply { topMargin = c.dp(4); bottomMargin = c.dp(14) })
        inner.addView(c.ptext(n.body, 16f, t.text).apply { setLineSpacing(0f, 1.35f) })
        body.addView(inner)
        h.nav.openPage(h.nav.page("Berita", Apps.NEWS.color, W.scroll(c, body)))
    }
}

/** Cuaca: today's weather, big and animated, and the forecast to the full moon. */
class WeatherApp(private val h: PhoneHost) {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine

    fun build(): View {
        e.markSeen("weather")
        val body = W.col(c)
        // Everything here reads the one sky the rest of the phone uses.
        val sky = e.sky
        val now = sky.weather
        val night = sky.night
        val hero = W.card(c, 24f).apply { gravity = Gravity.CENTER_HORIZONTAL; setPadding(c.dp(20), c.dp(24), c.dp(20), c.dp(24)) }
        // The big symbol and the reading follow the hour: a moon at night, cooler mornings and nights.
        hero.addView(WeatherIcon(c, sky.kind, animated = true, night = night), LinearLayout.LayoutParams(c.dp(120), c.dp(120)))
        hero.addView(c.ptext("${sky.temp}°", 54f, t.text, bold = true, gravity = Gravity.CENTER))
        hero.addView(c.ptext(if (night && sky.kind == "cerah") "Cerah, langit berbintang" else now.text, 17f, t.text, gravity = Gravity.CENTER))
        hero.addView(c.ptext("Kota Senja · ${com.rudi.game.story.Tanggal.full(e.w.day)} · ${e.w.slot.label}", 13f, t.textDim, gravity = Gravity.CENTER), W.lp().apply { topMargin = c.dp(6) })
        body.addView(hero)
        if (sky.rain) body.addView(c.ptext("Jalan ke Bukit Senja ditutup karena licin.", 14f, W.ink(0xFFE5484D.toInt(), t.bg), gravity = Gravity.CENTER), W.lp().apply { topMargin = c.dp(10) })
        else Slot.values().firstOrNull { it.ordinal > e.w.slot.ordinal && sky.kindAt(it) == "hujan" }?.let { s ->
            body.addView(c.ptext("Hujan mulai ${s.label.lowercase()}. Jalan ke Bukit Senja akan ditutup saat hujan.", 14f, t.textDim, gravity = Gravity.CENTER), W.lp().apply { topMargin = c.dp(10) })
        }
        // Today by part of the day, like a phone's hourly strip.
        body.addView(W.header(c, "Hari ini"))
        val strip = W.row(c).apply { setPadding(0, c.dp(4), 0, c.dp(4)) }
        for (s in Slot.values()) {
            val cell = W.col(c, padH = 0, padV = 6).apply { gravity = Gravity.CENTER_HORIZONTAL; if (s == e.w.slot) background = com.rudi.game.ui.roundRect(t.surface, c.dpf(14)) }
            cell.addView(c.ptext(s.label, 13f, if (s == e.w.slot) t.text else t.textDim, bold = s == e.w.slot, gravity = Gravity.CENTER))
            cell.addView(WeatherIcon(c, sky.kindAt(s), night = s == Slot.MALAM), LinearLayout.LayoutParams(c.dp(30), c.dp(30)).apply { topMargin = c.dp(4); bottomMargin = c.dp(4) })
            cell.addView(c.ptext("${sky.tempAt(s)}°", 15f, t.text, bold = true, gravity = Gravity.CENTER))
            strip.addView(cell, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(c.dp(2), 0, c.dp(2), 0) })
        }
        body.addView(strip)
        // The next five days, one line each.
        body.addView(W.header(c, "5 hari ke depan"))
        // From Bab 1's own days or, after them, the season's (the same sky every save gets on that day).
        for (wx in (e.w.day + 1..e.w.day + 5).map { Content.weatherOn(it) }) {
            val row = W.row(c).apply { setPadding(c.dp(4), c.dp(8), c.dp(4), c.dp(8)) }
            row.addView(c.ptext(com.rudi.game.story.Tanggal.text(wx.day), 15f, t.text), LinearLayout.LayoutParams(c.dp(90), ViewGroup.LayoutParams.WRAP_CONTENT))
            row.addView(WeatherIcon(c, wx.kind), LinearLayout.LayoutParams(c.dp(30), c.dp(30)))
            row.addView(c.ptext(wx.text, 14f, t.textDim).apply { setPadding(c.dp(12), 0, 0, 0) }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(c.ptext("${Sky.at(wx.day, 0).tempAt(Slot.PAGI)}° / ${Sky.at(wx.day, 0).tempAt(Slot.SIANG)}°", 15f, t.text, bold = true))
            body.addView(row)
        }
        return h.nav.page(Apps.WEATHER.name, Apps.WEATHER.color, W.scroll(c, body))
    }
}

/** A drawn weather symbol: sun, cloud with sun, or rain cloud; optionally animated. */
class WeatherIcon(context: android.content.Context, private val kind: String, private val animated: Boolean = false, private val night: Boolean = false) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    override fun onDraw(cv: Canvas) {
        val w = width.toFloat(); val s = w / 48f
        val tt = if (animated) android.os.SystemClock.uptimeMillis() / 1000f else 0f
        cv.save(); cv.scale(s, s)
        if (kind != "hujan" && night) {
            // A crescent moon in place of the sun.
            val mx = if (kind == "cerah") 24f else 18f; val my = if (kind == "cerah") 24f else 18f
            val moon = android.graphics.Path().apply { addCircle(mx, my, 10f, android.graphics.Path.Direction.CW) }
            val bite = android.graphics.Path().apply { addCircle(mx + 5f, my - 3f, 9f, android.graphics.Path.Direction.CW) }
            moon.op(bite, android.graphics.Path.Op.DIFFERENCE)
            p.color = 0xFFF2C94A.toInt(); cv.drawPath(moon, p)
        } else if (kind != "hujan") {
            p.color = 0xFFFFC94A.toInt()
            val sx = if (kind == "cerah") 24f else 18f; val sy = if (kind == "cerah") 24f else 18f
            for (i in 0 until 8) {
                val a = i * Math.PI / 4 + tt * 0.4
                p.strokeWidth = 2.5f
                cv.drawLine(sx + (11 * Math.cos(a)).toFloat(), sy + (11 * Math.sin(a)).toFloat(), sx + (15 * Math.cos(a)).toFloat(), sy + (15 * Math.sin(a)).toFloat(), p)
            }
            cv.drawCircle(sx, sy, 8f, p)
        }
        if (kind != "cerah") {
            val dx = if (animated) (Math.sin(tt.toDouble()) * 1.5).toFloat() else 0f
            p.color = if (kind == "hujan") 0xFF8A97B0.toInt() else 0xFFE8EEF6.toInt()
            cv.drawCircle(20f + dx, 27f, 8f, p); cv.drawCircle(29f + dx, 23f, 10f, p)
            cv.drawRoundRect(12f + dx, 26f, 40f + dx, 36f, 5f, 5f, p)
            if (kind == "hujan") {
                p.color = 0xFF5A96E6.toInt(); p.strokeWidth = 2.5f
                for (i in 0 until 4) {
                    val off = if (animated) ((tt * 20 + i * 5) % 10) else 3f
                    cv.drawLine(16f + i * 6, 38f + off, 14f + i * 6, 42f + off, p)
                }
            }
        }
        cv.restore()
        if (animated) postInvalidateOnAnimation()
    }
}
