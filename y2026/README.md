# Advent of Code 2026

Kotlin/JVM puzzle solutions, per-day JUnit regressions, download/scaffolding tools, and a computation-replay dashboard. Puzzle-solving logic is user-owned.

## Getting started

Open **`y2026/` as the Gradle project** in IntelliJ IDEA, including when using a worktree. The build uses JDK 26. The wrapper downloads its pinned Gradle distribution; dependencies come from Maven Central. Run the commands below from `y2026/`, not the repository root.

[SMTInterpol](https://ultimate.informatik.uni-freiburg.de/smtinterpol/) provides a pure-Java SMT solver. No native library setup is needed. Verify it with `./gradlew test --tests aoc.lib.smt.SmtSmokeTest`.

## Puzzle days

Each `dNN/` contains its solution, tests, task description and input fixtures. `framework/` provides shared tooling; `lib/` contains reusable Kotlin utilities.

```sh
./gradlew newDay -Pday=8             # Scaffold and download a new day
./gradlew fetchDay -Pday=8           # Refresh available task parts and missing fixtures
./gradlew test                      # All regressions
./gradlew test --tests 'y2026.d03.*' # One day
./gradlew runDay -Pday=3 -Ppart=1 -Pkind=REAL_SHARED
```

Downloads require an unlocked personal 1Password account for authenticated input. They do not overwrite existing solutions or fixtures and never submit answers. Review generated example tests before implementing your solution; personal-answer expectations remain user-provided. See [download setup and maintenance](MAINTAINING.md#downloads-and-scaffolding).

The runner requires an explicit input kind:

| Kind | Part 1 | Part 2 |
| --- | --- | --- |
| `EXAMPLE` | `input_test.txt` | `input_test_p2.txt` |
| `EXAMPLE_SHARED` | `input_test.txt` | `input_test.txt` |
| `REAL_SHARED` | `input.txt` | `input.txt` |
| `REAL` | `input.txt` | `input_p2.txt` |

Use `-Pinput=filename` to override the selected fixture. Missing files fail without fallback. The CLI prints the returned answer and elapsed time; tests can also run from their IDE gutter icons.

## Visualization dashboard

Both parts of Days 3 and 6 have interactive replays with all their examples and personal-input choices. Day 3 shows square candidates and corner occupancy; Day 6 shows graph pruning and reconstruction. Controls include play/pause, restart, forward/back steps, seek, speed, labels, fit view and pan/zoom.

Day 7 adds a diagnostic dependency replay: evaluation requests, candidate rules, cached coordinates, cycle-blocked branches and unresolved results. Arrows mean **“needs”**; both branches of a `Between` rule are required. The renderer never invents reverse rules or solves coordinates. Inspect a label (default: the selected part's target) to see its incident relationships, or disable focus to view the full graph. Layout positions are not puzzle coordinates; resolved coordinates appear beside labels. Part 2 has personal input only because the task supplies no example for `X`.

A Day 7 evaluation exception after graph recording begins produces a complete replay marked **FAILED DIAGNOSTIC — no answer**, so you can inspect the path that failed. Normal CLI/test runs still throw. Failures before recording starts remain recording errors.

In the IDE's Gradle configuration, use **`visualize -Popen`**. From a terminal:

```sh
./gradlew visualize -Popen
```

Startup runs no solutions. Choose an input under a part and click **Run** to record that selection. Later runs reuse the session's recording; **Run again** regenerates it. The player replays observations, not the solver. Keep the Gradle task running while using the dashboard, and stop it to shut down. Restart after code edits to load the newly compiled code. Stopping may report process-termination exit code 143.

The server listens on loopback at the printed URL. Without `-Popen`, no browser is launched. Requests are sequential, so long recordings can delay other requests. Personal Day 3 Part 2 recordings can still be large (about 129 MB).

For a standalone offline dashboard, generate every recording upfront:

```sh
./gradlew visualize -Poffline -Popen
```

Output is under `build/visualizer/dashboard/`. Add `-Pkind=EXAMPLE` to limit the dashboard to canonical examples, or `-Pkind=REAL_SHARED` for personal inputs. A standalone Day 6 export is also available:

```sh
./gradlew visualizeDay06 -Ppart=2 -Pkind=REAL_SHARED -Popen
```

Generated recordings contain selected-input data, including personal data when selected. Share them deliberately. Task HTML and puzzle fixtures are intentionally tracked for reproducibility; generated recordings are ignored.

## Maintenance

See [MAINTAINING.md](MAINTAINING.md) for structure, contracts, adding days or visualizations, diagnostics and verification. Agents must also read [AGENTS.md](AGENTS.md) and the [repository-wide rules](../AGENTS.md).
