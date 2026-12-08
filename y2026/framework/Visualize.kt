package aoc

import java.nio.file.Files
import java.nio.file.Path
import java.awt.Desktop
import java.net.URI
import y2026.d03.Day03
import y2026.d06.Day06

data class Visualization(val day: Int, val name: String, val description: String, val puzzle: (InputKind, TraceSink) -> Puzzle)

/** The catalog is the single registration point for available days. */
val visualizations = listOf(
    Visualization(3, "Square search", "Inspect corner checks, rejected candidates and accepted squares.") { _, trace -> Day03(trace) },
    Visualization(6, "Graph reconstruction", "Replay graph pruning, row assembly and anchor alignment.") { kind, trace ->
        if (kind == InputKind.EXAMPLE || kind == InputKind.EXAMPLE_SHARED)
            Day06(mapOf(1 to (11 to 20), 2 to (10 to 22), 3 to (12 to 20)), 7, trace)
        else Day06(trace = trace)
    },
)

fun exportReplay(root: Path, visualization: Visualization, part: Int, kind: InputKind, output: Path, dashboard: Boolean = false) {
    val recorder = TraceRecorder()
    runDay(day = visualization.day, part = part, input = kind, root = root, puzzle = { visualization.puzzle(kind, recorder) })
    Files.createDirectories(output)
    val assets = root.resolve("framework/visualizer")
    for (name in listOf("index.html", "player.js", "timeline.js", "graph-renderer.js", "grid-renderer.js", "style.css")) {
        Files.writeString(output.resolve(name), Files.readString(assets.resolve(name)))
    }
    val navigation = if (dashboard) "window.REPLAY_NAV = {home: '../index.html'};\n" else ""
    Files.writeString(output.resolve("trace.js"), navigation + "window.TRACE = ${recorder.toJson("Day ${visualization.day} · Part $part · $kind")};\n")
}

fun exportDashboard(root: Path, kind: InputKind, catalogEntries: List<Visualization> = visualizations): Path {
    // Input kinds have separate catalogs, so an example dashboard never links to stale personal traces.
    val output = root.resolve("build/visualizer/dashboard-${kind.name.lowercase()}")
    Files.createDirectories(output)
    val entries = catalogEntries.map { visualization ->
        val parts = (1..2).map { part ->
            val directory = "day%02d-part%d".format(visualization.day, part)
            exportReplay(root, visualization, part, kind, output.resolve(directory), dashboard = true)
            mapOf("part" to part, "href" to "$directory/index.html")
        }
        mapOf("day" to visualization.day, "name" to visualization.name, "description" to visualization.description, "parts" to parts)
    }
    val catalog = TraceRecorder()
    catalog.emit("catalog") { mapOf("kind" to kind.name, "days" to entries) }
    Files.writeString(output.resolve("catalog.js"), "window.CATALOG = ${catalog.toJson("Visualization dashboard")}.events[0].data;\n")
    for ((source, destination) in listOf("dashboard.html" to "index.html", "dashboard.js" to "dashboard.js", "style.css" to "style.css")) {
        Files.writeString(output.resolve(destination), Files.readString(root.resolve("framework/visualizer/$source")))
    }
    return output.resolve("index.html").toAbsolutePath()
}

fun main(args: Array<String>) {
    require(args.size in 2..3) { "Expected project directory, input kind, and optional browser flag" }
    showVisualization(exportDashboard(Path.of(args[0]), InputKind.valueOf(args[1])), args.getOrNull(2) == "true")
}

fun showVisualization(page: Path, open: Boolean, browse: (URI) -> Unit = ::browseVisualization, report: (String) -> Unit = ::println) {
    val uri = page.toAbsolutePath().toUri()
    report("Open $uri")
    if (!open) return
    try {
        browse(uri)
    } catch (error: Exception) {
        report("Could not launch the browser: ${error.message}. Open the URL above manually.")
    }
}

private fun browseVisualization(uri: URI) {
    check(Desktop.isDesktopSupported()) { "Desktop browsing is unavailable" }
    val desktop = Desktop.getDesktop()
    check(desktop.isSupported(Desktop.Action.BROWSE)) { "Desktop browsing is unavailable" }
    desktop.browse(uri)
}
