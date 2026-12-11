package y2026.d08

import aoc.Puzzle
import aoc.PuzzlePart
import aoc.TraceSink
import com.sun.org.apache.xml.internal.security.keys.keyresolver.KeyResolver.length
import y2026.d08.Day08.PwdWindow

class Day08(private val trace: TraceSink = TraceSink.NONE) : Puzzle {
    override val part1 = object : PuzzlePart<Config> {
        override fun parse(input: String): Config = Config.from(input)

        override fun solve(data: Config): Any =
            buildPwd(data.seed)
                .first { it.length >= data.start + data.length }
                .substring(data.start.toInt() - 1, data.start.toInt() - 1 + data.length)
    }

    override val part2 = object : PuzzlePart<Config> {
        override fun parse(input: String): Config =
            Config.from(input) {
                Config(seed, start + 100000000000000, length)
            }

        override fun solve(data: Config): Any = buildPwd(data)

    }

    data class PwdWindow(val start: Int, val slice: String) {

    }
}

fun pwdSequence(seed: String): Sequence<String> =
    sequence {
        var step = 0
        var candidate = seed.toMutableList()
        while (true) {
            step++
            candidate += candidate.substring(step - 1, step - 1 + step).reversed()
            yield(candidate)
        }
    }

fun buildPwd(seed: String): Sequence<String> =
    sequence {
        var step = 0
        var candidate = seed
        while (true) {
            candidate += candidate.substring(step, step + step).reversed()
            yield(candidate)
            step++
        }
    }

fun buildPwd(config: Config): Sequence<PwdWindow> {
    context(config) {
        with(config) {
            buildPwd(seed)
                .fold(
                    PwdWindow(0, it)
                )
            return sequence {
                for (i in config.start until config.start + config.length) {
                    yield(computeChar(i))
                }
            }
        }
    }
}

data class Config(
    val seed: String,
    val start: Long,
    val length: Int,
) {
    companion object {
        fun from(str: String, builder: (Config.() -> Config)? = null): Config = str
            .trim()
            .lines()
            .let { (seedStr, startStr, lengthStr) ->
                Config(
                    seedStr.split(' ').last(),
                    startStr.split(' ').last().toLong(),
                    lengthStr.split(' ').last().toInt()
                ).let {
                    if (builder != null)
                        return builder(it)
                    return it
                }
            }
    }
}