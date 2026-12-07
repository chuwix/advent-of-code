package aoc.lib

/** The mirror line, not the coordinate that changes. */
enum class Axis { X, Y }

/** Mirrors this matrix across its middle: [Axis.X] swaps top and bottom, [Axis.Y] swaps left and right. */
fun <T> List<List<T>>.flip(axis: Axis): List<List<T>> = when (axis) {
    Axis.X -> reversed()
    Axis.Y -> map { it.reversed() }
}

/** Reflects an `(x, y)` point across the given axis through the origin. */
fun Pair<Int, Int>.flip(axis: Axis): Pair<Int, Int> = when (axis) {
    Axis.X -> first to -second
    Axis.Y -> -first to second
}

/** Mirrors a zero-based `(x, y)` grid position the same way as the matrix flip. */
fun Pair<Int, Int>.flip(axis: Axis, width: Int, height: Int): Pair<Int, Int> {
    require(first in 0 until width && second in 0 until height) { "Point $this is outside the ${width}x$height grid" }
    return when (axis) {
        Axis.X -> first to (height - 1 - second)
        Axis.Y -> (width - 1 - first) to second
    }
}
