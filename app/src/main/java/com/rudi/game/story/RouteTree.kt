package com.rudi.game.story

/**
 * The Rute app's tree: Aira's main line is the trunk, running down from day 1; the other routes
 * branch off it where they begin and run alongside, day by day; at the bottom the trunk splits into
 * the endings. Pure data (rows, columns and links), so it is laid out and tested without Android.
 */
object RouteTree {
    enum class Tone { GOOD, NEUTRAL, BAD }

    /** How an ending feels: together (good), apart but at peace (neutral), or missed (bad). */
    fun tone(ending: String): Tone = when (ending) { "susul", "janji" -> Tone.GOOD; "pisah" -> Tone.NEUTRAL; else -> Tone.BAD }

    /**
     * One box. A step has its [path] and [shown] state; an ending has [ending] and sits in the last row,
     * where [col] counts the endings instead of the routes.
     */
    class Node(val key: String, val col: Int, val row: Int, val day: Int,
               val path: Route.Path? = null, val shown: Route.Shown? = null, val ending: String? = null)

    /** A line from one box to another; [trunk] is the main line, drawn thicker. */
    class Edge(val from: String, val to: String, val trunk: Boolean)

    class Tree(val cols: List<Route.Path>, val known: List<Boolean>, val nodes: List<Node>, val edges: List<Edge>, val rows: Int) {
        fun node(key: String) = nodes.first { it.key == key }
    }

    fun build(w: World): Tree {
        val cols = Route.paths
        val known = cols.map { Route.visible(w, it) }
        // A route you haven't found yet keeps its shape, every box "???".
        val shown = cols.mapIndexed { i, p ->
            val list = Route.shown(w, p)
            if (known[i]) list else list.map { Route.Shown(it.step, Route.State.HIDDEN, "???", "") }
        }
        // Rows by day and part of the day; two boxes of one route at the same time get a row each.
        fun keyOf(s: Route.Step) = s.dayFrom * 10 + (s.slot?.ordinal?.times(2) ?: 5)
        val perKey = HashMap<Int, Int>()
        val seq = HashMap<Pair<Int, Int>, Int>()
        val placed = ArrayList<Triple<Int, Int, Int>>() // col, key, index within that key
        // A route's boxes keep the order the story gives them: a step open for many days (sending the
        // application, from day 3) sits after the step listed before it (the news at the cafe, day 7).
        shown.forEachIndexed { col, list ->
            var prev = -1
            for (s in list) {
                val k = maxOf(keyOf(s.step), if (prev >= 0 && s.step.dayTo > s.step.dayFrom) prev + 1 else 0).also { prev = it }
                val n = seq.getOrDefault(col to k, 0)
                seq[col to k] = n + 1
                perKey[k] = maxOf(perKey.getOrDefault(k, 0), n + 1)
                placed += Triple(col, k, n)
            }
        }
        val base = HashMap<Int, Int>()
        var r = 0
        for (k in perKey.keys.sorted()) { base[k] = r; r += perKey.getValue(k) }
        val nodes = ArrayList<Node>()
        var i = 0
        shown.forEachIndexed { col, list ->
            for (s in list) {
                val (_, k, n) = placed[i++]
                nodes += Node("${cols[col].id}:${s.step.id}", col, base.getValue(k) + n, maxOf(s.step.dayFrom, k / 10), cols[col], s)
            }
        }
        val endRow = r
        Content.endings.forEachIndexed { e, end -> nodes += Node("end:${end.id}", e, endRow, World.LAST_DAY, ending = end.id) }

        val edges = ArrayList<Edge>()
        val trunk = nodes.filter { it.col == 0 && it.ending == null }.sortedBy { it.row }
        for ((col, p) in cols.withIndex()) {
            val chain = nodes.filter { it.col == col && it.ending == null }.sortedBy { it.row }
            chain.zipWithNext { a, b -> edges += Edge(a.key, b.key, col == 0) }
            if (col == 0 || chain.isEmpty()) continue
            // A side route grows out of the main line where it starts.
            val from = trunk.lastOrNull { it.row < chain.first().row } ?: trunk.firstOrNull() ?: continue
            edges += Edge(from.key, chain.first().key, false)
            // The job route leads to following Aira.
            if (p.id == "lamaran") edges += Edge(chain.last().key, "end:susul", false)
        }
        trunk.lastOrNull()?.let { last -> Content.endings.forEach { edges += Edge(last.key, "end:${it.id}", true) } }
        return Tree(cols, known, nodes, edges, endRow + 1)
    }
}
