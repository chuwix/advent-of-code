package aoc.lib

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class FormattingTest {
    @Test
    fun `formats small integers without a suffix`() {
        assertEquals("0", 0.formatShort())
        assertEquals("999", 999.formatShort())
        assertEquals("-999", (-999).formatShort())
    }

    @Test
    fun `rounds to one decimal place and omits trailing zeroes`() {
        assertEquals("1k", 1_000.formatShort())
        assertEquals("1.2k", 1_249.formatShort())
        assertEquals("1.3k", 1_250.formatShort())
        assertEquals("-1.3k", (-1_250).formatShort())
        assertEquals("999.9k", 999_949.formatShort())
        assertEquals("1m", 999_950.formatShort())
    }

    @Test
    fun `supports suffixes through exa and the full signed range`() {
        assertEquals("-2.1g", Int.MIN_VALUE.formatShort())
        assertEquals("2.5t", 2_500_000_000_000L.formatShort())
        assertEquals("1p", 999_950_000_000_000L.formatShort())
        assertEquals("9.2e", Long.MAX_VALUE.formatShort())
        assertEquals("-9.2e", Long.MIN_VALUE.formatShort())
    }
}
