package aoc

import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class DiagnosticReplayTest {
    @TempDir lateinit var output: Path

    @Test
    fun `only opted-in started diagnostics publish explicit failed outcomes`() {
        val root = projectDirectory()
        fun registration(diagnostic: Boolean, started: Boolean) = Visualization(31, "Synthetic", "Failure test",
            diagnostic = diagnostic) { _, trace ->
            val part = object : PuzzlePart<String> {
                override fun parse(input: String) = input
                override fun solve(data: String): Any {
                    if (started) trace.emit("dependencies") { mapOf("rules" to emptyList<Any>(), "target" to "SYNTH") }
                    error("Synthetic unresolved evaluation")
                }
            }
            object : Puzzle { override val part1 = part; override val part2 = part }
        }
        val input = ReplayInput("synthetic", "Synthetic", InputKind.EXAMPLE, "synthetic")
        exportReplay(root, registration(true, true), 1, input.kind, output, input = input)
        val recording = Files.readString(output.resolve("trace.js"))
        assertTrue(recording.contains("\"success\":false"))
        assertTrue(recording.endsWith("]};\n"))
        for ((diagnostic, started) in listOf(false to true, true to false)) {
            assertFailsWith<IllegalStateException> {
                exportReplay(root, registration(diagnostic, started), 1, input.kind, output, input = input)
            }
        }
    }
}
