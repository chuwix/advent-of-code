package aoc.lib.smt

import aoc.TraceSink
import de.uni_freiburg.informatik.ultimate.logic.ConstantTerm
import de.uni_freiburg.informatik.ultimate.logic.Rational
import de.uni_freiburg.informatik.ultimate.logic.Script
import de.uni_freiburg.informatik.ultimate.logic.Term
import de.uni_freiburg.informatik.ultimate.smtinterpol.smtlib2.SMTInterpol
import java.math.BigInteger

enum class NumberDomain(val logic: String, val sort: String) {
    INTEGER("QF_LIA", "Int"), REAL("QF_LRA", "Real")
}

inline fun <T> smt(domain: NumberDomain = NumberDomain.INTEGER, trace: TraceSink = TraceSink.NONE, block: SmtScope.() -> T): T {
    val solver = SMTInterpol()
    try {
        solver.setOption(":produce-models", true)
        solver.setOption(":verbosity", 3)
        solver.setLogic(domain.logic)
        return SmtScope(solver, domain, trace).block()
    } finally {
        solver.exit()
    }
}

class SmtScope @PublishedApi internal constructor(
    val solver: Script,
    private val domain: NumberDomain,
    private val trace: TraceSink = TraceSink.NONE,
) {
    private val symbols = mutableMapOf<String, Term>()

    fun intConst(name: String): Term {
        require(domain == NumberDomain.INTEGER)
        return numberConst(name)
    }

    fun numberConst(name: String): Term = symbols.getOrPut(name) {
        solver.declareFun(name, emptyArray(), solver.sort(domain.sort))
        solver.term(name)
    }

    fun int(value: Int): Term = solver.numeral(BigInteger.valueOf(value.toLong()))

    fun add(constraint: Term) {
        solver.assertTerm(constraint)
        trace.emit("smt-assert") { mapOf("expression" to constraint.toString()) }
    }

    fun checkSat(): Script.LBool {
        trace.emit("smt-check-start") { emptyMap() }
        val start = System.nanoTime()
        val status = solver.checkSat()
        val elapsed = System.nanoTime() - start
        trace.emit("smt-check-end") { mapOf("status" to status.toString(), "elapsedNanos" to elapsed.toString()) }
        return status
    }

    fun rationalValues(vararg terms: Term): List<Rational> {
        val values = solver.getValue(terms.copyOf())
        val result = terms.map { (values.getValue(it) as ConstantTerm).value as Rational }
        trace.emit("smt-values") {
            mapOf("values" to terms.zip(result).map { (term, value) ->
                mapOf("symbol" to term.toString(), "value" to value.toString())
            })
        }
        return result
    }

    fun intValues(vararg terms: Term): List<BigInteger> =
        rationalValues(*terms).mapIndexed { i, value ->
            check(value.isIntegral) { "Expected an integer model value for ${terms[i]}" }
            value.numerator()
        }

    operator fun Term.plus(other: Term): Term = solver.term("+", this, other)
    operator fun Term.minus(other: Term): Term = solver.term("-", this, other)
    operator fun Term.div(other: Term): Term = solver.term(if (domain == NumberDomain.INTEGER) "div" else "/", this, other)
    operator fun Term.times(other: Term): Term = solver.term("*", this, other)
    infix fun Term.eq(other: Term): Term = solver.term("=", this, other)
}
