package aoc

import java.nio.file.Files
import java.nio.file.Path

fun scaffold(root: Path, day: Int): Path {
    require(day in 1..31) { "Day must be between 1 and 31" }
    val number = "%02d".format(day)
    val directory = root.resolve("d$number")
    Files.createDirectory(directory)
    Files.writeString(directory.resolve("Day$number.kt"), """
        package y2026.d$number

        import aoc.Puzzle
        import aoc.PuzzlePart
        import aoc.TraceSink

        class Day$number(private val trace: TraceSink = TraceSink.NONE) : Puzzle {
            override val part1 = object : PuzzlePart<String> {
                override fun parse(input: String): String = TODO("Parse part 1 input")
                override fun solve(data: String): Any = TODO("Implement part 1")
            }

            override val part2 = object : PuzzlePart<String> {
                override fun parse(input: String): String = TODO("Parse part 2 input")
                override fun solve(data: String): Any = TODO("Implement part 2")
            }
        }
    """.trimIndent() + "\n")
    Files.writeString(directory.resolve("Day${number}Test.kt"), testTemplate(day))
    return directory
}

fun testTemplate(day: Int): String {
    require(day in 1..31) { "Day must be between 1 and 31" }
    val number = "%02d".format(day)
    return """
        package y2026.d$number

        import aoc.InputKind
        import aoc.runDay
        import kotlin.test.assertEquals
        import org.junit.jupiter.api.Disabled
        import org.junit.jupiter.api.Test

        class Day${number}Test {
            @Test
            @Disabled("Choose the example fixture and set the expected answer")
            fun `part 1 example`() {
                val result = runDay(day = $day, part = 1, input = InputKind.EXAMPLE)
                assertEquals("REPLACE_WITH_EXPECTED", result.toString())
            }

            @Test
            @Disabled("Set the verified personal-input answer")
            fun `part 1 personal input`() {
                val result = runDay(day = $day, part = 1, input = InputKind.REAL_SHARED)
                assertEquals("REPLACE_WITH_EXPECTED", result.toString())
            }

            @Test
            @Disabled("Choose the example fixture and set the expected answer")
            fun `part 2 example`() {
                val result = runDay(day = $day, part = 2, input = InputKind.EXAMPLE)
                assertEquals("REPLACE_WITH_EXPECTED", result.toString())
            }

            @Test
            @Disabled("Set the verified personal-input answer")
            fun `part 2 personal input`() {
                val result = runDay(day = $day, part = 2, input = InputKind.REAL_SHARED)
                assertEquals("REPLACE_WITH_EXPECTED", result.toString())
            }
        }
    """.trimIndent() + "\n"
}

fun main(args: Array<String>) {
    require(args.size == 2) { "Pass the project directory and -Pday=<number>" }
    val day = args[1].toIntOrNull() ?: error("Specify a day with -Pday=<number>")
    val root = Path.of(args[0])
    println("Created ${scaffold(root, day)}")
    downloadDay(root, day)
}
