# Advent of Code 2026

Open `y2026` as a Gradle project in IntelliJ IDEA. Use JDK 26 as the Project SDK, Gradle JVM, and toolchain. For command-line builds, set `JAVA_HOME` to your JDK 26 installation; the IDE's Project SDK setting does not configure your shell. The Gradle wrapper downloads its pinned distribution on first use; dependencies come from Maven Central.

The build uses Kotlin 2.4.21, Gradle 9.7.0, and JDK 26: the latest Java bytecode target and highest Gradle version in this stable Kotlin release's fully supported range. Compilation and tests use JDK 26 without bytecode-target overrides.

## Daily workflow

1. Create a day with `./gradlew newDay -Pday=2`. This also downloads available task parts to `task.html`, code-block examples to `example-pN-M.txt`, and your personal `input.txt`. Day 1 is already scaffolded: use `./gradlew fetchDay -Pday=1`. An existing day is never overwritten by `newDay`.
2. Implement `part1` and `part2` in `dNN/DayNN.kt`. Input is passed as raw text, including its original trailing newline. Return a number or string; results are compared as strings. Each case gets a fresh puzzle instance.
3. Add local input files and a `dNN/cases.tsv` file. Each non-comment line has four **tab-separated** fields: part (`1` or `2`), case name, input filename relative to the day, and expected answer. Use separate files or cases for part 2 and edge cases as needed.
4. Run `DayNNTest` from its IntelliJ gutter icon, then select a part or case in the test window. Alternatively, run `./gradlew test --tests 'y2026.d01.Day01Test'`. Run all framework and day tests with `./gradlew test`.
5. To calculate an answer before it is known, use `?` in the expected-answer field. The test reports the answer and elapsed time as **skipped/unverified**. After you confirm the answer, replace `?` with it to turn the case into a regression test.

For example, the following shows fields separated by `TAB`, not literal spaces:

```text
1<TAB>example<TAB>example.txt<TAB>42
2<TAB>part-two-example<TAB>example2.txt<TAB>7
1<TAB>real-input<TAB>input.txt<TAB>?
```

Blank lines and lines beginning with `#` are ignored. A missing case list, a part with no cases, and an unimplemented part are reported as skipped, not passed. A malformed case, missing input, or wrong answer fails. Cases can be added or edited without changing framework code; `DayNNTest.kt` is the per-day discovery hook and can also contain ordinary JUnit tests.

## Privacy and portability

Task HTML, input files, examples, fixtures, and `cases.tsv` are intentionally tracked for future reference and reproducible tests. Existing 2025 inputs are not changed. Framework fixtures under `framework/fixtures/` are synthetic.

### Download authentication and part two

Install/unlock the 1Password CLI (`op`) and authorize it when prompted. Downloads use `op --account my.1password.eu read 'op://Private/Advent of Code/session'` directly into memory. This explicitly selects the personal account rather than the work account. This is the AoC browser session cookie from signing in via GitHub as **`chuwix`**, not a GitHub CLI token. Never paste it into chat or put it in Git, command arguments, or logs. If the cookie expires, replace that field after signing in again. A missing credential still allows public task downloads.

Run `./gradlew fetchDay -Pday=N` after unlocking part two. It refreshes `task.html` with both available parts and adds missing example files, but never overwrites existing inputs, examples, solution code, or `cases.tsv`. It never submits answers. A public-only refresh will not replace a two-part task with just part one. Existing input is cached; requests are only made on explicit scaffold/refresh commands, without polling or retries. Locked pages and unsuccessful input responses are not saved as fixtures.

All task `pre/code` blocks are saved verbatim as candidate examples; some may illustrate intermediate states rather than inputs. Review them and add explicit expected answers to `cases.tsv`; the downloader does not guess cases or puzzle answers. Relative links in `task.html` refer to the original AoC site.

All Kotlin sources, including day implementations, are in Gradle's test source set so days and tests can live together. There is no separate solution registry or standalone application. Paths resolve from the project directory, not from a fixed checkout location; for a non-Gradle IDE test runner, open `y2026` as the project or set `-Daoc.projectDir=<path-to-y2026>`.

## Agent boundary

See the root `AGENTS.md`. Agents may maintain this framework and explain algorithms when asked, but the user writes and applies puzzle solutions.
