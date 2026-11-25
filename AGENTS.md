# Agent instructions

These rules apply to the entire repository, including past and future years.

- The user owns all Advent of Code puzzle solutions. Never write, complete, modify, or apply puzzle solution logic, even when scaffolding, debugging, or refactoring.
- When asked, explain or suggest an appropriate algorithm or data structure, but leave its application to the user. Do not calculate puzzle answers.
- Agents may help with Kotlin and other language mechanics, build failures, diagnostics, scaffolding, tests, tooling, automation, and repository maintenance. For a puzzle-logic bug, explain the issue rather than changing the solution. Use synthetic, non-puzzle inputs and implementations to test infrastructure.
- Do not read full puzzle `input.txt` files; inspect at most the first 20 lines if needed. Do not publish puzzle inputs, copied examples, puzzle text, or credentials.
- `y2025/` contains the existing Python solutions and `tools/` their shared utilities. Preserve them unless explicitly asked to change them.
- `y2026/` is a Kotlin/JVM Gradle project. `framework/` owns shared testing and scaffolding; each `dNN/` owns its solution, test hook, and local fixtures. See `y2026/README.md` for commands and conventions.
- `CLAUDE.md` retains additional 2025 project notes and imports these rules for Claude Code. Read it when working on 2025 code.
