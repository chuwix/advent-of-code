package y2026.d07

import aoc.Puzzle
import aoc.PuzzlePart
import aoc.TraceSink
import aoc.lib.smt.NumberDomain
import aoc.lib.smt.smt
import de.uni_freiburg.informatik.ultimate.logic.Script.LBool

class Day07(private val trace: TraceSink = TraceSink.NONE) : Puzzle {
    override val part1: PuzzlePart<Instructions> = LocationPart(Label("SHOVEL"), trace)
    override val part2: PuzzlePart<Instructions> = LocationPart(Label("X"), trace)
}

private class LocationPart(private val target: Label, private val trace: TraceSink) : PuzzlePart<Instructions> {
    override fun parse(input: String): Instructions = Instructions.parse(input)

    override fun solve(data: Instructions): Any {
        trace.emit("smt-problem") {
            mapOf("target" to target.label, "domain" to NumberDomain.REAL.name,
                "rules" to data.rules.values.flatten().mapIndexed { index, rule -> rule.observation(index) })
        }
        return smt(NumberDomain.REAL, trace) {
            data.addConstraints(trace)
            val status = checkSat()
            check(status == LBool.SAT) { "Cannot check ${target.label}'s uniqueness: SMT returned $status" }
            val (xValue, yValue) = intValues(target.toSymbol("_x"), target.toSymbol("_y"))
            "$xValue,$yValue"
        }
    }
}
