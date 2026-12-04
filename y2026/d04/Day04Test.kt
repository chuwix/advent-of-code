package y2026.d04

import aoc.InputKind
import aoc.runDay
import kotlin.test.assertEquals
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class Day04Test {
    @Test
    fun `part 1 example`() {
        val result = runDay(day = 4, part = 1, input = InputKind.EXAMPLE)
        assertEquals("16", result.toString())
    }

    @Test
    fun `part 1 repeating barcode example`() {
        assertEquals("3", runDay(day = 4, part = 1, input = "rgbrgbrgbr").toString())
    }

    @Test
    fun `part 1 leading illegible color example`() {
        assertEquals("2", runDay(day = 4, part = 1, input = "?rv").toString())
    }

    @Test
    fun `part 1 five instructions example`() {
        assertEquals("5", runDay(day = 4, part = 1, input = "o??v???y").toString())
    }

    @Test
    fun `part 1 four instructions example`() {
        assertEquals("4", runDay(day = 4, part = 1, input = "??bg?v??").toString())
    }

    @Test
    fun `part 1 single known color example`() {
        assertEquals("1", runDay(day = 4, part = 1, input = "??b?????").toString())
    }

    @Test
    fun `part 1 fully illegible barcode example`() {
        assertEquals("1", runDay(day = 4, part = 1, input = "???").toString())
    }

    @Test
    fun `part 1 personal input`() {
        val result = runDay(day = 4, part = 1, input = InputKind.REAL_SHARED)
        assertEquals("8139", result.toString())
    }

    @Test
    fun `part 2 example`() {
        val result = runDay(day = 4, part = 2, input = InputKind.EXAMPLE)
        assertEquals("16", result.toString())
    }

    @Test
    fun `part 2 single line example`() {
        val input = "rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r"
        assertEquals("16", runDay(day = 4, part = 2, input = input).toString())
    }

    @Test
    fun `part 2 personal input`() {
        val result = runDay(day = 4, part = 2, input = InputKind.REAL_SHARED)
        assertEquals("1687", result.toString())
    }
}
