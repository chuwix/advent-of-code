package y2026.d06

import aoc.Puzzle
import aoc.PuzzlePart
import aoc.lib.bfsShortestPath
import aoc.lib.transpose
import java.util.*
import kotlin.comparisons.compareBy

class Day06(
    private val part2Anchors: Map<Int, Pair<Int, Int>>? = mapOf(
        1 to (47 to 30),
        2 to (29 to 59),
        3 to (56 to 35),
    ),
    private val part2TargetId: Int = 2026,
) : Puzzle {
    override val part1 = object : PuzzlePart<Map<Int, Node>> {
        override fun parse(input: String): Map<Int, Node> {
            val nodes = input
                .trim()
                .lineSequence()
                .map { parseLine(it) }
                .associateBy { it.id }
                .toMutableMap()

            for ((id, neighbors) in nodes.values.toList()) {
                for (neighborId in neighbors) {
                    val neighbor = nodes.getOrPut(neighborId) { Node(neighborId, mutableSetOf()) }
                    neighbor.neighbours.add(id)
                }
            }
            return nodes
        }

        fun parseLine(line: String): Node {
            val parts = line.split('-')
            val id = parts[0].toInt()
            val connections = parts[1]
                .split(',')
                .map { it.toInt() }
                .toMutableSet()
            return Node(id, connections)
        }

        override fun solve(data: Map<Int, Node>): Any {
            val byScore = data.values.toSortedSet(compareBy<Node> { it.neighbours.size }.thenBy { it.id })

            while (byScore.size > 1) {
                removeMinimal(data, byScore)
            }

            return byScore.last().id
        }

        private fun removeMinimal(nodes: Map<Int, Node>, scores: SortedSet<Node>) {
            val minNodes = scores.takeWhile { it.neighbours.size < 4 }.toSet()
            scores.removeAll(minNodes)

            for (minNode in minNodes) {
                for (neighbour in minNode.neighbours.map { nodes.getValue(it) }) {
                    if (scores.remove(neighbour)) {
                        neighbour.neighbours.remove(minNode.id)
                        scores.add(neighbour)
                    }
                }
            }
        }
    }

    override val part2 = object : PuzzlePart<Map<Int, Node>> {
        override fun parse(input: String): Map<Int, Node> = part1.parse(input)

        override fun solve(data: Map<Int, Node>): Any {
            checkNotNull(part2Anchors)
            val grid = mapToGrid(data)

            var localAnchors = part2Anchors.keys.map { getCoodsOfId(grid, it) }
            val targetLocalCoods = getCoodsOfId(grid, part2TargetId)

            val offset = getMatchingOffset(grid, localAnchors, part2Anchors.map { it.value })
            if (offset != null) {
                return "${targetLocalCoods.first + offset.first},${targetLocalCoods.second + offset.second}"
            }

            return 0
        }

        private fun getCoodsOfId(grid: List<List<Node>>, id: Int): Pair<Int, Int> {
            val row = grid.indexOfFirst { it.any { node -> node.id == id } }
            val col = grid[row].indexOfFirst { it.id == id }
            return Pair(col, row)
        }

        private fun matchesCood(grid: List<List<Node>>, id: Int, coods: Pair<Int, Int>): Boolean {
            return grid[coods.second][coods.first].id == id
        }

        private fun getMatchingOffset(grid: List<List<Node>>, localAnchors: List<Pair<Int, Int>>, anchors: List<Pair<Int, Int>>): Pair<Int, Int>? {
            return anchors.minOf { it.first } to anchors.minOf { it.second }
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

            val corners = nodes.values.filter { it.neighbours.size == 2 }.toList()
            val path1 = getPath(corners[0], corners[1])
            val path2 = getPath(corners[0], corners[2])
            return minOf(path1, path2, compareBy { it.size })
        }

        private fun getNextRow(nodes: Map<Int, Node>, visited: Set<Int>, row: List<Node>): List<Node> {
            return row
                .flatMap { it.neighbours.filter { id -> !visited.contains(id) } }
                .map { nodes.getValue(it) }
                .toList()
        }
    }
}

data class Node(val id: Int, val neighbours: MutableSet<Int>)
