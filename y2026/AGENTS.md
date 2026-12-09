# Kotlin project agent instructions

The root `AGENTS.md` still applies. Read [MAINTAINING.md](MAINTAINING.md) before changing scaffolding, fixtures, shared infrastructure, or visualizations. Use [README.md](README.md) for user-facing behavior and commands.

## Preserve the arrangement

- Keep each day's solution, tests, example definitions and fixtures under `dNN/`. Keep puzzle-independent runner, downloader, recording, exporter and server code under `framework/`; reusable algorithm/data-structure utilities belong under `lib/` in package `aoc.lib`.
- Preserve the existing non-generic `Puzzle` / typed `PuzzlePart<Data>` contract and ordinary JUnit tests. Do not introduce a parallel runner, mandatory superclass or case manifest.
- On requested day scaffolding, complete the **Scaffold completion checklist** in `MAINTAINING.md`, including the optional tracer slot and a single CLI/test execution path. Do not implement puzzle logic to satisfy scaffolding checks.
- Extract puzzle example inputs from test bodies into canonical files or `dNN/DayNNExamples.kt`. Keep them raw and human-readable; tests and visualizations reference the same definitions. Follow **Day and test contracts** in `MAINTAINING.md`, preserving existing text and expectations.

## Visualization changes

- For a requested visualization, follow **Adding a visualization** in `MAINTAINING.md` through registration, every input choice, instrumentation, renderer, tests and documentation. Do not stop at a standalone HTML page or a day-specific command. Do not automatically add visualizations when only scaffolding a puzzle day.
- Keep the pipeline `existing solver -> optional copied-value observations -> recording -> shared player + renderer`. Observe existing decisions without changing puzzle logic, iteration, mutation order or short-circuit behavior. Do not solve the puzzle again in the renderer.
- Default tracing to `TraceSink.NONE`; build observation payloads only inside `emit` lambdas. Never retain mutable solver objects in a recording. Stream large exports and preserve all observations; do not silently sample, truncate, or expand compact runs into millions of objects in the browser.
- Register days and all per-part inputs in the shared catalog in `framework/Visualize.kt`. Include canonical examples, every additional regression example, and explicit personal-input kinds/configuration. Do not duplicate fixtures or add a second catalog in browser code.
- Preserve lazy dashboard startup, per-selection **Run**, session-cache reuse, **Run again**, and independent part/input selection. Retain `-Poffline` export and opt-in `-Popen`. Normal solver/test runs must not start a browser or server.
- Keep playback/camera controls in `framework/visualizer/player.js`, event state/seeking in `timeline.js`, and day-specific drawing in renderer assets. Update export asset lists, replay script tags and server allowlists together when adding assets.
- Preserve loopback-only hosting, registered selections, POST/session-token/Host/Origin checks, exact static-file allowlists and hiding incomplete recordings. Never accept arbitrary commands, filesystem paths or credential-bearing requests.
- Verify known-result regressions, synthetic infrastructure/encoding/seeking tests, input-selector coverage and browser controls. Test live startup without solver execution, cache/refresh and error recovery when touching server behavior. Use the checklist in `MAINTAINING.md`; do not infer success from compilation alone.

## Documentation ownership

- README: what exists, prerequisites, normal commands, user-visible limits and links.
- MAINTAINING: file ownership, contracts, extension recipes, implementation details, diagnostics and verification.
- AGENTS files: required reading, boundaries and rules a fresh agent must follow. Update them when the maintained arrangement changes.
- Keep task plans, review polling details and session history out of these durable documents.
