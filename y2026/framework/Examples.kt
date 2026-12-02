package aoc

import java.nio.file.Files
import java.nio.file.Path
import org.jsoup.Jsoup

data class TaskExample(val part: Int, val filename: String, val input: String, val expected: String)

fun extractExamples(html: String): List<TaskExample> {
    val articles = Jsoup.parse(html).select("article.day-desc")
    return articles.mapIndexedNotNull { index, article ->
        val blocks = article.select("pre code")
        val reusesFirst = index == 1 && blocks.isEmpty() &&
            Regex("(?i)\\b(?:example list above|same example|example above)\\b").containsMatchIn(article.text())
        val block = when {
            blocks.size == 1 -> blocks.single()
            reusesFirst -> articles[0].select("pre code").singleOrNull()
            else -> null
        } ?: return@mapIndexedNotNull null
        val answers = article.select("p").filter { paragraph ->
            reusesFirst || paragraph.elementSiblingIndex() > block.parent()!!.elementSiblingIndex()
        }.flatMap { paragraph ->
            paragraph.select("code").filter { code ->
                code.select("em").isNotEmpty() || code.parents().any { it.tagName() == "em" }
            }.mapNotNull { code ->
                val value = code.text()
                val text = paragraph.text()
                val position = text.indexOf(value)
                if (position < 0) null else {
                    val prefix = text.substring(0, position)
                    if (Regex("(?i)\\b(?:gives|answer is|result is|produces?)\\s*$").containsMatchIn(prefix)) value else null
                }
            }
        }
        if (answers.size != 1) null else TaskExample(index + 1, inputFilename(index + 1, InputKind.EXAMPLE), block.wholeText(), answers.single())
    }
}

private fun kotlinLiteral(value: String): String = "\"" + buildString {
    value.forEach { character ->
        append(when (character) {
            '\\' -> "\\\\"
            '"' -> "\\\""
            '$' -> "\\$"
            '\n' -> "\\n"
            '\r' -> "\\r"
            '\t' -> "\\t"
            else -> if (character.code < 32) "\\u%04x".format(character.code) else character.toString()
        })
    }
} + "\""

fun populateExampleTests(root: Path, day: Int, html: String, report: (String) -> Unit = ::println) {
    val directory = root.resolve("d%02d".format(day))
    val tests = directory.resolve("Day%02dTest.kt".format(day))
    if (!Files.isRegularFile(tests)) return
    var source = Files.readString(tests)
    val template = testTemplate(day)
    val examples = extractExamples(html)
    for (part in 1..2) {
        val example = examples.singleOrNull { it.part == part }
        if (example == null) {
            report("Part $part example needs review: no unambiguous supported input/answer pairing in task text.")
            continue
        }
        val pattern = Regex("    @Test\\n    @Disabled\\([^\\n]*\\)\\n    fun `part $part example`\\(\\) \\{[\\s\\S]*?\\n    \\}")
        val generated = pattern.find(template)!!.value
        if (!source.contains(generated)) {
            report("Part $part example test is already configured or edited; preserving it.")
            continue
        }
        val target = directory.resolve(inputFilename(part, InputKind.EXAMPLE))
        if (Files.exists(target) && Files.readString(target) != example.input) {
            report("Part $part selected example fixture differs from task text; preserving tests.")
            continue
        }
        if (!Files.exists(target)) Files.writeString(target, example.input, java.nio.file.StandardOpenOption.CREATE_NEW)
        val populated = generated
            .replace("    @Disabled(\"Choose the example fixture and set the expected answer\")\n", "")
            .replace("\"REPLACE_WITH_EXPECTED\"", kotlinLiteral(example.expected))
        source = source.replace(generated, populated)
        report("Configured part $part example from task text.")
    }
    if (source != Files.readString(tests)) Files.writeString(tests, source)
}
