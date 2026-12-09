package y2026.d07

import aoc.InputKind
import aoc.runDay
import kotlin.test.assertEquals
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class Day07Test {
    @Test
    fun `part 1 example`() {
        val result = runDay(day = 7, part = 1, input = InputKind.EXAMPLE)
        assertEquals("10185,13797", result.toString())
    }

    @Test
    fun `part 1 personal input`() {
        val result = runDay(day = 7, part = 1, input = InputKind.REAL_SHARED)
        assertEquals("10827,17550", result.toString())
    }

    @Test
    fun `part 2 personal input`() {
        val result = runDay(day = 7, part = 2, input = InputKind.REAL_SHARED)
        assertEquals("REPLACE_WITH_EXPECTED", result.toString())
    }
}
