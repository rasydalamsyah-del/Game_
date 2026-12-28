package com.rudi.game.story

/**
 * Plays the whole story, day 1 to the last day, in one fixed style, using the same engine
 * calls the apps use. Unit tests run every style to prove each branch and each
 * ending can be reached, and the debug build can run one on a device to
 * photograph where it ends.
 */
object AutoPlay {

    /**
     * A way of playing. [prefer] lists reply and option texts to pick whenever
     * they are offered; otherwise the option at [fallback] is taken.
     * [days] lists what the player does each day, in order:
     * "go:<place>@<SLOT>", "work:<job>", "mail:<mail id>", "buy:<item>:<price>".
     */
    class Style(val id: String, val ending: String, val fallback: Int, val prefer: Set<String>, val days: Map<Int, List<String>>)

    val styles = listOf(
        Style("susul", "susul", 0,
            setOf("Diam dan menggenggam tangannya", "Ayo kita nikmati dua minggu terakhir ini.", "Mencoba sampai dapat (Rp 20.000)", "Aku akan coba mendaftar.", "Aku akan menyusulmu ke Kota Pelabuhan."),
            mapOf(1 to listOf("go:bukit@SORE"), 2 to listOf("buy:pembatas:35000", "go:pasar@MALAM"), Days.RAIN to listOf("go:kafe@SIANG", "mail:m_lowongan"), Days.TICKET to listOf("go:stasiun@SORE"))),
        Style("tekad", "susul", 0,
            setOf("Diam dan menggenggam tangannya", "Aku akan cari cara supaya kita tetap dekat.", "Aku akan menyusulmu ke Kota Pelabuhan."),
            mapOf(1 to listOf("go:bukit@SORE"), 2 to listOf("buy:pembatas:35000"), 3 to listOf("mail:m_lowongan_awal"), Days.RAIN to listOf("go:rumah@SIANG"), Days.TICKET to listOf("go:stasiun@SORE"))),
        Style("rekomendasi", "susul", 0,
            setOf("Diam dan menggenggam tangannya", "Aku bantu kamu. Latihannya aku izin.", "Aku akan menyusulmu ke Kota Pelabuhan."),
            mapOf(1 to listOf("go:bukit@SORE"), 2 to listOf("buy:pembatas:35000"), 3 to listOf("work:laporan"), Days.FORK to listOf("work:presentasi"), Days.RAIN to listOf("go:rumah@SIANG"), Days.TICKET to listOf("mail:m_rekomendasi"))),
        Style("bima", "susul", 0,
            setOf("Diam dan menggenggam tangannya", "Ayo kita nikmati dua minggu terakhir ini.", "Maaf, aku sudah janji sama Bima.", "Lompat menyelamatkan bola",
                "Aira mau pindah kota.", "Maaf, aku ada kelas dan shift TU.", "Serius? Makasih, Bim.", "Hutan. Sejuk dan sepi.", "Aku akan menyusulmu ke Kota Pelabuhan."),
            mapOf(1 to listOf("go:bukit@SORE"), 2 to listOf("go:taman@SORE", "go:pasar@MALAM", "buy:pembatas:35000"), Days.FORK to listOf("go:taman@SORE"), Days.RAIN to listOf("go:rumah@SIANG"), Days.TICKET to listOf("go:taman@SORE"))),
        Style("janji", "janji", 0,
            setOf("Diam dan menggenggam tangannya", "Ayo kita nikmati dua minggu terakhir ini.", "Membelikan dua gulali (Rp 10.000)", "Purnama berikutnya, kita lihat bulan lagi."),
            mapOf(1 to listOf("go:bukit@SORE"), 2 to listOf("go:pasar@MALAM"),
                // The whole town with Aira and the others: the new places of both weeks.
                Days.GYM to listOf("work:rekap", "go:gym@MALAM", "go:rumah@MALAM"), Days.SCHOOL to listOf("go:sekolah@SIANG", "go:rumah@SORE"),
                Days.CINEMA to listOf("go:bioskop@MALAM", "go:rumah@MALAM"), Days.BEACH to listOf("go:pantai@SORE", "go:rumah@MALAM"),
                Days.RAIN to listOf("go:rumah@SIANG"), Days.AFTER_RAIN to listOf("go:rumah@MALAM"), Days.TRIAL to listOf("go:lapangan@SORE", "go:rumah@MALAM"),
                Days.FAREWELL to listOf("go:kafe@MALAM", "go:rumah@MALAM"),
                // The lantern with Dita, and the last breakfast with Aira.
                Days.TICKET to listOf("go:taman@SIANG", "go:rumah@SORE"), Days.EVE to listOf("go:warung@PAGI", "go:rumah@SIANG"))),
        Style("pisah", "pisah", 1,
            setOf("Kenapa baru bilang sekarang?", "Terima kasih untuk dua minggu ini."),
            mapOf(1 to listOf("go:bukit@SORE"))),
        Style("tahan", "pisah", 1,
            setOf("Kenapa baru bilang sekarang?", "Jangan pergi."),
            mapOf(1 to listOf("go:bukit@SORE"))),
        Style("terlambat", "terlambat", 1, emptySet(), emptyMap()),
    )

