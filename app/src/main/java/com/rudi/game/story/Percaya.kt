package com.rudi.game.story

/**
 * Trust (Kepercayaan), next to closeness (from Rudi's own game, Threads of Destiny). It starts at 50
 * for everyone. Some answers in the story are lies: they feel easier at the time and are noted.
 * A later chat can bring a lie out, and then trust falls hard; telling the truth instead raises it a
 * little. Someone who doesn't trust you turns a confession down, however close you are.
 */
object Percaya {
    const val BASE = 50
    /** Below this, a confession is turned down. */
    const val CONFESS_MIN = 40
    const val LIE_FOUND = -20
    const val HONEST = 5

    private fun key(who: String) = "percaya_$who"
    fun trust(w: World, who: String): Int = (BASE + w.v(key(who))).coerceIn(0, 100)
    /** Whether trust with [who] ever moved (the profile only shows it then). */
    fun touched(w: World, who: String): Boolean = key(who) in w.vars
    fun label(v: Int): String = when { v >= 75 -> "Sangat percaya"; v >= 55 -> "Percaya"; v >= CONFESS_MIN -> "Ragu-ragu"; else -> "Tidak percaya" }

    /** A lie told to [who] about [what] (a short id). Nothing happens now. */
    fun lie(who: String, what: String): List<Effect> = listOf(flag("bohong_$what"), Effect.Var(key(who), 0))
    /** The truth told to [who]: trust +5. */
    fun honest(who: String): Effect = Effect.Var(key(who), HONEST)
    /** A lie about [what] comes out to [who]: trust falls. */
    fun found(who: String, what: String): List<Effect> = listOf(Effect.Var(key(who), LIE_FOUND), flag("terbongkar_$what"))
    fun change(who: String, n: Int): Effect = Effect.Var(key(who), n)
}
