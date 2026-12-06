package y2026.d05

import aoc.Puzzle
import aoc.PuzzlePart
import aoc.lib.cartesianProduct
import aoc.lib.dfs
import y2026.d05.Operation.Companion.parseOperation

class Day05 : Puzzle {
    override val part1 = object : PuzzlePart<List<Operation>> {
        override fun parse(input: String): List<Operation> =
            input
                .trim()
                .split("\\s+".toRegex())
                .map { it.removeSurrounding("[", "]") }
                .map { it.parseOperation() }

        override fun solve(data: List<Operation>): Any {
            return (1..3)
                .map { cartesianProduct(data, it) }
                .flatMap {
                    it.map { it.fold(0) { acc, op -> op.apply(acc) } }
                }
                .distinct()
                .sum()
        }
    }

    override val part2 = object : PuzzlePart<List<Operation>> {
        override fun parse(input: String): List<Operation> = part1.parse(input)
        override fun solve(data: List<Operation>): Any {
            return dfs(0, getNextPathsGetter(data))
                .sum()
        }

        private fun getNextPathsGetter(data: List<Operation>): (Int) -> Iterable<Int> {
            return { current: Int ->
                data
                    .map { it.apply(current) }
                    .filter { it <= 9999 }
                    .asIterable()
            }
        }
    }
}

sealed interface Operation {
    data class Append(val num: Int) : Operation {
        override fun apply(state: Int): Int =
            (state.toString() + num).toInt()
    }

    data class Multiply(val num: Int) : Operation {
        override fun apply(state: Int): Int =
            state * num
    }

    data class Divide(val divisor: Int) : Operation {
        override fun apply(state: Int): Int =
            state / divisor
    }

    data class Replace(val from: Char, val to: Char) : Operation {
        override fun apply(state: Int): Int =
            state
                .toString()
                .replace(from, to)
                .toInt()
    }

    data object Oct : Operation {
        override fun apply(state: Int): Int =
            state
                .toString(8)
                .toInt()
    }

    data object Bksp : Operation {
        override fun apply(state: Int): Int =
            state
                .toString()
                .dropLast(1)
                .ifEmpty { "0" }
                .toInt()
    }

    fun apply(state: Int): Int

    companion object {
        fun String.parseOperation(): Operation = when {
            this == "oct" -> Oct
            this == "bksp" -> Bksp
            this.contains('*') -> Multiply(this.substring(1).toInt())
            this.contains('/') -> Divide(this.substring(1).toInt())
            this.contains("->") -> Replace(this[0], this[3])
            else -> Append(this.toInt())
        }
    }
}
