package y2026.d07

import aoc.Puzzle
import aoc.PuzzlePart
import aoc.TraceSink

class Day07(private val trace: TraceSink = TraceSink.NONE) : Puzzle {
    override val part1 = object : PuzzlePart<Instructions> {
        override fun parse(input: String): Instructions {
            return input
                .trim()
                .splitToSequence('\n')
                .flatMap { Instruction.parse(it) }
                .groupBy { it.baseLabel }
                .run { Instructions(this, trace) }
        }

        override fun solve(data: Instructions): Any {
            data.observeGraph("SHOVEL")
            return data
                .evaluate(Label("SHOVEL"))
                ?.run { "$first,$second" }
                ?: throw IllegalStateException("No label found")
        }
    }

    override val part2 = object : PuzzlePart<Instructions> {
        override fun parse(input: String): Instructions = part1.parse(input)

        override fun solve(data: Instructions): Any {
            data.observeGraph("X")
            return data
                .evaluate(Label("X"))
                ?.run { "$first,$second" }
                ?: throw IllegalStateException("No label found")
        }
    }
}

@JvmInline
value class Label(val label: String)

class Instructions(val rules: Map<Label, List<Instruction>>, private val trace: TraceSink = TraceSink.NONE) {
    val mapped: MutableMap<Label, Pair<Int, Int>?> = mutableMapOf()

    fun evaluate(label: Label): Pair<Int, Int>? {
        trace.emit("evaluation-enter") { mapOf("label" to label.label) }
        if (mapped.containsKey(label)) {
            trace.emit("evaluation-cache") {
                mapOf("label" to label.label, "position" to mapped[label]?.let { listOf(it.first, it.second) })
            }
            return mapped[label]
        }

        mapped[label] = null
        val position = rules
            .getValue(label)
            .firstNotNullOfOrNull {
                trace.emit("evaluation-rule") { mapOf("label" to label.label, "rule" to it.observation()) }
                it.evaluate(this)
            }
        if (position == null) {
            mapped.remove(label)
        } else {
            mapped[label] = position
        }
        trace.emit("evaluation-result") {
            mapOf("label" to label.label, "position" to position?.let { listOf(it.first, it.second) })
        }
        return position
    }

    fun observeGraph(target: String) {
        trace.emit("dependencies") {
            mapOf("target" to target, "rules" to rules.values.flatten().map { it.observation() })
        }
    }
}

sealed class Instruction {
    companion object {
        fun parse(input: String): List<Instruction> {
            return Position.parse(input)
                ?: Offset.parse(input)
                ?: Between.parse(input)
                ?: throw IllegalStateException("No $Instruction matched for '$input'")
        }
    }

    abstract val baseLabel: Label
    abstract fun evaluate(instructions: Instructions): Pair<Int, Int>?
}

data class Position(override val baseLabel: Label, val position: Pair<Int, Int>) : Instruction() {
    companion object {
        private val regex: Regex = Regex("""(\w+) is at (\d+),(\d+)""")

        fun parse(input: String): List<Instruction>? = regex.find(input)?.let {
            val (label, x, y) = it.destructured
            buildList {
                add(Position(Label(label), Pair(x.toInt(), y.toInt())))
            }
        }
    }

    override fun evaluate(instructions: Instructions): Pair<Int, Int> {
        return position
    }
}

data class Offset(override val baseLabel: Label, val offset: Pair<Int, Int>, val relativeTo: Label) : Instruction() {
    companion object {
        private val regex: Regex = Regex("""(\w+) is ([+-]\d+),([+-]\d+) from (\w+)""")

        fun parse(input: String): List<Instruction>? = regex.find(input)?.let {
            val (label, dx, dy, relativeTo) = it.destructured
            val instruction = Offset(Label(label), Pair(dx.toInt(), dy.toInt()), Label(relativeTo))
            buildList {
                add(instruction)
                add(Offset(instruction.relativeTo, -instruction.offset, instruction.baseLabel))
            }
        }
    }

    override fun evaluate(instructions: Instructions): Pair<Int, Int>? {
        return instructions.evaluate(relativeTo)?.let { it + offset }
    }
}

data class Between(override val baseLabel: Label, val label1: Label, val label2: Label) : Instruction() {
    companion object {
        private val regex: Regex = Regex("""(\w+) is between (\w+) and (\w+)""")

        fun parse(input: String): List<Instruction>? = regex.find(input)?.let {
            val (label, label1, label2) = it.destructured
            buildList {
                add(Between(Label(label), Label(label1), Label(label2)))
            }
        }
    }

    override fun evaluate(instructions: Instructions): Pair<Int, Int>? {
        val i1 = instructions.evaluate(label1) ?: return null
        val i2 = instructions.evaluate(label2) ?: return null
        return (i1 + i2) / 2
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
