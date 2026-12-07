package y2026.d06

import aoc.PuzzlePart
import aoc.lib.Orientation
import aoc.lib.bfsShortestPath

internal class Day06Part2(
    private val part1: PuzzlePart<Map<Int, Node>>,
    private val part2Anchors: Map<Int, Pair<Int, Int>>,
    private val part2TargetId: Int,
) : PuzzlePart<Map<Int, Node>> {
    override fun parse(input: String): Map<Int, Node> = part1.parse(input)

    override fun solve(data: Map<Int, Node>): Any {
        val grid = mapToGrid(data)
        val orientFunc = Orientation.getTransformFor(grid)

        val anchors = part2Anchors.map { it.value }
        val localAnchors = part2Anchors.keys.map { grid.coodsOf(it) }
        val targetLocalCoods = grid.coodsOf(part2TargetId)

        for (orientation in Orientation.entries) {
            val orientedAnchors = localAnchors.map { orientFunc(it, orientation) }

            val offset = getMatchingOffset(orientedAnchors, anchors)
            if (offset != null) {
                val targetCoods = orientFunc(targetLocalCoods, orientation) + offset
                return "${targetCoods.first},${targetCoods.second}"
            }
        }

        throw IllegalStateException("No orientation matches the anchors!")
    }

    private fun List<List<Node>>.coodsOf(id: Int): Pair<Int, Int> {
        for ((rowIdx, row) in this.withIndex()) {
            for ((colIdx, node) in row.withIndex()) {
                if (node.id == id)
                    return Pair(colIdx, rowIdx)
            }
        }
        throw IllegalStateException("No coods of id $id in grid")
    }

    private fun getMatchingOffset(localAnchors: List<Pair<Int, Int>>, anchors: List<Pair<Int, Int>>): Pair<Int, Int>? {
        val offset = anchors[0] - localAnchors[0]
        if (localAnchors
                .map { it + offset }
                .zip(anchors)
                .all { (a, b) -> a == b }
        )
            return offset
        return null
    }

    private operator fun Pair<Int, Int>.minus(other: Pair<Int, Int>): Pair<Int, Int> {
        return Pair(this.first - other.first, this.second - other.second)
    }

    private operator fun Pair<Int, Int>.plus(other: Pair<Int, Int>): Pair<Int, Int> {
        return Pair(this.first + other.first, this.second + other.second)
    }

    private fun mapToGrid(nodes: Map<Int, Node>): List<List<Node>> {
        val grid = mutableListOf<List<Node>>()
        val visited = mutableSetOf<Int>()
        var row = getFirstRow(nodes)
        while (row.isNotEmpty()) {
            grid.add(row)
            visited.addAll(row.map { it.id })
            row = getNextRow(nodes, visited, row)
        }
        return grid
    }

    private fun getFirstRow(nodes: Map<Int, Node>): List<Node> {
        fun getPath(node1: Node, node2: Node): List<Node> {
            return checkNotNull(
                bfsShortestPath(
                    node1,
                    { node -> node.neighbours.map { nodes.getValue(it) }.asIterable() },
                    { node -> node.id == node2.id })
            )
                .toList()
        }

        val corners = nodes.values.filter { it.neighbours.size == 2 }
        val path1 = getPath(corners[0], corners[1])
        val path2 = getPath(corners[0], corners[2])
        return minOf(path1, path2, compareBy { it.size })
    }

    private fun getNextRow(nodes: Map<Int, Node>, visited: Set<Int>, row: List<Node>): List<Node> {
        return row
            .flatMap { it.neighbours.filter { id -> !visited.contains(id) } }
            .map { nodes.getValue(it) }
    }
}
