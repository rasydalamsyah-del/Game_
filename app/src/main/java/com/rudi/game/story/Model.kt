package com.rudi.game.story

/** When something is available. All parts must hold. */
data class Cond(
    val dayFrom: Int = 1,
    val dayTo: Int = Int.MAX_VALUE,   // life goes on after Bab 1, so no last day by default
    val slots: Set<Slot> = emptySet(),
    val all: Set<String> = emptySet(),
    val none: Set<String> = emptySet(),
    val at: String? = null,
    val minVar: Pair<String, Int>? = null,
    /** Minutes of the day this waits for (0 = any time). A chat with [from] 8 * 60 + 20 arrives at 08.20 or later. */
    val from: Int = 0,
    /** Minutes of the day after which this no longer happens (exclusive). */
    val until: Int = 24 * 60,
    /**
     * A chat that continues another: it waits until the beat with this id has arrived and, if
     * that beat asks something, until you answered it. So one conversation can run over several
     * beats, each with its own question, in order.
     */
    val after: String? = null,
) {
    fun ok(w: World): Boolean =
        w.day in dayFrom..dayTo &&
            (slots.isEmpty() || w.slot in slots) &&
            all.all { w.has(it) } &&
            none.none { w.has(it) } &&
            (at == null || w.location == at) &&
            (minVar == null || w.v(minVar.first) >= minVar.second) &&
            w.minutes >= from && w.minutes < until &&
            (after == null || after in w.choices || (after in w.delivered && Content.beatById(after)?.replies.isNullOrEmpty()))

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
    /** Opens something that was locked: "app:<id>", "contact:<id>", "place:<id>", "job:<id>", "shop:<id>". */
    data class Unlock(val key: String) : Effect()
    /** Changes a need bar (see Needs): name in Needs.ALL, by [add] points. */
    data class Need(val name: String, val add: Int) : Effect()
    /** Gives (or takes, if negative) [count] of an item into the bag. */
    data class Item(val id: String, val count: Int = 1) : Effect()
    /** The night passes where you are (a stay in the village, a night away): you wake there next day at [wakeAt] minutes. */
    data class Overnight(val wakeAt: Int) : Effect()
}

fun unlock(key: String) = Effect.Unlock(key)

fun flag(n: String) = Effect.Flag(n)
fun love(n: Int) = Effect.Var("aira", n)
fun friend(who: String, n: Int) = Effect.Var(who, n)

/**
 * Someone in the phone. [gender] is "L" (laki-laki) or "P" (perempuan), [age] in years.
 * Who can be romanced is decided from these (adults only, never family), see story/Romance.
 */
data class Contact(val id: String, val name: String, val color: Int, val status: String, val phone: String,
                   val gender: String = "P", val age: Int = 25, val family: Boolean = false,
                   /** A group chat: the people in it besides you (contact ids, see Content.people). */
                   val members: List<String> = emptyList()) {
    val isGroup: Boolean get() = members.isNotEmpty()
}

/** [photo] is a memory picture (gallery index); [snap] is one of the player's own photos (its id). */
/** [day] is the day the message arrived (0 when not known, e.g. a message still in the script). */
/** [gift] is the name of a parcel you sent, shown as a parcel bubble instead of plain text. */
/** [from] is who wrote it in a group chat (a contact id); empty in a one-to-one chat. */
data class Msg(val fromMe: Boolean, val text: String, val time: String = "", val photo: Int = -1, val snap: Int = -1, val day: Int = 0, val gift: String = "", val from: String = "")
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
/** [needs]: an item from Tas the option uses; it is only offered while you have one. */
data class Option(val text: String, val effects: List<Effect> = emptyList(), val then: List<Line> = emptyList(), val needs: String? = null)

data class Scene(val id: String, val title: String, val cond: Cond, val lines: List<Line>, val effects: List<Effect> = emptyList())

data class Call(val id: String, val contact: String, val incoming: Boolean, val cond: Cond, val lines: List<Line>, val effects: List<Effect> = emptyList())

