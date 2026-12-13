package y2026.d07

import aoc.InputKind
import aoc.TraceSink
import aoc.runDay
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class Day07TraceTest {
    @Test
    fun `observations preserve all existing regressions and solver boundary order`() {
        for ((part, kind, expected) in listOf(
            Triple(1, InputKind.EXAMPLE, "10185,13797"),
            Triple(1, InputKind.REAL_SHARED, "10827,17550"),
            Triple(2, InputKind.REAL_SHARED, "13504,18329"),
        )) {
            val events = mutableListOf<Pair<String, Map<String, Any?>>>()
            val trace = TraceSink { type, payload -> events.add(type to payload()) }
            assertEquals(expected, runDay(7, part, kind, puzzle = { Day07(trace) }).toString())
            val types = events.map { it.first }
            assertEquals("smt-problem", types.first())
            assertEquals(listOf("smt-check-start", "smt-check-end", "smt-values"), types.takeLast(3))
            assertEquals(1, types.count { it == "smt-check-start" })
            assertEquals(1, types.count { it == "smt-values" })
            val ruleCount = types.count { it == "smt-rule" }
            assertTrue(ruleCount > 0)
            assertEquals(List(ruleCount) { listOf("smt-rule", "smt-assert", "smt-assert") }.flatten(), types.drop(1).dropLast(3))
        }
    }
}
