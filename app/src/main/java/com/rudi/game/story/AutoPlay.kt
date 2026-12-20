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
            setOf("Diam dan menggenggam tangannya", "Ayo kita nikmati dua minggu terakhir ini.", "Mencoba sampai dapat (Rp 20.000)", "Aku akan coba melamar.", "Aku akan menyusulmu ke Kota Pelabuhan."),
            mapOf(1 to listOf("go:bukit@SORE"), 2 to listOf("buy:pembatas:35000", "go:pasar@MALAM"), Days.RAIN to listOf("go:kafe@SIANG", "mail:m_lowongan"), Days.TICKET to listOf("go:stasiun@SORE"))),
        Style("tekad", "susul", 0,
            setOf("Diam dan menggenggam tangannya", "Aku akan cari cara supaya kita tetap dekat.", "Aku akan menyusulmu ke Kota Pelabuhan."),
            mapOf(1 to listOf("go:bukit@SORE"), 2 to listOf("mail:m_lowongan_awal", "buy:pembatas:35000"), Days.RAIN to listOf("go:rumah@SIANG"), Days.TICKET to listOf("go:stasiun@SORE"))),
        Style("rekomendasi", "susul", 0,
            setOf("Diam dan menggenggam tangannya", "Aku bantu kamu. Futsalnya aku izin.", "Aku akan menyusulmu ke Kota Pelabuhan."),
            mapOf(1 to listOf("go:bukit@SORE"), 2 to listOf("work:laporan", "work:presentasi", "buy:pembatas:35000"), Days.RAIN to listOf("go:rumah@SIANG"), Days.TICKET to listOf("mail:m_rekomendasi"))),
        Style("bima", "susul", 0,
            setOf("Diam dan menggenggam tangannya", "Ayo kita nikmati dua minggu terakhir ini.", "Maaf, aku sudah janji sama Bima.", "Lompat menyelamatkan bola",
                "Aira mau pindah kota.", "Maaf, aku harus kerja.", "Serius? Makasih, Bim.", "Hutan. Sejuk dan sepi.", "Aku akan menyusulmu ke Kota Pelabuhan."),
            mapOf(1 to listOf("go:bukit@SORE"), 2 to listOf("go:taman@SORE", "go:pasar@MALAM", "buy:pembatas:35000"), Days.RAIN to listOf("go:rumah@SIANG"), Days.TICKET to listOf("go:taman@SORE"))),
        Style("janji", "janji", 0,
            setOf("Diam dan menggenggam tangannya", "Ayo kita nikmati dua minggu terakhir ini.", "Membelikan dua gulali (Rp 10.000)", "Purnama berikutnya, kita lihat bulan lagi."),
            mapOf(1 to listOf("go:bukit@SORE"), 2 to listOf("go:pasar@MALAM"),
                // The whole town with Aira and the others: the new places of both weeks.
                Days.GYM to listOf("go:gym@SORE", "go:rumah@MALAM"), Days.SCHOOL to listOf("go:sekolah@SIANG", "go:rumah@SORE"),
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

    fun style(id: String): Style = styles.firstOrNull { it.id == id } ?: styles.first()

    private fun choose(texts: List<String>, st: Style): Int =
        texts.indexOfFirst { it.trim('"') in st.prefer }.takeIf { it >= 0 } ?: st.fallback.coerceAtMost(texts.lastIndex)

    private fun playScene(e: Engine, s: Scene, st: Style) {
        fun run(lines: List<Line>) {
            for (l in lines) when (l) {
                is Line.Choose -> { val o = l.options[choose(l.options.map { it.text }, st)]; e.w.picked += o.text; e.apply(o.effects); run(o.then) }
                is Line.Do -> e.apply(l.effects)
                is Line.Say -> Unit
            }
        }
        run(s.lines)
        e.finishScene(s)
    }

    private fun replyAll(e: Engine, st: Style) {
        var again = true
        while (again) {
            again = false
            for (c in Content.contacts) {
                val b = e.pendingReply(c.id) ?: continue
                e.reply(b, choose(b.replies.map { it.text }, st)); again = true
            }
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

        private fun until(e: Engine, slot: Slot) { var g = 0; while (e.w.slot.ordinal < slot.ordinal && g++ < 24) e.advance(60) }

    private fun step(e: Engine, st: Style, s: String) {
        val parts = s.split(":")
        when (parts[0]) {
            "go" -> {
                val (place, slot) = parts[1].split("@")
                until(e, Slot.valueOf(slot))
                if (place == e.w.location) e.sceneHere()?.let { playScene(e, it, st) }
                else e.travel(place)?.let { playScene(e, it, st) }
            }
            "work" -> {
                val j = e.jobsToday().firstOrNull { it.id == parts[1] } ?: return
                var g = 0
                while (!e.canWork(j) && g++ < 12) e.advance(60)
                if (e.canWork(j)) e.finishJob(j, 100)
            }
            "mail" -> e.inbox().firstOrNull { it.id == parts[1] }?.let { m -> m.actions.firstOrNull()?.let { e.mailAction(m, it) } }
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
            drink(e)
        }
        if (st.id == "terlambat") e.sleep()
        else { replyAll(e, st); until(e, Slot.MALAM); e.travel("bukit")?.let { playScene(e, it, st) } }
        return e.w.ending
    }
}
