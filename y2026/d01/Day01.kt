package y2026.d01

import aoc.TypedPuzzle
import kotlin.collections.groupingBy

class Day01 : TypedPuzzle<List<Int>, List<Int>> {
    override fun parse1(input: String): List<Int> {
        return input
            .trim()
            .split('\n')
            .map { it.toInt() }
            .toList()
    }

    override fun part1(data: List<Int>): Int {
        return data.groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .also { print(it) }
            .take(3)
            .map { it.key }
            .reduce { acc, i -> acc * i }
    }

    override fun parse2(input: String): List<Int> {
        return parse1(input)
    }

    override fun part2(data: List<Int>): Any {
        return data.groupingBy { it }
            .eachCount()
            .entries
            .sortedBy { it.value }
            .also { print(it) }
            .take(3)
            .map { it.key }
            .reduce { acc, i -> acc * i }
    }


}
