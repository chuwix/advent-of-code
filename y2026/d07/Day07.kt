package y2026.d07

import aoc.Puzzle
import aoc.PuzzlePart

class Day07 : Puzzle {
    override val part1 = object : PuzzlePart<Map<Label, Instruction>> {
        override fun parse(input: String): Map<Label, Instruction> {
            return input
                .trim()
                .splitToSequence('\n')
                .associate { line -> Instruction.parseLine(line) }
        }

        override fun solve(data: Map<Label, Instruction>): Any {
            return data
                .evaluate(Label("SHOVEL"))
                .run { "$first,$second" }
        }
    }

    override val part2 = object : PuzzlePart<Map<Label, Instruction>> {
        override fun parse(input: String): Map<Label, Instruction> = part1.parse(input)
        override fun solve(data: Map<Label, Instruction>): Any {
            return data
                .evaluate(Label("X"))
                .run { "$first,$second" }
        }
    }
}

@JvmInline
value class Label(val label: String)

sealed class Instruction {
    companion object {
        fun parseLine(input: String): Pair<Label, Instruction> {
            return Position.parseLine(input)
                ?: Offset.parseLine(input)
                ?: Between.parseLine(input)
                ?: throw IllegalStateException("No $Instruction matched for '$input'")
        }
    }

    abstract val baseLabel: Label
    abstract fun evaluate(instructions: Map<Label, Instruction>): Pair<Int, Int>
}

data class Position(override val baseLabel: Label, val position: Pair<Int, Int>) : Instruction() {
    companion object {
        private val regex: Regex = Regex("""(\w+) is at (\d+),(\d+)""")

        fun parseLine(input: String): Pair<Label, Instruction>? = regex.find(input)?.let {
            val (label, x, y) = it.destructured
            val baseLabel = Label(label)
            Pair(baseLabel, Position(baseLabel, Pair(x.toInt(), y.toInt())))
        }
    }

    override fun evaluate(instructions: Map<Label, Instruction>): Pair<Int, Int> {
        return position
    }
}

data class Offset(override val baseLabel: Label, val offset: Pair<Int, Int>, val relativeTo: Label) : Instruction() {
    companion object {
        private val regex: Regex = Regex("""(\w+) is ([+-]\d+),([+-]\d+) from (\w+)""")

        fun parseLine(input: String): Pair<Label, Instruction>? = regex.find(input)?.let {
            val (label, dx, dy, relativeTo) = it.destructured
            val baseLabel = Label(label)
            Pair(baseLabel, Offset(baseLabel, Pair(dx.toInt(), dy.toInt()), Label(relativeTo)))
        }
    }

    override fun evaluate(instructions: Map<Label, Instruction>): Pair<Int, Int> {
        return instructions.evaluate(relativeTo) + offset
    }
}

data class Between(override val baseLabel: Label, val label1: Label, val label2: Label) : Instruction() {
    companion object {
        private val regex: Regex = Regex("""(\w+) is between (\w+) and (\w+)""")

        fun parseLine(input: String): Pair<Label, Instruction>? = regex.find(input)?.let {
            val (label, label1, label2) = it.destructured
            val baseLabel = Label(label)
            Pair(baseLabel, Between(baseLabel, Label(label1), Label(label2)))
        }
    }

    override fun evaluate(instructions: Map<Label, Instruction>): Pair<Int, Int> {
        return (instructions.evaluate(label1) + instructions.evaluate(label2)) / 2
    }
}


fun Map<Label, Instruction>.evaluate(label: Label): Pair<Int, Int> {
    return getValue(label).evaluate(this)
}

private operator fun Pair<Int, Int>.plus(offset: Pair<Int, Int>): Pair<Int, Int> {
    return Pair(this.first + offset.first, this.second + offset.second)
}

private operator fun Pair<Int, Int>.div(num: Int): Pair<Int, Int> {
    return Pair(this.first / num, this.second / num)
}
