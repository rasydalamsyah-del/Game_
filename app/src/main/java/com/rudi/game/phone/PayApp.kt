package com.rudi.game.phone

import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import com.rudi.game.data.SaveStore
import com.rudi.game.story.Content
import com.rudi.game.story.World
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.roundRect
import com.rudi.game.ui.shake

/** Pay: the in-game wallet. Balance, sending money to contacts, and every transaction. */
class PayApp(private val h: PhoneHost) {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine

    /** "Bulan ini": the next rent and Ibu's next transfer, so the money of the month can be planned. */
    private fun month(body: LinearLayout) {
        val w = e.w
        val kos = com.rudi.game.story.Kos
        val cur = kos.current(w)
        val transfer = kos.nextTransfer(w)
        if (cur == null && transfer == null) return
        body.addView(W.header(c, "Bulan ini"))
        val box = W.card(c)
        fun line(label: String, value: String, color: Int = t.text) = box.addView(W.row(c).apply {
            setPadding(0, c.dp(2), 0, c.dp(2))
            addView(c.ptext(label, 14f, t.textDim), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            addView(c.ptext(value, 14f, color, bold = true))
        })
        if (cur != null) kos.dueDay(w)?.let { line("Sewa ${cur.name}, ${com.rudi.game.story.Tanggal.text(it)}", "-" + kos.rp(kos.price(w, cur)), W.ink(WorkApp.CLASH)) }
        if (kos.owed(w) > 0) line("Tunggakan sewa", "-" + kos.rp(kos.owed(w)), W.ink(WorkApp.CLASH))
        transfer?.let { line("Kiriman Ibu, ${com.rudi.game.story.Tanggal.text(it)}", "+" + kos.rp(kos.MONTHLY), W.ink(Apps.PAY.color)) }
        body.addView(box, W.lp().apply { bottomMargin = c.dp(6) })
    }

    /** "Bulan lalu": last month's money in and out, the three biggest kinds of spending, and the change from the month before. */
    private fun lastMonth(body: LinearLayout) {
        val r = com.rudi.game.story.PayRecap.lastMonth(e.w) ?: return
        body.addView(W.header(c, "Bulan lalu, ${r.month}"))
        val box = W.card(c)
        fun line(label: String, value: String, color: Int = t.text, dim: Boolean = false) = box.addView(W.row(c).apply {
            setPadding(0, c.dp(2), 0, c.dp(2))
            addView(c.ptext(label, 14f, if (dim) t.textDim else t.text), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            addView(c.ptext(value, 14f, color, bold = !dim))
        })
        line("Masuk", "+" + SaveStore.money(r.income), W.ink(Apps.PAY.color))
        line("Keluar", "-" + SaveStore.money(r.spending), W.ink(WorkApp.CLASH))
        for ((kind, sum) in r.top) line("   $kind", SaveStore.money(sum), t.textDim, dim = true)
        r.spendingBefore?.takeIf { it > 0 }?.let { before ->
            val diff = r.spending - before
            // When the months held very different numbers of days (a break runs two or three dates a day),
            // compare a day's spending, not the month's.
            val uneven = r.days > 0 && r.daysBefore > 0 && (r.days * 2 < r.daysBefore * 3 && r.daysBefore * 2 < r.days * 3).not()
            val text = if (uneven) {
                val a = r.spending / r.days; val b = before / r.daysBefore
                "Rata-rata ${SaveStore.money(a)} sehari, " + (if (a >= b) "naik" else "turun") + " dari ${SaveStore.money(b)} (jumlah hari bermainnya berbeda karena libur)"
            } else when {
                diff == 0L -> "Pengeluaran sama dengan bulan sebelumnya"
                diff > 0 -> "Pengeluaran naik ${SaveStore.money(diff)} dari bulan sebelumnya"
                else -> "Pengeluaran turun ${SaveStore.money(-diff)} dari bulan sebelumnya"
            }
            box.addView(c.ptext(text, 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(6) })
        }
        body.addView(box, W.lp().apply { bottomMargin = c.dp(6) })
    }

    fun build(): View {
        e.markSeen("pay")
        val body = W.col(c)
        val card = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(0xFF2E9E6E.toInt(), 0xFF1F6F7A.toInt())).apply { cornerRadius = c.dpf(22) }
            setPadding(c.dp(22), c.dp(20), c.dp(22), c.dp(20))
            elevation = c.dpf(4)
        }
        card.addView(c.ptext("Saldo Pay", 14f, 0xCCFFFFFF.toInt()))
        card.addView(c.ptext(SaveStore.money(e.w.money), 32f, 0xFFFFFFFF.toInt(), bold = true))
        card.addView(c.ptext("${com.rudi.game.story.Tanggal.full(e.w.day)} · ${e.w.clock}", 12f, 0x99FFFFFF.toInt()), W.lp().apply { topMargin = c.dp(6) })
        body.addView(card)

        val actions = W.row(c).apply { setPadding(0, c.dp(14), 0, c.dp(4)) }
        actions.addView(W.button(c, "Kirim uang", color = Apps.PAY.color) { sendPage() }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = c.dp(6) })
        actions.addView(W.button(c, "Cara dapat uang", filled = false, color = Apps.PAY.color) {
            h.overlay.confirm("Uang didapat dari aplikasi Kerja. Selesaikan pekerjaan untuk menerima gaji di Pay.", "Buka Kerja") { h.openApp("work") }
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = c.dp(6) })
        body.addView(actions)
        month(body)
        lastMonth(body)

