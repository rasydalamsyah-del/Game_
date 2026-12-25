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

    fun keepsLater(heldStory: Int?, heldDay: Int, story: Int, day: Int): Int? =
        if (heldStory == story && heldDay > day) heldDay else null
}
