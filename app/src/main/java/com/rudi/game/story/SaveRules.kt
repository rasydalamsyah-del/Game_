package com.rudi.game.story

/** The rules behind the save slots that need no Android (data/SaveStore.kt keeps the slots themselves). */
object SaveRules {
    /** Each Mulai Baru gets the next story number; saves remember theirs ("Cerita ke-2 · Raka"). */
    const val STORY = "cerita_ke"
    /** The story a game belongs to: 1 for the first game and for saves older than story numbers. */
    fun storyOf(w: World): Int = maxOf(1, w.v(STORY))

    /**
     * Whether the morning of [day] in story [story] may go into a day slot that holds the morning of
     * [heldDay] from story [heldStory] (null: empty). A later morning of the same story is kept, so
     * replaying day 4 after loading an old save does not wipe day 7. One from an older story gives way.
     * Returns the day that is kept, or null when the new morning may be saved.
     */
    /**
     * Loading a save of story [slotStory] at [slotDay] while story [nowStory] is in play (null: none):
     * the mornings of Peta Pilihan up to that day stay when it is the same story; else none stay.
     */
    fun keepDays(nowStory: Int?, slotStory: Int, slotDay: Int): Int = if (nowStory == slotStory) slotDay else 0

    /**
     * The playthrough within a story: a new number each time a save is loaded, so a morning kept from the
     * road not taken can be told from this one's (0 in saves from before it existed).
     */
    const val PATH = "jalur"
    fun pathOf(w: World): Int = w.v(PATH)

    /**
     * Whether the morning slot must be kept: it holds a later morning of the same story from another
     * playthrough. Then the day it holds; null when this morning may go in. A morning of the same road,
     * or of the old road on the same day or earlier, gives way.
     */
    fun keepsLater(heldStory: Int?, heldDay: Int, story: Int, day: Int, heldPath: Int = 0, path: Int = 0): Int? =
        if (heldStory == story && heldPath != path && heldDay > day) heldDay
        else if (heldStory == story && heldPath == path && path == 0 && heldDay > day) heldDay   // older saves: as before
        else null
}
