package y2026.d02

import aoc.InputKind
import aoc.runDay
import kotlin.test.assertEquals
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class Day02Test {
    @Test
    fun `part 1 example`() {
        val result = runDay(day = 2, part = 1, input = InputKind.EXAMPLE)
        assertEquals("16", result.toString())
    }

    @Test
    fun `part 1 additional example roygbv`() {
        assertEquals("11", Day02().part1.run("roygbv").toString())
    }

    @Test
    fun `part 1 additional example vbgyor`() {
        assertEquals("30", Day02().part1.run("vbgyor").toString())
    }

    @Test
    fun `part 1 additional example vvvvvv`() {
        assertEquals("35", Day02().part1.run("vvvvvv").toString())
    }

    @Test
    fun `part 1 personal input`() {
        val result = runDay(day = 2, part = 1, input = InputKind.REAL_SHARED)
        assertEquals("3790", result.toString())
    }

    @Test
    fun `part 2 example`() {
        val result = runDay(day = 2, part = 2, input = InputKind.EXAMPLE)
        assertEquals("32", result.toString())
    }

    @Test
    fun `part 2 additional example vrvbvg`() {
        assertEquals("33", Day02().part2.run("vrvbvg").toString())
    }

    @Test
    fun `part 2 additional example groovyyoyo`() {
        assertEquals("55", Day02().part2.run("groovyyoyo").toString())
    }

    @Test
    fun `part 2 additional example roygbvroygbvroygbv`() {
        assertEquals("103", Day02().part2.run("roygbvroygbvroygbv").toString())
    }

    @Test
    fun `part 2 personal input`() {
        val result = runDay(day = 2, part = 2, input = InputKind.REAL_SHARED)
        assertEquals("6409", result.toString())
    }
}
