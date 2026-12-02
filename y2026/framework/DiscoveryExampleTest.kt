package aoc

import java.nio.file.Files
import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

private class DiscoveryExample : TypedPuzzle<String, String> {
    override fun parse1(input: String): String = input.trimEnd()
    override fun part1(data: String): Any = data.uppercase()

    override fun parse2(input: String): String = input.trimEnd()
    override fun part2(data: String): Any = data.length
}

class DiscoveryExampleTest {
    private fun input(): String =
        Files.readString(projectDirectory().resolve("framework/fixtures/d99/input.txt"))

    @Test
    fun `part 1 synthetic example`() {
        val day = DiscoveryExample()
        assertEquals("SYNTHETIC", day.part1(day.parse1(input())))
    }

    @Test
    fun `part 2 synthetic example`() {
        val day = DiscoveryExample()
        assertEquals(9, day.part2(day.parse2(input())))
    }
}
