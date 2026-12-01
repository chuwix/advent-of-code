package aoc

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption.CREATE_NEW
import java.time.Duration
import org.jsoup.Jsoup

data class DownloadResponse(val status: Int, val contentType: String, val body: String)

/** Read the credential directly into memory, never through command arguments or files. */
fun sessionFromOnePassword(): String? = try {
    val process = ProcessBuilder("op", "--account", "my.1password.eu", "read", "op://Private/Advent of Code/session")
        .redirectError(ProcessBuilder.Redirect.DISCARD)
        .start()
    val value = process.inputStream.bufferedReader().use { it.readText().trim() }
    if (process.waitFor() == 0 && value.isNotBlank() && value.none { it.isWhitespace() || it == ';' }) value else null
} catch (_: java.io.IOException) {
    null
}

fun aocRequest(path: String, session: String?): DownloadResponse {
    val client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build()
    val request = HttpRequest.newBuilder(URI.create("https://adventofcode.com/2026/day/$path"))
        .timeout(Duration.ofSeconds(30))
        .header("User-Agent", "github.com/chuwix/advent-of-code personal day scaffolder")
    if (session != null) request.header("Cookie", "session=$session")
    val response = client.send(request.GET().build(), HttpResponse.BodyHandlers.ofString())
    return DownloadResponse(response.statusCode(), response.headers().firstValue("content-type").orElse(""), response.body())
}

/** Network and secret access are injectable so infrastructure tests never contact AoC. */
fun downloadDay(
    root: Path,
    day: Int,
    sessionProvider: () -> String? = ::sessionFromOnePassword,
    request: (String, String?) -> DownloadResponse = ::aocRequest,
    report: (String) -> Unit = ::println,
) {
    require(day in 1..31) { "Day must be between 1 and 31" }
    val directory = root.resolve("d%02d".format(day))
    require(Files.isDirectory(directory)) { "Scaffold day $day first with newDay" }
    val session = sessionProvider()
    if (session == null) report("No AoC session available from 1Password; downloading public task only.")
    try {
        val response = request("$day", session)
        val articles = if (response.status == 200 && response.contentType.contains("text/html")) {
            Jsoup.parse(response.body).select("article.day-desc")
        } else emptyList()
        if (articles.isEmpty()) {
            report("Task unavailable (HTTP ${response.status}); day may be locked. Existing files unchanged.")
            return
        }
        val task = directory.resolve("task.html")
        val existingParts = if (Files.exists(task)) Jsoup.parse(Files.readString(task)).select("article.day-desc").size else 0
        if (articles.size >= existingParts) {
            val html = "<!doctype html>\n<html><head><meta charset=\"utf-8\"><title>2026 Day $day</title>" +
                "<base href=\"https://adventofcode.com/2026/day/$day\"></head><body><p><a href=\"https://adventofcode.com/2026/day/$day\">Source</a></p>\n" +
                articles.joinToString("\n") { it.outerHtml() } + "\n</body></html>\n"
            Files.writeString(task, html)
        }
        articles.forEachIndexed { partIndex, article ->
            article.select("pre code").forEachIndexed { exampleIndex, code ->
                val file = directory.resolve("example-p${partIndex + 1}-${exampleIndex + 1}.txt")
                if (!Files.exists(file)) Files.writeString(file, code.wholeText(), CREATE_NEW)
            }
        }
        report("Task has ${articles.size} available part(s); examples saved. Review examples before adding test cases.")
        if (articles.size == 1) report("Part two is not available; rerun fetchDay after unlocking it.")
        val input = directory.resolve("input.txt")
        if (session != null && !Files.exists(input)) {
            val inputResponse = request("$day/input", session)
            if (inputResponse.status == 200 && inputResponse.contentType.contains("text/plain") &&
                inputResponse.body.isNotBlank() && !inputResponse.body.trimStart().startsWith("<")) {
                Files.writeString(input, inputResponse.body, CREATE_NEW)
                report("Personal input saved. Add cases.tsv entries with ? for unverified answers.")
            } else {
                report("Input unavailable (HTTP ${inputResponse.status}); check AoC login/unlock status. Nothing saved.")
            }
        }
    } catch (_: java.io.IOException) {
        report("Download failed; check connectivity and rerun fetchDay. Existing inputs and code are unchanged.")
    }
}

fun main(args: Array<String>) {
    require(args.size == 2) { "Pass the project directory and -Pday=<number>" }
    val day = args[1].toIntOrNull() ?: error("Specify a day with -Pday=<number>")
    downloadDay(Path.of(args[0]), day)
}
