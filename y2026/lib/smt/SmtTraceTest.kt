package aoc.lib.smt

import aoc.TraceSink
import de.uni_freiburg.informatik.ultimate.logic.Script
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Proxy
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class SmtTraceTest {
    @Test
    fun `tracing preserves solver call sequence and exact rational values`() {
        fun run(trace: TraceSink): Pair<List<String>, List<String>> = smt(NumberDomain.REAL) {
            val calls = mutableListOf<String>()
            val recording = Proxy.newProxyInstance(Script::class.java.classLoader, arrayOf(Script::class.java)) { _, method, args ->
                calls.add(method.name)
                try { method.invoke(solver, *(args ?: emptyArray())) }
                catch (error: InvocationTargetException) { throw error.targetException }
            } as Script
            val observed = SmtScope(recording, NumberDomain.REAL, trace)
            val result = with(observed) {
                val x = numberConst("SYNTH_X")
                add(int(2) * x eq int(1))
                checkSat()
                rationalValues(x).map { it.toString() }
            }
            calls to result
        }
        val events = mutableListOf<Pair<String, Map<String, Any?>>>()
        val trace = TraceSink { type, payload -> events.add(type to payload()) }
        assertEquals(run(TraceSink.NONE), run(trace))
        assertEquals(listOf("smt-assert", "smt-check-start", "smt-check-end", "smt-values"), events.map { it.first })
        assertTrue((events[2].second.getValue("elapsedNanos") as String).toLong() >= 0)
        assertEquals(listOf(mapOf("symbol" to "SYNTH_X", "value" to "1/2")), events.last().second["values"])
    }

    @Test
    fun `unsatisfiable check records status without querying a model`() = smt {
        val events = mutableListOf<String>()
        val scope = SmtScope(solver, NumberDomain.INTEGER, TraceSink { type, payload -> payload(); events.add(type) })
        with(scope) {
            val x = intConst("SYNTH_X")
            add(x eq int(1))
            add(x eq int(2))
            assertEquals(Script.LBool.UNSAT, checkSat())
        }
        assertEquals(listOf("smt-assert", "smt-assert", "smt-check-start", "smt-check-end"), events)
    }
}
