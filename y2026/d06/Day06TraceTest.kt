package y2026.d06

import aoc.InputKind
import aoc.TraceRecorder
import aoc.runDay
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class Day06TraceTest {
    @Test
    fun `recorded part one retains known example and personal results`() {
        for ((kind, expected) in listOf(InputKind.EXAMPLE to "6", InputKind.REAL_SHARED to "1245")) {
            val trace = TraceRecorder()
            val result = runDay(day = 6, part = 1, input = kind, puzzle = { Day06(trace = trace) })
            assertEquals(expected, result.toString())
            val json = trace.toJson("Part one regression")
            for (event in listOf("graph", "removed", "winner")) assertTrue(json.contains("\"type\":\"$event\""))
        }
    }

    @Test
    fun `recorded part two retains known example and personal results`() {
        for ((kind, expected) in listOf(InputKind.EXAMPLE to "12,22", InputKind.REAL_SHARED to "39,40")) {
            val trace = TraceRecorder()
            val result = runDay(day = 6, part = 2, input = kind, puzzle = {
                if (kind == InputKind.EXAMPLE) Day06(mapOf(1 to (11 to 20), 2 to (10 to 22), 3 to (12 to 20)), 7, trace)
                else Day06(trace = trace)
            })
            assertEquals(expected, result.toString())
            val json = trace.toJson("Part two regression")
            for (event in listOf("graph", "row", "orientation", "alignment", "matched")) {
                assertTrue(json.contains("\"type\":\"$event\""))
            }
        }
    }
}