/** A reply a mail offers. [dayTo]: its last day (a deadline in the mail); after it the button is gone. */
data class MailAction(val label: String, val reply: String, val effects: List<Effect>, val dayTo: Int = Int.MAX_VALUE)
data class Mail(
    val id: String, val from: String, val address: String, val subject: String, val body: String,
    val cond: Cond, val actions: List<MailAction> = emptyList(),
    /** An app the mail points to ("Buka di Kuliah"), opened by a button under it. */
    val open: String? = null,
    /** A body worked out from the save (grades, a payslip), in place of [body]. */
    val live: ((World) -> String)? = null,
    /** Arrives only when this holds as well as [cond]; once arrived it stays. */
    val show: ((World) -> Boolean)? = null,
)

/**
 * A town news item. Its picture is a painting of [place] at [at] (with rain, or the festival lanterns),
 * nobody in it, or else memory picture [picture] when no place is given. It is published on [day].
 */
data class News(val id: String, val category: String, val title: String, val body: String, val cond: Cond, val picture: Int = 0,
                val place: String? = null, val at: Slot = Slot.SIANG, val rainy: Boolean = false, val festival: Boolean = false) {
    val day: Int get() = cond.dayFrom
}

enum class JobGame { SORT, MATCH }
data class Job(
    val id: String, val title: String, val place: String, val desc: String,
    val pay: Long, val minutes: Int, val game: JobGame, val level: Int, val cond: Cond,
    val effects: List<Effect> = emptyList(),
    /** The place on the map where the work is done. */
    val at: String = "kantor",
    /** Shift days, as Campus.dayName indexes (0 Sabtu .. 6 Jumat); empty: any day. */
    val shifts: Set<Int> = emptySet(),
) {
    fun onShift(day: Int): Boolean = shifts.isEmpty() || (day - 1).mod(7) in shifts
    /** "Senin, Rabu, Jumat". */
    val shiftText: String get() = listOf(2, 3, 4, 5, 6, 0, 1).filter { it in shifts }.joinToString(", ") { Campus.DAY_NAMES[it] }
}

/**
 * A place on the town map. [travel] is minutes from home. [hours], when set, are
 * opening hours in minutes of the day (e.g. 8 * 60 until 21 * 60) and are checked
 * on top of [open]. [kind] groups places (home, work, shop, fun, worship, health,
 * nature, sport, school, transport). [locked] places stay dark on the map until
 * "place:<id>" is unlocked.
 */
data class Place(
    val id: String, val name: String, val desc: String,
    val x: Float, val y: Float, val travel: Int, val open: Set<Slot>,
    val closedWhen: Set<String> = emptySet(), val closedText: String = "",
    val hours: IntRange? = null, val kind: String = "", val locked: Boolean = false,
)

/**
 * Something you can buy. [needs] are need-bar changes when used (eaten, drunk,
 * played); [gift] items can be given to a contact.
 */
data class Item(
    val id: String, val name: String, val price: Long, val kind: String, val desc: String,
    val needs: Map<String, Int> = emptyMap(), val gift: Boolean = false,
)

/**
 * A shop. [place] null means online only (the Belanja app): orders arrive after
 * [delivery] minutes and earn [pointsPer10k] points per Rp 10.000. A shop in a
 * place sells only while the place is open, with no wait.
 */
data class Shop(
    val id: String, val name: String, val place: String?, val items: List<String>,
    val delivery: Int = 0, val pointsPer10k: Int = 0, val locked: Boolean = false,
)

data class Weather(val day: Int, val kind: String, val temp: Int, val text: String)

data class Track(val id: String, val title: String, val mood: String, val seed: Int, val bpm: Int, val unlock: String? = null)

/** A thread on Forum Warga: shown from [day] on, with a few replies (who, what). */
data class ForumPost(val day: Int, val author: String, val text: String, val replies: List<Pair<String, String>>)

