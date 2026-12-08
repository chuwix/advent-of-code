package y2026.d03

import aoc.Puzzle
import aoc.PuzzlePart
import aoc.TraceSink
import kotlin.math.min

class Day03(private val trace: TraceSink = TraceSink.NONE) : Puzzle {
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
            recordGrid(data, 1)
            return data
                .positions()
                .sumOf { countSquares(data, it) }
                .also { result -> trace.emit("complete") { mapOf("total" to result) } }
        }


    }

    override val part2 = object : PuzzlePart<Array<BooleanArray>> {
        override fun parse(input: String): Array<BooleanArray> = part1.parse(input)

        override fun solve(data: Array<BooleanArray>): Any {
            recordGrid(data, 2)
            return data
                .positions()
                .sumOf { countSquares(data, it, rotations = true) }
                .also { result -> trace.emit("complete") { mapOf("total" to result) } }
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
        return (data[pos.l][pos.c]
                && data[pos.l][pos.c + size]
                && data[pos.l + size][pos.c + size]
                && data[pos.l + size][pos.c]).also { accepted ->
            recordCandidate(data, pos, size, 0, accepted)
        }
    }

    private fun isSquare(data: Array<BooleanArray>, pos: Position, size: Int, rotation: Int): Boolean {
        return (data[pos.l][pos.c + rotation]
                && data[pos.l + rotation][pos.c + size]
                && data[pos.l + size][pos.c + size - rotation]
                && data[pos.l + size - rotation][pos.c]).also { accepted ->
            recordCandidate(data, pos, size, rotation, accepted)
        }
    }

    private fun recordGrid(data: Array<BooleanArray>, part: Int) {
        trace.emit("grid") { mapOf("part" to part, "cells" to data.map { it.toList() }) }
    }

    private fun recordCandidate(data: Array<BooleanArray>, pos: Position, size: Int, rotation: Int, accepted: Boolean) {
        trace.emit("candidate") {
            val corners = listOf(
                pos.l to pos.c + rotation,
                pos.l + rotation to pos.c + size,
                pos.l + size to pos.c + size - rotation,
                pos.l + size - rotation to pos.c,
            )
            mapOf("size" to size, "rotation" to rotation, "accepted" to accepted,
                "corners" to corners.map { (y, x) -> mapOf("x" to x, "y" to y, "occupied" to data.getOrNull(y)?.getOrNull(x)) })
        }
    }


}
