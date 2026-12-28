package com.rudi.game.phone

import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import com.rudi.game.story.Campus
import com.rudi.game.story.Content
import com.rudi.game.story.HomeLife
import com.rudi.game.story.Reminders
import com.rudi.game.story.World
import com.rudi.game.ui.dp

/**
 * "Kuliah": the student's week at a glance (story/Campus). On top, the three stats and
 * what raises them; then today's lecture with one button to go in (or the way there),
 * the assignments with their deadlines, studying and the canteen, the club, the grades
 * with the running IP, and the week's timetable at the bottom.
 */
class KuliahApp(private val h: PhoneHost) {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine
    private val w get() = e.w
    private val body = W.col(c)
    private val accent = Apps.KULIAH.color

    fun build(): View {
        fill()
        return h.nav.page(Apps.KULIAH.name, accent, W.scroll(c, body))
    }

    private fun gap(v: View, bottom: Int = 8) = body.addView(v, W.lp().apply { bottomMargin = c.dp(bottom) })

    private fun fill() {
        body.removeAllViews()
        stats()
        today()
        tasks()
        study()
        club()
        grades()
        timetable()
    }

    // ------------------------------------------------------------ stats

    private fun stats() {
        val box = W.card(c)
        for ((i, k) in Campus.STATS.withIndex()) {
            val v = Campus.stat(w, k)
            val head = W.row(c)
            head.addView(c.ptext(Campus.statName(k), 15f, t.text, bold = true), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            head.addView(c.ptext("${Campus.level(v)} · $v", 13f, t.textDim))
            box.addView(head, W.lp().apply { if (i > 0) topMargin = c.dp(10) })
            box.addView(bar(v, colorOf(k)), W.lp(h = c.dp(8)).apply { topMargin = c.dp(4) })
            box.addView(c.ptext(Campus.statHint(k), 12f, t.textDim), W.lp().apply { topMargin = c.dp(3) })
        }
        gap(box, 12)
    }

    private fun colorOf(k: String): Int = when (k) {
        Campus.AKADEMIK -> 0xFF7A5CC8.toInt(); Campus.SOSIAL -> 0xFFE0789A.toInt(); else -> 0xFF3CAA78.toInt()
    }

    private fun bar(v: Int, col: Int): View {
        val frame = FrameLayout(c)
        frame.background = GradientDrawable().apply { cornerRadius = c.dp(4).toFloat(); setColor(W.soft(col)) }
        val fillView = View(c).apply { background = GradientDrawable().apply { cornerRadius = c.dp(4).toFloat(); setColor(col) } }
        frame.addView(fillView, FrameLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT))
        frame.post { fillView.layoutParams = FrameLayout.LayoutParams(frame.width * v.coerceIn(0, 100) / 100, ViewGroup.LayoutParams.MATCH_PARENT) }
        return frame
    }

    // ------------------------------------------------------------ today's lecture

