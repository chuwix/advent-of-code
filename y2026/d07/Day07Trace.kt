package y2026.d07

internal fun Instruction.observation(id: Int): Map<String, Any?> {
    val labels = when (this) {
        is Position -> listOf(baseLabel.label)
        is Offset -> listOf(baseLabel.label, relativeTo.label)
        is Between -> listOf(baseLabel.label, label1.label, label2.label)
    }
    val description = when (this) {
        is Position -> "${baseLabel.label} is at ${position.first},${position.second}"
        is Offset -> "${baseLabel.label} is ${offset.first.signed()},${offset.second.signed()} from ${relativeTo.label}"
        is Between -> "${baseLabel.label} is between ${label1.label} and ${label2.label}"
    }
    return mapOf("id" to id, "labels" to labels, "description" to description)
}

private fun Int.signed(): String = if (this >= 0) "+$this" else toString()
