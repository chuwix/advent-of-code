package y2026.d05

import aoc.InputKind
import aoc.runDay
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class Day05Test {
    @Test
    fun `part 1 example`() {
        val result = runDay(day = 5, part = 1, input = InputKind.EXAMPLE)
        assertEquals("4268", result.toString())
    }

    @Test
    fun `part 1 personal input`() {
        val result = runDay(day = 5, part = 1, input = InputKind.REAL_SHARED)
        assertEquals("18827", result.toString())
    }

    @Test
    fun `part 2 example`() {
        val result = runDay(day = 5, part = 2, input = InputKind.EXAMPLE)
        assertEquals("35332647", result.toString())
    }

    @Test
    fun `part 2 personal input`() {
        val result = runDay(day = 5, part = 2, input = InputKind.REAL_SHARED)
        assertEquals("40752998", result.toString())
    }
}
