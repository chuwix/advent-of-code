package aoc

import java.nio.file.Files
import java.nio.file.Path
import java.awt.Desktop
import java.net.URI
import y2026.d03.Day03
import y2026.d03.Day03Examples
import y2026.d06.Day06
import y2026.d07.Day07

data class Visualization(val day: Int, val name: String, val description: String,
    val examples: (Int) -> List<ReplayInput> = { emptyList() },
    val hasExample: (Int) -> Boolean = { true }, val diagnostic: Boolean = false,
    val puzzle: (InputKind, TraceSink) -> Puzzle)

data class ReplayInput(val id: String, val name: String, val kind: InputKind, val text: String? = null)

/** The catalog is the single registration point for available days. */
val visualizations = listOf(
    Visualization(3, "Square search", "Inspect corner checks, rejected candidates and accepted squares.", { part ->
        (if (part == 1) Day03Examples.part1 else Day03Examples.part2).mapIndexed { index, example ->
            ReplayInput("example-${index + 2}", example.name, InputKind.EXAMPLE, example.input)
        }
    }) { _, trace -> Day03(trace) },
    Visualization(6, "Graph reconstruction", "Replay graph pruning, row assembly and anchor alignment.") { kind, trace ->
        if (kind == InputKind.EXAMPLE || kind == InputKind.EXAMPLE_SHARED)
            Day06(mapOf(1 to (11 to 20), 2 to (10 to 22), 3 to (12 to 20)), 7, trace)
        else Day06(trace = trace)
    },
    Visualization(7, "SMT constraint explorer", "Inspect asserted equations, satisfiability checks and requested model values.",
        hasExample = { it == 1 }) { _, trace -> Day07(trace) },
)

fun exportReplay(root: Path, visualization: Visualization, part: Int, kind: InputKind, output: Path, dashboard: Boolean = false,
    input: ReplayInput = ReplayInput("selected", kind.name, kind)) {
    Files.createDirectories(output)
    val assets = root.resolve("framework/visualizer")
    for (name in listOf("index.html", "player.js", "timeline.js", "graph-renderer.js", "grid-renderer.js", "dependency-renderer.js", "smt-renderer.js", "style.css")) {
        Files.writeString(output.resolve(name), Files.readString(assets.resolve(name)))
    }
    val navigation = if (dashboard) "window.REPLAY_NAV = {home: '../index.html'};\n" else ""
    // Serialize each observation immediately, retaining no object graph for personal recordings.
    Files.newBufferedWriter(output.resolve("trace.js")).use { writer ->
        writer.write(navigation + "window.TRACE = {\"version\":1,\"title\":" + traceJson("Day ${visualization.day} · Part $part · ${input.name}") + ",\"events\":[")
        var first = true
        fun writeEvent(event: Any) {
            if (!first) writer.write(",")
            first = false
            writer.write(traceJson(event))
        }
        var start: List<Int>? = null
        var previous: List<Int>? = null
        var delta: List<Int>? = null
        var masks = StringBuilder()
        fun flushCandidates() {
            if (start == null) return
            writeEvent(mapOf("type" to "candidate-run", "data" to listOf(start, delta ?: List(10) { 0 }, masks.toString())))
            start = null; previous = null; delta = null; masks = StringBuilder()
        }
        var diagnosticStarted = false
        val sink = TraceSink { type, payload ->
            if (type == "dependencies") diagnosticStarted = true
            val data = payload()
            if (type == "candidate") {
                val corners = (data.getValue("corners") as List<*>).map { it as Map<*, *> }
                val values = listOf(data["size"] as Int, data["rotation"] as Int) +
                    corners.flatMap { listOf(it["x"] as Int, it["y"] as Int) }
                val difference = previous?.let { old -> values.zip(old) { a, b -> a - b } }
                if (delta != null && difference != delta) flushCandidates()
                if (start == null) start = values else if (delta == null) delta = difference
                previous = values
                var mask = if (data["accepted"] == true) 16 else 0
                corners.forEachIndexed { i, corner -> if (corner["occupied"] == true) mask = mask or (1 shl i) }
                masks.append(('A'.code + mask).toChar())
            } else {
                flushCandidates()
                writeEvent(mapOf("type" to type, "data" to data))
            }
        }
        val factory: (Int) -> Puzzle = { visualization.puzzle(kind, sink) }
        try {
            val result = if (input.text != null) runDay(day = visualization.day, part = part, input = input.text, puzzle = factory)
                else runDay(day = visualization.day, part = part, input = kind, root = root, puzzle = factory)
            if (visualization.diagnostic) sink.emit("evaluation-outcome") { mapOf("success" to true, "message" to result.toString()) }
        } catch (error: RuntimeException) {
            if (!visualization.diagnostic || !diagnosticStarted) throw error
            sink.emit("evaluation-outcome") {
                mapOf("success" to false, "message" to "${error::class.simpleName}: ${error.message}")
            }
        }
        flushCandidates()
        writer.write("]};\n")
    }
}

