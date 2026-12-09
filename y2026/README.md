# Advent of Code 2026

Open `y2026` as a Gradle project in IntelliJ IDEA. The build uses JDK 26 as its toolchain. The Gradle wrapper downloads its pinned distribution on first use; dependencies come from Maven Central.

## Daily workflow

1. Create a day with `./gradlew newDay -Pday=2`. This generates solution stubs and four ordinary JUnit tests, then downloads available task parts and your personal input and extracts recognized examples. Day 1 already exists: use `./gradlew fetchDay -Pday=1` to refresh its downloads.
2. Review the generated example tests. Downloads populate and enable untouched example templates when the task has a supported, unambiguous input/result pairing. Recognized inputs are saved directly to `input_test.txt` and `input_test_p2.txt`, without duplicate candidate files. Other examples remain disabled with a review message; their text and code blocks remain available in `task.html` for manual selection.
3. Implement your solution in `dNN/DayNN.kt`. The non-generic `Puzzle` exposes `part1` and `part2`, each a `PuzzlePart<Data>` with `parse(input)` and `solve(data)`. Replace each scaffolded `String` type with that part's parsed type. Parsers receive raw input text, preserving whitespace and the trailing newline. `PuzzlePart.run` feeds the typed parse result into its solver without casts. Parsing and solving logic remain yours to implement. Existing days may retain the `TypedPuzzle` compatibility adapter.
4. Tests call `runDay` with parameters and assert its returned answer separately. For remaining disabled templates, replace `REPLACE_WITH_EXPECTED` with a known expected answer and remove that method's `@Disabled`. Personal-input expectations are always user-provided. Templates compare answer strings; ordinary typed assertions are also supported. Tests can call a part's parser and solver directly for more focused checks or custom arguments.
5. Run a test from its IntelliJ gutter icon or use `./gradlew test --tests 'y2026.d01.Day01Test'`. Run the complete suite with `./gradlew test`.

Each day keeps its source, tests, and fixtures together:

```text
d01/
├── Day01.kt
├── Day01Test.kt
├── input.txt
├── input_test.txt       # optional chosen example
├── input_test_p2.txt    # optional separate part-two example
└── task.html
```

Put reusable Kotlin helpers and their tests in `lib/`, under the `aoc.lib` package. Gradle compiles them alongside the day sources, so a day can import a helper directly (for example, `import aoc.lib.cartesianProduct`). Keep runner and scaffolding code in `framework/` and puzzle-specific logic in its day directory.

`readInput(day, filename)` reads a fixture relative to that day; its default filename is `input.txt`. There is no case manifest or required test superclass. Missing fixtures, incorrect expectations, and unimplemented code fail enabled tests. Only explicitly disabled templates are skipped; no puzzle exceptions are converted into skips.

`runDay(day, part, input, filename = null)` requires an explicit input kind and derives its fixture from that kind and the part:

| Input kind | Part 1 | Part 2 |
| --- | --- | --- |
| `EXAMPLE_SHARED` | `input_test.txt` | `input_test.txt` |
| `EXAMPLE` | `input_test.txt` | `input_test_p2.txt` |
| `REAL_SHARED` | `input.txt` | `input.txt` |
| `REAL` | `input.txt` | `input_p2.txt` |

An explicit `filename` overrides this selection, but the input kind must still be supplied. Missing fixtures fail without fallback. The downloader does not duplicate real inputs; create `input_p2.txt` yourself when needed. Recognized task examples are copied into the corresponding part-specific example fixture without overwriting existing content. Generated tests explicitly select `EXAMPLE` or `REAL_SHARED`; choose `EXAMPLE_SHARED` when both parts should read `input_test.txt`.

For inline examples, use `runDay(day = 3, part = 1, input = text)` with a raw `String`. This overload preserves the text and runs the selected part's parser and solver through the same path as file-based tests, without reading a fixture. Assert the returned result separately.

## Run an unknown answer

Use the runner, not a test with an unknown expectation:

