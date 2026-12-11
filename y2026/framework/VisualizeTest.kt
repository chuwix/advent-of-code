package aoc

import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class VisualizeTest {
    @Test
    fun `browser opening is opt in and launch failures preserve the exported URL`() {
        val page = Path.of("folder with spaces", "index.html")
        val messages = mutableListOf<String>()
        var opened: java.net.URI? = null
        showVisualization(page, false, { error("Must not launch") }, messages::add)
        showVisualization(page, true, { opened = it }, messages::add)
        assertEquals(page.toAbsolutePath().toUri(), opened)
        assertTrue(messages.first().contains("folder%20with%20spaces"))
        showVisualization(page, true, { throw UnsupportedOperationException("Synthetic headless environment") }, messages::add)
        assertTrue(messages.last().contains("Open the URL above manually"))
    }

    @TempDir
    lateinit var root: Path

    @Test
    fun `dashboard exports registered parts with isolated input kinds and relative navigation`() {
        val assets = root.resolve("framework/visualizer")
        Files.createDirectories(assets)
        for (name in listOf("index.html", "player.js", "timeline.js", "graph-renderer.js", "grid-renderer.js", "dependency-renderer.js", "smt-renderer.js", "style.css", "dashboard.html", "dashboard.js")) {
            Files.writeString(assets.resolve(name), "synthetic asset: $name")
        }
        val fixtures = root.resolve("d31")
        Files.createDirectories(fixtures)
        Files.writeString(fixtures.resolve("input_test.txt"), "synthetic example")
        Files.writeString(fixtures.resolve("input_test_p2.txt"), "synthetic second example")
        Files.writeString(fixtures.resolve("input.txt"), "synthetic personal")
        val runs = mutableListOf<String>()
        val registration = Visualization(31, "Synthetic", "Export plumbing") { _, trace ->
            val part = object : PuzzlePart<String> {
                override fun parse(input: String) = input
                override fun solve(data: String): Any {
                    runs.add(data)
                    trace.emit("grid") { mapOf("cells" to listOf(listOf(true))) }
                    for (x in 0..3) trace.emit("candidate") {
                        mapOf("size" to 4, "rotation" to x, "accepted" to (x == 2), "corners" to
                            (0..3).map { mapOf("x" to x + it, "y" to it, "occupied" to (it == 0)) })
                    }
                    trace.emit("complete") { mapOf("total" to 1) }
                    return "unused"
                }
            }
            object : Puzzle { override val part1 = part; override val part2 = part }
        }
        val example = exportDashboard(root, InputKind.EXAMPLE, listOf(registration)).parent
        assertEquals(listOf("synthetic example", "synthetic second example"), runs)
        val catalog = Files.readString(example.resolve("catalog.js"))
        for (part in 1..2) {
            val directory = "day31-part$part-selected"
            assertTrue(catalog.contains("$directory/index.html"))
            assertTrue(Files.isRegularFile(example.resolve("$directory/grid-renderer.js")))
            assertTrue(Files.readString(example.resolve("$directory/trace.js")).contains("../index.html"))
            val trace = Files.readString(example.resolve("$directory/trace.js"))
            assertTrue(trace.contains("\"candidate-run\""))
            assertTrue(trace.contains("\"BBRB\""))
        }
        val real = exportDashboard(root, InputKind.REAL_SHARED, listOf(registration)).parent
        assertFalse(real == example)
        assertEquals(listOf("synthetic personal", "synthetic personal"), runs.takeLast(2))
        assertFalse(Files.readString(example.resolve("catalog.js")).contains("REAL_SHARED"))
        val all = exportDashboard(root, catalogEntries = listOf(registration)).parent
        val allCatalog = Files.readString(all.resolve("catalog.js"))
        assertTrue(allCatalog.contains("day31-part1-example/index.html"))
        assertTrue(allCatalog.contains("day31-part2-personal/index.html"))
        assertEquals(listOf("synthetic example", "synthetic personal", "synthetic second example", "synthetic personal"), runs.takeLast(4))
    }

    @Test
    fun `registered selections cover every additional example and personal input per part`() {
        val day7 = visualizations.single { it.day == 7 }
        assertEquals(listOf("example", "personal"), replayInputs(day7, 1).map { it.id })
        assertEquals(listOf("personal"), replayInputs(day7, 2).map { it.id })
        val synthetic = Visualization(31, "Synthetic", "Part-specific examples", hasExample = { it == 1 }) { _, _ ->
            error("Selection inspection must not run a puzzle")
        }
        assertEquals(listOf("example", "personal"), replayInputs(synthetic, 1).map { it.id })
        assertEquals(listOf("personal"), replayInputs(synthetic, 2).map { it.id })
        assertTrue(selectedReplayInputs(synthetic, 2, InputKind.EXAMPLE).isEmpty())
        val day3 = visualizations.single { it.day == 3 }
        assertEquals(11, replayInputs(day3, 1).size)
        assertEquals(9, replayInputs(day3, 2).size)
        for (part in 1..2) {
            assertEquals(2, replayInputs(visualizations.single { it.day == 6 }, part).size)
            assertEquals(InputKind.REAL_SHARED, replayInputs(day3, part).last().kind)
        }
    }
}
