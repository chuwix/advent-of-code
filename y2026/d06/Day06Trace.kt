package y2026.d06

internal fun Map<Int, Node>.traceNodes(): List<Map<String, Any>> = values.map {
    mapOf("id" to it.id, "neighbours" to it.neighbours.toList())
}

internal fun List<List<Node>>.tracePositions(): List<Map<String, Int>> = flatMapIndexed { y, row ->
    row.mapIndexed { x, node -> mapOf("id" to node.id, "x" to x, "y" to y) }
}
