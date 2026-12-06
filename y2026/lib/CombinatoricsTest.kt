package aoc.lib

import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.jupiter.api.Test

class CombinatoricsTest {
    @Test
    fun `combinations visit increasing positions for every nonempty size`() {
        val combinations = allCombinations(listOf('a', 'b', 'c'))
        assertEquals(listOf("a", "b", "c", "ab", "ac", "bc", "abc"), combinations.asStrings())
        assertEquals(listOf("x", "x", "xx"), allCombinations(listOf('x', 'x')).asStrings())
        assertEquals(emptyList(), allCombinations(emptyList<Char>()).asStrings())
    }

    @Test
    fun `combinations with replacement repeat positions but not orderings`() {
        val items = listOf('a', 'b')
        assertEquals(listOf("a", "b", "aa", "ab", "bb"), allCombinationsWithReplacement(items, 2).asStrings())
        assertEquals(listOf("", "a", "aa", "aaa"), allCombinationsWithReplacement(listOf('a'), 3, true).asStrings())
        assertEquals(emptyList(), allCombinationsWithReplacement(items, 0).asStrings())
        assertEquals(listOf(""), allCombinationsWithReplacement(emptyList<Char>(), 2, true).asStrings())
    }

    @Test
    fun `cartesian product includes both orders and repeated items`() {
        val product = cartesianProduct(listOf('a', 'b'), 2)
        assertEquals(listOf("aa"), product.take(1).asStrings())
        assertEquals(listOf("aa", "ab", "ba", "bb"), product.asStrings())
        assertEquals(listOf(""), cartesianProduct(emptyList<Char>(), 0).asStrings())
        assertEquals(emptyList(), cartesianProduct(emptyList<Char>(), 2).asStrings())
    }

    @Test
    fun `negative sizes are rejected`() {
        assertFailsWith<IllegalArgumentException> { allCombinationsWithReplacement(listOf('a'), -1) }
        assertFailsWith<IllegalArgumentException> { cartesianProduct(listOf('a'), -1) }
    }

    private fun Sequence<List<Char>>.asStrings(): List<String> = map { it.joinToString("") }.toList()
}
