package aoc.lib

import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class BfsTest {
    @Test
    fun `visits in breadth-first order and finds shortest distances despite cycles`() {
        val graph = mapOf(1 to listOf(2, 3), 2 to listOf(1, 4), 3 to listOf(5), 4 to listOf(5))
        val visits = bfs(start = 1, nextPaths = { graph[it].orEmpty() })
        val expected = listOf(BfsVisit(1, 0), BfsVisit(2, 1), BfsVisit(3, 1), BfsVisit(4, 2), BfsVisit(5, 2))
        assertEquals(expected, visits.toList())
        assertEquals(expected, visits.toList())
    }

    @Test
    fun `starts at distance zero from each distinct source`() {
        val graph = mapOf(1 to listOf(2), 2 to listOf(3), 3 to listOf(4))
        val visits = bfs(starts = listOf(1, 3, 1), nextPaths = { graph[it].orEmpty() })
        assertEquals(listOf(BfsVisit(1, 0), BfsVisit(3, 0), BfsVisit(2, 1), BfsVisit(4, 1)), visits.toList())
        assertTrue(bfs(starts = emptyList<Int>(), nextPaths = { error("No node to expand") }).none())
    }

    @Test
    fun `yields pruned and stopping nodes without expanding them`() {
        val expanded = mutableListOf<Int>()
        val visits = bfs(
            start = 1,
            nextPaths = { expanded.add(it); listOf(2, 3, 4) },
            decide = {
                when (it) {
                    2 -> BfsDecision.PRUNE
                    3 -> BfsDecision.STOP
                    else -> BfsDecision.EXPAND
                }
            },
        )
        assertEquals(listOf(BfsVisit(1, 0), BfsVisit(2, 1), BfsVisit(3, 1)), visits.toList())
        assertEquals(listOf(1), expanded)
    }

    @Test
    fun `expands only as requested by a lazy consumer`() {
        val expanded = mutableListOf<Int>()
        val visits = bfs(start = 0, nextPaths = { expanded.add(it); listOf(it + 1) })
        assertTrue(expanded.isEmpty())
        assertEquals(BfsVisit(2, 2), visits.first { it.node == 2 })
        assertEquals(listOf(0, 1), expanded)
    }

    @Test
    fun `deduplicates by custom key unless revisits are enabled`() {
        val next: (String) -> Iterable<String> = { if (it == "root") listOf("ab", "ac") else emptyList() }
        val unique = bfs(start = "root", nextPaths = next, visitKey = { it.first() })
        assertEquals(listOf("root", "ab"), unique.map { it.node }.toList())
        val repeating = bfs(start = 1, nextPaths = { listOf(it) }, visitKey = null)
        assertEquals(listOf(BfsVisit(1, 0), BfsVisit(1, 1), BfsVisit(1, 2)), repeating.take(3).toList())
    }
}