    private fun today() {
        body.addView(W.header(c, "Hari ini · ${com.rudi.game.story.Tanggal.full(w.day)}"))
        val course = Campus.courseOn(w.day)
        val box = W.card(c)
        if (course == null) {
            box.addView(c.ptext(when {
                w.day < Campus.FIRST_DAY -> "Kuliah mulai ${com.rudi.game.story.Tanggal.full(Campus.FIRST_DAY)}."
                Campus.lecturesOver(w.day) -> Campus.afterLectures(w)
                Campus.onBreak(w.day) -> "Libur semester. Kuliah semester ${Campus.semester(w.day) + 2} mulai ${com.rudi.game.story.Tanggal.full(Campus.nextSemesterStart(w.day))}."
                else -> "Hari ini libur kuliah. Waktu yang pas untuk mengerjakan tugas atau bertemu teman."
            }, 14f, t.text))
            gap(box, 12); return
        }
        box.addView(c.ptext(course.name, 16f, t.text, bold = true))
        box.addView(c.ptext("${World.clockText(course.start)} sampai ${World.clockText(course.end)} · ${course.lecturer} · Kampus", 13f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
        Campus.quizzes.firstOrNull { it.course == course.id && it.day == w.day }?.let {
            box.addView(W.pill(c, "Ada ${it.title} hari ini", WorkApp.CLASH), ShopUi.wrap().apply { topMargin = c.dp(6) })
        }
        val why = Campus.attendBlocked(e)
        when {
            Campus.attended(w, course, w.day) -> box.addView(W.pill(c, "Kamu hadir", 0xFF3CAA78.toInt()), ShopUi.wrap().apply { topMargin = c.dp(8) })
            why == null -> box.addView(W.button(c, "Ikut kuliah", color = accent) {
                val minutes = (course.end - w.minutes).coerceAtLeast(30)
                h.unlessSkipping(minutes, "ikut kuliah (" + Reminders.duration(minutes) + ")", dest = Campus.PLACE) {
                    val r = Campus.attend(e) ?: return@unlessSkipping
                    h.sfx(Sfx.SUCCESS); h.toast(r); h.changed(); fill()
                }
            }, W.lp().apply { topMargin = c.dp(10) })
            else -> reason(box, why, way(why, Campus.PLACE, course.start - 30))
        }
        gap(box, 12)
    }

    /** A way past [why]: the map when it is a matter of going there, a wait when it is a matter of the hour. */
    private fun way(why: String, place: String, from: Int): View? = when {
        why.contains("lewat Peta") -> small("Buka Peta") { h.openApp("map", place) }
        why.startsWith("Kelas dibuka") || why.startsWith("Kumpul mulai") -> {
            val wait = from - w.minutes
            small("Tunggu sampai ${World.clockText(from)}") {
                h.unlessSkipping(wait, "menunggu ${Reminders.duration(wait)}") {
                    h.overlay.confirm("Tunggu ${Reminders.duration(wait)} sampai pukul ${World.clockText(from)}?", "Tunggu") {
                        e.advance(wait); e.refresh(); h.changed(); fill()
                    }
                }
            }
        }
        else -> null
    }

    private fun reason(box: LinearLayout, why: String, way: View?) {
        val row = W.row(c).apply { setPadding(0, c.dp(8), 0, 0); gravity = Gravity.CENTER_VERTICAL }
        row.addView(c.ptext(why, 12.5f, t.textDim), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        if (way != null) row.addView(way, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = c.dp(8) })
        box.addView(row)
    }

    // ------------------------------------------------------------ assignments

    private fun tasks() {
        val shown = Campus.tasks.filter { it.given <= w.day && w.day - it.due <= 14 }
        body.addView(W.header(c, "Tugas"))
        if (shown.isEmpty()) { gap(W.empty(c, "Belum ada tugas."), 12); return }
        for (task in shown.sortedBy { (if (Campus.taskDone(w, it) || w.day > it.due) 100 else 0) + it.due }) {
            val box = W.card(c)
            box.addView(c.ptext(task.title, 15f, t.text, bold = true))
            box.addView(c.ptext(Campus.course(task.course, task.due).name + " · " + task.desc, 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
            val score = Campus.taskScore(w, task)
            when {
                score != null -> box.addView(W.pill(c, "Dikumpulkan · nilai $score", 0xFF3CAA78.toInt()), ShopUi.wrap().apply { topMargin = c.dp(6) })
                w.day > task.due -> box.addView(W.pill(c, "Tidak dikumpulkan", WorkApp.CLASH), ShopUi.wrap().apply { topMargin = c.dp(6) })
                else -> {
                    val left = task.due - w.day
                    val due = "Batas ${com.rudi.game.story.Tanggal.full(task.due)}" + when (left) { 0 -> " · hari ini"; 1 -> " · besok"; else -> " · $left hari lagi" }
                    box.addView(W.pill(c, due + " · " + Reminders.duration(task.minutes), if (left <= 1) WorkApp.CLASH else accent), ShopUi.wrap().apply { topMargin = c.dp(6) })
                    val why = Campus.taskBlocked(e, task)
                    if (why == null) box.addView(W.button(c, "Kerjakan sekarang", color = accent) {
                        h.unlessSkipping(task.minutes, "mengerjakan tugas (" + Reminders.duration(task.minutes) + ")") {
                            val r = Campus.doTask(e, task) ?: return@unlessSkipping
                            h.sfx(Sfx.SUCCESS); h.toast(r); h.changed(); fill()
                        }
                    }, W.lp().apply { topMargin = c.dp(8) })
                    else reason(box, why, when {
                        why.startsWith("Kerjakan di rumah") -> small("Pulang lewat Peta") { h.openApp("map", "rumah") }
                        task.id == Campus.ESSAY -> small("Buka surel") { h.openApp("mail", "m_esai_laras") }
                        else -> null
                    })
                }
            }
            gap(box)
        }
        body.addView(View(c), W.lp(h = c.dp(4)))
    }

    // ------------------------------------------------------------ studying and the canteen

    private fun study() {
        body.addView(W.header(c, "Belajar dan kampus"))
        Campus.quizToStudy(w)?.let { q ->
            val ready = Campus.prepared(w, q)
            val when_ = if (q.day == w.day) "hari ini" else if (q.day == w.day + 1) "besok" else "${com.rudi.game.story.Tanggal.text(q.day)}"
            gap(c.ptext("Belajar sekarang menyiapkan ${q.title} ${Campus.course(q.course, q.day).name} $when_. " + if (ready) "Kamu sudah belajar untuk ujian ini." else "Belajar dulu supaya nilainya lebih baik.", 13f, t.textDim))
        }
        // A makeup exam Pak Seno granted: when, where, and the button on its day.
        for (q in com.rudi.game.story.Susulan.pending(w)) {
            val box = W.card(c)
            box.addView(c.ptext("Ujian susulan ${Campus.course(q.course, q.day).name}", 15f, t.text, bold = true))
            box.addView(c.ptext("${com.rudi.game.story.Tanggal.full(com.rudi.game.story.Susulan.day(q))}, pukul ${com.rudi.game.story.World.clockText(com.rudi.game.story.Susulan.FROM)} sampai ${com.rudi.game.story.World.clockText(com.rudi.game.story.Susulan.UNTIL)} di Kampus. Nilai paling tinggi ${com.rudi.game.story.Susulan.CAP}.", 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
            val why = com.rudi.game.story.Susulan.blocked(w, q)
            if (why != null) reason(box, why, way(why, Campus.PLACE, com.rudi.game.story.Susulan.FROM))
            else box.addView(W.button(c, "Ikut ujian susulan", color = accent) {
                h.unlessSkipping(90, "ujian susulan (1 jam 30 menit)", dest = Campus.PLACE) {
                    val r = com.rudi.game.story.Susulan.take(e, q) ?: return@unlessSkipping
                    h.sfx(Sfx.SUCCESS); h.toast(r); h.changed(); fill()
                }
            }, W.lp().apply { topMargin = c.dp(10) })
            gap(box, 12)
        }
        for (a in Campus.study) {
            val why = Campus.activityBlocked(e, a)
            val box = W.card(c)
            val top = W.row(c)
            val text = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            text.addView(c.ptext(a.label, 15f, t.text, bold = true))
            text.addView(c.ptext(a.desc + if (com.rudi.game.story.Puasa.breaks(w, a.effects)) com.rudi.game.story.Puasa.NOTE else "", 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
            text.addView(W.pill(c, Reminders.duration(a.minutes) + " · " + Content.place(a.place).name, accent), ShopUi.wrap().apply { topMargin = c.dp(6) })
            top.addView(text, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            if (why == null) {
                top.addView(W.button(c, if (a.id == "kantin") "Makan" else "Belajar", color = accent) {
                    h.unlessSkipping(a.minutes, a.label.replaceFirstChar { it.lowercase() } + " (" + Reminders.duration(a.minutes) + ")", dest = a.place) {
                        val r = Campus.doActivity(e, a) ?: return@unlessSkipping
                        h.sfx(Sfx.POP); h.toast(r); h.changed(); fill()
                    }
                }.apply { setPadding(c.dp(14), c.dp(8), c.dp(14), c.dp(8)); minHeight = c.dp(44) },
                    LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = c.dp(10) })
            }
            box.addView(top)
            if (why != null) {
                reason(box, why, if (why.startsWith("Hanya bisa di")) small("Buka Peta") { h.openApp("map", a.place) } else null)
                box.alpha = 0.82f
            }
            gap(box)
        }
        body.addView(View(c), W.lp(h = c.dp(4)))
    }

    // ------------------------------------------------------------ the club

    private fun club() {
        body.addView(W.header(c, "UKM"))
        val mine = Campus.joined(w)
        if (mine == null) {
            gap(c.ptext("Pilih satu unit kegiatan mahasiswa. Kegiatannya seminggu sekali." + if (Campus.switching(w)) " Pindah UKM berlaku mulai Senin depan." else "", 13f, t.textDim))
            for (club in Campus.clubs) {
                val box = W.card(c)
                box.addView(c.ptext(club.name, 15f, t.text, bold = true))
                box.addView(c.ptext(club.desc, 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
                box.addView(W.pill(c, "Setiap ${Campus.DAY_NAMES[club.weekday + 2]} ${World.clockText(club.start)} · ${Content.place(club.place).name}", accent), ShopUi.wrap().apply { topMargin = c.dp(6) })
                box.addView(W.button(c, "Gabung", filled = false, color = accent) {
                    h.overlay.confirm("Gabung ${club.name}? Kegiatannya tiap ${Campus.DAY_NAMES[club.weekday + 2]} ${World.clockText(club.start)} di ${Content.place(club.place).name}." + if (Campus.switching(w)) "\nKamu mulai ikut Senin depan." else "", "Gabung") {
                        Campus.join(w, club.id); h.sfx(Sfx.POP); h.toast("Kamu bergabung dengan ${club.name}."); h.changed(); fill()
                    }
                }, W.lp().apply { topMargin = c.dp(8) })
                gap(box)
            }
            body.addView(View(c), W.lp(h = c.dp(4)))
            return
        }
        val box = W.card(c)
        box.addView(c.ptext(mine.name, 15f, t.text, bold = true))
        box.addView(c.ptext(mine.desc, 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
        val next = Campus.nextMeeting(w, mine)
        val whenText = if (next == w.day) "hari ini" else "${com.rudi.game.story.Tanggal.full(next)}"
        box.addView(W.pill(c, "Berikutnya $whenText pukul ${World.clockText(mine.start)} · ${Content.place(mine.place).name}", accent), ShopUi.wrap().apply { topMargin = c.dp(6) })
        val why = Campus.meetBlocked(e, mine)
        if (why == null) box.addView(W.button(c, "Ikut kegiatan", color = accent) {
            h.unlessSkipping(120, "ikut ${mine.name} (2 jam)", dest = mine.place) {
                val r = Campus.meet(e, mine) ?: return@unlessSkipping
                h.sfx(Sfx.SUCCESS); h.toast(r); h.changed(); fill()
            }
        }, W.lp().apply { topMargin = c.dp(8) })
        else if (Campus.weekday(w.day) == mine.weekday) reason(box, why, way(why, mine.place, mine.start - 30))
        box.addView(W.button(c, "Ganti UKM", filled = false, color = accent) {
            h.overlay.confirm("Keluar dari ${mine.name} dan pilih UKM lain?", "Pilih lagi", "Batal") {
                Campus.leave(w); h.changed(); fill()
            }
        }.apply { textSize = 13f * com.rudi.game.phone.Themes.cur.textScale }, W.lp().apply { topMargin = c.dp(8) })
        gap(box, 12)
    }

    // ------------------------------------------------------------ grades

    private fun grades() {
        val over = Campus.semester(w.day) >= Campus.SEMESTERS
        body.addView(W.header(c, if (over) "Transkrip" else "Nilai"))
        val box = W.card(c)
        val sem = Campus.semester(w.day).coerceAtMost(Campus.SEMESTERS - 1)
        val ip = Campus.ip(w, sem)
        if (!over) {
            val label = if (Campus.onBreak(w.day)) "IP semester ${sem + 1}" else "IP sementara semester ${sem + 1}"
            box.addView(c.ptext(if (ip == null) "$label: belum ada" else "$label: ${Campus.ipText(ip)}", 16f, t.text, bold = true))
        }
        // The running IPK over the semesters reported so far, and what the grades at the yudisium need.
        com.rudi.game.story.Skripsi.ipk(w)?.let { ipk ->
            box.addView(c.ptext((if (over) "IPK akhir: " else "IPK sementara: ") + Campus.ipText(ipk), if (over) 16f else 14f, t.text, bold = true))
        }
        val grade = com.rudi.game.story.Skripsi.PREDIKAT_NAMES.entries.firstOrNull { w.has("predikat_" + it.key) }
        box.addView(c.ptext(if (grade != null) "Predikat kelulusan: ${grade.value}." else "Predikat di yudisium: Dengan Pujian butuh IPK 3,51 dan lulus tepat waktu; Sangat Memuaskan 3,01; Memuaskan 2,76.", 12.5f, t.textDim), W.lp().apply { bottomMargin = c.dp(4) })
        // Earlier semesters' reports.
        for (s in 0 until (if (over) Campus.SEMESTERS else sem)) w.vars["ips_$s"]?.let { box.addView(c.ptext("Rapor semester ${s + 1}: IP ${Campus.ipText(it / 100.0)}", 13f, t.textDim)) }
        box.addView(c.ptext("Dari kehadiran (30%), tugas (40%) dan kuis (30%).", 12f, t.textDim), W.lp().apply { topMargin = c.dp(2); bottomMargin = c.dp(6) })
        for (course in Campus.coursesOn(w.day)) {
            val score = Campus.courseScore(w, course, sem)
            val row = W.row(c).apply { setPadding(0, c.dp(5), 0, c.dp(5)) }
            val name = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            name.addView(c.ptext(course.name, 14f, t.text))
            val absent = Campus.held(w, course, sem).count { !Campus.attended(w, course, it) }
            if (absent > 0) name.addView(c.ptext("Tidak hadir $absent kali", 12f, t.textDim))
            row.addView(name, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(c.ptext(if (score == null) "-" else "${Campus.letter(score).first} · $score", 14f, if (score == null) t.textDim else t.text, bold = score != null))
            box.addView(row)
        }
        // The club you joined, in the same week view.
        Campus.joined(w)?.let { club ->
            val row = W.row(c).apply { setPadding(0, c.dp(4), 0, c.dp(4)) }
            row.addView(c.ptext(Campus.DAY_NAMES[club.weekday + 2], 14f, t.textDim, bold = true), LinearLayout.LayoutParams(c.dp(64), ViewGroup.LayoutParams.WRAP_CONTENT))
            row.addView(c.ptext(club.name + " · " + Content.place(club.place).name, 14f, t.text), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(c.ptext(World.clockText(club.start), 13f, t.textDim))
            box.addView(row)
        }
        gap(box, 12)
    }

    // ------------------------------------------------------------ the week

    private fun timetable() {
        body.addView(W.header(c, "Jadwal mingguan"))
        val box = W.card(c)
        for (course in Campus.coursesOn(w.day)) {
            val row = W.row(c).apply { setPadding(0, c.dp(4), 0, c.dp(4)) }
            val today = Campus.courseOn(w.day)?.id == course.id
            row.addView(c.ptext(Campus.DAY_NAMES[course.weekday + 2], 14f, if (today) accent else t.textDim, bold = true), LinearLayout.LayoutParams(c.dp(64), ViewGroup.LayoutParams.WRAP_CONTENT))
            row.addView(c.ptext(course.name, 14f, t.text, bold = today), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(c.ptext(World.clockText(course.start), 13f, t.textDim))
            box.addView(row)
        }
        gap(box, 12)
    }

    private fun small(text: String, go: () -> Unit) = W.button(c, text, filled = false, color = accent) { go() }.apply {
        textSize = 13f * com.rudi.game.phone.Themes.cur.textScale; setPadding(c.dp(12), c.dp(6), c.dp(12), c.dp(6)); minHeight = c.dp(40)
    }
}
