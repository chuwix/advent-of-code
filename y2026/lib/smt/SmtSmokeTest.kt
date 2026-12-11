package aoc.lib.smt

import de.uni_freiburg.informatik.ultimate.logic.Script.LBool
import kotlin.test.assertEquals
import kotlin.test.assertSame
import org.junit.jupiter.api.Test

class SmtSmokeTest {
    @Test
    fun `real model values and uniqueness preserve exact fractions`() {
        smt(NumberDomain.REAL) {
            val n = numberConst("n")
            val m = numberConst("m")
            add(int(3) * n eq int(-1))
            add(m eq int(2))
            assertEquals(LBool.SAT, solver.checkSat())
            assertEquals("-1/3,2", rationalValues(n, m).joinToString(","))
        }
    }

    @Test
    fun `real relaxation permits a fractional value`() {
        fun status(domain: NumberDomain) = smt(domain) {
            add(int(2) * numberConst("n") eq int(-1))
            solver.checkSat()
        }
        assertEquals(LBool.UNSAT, status(NumberDomain.INTEGER))
        assertEquals(LBool.SAT, status(NumberDomain.REAL))
    }


    @Test
    fun `smt supports returning from the enclosing function`() {
        fun result(): String {
            smt<Unit> {
                if (solver.checkSat() == LBool.SAT) return "sat"
            }
            return "not sat"
        }

        assertEquals("sat", result())
    }

    @Test
    fun `solve integer constraints and read signed model values`() {
        smt {
            val n = intConst("n")
            val half = intConst("half")
            val unconstrained = intConst("unconstrained")
            assertSame(n, intConst("n"))
            add((n + int(2)) eq int(7))
            add(half eq (n + int(-10)) / int(2))

            assertEquals(LBool.SAT, solver.checkSat())
            assertEquals(
                listOf(5.toBigInteger(), (-3).toBigInteger(), 0.toBigInteger()),
                intValues(n, half, unconstrained)
            )
        }
    }
}
