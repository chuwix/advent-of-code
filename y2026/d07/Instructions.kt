package y2026.d07

import aoc.TraceSink
import aoc.lib.smt.SmtScope
import de.uni_freiburg.informatik.ultimate.logic.Term

@JvmInline
value class Label(val label: String) {
    context(smt: SmtScope)
    fun toSymbol(suffix: String? = null): Term = smt.numberConst(label + suffix)
}

class Instructions(val rules: Map<Label, List<Instruction>>) {
    companion object {
        fun parse(input: String): Instructions = input
            .trim()
            .splitToSequence('\n')
            .map { Instruction.parse(it) }
            .groupBy { it.baseLabel }
            .run { Instructions(this) }
    }

    context(smt: SmtScope)
    fun addConstraints(trace: TraceSink = TraceSink.NONE) {
        rules.values
            .flatten()
            .forEachIndexed { index, instruction ->
                trace.emit("smt-rule") { mapOf("id" to index) }
                instruction.addConstraints()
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

    context(smt: SmtScope)
    abstract fun addConstraints()
}

data class Position(override val baseLabel: Label, val position: Pair<Int, Int>) : Instruction() {
    companion object {
        private val regex: Regex = Regex("""(\w+) is at (\d+),(\d+)""")

        fun parse(input: String): Instruction? = regex.find(input)?.let {
            val (label, x, y) = it.destructured
            Position(Label(label), Pair(x.toInt(), y.toInt()))
        }
    }

    context(smt: SmtScope)
    override fun addConstraints() = with(smt) {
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

    context(smt: SmtScope)
    override fun addConstraints() = with(smt) {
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

    context(smt: SmtScope)
    override fun addConstraints() = with(smt) {
        add(int(2) * baseLabel.toSymbol("_x") eq (label1.toSymbol("_x") + label2.toSymbol("_x")))
        add(int(2) * baseLabel.toSymbol("_y") eq (label1.toSymbol("_y") + label2.toSymbol("_y")))
    }
}
