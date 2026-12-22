package com.rudi.game

import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.Route
import com.rudi.game.story.RouteTree
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RouteTreeTest {
    @Test
    fun theMainLineRunsDownAndSplitsIntoTheEndings() {
        val e = Engine(Engine.newWorld())
        val tree = RouteTree.build(e.w)
        val trunk = tree.nodes.filter { it.col == 0 && it.ending == null }.sortedBy { it.row }
        assertEquals("a_bukit", trunk.first().shown!!.step.id)
        assertEquals("a_festival", trunk.last().shown!!.step.id)
        // Days only go down the trunk.
        trunk.zipWithNext { a, b -> assertTrue(a.day <= b.day) }
        val ends = tree.nodes.filter { it.ending != null }
        assertEquals(Content.endings.size, ends.size)
        assertTrue("endings are the last row", ends.all { it.row == tree.rows - 1 })
        for (end in ends) assertTrue(tree.edges.any { it.from == trunk.last().key && it.to == end.key })
    }

    @Test
    fun everySideRouteGrowsOutOfTheMainLine() {
        val tree = RouteTree.build(Engine(Engine.newWorld()).w)
        for ((col, p) in tree.cols.withIndex()) {
            if (col == 0) continue
            val first = tree.nodes.filter { it.col == col && it.ending == null }.minByOrNull { it.row } ?: continue
            val into = tree.edges.filter { it.to == first.key }
            assertEquals("${p.id} has one root", 1, into.size)
            assertEquals(0, tree.node(into[0].from).col)
            assertTrue("the branch starts above its first step", tree.node(into[0].from).row <= first.row)
        }
    }

    @Test
    fun noTwoBoxesShareAPlaceAndUnknownRoutesStaySecret() {
        val w = Engine(Engine.newWorld()).w
        val tree = RouteTree.build(w)
        val cells = tree.nodes.filter { it.ending == null }.map { it.col to it.row }
        assertEquals(cells.size, cells.toSet().size)
        for ((col, p) in tree.cols.withIndex()) if (!Route.visible(w, p))
            assertTrue(tree.nodes.filter { it.col == col && it.ending == null }.all { it.shown!!.title == "???" })
        assertEquals(RouteTree.Tone.BAD, RouteTree.tone("terlambat"))
    }
}
