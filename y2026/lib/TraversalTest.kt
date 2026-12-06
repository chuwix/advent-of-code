package aoc.lib

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class TraversalTest {
    @Test
    fun `visits in preorder with stable sibling order and skips cycles and shared nodes`() {
        val graph = mapOf(1 to listOf(2, 3), 2 to listOf(1, 4), 3 to listOf(4, 5))
        val traversal = dfs(1, { graph[it].orEmpty() })
        assertEquals(listOf(1, 2, 4, 3, 5), traversal.toList())
        assertEquals(15, traversal.sum())
    }

    @Test
    fun `prune skips only descendants and stop skips all remaining nodes`() {
        val expanded = mutableListOf<Int>()
        val traversal = dfs(
            start = 1,
            nextPaths = { expanded.add(it); listOf(2, 3, 4) },
            decide = {
                when (it) {
                    2 -> DfsDecision.PRUNE
                    3 -> DfsDecision.STOP
                    else -> DfsDecision.EXPAND
                }
            },
        )
        assertEquals(listOf(1, 2, 3), traversal.toList())
        assertEquals(listOf(1), expanded)
    }

    @Test
    fun `a pruned first visit still reserves its key`() {
        val graph = mapOf(
            "root" to listOf("detour", "x-short"),
            "detour" to listOf("x-long"),
            "x-short" to listOf("leaf"),
        )
        val traversal = dfs(
            start = "root",
            nextPaths = { graph[it].orEmpty() },
            decide = { if (it == "x-long") DfsDecision.PRUNE else DfsDecision.EXPAND },
            visitKey = { it.substringBefore('-') },
        )
        assertEquals(listOf("root", "detour", "x-long"), traversal.toList())
    }

    @Test
    fun `does not expand the last item requested by a lazy consumer`() {
        val expanded = mutableListOf<Int>()
        val traversal = dfs(0, { expanded.add(it); listOf(it + 1) })
        assertEquals(emptyList(), expanded)
        assertEquals(2, traversal.first { it == 2 })
        assertEquals(listOf(0, 1), expanded)
    }

    @Test
    fun `supports custom keys and allows repeated visits when requested`() {
        val next: (String) -> Iterable<String> = { if (it == "root") listOf("ab", "ac") else emptyList() }
        assertEquals(listOf("root", "ab"), dfs("root", next, visitKey = { it.first() }).toList())
        assertEquals(listOf("root", "ab", "ac"), dfs("root", next, visitKey = null).toList())
        assertEquals(listOf(1, 1, 1), dfs(1, { listOf(it) }, visitKey = null).take(3).toList())
    }

    @Test
    fun `traverses a deep chain without recursive calls`() {
        val depth = 50_000
        val traversal = dfs(0, { listOf(it + 1) }, { if (it == depth) DfsDecision.STOP else DfsDecision.EXPAND })
        assertEquals(depth + 1, traversal.count())
    }
}
