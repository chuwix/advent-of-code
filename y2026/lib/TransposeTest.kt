package aoc.lib

import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.jupiter.api.Test

class TransposeTest {
    @Test
    fun `transposes a rectangular matrix`() {
        val matrix = listOf(listOf(1, 2, 3), listOf(4, 5, 6))
        val transposed = listOf(listOf(1, 4), listOf(2, 5), listOf(3, 6))
        assertEquals(transposed, matrix.transpose())
        assertEquals(matrix, transposed.transpose())
    }

    @Test
    fun `matrices with no rows or columns transpose to an empty list`() {
        assertEquals(emptyList(), emptyList<List<Int>>().transpose())
        assertEquals(emptyList(), listOf(emptyList<Int>(), emptyList()).transpose())
    }

    @Test
    fun `rejects ragged matrices`() {
        assertFailsWith<IllegalArgumentException> {
            listOf(emptyList(), listOf(1)).transpose()
        }
    }

    @Test
    fun `swaps coordinate components`() {
        assertEquals(-3 to 2, (2 to -3).transpose())
    }
}
