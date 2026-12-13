package aoc

import java.net.HttpURLConnection
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class VisualizationServerTest {
    @TempDir lateinit var root: Path

    @Test
    fun `startup is lazy and only registered authenticated posts run and refresh recordings`() {
        val assets = root.resolve("framework/visualizer")
        Files.createDirectories(assets)
        for (name in listOf("index.html", "player.js", "timeline.js", "graph-renderer.js", "grid-renderer.js", "dependency-renderer.js", "smt-renderer.js", "style.css", "dashboard.html", "dashboard.js"))
            Files.writeString(assets.resolve(name), "synthetic $name")
        var runs = 0
        var fail = false
        val catalog = listOf(Visualization(31, "Synthetic", "Lazy recording", { listOf(ReplayInput("tiny", "Synthetic", InputKind.EXAMPLE, "fixture")) }) { _, sink ->
            val part = object : PuzzlePart<String> {
                override fun parse(input: String) = input
                override fun solve(data: String): Any {
                    runs++
                    check(!fail) { "Synthetic failure" }
                    sink.emit("grid") { mapOf("cells" to listOf(listOf(true))) }
                    return "unused"
                }
            }
            object : Puzzle { override val part1 = part; override val part2 = part }
        })
        VisualizationServer(root, catalog = catalog).use { server ->
            server.start()
            fun request(path: String, method: String = "GET", token: String? = null, origin: String? = null): Pair<Int, String> {
                val connection = server.uri.resolve(path).toURL().openConnection() as HttpURLConnection
                connection.connectTimeout = 3000; connection.readTimeout = 3000
                connection.requestMethod = method
                token?.let { connection.setRequestProperty("X-Visualization-Token", it) }
                origin?.let { connection.setRequestProperty("Origin", it) }
                val code = connection.responseCode
                val text = (if (code < 400) connection.inputStream else connection.errorStream).bufferedReader().use { it.readText() }
                connection.disconnect()
                return code to text
            }
            assertEquals("127.0.0.1", server.uri.host)
            val catalogText = request("/catalog.js").second
            val token = Regex("\"token\":\"([^\"]+)\"").find(catalogText)!!.groupValues[1]
            assertEquals(0, runs)
            val key = "day31-part1-tiny"
            assertEquals(404, request("/$key/trace.js").first)
            assertEquals(405, request("/api/run/$key").first)
            assertEquals(403, request("/api/run/$key", "POST").first)
            assertEquals(404, request("/api/run/unknown", "POST", token).first)
            assertEquals(404, request("/../build.gradle.kts").first)
            assertEquals(0, runs)
            assertTrue(request("/api/run/$key", "POST", token).second.contains("\"cached\":false"))
            assertEquals(1, runs)
            assertTrue(request("/api/run/$key", "POST", token).second.contains("\"cached\":true"))
            assertEquals(1, runs)
            assertEquals(200, request("/$key/trace.js").first)
            assertEquals(200, request("/api/run/$key?refresh=true", "POST", token).first)
            assertEquals(2, runs)
            fail = true
            assertEquals(500, request("/api/run/$key?refresh=true", "POST", token).first)
            assertEquals(404, request("/$key/trace.js").first)
            fail = false
            assertEquals(200, request("/api/run/$key", "POST", token).first)
            assertFalse(request("/$key/trace.js").second.isEmpty())
        }
    }
}
