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

class ExamplesTest {
    @TempDir
    lateinit var root: Path

    private fun article(answer: String = "42"): String = """
        <article class="day-desc">
          <p>For example:</p><pre><code>toy
        </code></pre>
          <p>The result is <code><em>$answer</em></code>.</p>
        </article>
    """.trimIndent()

    @Test
    fun `extracts stated results and independent part two fixtures`() {
        val examples = extractExamples(article() + article("other"))
        assertEquals(listOf("42", "other"), examples.map { it.expected })
        assertEquals(listOf("input_test.txt", "input_test_p2.txt"), examples.map { it.filename })
        assertEquals("toy\n", examples.first().input)
    }

    @Test
    fun `intermediate highlighted values are not treated as the result`() {
        val html = article().replace("The result is", "Intermediate <code><em>7</em></code>. Multiplying these values gives")
        assertEquals("42", extractExamples(html).single().expected)
    }

    @Test
    fun `ambiguous or unsupported task prose is left for review`() {
        assertTrue(extractExamples(article().replace("The result is", "A value is")).isEmpty())
        assertTrue(extractExamples(article().replace("</article>", "<pre><code>another input</code></pre></article>")).isEmpty())
        assertTrue(extractExamples(article().replace("</article>", "<p>The answer is <code><em>99</em></code>.</p></article>")).isEmpty())
        assertTrue(extractExamples(article().replace("<em>42</em>", "42")).isEmpty())
    }

    @Test
    fun `download fills untouched examples and preserves personal templates`() {
        val directory = scaffold(root, 1)
        downloadDay(root, 1, { null }, { _, _ -> DownloadResponse(200, "text/html", article()) }, {})
        val tests = directory.resolve("Day01Test.kt").readText()
        assertTrue(tests.contains("assertEquals(\"42\", result.toString())"))
        assertTrue(tests.contains("runDay(day = 1, part = 1, input = InputKind.EXAMPLE)"))
        assertEquals("toy\n", directory.resolve("input_test.txt").readText())
        assertEquals(3, Regex("@Disabled\\(").findAll(tests).count())
        assertEquals(3, Regex("REPLACE_WITH_EXPECTED").findAll(tests).count())
        downloadDay(root, 1, { null }, { _, _ -> DownloadResponse(200, "text/html", article() + article("99")) }, {})
        val refreshed = directory.resolve("Day01Test.kt").readText()
        assertTrue(refreshed.contains("assertEquals(\"99\", result.toString())"))
        assertEquals(2, Regex("@Disabled\\(").findAll(refreshed).count())
        assertEquals("toy\n", directory.resolve("input_test_p2.txt").readText())
        assertFalse(Files.exists(directory.resolve("example-p1-1.txt")))
        assertFalse(Files.exists(directory.resolve("example-p2-1.txt")))
    }

    @Test
    fun `preserves edited tests and fixtures and escapes Kotlin strings`() {
        val directory = scaffold(root, 1)
        val file = directory.resolve("Day01Test.kt")
        val edited = file.readText().replace("fun `part 1 example`", "fun `my example`")
        file.writeText(edited)
        populateExampleTests(root, 1, article(), {})
        assertEquals(edited, file.readText())
        file.writeText(testTemplate(1))
        directory.resolve("input_test.txt").writeText("chosen user fixture")
        populateExampleTests(root, 1, article(), {})
        assertEquals(testTemplate(1), file.readText())
        assertEquals("chosen user fixture", directory.resolve("input_test.txt").readText())
        directory.resolve("input_test.txt").writeText("toy\n")
        populateExampleTests(root, 1, article("a&quot;\\${'$'}value"), {})
        assertTrue(file.readText().contains("assertEquals(\"a\\\"\\\\\\${'$'}value\", result.toString())"))
        assertFalse(Files.exists(directory.resolve("input.txt")))
    }

    @Test
    fun `part two explicitly reuses the first example without candidate files`() {
        val directory = scaffold(root, 1)
        val html = article() + """
            <article class="day-desc"><p>In the example list above,
            these values produce <em><code>24</code></em>.</p></article>
        """.trimIndent()
        downloadDay(root, 1, { null }, { _, _ -> DownloadResponse(200, "text/html", html) }, {})
        assertEquals("toy\n", directory.resolve("input_test_p2.txt").readText())
        val tests = directory.resolve("Day01Test.kt").readText()
        assertTrue(tests.contains("assertEquals(\"24\", result.toString())"))
        downloadDay(root, 1, { null }, { _, _ -> DownloadResponse(200, "text/html", html) }, {})
        assertEquals(tests, directory.resolve("Day01Test.kt").readText())
        assertFalse(Files.exists(directory.resolve("example-p1-1.txt")))
        val unlinked = html.replace("In the example list above", "In another list")
        assertEquals(listOf(1), extractExamples(unlinked).map { it.part })
    }
}
