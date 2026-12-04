package y2026.d04

import aoc.Puzzle
import aoc.PuzzlePart
import kotlin.math.sqrt

class Day04 : Puzzle {
    override val part1 = object : PuzzlePart<List<List<Char?>>> {
        override fun parse(input: String): List<List<Char?>> =
            input
                .trim()
                .lines()
                .map { line ->
                    line.map { if (it == '?') null else it }
                }

        override fun solve(data: List<List<Char?>>): Any {
            return data
                .map { inferInstructions(it) }
                .sumOf { it.length }
        }
    }

    override val part2 = object : PuzzlePart<List<Char?>> {
        override fun parse(input: String): List<Char?> = input
            .lines()
            .flatMap { line ->
                line
                    .trim()
                    .map { if (it == '?') null else it }
            }

        override fun solve(data: List<Char?>): Any =
            inferInstructions(data).length
    }


    fun inferInstructions(data: List<Char?>): String {
        return 1.rangeTo(data.size)
            .firstNotNullOf { tryConstructInstructions(data, it) }
    }

    private fun tryConstructInstructions(data: List<Char?>, instructionCount: Int): String? {
        var instructions = Array<Char?>(instructionCount) { null }

        for ((idx, c) in data.withIndex()) {
            val targetIdx = idx % instructions.size

            when (instructions[targetIdx]) {
                null -> instructions[targetIdx] = c
                c -> continue
                else if (c != null) -> return null
            }
        }

        return instructions
            .map { it ?: 'r' }
            .joinToString("")
    }
}
