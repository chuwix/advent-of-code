package aoc

private class DiscoveryExample : Puzzle {
    override fun part1(input: String): Any = input.trimEnd().uppercase()
    override fun part2(input: String): Any = input.trimEnd().length
}

class DiscoveryExampleTest : DayChecks(99, ::DiscoveryExample, projectDirectory().resolve("framework/fixtures"))
