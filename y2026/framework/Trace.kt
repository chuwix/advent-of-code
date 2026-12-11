package aoc

/** An optional observer. Payload construction is skipped when recording is disabled. */
fun interface TraceSink {
    fun emit(type: String, payload: () -> Map<String, Any?>)

    companion object {
        val NONE = TraceSink { _, _ -> }
    }
}

context(trace: TraceSink)
fun <T> traceBlock(
    enter: () -> Map<String, Any?>,
    exit: TraceSink.(T) -> Unit,
    block: () -> T,
): T {
    trace.emit("evaluation-enter", enter)
    val result = block()
    trace.exit(result)
    return result
}

/** Stores value snapshots, never references to a solver's mutable collections. */
class TraceRecorder : TraceSink {
    private val events = mutableListOf<Map<String, Any?>>()

    override fun emit(type: String, payload: () -> Map<String, Any?>) {
        events.add(mapOf("type" to type, "data" to snapshot(payload())))
    }

    fun toJson(title: String): String = traceJson(mapOf("version" to 1, "title" to title, "events" to events))

    private fun snapshot(value: Any?): Any? = when (value) {
        null, is String, is Boolean, is Int, is Long -> value
        is Map<*, *> -> value.entries.associate { (key, item) ->
            require(key is String) { "Trace object keys must be strings" }
            key to snapshot(item)
        }

        is Iterable<*> -> value.map(::snapshot)
        else -> error("Unsupported trace value: ${value::class.simpleName}")
    }

}

internal fun traceJson(value: Any?): String = when (value) {
    null -> "null"
    is String -> buildString {
        append('"')
        for (char in value) {
            when (char) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                else -> if (char < ' ' || char == '<' || char == '>' || char == '&' || char == '\u2028' || char == '\u2029') {
                    append("\\u%04x".format(char.code))
                } else append(char)
            }
        }
        append('"')
    }

    is Map<*, *> -> value.entries.joinToString(",", "{", "}") { (key, item) -> "${traceJson(key)}:${traceJson(item)}" }
    is Iterable<*> -> value.joinToString(",", "[", "]", transform = ::traceJson)
    else -> value.toString()
}
