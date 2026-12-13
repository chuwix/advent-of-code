package aoc.lib

private val shortNumberSuffixes = arrayOf("", "k", "m", "g", "t", "p", "e")

fun Int.formatShort(): String = toLong().formatShort()

/** Formats in powers of 1000, rounding ties away from zero to at most one decimal place. */
fun Long.formatShort(): String {
    if (this in -999L..999L) return toString()

    val magnitude = if (this < 0) 0uL - toULong() else toULong()
    var scale = 1_000uL
    var unit = 1
    while (unit < shortNumberSuffixes.lastIndex && magnitude / scale >= 1_000uL) {
        scale *= 1_000uL
        unit++
    }

    val tenth = scale / 10uL
    val rounded = (magnitude + tenth / 2uL) / tenth
    val sign = if (this < 0) "-" else ""
    if (rounded == 10_000uL && unit < shortNumberSuffixes.lastIndex) {
        return "${sign}1${shortNumberSuffixes[unit + 1]}"
    }

    val decimal = rounded % 10uL
    val fraction = if (decimal == 0uL) "" else ".$decimal"
    return "$sign${rounded / 10uL}$fraction${shortNumberSuffixes[unit]}"
}
