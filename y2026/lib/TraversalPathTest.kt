package aoc.lib

import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.jupiter.api.Test

class TraversalPathTest {
    @Test
    fun `returns only the nodes on the path, not other visited nodes`() {
        val graph = mapOf(1 to listOf(2, 3), 2 to listOf(1), 3 to listOf(4))
        val next: (Int) -> Iterable<Int> = { graph[it].orEmpty() }

        val bfs = bfsShortestPath(1, next, { it == 4 })
        val dfs = dfsPath(1, next, { it == 4 })
        assertEquals(listOf(1, 3, 4), bfs?.toList())
        assertEquals(listOf(1, 3, 4), dfs?.toList())
        assertEquals(listOf(1, 3, 4), bfs?.toList())
        assertEquals(listOf(1, 3, 4), dfs?.toList())
    }

    @Test
    fun `DFS follows successor order while BFS chooses the shortest path`() {
        val graph = mapOf(1 to listOf(2, 4), 2 to listOf(3), 3 to listOf(4))
        val next: (Int) -> Iterable<Int> = { graph[it].orEmpty() }

        assertEquals(listOf(1, 2, 3, 4), dfsPath(1, next, { it == 4 })?.toList())
        assertEquals(listOf(1, 4), bfsShortestPath(1, next, { it == 4 })?.toList())
    }

    @Test
    fun `returns the start alone when it matches without expanding it`() {
        val next: (Int) -> Iterable<Int> = { error("Goal must not be expanded") }

        assertEquals(listOf(1), dfsPath(1, next, { it == 1 })?.toList())
        assertEquals(listOf(1), bfsShortestPath(1, next, { it == 1 })?.toList())
    }

    @Test
    fun `returns null for an unreachable goal even in a cyclic graph`() {
        val next: (Int) -> Iterable<Int> = { listOf(3 - it) }

        assertNull(dfsPath(1, next, { it == 3 }))
        assertNull(bfsShortestPath(1, next, { it == 3 }))
    }
}
