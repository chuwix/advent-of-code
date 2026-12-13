package y2026.d08

import aoc.Puzzle
import aoc.PuzzlePart
import aoc.TraceSink

private const val PART_2_OFFSET = 100_000_000_000_000L

class Day08(private val trace: TraceSink = TraceSink.NONE) : Puzzle {
    override val part1 = object : PuzzlePart<Config> {
        override fun parse(input: String): Config = Config.from(input)

        override fun solve(data: Config): Any {
            val startIndex = data.startIndex
            val endIndex = startIndex + data.length
            return pwdSteps(data)
                .first { it.length > endIndex }
                .substring(startIndex.toInt(), endIndex.toInt())
        }
    }

    override val part2 = object : PuzzlePart<Config> {
        override fun parse(input: String): Config {
            val config = Config.from(input)
            return config.copy(start = config.start + PART_2_OFFSET)
        }

        override fun solve(data: Config): Any {
            val window = windowContaining(data.seed.length, data.startIndex)
            val buffer = window.run {
                val source = pwdSteps(data).first { it.length >= step + step + data.length }
                val buffer = StringBuilder(step * 2 + 1)
                buffer.appendWindow(source, step)
                buffer.appendWindow(source, step + 1)
                buffer
            }
            val offsetInWindow = (data.startIndex - window.startIndex).toInt()
            return buffer.subSequence(offsetInWindow, offsetInWindow + data.length)
        }

        private fun windowContaining(seedLength: Int, targetIndex: Long): Window {
            var step = 1
            var startIndex = seedLength.toLong()
            while (startIndex + step <= targetIndex) {
                startIndex += step
                step++
            }
            return Window(step, startIndex)
        }
    }
}

private data class Window(val step: Int, val startIndex: Long)

private fun StringBuilder.appendWindow(source: CharSequence, step: Int) {
    for (i in (step + step - 2) downTo (step - 1)) {
        append(source[i])
    }
}

private fun pwdSteps(config: Config): Sequence<CharSequence> =
    sequence {
        val state = StringBuilder(config.seed)
        var step = 1
        yield(state)
        while (true) {
            state.appendWindow(state, step)
            yield(state)
            step++
        }
    }

data class Config(
    val seed: String,
    val start: Long,
    val length: Int,
) {
    val startIndex: Long get() = start - 1

    companion object {
        fun from(str: String): Config = str
            .trim()
            .lines()
            .let { (seedStr, startStr, lengthStr) ->
                Config(
                    seedStr.split(' ').last(),
                    startStr.split(' ').last().toLong(),
                    lengthStr.split(' ').last().toInt()
                )
            }
    }
}
