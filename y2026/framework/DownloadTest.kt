package aoc

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class DownloadTest {
    @TempDir
    lateinit var root: Path

    private fun page(parts: Int): DownloadResponse = DownloadResponse(200, "text/html", (1..parts).joinToString("") {
        "<article class='day-desc'><h2>Part $it</h2><pre><code>a &amp; b\n  c\n</code></pre></article>"
    })

    @Test
    fun `downloads input and examples then refreshes part two without overwriting user files`() {
        val directory = scaffold(root, 1)
        val requests = mutableListOf<String>()
        downloadDay(root, 1, { "test-secret" }, { path, session ->
            assertEquals("test-secret", session)
            requests.add(path)
            if (path.endsWith("/input")) DownloadResponse(200, "text/plain", "toy input\n") else page(1)
        }, {})
        assertEquals(listOf("1", "1/input"), requests)
        assertEquals("toy input\n", directory.resolve("input.txt").readText())
        assertFalse(Files.exists(directory.resolve("example-p1-1.txt")))
        directory.resolve("Day01.kt").writeText("user solution")
        directory.resolve("Day01Test.kt").writeText("user tests")
        directory.resolve("input_test.txt").writeText("chosen example")
        directory.resolve("input_test_p2.txt").writeText("part two example")
        downloadDay(root, 1, { "test-secret" }, { path, _ ->
            assertEquals("1", path)
            page(2)
        }, {})
        assertTrue(directory.resolve("task.html").readText().contains("Part 2"))
        assertFalse(Files.exists(directory.resolve("example-p2-1.txt")))
        assertEquals("user solution", directory.resolve("Day01.kt").readText())
        assertEquals("user tests", directory.resolve("Day01Test.kt").readText())
        assertEquals("chosen example", directory.resolve("input_test.txt").readText())
        assertEquals("part two example", directory.resolve("input_test_p2.txt").readText())
        downloadDay(root, 1, { null }, { _, _ -> page(1) }, {})
        assertTrue(directory.resolve("task.html").readText().contains("Part 2"))
    }

    @Test
    fun `locked pages and login errors are never saved as inputs`() {
        val directory = scaffold(root, 1)
        downloadDay(root, 1, { "invalid" }, { _, _ -> DownloadResponse(404, "text/html", "locked") }, {})
        assertFalse(Files.exists(directory.resolve("task.html")))
        downloadDay(root, 1, { "invalid" }, { path, _ ->
            if (path.endsWith("/input")) DownloadResponse(400, "text/plain", "Please log in") else page(1)
        }, {})
        assertFalse(Files.exists(directory.resolve("input.txt")))
    }

    @Test
    fun `missing credential still downloads public task without requesting input`() {
        val directory = scaffold(root, 1)
        downloadDay(root, 1, { null }, { path, session ->
            assertEquals("1", path)
            assertEquals(null, session)
            page(1)
        }, {})
        assertTrue(Files.exists(directory.resolve("task.html")))
        assertFalse(Files.exists(directory.resolve("input.txt")))
    }
}
