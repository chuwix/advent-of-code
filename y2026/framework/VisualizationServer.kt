package aoc

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.net.URI
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID

/** A session-local, loopback-only host for registered recordings. No shell commands are accepted. */
class VisualizationServer(
    private val root: Path,
    kind: InputKind? = null,
    catalog: List<Visualization> = visualizations,
) : AutoCloseable {
    private val token = UUID.randomUUID().toString()
    private val output = root.resolve("build/visualizer/live-$token")
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    val uri: URI = URI.create("http://127.0.0.1:${server.address.port}/index.html")
    private data class Selection(val visualization: Visualization, val part: Int, val input: ReplayInput)
    private val selections = catalog.flatMap { day -> (1..2).flatMap { part ->
        val inputs = if (kind == null) replayInputs(day, part) else listOf(ReplayInput("selected", kind.name, kind))
        inputs.map { input -> "day%02d-part%d-%s".format(day.day, part, input.id) to Selection(day, part, input) }
    } }.toMap()
    private val ready = mutableSetOf<String>()
    private val assets = setOf("index.html", "player.js", "timeline.js", "graph-renderer.js", "grid-renderer.js", "style.css", "trace.js")

    init {
        exportDashboard(root, kind, catalog, output, live = true, token = token)
        server.createContext("/") { exchange ->
            exchange.use { request ->
                try { handle(request) } catch (_: Exception) { respond(request, 500, "Recording failed. See the IDE console.") }
            }
        }
    }

    fun start() = server.start()
    override fun close() = server.stop(0)

    private fun handle(request: HttpExchange) {
        val origin = "http://127.0.0.1:${server.address.port}"
        if (request.requestHeaders.getFirst("Host") != "127.0.0.1:${server.address.port}" ||
            request.requestHeaders.getFirst("Origin")?.let { it != origin } == true) {
            respond(request, 403, "Local requests only"); return
        }
        val path = request.requestURI.path
        if (path.startsWith("/api/run/")) {
            if (request.requestMethod != "POST") { respond(request, 405, "POST required"); return }
            if (request.requestHeaders.getFirst("X-Visualization-Token") != token) { respond(request, 403, "Invalid session"); return }
            val key = path.removePrefix("/api/run/")
            val selection = selections[key] ?: run { respond(request, 404, "Unknown selection"); return }
            if (request.requestURI.rawQuery !in listOf(null, "refresh=true")) { respond(request, 400, "Invalid option"); return }
            val cached = key in ready && request.requestURI.rawQuery == null
            if (!cached) {
                ready.remove(key)
                try {
                    exportReplay(root, selection.visualization, selection.part, selection.input.kind, output.resolve(key),
                        dashboard = true, input = selection.input)
                    ready.add(key)
                } catch (error: Exception) {
                    error.printStackTrace()
                    respond(request, 500, "Recording failed; check the IDE console, then try Run again."); return
                }
            }
            respond(request, 200, traceJson(mapOf("href" to "$key/index.html", "cached" to cached)), "application/json")
            return
        }
        if (request.requestMethod != "GET") { respond(request, 405, "GET required"); return }
        val relative = if (path == "/") "index.html" else path.removePrefix("/")
        val pieces = relative.split('/')
        val allowed = if (pieces.size == 1) relative in setOf("index.html", "catalog.js", "dashboard.js", "style.css")
            else pieces.size == 2 && pieces[0] in ready && pieces[1] in assets
        if (!allowed) { respond(request, 404, "Not found"); return }
        val file = output.resolve(relative)
        if (!Files.isRegularFile(file)) { respond(request, 404, "Not found"); return }
        request.responseHeaders.set("Content-Type", when (file.fileName.toString().substringAfterLast('.')) {
            "js" -> "text/javascript; charset=utf-8"; "css" -> "text/css; charset=utf-8"; else -> "text/html; charset=utf-8"
        })
        request.responseHeaders.set("Cache-Control", "no-store")
        request.responseHeaders.set("X-Content-Type-Options", "nosniff")
        request.sendResponseHeaders(200, Files.size(file))
        Files.newInputStream(file).use { it.copyTo(request.responseBody) }
    }

    private fun respond(request: HttpExchange, status: Int, text: String, type: String = "text/plain; charset=utf-8") {
        val bytes = text.toByteArray(Charsets.UTF_8)
        request.responseHeaders.set("Content-Type", type)
        request.responseHeaders.set("Cache-Control", "no-store")
        request.sendResponseHeaders(status, bytes.size.toLong())
        request.responseBody.write(bytes)
    }
}
