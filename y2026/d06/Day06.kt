package y2026.d06

import aoc.Puzzle
import aoc.PuzzlePart
import aoc.TraceSink

class Day06(
    private val part2Anchors: Map<Int, Pair<Int, Int>> = mapOf(
        1 to (47 to 30),
        2 to (29 to 59),
        3 to (56 to 35),
    ),
    private val part2TargetId: Int = 2026,
    trace: TraceSink = TraceSink.NONE,
) : Puzzle {
    override val part1: PuzzlePart<Map<Int, Node>> = Day06Part1(trace)
    override val part2: PuzzlePart<Map<Int, Node>> = Day06Part2(part1, part2Anchors, part2TargetId, trace)
}

data class Node(val id: Int, val neighbours: MutableSet<Int>)
