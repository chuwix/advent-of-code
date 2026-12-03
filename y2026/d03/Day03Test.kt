package y2026.d03

import aoc.InputKind
import aoc.runDay
import kotlin.test.assertEquals
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class Day03Test {
    @Test
    fun `part 1 example`() {
        val result = runDay(day = 3, part = 1, input = InputKind.EXAMPLE)
        assertEquals("1", result.toString())
    }

    @Test
    fun `part 1 one square example 2`() {
        val input = """
            .#..#
            .....
            .....
            .#..#
            .....
        """.trimIndent()
        assertEquals("1", runDay(day = 3, part = 1, input = input).toString())
    }

    @Test
    fun `part 1 one square example 3`() {
        val input = """
            .....
            .....
            .##..
            .##..
            .....
        """.trimIndent()
        assertEquals("1", runDay(day = 3, part = 1, input = input).toString())
    }

    @Test
    fun `part 1 one square example 4`() {
        val input = """
            #.###
            .##.#
            ##.##
            .#.#.
            .##.#
        """.trimIndent()
        assertEquals("1", runDay(day = 3, part = 1, input = input).toString())
    }

    @Test
    fun `part 1 two squares example 1`() {
        val input = """
            #..#
            .##.
            .##.
            #..#
        """.trimIndent()
        assertEquals("2", runDay(day = 3, part = 1, input = input).toString())
    }

    @Test
    fun `part 1 two squares example 2`() {
        val input = """
            #...#
            .....
            ..#.#
            .....
            #.#.#
        """.trimIndent()
        assertEquals("2", runDay(day = 3, part = 1, input = input).toString())
    }

    @Test
    fun `part 1 two squares example 3`() {
        val input = """
            #...#..
            .......
            ..#...#
            .......
            #...#..
            .......
            ..#...#
        """.trimIndent()
        assertEquals("2", runDay(day = 3, part = 1, input = input).toString())
    }

    @Test
    fun `part 1 two squares example 4`() {
        val input = """
            .##..
            .##.#
            .....
            #.##.
            ..##.
        """.trimIndent()
        assertEquals("2", runDay(day = 3, part = 1, input = input).toString())
    }

    @Test
    fun `part 1 five squares example`() {
        val input = """
            #.#.#
            .....
            #.#.#
            .....
            #.#.#
        """.trimIndent()
        assertEquals("5", runDay(day = 3, part = 1, input = input).toString())
    }

    @Test
    fun `part 1 thirty squares example`() {
        val input = """
            #####
            #####
            #####
            #####
            #####
        """.trimIndent()
        assertEquals("30", runDay(day = 3, part = 1, input = input).toString())
    }

    @Test
    fun `part 1 personal input`() {
        val result = runDay(day = 3, part = 1, input = InputKind.REAL_SHARED)
        assertEquals("298", result.toString())
    }

    @Test
    fun `part 2 example`() {
        val result = runDay(day = 3, part = 2, input = InputKind.EXAMPLE)
        assertEquals("1", result.toString())
    }

    @Test
    fun `part 2 one square example 2`() {
        val input = """
            .#...
            ....#
            .....
            #....
            ...#.
        """.trimIndent()
        assertEquals("1", runDay(day = 3, part = 2, input = input).toString())
    }

    @Test
    fun `part 2 one square example 3`() {
        val input = """
            ..#..
            .....
            #...#
            .....
            ..#..
        """.trimIndent()
        assertEquals("1", runDay(day = 3, part = 2, input = input).toString())
    }

    @Test
    fun `part 2 one square example 4`() {
        val input = """
            ....#..
            .......
            #......
            .......
            ......#
            .......
            ..#....
        """.trimIndent()
        assertEquals("1", runDay(day = 3, part = 2, input = input).toString())
    }

    @Test
    fun `part 2 six squares example 1`() {
        val input = """
            #..#..#
            .......
            .......
            #..#..#
            .......
            .......
            #..#..#
        """.trimIndent()
        assertEquals("6", runDay(day = 3, part = 2, input = input).toString())
    }

    @Test
    fun `part 2 six squares example 2`() {
        val input = """
            ..#....
            ....#..
            .#....#
            ...#...
            #....#.
            ..#....
            ....#..
        """.trimIndent()
        assertEquals("6", runDay(day = 3, part = 2, input = input).toString())
    }

    @Test
    fun `part 2 five squares example`() {
        val input = """
            #.###
            .##.#
            ##.##
            .#.#.
            .##.#
        """.trimIndent()
        assertEquals("5", runDay(day = 3, part = 2, input = input).toString())
    }

    @Test
    fun `part 2 196 squares example`() {
        val input = """
            #######
            #######
            #######
            #######
            #######
            #######
            #######
        """.trimIndent()
        assertEquals("196", runDay(day = 3, part = 2, input = input).toString())
    }

    @Test
    fun `part 2 personal input`() {
        val result = runDay(day = 3, part = 2, input = InputKind.REAL_SHARED)
        assertEquals("1119", result.toString())
    }
}
