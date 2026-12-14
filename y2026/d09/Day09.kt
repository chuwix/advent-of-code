package y2026.d09

import aoc.Puzzle
import aoc.PuzzlePart
import aoc.TraceSink
import y2026.d09.Tile.Corner7
import y2026.d09.Tile.CornerF
import y2026.d09.Tile.CornerJ
import y2026.d09.Tile.CornerL
import y2026.d09.Tile.Damaged
import y2026.d09.Tile.Horizontal
import y2026.d09.Tile.Obstruction
import y2026.d09.Tile.Vertical

class Day09(private val trace: TraceSink = TraceSink.NONE) : Puzzle {
    override val part1 = object : PuzzlePart<Grid> {
        override fun parse(input: String): Grid =
            input.trim()
                .lineSequence()
                .map { Grid.parseLine(it) }
                .toMutableList()
                .let { Grid(it) }

        override fun solve(data: Grid): Any {
            do {
                val repaired = data.doRepairs()
            } while (repaired.isNotEmpty())

            return data.getRepairTime()
        }
    }

    override val part2 = object : PuzzlePart<String> {
        override fun parse(input: String): String = TODO("Parse part 2 input")
        override fun solve(data: String): Any = TODO("Implement part 2")
    }
}

enum class Tile {
    Damaged,
    Obstruction,
    Vertical,
    Horizontal,
    CornerF,
    Corner7,
    CornerL,
    CornerJ;

    companion object {
        val placeable: List<Tile> = listOf(Vertical, Horizontal, CornerF, Corner7, CornerL, CornerJ)

        fun fromChar(c: Char): Tile = when (c) {
            '.' -> Damaged
            '#' -> Obstruction
            '|' -> Vertical
            '-' -> Horizontal
            'F' -> CornerF
            '7' -> Corner7
            'L' -> CornerL
            'J' -> CornerJ
            else -> throw IllegalArgumentException("Input $c not recognized as a Tile")
        }
    }
}

class Grid(private val data: MutableList<MutableList<Tile>>) {
    fun doRepairs(): List<Pair<Int, Int>> =
        buildList {
            for ((j, row) in data.withIndex()) {
                for ((i, tile) in row.withIndex()) {
                    if (tryRepair(i, j)) {
                        add(i to j)
                    }
                }
            }
        }

    fun tryRepair(i: Int, j: Int): Boolean {
        if (data[j][i] != Damaged) return false

        for (t in Tile.placeable) {
            if (fits(i, j, t)) {
                data[j][i] = t
                return true
            }
        }
        return false
    }

    private fun fits(i: Int, j: Int, t: Tile): Boolean =
        when(data[j][i]){
            Vertical ->
            Horizontal ->
            CornerF ->
            Corner7 ->
            CornerL ->
            CornerJ ->
        }



    fun getRepairTime(): Long {

    }

    companion object {
        fun parseLine(line: String): MutableList<Tile> =
            line.map { Tile.fromChar(it) }.toMutableList()
    }

}