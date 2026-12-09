package aoc

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class FrameworkTest {
    @TempDir
    lateinit var root: Path

    private fun day(): Path = Files.createDirectory(root.resolve("d01"))

    @Test
    fun `fixtures preserve whitespace and support separate part two examples`() {
        val directory = day()
        directory.resolve("input.txt").writeText("  personal\n\n")
        directory.resolve("input_test.txt").writeText("example\n")
        directory.resolve("input_test_p2.txt").writeText("other example\n")
        directory.resolve("example-p1-1.txt").writeText("candidate\n")
        assertEquals("  personal\n\n", readInput(1, root = root))
        assertEquals("example\n", readInput(1, "input_test.txt", root))
        assertEquals("other example\n", readInput(1, "input_test_p2.txt", root))
        assertEquals("candidate\n", readInput(1, "example-p1-1.txt", root))
    }

    @Test
    fun `missing and escaping fixtures fail clearly`() {
        day()
        val failure = assertFailsWith<IllegalArgumentException> { readInput(1, "missing.txt", root) }
        assertTrue(failure.message.orEmpty().contains("Missing input"))
        assertFailsWith<IllegalArgumentException> { readInput(1, "../secret.txt", root) }
        assertFailsWith<IllegalArgumentException> { readInput(0, root = root) }
    }

    @Test
    fun `typed bridge supports different parsed types for each part`() {
        val puzzle: Puzzle = ToyPuzzle()
        assertEquals("ABC", puzzle.part1.run("abc\n"))
        assertEquals(3, puzzle.part2.run("abc\n"))
    }

    @Test
    fun `runner selects a part and fixture without reporting or asserting`() {
        val directory = day()
        directory.resolve("input.txt").writeText("abc\n")
        directory.resolve("input_test_p2.txt").writeText("other\n")
        val days = mutableListOf<Int>()
        val factory: (Int) -> Puzzle = { days.add(it); ToyPuzzle() }
        assertEquals("ABC", runDay(1, 1, InputKind.REAL_SHARED, root = root, puzzle = factory))
        assertEquals(5, runDay(1, 2, InputKind.EXAMPLE, root = root, puzzle = factory))
        assertEquals(listOf(1, 1), days)
    }

    @Test
    fun `inline runner preserves raw text and parses before solving the selected part`() {
        val calls = mutableListOf<String>()
        val factory: (Int) -> Puzzle = { day ->
            calls.add("load:$day")
            object : Puzzle {
                override val part1 = object : PuzzlePart<List<String>> {
                    override fun parse(input: String): List<String> {
                        calls.add("parse:$input")
                        return input.split(',')
                    }
                    override fun solve(data: List<String>): Any {
                        calls.add("solve")
                        return data
                    }
                }
                override val part2 = object : PuzzlePart<Int> {
                    override fun parse(input: String): Int = input.length
                    override fun solve(data: Int): Any = data * 2
                }
            }
        }
        val input = "  a,b\n\n"
        assertEquals(listOf("  a", "b\n\n"), runDay(3, 1, input, factory))
        assertEquals(listOf("load:3", "parse:$input", "solve"), calls)
        assertEquals(input.length * 2, runDay(3, 2, input, factory))
    }

    @Test
    fun `inline runner rejects invalid arguments before loading`() {
        val factory: (Int) -> Puzzle = { error("Must not load a puzzle") }
        assertFailsWith<IllegalArgumentException> { runDay(0, 1, "toy", factory) }
        assertFailsWith<IllegalArgumentException> { runDay(1, 3, "toy", factory) }
    }

    @Test
    fun `inline runner propagates parser and solver failures`() {
        val factory: (Int) -> Puzzle = { object : TypedPuzzle<String, Int> {
            override fun parse1(input: String): String = TODO("Synthetic parser")
            override fun part1(data: String): Any = error("Must not solve")
            override fun parse2(input: String): Int = input.length
            override fun part2(data: Int): Any = error("Synthetic solver failure")
        } }
        assertFailsWith<NotImplementedError> { runDay(1, 1, "toy", factory) }
        assertFailsWith<IllegalStateException> { runDay(1, 2, "toy", factory) }
    }

    @Test
    fun `runner propagates parsing and solving failures without skipping`() {
        day().resolve("input.txt").writeText("toy")
        val factory: (Int) -> Puzzle = { object : TypedPuzzle<String, Int> {
            override fun parse1(input: String): String = TODO("Synthetic parser")
            override fun part1(data: String): Any = error("Must not solve")
            override fun parse2(input: String): Int = input.length
            override fun part2(data: Int): Any = error("Synthetic solver failure")
        } }
        assertFailsWith<NotImplementedError> { runDay(1, 1, InputKind.REAL_SHARED, root = root, puzzle = factory) }
        assertFailsWith<IllegalStateException> { runDay(1, 2, InputKind.REAL_SHARED, root = root, puzzle = factory) }
    }

    @Test
    fun `runner rejects invalid arguments before creating a puzzle`() {
        val factory: (Int) -> Puzzle = { error("Must not load a puzzle") }
        assertFailsWith<IllegalArgumentException> { runDay(0, 1, InputKind.REAL_SHARED, root = root, puzzle = factory) }
        assertFailsWith<IllegalArgumentException> { runDay(1, 3, InputKind.REAL_SHARED, root = root, puzzle = factory) }
        assertFailsWith<IllegalArgumentException> { runDay(1, 1, InputKind.REAL_SHARED, root = root, puzzle = factory) }
    }

    @Test
    fun `loader rejects invalid and missing days`() {
        assertFailsWith<IllegalArgumentException> { loadPuzzle(0) }
        val failure = assertFailsWith<IllegalArgumentException> { loadPuzzle(31) }
        assertTrue(failure.message.orEmpty().contains("scaffold day 31 first"))
    }

    @Test
    fun `scaffold generates typed stubs and explicit tests without overwriting a day`() {
        val directory = scaffold(root, 3)
        val solution = directory.resolve("Day03.kt")
        val stub = solution.readText()
        assertTrue(stub.contains("import aoc.TraceSink"))
        assertTrue(stub.contains("class Day03(private val trace: TraceSink = TraceSink.NONE) : Puzzle"))
        assertEquals(2, Regex("object : PuzzlePart<String>").findAll(stub).count())
        assertTrue(stub.contains("override fun parse(input: String): String = TODO"))
        assertEquals(4, Regex("TODO\\(").findAll(stub).count())
        assertFalse(stub.contains("trace.emit"))
        solution.writeText("user work")
        assertFailsWith<java.nio.file.FileAlreadyExistsException> { scaffold(root, 3) }
        assertEquals("user work", solution.readText())
        val tests = directory.resolve("Day03Test.kt").readText()
        assertEquals(4, Regex("@Test\\b").findAll(tests).count())
        assertEquals(4, Regex("@Disabled\\(").findAll(tests).count())
        assertTrue(tests.contains("runDay(day = 3, part = 1, input = InputKind.EXAMPLE)"))
        assertTrue(tests.contains("runDay(day = 3, part = 2, input = InputKind.REAL_SHARED)"))
        assertFalse(tests.contains("DayChecks"))
        assertFalse(Files.exists(directory.resolve("cases.tsv")))
        assertFailsWith<IllegalArgumentException> { scaffold(root, 0) }
    }

    @Test
    fun `tracer ready constructor supports reflective no argument loading and explicit injection`() {
        val untraced = TraceReadyToyPuzzle::class.java.getDeclaredConstructor().newInstance()
        assertSame(TraceSink.NONE, untraced.trace)
        val events = mutableListOf<String>()
        val sink = TraceSink { type, _ -> events.add(type) }
        val traced = TraceReadyToyPuzzle(trace = sink)
        assertSame(sink, traced.trace)
        val factory: (Int) -> Puzzle = { traced }
        assertEquals("toy", runDay(1, 1, "toy", factory))
        assertEquals(listOf("synthetic"), events)
        assertEquals("toy", runDay(1, 1, "toy") { untraced })
        assertEquals(listOf("synthetic"), events)
    }

    @Test
    fun `fixture and raw text runners use the same selected parser and solver with an injected tracer`() {
        val input = "  synthetic,fixture\n\n"
        day().resolve("input_test.txt").writeText(input)
        val calls = mutableListOf<String>()
        val events = mutableListOf<Pair<String, Map<String, Any?>>>()
        val trace = TraceSink { type, payload -> events.add(type to payload()) }
        val factory: (Int) -> Puzzle = { day ->
            calls.add("load:$day")
            object : Puzzle {
                override val part1 = object : PuzzlePart<String> {
                    override fun parse(input: String): String = error("Wrong part")
                    override fun solve(data: String): Any = error("Wrong part")
                }
                override val part2 = object : PuzzlePart<List<String>> {
                    override fun parse(input: String): List<String> {
                        calls.add("parse:$input")
                        return input.split(',')
                    }
                    override fun solve(data: List<String>): Any {
                        calls.add("solve")
                        trace.emit("synthetic") { mapOf("values" to data) }
                        return data
                    }
                }
            }
        }
        val fromFixture = runDay(1, 2, InputKind.EXAMPLE_SHARED, root = root, puzzle = factory)
        val fromText = runDay(1, 2, input, factory)
        assertEquals(listOf("  synthetic", "fixture\n\n"), fromFixture)
        assertEquals(fromFixture, fromText)
        assertEquals(List(2) { listOf("load:1", "parse:$input", "solve") }.flatten(), calls)
        assertEquals(2, events.size)
        assertEquals("synthetic" to mapOf("values" to fromFixture), events[0])
        assertEquals(events[0], events[1])
    }

    @Test
    fun `input matrix supports shared real separate real examples and filename overrides`() {
        assertEquals("input_test.txt", inputFilename(1, InputKind.EXAMPLE))
        assertEquals("input_test_p2.txt", inputFilename(2, InputKind.EXAMPLE))
        assertEquals("input_test.txt", inputFilename(1, InputKind.EXAMPLE_SHARED))
        assertEquals("input_test.txt", inputFilename(2, InputKind.EXAMPLE_SHARED))
        assertEquals("input.txt", inputFilename(1, InputKind.REAL_SHARED))
        assertEquals("input.txt", inputFilename(2, InputKind.REAL_SHARED))
        assertEquals("input.txt", inputFilename(1, InputKind.REAL))
        assertEquals("input_p2.txt", inputFilename(2, InputKind.REAL))
        val directory = day()
        directory.resolve("input.txt").writeText("shared")
        directory.resolve("custom.txt").writeText("other")
        val factory: (Int) -> Puzzle = { ToyPuzzle() }
        assertEquals(6, runDay(1, 2, InputKind.REAL_SHARED, root = root, puzzle = factory))
        directory.resolve("input_test.txt").writeText("example")
        assertEquals(7, runDay(1, 2, InputKind.EXAMPLE_SHARED, root = root, puzzle = factory))
        assertFailsWith<IllegalArgumentException> { runDay(1, 2, InputKind.EXAMPLE, root = root, puzzle = factory) }
        assertFailsWith<IllegalArgumentException> { runDay(1, 2, InputKind.REAL, root = root, puzzle = factory) }
        directory.resolve("input_p2.txt").writeText("separate")
        assertEquals(8, runDay(1, 2, InputKind.REAL, root = root, puzzle = factory))
        assertEquals(5, runDay(1, 2, InputKind.REAL, "custom.txt", root, factory))
    }

    @Test
    fun `part objects retain their concrete parsed types`() {
        val puzzle = object : Puzzle {
            override val part1 = object : PuzzlePart<List<String>> {
                override fun parse(input: String): List<String> = input.split(',')
                override fun solve(data: List<String>): Any = data.size
            }
            override val part2 = object : PuzzlePart<Int> {
                override fun parse(input: String): Int = input.length
                override fun solve(data: Int): Any = data * 2
            }
        }
        val parsed: List<String> = puzzle.part1.parse("a,b")
        assertEquals(2, puzzle.part1.solve(parsed))
        val erased: Puzzle = puzzle
        assertEquals(6, erased.part2.run("abc"))
    }
}

private class ToyPuzzle : TypedPuzzle<String, Int> {
    override fun parse1(input: String): String = input.trimEnd()
    override fun part1(data: String): Any = data.uppercase()
    override fun parse2(input: String): Int = input.trimEnd().length
    override fun part2(data: Int): Any = data
}

private class TraceReadyToyPuzzle(val trace: TraceSink = TraceSink.NONE) : Puzzle {
    override val part1 = object : PuzzlePart<String> {
        override fun parse(input: String): String = input
        override fun solve(data: String): Any {
            trace.emit("synthetic") { mapOf("value" to data) }
            return data
        }
    }
    override val part2 = part1
}
