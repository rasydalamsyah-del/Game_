package com.rudi.game

import com.rudi.game.audio.Synth
import com.rudi.game.story.Content
import org.junit.Assert.assertTrue
import org.junit.Test

/** Review of 24 December, 19.37: every song is long enough not to repeat every half minute, and renders whole. */
class SynthTest {
    @Test fun everySongRendersAndLastsOverAMinute() {
        for (t in Content.tracks) for (id in listOf(t.id, t.id + Content.RAIN_LAYER)) {
            val pcm = Synth.render(id)
            val seconds = pcm.size.toDouble() / Synth.RATE
            assertTrue("$id lasts $seconds s", seconds in 70.0..110.0)
            assertTrue("$id is not silent", pcm.any { kotlin.math.abs(it.toInt()) > 1000 })
        }
    }
}
