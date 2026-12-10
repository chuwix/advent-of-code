package y2026.d07

import aoc.Puzzle
import aoc.PuzzlePart

class Day07 : Puzzle {
    override val part1 = object : PuzzlePart<Instructions> {
        override fun parse(input: String): Instructions {
            return input
                .trim()
                .splitToSequence('\n')
                .map { Instruction.parse(it) }
                .let { instructions ->
                    buildMap {
                        instructions.forEach {
                            getOrPut(it.baseLabel) { mutableListOf() }
                                .add(it)
                        }
                    }
                }
                .run { Instructions(this) }
        }

        override fun solve(data: Instructions): Any {
            return data
                .evaluate(Label("SHOVEL"))
                .run { "$first,$second" }
        }
    }

    override val part2 = object : PuzzlePart<Instructions> {
        override fun parse(input: String): Instructions = part1.parse(input)

        override fun solve(data: Instructions): Any {
            return data
                .evaluate(Label("X"))
                .run { "$first,$second" }
        }
    }
}

@JvmInline
value class Label(val label: String)

class Instructions(val rules: Map<Label, MutableList<Instruction>>) {
    companion object ReverseMaps {
        val reverse: MutableMap<Any, Map<Label, Instruction>> = mutableMapOf()
    }

    fun evaluate(label: Label): Pair<Int, Int> {
        return rules.getOrElse(label) { deduce(label) }
            .evaluate(this)
    }

    fun deduce(label: Label): Position {
        return this.reverseMap[label].deduce(this, label)
    }

    private val Instructions.reverseMap: Map<Label, Instruction>
        get() {
            return reverse.getOrPut(this) {
                buildMap {
                    values.forEach {
                        when (it) {
                            is Position -> {}
                            is Offset -> put(it.relativeTo, it)
                            is Between -> {
                                put(it.label1, it)
                                put(it.label2, it)
                            }
                        }
                    }
                }
            }
        }

}

sealed class Instruction {
    companion object {
        fun parse(input: String): Instruction {
            return Position.parse(input)
                ?: Offset.parse(input)
                ?: Between.parse(input)
                ?: throw IllegalStateException("No $Instruction matched for '$input'")
        }
    }

    abstract val baseLabel: Label
    abstract fun evaluate(instructions: Map<Label, Instruction>): Pair<Int, Int>
    abstract fun deduce(instructions: Map<Label, Instruction>, openLabel: Label): Pair<Int, Int>
}

data class Position(override val baseLabel: Label, val position: Pair<Int, Int>) : Instruction() {
    companion object {
        private val regex: Regex = Regex("""(\w+) is at (\d+),(\d+)""")

        fun parse(input: String): Instruction? = regex.find(input)?.let {
            val (label, x, y) = it.destructured
            Position(Label(label), Pair(x.toInt(), y.toInt()))
        }
    }

    override fun evaluate(instructions: Map<Label, Instruction>): Pair<Int, Int> {
        return position
    }

    override fun deduce(instructions: Map<Label, Instruction>, openLabel: Label): Pair<Int, Int> {
        throw IllegalStateException("Nothing to deduce in Position; asked for $openLabel")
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

    override fun evaluate(instructions: Map<Label, Instruction>): Pair<Int, Int> {
        return instructions.evaluate(relativeTo) + offset
    }

    override fun deduce(instructions: Map<Label, Instruction>, openLabel: Label): Pair<Int, Int> {
        check(relativeTo == openLabel)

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

    override fun evaluate(instructions: Map<Label, Instruction>): Pair<Int, Int> {
        return (instructions.evaluate(label1) + instructions.evaluate(label2)) / 2
    }

    override fun deduce(instructions: Map<Label, Instruction>, openLabel: Label): Pair<Int, Int> {
        check(label1 == openLabel || label2 == openLabel)

    }
}


private operator fun Pair<Int, Int>.plus(offset: Pair<Int, Int>): Pair<Int, Int> {
    return Pair(this.first + offset.first, this.second + offset.second)
}

private operator fun Pair<Int, Int>.div(num: Int): Pair<Int, Int> {
    return Pair(this.first / num, this.second / num)
}

