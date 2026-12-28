package com.rudi.game.phone

import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.rudi.game.data.SaveStore
import com.rudi.game.story.Campus
import com.rudi.game.story.Content
import com.rudi.game.story.Job
import com.rudi.game.story.Lowongan
import com.rudi.game.story.JobGame
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.haptic
import com.rudi.game.ui.roundRect
import com.rudi.game.ui.shake
import kotlin.random.Random

/**
 * Kerja: today's part-time jobs at the faculty office (TU). Each job is a short mini-game; the
 * score sets the pay (50% to 100%) and the job takes in-game time.
 */
class WorkApp(private val h: PhoneHost) {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine

    /** "Rp 55.000–100.000": what a job pays at the lowest and the best score. */
    private fun payRange(j: Job): String = SaveStore.money(e.jobPay(j, 10)) + "–" + SaveStore.money(e.jobPay(j, 100)).removePrefix("Rp ")

    fun build(): View {
        e.markSeen("work")
        val body = W.col(c)
        body.addView(c.ptext("${com.rudi.game.story.Tanggal.now(e.w)} · ${e.w.slot.label} ${e.w.clock}", 14f, t.textDim))
        body.addView(c.ptext("Kerja paruh waktu di sela kuliah: di ruang TU fakultas, dan setelah Bab 1 juga di kota lewat Lowongan. Pekerjaan memakan waktu. Gaji masuk ke Pay sesuai nilai kerjamu: 55% di nilai terendah, penuh di nilai 100.", 13f, t.textDim).apply { setPadding(0, c.dp(4), 0, c.dp(6)) })
        val jobs = e.jobsToday()
        if (jobs.isEmpty()) body.addView(W.empty(c, "Belum ada pekerjaan hari ini."))
        for (j in jobs) body.addView(jobCard(j), W.lp().apply { bottomMargin = c.dp(10) })
        // What else is on today, so a free evening doesn't feel empty.
        val later = e.calendarFor(e.w.day).filter { it.minutes >= e.w.minutes && it.open != "work" }
        if (later.isNotEmpty()) {
            body.addView(W.header(c, "Acara hari ini"))
            for (ev in later) {
                val card = W.card(c)
                card.addView(c.ptext("${ev.time}  ${ev.title}", 15f, t.text))
                card.addView(c.ptext("Ketuk untuk membuka di Kalender", 12.5f, t.textDim))
                W.tappable(card) { h.nav.back(); h.openApp("calendar") }
                body.addView(card, W.lp().apply { bottomMargin = c.dp(8) })
            }
        }
        // A look at tomorrow's work: title, time and pay.
        if (e.w.day < com.rudi.game.story.World.LAST_DAY || com.rudi.game.story.Life.bab1Done(e.w)) {
            val next = e.jobsOn(e.w.day + 1)
            if (next.isNotEmpty()) {
                body.addView(W.header(c, "Besok (hari ${e.w.day + 1})"))
                for (j in next) {
                    val card = W.card(c)
                    val top = W.row(c)
                    top.addView(c.ptext(j.title, 15f, t.text, bold = true), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                    top.addView(c.ptext(payRange(j), 13.5f, W.ink(Apps.PAY.color), bold = true))
                    card.addView(top)
                    val slots = j.cond.slots.joinToString(", ") { it.label }.ifEmpty { "Kapan saja" }
                    card.addView(c.ptext("${slots} · ${j.minutes / 60} jam${if (j.minutes % 60 > 0) " ${j.minutes % 60} mnt" else ""}", 13f, t.textDim))
                    card.alpha = 0.85f
                    body.addView(card, W.lp().apply { bottomMargin = c.dp(8) })
                }
            }
        }
        lowongan(body)
        return h.nav.page(Apps.WORK.name, Apps.WORK.color, W.scroll(c, body))
    }

    /** Openings around the city after Bab 1: what each asks for, and a button to apply. */
    private fun lowongan(body: LinearLayout) {
        val list = Lowongan.visible(e.w)
        if (list.isEmpty()) return
        body.addView(W.header(c, "Lowongan di kota"))
        body.addView(c.ptext("Melamar memakan 1 jam dan Rp 5.000 untuk " + com.rudi.game.story.Lowongan.papers(e.w).lowercase() + ". Jawabannya datang besok pagi. Kenal orang dalam membantu.", 13f, t.textDim), W.lp().apply { bottomMargin = c.dp(6) })
        for (o in list) {
            val job = Content.jobs.first { it.id == o.job }
            val card = W.card(c)
            val top = W.row(c)
            top.addView(c.ptext(o.employer, 15f, t.text, bold = true), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            top.addView(c.ptext(SaveStore.money(job.pay), 13.5f, W.ink(Apps.PAY.color), bold = true))
            card.addView(top)
            card.addView(c.ptext(o.test, 13f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
            val mine = Campus.stat(e.w, o.stat)
            val inside = if (Lowongan.helped(e.w, o)) " (dibantu ${Content.contact(o.insider!!)?.name})" else ""
            card.addView(c.ptext("Syarat: ${Campus.statName(o.stat)} ${Lowongan.asked(e.w, o)}$inside · punyamu $mine", 13f, if (mine >= Lowongan.asked(e.w, o)) t.text else CLASH), W.lp().apply { topMargin = c.dp(4) })
            Lowongan.askHint(e.w, o)?.let { card.addView(c.ptext(it, 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(4) }) }
            if (Lowongan.canAsk(e.w, o)) card.addView(W.button(c, "Minta ${Content.contact(o.insider!!)?.name} membantu", filled = false, color = Apps.WORK.color) {
                val r = Lowongan.ask(e, o) ?: return@button
                h.toast(r); h.changed(); h.nav.back(); h.openApp("work")
            }, W.lp().apply { topMargin = c.dp(8) })
            // Shifts that would run into a job you already hold, before you apply.
            if (!Lowongan.hired(e.w, o.job)) Lowongan.clash(e.w, o)?.let { card.addView(c.ptext("Bentrok dengan $it", 13f, W.ink(CLASH), bold = true), W.lp().apply { topMargin = c.dp(4) }) }
            val why = Lowongan.whyNot(e, o)
            if (why != null) card.addView(c.ptext(why, 13f, t.textDim), W.lp().apply { topMargin = c.dp(6) })
            else card.addView(W.button(c, "Lamar dan ikut tes", color = Apps.WORK.color) {
                h.unlessSkipping(Lowongan.MINUTES, "melamar (1 jam)") { applyTest(o, job) }
            }, W.lp().apply { topMargin = c.dp(8) })
            body.addView(card, W.lp().apply { bottomMargin = c.dp(8) })
        }
    }

    private fun jobCard(j: Job): View {
        val card = W.card(c)
        val top = W.row(c)
        top.addView(c.ptext(j.title, 16f, t.text, bold = true), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        top.addView(c.ptext(payRange(j), 14f, W.ink(Apps.PAY.color), bold = true))
        card.addView(top)
        card.addView(c.ptext("Gaji sesuai nilai", 12f, t.textDim, gravity = Gravity.END), W.lp())
        card.addView(c.ptext(j.desc, 13.5f, t.textDim).apply { setPadding(0, c.dp(4), 0, c.dp(8)) })
        val slots = j.cond.slots.joinToString(", ") { it.label }.ifEmpty { "Kapan saja" }
        val info = W.row(c)
        info.addView(W.pill(c, slots, Apps.WORK.color), LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginEnd = c.dp(6) })
        info.addView(W.pill(c, "${j.minutes / 60} jam${if (j.minutes % 60 > 0) " ${j.minutes % 60} mnt" else ""}", t.textDim))
        if (j.id == "laporan") info.addView(W.pill(c, "Penting", 0xFFE5484D.toInt()), LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = c.dp(6) })
        card.addView(info)
        val done = e.w.jobsDone[e.jobKey(j)]
        // Started now: when it ends, and what in the Kalender it would run over.
        if (done == null && e.canWork(j)) {
            val when_ = W.row(c).apply { setPadding(0, c.dp(6), 0, 0) }
            when_.addView(W.pill(c, "Kalau mulai sekarang, selesai sekitar ${endText(j)}", Apps.WORK.color), ShopUi.wrap())
            card.addView(when_)
            clash(j)?.let { ev ->
                card.addView(W.pill(c, "Bentrok dengan ${ev.title} pukul ${ev.time}", CLASH), W.lp().apply { topMargin = c.dp(6) })
            }
        }
        val action: View = when {
            done != null -> c.ptext("Selesai · nilai $done · gaji ${SaveStore.money(e.jobPay(j, done))}", 14f, W.ink(Apps.PAY.color), bold = true)
            e.canWork(j) -> W.button(c, "Mulai kerja", color = Apps.WORK.color) {
                h.unlessSkipping(j.minutes, "bekerja " + com.rudi.game.story.Reminders.duration(j.minutes), dest = j.at) { start(j) }
            }
            else -> c.ptext(e.workBlocked(j) ?: "Bisa dikerjakan saat: $slots", 13f, t.textDim)
        }
        card.addView(action, W.lp().apply { topMargin = c.dp(10) })
        return card
    }

    private fun start(j: Job) {
        val relaxed = com.rudi.game.data.GameSettings(c).relaxedGames
        val game: MiniGame = when (j.game) { JobGame.SORT -> SortGame(j.level, relaxed); JobGame.MATCH -> MatchGame(j.level, relaxed) }
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(16), c.dp(14), c.dp(16), c.dp(24)) }
        val status = c.ptext(game.hint, 15f, t.text, bold = true, gravity = Gravity.CENTER)
        body.addView(status, W.lp().apply { bottomMargin = c.dp(12) })
        val area = FrameLayout(c)
        var started = false
        var finished = false

        // The rules first; the clock only starts with "Mulai".
        val intro = W.card(c)
        intro.addView(c.ptext("Cara main", 16f, t.text, bold = true))
        intro.addView(c.ptext(game.rules, 14f, t.text), W.lp().apply { topMargin = c.dp(4) })
        intro.addView(c.ptext(if (relaxed) "Mini game santai menyala: tanpa hitungan waktu, nilainya tetap 80." else game.scoring, 13f, t.textDim), W.lp().apply { topMargin = c.dp(6) })
        intro.addView(c.ptext("Gaji ${payRange(j)}, sesuai nilai.", 13f, W.ink(Apps.PAY.color), bold = true), W.lp().apply { topMargin = c.dp(6) })
        intro.addView(c.ptext("Memakan ${com.rudi.game.story.Reminders.duration(j.minutes)}, selesai sekitar ${endText(j)}.", 13f, t.text), W.lp().apply { topMargin = c.dp(6) })
        clash(j)?.let { ev ->
            intro.addView(c.ptext("Bentrok dengan ${ev.title} pukul ${ev.time}: acara itu akan terlewat.", 13f, W.ink(CLASH), bold = true), W.lp().apply { topMargin = c.dp(4) })
        }
        if (!relaxed) intro.addView(c.ptext("Lebih suka tanpa hitungan waktu? Nyalakan Mini game santai di Pengaturan game: nilainya tetap 80.", 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(6) })
        val cap = e.jobCap(j)
        if (e.jobTries(j) > 0) intro.addView(c.ptext("Pekerjaan ini sudah pernah kamu mulai lalu tinggalkan, jadi nilai tertinggi sekarang ${minOf(cap, nextCap(j))}.", 13f, W.ink(0xFFE5484D.toInt()), bold = true), W.lp().apply { topMargin = c.dp(6) })
        intro.addView(W.button(c, "Mulai", color = Apps.WORK.color) {
            e.startJob(j); h.changed()
            started = true
            body.removeView(intro)
            game.build(area, status) { score ->
                finished = true
                val earned = e.finishJob(j, score)
                val kept = e.w.jobsDone[e.jobKey(j)] ?: score
                h.sfx(Sfx.SUCCESS)
                h.changed()
                val note = if (kept < score) " (paling tinggi $kept)" else ""
                val result = "Pekerjaan selesai!\nNilai $kept$note · Gaji ${SaveStore.money(earned)}\nSekarang ${e.w.slot.label} ${e.w.clock}."
                if (!relaxed && e.shouldOfferRelaxed()) {
                    // Two low scores in a row: offer the gentler games once, kindly, and never again.
                    e.markRelaxedOffered(); h.changed()
                    h.overlay.confirm("$result\n\nMini game santai bisa dinyalakan kapan saja: tanpa hitungan waktu, nilainya tetap 80.", "Nyalakan", "Tidak usah") {
                        com.rudi.game.data.GameSettings(c).relaxedGames = true
                        h.toast("Mini game santai menyala. Bisa dimatikan di Pengaturan game.")
                    }
                } else h.overlay.confirm(result, "Oke", "") {}
                h.nav.back(); h.nav.back(); h.openApp("work")
            }
        }, W.lp().apply { topMargin = c.dp(12) })
        body.addView(intro, W.lp())
        body.addView(area, W.lp())
        h.nav.openPage(h.nav.page(j.title, Apps.WORK.color, body))
        // Leaving halfway asks first, and starting again later lowers the best score.
        h.nav.guardTop {
            if (!started || finished) return@guardTop false
            h.overlay.confirm("Berhenti di tengah pekerjaan?\nKalau mulai lagi nanti, nilai tertinggi turun jadi ${nextCap(j)}.", "Berhenti", "Lanjut kerja", safeNo = true) { h.nav.back() }
            true
        }
    }

    /**
     * Applying: a short round of the job's own mini game as the test. Its score, a word from inside
     * and how far you are past what is asked decide the answer the next morning (Lowongan.testTotal).
     */
    private fun applyTest(o: Lowongan.Opening, j: Job) {
        val relaxed = com.rudi.game.data.GameSettings(c).relaxedGames
        val game: MiniGame = when (j.game) { JobGame.SORT -> SortGame(1, relaxed); JobGame.MATCH -> MatchGame(1, relaxed) }
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(16), c.dp(14), c.dp(16), c.dp(24)) }
        val status = c.ptext(game.hint, 15f, t.text, bold = true, gravity = Gravity.CENTER)
        body.addView(status, W.lp().apply { bottomMargin = c.dp(12) })
        val area = FrameLayout(c)
        val intro = W.card(c)
        intro.addView(c.ptext("Tes lamaran: ${o.employer}", 16f, t.text, bold = true))
        intro.addView(c.ptext(o.test, 14f, t.text), W.lp().apply { topMargin = c.dp(4) })
        intro.addView(c.ptext(game.rules, 13.5f, t.text), W.lp().apply { topMargin = c.dp(6) })
        intro.addView(c.ptext("Lulus bila nilai tes${if (Lowongan.helped(e.w, o)) " + ${Lowongan.INSIDE_BONUS} dari orang dalam" else ""} dan kelebihan syaratmu mencapai ${Lowongan.PASS}. " + if (relaxed) "Mini game santai menyala: nilainya tetap 80." else "", 13f, t.textDim), W.lp().apply { topMargin = c.dp(6) })
        intro.addView(c.ptext("Melamar memakan 1 jam dan Rp 5.000. Jawabannya besok pagi.", 13f, t.textDim), W.lp().apply { topMargin = c.dp(6) })
        intro.addView(W.button(c, "Mulai tes", color = Apps.WORK.color) {
            body.removeView(intro)
            game.build(area, status) { score ->
                val r = Lowongan.apply(e, o, score) ?: return@build
                h.sfx(Sfx.SUCCESS); h.changed()
                h.overlay.confirm(r, "Oke", "") {}
                h.nav.back(); h.nav.back(); h.openApp("work")
            }
        }, W.lp().apply { topMargin = c.dp(12) })
        body.addView(intro, W.lp())
        body.addView(area, W.lp())
        h.nav.openPage(h.nav.page("Tes lamaran", Apps.WORK.color, body))
    }

    /** "12.05": when [j] would end if started now. */
    private fun endText(j: Job): String = com.rudi.game.story.World.clockText((e.w.minutes + j.minutes).coerceAtMost(24 * 60 - 1))

    /** The Kalender appointment that doing [j] now would run over, or null. */
    private fun clash(j: Job) = com.rudi.game.story.Reminders.wouldSkip(e, j.minutes, j.at)

    /** The best score after leaving the current try: one more try counts against it. */
    private fun nextCap(j: Job): Int = (e.jobCap(j) - 20).coerceAtLeast(50)

    private interface MiniGame {
        val hint: String
        val rules: String
        val scoring: String
        fun build(area: FrameLayout, status: TextView, done: (Int) -> Unit)
    }

    /** Tap the numbers from smallest to largest. Fewer mistakes and more speed = better score. */
    private inner class SortGame(level: Int, private val relaxed: Boolean) : MiniGame {
        private val n = if (level >= 2) 12 else 9
        override val hint = "Ketuk angka dari yang terkecil"
        override val rules = "Ada $n angka. Ketuk satu per satu dari yang terkecil sampai yang terbesar."
        override val scoring = "Waktu baru dihitung setelah kamu menekan Mulai. Tiap salah urutan dan tiap detik lebih lama mengurangi nilai."
        override fun build(area: FrameLayout, status: TextView, done: (Int) -> Unit) {
            val rnd = Random(SystemClock.uptimeMillis())
            val values = (1..n).map { rnd.nextInt(10, 999) }.distinct().let { if (it.size < n) (1..n).map { k -> k * 37 % 997 + k } else it }
            val sorted = values.sorted()
            var next = 0; var mistakes = 0
            val start = SystemClock.uptimeMillis()
            val grid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            val cols = 3
            values.chunked(cols).forEach { chunk ->
                val row = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL }
                chunk.forEach { v ->
                    val cell = c.ptext(v.toString(), 22f, t.text, bold = true, gravity = Gravity.CENTER).apply {
                        background = roundRect(t.surface, c.dpf(16), Apps.WORK.color, c.dp(1.5f))
                    }
                    cell.setOnClickListener {
                        if (cell.alpha < 1f) return@setOnClickListener
                        if (v == sorted[next]) {
                            cell.haptic(); h.sfx(Sfx.TAP)
                            cell.animate().alpha(0.25f).scaleX(0.9f).scaleY(0.9f).setDuration(150).start()
                            next++
                            status.text = "$next / ${values.size}"
                            if (next == values.size) {
                                val secs = (SystemClock.uptimeMillis() - start) / 1000f
                                val score = if (relaxed) RELAXED_SCORE else (100 - mistakes * 12 - ((secs - values.size * 1.2f).coerceAtLeast(0f) * 2).toInt()).coerceIn(10, 100)
                                done(score)
                            }
                        } else {
                            mistakes++; cell.shake(); h.sfx(Sfx.ERROR)
                            status.text = if (relaxed) "Belum yang itu, coba angka yang lebih kecil" else "Salah urutan · kesalahan $mistakes"
                        }
                    }
                    row.addView(cell, LinearLayout.LayoutParams(0, c.dp(84), 1f).apply { setMargins(c.dp(5), c.dp(5), c.dp(5), c.dp(5)) })
                }
                grid.addView(row)
            }
            area.addView(grid)
        }
    }

    /** Memory: flip two cards at a time to find matching documents. Fewer flips = better score. */
    private inner class MatchGame(level: Int, private val relaxed: Boolean) : MiniGame {
        private val pairs = if (level >= 2) 8 else 6
        override val hint = "Temukan pasangan dokumen yang sama"
        override val rules = "Ada $pairs pasang dokumen tertutup. Buka dua kartu sekaligus; kalau kodenya sama, pasangan itu selesai."
        override val scoring = "Tidak ada batas waktu. Makin sedikit kartu yang dibuka, makin tinggi nilaimu."
        override fun build(area: FrameLayout, status: TextView, done: (Int) -> Unit) {
            val codes = listOf("A-17", "B-04", "C-22", "D-09", "E-31", "F-12", "G-28", "H-05").take(pairs)
            val colors = intArrayOf(0xFFEC628C.toInt(), 0xFF5A96E6.toInt(), 0xFF46B482.toInt(), 0xFFF0AA3C.toInt(), 0xFFA06EDC.toInt(), 0xFF3CB4A0.toInt(), 0xFFDC6450.toInt(), 0xFF787896.toInt())
            val deck = (codes + codes).shuffled(Random(SystemClock.uptimeMillis()))
            var open: TextView? = null; var openCode = ""
            var found = 0; var flips = 0; var busy = false
            val grid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            deck.chunked(4).forEach { chunk ->
                val row = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL }
                chunk.forEach { code ->
                    val col = colors[codes.indexOf(code)]
                    val cell = c.ptext("?", 18f, t.textDim, bold = true, gravity = Gravity.CENTER).apply {
                        background = roundRect(t.surface, c.dpf(12), Apps.WORK.color, c.dp(1.5f))
                    }
                    fun show(on: Boolean) {
                        cell.animate().scaleX(0f).setDuration(110).withEndAction {
                            cell.text = if (on) code else "?"
                            cell.setTextColor(if (on) 0xFFFFFFFF.toInt() else t.textDim)
                            cell.background = roundRect(if (on) col else t.surface, c.dpf(12), Apps.WORK.color, c.dp(1.5f))
                            cell.animate().scaleX(1f).setDuration(110).start()
                        }.start()
                    }
                    cell.setOnClickListener {
                        if (busy || cell.tag == "done" || cell === open) return@setOnClickListener
                        h.sfx(Sfx.TAP); show(true)
                        val first = open
                        if (first == null) { open = cell; openCode = code; return@setOnClickListener }
                        flips++
                        if (openCode == code) {
                            cell.tag = "done"; first.tag = "done"; open = null; found++
                            status.text = "Cocok! $found / $pairs"
                            if (found == pairs) {
                                val score = if (relaxed) RELAXED_SCORE else (100 - (flips - pairs) * 6).coerceIn(10, 100)
                                cell.postDelayed({ done(score) }, 500)
                            }
                        } else {
                            busy = true
                            status.text = "Belum cocok"
                            cell.postDelayed({
                                show(false); first.let { f -> f.animate().scaleX(0f).setDuration(110).withEndAction {
                                    f.text = "?"; f.setTextColor(t.textDim); f.background = roundRect(t.surface, c.dpf(12), Apps.WORK.color, c.dp(1.5f))
                                    f.animate().scaleX(1f).setDuration(110).start()
                                }.start() }
                                open = null; busy = false
                            }, 700)
                        }
                    }
                    row.addView(cell, LinearLayout.LayoutParams(0, c.dp(76), 1f).apply { setMargins(c.dp(4), c.dp(4), c.dp(4), c.dp(4)) })
                }
                grid.addView(row)
            }
            area.addView(grid)
        }
    }

    companion object {
        /** The fixed score in "Mini game santai": 80, so 90% of the pay. */
        const val RELAXED_SCORE = 80

        /** Amber for a clash with an appointment. */
        const val CLASH = 0xFFD98A00.toInt()
    }
}
