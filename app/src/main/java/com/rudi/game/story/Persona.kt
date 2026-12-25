package com.rudi.game.story

/**
 * The player character chosen on Mulai Baru, and how the story speaks to them.
 *
 * Story content is written once, for the default player (a man named Raka whose
 * childhood friend is Aira). [text] makes a line fit the current player at the
 * moment it is shown: logic, saves and ids never change ("aira" stays "aira",
 * Say.who stays "Aira"), only what is on screen.
 *
 * - `{nama}` becomes the player's name, for both genders.
 * - For a perempuan player the lead mirrors her: the childhood friend who moves
 *   away is Arya, a man. The whole word "Aira" (also with an Indonesian suffix
 *   such as "Airanya") becomes "Arya", and Bima's "bro" becomes her name.
 * - A few tokens let writers use words that depend on the player's gender:
 *   `{lead}` the lead's name, `{ganteng}` ganteng / cantik, `{cowok}` cowok / cewek, `{mas}` Mas / Mbak,
 *   `{tgl:N}` the date of day N with its weekday, `{tg:N}` the date alone.
 */
object Persona {
    const val MALE = "L"
    const val FEMALE = "P"
    const val MAX_NAME = 14
    const val LEAD_FEMALE = "Aira"
    const val LEAD_MALE = "Arya"

    var name = defaultName(MALE)
        private set
    var gender = MALE
        private set

    val female: Boolean get() = gender == FEMALE

    fun defaultName(gender: String) = if (gender == FEMALE) "Rani" else "Raka"

    /** A name as the player typed it, made safe: letters and spaces only, single spaces, at most [MAX_NAME]; empty gives the default. */
    /** Letters, spaces, and ’ ' - inside a name (Ma’ruf, Nur'aini, Siti-Aisyah). */
    fun nameChar(ch: Char) = ch.isLetter() || ch == ' ' || ch == '\'' || ch == '’' || ch == '-'

    fun cleanName(raw: String, gender: String): String {
        val letters = raw.filter(::nameChar).replace(Regex(" +"), " ").take(MAX_NAME)
            .trim { it == ' ' || it == '\'' || it == '’' || it == '-' }
        return letters.ifEmpty { defaultName(gender) }
    }

    fun cleanGender(g: String) = if (g == FEMALE) FEMALE else MALE

    /** Follow the player of [w]. Call when a game starts or loads. */
    fun use(w: World) { set(w.playerName, w.playerGender); vars = w.vars }
    /** The save's numbers, for `{var:name}` (a count Ibu names on Idul Fitri). */
    var vars: Map<String, Int> = emptyMap()
    private val VAR = Regex("\\{var:([a-z0-9_]+)\\}")

    fun set(name: String, gender: String) {
        this.gender = cleanGender(gender)
        this.name = cleanName(name, this.gender)
    }

    /** Back to the default player (Raka, laki-laki). */
    fun reset() = set(defaultName(MALE), MALE)

    /** The childhood friend who moves away, as the player sees them. */
    fun leadName(): String = if (female) LEAD_MALE else LEAD_FEMALE
    fun leadGender(): String = if (female) MALE else FEMALE

    /** The gender a contact has in this player's story (the lead mirrors the player). */
    fun genderOf(id: String): String = if (id == "aira") leadGender() else Content.contact(id)?.gender ?: MALE

    /** True when the contact's own artwork fits: Aira's pictures are not shown for Arya. */
    fun ownArt(id: String): Boolean = !(id == "aira" && female)

    /** Which artwork to show for [id]: Arya has his own portrait ("arya"), everyone else theirs. */
    fun artId(id: String): String = if (id == "aira" && female) "arya" else id

    /** The colour a contact has for this player: Arya is dusk blue, not Aira's pink. */
    fun colorOf(id: String, color: Int): Int = if ((id == "aira" || id == "grup_sd") && female) ARYA_COLOR else color
    const val ARYA_COLOR = 0xFF5A82C8.toInt()

    private val airaWord = Regex("\\b(Aira|AIRA|aira)(?=(nya|lah|kah|pun|ku|mu)?\\b)")
    private val broWord = Regex("\\b[Bb][Rr][Oo]\\b")
    private val DATE = Regex("\\{(tgl|tg):(\\d+)\\}")

    /** Make a line fit the current player. Fast when nothing needs to change. */
    fun text(s: String): String {
        if (!female && '{' !in s) return s
        var out = s
        if (female) {
            // Swap names first, so a player who is herself called "Aira" keeps her name below.
            out = airaWord.replace(out) { m ->
                when (m.value) { "AIRA" -> "ARYA"; "aira" -> "arya"; else -> LEAD_MALE }
            }
            out = broWord.replace(out) { m -> if (m.value == "BRO") name.uppercase() else name }
        }
        if ('{' in out) {
            out = out.replace("{lead}", leadName())
                .replace("{ganteng}", if (female) "cantik" else "ganteng")
                .replace("{cowok}", if (female) "cewek" else "cowok")
                .replace("{mas}", if (female) "Mbak" else "Mas")
            // Dates as people say them: {tgl:579} "Rabu, 24 Maret", {tg:579} "24 Maret" (Tanggal.kt).
            if ("{tg" in out) out = DATE.replace(out) { m -> m.groupValues[2].toInt().let { d -> if (m.groupValues[1] == "tgl") Tanggal.full(d) else Tanggal.text(d) } }
            out = out.replace("{nama}", name)
            if ("{var:" in out) out = VAR.replace(out) { m -> (vars[m.groupValues[1]] ?: 0).toString() }
        }
        return out
    }
}
