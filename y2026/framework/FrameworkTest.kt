package aoc

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.opentest4j.AssertionFailedError
import org.opentest4j.TestAbortedException

class FrameworkTest {
    @TempDir
    lateinit var root: Path

    private fun checks(factory: () -> Puzzle = { ToyPuzzle() }): DayChecks =
        object : DayChecks(1, factory, root) {}

    private fun day(cases: String): Path {
        val directory = Files.createDirectory(root.resolve("d01"))
        directory.resolve("cases.tsv").writeText(cases)
        return directory
    }

    @Test
    fun `missing cases are skipped instead of passing`() {
        assertFailsWith<TestAbortedException> { checks().part1().single().executable.execute() }
    }

    @Test
    fun `multiple cases and independent parts use fresh puzzle instances`() {
        val directory = day("1\tone\ta.txt\tABC\n1\ttwo\tb.txt\tDEF\n2\tother\tb.txt\t3\n")
        directory.resolve("a.txt").writeText("abc")
        directory.resolve("b.txt").writeText("def")
        var instances = 0
        val checks = checks { instances++; ToyPuzzle() }
        checks.part1().forEach { it.executable.execute() }
        checks.part2().single().executable.execute()
        assertEquals(3, instances)
    }

    @Test
    fun `wrong expected answer fails`() {
        val directory = day("1\tbad\ta.txt\tWRONG\n")
        directory.resolve("a.txt").writeText("abc")
        assertFailsWith<AssertionFailedError> { checks().part1().single().executable.execute() }
    }

    @Test
    fun `missing input fails clearly`() {
        day("1\tmissing\tmissing.txt\tX\n")
        val failure = assertFailsWith<IllegalArgumentException> { checks().part1().single().executable.execute() }
        assertTrue(failure.message.orEmpty().contains("Missing input"))
    }

    @Test
    fun `unknown answer is reported as unverified`() {
        val directory = day("1\trun\ta.txt\t?\n")
        directory.resolve("a.txt").writeText("abc")
        val skipped = assertFailsWith<TestAbortedException> { checks().part1().single().executable.execute() }
        assertTrue(skipped.message.orEmpty().contains("Unverified answer: ABC"))
    }

    @Test
    fun `unimplemented part is skipped`() {
        val directory = day("1\ttodo\ta.txt\tX\n")
        directory.resolve("a.txt").writeText("abc")
        val checks = checks { object : Puzzle {
            override fun part1(input: String): Any = TODO()
            override fun part2(input: String): Any = TODO()
        } }
        assertFailsWith<TestAbortedException> { checks.part1().single().executable.execute() }
    }

    @Test
    fun `malformed and duplicate cases fail`() {
        val directory = day("1\tbad\n")
        assertFailsWith<IllegalArgumentException> { Cases.load(directory, 1) }
        directory.resolve("cases.tsv").writeText("1\tsame\ta.txt\tA\n1\tsame\tb.txt\tB\n")
        assertFailsWith<IllegalArgumentException> { Cases.load(directory, 1) }
        directory.resolve("cases.tsv").writeText("1\tescape\t../secret.txt\tX\n")
        assertFailsWith<IllegalArgumentException> { Cases.load(directory, 1) }
    }

    @Test
    fun `scaffold is complete and never overwrites a day`() {
        val directory = scaffold(root, 3)
        val solution = directory.resolve("Day03.kt")
        solution.writeText("user work")
        assertFailsWith<java.nio.file.FileAlreadyExistsException> { scaffold(root, 3) }
        assertEquals("user work", solution.readText())
        assertTrue(Files.exists(directory.resolve("Day03Test.kt")))
        assertTrue(Files.exists(directory.resolve("cases.tsv")))
        assertFailsWith<IllegalArgumentException> { scaffold(root, 0) }
    }
}

private class ToyPuzzle : Puzzle {
    override fun part1(input: String): Any = input.uppercase()
    override fun part2(input: String): Any = input.length
}
