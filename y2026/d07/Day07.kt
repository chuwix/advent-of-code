package y2026.d07

import aoc.Puzzle
import aoc.PuzzlePart
import aoc.TraceSink
import aoc.lib.smt.NumberDomain
import aoc.lib.smt.SmtScope
import aoc.lib.smt.smt
import de.uni_freiburg.informatik.ultimate.logic.Script.LBool
import de.uni_freiburg.informatik.ultimate.logic.Term

class Day07(private val trace: TraceSink = TraceSink.NONE) : Puzzle {
    override val part1 = object : PuzzlePart<Instructions> {
        override fun parse(input: String): Instructions {
            return input
                .trim()
                .splitToSequence('\n')
                .map { Instruction.parse(it) }
                .groupBy { it.baseLabel }
                .run { Instructions(this, trace) }
        }

        override fun solve(data: Instructions): Any {
            data.observeGraph("SHOVEL")
            return data
                .evaluate(Label("SHOVEL"))
                .run { "$first,$second" }
        }
    }

    override val part2 = object : PuzzlePart<Instructions> {
        override fun parse(input: String): Instructions = part1.parse(input)

        override fun solve(data: Instructions): Any {
            return smt(NumberDomain.REAL) {
                data.evaluateCheats()
                val target = Label("X")
                val status = solver.checkSat()
                check(status == LBool.SAT) { "Cannot check X's uniqueness: SMT returned $status" }
                val (xValue, yValue) = intValues(target.toSymbol("_x"), target.toSymbol("_y"))

//                data.observeGraph("X")
//                data.evaluate(target).run { "$first,$second" }
                "$xValue,$yValue"
            }
        }
    }
}

@JvmInline
value class Label(val label: String) {
    context(smt: SmtScope)
    fun toSymbol(suffix: String? = null): Term = smt.numberConst(label + suffix)
}

class Instructions(val rules: Map<Label, List<Instruction>>, private val trace: TraceSink = TraceSink.NONE) {
    fun evaluate(label: Label): Pair<Int, Int> {
        context(mutableMapOf<Label, Pair<Int, Int>>(), trace) {
            return evaluateInternal(label)
        }
    }

    context(smt: SmtScope)
    fun evaluateCheats() {
        rules.values
            .flatten()
            .forEach { it.evaluateCheat() }
    }

    companion object {
        context(instructions: Instructions, mapped: MutableMap<Label, Pair<Int, Int>>, trace: TraceSink)
        fun evaluateInternal(label: Label): Pair<Int, Int> =
            traceEvaluation(label) {
                instructions.rules
                    .getValue(label)
                    .firstNotNullOf {
                        emit("evaluation-rule") { mapOf("label" to label.label, "rule" to it.observation()) }
                        it.evaluate()
                    }
            }
    }

    fun observeGraph(target: String) {
        trace.emit("dependencies") {
            mapOf("target" to target, "rules" to rules.values.flatten().map { it.observation() })
        }
    }
}

sealed class Instruction {
    companion object {
        fun parse(input: String): Instruction =
            Position.parse(input)
                ?: Offset.parse(input)
                ?: Between.parse(input)
                ?: throw IllegalStateException("No $Instruction matched for '$input'")
    }

    abstract val baseLabel: Label

    context(instructions: Instructions, mapped: MutableMap<Label, Pair<Int, Int>>, trace: TraceSink)
    abstract fun evaluate(): Pair<Int, Int>

    context(smt: SmtScope)
    abstract fun evaluateCheat()
}

data class Position(override val baseLabel: Label, val position: Pair<Int, Int>) : Instruction() {
    companion object {
        private val regex: Regex = Regex("""(\w+) is at (\d+),(\d+)""")

        fun parse(input: String): Instruction? = regex.find(input)?.let {
            val (label, x, y) = it.destructured
            Position(Label(label), Pair(x.toInt(), y.toInt()))
        }
    }

    context(instructions: Instructions, mapped: MutableMap<Label, Pair<Int, Int>>, trace: TraceSink)
    override fun evaluate(): Pair<Int, Int> {
        return position
    }

    context(smt: SmtScope)
    override fun evaluateCheat() = with(smt) {
        add(baseLabel.toSymbol("_x") eq int(position.first))
        add(baseLabel.toSymbol("_y") eq int(position.second))
    }
}

data class Offset(override val baseLabel: Label, val offset: Pair<Int, Int>, val relativeTo: Label) : Instruction() {
    companion object {
        private val regex: Regex = Regex("""(\w+) is ([+-]\d+),([+-]\d+) from (\w+)""")

        fun parse(input: String): Instruction? = regex.find(input)?.let {
            val (label, dx, dy, relativeTo) = it.destructured
            Offset(Label(label), Pair(dx.toInt(), dy.toInt()), Label(relativeTo))
        }
    }

    context(instructions: Instructions, mapped: MutableMap<Label, Pair<Int, Int>>, trace: TraceSink)
    override fun evaluate(): Pair<Int, Int> {
        return Instructions.evaluateInternal(relativeTo) + offset
    }

    context(smt: SmtScope)
    override fun evaluateCheat() = with(smt) {
        add(baseLabel.toSymbol("_x") eq relativeTo.toSymbol("_x") + int(offset.first))
        add(baseLabel.toSymbol("_y") eq relativeTo.toSymbol("_y") + int(offset.second))
    }
}

data class Between(override val baseLabel: Label, val label1: Label, val label2: Label) : Instruction() {
    companion object {
        private val regex: Regex = Regex("""(\w+) is between (\w+) and (\w+)""")

        fun parse(input: String): Instruction? = regex.find(input)?.let {
            val (label, label1, label2) = it.destructured
            Between(Label(label), Label(label1), Label(label2))
        }
    }

    context(instructions: Instructions, mapped: MutableMap<Label, Pair<Int, Int>>, trace: TraceSink)
    override fun evaluate(): Pair<Int, Int> {
        val i1 = Instructions.evaluateInternal(label1)
        val i2 = Instructions.evaluateInternal(label2)
        return (i1 + i2) / 2
    }

    context(smt: SmtScope)
    override fun evaluateCheat() = with(smt) {
        add(int(2) * baseLabel.toSymbol("_x") eq (label1.toSymbol("_x") + label2.toSymbol("_x")))
        add(int(2) * baseLabel.toSymbol("_y") eq (label1.toSymbol("_y") + label2.toSymbol("_y")))
    }
}

private operator fun Pair<Int, Int>.plus(offset: Pair<Int, Int>): Pair<Int, Int> {
    return Pair(this.first + offset.first, this.second + offset.second)
}

private operator fun Pair<Int, Int>.minus(offset: Pair<Int, Int>): Pair<Int, Int> {
    return Pair(this.first - offset.first, this.second - offset.second)
}

private operator fun Pair<Int, Int>.unaryMinus(): Pair<Int, Int> {
    return Pair(-this.first, -this.second)
}

private operator fun Pair<Int, Int>.div(num: Int): Pair<Int, Int> {
    return Pair(this.first / num, this.second / num)
}
