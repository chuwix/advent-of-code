package y2026.d01

import aoc.InputKind
import aoc.runDay
import kotlin.test.assertEquals
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

@Disabled("Solution implementation remains local; enable after implementing the day")
class Day01Test {
    @Test
    fun `part 1 example`() {
        val result = runDay(day = 1, part = 1, input = InputKind.EXAMPLE)
        assertEquals(186276, result)
    }

    @Test
    fun `part 1 personal input`() {
        val result = runDay(day = 1, part = 1, input = InputKind.REAL_SHARED)
        assertEquals(65837772, result)
    }

    @Test
    fun `part 2 example`() {
        val result = runDay(day = 1, part = 2, input = InputKind.EXAMPLE)
        assertEquals(193050, result)
    }

    @Test
    fun `part 2 personal input`() {
        val result = runDay(day = 1, part = 2, input = InputKind.REAL_SHARED)
        assertEquals(49776384, result)
    }
}
