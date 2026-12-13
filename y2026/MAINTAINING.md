# Maintaining the Kotlin project

Read the [repository agent rules](../AGENTS.md) and [Kotlin agent rules](AGENTS.md) first. These procedures preserve infrastructure and user-authored puzzle behavior; they do not authorize implementing puzzle logic or deriving answers. User commands and supported features live in [README.md](README.md).

## File ownership

| Location | Responsibility |
| --- | --- |
| `dNN/DayNN.kt`, optional part files | User-owned parser/solver, puzzle-specific configuration and observational hooks |
| `dNN/DayNNTest.kt` | Ordinary JUnit tests with independent assertions |
| `dNN/DayNNExamples.kt` when needed | Shared additional examples as named raw strings, not parsed data |
| `dNN/input_test.txt`, `input_test_p2.txt` | Canonical part examples, no duplicate candidate copies |
| `dNN/input.txt`, optional `input_p2.txt`, `task.html` | Downloaded personal fixtures and source task text |
| `lib/`, package `aoc.lib` | Reusable Kotlin helpers and their tests |
| `lib/smt/`, package `aoc.lib.smt` | Puzzle-independent SMTInterpol helpers and their tests |
| `framework/Puzzle.kt`, `Inputs.kt`, `RunDay.kt` | Typed execution, fixture resolution and CLI |
| Other `framework/*.kt` | Scaffolding, downloading, trace recording, visualization registration/export/server and infrastructure tests |
| `framework/visualizer/` | Shared dashboard/player, timeline, renderers, styles and browser/Node checks |
| `build/visualizer/` | Ignored generated pages, traces and session caches, never source files |

All Kotlin sources are in Gradle's test source set so solutions and their tests can live together. There is no application source set. Resolve paths from the selected project/worktree, never an absolute main-checkout path. For a non-Gradle IDE test runner, open `y2026/` or set `-Daoc.projectDir=<path-to-y2026>`.

## Day and test contracts

- A non-generic `Puzzle` exposes `part1` and `part2`, each a typed `PuzzlePart<Data>` with `parse(String)` and `solve(Data)`. `PuzzlePart.run` connects them without casts. `TypedPuzzle<Data1, Data2>` is compatibility for existing days, not a migration target.
- The scaffold starts with `String` parsed types; the user replaces them when implementing logic. Parsers receive raw text with whitespace and trailing newline preserved.
- `runDay(day, part, input = InputKind, filename = null)` resolves fixtures using the README's input-kind table. An explicit filename overrides the filename, not the requirement to pass the kind. Never silently fall back or duplicate real input.
- `runDay(day, part, input = text)` routes a raw string through the selected parser and solver without reading a file. Assert the returned value separately. The helper neither prints nor asserts; CLI timing includes loading and parsing.
- Keep ordinary JUnit methods, no assertion wrapper, mandatory superclass or case manifest. String expectations match scaffolded conventions; typed assertions and direct parser/solver checks are allowed. Missing fixtures, wrong expectations and unimplemented enabled tests fail; never convert puzzle exceptions into skips.
- Preserve all existing expectations. New example expectations come only from explicit task statements; personal expectations come only from the user. Keep ambiguous examples explicitly disabled with a review explanation. Use the runner, not a fake test expectation, for an unknown answer.
- Keep puzzle example input definitions out of test bodies. Canonical examples use the canonical files; additional examples use named raw multiline strings in `dNN/DayNNExamples.kt` or dedicated files. Tests and visualizations reference those same definitions. Parsing belongs in the part parser. Compare exact old/new text during extraction and retain separate tests and expectations. Synthetic infrastructure-test inputs may stay local to those tests. Existing days need not be mass-migrated; apply the arrangement when scaffolding or maintaining their examples.

### Scaffold completion checklist

The downloader/generator handles only its supported templates and recognized examples. Do not assume its output meets every convention below; complete missing structure without inventing puzzle logic:

