package y2026.d07

/** Describes existing rules only; no inferred directions or coordinate calculations. */
internal fun Instruction.observation(): Map<String, Any?> = when (this) {
    is Position -> mapOf("base" to baseLabel.label, "kind" to "Position", "dependencies" to emptyList<String>(),
        "position" to listOf(position.first, position.second))
    is Offset -> mapOf("base" to baseLabel.label, "kind" to "Offset", "dependencies" to listOf(relativeTo.label),
        "offset" to listOf(offset.first, offset.second))
    is Between -> mapOf("base" to baseLabel.label, "kind" to "Between", "dependencies" to listOf(label1.label, label2.label))
}
