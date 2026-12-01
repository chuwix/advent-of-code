# Advent of Code 2026

Open `y2026` as a Gradle project in IntelliJ IDEA. Use JDK 21 as the Gradle JVM and toolchain. The Gradle wrapper downloads its pinned distribution on first use; dependencies come from Maven Central.

## Daily workflow

1. Create a day with `./gradlew newDay -Pday=2`. Day 1 is already scaffolded. An existing day is never overwritten.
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

Day `*.txt` files, each day's `fixtures/` directory, and `cases.tsv` are Git-ignored. Store other input formats under `fixtures/`; other filenames are not automatically ignored. Keep puzzle text and credentials out of the repository. Existing 2025 inputs are not changed by this setup. Framework fixtures under `framework/fixtures/` are synthetic and are committed for infrastructure verification.

All Kotlin sources, including day implementations, are in Gradle's test source set so days and tests can live together. There is no separate solution registry or standalone application. Paths resolve from the project directory, not from a fixed checkout location; for a non-Gradle IDE test runner, open `y2026` as the project or set `-Daoc.projectDir=<path-to-y2026>`.

## Agent boundary

See the root `AGENTS.md`. Agents may maintain this framework and explain algorithms when asked, but the user writes and applies puzzle solutions.
