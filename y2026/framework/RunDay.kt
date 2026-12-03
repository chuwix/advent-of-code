package aoc

import java.nio.file.Path

fun loadPuzzle(day: Int): Puzzle {
    require(day in 1..31) { "Day must be between 1 and 31" }
    val number = "%02d".format(day)
    val name = "y2026.d$number.Day$number"
    val type = try {
        Class.forName(name).asSubclass(Puzzle::class.java)
    } catch (failure: ClassNotFoundException) {
        throw IllegalArgumentException("No solution class $name; scaffold day $day first", failure)
    }
    return type.getDeclaredConstructor().newInstance()
}

fun runDay(
    day: Int,
    part: Int,
    input: InputKind,
    filename: String? = null,
    root: Path = projectDirectory(),
    puzzle: (Int) -> Puzzle = ::loadPuzzle,
): Any {
    require(day in 1..31) { "Day must be between 1 and 31" }
    require(part == 1 || part == 2) { "Part must be 1 or 2" }
    val text = readInput(day, filename ?: inputFilename(part, input), root)
    return runDay(day, part, text, puzzle)
}

fun runDay(
    day: Int,
    part: Int,
    input: String,
    puzzle: (Int) -> Puzzle = ::loadPuzzle,
): Any {
    require(day in 1..31) { "Day must be between 1 and 31" }
    require(part == 1 || part == 2) { "Part must be 1 or 2" }
    val instance = puzzle(day)
    val selected = if (part == 1) instance.part1 else instance.part2
    return selected.run(input)
}

fun main(args: Array<String>) {
    require(args.size == 5) { "Pass project directory, -Pday=N, -Ppart=1|2, -Pkind=REAL_SHARED|REAL|EXAMPLE_SHARED|EXAMPLE, and optional -Pinput=filename" }
    val day = args[1].toIntOrNull() ?: error("Specify a day with -Pday=N")
    val part = args[2].toIntOrNull() ?: error("Specify a part with -Ppart=1|2")
    val kind = InputKind.entries.singleOrNull { it.name == args[3] }
        ?: error("Specify -Pkind=REAL_SHARED|REAL|EXAMPLE_SHARED|EXAMPLE")
    val filename = args[4].ifBlank { null }
    val start = System.nanoTime()
    val answer = runDay(day, part, kind, filename, Path.of(args[0]))
    val elapsed = (System.nanoTime() - start) / 1_000_000.0
    println("Day $day part $part (${filename ?: inputFilename(part, kind)}): $answer (${"%.3f".format(elapsed)} ms)")
}
