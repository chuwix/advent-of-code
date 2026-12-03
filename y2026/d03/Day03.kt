package y2026.d03

import aoc.Puzzle
import aoc.PuzzlePart
import kotlin.math.min

class Day03 : Puzzle {
    override val part1 = object : PuzzlePart<Array<BooleanArray>> {
        override fun parse(input: String): Array<BooleanArray> =
            input
                .trim()
                .lineSequence()
                .map { line ->
                    line
                        .trimEnd()
                        .map { it == '#' }
                        .toBooleanArray()
                }
                .toList()
                .toTypedArray()


        override fun solve(data: Array<BooleanArray>): Any {
            return data
                .positions()
                .sumOf { countSquares(data, it) }
        }


    }

    override val part2 = object : PuzzlePart<Array<BooleanArray>> {
        override fun parse(input: String): Array<BooleanArray> = part1.parse(input)

        override fun solve(data: Array<BooleanArray>): Any {
            return data
                .positions()
                .sumOf { countSquares(data, it, rotations = true) }
        }
    }


    private data class Position(val l: Int, val c: Int)

    private fun Array<BooleanArray>.positions(): Sequence<Position> = sequence {
        val data = this@positions
        for (l in 0 until data.lastIndex) {
            val line = data[l]

            for (c in 0 until line.lastIndex) {
                yield(Position(l, c))
            }
        }
    }

    private fun countSquares(data: Array<BooleanArray>, pos: Position, rotations: Boolean = false): Int {
        if (!rotations && !data[pos.l][pos.c])
            return 0

        var total = 0
        val line = data[pos.l]
        for (size in 1..min(data.lastIndex - pos.l, line.lastIndex - pos.c)) {
            if (!rotations) {
                if (isSquare(data, pos, size))
                    total++
                continue
            }

            for (rotation in 0..<size) {
                if (isSquare(data, pos, size, rotation))
                    total++
            }
        }

        return total
    }

    private fun isSquare(data: Array<BooleanArray>, pos: Position, size: Int): Boolean {
        return data[pos.l][pos.c]
                && data[pos.l][pos.c + size]
                && data[pos.l + size][pos.c + size]
                && data[pos.l + size][pos.c]
    }

    private fun isSquare(data: Array<BooleanArray>, pos: Position, size: Int, rotation: Int): Boolean {
        return data[pos.l][pos.c + rotation]
                && data[pos.l + rotation][pos.c + size]
                && data[pos.l + size][pos.c + size - rotation]
                && data[pos.l + size - rotation][pos.c]
    }


}
