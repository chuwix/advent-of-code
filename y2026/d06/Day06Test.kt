package y2026.d06

import aoc.InputKind
import aoc.runDay
import kotlin.test.assertEquals
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class Day06Test {
    @Test
    fun `part 1 example`() {
        val result = runDay(day = 6, part = 1, input = InputKind.EXAMPLE)
        assertEquals("6", result.toString())
    }

    @Test
    fun `part 1 personal input`() {
        val result = runDay(day = 6, part = 1, input = InputKind.REAL_SHARED)
        assertEquals("1245", result.toString())
    }

    @Test
    fun `part 2 example`() {
        val result = runDay(day = 6, part = 2, input = InputKind.EXAMPLE, puzzle = {
            Day06(
                part2Anchors = mapOf(1 to (11 to 20), 2 to (10 to 22), 3 to (12 to 20)),
                part2TargetId = 7,
            )
        })
        assertEquals("12,22", result.toString())
    }

    @Test
    @Disabled("Set the verified personal-input answer")
    fun `part 2 personal input`() {
        val result = runDay(day = 6, part = 2, input = InputKind.REAL_SHARED, puzzle = {
            Day06(
                part2Anchors = mapOf(1 to (47 to 30), 2 to (29 to 59), 3 to (56 to 35)),
                part2TargetId = 2026,
            )
        })
        assertEquals("REPLACE_WITH_EXPECTED", result.toString())
    }
}