1. Keep the generated typed part stubs, ordinary test methods and day-local fixtures. Extract any additional task examples into readable named definitions outside test bodies; populate all unambiguous task expectations.
2. Preserve the generated optional observation slot: a `TraceSink` constructor parameter defaulting to `TraceSink.NONE`, passed to extracted parts/helpers when needed. Keep no-argument construction for `loadPuzzle`. This slot requires no events, solver implementation, renderer or dashboard registration until visualization is requested; leave parser/solver placeholders unimplemented.
3. Keep the day reachable through the existing reflective `loadPuzzle` / `runDay` path. CLI and tests select the same `PuzzlePart.run` parser/solver; do not create a separate main with copied logic. Visualization factories may inject configuration and a sink but must use the same implementation.
4. Verify compilation and fixture/test wiring. An unimplemented user-owned solver may still fail enabled examples; report that honestly rather than deriving answers, disabling unambiguous examples or implementing logic. Do not claim passing puzzle tests before the user implements them.

## Downloads and scaffolding

From `y2026/`, run `./gradlew newDay -Pday=N` for a new day or `./gradlew fetchDay -Pday=N` for refresh/newly unlocked part two. Both compile the test sources first. Preserve the 2025 project and its separate tooling.

Authentication uses the 1Password CLI with personal account `my.1password.eu` and secret reference `op://Private/Advent of Code/session`. Install/unlock `op` and authorize the downloader's runtime lookup; do not print the secret as a setup check. The downloader reads it into memory; never paste, log or store the cookie in the repository. The default 1Password account may be work. A GitHub CLI token cannot authenticate AoC downloads. Replace an expired cookie in 1Password after browser login, not in project files.

The scaffold generates source stubs and four ordinary test templates. Downloads refresh available task HTML, add missing input/examples and populate untouched recognized example templates without overwriting user edits. Part two must be unlocked by the user; never submit answers automatically. A public-only refresh must not replace a two-part task with part-one-only HTML. Input is cached; failed/locked responses are not fixtures, and downloads occur only on explicit requests, not polling/retries. Relative links in task HTML refer to AoC.

The automatic recognizer requires one code block in a part and one later emphasized inline-code value introduced by `gives`, `answer is`, `result is`, `produce` or `produces`. Part two may explicitly reference the `example list above`, `same example` or `example above` when part one has one input block. This is deliberately limited, not a general task interpreter.

Before calling scaffolding complete, inspect `task.html` when recognition fails and cover every unambiguous input/result pair, including prose/list and inline-code examples. Save canonical inputs directly to `input_test.txt` / `input_test_p2.txt`, not duplicate `example-pN-M.txt` candidates. Explicit part-two reuse supplies its canonical fixture. Unselected blocks remain in `task.html`. Enable unambiguous tests; leave only genuinely ambiguous/unstated pairs disabled. Do not derive expected results by executing solutions. Do not manually read full personal `input.txt` files (at most 20 lines if needed).

## Visualization architecture and contracts

```text
registered day + part + raw input
  -> existing typed parser/solver + optional TraceSink
  -> copied-value observations -> streaming recording
  -> shared timeline + player + renderer
```

### Registration and inputs

`framework/Visualize.kt` owns `visualizations`, `Visualization`, `ReplayInput`, `replayInputs`, `exportReplay` and `exportDashboard`. A registration supplies the day, display text, additional-example provider and `(InputKind, TraceSink) -> Puzzle` factory. Keep puzzle-specific example/personal constructor configuration in that factory (Day 6 is the reference). `replayInputs` adds canonical examples and `REAL_SHARED` personal input per part; if a new day requires separate real input, extend the registration contract explicitly to represent `REAL`, not filename fallback or copying input.

Every additional example used by that part's tests must be selectable. Share its raw definition rather than copying text into the catalog or JavaScript. The current UI/export/server support both part numbers. Preserve stable unique input IDs; selection directory keys are `dayNN-partP-<input-id>`. The catalog contains `days[].parts[].inputs[]` with `id`, `name`, `href`; browser code must consume it, not maintain another day/input list.

### Observations and storage

Day 7 records `smt-problem` (target, domain and instruction metadata), `smt-rule` (current instruction ID), `smt-assert` (asserted expression), `smt-check-start`, `smt-check-end` (status and elapsed nanoseconds as a decimal string), and `smt-values` (requested symbols and exact rational values as strings). `SmtScope` accepts an optional sink; `add`, `checkSat` and `rationalValues` observe existing solver calls. Direct `solver` calls bypass these hooks. Do not add assertions, satisfiability checks or model queries for visualization. Instruction IDs follow the existing grouped-rule iteration order. These events do not expose internal search or prove uniqueness. The renderer indexes immutable equations once; timeline checkpoints store only assertion counts, the current expression, check result and requested values rather than growing assertion histories. Failures propagate normally and incomplete recordings remain hidden.

