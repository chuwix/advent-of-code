package y2026.d03

data class SquareExample(val name: String, val input: String)

/** Additional task examples, shared by regression tests and visualization exports. */
object Day03Examples {
    private fun example(name: String, vararg rows: String) = SquareExample(name, rows.joinToString("\n"))

    val part1 = listOf(
        example("One square, example 2", ".#..#", ".....", ".....", ".#..#", "....."),
        example("One square, example 3", ".....", ".....", ".##..", ".##..", "....."),
        example("One square, example 4", "#.###", ".##.#", "##.##", ".#.#.", ".##.#"),
        example("Two squares, example 1", "#..#", ".##.", ".##.", "#..#"),
        example("Two squares, example 2", "#...#", ".....", "..#.#", ".....", "#.#.#"),
        example("Two squares, example 3", "#...#..", ".......", "..#...#", ".......", "#...#..", ".......", "..#...#"),
        example("Two squares, example 4", ".##..", ".##.#", ".....", "#.##.", "..##."),
        example("Five squares", "#.#.#", ".....", "#.#.#", ".....", "#.#.#"),
        example("Thirty squares", "#####", "#####", "#####", "#####", "#####"),
    )
    val part2 = listOf(
        example("One square, example 2", ".#...", "....#", ".....", "#....", "...#."),
        example("One square, example 3", "..#..", ".....", "#...#", ".....", "..#.."),
        example("One square, example 4", "....#..", ".......", "#......", ".......", "......#", ".......", "..#...."),
        example("Six squares, example 1", "#..#..#", ".......", ".......", "#..#..#", ".......", ".......", "#..#..#"),
        example("Six squares, example 2", "..#....", "....#..", ".#....#", "...#...", "#....#.", "..#....", "....#.."),
        example("Five squares", "#.###", ".##.#", "##.##", ".#.#.", ".##.#"),
        example("196 squares", "#######", "#######", "#######", "#######", "#######", "#######", "#######"),
    )
}
