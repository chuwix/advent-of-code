package y2026.d07

import aoc.InputKind
import aoc.TraceRecorder
import aoc.TraceSink
import aoc.runDay
import kotlin.test.*
import org.junit.jupiter.api.Test

class Day07TraceTest {
    @Test
    fun `existing known-result regressions remain unchanged with observations`() {
        for ((kind, expected) in listOf(InputKind.EXAMPLE to "10185,13797", InputKind.REAL_SHARED to "10827,17550")) {
            val trace = TraceRecorder()
            assertEquals(expected, runDay(7, 1, kind, puzzle = { Day07(trace) }).toString())
            assertTrue(trace.toJson("regression").contains("evaluation-result"))
        }
    }

    @Test
    fun `synthetic cycle cache and unsuccessful results preserve evaluation and mutations`() {
        val a = Label("SYNTH_A")
        val b = Label("SYNTH_B")
        val rules = mapOf(a to listOf(Offset(a, 0 to 0, b)), b to listOf(Offset(b, 0 to 0, a)))
        val trace = TraceRecorder()
        val plain = Instructions(rules)
        val observed = Instructions(rules, trace)
        observed.observeGraph(a.label)
        assertEquals(plain.evaluate(a), observed.evaluate(a))
        assertEquals(plain.mapped, observed.mapped)
        assertTrue(observed.mapped.isEmpty())
        val json = trace.toJson("synthetic")
        assertTrue(json.contains("evaluation-cache"))
        assertTrue(json.contains("\"position\":null"))
        assertTrue(json.contains("evaluation-result"))
    }

    @Test
    fun `missing-rule exception and cache state match with tracing`() {
        val missing = Label("SYNTH_MISSING")
        val plain = Instructions(emptyMap())
        val observed = Instructions(emptyMap(), TraceRecorder())
        assertFailsWith<NoSuchElementException> { plain.evaluate(missing) }
        assertFailsWith<NoSuchElementException> { observed.evaluate(missing) }
        assertEquals(plain.mapped, observed.mapped)
        TraceSink.NONE.emit("synthetic") { error("Disabled observation must be lazy") }
    }
}
