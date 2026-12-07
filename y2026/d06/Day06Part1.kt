package y2026.d06

import aoc.PuzzlePart
import java.util.*

internal class Day06Part1 : PuzzlePart<Map<Int, Node>> {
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

    private fun parseLine(line: String): Node {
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
