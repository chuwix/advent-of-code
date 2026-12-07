package aoc.lib

/** Returns this rectangular matrix with rows and columns swapped. Rejects ragged rows. */
fun <T> List<List<T>>.transpose(): List<List<T>> {
    val width = firstOrNull()?.size ?: return emptyList()
    require(all { it.size == width }) { "Cannot transpose a matrix with unequal row lengths" }
    return List(width) { column -> map { row -> row[column] } }
}

/** Swaps the two coordinate components across the diagonal. */
fun <X, Y> Pair<X, Y>.transpose(): Pair<Y, X> = second to first
