# Implementation plan — Document reuse of irurueta dependencies in `CLAUDE.md`

## Task summary

Source: GitHub issue #30 (https://github.com/albertoirurueta/irurueta-sorting/issues/30)
Base branch: develop
Evidence: none

Add a section to `CLAUDE.md` telling Claude Code to consult the source code of the `com.irurueta` dependencies before
implementing an algorithm or utility, and to reuse an existing irurueta implementation instead of reimplementing it.
The section also explains that those sources are published on Maven Central as `-sources.jar` artifacts and how to
obtain them, and lists the irurueta dependencies currently declared in `pom.xml` with their scope.

Choices made on the user's behalf (challenge them in review):

- **A new `## irurueta dependencies` section placed after `## Architecture`, before `## Code style`**: reuse is a
  design decision taken before writing code, so it belongs next to the architecture description rather than among
  the formatting rules.
- **Reuse applies to dependencies already declared**: the section must not encourage adding new dependencies. The
  existing rule in `.claude/skills/iru-java-code-one-task/reference/code-style.md` ("No new runtime dependency unless
  the task explicitly calls for it") stays authoritative; the section says that pulling in another irurueta library
  to reuse its code is a decision to raise with the user, not to take silently.
- **Scope is stated precisely**: `irurueta-statistics` is test-scope, so its code may be reused in tests only; main
  sources stay dependency-free.
- **Documentation-only change**: no source, test, `pom.xml` or Antora page changes; no CHANGELOG entry, since
  `CLAUDE.md` is contributor tooling, not part of the library.

Open clarifications: none

## Acceptance criteria coverage

| # | Criterion | Verification method | Covered by tasks | Evidence |
|---|---|---|---|---|
| 1 | "`CLAUDE.md` has a section about irurueta dependencies instructing to consult their source code and reuse existing implementations instead of reimplementing them." | manual: read the new section in `CLAUDE.md` | Task 1.1, Task 1.2 | none |
| 2 | "The section says the sources are available in Maven Central and how to obtain them." | manual: read the section; run the documented command and check the `-sources.jar` lands in `~/.m2` | Task 1.3, Task 2 | none |
| 3 | "The section lists the irurueta dependencies currently declared in `pom.xml` with their scope." | manual: compare the list against `grep -A3 '<groupId>com.irurueta' pom.xml` | Task 1.4, Task 2 | none |

## Current code state

- `CLAUDE.md` sections: `## Project overview`, `## Common commands`, `## Architecture`, `## Code style`,
  `## Coding conventions`. None mentions reusing dependency code. `## Code style` already cites
  `com.irurueta.statistics.UniformRandomizer` as the test randomizer.
- `pom.xml` (`<dependencies>`, from line 33) declares exactly one irurueta dependency:
  `com.irurueta:irurueta-statistics:1.4.2`, `<scope>test</scope>`. Its own POM declares no irurueta dependencies, so
  there are none transitively either. Main sources (`src/main/java/com/irurueta/sorting`) have no dependencies.
- `~/.m2/repository/com/irurueta/irurueta-statistics/1.4.2/` already holds `irurueta-statistics-1.4.2-sources.jar`,
  confirming the sources are published on Maven Central.
- `.claude/skills/iru-java-code-one-task/reference/code-style.md:151` forbids new runtime dependencies unless a task
  calls for one; the new section must stay consistent with it.
- Precedent: `.archive/implementation_plan_27.md` added the `## Coding conventions` section to `CLAUDE.md` in the same
  terse bullet style.

## Implementation steps

### Group 1 — `Parallelizable: yes` (single task)

- [x] Task 1. Add the `## irurueta dependencies` section to `CLAUDE.md`, between `## Architecture` and `## Code style`
  - [x] Task 1.1. Open with one sentence: this library belongs to the `com.irurueta` family, and the source code of
    its irurueta dependencies must be taken into account so code is reused and algorithms are not reimplemented.
  - [x] Task 1.2. Add the rules as bullets:
    - Before implementing an algorithm, data structure or utility, search the sources of the declared irurueta
      dependencies for an existing implementation.
    - When one covers the need, reuse it (call it, extend it) instead of reimplementing it here.
    - Respect each dependency's scope: test-scope code may only be reused from `src/test`; main sources must not
      gain a dependency just to reuse code. Adding a new irurueta dependency is a decision to raise with the user
      (consistent with "no new runtime dependency" in the coding-conventions reference).
  - [x] Task 1.3. Explain where the sources are: published on Maven Central as `<artifactId>-<version>-sources.jar`
    next to each binary under group `com.irurueta`; downloaded for the exact versions in `pom.xml` with
    `mvn dependency:sources` (they land in `~/.m2/repository/com/irurueta/<artifactId>/<version>/`), and read
    without extracting via `unzip -l` / `unzip -p <jar> <path>`. Put the command in a ```` ```bash ```` block like the
    other commands in `CLAUDE.md`.
  - [x] Task 1.4. List the current irurueta dependencies with scope: `com.irurueta:irurueta-statistics` (version
    from `pom.xml`, test scope — e.g. `UniformRandomizer` for randomized tests). Add a reminder to keep the list in
    sync with `pom.xml` when an irurueta dependency is added, removed or rescoped.
  - [x] Task 1.5. Keep lines within 120 characters and match the existing bullet style of `CLAUDE.md`.

### Group 2 — `Parallelizable: yes` (single task)

- [x] Task 2. Verify the documented facts
  - [x] Task 2.1. Run `mvn -q dependency:sources` and check that `irurueta-statistics-1.4.2-sources.jar` is present
    in `~/.m2/repository/com/irurueta/irurueta-statistics/1.4.2/`.
  - [x] Task 2.2. Check that the dependency list in the new section matches the `com.irurueta` entries in `pom.xml`
    (artifact and scope).
