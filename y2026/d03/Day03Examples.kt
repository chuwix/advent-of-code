package y2026.d03

data class SquareExample(val name: String, val input: String)

/** Additional task examples, shared by regression tests and visualization exports. */
object Day03Examples {
    val part1 = listOf(
        SquareExample("One square, example 2", """
            .#..#
            .....
            .....
            .#..#
            .....
        """.trimIndent()),
        SquareExample("One square, example 3", """
            .....
            .....
            .##..
            .##..
            .....
        """.trimIndent()),
        SquareExample("One square, example 4", """
            #.###
            .##.#
            ##.##
            .#.#.
            .##.#
        """.trimIndent()),
        SquareExample("Two squares, example 1", """
            #..#
            .##.
            .##.
            #..#
        """.trimIndent()),
        SquareExample("Two squares, example 2", """
            #...#
            .....
            ..#.#
            .....
            #.#.#
        """.trimIndent()),
        SquareExample("Two squares, example 3", """
            #...#..
            .......
            ..#...#
            .......
            #...#..
            .......
            ..#...#
        """.trimIndent()),
        SquareExample("Two squares, example 4", """
            .##..
            .##.#
            .....
            #.##.
            ..##.
        """.trimIndent()),
        SquareExample("Five squares", """
            #.#.#
            .....
            #.#.#
            .....
            #.#.#
        """.trimIndent()),
        SquareExample("Thirty squares", """
            #####
            #####
            #####
            #####
            #####
        """.trimIndent()),
    )
    val part2 = listOf(
        SquareExample("One square, example 2", """
            .#...
            ....#
            .....
            #....
            ...#.
        """.trimIndent()),
        SquareExample("One square, example 3", """
            ..#..
            .....
            #...#
            .....
            ..#..
        """.trimIndent()),
        SquareExample("One square, example 4", """
            ....#..
            .......
            #......
            .......
            ......#
            .......
            ..#....
        """.trimIndent()),
        SquareExample("Six squares, example 1", """
            #..#..#
            .......
            .......
            #..#..#
            .......
            .......
            #..#..#
        """.trimIndent()),
        SquareExample("Six squares, example 2", """
            ..#....
            ....#..
            .#....#
            ...#...
            #....#.
            ..#....
            ....#..
        """.trimIndent()),
        SquareExample("Five squares", """
            #.###
            .##.#
            ##.##
            .#.#.
            .##.#
        """.trimIndent()),
        SquareExample("196 squares", """
            #######
            #######
            #######
            #######
            #######
            #######
            #######
        """.trimIndent()),
    )
}