        // Where the money went, by kind, over the last seven days (today included), said in the title.
        val spent = e.w.txns.filter { it.amount < 0 && it.day > e.w.day - 7 }.groupBy { kindOf(it.label) }.mapValues { (_, l) -> l.sumOf { -it.amount } }
            .entries.sortedByDescending { it.value }
        if (spent.isNotEmpty()) {
            body.addView(W.header(c, "Pengeluaran 7 hari terakhir"))
            val box = W.card(c)
            val total = spent.sumOf { it.value }
            box.addView(W.row(c).apply {
                setPadding(0, 0, 0, c.dp(6))
                addView(c.ptext("Total", 14f, t.textDim), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                addView(c.ptext(SaveStore.money(total), 15f, t.text, bold = true))
            })
            val top = spent.first().value.coerceAtLeast(1)
            for ((kind, sum) in spent) {
                val row = W.row(c).apply { setPadding(0, c.dp(4), 0, c.dp(4)) }
                row.addView(c.ptext(kind, 14f, t.text), LinearLayout.LayoutParams(c.dp(120), ViewGroup.LayoutParams.WRAP_CONTENT))
                val bar = android.widget.FrameLayout(c)
                bar.addView(View(c).apply { background = roundRect(Apps.PAY.color, c.dpf(4)) },
                    android.widget.FrameLayout.LayoutParams(0, c.dp(8)).apply { gravity = Gravity.CENTER_VERTICAL })
                row.addView(bar, LinearLayout.LayoutParams(0, c.dp(12), 1f).apply { marginEnd = c.dp(8) })
                bar.post { (bar.getChildAt(0).layoutParams as android.widget.FrameLayout.LayoutParams).width = (bar.width * sum / top).toInt().coerceAtLeast(c.dp(4)); bar.getChildAt(0).requestLayout() }
                row.addView(c.ptext(SaveStore.money(sum), 13.5f, t.text, bold = true))
                row.contentDescription = "$kind ${SaveStore.money(sum)}"
                box.addView(row)
            }
            body.addView(box)
        }

        body.addView(W.header(c, "Riwayat transaksi"))
        val list = e.w.txns.asReversed()
        if (list.isEmpty()) body.addView(W.empty(c, "Belum ada transaksi."))
        // Grouped by day, newest first, each day with what came in and went out.
        for ((day, txs) in list.groupBy { it.day }) {
            val inn = txs.filter { it.amount > 0 }.sumOf { it.amount }
            val out = txs.filter { it.amount < 0 }.sumOf { -it.amount }
            val head = W.row(c).apply { setPadding(c.dp(4), c.dp(12), c.dp(4), c.dp(4)) }
            head.addView(c.ptext(if (day == e.w.day) "Hari ini" else com.rudi.game.story.Tanggal.text(day), 14f, t.text, bold = true), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            // Only the parts that happened: a day with no income says nothing about "Masuk Rp 0".
            head.addView(c.ptext(listOfNotNull(if (inn > 0) "Masuk ${SaveStore.money(inn)}" else null, if (out > 0) "Keluar ${SaveStore.money(out)}" else null).joinToString(" · "), 12f, t.textDim))
            body.addView(head)
            for (tx in txs) {
                val row = W.row(c).apply { setPadding(c.dp(4), c.dp(10), c.dp(4), c.dp(10)) }
                val mid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
                mid.addView(c.ptext(tx.label, 15f, t.text))
                // A monthly summary has no time of its own.
                mid.addView(c.ptext(if (tx.count > 0) "Ringkasan bulanan · ${tx.count} transaksi" else if (tx.label.startsWith(World.SUMMARY)) "Ringkasan bulanan" else World.clockText(tx.minutes), 12f, t.textDim))
                row.addView(mid, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                val plus = tx.amount > 0
                row.addView(c.ptext((if (plus) "+" else "−") + SaveStore.money(kotlin.math.abs(tx.amount)), 15f,
                    W.ink(if (plus) 0xFF2E9E6E.toInt() else 0xFFE5484D.toInt(), t.bg), bold = true))
                body.addView(row)
                body.addView(W.divider(c), W.lp(h = c.dp(1)))
            }
        }
        // Where the money at the start came from: your savings when the story begins.
        val start = e.w.money - e.w.txns.sumOf { it.amount }
        val first = W.row(c).apply { setPadding(c.dp(4), c.dp(12), c.dp(4), c.dp(10)) }
        val mid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        mid.addView(c.ptext("Saldo awal", 15f, t.text))
        mid.addView(c.ptext("Tabunganmu saat cerita dimulai · Hari 1", 12f, t.textDim))
        first.addView(mid, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        first.addView(c.ptext(SaveStore.money(start), 15f, t.text, bold = true))
        body.addView(first)
        return h.nav.page(Apps.PAY.name, Apps.PAY.color, W.scroll(c, body))
    }

    private fun kindOf(label: String): String = com.rudi.game.story.PayRecap.kindOf(label)

    private fun sendPage() {
        val body = W.col(c)
        val people0 = com.rudi.game.story.Unlocks.contacts(e.w).filter { com.rudi.game.story.Kiriman.canSendTo(it) }
        if (people0.isEmpty()) { h.toast("Belum ada kontak untuk dikirimi uang"); return }
        var to = people0.first().id
        body.addView(W.header(c, "Kirim ke"))
        val people = W.row(c)
        val chips = ArrayList<android.widget.TextView>()
        fun paint() = chips.forEachIndexed { i, chip ->
            val on = people0[i].id == to
            chip.background = roundRect(if (on) W.darkenFor(Apps.PAY.color) else t.surface, c.dpf(18))
            chip.setTextColor(if (on) 0xFFFFFFFF.toInt() else t.text)
            // TalkBack hears who is chosen, not only a colour.
            chip.isSelected = on
            chip.contentDescription = "Kirim ke ${people0[i].name}" + if (on) ", terpilih" else ""
        }
        val scrollRow = android.widget.HorizontalScrollView(c).apply { isHorizontalScrollBarEnabled = false; addView(people) }
        for (ct in people0) {
            val chip = c.ptext(ct.name, 14f, t.text, bold = true, gravity = Gravity.CENTER).apply {
                setPadding(c.dp(16), c.dp(9), c.dp(16), c.dp(9))
                setOnClickListener { to = ct.id; paint() }
            }
            chips += chip
            people.addView(chip, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginEnd = c.dp(8) })
        }
        paint()
        body.addView(scrollRow)
        body.addView(W.header(c, "Jumlah"))
        val amount = EditText(c).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = "Contoh: 15000"
            setTextColor(t.text); setHintTextColor(t.textDim); textSize = 22f * Themes.cur.textScale
            background = roundRect(t.surface, c.dpf(14)); setPadding(c.dp(16), c.dp(12), c.dp(16), c.dp(12))
        }
        amount.filters = arrayOf(android.text.InputFilter.LengthFilter(9))
        body.addView(amount, W.lp())
        // The amount read back with thousands dots as it is typed, so 150000 and 1500000 are told apart.
        val readBack = c.ptext("", 14f, t.textDim)
        amount.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, n: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, n: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val v = s?.toString()?.toLongOrNull()
                readBack.text = if (v == null || v <= 0) "" else "= " + SaveStore.money(v)
            }
        })
        body.addView(readBack, W.lp().apply { topMargin = c.dp(4) })
        val quick = W.row(c).apply { setPadding(0, c.dp(8), 0, 0) }
        for (v in listOf(15_000L, 25_000L, 50_000L)) {
            quick.addView(W.pill(c, SaveStore.money(v), Apps.PAY.color).apply { setOnClickListener { amount.setText(v.toString()) } },
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginEnd = c.dp(8) })
        }
        body.addView(quick)
        body.addView(W.header(c, "Catatan"))
        val note = EditText(c).apply {
            hint = "Opsional"; setTextColor(t.text); setHintTextColor(t.textDim)
            background = roundRect(t.surface, c.dpf(14)); setPadding(c.dp(16), c.dp(12), c.dp(16), c.dp(12))
        }
        body.addView(note, W.lp())
        body.addView(c.ptext("Saldo: " + SaveStore.money(e.w.money), 13f, t.textDim), W.lp().apply { topMargin = c.dp(10) })
        val send = W.button(c, "Kirim", color = Apps.PAY.color) {}
        send.setOnClickListener {
            val v = amount.text.toString().toLongOrNull() ?: 0L
            when {
                v <= 0 -> { amount.shake(); h.toast("Masukkan jumlah uang") }
                v > e.w.money -> { amount.shake(); h.sfx(Sfx.ERROR); h.toast("Saldo tidak cukup") }
                else -> {
                    val name = Content.contact(to)?.name ?: to
                    h.overlay.confirm("Kirim ${SaveStore.money(v)} ke $name?", "Kirim") {
                        if (e.send(to, v, note.text.toString())) {
                            h.sfx(Sfx.COIN); h.changed(); h.nav.back(); h.nav.back(); h.openApp("pay")
                            h.toast("Terkirim ke $name")
                        }
                    }
                }
            }
        }
        body.addView(send, W.lp().apply { topMargin = c.dp(18) })
        h.nav.openPage(h.nav.page("Kirim uang", Apps.PAY.color, W.scroll(c, body)))
    }
}
