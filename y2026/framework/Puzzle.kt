package aoc

interface PuzzlePart<Data> {
    fun parse(input: String): Data
    fun solve(data: Data): Any

    fun run(input: String): Any = solve(parse(input))
}

interface Puzzle {
    val part1: PuzzlePart<*>
    val part2: PuzzlePart<*>
}

// Compatibility for existing days with separate parse1/part1 and parse2/part2 methods.
interface TypedPuzzle<Data1, Data2> : Puzzle {
    fun parse1(input: String): Data1
    fun part1(data: Data1): Any
    fun parse2(input: String): Data2
    fun part2(data: Data2): Any

    override val part1: PuzzlePart<Data1>
        get() = object : PuzzlePart<Data1> {
            override fun parse(input: String): Data1 = parse1(input)
            override fun solve(data: Data1): Any = this@TypedPuzzle.part1(data)
        }

    override val part2: PuzzlePart<Data2>
        get() = object : PuzzlePart<Data2> {
            override fun parse(input: String): Data2 = parse2(input)
            override fun solve(data: Data2): Any = this@TypedPuzzle.part2(data)
        }
}
