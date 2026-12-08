package y2026.d06

import aoc.InputKind
import aoc.TraceRecorder
import aoc.runDay
import java.nio.file.Files
import java.nio.file.Path

fun main(args: Array<String>) {
    require(args.size == 3) { "Expected project directory, part, and explicit input kind" }
    val root = Path.of(args[0])
    val part = args[1].toInt()
    val kind = InputKind.valueOf(args[2])
    val recorder = TraceRecorder()
    val example = kind == InputKind.EXAMPLE || kind == InputKind.EXAMPLE_SHARED
    runDay(day = 6, part = part, input = kind, root = root, puzzle = {
        if (example) Day06(mapOf(1 to (11 to 20), 2 to (10 to 22), 3 to (12 to 20)), 7, recorder)
        else Day06(trace = recorder)
    })
    val output = root.resolve("build/visualizer/day06-part$part-${kind.name.lowercase()}")
    Files.createDirectories(output)
    val assets = root.resolve("framework/visualizer")
    for (name in listOf("index.html", "player.js", "timeline.js", "style.css")) {
        Files.writeString(output.resolve(name), Files.readString(assets.resolve(name)))
    }
    Files.writeString(output.resolve("trace.js"), "window.TRACE = ${recorder.toJson("Day 6 · Part $part · $kind")};\n")
    println("Open ${output.resolve("index.html").toAbsolutePath()}")
}
