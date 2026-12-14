package y2026.d09

import aoc.InputKind
import aoc.runDay
import kotlin.test.assertEquals
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class Day09Test {
    @Test
    fun `part 1 example`() {
        val result = runDay(day = 9, part = 1, input = InputKind.EXAMPLE)
        assertEquals("290521", result.toString())
    }

    @Test
    fun `part 1 tiny example`() {
        val result = runDay(day = 9, part = 1, input = InputKind.EXAMPLE, filename = "input_test_tiny.txt")
        assertEquals("50104", result.toString())
    }

    @Test
    fun `part 1 large example`() {
        val result = runDay(day = 9, part = 1, input = InputKind.EXAMPLE, filename = "input_test_large.txt")
        assertEquals("1853455", result.toString())
    }

    @Test
    @Disabled("Set the verified personal-input answer")
    fun `part 1 personal input`() {
        val result = runDay(day = 9, part = 1, input = InputKind.REAL_SHARED)
        assertEquals("REPLACE_WITH_EXPECTED", result.toString())
    }

    @Test
    @Disabled("Part two is locked; run fetchDay after unlocking it to set up its examples")
    fun `part 2 example`() {
        val result = runDay(day = 9, part = 2, input = InputKind.EXAMPLE)
        assertEquals("REPLACE_WITH_EXPECTED", result.toString())
    }

    @Test
    @Disabled("Set the verified personal-input answer")
    fun `part 2 personal input`() {
        val result = runDay(day = 9, part = 2, input = InputKind.REAL_SHARED)
        assertEquals("REPLACE_WITH_EXPECTED", result.toString())
    }
}
