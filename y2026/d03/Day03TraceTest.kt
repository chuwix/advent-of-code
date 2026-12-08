package y2026.d03

import aoc.InputKind
import aoc.TraceRecorder
import aoc.TraceSink
import aoc.runDay
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class Day03TraceTest {
    @Test
    fun `recorded examples retain known results for both parts`() {
        for (part in 1..2) {
            val trace = TraceRecorder()
            assertEquals("1", runDay(day = 3, part = part, input = InputKind.EXAMPLE, puzzle = { Day03(trace) }).toString())
            val json = trace.toJson("Example")
            for (type in listOf("grid", "candidate", "complete")) assertTrue(json.contains("\"type\":\"$type\""))
            assertTrue(json.contains("\"accepted\":true"))
            assertTrue(json.contains("\"accepted\":false"))
        }
    }

    @Test
    fun `observation retains known personal results without retaining large traces`() {
        for ((part, expected) in listOf(1 to "298", 2 to "1119")) {
            var candidates = 0
            val observer = TraceSink { type, payload ->
                if (type == "candidate") candidates++
                payload()
            }
            assertEquals(expected, runDay(day = 3, part = part, input = InputKind.REAL_SHARED, puzzle = { Day03(observer) }).toString())
            assertTrue(candidates > 0)
        }
    }
}
