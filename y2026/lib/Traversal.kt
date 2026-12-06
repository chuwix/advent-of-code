package aoc.lib

enum class DfsDecision { EXPAND, PRUNE, STOP }

/**
 * Lazily visits [start] and its descendants in depth-first preorder, following siblings
 * in the order returned by [nextPaths].
 *
 * [decide] runs once for each accepted node before it is yielded. Every accepted node
 * is yielded, including one marked [DfsDecision.PRUNE] (skip its children) or
 * [DfsDecision.STOP] (end the traversal). Only expanded nodes call [nextPaths].
 *
 * The first node for each [visitKey] wins, even if pruned. If expansion depends on path
 * state, include that state in the key. By default the node itself is the key.
 * Pass `visitKey = null` to allow revisits, which can loop on cycles.
 */
fun <T> dfs(
    start: T,
    nextPaths: (T) -> Iterable<T>,
    decide: (T) -> DfsDecision = { DfsDecision.EXPAND },
    visitKey: ((T) -> Any?)? = { it },
): Sequence<T> = sequence {
    val seen = if (visitKey != null) mutableSetOf<Any?>() else null
    val pending = ArrayDeque<Iterator<T>>()
    pending.addLast(listOf(start).iterator())

    while (pending.isNotEmpty()) {
        val siblings = pending.last()
        if (!siblings.hasNext()) {
            pending.removeLast()
            continue
        }

        val node = siblings.next()
        if (visitKey != null && !checkNotNull(seen).add(visitKey(node))) continue

        val decision = decide(node)
        yield(node)
        when (decision) {
            DfsDecision.EXPAND -> pending.addLast(nextPaths(node).iterator())
            DfsDecision.PRUNE -> Unit
            DfsDecision.STOP -> return@sequence
        }
    }
}
