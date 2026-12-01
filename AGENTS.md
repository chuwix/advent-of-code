# Agent instructions

These rules apply to the entire repository, including past and future years.

- The user owns all Advent of Code puzzle solutions. Never write, complete, modify, or apply puzzle solution logic, even when scaffolding, debugging, or refactoring.
- When asked, explain or suggest an appropriate algorithm or data structure, but leave its application to the user. Do not calculate puzzle answers.
- Agents may help with Kotlin and other language mechanics, build failures, diagnostics, scaffolding, tests, tooling, automation, and repository maintenance. For a puzzle-logic bug, explain the issue rather than changing the solution. Use synthetic, non-puzzle inputs and implementations to test infrastructure.
- Do not read full puzzle `input.txt` files; inspect at most the first 20 lines if needed. Task descriptions, examples, inputs, and cases are intentionally tracked for reproducibility. Never commit or log credentials.
- AoC authentication: use the 1Password CLI (`op`), personal account `my.1password.eu`, reference `op://Private/Advent of Code/session`. Specify the account explicitly: the default may be the work account. The downloader reads it at runtime; never ask for the cookie in chat or save it in the repository. GitHub account `chuwix` is used for browser login, but `gh` tokens cannot authenticate AoC downloads.
- Scaffold/download: from `y2026/`, run `./gradlew newDay -Pday=N`. For an existing day or newly unlocked part two, run `./gradlew fetchDay -Pday=N`. This refreshes downloaded task HTML and adds missing examples/input without overwriting solutions, existing inputs, or cases. Part two requires the user's account to have unlocked it; never submit answers automatically.
- `y2025/` contains the existing Python solutions and `tools/` their shared utilities. Preserve them unless explicitly asked to change them.
- `y2026/` is a Kotlin/JVM Gradle project. `framework/` owns shared testing and scaffolding; each `dNN/` owns its solution, test hook, and local fixtures. See `y2026/README.md` for commands and conventions.
- `CLAUDE.md` retains additional 2025 project notes and imports these rules for Claude Code. Read it when working on 2025 code.
