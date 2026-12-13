package y2026.d08

import aoc.InputKind
import aoc.runDay
import kotlin.test.assertEquals
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class Day08Test {
    @Test
    fun `part 1 example`() {
        val result = runDay(day = 8, part = 1, input = InputKind.EXAMPLE)
        assertEquals("dceacbed", result.toString())
    }

    @Test
    fun `part 1 personal input`() {
        val result = runDay(day = 8, part = 1, input = InputKind.REAL_SHARED)
        assertEquals("ngtrwmtgjwmkktrw", result.toString())
    }

    @Test
    @Disabled("Test not specified in task")
    fun `part 2 example`() {
        val result = runDay(day = 8, part = 2, input = InputKind.EXAMPLE_SHARED)
        assertEquals("REPLACE_WITH_EXPECTED", result.toString())
    }

    @Test
    fun `part 2 personal input`() {
        val result = runDay(day = 8, part = 2, input = InputKind.REAL_SHARED)
        assertEquals("ggmkngjwrtkngjmw", result.toString())
    }
}