    /** A plain way of playing for tests: always the option at [pick]. */
    fun plain(pick: Int) = Style("plain$pick", "", pick, emptySet(), emptyMap())

    /** Answer every chat and call waiting now with option [pick] (tests). */
    fun answer(e: Engine, pick: Int = 0) = replyAll(e, plain(pick))

    /** Let the clock run to [minutes] of today, answering chats and calls on the way with option [pick] (tests). */
    fun passTo(e: Engine, minutes: Int, pick: Int = 0) {
        val st = plain(pick)
        replyAll(e, st)
        var g = 0
        while (e.w.minutes < minutes && g++ < 96) { e.advance(minOf(30, minutes - e.w.minutes)); replyAll(e, st) }
    }

    /** Sleep into the next day and live it to bedtime, answering everything with [pick] (tests). */
    fun nextDay(e: Engine, pick: Int = 0) { e.sleep(); passTo(e, 22 * 60 + 30, pick) }

    fun style(id: String): Style = styles.firstOrNull { it.id == id } ?: styles.first()

    /** The option at [k], or the first one the wallet allows when that one costs too much (as on screen). */
    private fun affordable(e: Engine, all: List<Option>, k0: Int): Option {
        val os = all.filter { it.needs == null || (e.w.bag[it.needs] ?: 0) > 0 }
        val k = os.indexOf(all[k0]).takeIf { it >= 0 } ?: 0
        return os[k].takeIf { Engine.costOf(it.effects) <= maxOf(0L, e.w.money) } ?: os.firstOrNull { Engine.costOf(it.effects) <= maxOf(0L, e.w.money) } ?: os[k]
    }

    private fun choose(texts: List<String>, st: Style): Int =
        texts.indexOfFirst { it.trim('"') in st.prefer }.takeIf { it >= 0 } ?: st.fallback.coerceAtMost(texts.lastIndex)

    private fun playScene(e: Engine, s: Scene, st: Style) {
        fun run(lines: List<Line>) {
            for (l in lines) when (l) {
                is Line.Choose -> { val o = affordable(e, l.options, choose(l.options.map { it.text }, st)); e.w.picked += o.text; e.apply(o.effects); run(o.then) }
                is Line.Do -> e.apply(l.effects)
                is Line.Say -> Unit
            }
        }
        run(s.lines)
        e.finishScene(s)
    }

    private fun replyAll(e: Engine, st: Style) {
        calls(e, st)
        var again = true
        while (again) {
            again = false
            for (c in Content.threads) {
                val b = e.pendingReply(c.id) ?: continue
                // A reply that costs more than you have can't be picked: take the first one you can afford.
                val i = choose(b.replies.map { it.text }, st).let { k -> if (e.canAfford(b.replies[k])) k else b.replies.indexOfFirst { e.canAfford(it) } }
                if (i < 0) continue
                e.reply(b, i); again = true
            }
            if (again) calls(e, st)
        }
    }

    /** Breakfast and a glass of water at home, as a player would, so two weeks don't wear the bars down. */
    private fun eat(e: Engine) {
        for (a in Needs.HOME_ACTIONS) if (Needs.canDo(e.w, a)) e.apply(a.effects)
    }

