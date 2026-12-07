package aoc.lib

import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.jupiter.api.Test

class FlipTest {
    private val matrix = listOf(listOf(1, 2, 3), listOf(4, 5, 6))

    @Test
    fun `mirrors rows or columns without changing matrix dimensions`() {
        assertEquals(listOf(listOf(4, 5, 6), listOf(1, 2, 3)), matrix.flip(Axis.X))
        assertEquals(listOf(listOf(3, 2, 1), listOf(6, 5, 4)), matrix.flip(Axis.Y))
    }

    @Test
    fun `reflects a point across an axis through the origin`() {
        assertEquals(2 to 3, (2 to -3).flip(Axis.X))
        assertEquals(-2 to -3, (2 to -3).flip(Axis.Y))
    }

    @Test
    fun `moves each grid coordinate to the same position as its matrix cell`() {
        val width = matrix.first().size
        val height = matrix.size
        for (axis in Axis.entries) {
            val flipped = matrix.flip(axis)
            for (y in matrix.indices) {
                for (x in matrix[y].indices) {
                    val (newX, newY) = (x to y).flip(axis, width, height)
                    assertEquals(matrix[y][x], flipped[newY][newX])
                }
            }
        }
    }

    @Test
    fun `rejects points outside the grid`() {
        assertFailsWith<IllegalArgumentException> { (3 to 0).flip(Axis.Y, width = 3, height = 2) }
    }
}
