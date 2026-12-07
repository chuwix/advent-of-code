package aoc.lib

import y2026.d05.Operation

enum class Orientation {
    IDENTITY,
    ROTATE_90,
    ROTATE_180,
    ROTATE_270,
    REFLECT,
    REFLECT_ROTATE_90,
    REFLECT_ROTATE_180,
    REFLECT_ROTATE_270;

    companion object {
        fun <T> getTransformFor(grid: List<List<T>>): (Pair<Int, Int>, Orientation) -> Pair<Int, Int> {
            return { point, orientation -> transform(point, orientation, grid[0].size, grid.size) }
        }

        fun transform(point: Pair<Int, Int>, orientation: Orientation, width: Int, height: Int): Pair<Int, Int> {
            require(point.first in 0 until width && point.second in 0 until height) {
                "Point $point is outside the ${width}x$height grid"
            }
            return when (orientation) {
                IDENTITY -> point
                ROTATE_90 -> point.flip(Axis.X, width, height).transpose()
                ROTATE_180 -> point.flip(Axis.X, width, height).flip(Axis.Y, width, height)
                ROTATE_270 -> point.flip(Axis.Y, width, height).transpose()
                REFLECT -> point.flip(Axis.Y, width, height)
                REFLECT_ROTATE_90 -> point.flip(Axis.Y, width, height)
                    .flip(Axis.X, width, height).transpose()

                REFLECT_ROTATE_180 -> point.flip(Axis.X, width, height)
                REFLECT_ROTATE_270 -> point.transpose()
            }
        }
    }
}
