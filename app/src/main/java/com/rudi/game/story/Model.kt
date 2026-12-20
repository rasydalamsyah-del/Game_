package com.rudi.game.story

/** When something is available. All parts must hold. */
data class Cond(
    val dayFrom: Int = 1,
    val dayTo: Int = 99,
    val slots: Set<Slot> = emptySet(),
    val all: Set<String> = emptySet(),
    val none: Set<String> = emptySet(),
    val at: String? = null,
    val minVar: Pair<String, Int>? = null,
) {
    fun ok(w: World): Boolean =
        w.day in dayFrom..dayTo &&
            (slots.isEmpty() || w.slot in slots) &&
            all.all { w.has(it) } &&
            none.none { w.has(it) } &&
            (at == null || w.location == at) &&
            (minVar == null || w.v(minVar.first) >= minVar.second)

    companion object { val ALWAYS = Cond() }
}

/** Something that happens to the world. */
sealed class Effect {
    data class Flag(val name: String) : Effect()
    data class Var(val name: String, val add: Int) : Effect()
    data class Money(val amount: Long, val label: String) : Effect()
    data class Cg(val index: Int) : Effect()
    data class Track(val id: String) : Effect()
    data class Time(val minutes: Int) : Effect()
    /** A note that appears in Memo, e.g. a plan or something a character told you. */
    data class Note(val title: String, val text: String) : Effect()
}

fun flag(n: String) = Effect.Flag(n)
fun love(n: Int) = Effect.Var("aira", n)
fun friend(who: String, n: Int) = Effect.Var(who, n)

data class Contact(val id: String, val name: String, val color: Int, val status: String, val phone: String)

/** [photo] is a memory picture (gallery index); [snap] is one of the player's own photos (its id). */
data class Msg(val fromMe: Boolean, val text: String, val time: String = "", val photo: Int = -1, val snap: Int = -1)
data class Reply(val text: String, val effects: List<Effect> = emptyList(), val answer: List<Msg> = emptyList())

/** A group of chat messages that arrives when [cond] holds. [replies] are the player's options. */
data class Beat(
    val id: String,
    val thread: String,
    val cond: Cond,
    val msgs: List<Msg>,
    val replies: List<Reply> = emptyList(),
    val effects: List<Effect> = emptyList(),
)

/** Visual novel style lines, used for location scenes and phone calls. */
sealed class Line {
    data class Say(val who: String, val text: String, val mood: Mood = Mood.AUTO) : Line()
    data class Choose(val options: List<Option>) : Line()
    data class Do(val effects: List<Effect>) : Line()
}
data class Option(val text: String, val effects: List<Effect> = emptyList(), val then: List<Line> = emptyList())

data class Scene(val id: String, val title: String, val cond: Cond, val lines: List<Line>, val effects: List<Effect> = emptyList())

data class Call(val id: String, val contact: String, val incoming: Boolean, val cond: Cond, val lines: List<Line>, val effects: List<Effect> = emptyList())

data class MailAction(val label: String, val reply: String, val effects: List<Effect>)
data class Mail(
    val id: String, val from: String, val address: String, val subject: String, val body: String,
    val cond: Cond, val actions: List<MailAction> = emptyList(),
)

data class News(val id: String, val category: String, val title: String, val body: String, val cond: Cond, val picture: Int = 0)

enum class JobGame { SORT, MATCH }
data class Job(
    val id: String, val title: String, val place: String, val desc: String,
    val pay: Long, val minutes: Int, val game: JobGame, val level: Int, val cond: Cond,
    val effects: List<Effect> = emptyList(),
)

data class Place(
    val id: String, val name: String, val desc: String,
    val x: Float, val y: Float, val travel: Int, val open: Set<Slot>,
    val closedWhen: Set<String> = emptySet(), val closedText: String = "",
)

data class Weather(val day: Int, val kind: String, val temp: Int, val text: String)

data class Track(val id: String, val title: String, val mood: String, val seed: Int, val bpm: Int, val unlock: String? = null)

data class WebPage(val url: String, val title: String, val body: String, val cond: Cond = Cond.ALWAYS)

/**
 * A calendar entry. [open] is what tapping it opens: "map:<place>" or an app id.
 * [waitable] events can be waited for with "Tunggu sampai acara".
 */
data class CalEvent(val day: Int, val time: String, val title: String, val cond: Cond = Cond.ALWAYS, val open: String = "", val waitable: Boolean = true) {
    val minutes: Int get() = time.split(".").let { it[0].toInt() * 60 + it[1].toInt() }
    val place: String? get() = if (open.startsWith("map:")) open.removePrefix("map:") else null
}

/** [hint] is a soft clue shown while the ending is still undiscovered. */
data class Ending(val id: String, val title: String, val text: String, val cg: Int, val hint: String = "")

/** A character's face in a scene. AUTO reads it from the words of the line. */
enum class Mood {
    AUTO, BIASA, SENYUM, SEDIH, KAGET;

    companion object {
        private val sad = listOf("maaf", "berkaca", "menangis", "sedih", "kangen", "takut", "jaga dirimu", "terima kasih untuk semuanya", "nggak apa-apa", "berangkat ya")
        private val surprised = listOf("serius", "hah", "?!", "!?", "eh,", "beneran?", "ditolak")
        private val happy = listOf("hehe", "akhirnya", "makasih", "mantap", "janji", "tersenyum", "tertawa", "ayo", "nah gitu", "oke!", "pas banget", "siap", "kamu datang", "bagus", "senang")

        /** The face for a line: its own mood, or one read from its words. */
        fun of(line: Line.Say): Mood {
            if (line.mood != AUTO) return line.mood
            val t = line.text.lowercase()
            return when {
                sad.any { it in t } -> SEDIH
                surprised.any { it in t } -> KAGET
                happy.any { it in t } -> SENYUM
                else -> BIASA
            }
        }
    }
}
