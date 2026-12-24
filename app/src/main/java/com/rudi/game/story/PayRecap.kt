package com.rudi.game.story

/**
 * The "Bulan lalu" card in Pay: what came in and went out last calendar month, where the money went
 * (the three biggest kinds) and how the spending compares with the month before. Older months live
 * only as World.prune's two summary lines, so their totals still count; the kinds come from the
 * payments that are still listed one by one.
 */
object PayRecap {
    class Recap(val month: String, val income: Long, val spending: Long, val top: List<Pair<String, Long>>, val spendingBefore: Long?)

    /** The kind of spending a payment is, from its label and the shop item it names. */
    fun kindOf(label: String): String {
        val l = label.lowercase()
        val item = Catalog.items.firstOrNull { l.contains(it.name.lowercase()) }
        return when {
            l.startsWith("sewa") || l.startsWith("tunggakan sewa") -> "Sewa kos"
            l.startsWith("kirim ke") -> "Kiriman uang"
            l.startsWith("patungan") || l.startsWith("iuran") -> "Patungan"
            item?.kind == "hadiah" -> "Hadiah"
            item?.kind == "hiburan" || l.contains("bioskop") || l.startsWith("pasar malam") -> "Hiburan"
            item?.kind == "makanan" || item?.kind == "minuman" || l.contains("mi instan") || l.contains("sarapan") -> "Makan dan minum"
            item?.kind == "kebutuhan" -> "Kebutuhan"
            else -> "Lainnya"
        }
    }

    private fun key(day: Int) = Tanggal.of(day).let { it.third * 12 + it.second - 1 }

    /** Last month's recap, or null when nothing moved in it (the first weeks of the story). */
    fun lastMonth(w: World): Recap? {
        val now = key(w.day)
        val byMonth = w.txns.groupBy { key(it.day) }
        val last = byMonth[now - 1] ?: return null
        val income = last.filter { it.amount > 0 }.sumOf { it.amount }
        val spending = last.filter { it.amount < 0 }.sumOf { -it.amount }
        if (income == 0L && spending == 0L) return null
        val top = last.filter { it.amount < 0 && !it.label.startsWith(World.SUMMARY) }.groupBy { kindOf(it.label) }
            .map { (k, l) -> k to l.sumOf { -it.amount } }.sortedByDescending { it.second }.take(3)
        val before = byMonth[now - 2]?.filter { it.amount < 0 }?.sumOf { -it.amount }
        return Recap(Tanggal.MONTHS[(now - 1).mod(12)], income, spending, top, before)
    }
}
