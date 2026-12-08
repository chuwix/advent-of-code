package y2026.d06

import aoc.InputKind
import aoc.exportReplay
import aoc.visualizations
import java.nio.file.Path

fun main(args: Array<String>) {
    require(args.size == 3) { "Expected project directory, part, and explicit input kind" }
    val root = Path.of(args[0])
    val part = args[1].toInt()
    val kind = InputKind.valueOf(args[2])
    val output = root.resolve("build/visualizer/day06-part$part-${kind.name.lowercase()}")
    exportReplay(root, visualizations.single { it.day == 6 }, part, kind, output)
    println("Open ${output.resolve("index.html").toAbsolutePath()}")
}
