package aoc

import java.nio.file.Files
import java.nio.file.Path

enum class InputKind { EXAMPLE_SHARED, EXAMPLE, REAL_SHARED, REAL }

fun inputFilename(part: Int, kind: InputKind): String {
    require(part == 1 || part == 2) { "Part must be 1 or 2" }
    return when (kind) {
        InputKind.EXAMPLE_SHARED -> "input_test.txt"
        InputKind.EXAMPLE -> if (part == 1) "input_test.txt" else "input_test_p2.txt"
        InputKind.REAL_SHARED -> "input.txt"
        InputKind.REAL -> if (part == 1) "input.txt" else "input_p2.txt"
    }
}

fun projectDirectory(): Path {
    val configured = System.getProperty("aoc.projectDir")
    if (configured != null) return Path.of(configured).toAbsolutePath().normalize()
    var current: Path? = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize()
    while (current != null) {
        for (candidate in listOf(current, current.resolve("y2026"))) {
            if (Files.isRegularFile(candidate.resolve("settings.gradle.kts")) &&
                Files.isDirectory(candidate.resolve("framework"))) return candidate
        }
        current = current.parent
    }
    error("Cannot locate y2026. Open it as a Gradle project or set -Daoc.projectDir=<y2026>.")
}

fun readInput(day: Int, filename: String = "input.txt", root: Path = projectDirectory()): String {
    require(day in 1..31) { "Day must be between 1 and 31" }
    val directory = root.resolve("d%02d".format(day)).toAbsolutePath().normalize()
    val input = directory.resolve(filename).normalize()
    require(input.startsWith(directory)) { "Input must be inside $directory" }
    require(Files.isRegularFile(input)) { "Missing input: $input" }
    return Files.readString(input)
}