```sh
./gradlew runDay -Pday=1 -Ppart=1 -Pkind=REAL_SHARED
./gradlew runDay -Pday=1 -Ppart=1 -Pkind=EXAMPLE
./gradlew runDay -Pday=1 -Ppart=2 -Pkind=EXAMPLE_SHARED
./gradlew runDay -Pday=1 -Ppart=2 -Pkind=REAL
./gradlew runDay -Pday=1 -Ppart=1 -Pkind=EXAMPLE -Pinput=custom-example.txt
```

The `runDay` function returns the answer without printing, asserting, or submitting it. The CLI prints the returned answer and elapsed time (including loading and parsing). It resolves the scaffolded `y2026.dNN.DayNN` class, so no solution registry needs maintaining. Failures propagate normally. After you independently verify an answer, record it in the corresponding test and enable that test as a regression check.

## Visualization dashboard

Start a local dashboard for both parts of Days 3 and 6:

```sh
./gradlew visualize
# Start and open in the default browser (including from an IDE Gradle run configuration):
./gradlew visualize -Popen
# Optional: generate a standalone offline dashboard and every recording:
./gradlew visualize -Poffline -Popen
```

Run from `y2026/`. Startup only builds the catalog, not the recordings. The dashboard offers all examples and personal inputs
for each part. Day 3 includes its canonical examples plus all 16 additional regression
examples; Day 6 includes its canonical example for each part. Select an input independently
under each part, then click **Run**. The local JVM records only that selection and opens
the replay. **Run** reuses its recording for the current server session; **Run again**
records it afresh. Use **All visualizations** to return. After editing solver code,
restart the Gradle task to compile and run the new code. Stop the IDE task to shut down
the server. Requests are processed sequentially, so a long recording can delay other requests.

The server binds only to `127.0.0.1` on a random port. It accepts registered selections,
not arbitrary commands or file paths. Run requests require a session token and reject
foreign origins/hosts. Recordings live under ignored `build/visualizer/live-<session>/`.
Restarting creates a new cache; it never reuses stale recordings from an older build.

`-Poffline` retains the standalone export under `build/visualizer/dashboard/` and runs
every selection up front. **Recordings contain selected-input data**; share deliberately.
Explicit `-Pkind=EXAMPLE` or `-Pkind=REAL_SHARED` limits the offered input kind.
No frontend dependencies are required; the local server uses the JDK.
Add `-Popen` to launch the dashboard in your default browser.
Without it, no browser is launched. If launching is unavailable, the task prints a
warning and a URL you can open manually. In the IDE, select the `y2026`
Gradle project and enter `visualize -Popen` as the tasks and arguments.

Day 3 shows recorded candidate corners, rejected and accepted squares, and rotation
steps for Part 2. A missing corner is marked in pink; accepted squares remain outlined
in purple. Corner occupancy is displayed for the whole candidate, not as a sequence
of individual short-circuited checks. The player does not determine whether a square matches.
Export streams observations to disk. Day 3 candidate runs store initial coordinates,
coordinate deltas and occupancy/result masks, preserving every attempt without retaining
millions of event maps. The browser indexes accepted attempts and seeks within these runs
without expanding them. Personal traces can still be large (about 129 MB for Day 3 Part 2).

### Standalone Day 6 export

Export a recording of the existing solver and open the printed `index.html` path in a browser:

```sh
./gradlew visualizeDay06 -Ppart=1 -Pkind=EXAMPLE
./gradlew visualizeDay06 -Ppart=2 -Pkind=EXAMPLE
# Use the recorded personal-input configuration:
./gradlew visualizeDay06 -Ppart=2 -Pkind=REAL_SHARED
# Open this replay automatically:
./gradlew visualizeDay06 -Ppart=2 -Pkind=REAL_SHARED -Popen
```