The retained dependency renderer accepts `dependencies` followed by `evaluation-enter`, `evaluation-rule`, `evaluation-cache`, `evaluation-result` and exporter-owned `evaluation-outcome` events. No current day registers this renderer: Day 7 now uses SMT rather than recursive evaluation. Rules describe recorded evaluation directions only; do not reuse this contract to suggest SMT evaluation order. `Visualization.hasExample(part)` omits nonexistent canonical examples from both live and offline selectors through `selectedReplayInputs`. Opt-in `diagnostic` registrations retain runtime evaluation exceptions only after a dependency graph has started, terminating the recording with an explicit unsuccessful outcome. Exceptions before graph initialization and non-diagnostic failures still propagate; incomplete recordings remain unservable. Diagnostic playback is evidence of a failed run, never a successful answer.

`framework/Trace.kt` defines `TraceSink`, `TraceSink.NONE`, the in-memory snapshot recorder used by tests, and the JSON encoder. Inject a default no-op sink. Construct copied scalar/list/map payloads inside `emit` lambdas only; never capture mutable solver state for later evaluation. Place hooks after existing decisions without altering their order, conditions, mutations or short-circuit behavior. Corner occupancy in Day 3 is an observation snapshot, not a claim that every boolean operand was evaluated.

`exportReplay` streams events directly to `trace.js`; do not replace this with accumulating personal traces in `TraceRecorder`. The page receives `window.TRACE = {version: 1, title, events}`. JSON escaping must remain safe in local scripts (including control characters, HTML delimiters and Unicode separators). Never sample or drop attempts to make traces smaller.

Day 3 `candidate-run` events are lossless storage, not puzzle computation: `data` is `[first, delta, masks]`; `first`/`delta` contain size, rotation and four x/y coordinate pairs. Each mask character encodes `characterCode - 65`, corner occupancy in bits 0–3 and recorded acceptance in bit 4. Runs end when coordinate deltas change; flush before other events and at end of export. Keep encoder/decoder changes paired and test equivalent expanded observations.

### Playback and assets

- `timeline.js`: event application, graph checkpoints, indexed candidate runs and seek-state isolation. Do not expand all compact candidates or copy an entire growing grid history into every checkpoint.
- `player.js`: play/pause/restart/step/seek/speed, labels, camera/pan/zoom and renderer dispatch by initial event type.
- `*-renderer.js`: layout, drawing, bounds, event descriptions, detail values/headings and legend. Draw recorded decisions only; no puzzle solving or acceptance inference. Keep layout stable during playback/seek.
- `dashboard.js`: independent per-part input selectors, Run/cache reuse, Run again, progress/error display and navigation. `dashboard.html` / `index.html` are dashboard/replay entry points.
- Adding an asset requires updating `exportReplay`'s copy list, replay script tags and `VisualizationServer`'s exact asset allowlist together. Keep offline scripts relative and usable without a server; preserve the replay's dashboard back link when exported as part of a dashboard.

### Live host and offline mode

`VisualizationServer.kt` binds `127.0.0.1` on a random port. Startup writes only the catalog/assets. `POST /api/run/<registered-key>` records that selection, or reuses a successful recording in the current session; `?refresh=true` forces regeneration. The browser sends `X-Visualization-Token`. Preserve Host/Origin validation, token checks, exact registered-key lookup, allowed query/method checks and exact static-file allowlists. Never accept shell commands or arbitrary paths; do not expose partial/failed traces. A failed run removes readiness and allows retry.

Requests are sequential. Each server instance uses `build/visualizer/live-<session>/`, with no cross-session reuse; restart after source edits to compile/load new code. Keep shutdown tied to the Gradle/IDE process. Do not install a persistent service. The current Run endpoint executes the registered JVM puzzle factory in-process, not a separate OS program.

`visualize` is the live default; `-Poffline` exports all recordings upfront through the same registry/exporter. `-Pkind` filters inputs; `-Popen` opts into browser launch after setup/export, with URL output and a warning-only launch fallback. `visualizeDay06` remains a standalone compatibility entry point. These tasks compile test sources; normal `test`/`runDay` must not launch browsers, servers or recording by default. Generated data stays ignored under `build/visualizer/` and can contain personal-input data.

## Adding a visualization

