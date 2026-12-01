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

        class Day$number : Puzzle {
            override fun part1(input: String): Any = TODO("Implement part 1")
            override fun part2(input: String): Any = TODO("Implement part 2")
        }
    """.trimIndent() + "\n")
    Files.writeString(directory.resolve("Day${number}Test.kt"), """
        package y2026.d$number

        import aoc.DayChecks

        class Day${number}Test : DayChecks($day, ::Day$number)
    """.trimIndent() + "\n")
    Files.writeString(directory.resolve("cases.tsv"), "# part<TAB>name<TAB>input file<TAB>expected answer (or ? for unverified)\n")
    return directory
}

fun main(args: Array<String>) {
    require(args.size == 2) { "Pass the project directory and -Pday=<number>" }
    val day = args[1].toIntOrNull() ?: error("Specify a day with -Pday=<number>")
    val root = Path.of(args[0])
    println("Created ${scaffold(root, day)}")
    downloadDay(root, day)
}
