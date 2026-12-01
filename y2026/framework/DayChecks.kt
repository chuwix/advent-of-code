package aoc

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.isRegularFile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory
import org.opentest4j.TestAbortedException

data class Case(val part: Int, val name: String, val input: Path, val expected: String)

object Cases {
    fun load(dayDirectory: Path, part: Int): List<Case> {
        val manifest = dayDirectory.resolve("cases.tsv")
        if (!Files.exists(manifest)) return emptyList()
        val names = mutableSetOf<Pair<Int, String>>()
        return Files.readAllLines(manifest).mapIndexedNotNull { index, line ->
            if (line.isBlank() || line.trimStart().startsWith("#")) return@mapIndexedNotNull null
            val fields = line.split('\t', limit = 4)
            require(fields.size == 4) { "$manifest:${index + 1}: expected four tab-separated fields" }
            val casePart = fields[0].toIntOrNull()
            require(casePart == 1 || casePart == 2) { "$manifest:${index + 1}: part must be 1 or 2" }
            require(fields[1].isNotBlank() && fields[2].isNotBlank()) {
                "$manifest:${index + 1}: name and input path must not be empty"
            }
            require(names.add(casePart to fields[1])) { "$manifest:${index + 1}: duplicate case name" }
            val base = dayDirectory.toAbsolutePath().normalize()
            val input = base.resolve(fields[2]).normalize()
            require(input.startsWith(base)) { "$manifest:${index + 1}: input must be inside the day directory" }
            if (casePart == part) Case(casePart, fields[1], input, fields[3]) else null
        }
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

abstract class DayChecks(
    private val day: Int,
    private val puzzle: () -> Puzzle,
    private val root: Path = projectDirectory(),
) {
    @TestFactory
    fun part1(): List<DynamicTest> = checks(1)

    @TestFactory
    fun part2(): List<DynamicTest> = checks(2)

    private fun checks(part: Int): List<DynamicTest> {
        val directory = root.resolve("d%02d".format(day))
        val cases = Cases.load(directory, part)
        if (cases.isEmpty()) return listOf(DynamicTest.dynamicTest("part $part: no cases configured") {
            throw TestAbortedException("Add a case to $directory/cases.tsv")
        })
        return cases.map { case ->
            DynamicTest.dynamicTest("part $part: ${case.name}") {
                require(case.input.isRegularFile()) { "Missing input for ${case.name}: ${case.input}" }
                val input = Files.readString(case.input)
                val start = System.nanoTime()
                val actual = try {
                    if (part == 1) puzzle().part1(input) else puzzle().part2(input)
                } catch (_: NotImplementedError) {
                    throw TestAbortedException("Part $part is not implemented")
                }.toString()
                val elapsed = (System.nanoTime() - start) / 1_000_000.0
                if (case.expected == "?") {
                    println("UNVERIFIED day $day part $part (${case.name}): $actual (${"%.3f".format(elapsed)} ms)")
                    throw TestAbortedException("Unverified answer: $actual (${"%.3f".format(elapsed)} ms)")
                }
                assertEquals(case.expected, actual, "part $part: ${case.name} (${"%.3f".format(elapsed)} ms)")
            }
        }
    }
}
