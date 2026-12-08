package aoc

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class TraceTest {
    @Test
    fun `disabled sink does not construct payloads`() {
        TraceSink.NONE.emit("unused") { error("Must not evaluate") }
    }

    @Test
    fun `recording copies nested mutable values and retains event order`() {
        val values = mutableListOf(7, 8)
        val payload = mutableMapOf<String, Any?>("items" to values)
        val recorder = TraceRecorder()
        recorder.emit("first") { payload }
        values.clear()
        payload.clear()
        recorder.emit("second") { mapOf("ok" to true) }
        assertEquals("{\"version\":1,\"title\":\"Synthetic\",\"events\":[{\"type\":\"first\",\"data\":{\"items\":[7,8]}},{\"type\":\"second\",\"data\":{\"ok\":true}}]}", recorder.toJson("Synthetic"))
    }

    @Test
    fun `JSON strings are safe inside an offline script`() {
        val recorder = TraceRecorder()
        recorder.emit("text") { mapOf("value" to "</script>\n\"\\\u2028") }
        val json = recorder.toJson("<&>")
        assertFalse(json.contains("</script>"))
        assertTrue(json.contains("\\u003c/script\\u003e"))
        assertTrue(json.contains("\\u000a\\\"\\\\\\u2028"))
    }
}
