package aoc.lib

/** Lazily yields all nonempty combinations, ordered by size and then by input position. */
fun <T> allCombinations(items: List<T>): Sequence<List<T>> =
    selections(items, 1..items.size, Selection.COMBINATION)

/**
 * Lazily yields combinations with repetition up to [upToSize], ordered by size and
 * then by input position. Equal values at different input positions are not deduplicated.
 * Set [includeEmptySet] to include the empty combination. [upToSize] must be nonnegative.
 */
fun <T> allCombinationsWithReplacement(
    items: List<T>,
    upToSize: Int,
    includeEmptySet: Boolean = false,
): Sequence<List<T>> {
    require(upToSize >= 0) { "upToSize must be nonnegative" }
    val minSize = if (includeEmptySet) 0 else 1
    return selections(items, minSize..upToSize, Selection.WITH_REPLACEMENT)
}

/**
 * Lazily yields all ordered lists of length [size] drawn from [items], allowing repeats.
 * A size of zero yields one empty list. [size] must be nonnegative.
 */
fun <T> cartesianProduct(items: List<T>, size: Int): Sequence<List<T>> {
    require(size >= 0) { "size must be nonnegative" }
    return selections(items, size..size, Selection.PRODUCT)
}

private enum class Selection {
    COMBINATION, WITH_REPLACEMENT, PRODUCT,
}

private fun <T> selections(
    items: List<T>,
    sizes: IntRange,
    selection: Selection,
): Sequence<List<T>> = sequence {
    val current = mutableListOf<T>()

    suspend fun SequenceScope<List<T>>.visit(start: Int, remaining: Int) {
        if (remaining == 0) {
            yield(current.toList())
            return
        }

        val last = if (selection == Selection.COMBINATION) items.size - remaining else items.lastIndex
        for (index in start..last) {
            current.add(items[index])
            val next = when (selection) {
                Selection.COMBINATION -> index + 1
                Selection.WITH_REPLACEMENT -> index
                Selection.PRODUCT -> 0
            }
            visit(next, remaining - 1)
            current.removeAt(current.lastIndex)
        }
    }

    for (size in sizes) visit(0, size)
}