1. Read the day and its existing tests without inspecting full personal input. Confirm the requested scope and user-owned algorithm boundary. Scaffolding alone does not authorize adding a visualization.
2. Identify observational points in the existing algorithm. Inject an optional no-op sink and record copied values without changing logic. If needed, split files or extract helpers behavior-preservingly; do not fill in missing puzzle logic.
3. Keep canonical fixtures in place. Extract additional shared examples as named raw multiline strings in the day directory. Verify exact text parity and keep existing assertions. Register every example and personal configuration independently per part.
4. Add one shared `Visualization` registration and, when needed, an additional-example provider. Do not add a parallel day-specific dashboard or hardcode choices into browser assets. No extra standalone Gradle task is required for a new day.
5. Reuse a renderer only when its event contract matches. Otherwise add a renderer and event application/indexing while retaining the shared player. Update the three asset locations above. Preserve all emitted observations and stable seeking.
6. Add recorded known-result checks from existing tests, synthetic snapshot/encoding/replay tests and selector/browser coverage. Check the largest supported recording for export/browser memory behavior; compilation is insufficient.
7. Verify both live selected-run and offline paths using the checklist below. Update README only for new visible capabilities/commands/limits; put changed contracts and recipes here and enforce them through `AGENTS.md`.

## Verification checklist

Run from the active worktree's `y2026/`:

```sh
./gradlew test
node --test framework/visualizer/*.test.cjs
./gradlew visualize -Poffline -Pkind=EXAMPLE
./gradlew visualizeDay06 -Ppart=2 -Pkind=EXAMPLE
```

- Preserve enabled example and user-provided personal regressions. Framework tests use synthetic implementations/input rather than deriving new puzzle answers.
- When extracting fixtures, compare every resulting raw string exactly; a passing solver may not detect whitespace drift.
- Recorder tests cover disabled payload evaluation, snapshot isolation, order and escaping. Compact formats need encoder/decoder parity, masks/delta boundaries and arbitrary seeks.
- `VisualizationServerTest` covers zero solver calls at startup, registered/method/token restrictions, cache/refresh and failure/retry. Check Host/Origin rejection with a client that actually sends those headers; some Java clients suppress them.
- `dashboard.test.cjs` exercises Run, refresh and errors; timeline tests verify sequential/arbitrary-seek equivalence and state isolation. Add tests for new event types and selector inputs, not just existing fixtures.
- Start `./gradlew visualize`, use its printed URL, and verify only the selected program runs; replay assets, cache reuse, forced rerun and failed-run recovery work. Stop the task-owned test process afterward. Exit 143 on deliberate termination is not a solver failure.
- For exported pages, use `node framework/visualizer/browser-smoke.cjs <export-directory> <chrome-binary> <temporary-profile>`. Run against the dashboard and affected recordings. Use a disposable browser profile, never the normal profile. The runner writes a screenshot next to the export and checks controls with a deterministic clock; inspect layout as well. Live HTTP and UI run behavior need the separate checks above.
- Verify all additional example/personal choices, both parts, labels, pan/zoom, restart, bidirectional stepping, seeking, speed and dashboard navigation. Record which checks ran; do not turn old browser evidence into a claim about newly changed behavior.

## Diagnostics

- **No Gradle build / missing tasks:** verify the IDE Gradle project and working directory are the active worktree's `y2026/`, reload it, and inspect the local diff. Missing task definitions or deleted trace/player files require restoring only confirmed intended code, not `gradle init` or overwriting unrelated edits.
- **Unresolved `TraceSink`:** check that `framework/Trace.kt` and the day hooks/exporter are present together; partial local rollback can leave dashboard imports without their infrastructure.
- **Large personal traces:** retain streaming/lossless storage and indexed seeking. Check exporter and browser independently; raising heap alone does not make an expanded multi-gigabyte replay usable.
- **Browser won't open:** use the printed URL. Browser launch failure does not invalidate a finished export; live URLs require the task to remain running.
- **Authentication/locked task:** correct the personal 1Password entry or wait for user-unlocked part two; never submit automatically, commit cookies or replace good task HTML with a failed download.

## Documentation ownership

README owns the product description, ordinary use, prerequisites and user-visible limits. This file owns maintenance procedures and implementation contracts. `AGENTS.md` files require the reading and enforce the arrangement. Keep session plans, review watchers and progress diaries in the agreed temporary tracker or review, not in these documents.