data class WebPage(val url: String, val title: String, val body: String, val cond: Cond = Cond.ALWAYS)

/**
 * A calendar entry. [open] is what tapping it opens: "map:<place>" or an app id.
 * [waitable] events can be waited for with "Tunggu sampai acara".
 */
data class CalEvent(val day: Int, val time: String, val title: String, val cond: Cond = Cond.ALWAYS, val open: String = "", val waitable: Boolean = true,
                    /** A whole day (a national holiday): no hour, nothing to wait for, no alarm. */
                    val allDay: Boolean = false) {
    /** What stands where the hour goes: "19.00", or "Libur" for a whole day. */
    val shown: String get() = if (allDay) "Libur" else time
    val minutes: Int get() = time.split(".").let { it[0].toInt() * 60 + it[1].toInt() }
    val place: String? get() = if (open.startsWith("map:")) open.removePrefix("map:") else null
    /**
     * Until when it can still be joined: the end of its part of the day, when its scene stops playing
     * (19.00 Pamitan until midnight, 13.00 at the school until 16.00). One rule for Kalender, Peta,
     * Pengingat and the recap card.
     */
    val until: Int get() = Slot.values().getOrNull(Slot.of(minutes).ordinal + 1)?.start ?: (24 * 60)
    /** The time to wait until for it: ten minutes early, unless its scene only starts on the hour (19.00). */
    val arrive: Int get() = if (Slot.of(minutes - 10) == Slot.of(minutes)) minutes - 10 else minutes
}

/** [hint] is a soft clue shown while the ending is still undiscovered. */
data class Ending(val id: String, val title: String, val text: String, val cg: Int, val hint: String = "")

/** A character's face in a scene. AUTO reads it from the words of the line. */
enum class Mood {
    AUTO, BIASA, SENYUM, SEDIH, KAGET;

    companion object {
        private val sad = listOf("maaf", "berkaca", "menangis", "sedih", "kangen", "takut", "jaga dirimu", "terima kasih untuk semuanya", "nggak apa-apa", "berangkat ya")
        private val surprised = listOf("serius", "hah", "?!", "!?", "eh,", "beneran?", "ditolak")
        private val happy = listOf("hehe", "haha", "hihi", "wkwk", "akhirnya", "makasih", "mantap", "janji", "tersenyum", "tertawa", "ayo", "nah gitu", "oke!", "pas banget", "siap", "kamu datang", "bagus", "senang")

        /**
         * A keyword matches as whole words only, so "siap" is not found in "siapa" and "hah" not in
         * "hahaha" (common endings like "-nya" or "-in" still count); a laugh is read by its own repeated letters ("haha", "hahaha", "wkwkwk").
         */
        private fun pattern(k: String): Regex {
            val start = if (k.first().isLetter()) "(?<!\\p{L})" else ""
            val laugh = k in setOf("hehe", "haha", "hihi", "wkwk")
            // A word may carry a common ending ("maafin", "kangennya", "seriusan") but not run into another word.
            val end = if (laugh) "\\p{L}*" else if (k.last().isLetter()) "(?:nya|lah|kah|in|kan|an|ku|mu)?(?!\\p{L})" else ""
            return Regex(start + Regex.escape(k) + end)
        }
        private val sadRx = sad.map(::pattern)
        private val surprisedRx = surprised.map(::pattern)
        private val happyRx = happy.map(::pattern)

        /** The face for a line: its own mood, or one read from its words. */
        fun of(line: Line.Say): Mood = if (line.mood != AUTO) line.mood else read(line.text)

        /** The face that words like these call for (a chat message, a line without its own mood). */
        fun read(text: String): Mood {
            val t = text.lowercase()
            return when {
                sadRx.any { it.containsMatchIn(t) } -> SEDIH
                surprisedRx.any { it.containsMatchIn(t) } -> KAGET
                happyRx.any { it.containsMatchIn(t) } -> SENYUM
                else -> BIASA
            }
        }
    }
}