Run these commands from `y2026/` (or this worktree's `y2026/`). Output is under
`build/visualizer/`, works offline, and needs no web server or frontend dependencies.
For this standalone command the input kind is required. Example kinds use the task's example anchors and target;
real kinds use `Day06`'s personal configuration. Normal tests and runs do not record.

The player supports play/pause, restart, forward/back steps, seeking, speed, node labels,
drag-to-pan and scroll-to-zoom. Part 1 keeps a stable graph layout and displays degrees
and removal batches. Part 2 shows row assembly, orientation attempts, anchor positions
(outlined squares), attempted translations, and the matched target. A fit view includes
all recorded positions so the camera does not jump between frames. Use Fit view to
zoom into the current frame.

Recording captures copied values at observation points without changing the algorithm.
Graph playback restores periodic state checkpoints; grid playback uses indexed candidate runs.
Neither runs the solver.
Generated recordings contain selected-input data; share them deliberately.
Recorder tests run with `./gradlew test`; synthetic playback tests run with
`node --test framework/visualizer/timeline.test.cjs` from `y2026/`.
For a real-browser control smoke test after exporting, run
`node framework/visualizer/browser-smoke.cjs build/visualizer/day06-part2-example /path/to/chrome /path/to/temporary-profile`.
This uses a deterministic animation clock and checks playback, pause, step, restart,
and seek controls in headless Chrome. The profile must be a disposable test profile,
not your normal browser profile. A screenshot is saved beside the exported page.
The same smoke runner accepts a dashboard export directory or any of its replay
subdirectories. Dashboard checks cover day filtering and part links; replay checks
cover controls, labels, pan/zoom and the dashboard back link when present.

### Adding a visualization

Register the day and its recorder-aware puzzle factory in `framework/Visualize.kt`.
Register additional examples with that day's `examples` provider. Day 3 tests and
exports share `d03/Day03Examples.kt` so fixture text cannot drift between them.
Record copied-value observations through the optional `TraceSink`, leaving solver
decisions unchanged. Add event application in `framework/visualizer/timeline.js`
and register a renderer keyed by the initial event type in `window.Renderers`.
Renderers provide drawing, bounds, descriptions, detail values and legend labels;
`player.js` owns shared playback and camera controls. Include the new renderer asset
in `exportReplay` and `index.html`, then add recorder, replay and browser checks.

## Privacy and portability

Task HTML, inputs, examples, and fixtures are intentionally tracked for reproducibility. Existing 2025 files are unchanged. Framework tests use synthetic inputs and injectable implementations, without contacting AoC or calculating puzzle answers.

### Download authentication and part two

Install/unlock the 1Password CLI (`op`) and authorize it when prompted. Downloads use `op --account my.1password.eu read 'op://Private/Advent of Code/session'` directly into memory. This explicitly selects the personal account rather than the work account. This is the AoC browser session cookie from signing in via GitHub as **`chuwix`**, not a GitHub CLI token. Never paste it into chat or put it in Git, command arguments, or logs. If the cookie expires, replace that field after signing in again. A missing credential still allows public task downloads.

Run `./gradlew fetchDay -Pday=N` after unlocking part two. It refreshes `task.html` with both available parts and adds missing example files, but never overwrites existing inputs, examples, solution code, user-edited test methods, or other local fixtures. It can populate untouched generated example methods for newly available parts. It never submits answers. A public-only refresh will not replace a two-part task with just part one. Existing input is cached; requests are only made on explicit scaffold/refresh commands, without polling or retries. Locked pages and unsuccessful input responses are not saved as fixtures.

Automatic test population requires exactly one code block in the part and exactly one later emphasized inline-code value introduced by `gives`, `answer is`, `result is`, `produce`, or `produces`. Part two may instead explicitly reference the `example list above`, `same example`, or `example above` when part one has exactly one input block. The reused input is saved to `input_test_p2.txt`. This is a limited prose recognizer, not a general interpretation of puzzle text. Multiple input blocks, unstated results, and other wording need review by you or an agent under `AGENTS.md`; expected results must come from the task, never from executing a solution. Existing differing fixtures and edited test methods are preserved. Relative links in `task.html` refer to the original AoC site.

All Kotlin sources remain in Gradle's test source set so each day's files can live together. There is no standalone application source set. Paths resolve from the project directory, not a fixed checkout location; for a non-Gradle IDE test runner, open `y2026` as the project or set `-Daoc.projectDir=<path-to-y2026>`.

## Agent boundary

See the root `AGENTS.md` for the full boundary. The user writes puzzle-solving logic. Agents may restructure existing solutions without changing their behavior (including splitting parts into separate files), help with language and build issues, and run verification checks. Agents must not implement missing puzzle logic or puzzle-logic fixes; they may explain algorithms and bugs when asked.
