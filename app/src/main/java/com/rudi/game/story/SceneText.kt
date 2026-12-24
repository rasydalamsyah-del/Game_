package com.rudi.game.story

/**
 * What a scene shows the player, in one place: SceneView draws these strings, the dialogue log keeps them,
 * and the tests read them (ShownTextTest), so a line that would show "Aira" to a perempuan player or a raw
 * token like {nama} is caught before it reaches a screen.
 */
object SceneText {
    /** Who speaks and what they say, as the dialogue box and the log show it. */
    fun say(l: Line.Say): Pair<String, String> = Persona.text(l.who) to Persona.text(l.text)
    /** The label of a choice button. */
    fun option(o: Option): String = Persona.text(o.text)
    /** The note after a choice ("Arya akan mengingat ini"), or null. */
    fun note(o: Option): String? = Content.consequence(o.effects)
}
