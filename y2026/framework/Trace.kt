package aoc

/** An optional observer. Payload construction is skipped when recording is disabled. */
fun interface TraceSink {
    fun emit(type: String, payload: () -> Map<String, Any?>)

    companion object {
        val NONE = TraceSink { _, _ -> }
    }
}

/** Stores value snapshots, never references to a solver's mutable collections. */
class TraceRecorder : TraceSink {
    private val events = mutableListOf<Map<String, Any?>>()

    override fun emit(type: String, payload: () -> Map<String, Any?>) {
        events.add(mapOf("type" to type, "data" to snapshot(payload())))
    }

    fun toJson(title: String): String = json(mapOf("version" to 1, "title" to title, "events" to events))

    private fun snapshot(value: Any?): Any? = when (value) {
        null, is String, is Boolean, is Int, is Long -> value
        is Map<*, *> -> value.entries.associate { (key, item) ->
            require(key is String) { "Trace object keys must be strings" }
            key to snapshot(item)
        }
        is Iterable<*> -> value.map(::snapshot)
        else -> error("Unsupported trace value: ${value::class.simpleName}")
    }

    private fun json(value: Any?): String = when (value) {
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
        is Map<*, *> -> value.entries.joinToString(",", "{", "}") { (key, item) -> "${json(key)}:${json(item)}" }
        is Iterable<*> -> value.joinToString(",", "[", "]", transform = ::json)
        else -> value.toString()
    }
}
