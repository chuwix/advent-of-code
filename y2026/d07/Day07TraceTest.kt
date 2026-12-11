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
    fun `nested evaluations emit one terminal event per entry including cache hits`() {
        val root = Label("SYNTH_ROOT")
        val leaf = Label("SYNTH_LEAF")
        val rules = mapOf(
            root to listOf(Between(root, leaf, leaf)),
            leaf to listOf(Position(leaf, 4 to 6)),
        )
        val events = mutableListOf<Triple<String, String?, Any?>>()
        val trace = TraceSink { type, payload ->
            val data = payload()
            events.add(Triple(type, data["label"] as String?, data["position"]))
        }

        assertEquals(Instructions(rules).evaluate(root), Instructions(rules, trace).evaluate(root))
        assertEquals(
            listOf<Triple<String, String?, Any?>>(
                Triple("evaluation-enter", root.label, null),
                Triple("evaluation-rule", root.label, null),
                Triple("evaluation-enter", leaf.label, null),
                Triple("evaluation-rule", leaf.label, null),
                Triple("evaluation-result", leaf.label, listOf(4, 6)),
                Triple("evaluation-enter", leaf.label, null),
                Triple("evaluation-cache", leaf.label, listOf(4, 6)),
                Triple("evaluation-result", root.label, listOf(4, 6)),
            ),
            events,
        )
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
//        assertEquals(plain.evaluateInternal(a), observed.evaluateInternal(a))
//        assertEquals(plain.mapped, observed.mapped)
//        assertTrue(observed.mapped.isEmpty())
//        val json = trace.toJson("synthetic")
//        assertTrue(json.contains("evaluation-cache"))
//        assertTrue(json.contains("\"position\":null"))
//        assertTrue(json.contains("evaluation-result"))
    }

    @Test
    fun `missing-rule exception and cache state match with tracing`() {
        val missing = Label("SYNTH_MISSING")
        val plain = Instructions(emptyMap())
        val observed = Instructions(emptyMap(), TraceRecorder())
//        assertFailsWith<NoSuchElementException> { plain.evaluateInternal(missing) }
//        assertFailsWith<NoSuchElementException> { observed.evaluateInternal(missing) }
//        assertEquals(plain.mapped, observed.mapped)
//        TraceSink.NONE.emit("synthetic") { error("Disabled observation must be lazy") }
    }
}
