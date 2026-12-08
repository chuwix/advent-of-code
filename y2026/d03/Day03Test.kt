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
        val input = Day03Examples.part1[0].input
        assertEquals("1", runDay(day = 3, part = 1, input = input).toString())
    }

    @Test
    fun `part 1 one square example 3`() {
        val input = Day03Examples.part1[1].input
        assertEquals("1", runDay(day = 3, part = 1, input = input).toString())
    }

    @Test
    fun `part 1 one square example 4`() {
        val input = Day03Examples.part1[2].input
        assertEquals("1", runDay(day = 3, part = 1, input = input).toString())
    }

    @Test
    fun `part 1 two squares example 1`() {
        val input = Day03Examples.part1[3].input
        assertEquals("2", runDay(day = 3, part = 1, input = input).toString())
    }

    @Test
    fun `part 1 two squares example 2`() {
        val input = Day03Examples.part1[4].input
        assertEquals("2", runDay(day = 3, part = 1, input = input).toString())
    }

    @Test
    fun `part 1 two squares example 3`() {
        val input = Day03Examples.part1[5].input
        assertEquals("2", runDay(day = 3, part = 1, input = input).toString())
    }

    @Test
    fun `part 1 two squares example 4`() {
        val input = Day03Examples.part1[6].input
        assertEquals("2", runDay(day = 3, part = 1, input = input).toString())
    }

    @Test
    fun `part 1 five squares example`() {
        val input = Day03Examples.part1[7].input
        assertEquals("5", runDay(day = 3, part = 1, input = input).toString())
    }

    @Test
    fun `part 1 thirty squares example`() {
        val input = Day03Examples.part1[8].input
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
        val input = Day03Examples.part2[0].input
        assertEquals("1", runDay(day = 3, part = 2, input = input).toString())
    }

    @Test
    fun `part 2 one square example 3`() {
        val input = Day03Examples.part2[1].input
        assertEquals("1", runDay(day = 3, part = 2, input = input).toString())
    }

    @Test
    fun `part 2 one square example 4`() {
        val input = Day03Examples.part2[2].input
        assertEquals("1", runDay(day = 3, part = 2, input = input).toString())
    }

    @Test
    fun `part 2 six squares example 1`() {
        val input = Day03Examples.part2[3].input
        assertEquals("6", runDay(day = 3, part = 2, input = input).toString())
    }

    @Test
    fun `part 2 six squares example 2`() {
        val input = Day03Examples.part2[4].input
        assertEquals("6", runDay(day = 3, part = 2, input = input).toString())
    }

    @Test
    fun `part 2 five squares example`() {
        val input = Day03Examples.part2[5].input
        assertEquals("5", runDay(day = 3, part = 2, input = input).toString())
    }

    @Test
    fun `part 2 196 squares example`() {
        val input = Day03Examples.part2[6].input
        assertEquals("196", runDay(day = 3, part = 2, input = input).toString())
    }

    @Test
    fun `part 2 personal input`() {
        val result = runDay(day = 3, part = 2, input = InputKind.REAL_SHARED)
        assertEquals("1119", result.toString())
    }
}
