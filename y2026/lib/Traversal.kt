package aoc.lib

enum class DfsDecision { EXPAND, PRUNE, STOP }

enum class BfsDecision { EXPAND, PRUNE, STOP }

/** A node and the number of edges traversed from a starting node. */
data class BfsVisit<T>(val node: T, val distance: Int)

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

/**
 * Returns the first depth-first path from [start] to a node matching [isGoal], including
 * both endpoints, or `null` if none is reachable. The path is not necessarily shortest.
 * Successors are explored in [nextPaths] order, visiting each stable [visitKey] once.
 * The search runs immediately; the returned sequence yields the path lazily.
 */
fun <T> dfsPath(
    start: T,
    nextPaths: (T) -> Iterable<T>,
    isGoal: (T) -> Boolean,
    visitKey: (T) -> Any? = { it },
): Sequence<T>? = dfs(
    start = PathStep(start),
    nextPaths = { it.successors(nextPaths) },
    visitKey = { visitKey(it.node) },
).firstOrNull { isGoal(it.node) }?.toPath()

/**
 * Returns a shortest path by hop count from [start] to a node matching [isGoal], including
 * both endpoints, or `null` if none is reachable. Ties follow [nextPaths] order.
 * Successor collections must be finite, and each stable [visitKey] is visited once.
 * The search runs immediately; the returned sequence yields the path lazily.
 */
fun <T> bfsShortestPath(
    start: T,
    nextPaths: (T) -> Iterable<T>,
    isGoal: (T) -> Boolean,
    visitKey: (T) -> Any? = { it },
): Sequence<T>? = bfs(
    start = PathStep(start),
    nextPaths = { it.successors(nextPaths) },
    visitKey = { visitKey(it.node) },
).firstOrNull { isGoal(it.node.node) }?.node?.toPath()

private class PathStep<T>(val node: T, private var link: PathStep<T>? = null) {
    fun successors(nextPaths: (T) -> Iterable<T>): Iterable<PathStep<T>> =
        nextPaths(node).asSequence().map { PathStep(it, this) }.asIterable()

    fun toPath(): Sequence<T> {
        // The search is done, so the winning chain can be rewired from start to goal.
        var current: PathStep<T>? = this
        var head: PathStep<T>? = null
        while (current != null) {
            val previous = current.link
            current.link = head
            head = current
            current = previous
        }
        return generateSequence(head) { it.link }.map { it.node }
    }
}

/** Lazily visits [start] and its successors in breadth-first order. See the multi-source overload. */
fun <T> bfs(
    start: T,
    nextPaths: (T) -> Iterable<T>,
    decide: (T) -> BfsDecision = { BfsDecision.EXPAND },
    visitKey: ((T) -> Any?)? = { it },
): Sequence<BfsVisit<T>> = bfs(starts = listOf(start), nextPaths, decide, visitKey)

/**
 * Lazily visits all [starts] at distance zero, then traverses by increasing hop count.
 * Ties follow the order of [starts] and the order returned by [nextPaths]. Without pruning
 * or early stopping, each reachable node's first visit is at its shortest distance from any start.
 * Supply finite start and successor collections. Empty [starts] yield nothing.
 *
 * [decide] runs before a node is yielded. Both [BfsDecision.PRUNE] and [BfsDecision.STOP]
 * still yield the node, then skip its successors or end the traversal, respectively.
 * [nextPaths] runs only when iteration resumes after yielding an expanded node.
 *
 * The first discovery for each [visitKey] wins, even if pruned. The key defaults to the node
 * itself. Use a stable key for mutable nodes, or pass `visitKey = null` to allow revisits.
 */
fun <T> bfs(
    starts: Iterable<T>,
    nextPaths: (T) -> Iterable<T>,
    decide: (T) -> BfsDecision = { BfsDecision.EXPAND },
    visitKey: ((T) -> Any?)? = { it },
): Sequence<BfsVisit<T>> = sequence {
    val seen = mutableSetOf<Any?>()
    val pending = ArrayDeque<BfsVisit<T>>()

    fun enqueue(node: T, distance: Int) {
        if (visitKey == null || seen.add(visitKey(node))) {
            pending.addLast(BfsVisit(node, distance))
        }
    }

    for (start in starts) enqueue(start, 0)
    while (pending.isNotEmpty()) {
        val visit = pending.removeFirst()
        val decision = decide(visit.node)
        yield(visit)
        when (decision) {
            BfsDecision.EXPAND -> for (next in nextPaths(visit.node)) enqueue(next, visit.distance + 1)
            BfsDecision.PRUNE -> Unit
            BfsDecision.STOP -> return@sequence
        }
    }
}
