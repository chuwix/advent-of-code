package y2026.d07

import aoc.TraceSink
import aoc.traceBlock

context(mapped: MutableMap<Label, Pair<Int, Int>>, trace: TraceSink)
internal fun traceEvaluation(label: Label, evaluate: TraceSink.() -> Pair<Int, Int>): Pair<Int, Int> {
    var cacheHit = true
    return traceBlock(
        enter = { mapOf("label" to label.label) },
        exit = { (x, y) ->
            emit(if (cacheHit) "evaluation-cache" else "evaluation-result") {
                mapOf("label" to label.label, "position" to listOf(x, y))
            }
        },
    ) {
        mapped.getOrPut(label) {
            cacheHit = false
            evaluate(trace)
        }
    }
}

/** Describes existing rules only; no inferred directions or coordinate calculations. */
internal fun Instruction.observation(): Map<String, Any?> = when (this) {
    is Position -> mapOf("base" to baseLabel.label, "kind" to "Position", "dependencies" to emptyList<String>(),
        "position" to listOf(position.first, position.second))
    is Offset -> mapOf("base" to baseLabel.label, "kind" to "Offset", "dependencies" to listOf(relativeTo.label),
        "offset" to listOf(offset.first, offset.second))
    is Between -> mapOf("base" to baseLabel.label, "kind" to "Between", "dependencies" to listOf(label1.label, label2.label))
}