fun replayInputs(visualization: Visualization, part: Int) = (if (visualization.hasExample(part))
    listOf(ReplayInput("example", "Main example", InputKind.EXAMPLE)) else emptyList()) +
    visualization.examples(part) + ReplayInput("personal", "Personal input", InputKind.REAL_SHARED)

fun exportDashboard(root: Path, kind: InputKind? = null, catalogEntries: List<Visualization> = visualizations,
    destination: Path? = null, live: Boolean = false, token: String = ""): Path {
    val output = destination ?: root.resolve(if (kind == null) "build/visualizer/dashboard" else "build/visualizer/dashboard-${kind.name.lowercase()}")
    Files.createDirectories(output)
    val entries = catalogEntries.map { visualization ->
        val parts = (1..2).map { part ->
            val selected = selectedReplayInputs(visualization, part, kind)
            val inputs = selected.map { input ->
                val directory = "day%02d-part%d-%s".format(visualization.day, part, input.id)
                if (!live) exportReplay(root, visualization, part, input.kind, output.resolve(directory), dashboard = true, input = input)
                mapOf("id" to input.id, "name" to input.name, "href" to "$directory/index.html")
            }
            mapOf("part" to part, "inputs" to inputs)
        }
        mapOf("day" to visualization.day, "name" to visualization.name, "description" to visualization.description, "parts" to parts)
    }
    val catalog = TraceRecorder()
    catalog.emit("catalog") { mapOf("kind" to (kind?.name ?: "EXAMPLES + PERSONAL"), "days" to entries, "live" to live, "token" to token) }
    Files.writeString(output.resolve("catalog.js"), "window.CATALOG = ${catalog.toJson("Visualization dashboard")}.events[0].data;\n")
    for ((source, destination) in listOf("dashboard.html" to "index.html", "dashboard.js" to "dashboard.js", "style.css" to "style.css")) {
        Files.writeString(output.resolve(destination), Files.readString(root.resolve("framework/visualizer/$source")))
    }
    return output.resolve("index.html").toAbsolutePath()
}

fun selectedReplayInputs(visualization: Visualization, part: Int, kind: InputKind?): List<ReplayInput> = when {
    kind == null -> replayInputs(visualization, part)
    kind in listOf(InputKind.EXAMPLE, InputKind.EXAMPLE_SHARED) && !visualization.hasExample(part) -> emptyList()
    else -> listOf(ReplayInput("selected", kind.name, kind))
}

fun main(args: Array<String>) {
    require(args.size in 2..4) { "Expected project directory, input kind, browser flag and optional offline flag" }
    val root = Path.of(args[0])
    val kind = args[1].takeIf { it.isNotEmpty() }?.let(InputKind::valueOf)
    if (args.getOrNull(3) == "true") showVisualization(exportDashboard(root, kind), args.getOrNull(2) == "true")
    else {
        val server = VisualizationServer(root, kind)
        Runtime.getRuntime().addShutdownHook(Thread { server.close() })
        server.start()
        println("Dashboard running at ${server.uri}. Stop this Gradle task to shut it down.")
        showVisualizationUrl(server.uri, args.getOrNull(2) == "true")
    }
}

fun showVisualization(page: Path, open: Boolean, browse: (URI) -> Unit = ::browseVisualization, report: (String) -> Unit = ::println) {
    val uri = page.toAbsolutePath().toUri()
    showVisualizationUrl(uri, open, browse, report)
}

fun showVisualizationUrl(uri: URI, open: Boolean, browse: (URI) -> Unit = ::browseVisualization, report: (String) -> Unit = ::println) {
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
