package com.rudi.game.story

/**
 * Food that goes off (from "tanggal kedaluwarsa" in Rudi's own game, Threads of Destiny). Cooked food
 * and fresh drinks keep only a few days in your room. The morning after that they are stale: eating
 * them upsets your stomach, and nobody wants them as a gift. Buying the same thing again throws the
 * stale ones out. Packaged food (mi instan, keripik, cokelat, air mineral) keeps.
 */
object Basi {
    /** Days an item keeps after it was bought: stale from the morning after the last good day. */
    val keeps: Map<String, Int> = mapOf(
        "nasi_goreng" to 1, "sate" to 1, "pizza" to 1, "jus" to 1, "teh" to 1,
        "kue" to 2, "roti" to 3, "susu" to 3, "bahan_masak" to 4,
    )

    private fun fresh(id: String) = "segar_$id"
    private fun staleFlag(id: String) = "basi_$id"

    fun perishable(id: String): Boolean = id in keeps
    fun stale(w: World, id: String): Boolean = w.has(staleFlag(id))
    /** The last day [id] is still good, or null when there is none or it never goes off. */
    fun goodUntil(w: World, id: String): Int? = w.vars[fresh(id)]?.let { Tanggal.lastWithin(it, keeps[id] ?: return null) }

    /** After the bag changed by [count] of [id] (called from Engine.apply). */
    fun changed(e: Engine, id: String, count: Int) {
        if (!perishable(id)) return
        val w = e.w
        val have = w.bag[id] ?: 0
        if (have <= 0) { w.vars.remove(fresh(id)); w.vars.remove(newer(id)); w.vars.remove(newerCount(id)); w.flags -= staleFlag(id); return }
        if (count <= 0) return
        if (stale(w, id)) {
            // New ones came in: the stale ones go in the bin.
            val old = have - count
            w.bag[id] = count
            w.flags -= staleFlag(id)
            w.vars[fresh(id)] = w.day
            if (old > 0) e.notify("bag", "Makanan basi dibuang", "$old ${Catalog.item(id)?.name?.lowercase() ?: id} yang basi kamu buang.", "bag")
        } else if (fresh(id) !in w.vars) w.vars[fresh(id)] = w.day
        else if (w.vars[fresh(id)] != w.day) {
            // A newer batch: remembered apart, so it doesn't go off with the old ones.
            if (newer(id) !in w.vars) w.vars[newer(id)] = w.day
            w.vars[newerCount(id)] = w.v(newerCount(id)) + count
        }
    }

    private fun newer(id: String) = "segar_baru_$id"
    private fun newerCount(id: String) = "segar_baru_n_$id"

    /** Every morning: what went off overnight. */
    fun morning(e: Engine) {
        val w = e.w
        for ((id, days) in keeps) {
            if ((w.bag[id] ?: 0) <= 0 || stale(w, id)) continue
            val since = w.vars[fresh(id)] ?: continue
            // Days by the calendar: milk keeps three dates, also in a break where a day covers several.
            if (Tanggal.pastDates(w.day, since, days)) {
                val fresher = w.vars[newer(id)]
                val n = w.v(newerCount(id)).coerceAtMost(w.bag[id] ?: 0)
                if (fresher != null && n > 0 && !Tanggal.pastDates(w.day, fresher, days)) {
                    // Only the old ones went off: they go in the bin, the newer ones stay.
                    val old = (w.bag[id] ?: 0) - n
                    w.bag[id] = n
                    w.vars[fresh(id)] = fresher; w.vars.remove(newer(id)); w.vars.remove(newerCount(id))
                    if (old > 0) e.notify("bag", "Makanan basi dibuang", "$old ${Catalog.item(id)?.name?.lowercase() ?: id} yang lama basi dan kamu buang. Yang baru masih bagus.", "bag")
                    continue
                }
                w.flags += staleFlag(id)
                e.notify("bag", "Makanan basi", "${Catalog.item(id)?.name ?: id} di tasmu sudah basi. Jangan dimakan.", "bag")
            }
        }
    }

    /** Eat a stale [id]: an upset stomach. Returns the line for the toast. */
    fun eatStale(e: Engine, id: String): String {
        Needs.hurt(e.w, "basi", 15)
        e.apply(listOf(Effect.Need(Needs.WARAS, -6), Effect.Need(Needs.MAKAN, 5), Effect.Item(id, -1)))
        e.advance(15)
        return "Rasanya asam. Tidak lama kemudian perutmu mulas."
    }
}