    /** A free glass of water before bed when the day ends at home. */
    private fun drink(e: Engine) {
        Needs.HOME_ACTIONS.firstOrNull { it.price == 0L && Needs.canDo(e.w, it) }?.let { e.apply(it.effects) }
    }

    /** Let time pass until [slot], answering chats and calls on the way, as a player would. */
    private fun until(e: Engine, st: Style, slot: Slot) { var g = 0; while (e.w.slot.ordinal < slot.ordinal && g++ < 48) { e.advance(30); replyAll(e, st) } }

    /** The rest of the evening at home until bedtime, so late chats and calls arrive and are answered. */
    private fun evening(e: Engine, st: Style) {
        if (e.w.location != "rumah") e.travel("rumah")?.let { playScene(e, it, st) }
        // Supper at home, as long as the money for the week's plans stays.
        for (a in Needs.HOME_ACTIONS) if (Needs.canDo(e.w, a) && (a.price == 0L || e.w.money - a.price >= 20_000)) e.apply(a.effects)
        var g = 0
        while (e.w.minutes < 22 * 60 + 30 && g++ < 60) { e.advance(30); replyAll(e, st) }
    }

    private fun runLines(e: Engine, lines: List<Line>, st: Style) {
        for (l in lines) when (l) {
            is Line.Choose -> { val o = affordable(e, l.options, choose(l.options.map { it.text }, st)); e.w.picked += o.text; e.apply(o.effects); runLines(e, o.then, st) }
            is Line.Do -> e.apply(l.effects)
            is Line.Say -> Unit
        }
    }

    /** Pick up every call that rings, and make every call the story asks for. */
    private fun calls(e: Engine, st: Style) {
        var g = 0
        while (g++ < 6) {
            val inc = e.incomingCall()
            if (inc != null) { e.answerCall(inc, true); runLines(e, inc.lines, st); continue }
            val out = e.callsWaiting().firstOrNull() ?: return
            runLines(e, e.outgoingCall(out), st)
        }
    }

    private fun step(e: Engine, st: Style, s: String) {
        val parts = s.split(":")
        when (parts[0]) {
            "go" -> {
                val (place, slot) = parts[1].split("@")
                until(e, st, Slot.valueOf(slot))
                if (place == e.w.location) e.sceneHere()?.let { playScene(e, it, st) }
                else e.travel(place)?.let { playScene(e, it, st) }
            }
            "work" -> {
                // A job can be offered later in the day (a chat asks for it first): wait for it.
                var g = 0
                while (e.jobsToday().none { it.id == parts[1] } && g++ < 24) { e.advance(30); replyAll(e, st) }
                val j = e.jobsToday().firstOrNull { it.id == parts[1] } ?: return
                g = 0
                while (!e.canWork(j) && g++ < 24) { e.advance(30); replyAll(e, st) }
                if (e.canWork(j)) e.finishJob(j, 100)
            }
            "mail" -> {
                // A mail can come later in the day: wait for it, as a player checking the inbox would.
                var g = 0
                while (e.inbox().none { it.id == parts[1] } && g++ < 24) { e.advance(30); replyAll(e, st) }
                e.inbox().firstOrNull { it.id == parts[1] }?.let { m -> m.actions.firstOrNull()?.let { e.mailAction(m, it) } }
            }
            "buy" -> e.buy(parts[1], parts[2].toLong(), parts[1])
        }
        replyAll(e, st)
    }

    /**
     * Runs a new week in [e] in the style [id]; returns the ending reached. With
     * [days] below the last day it stops after that many days (no ending yet).
     */
    fun run(e: Engine, id: String, days: Int = World.LAST_DAY): String? {
        val st = style(id)
        for (day in 1..World.LAST_DAY) {
            if (day > days) return e.w.ending
            if (day > 1) e.sleep()
            eat(e)
            replyAll(e, st)
            for (s in st.days[day].orEmpty()) step(e, st, s)
            if (day < World.LAST_DAY) evening(e, st)
            drink(e)
        }
        if (st.id == "terlambat") e.sleep()
        else { replyAll(e, st); until(e, st, Slot.MALAM); e.travel("bukit")?.let { playScene(e, it, st) } }
        return e.w.ending
    }
}
