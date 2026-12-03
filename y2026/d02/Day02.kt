package y2026.d02

import aoc.Puzzle
import aoc.PuzzlePart

class Day02 : Puzzle {
    val colors = arrayOf('r', 'o', 'y', 'g', 'b', 'v')
    val ids = mapOf('r' to 0, 'o' to 1, 'y' to 2, 'g' to 3, 'b' to 4, 'v' to 5)

    override val part1 = object : PuzzlePart<String> {
        override fun parse(input: String): String = input.trimEnd()
        override fun solve(data: String): Any {
            var idx = 0

            return data.sumOf {
                val dist = getDist(colors[idx], it)
                idx = ids[it]!!
                dist
            }
        }
    }

    override val part2 = object : PuzzlePart<String> {
        override fun parse(input: String): String = input.trimEnd()

        override fun solve(data: String): Any {
            var counts = mutableMapOf<Char, Int>()
            data.forEach { counts[it] = counts.getOrDefault(it, 0) + 1 }
            var possible = counts.keys.toMutableSet()
            var bestDists = getNextBestMapping()

            var pos = 'r'
            var total = 0
            while (possible.isNotEmpty()) {
                total += colors.size * counts[pos]!!

                possible.remove(pos)
                val nextBest = bestDists[pos]!!.firstOrNull { it in possible }
                if (nextBest != null) {
                    total += getDist(pos, nextBest)
                    counts[nextBest] = counts[nextBest]!! - 1
                    pos = nextBest
                }
            }

            return total
        }

        private fun getNextBestMapping(): Map<Char, List<Char>> {
            var res = mutableMapOf<Char, List<Char>>()

            for (color in colors) {
                res[color] = ids.keys
                    .sortedByDescending { getDist(color, it) }
                    .toList()
            }
            return res
        }
    }

    private fun getDist(from: Char, to: Char): Int {
        val fromIdx = ids[from]!!
        val toIdx = ids[to]!!

        if (toIdx <= fromIdx)
            return toIdx - fromIdx + colors.size
        return toIdx - fromIdx
    }
}
