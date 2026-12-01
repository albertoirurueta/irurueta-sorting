# Implementation plan — Fix Checkstyle, SpotBugs, PMD and CPD findings

## Task summary

Source: GitHub issue #24 (https://github.com/albertoirurueta/irurueta-sorting/issues/24)

Make the project pass its own static analysis: Checkstyle (project `checkstyle.xml`, 42 findings), PMD (1), SpotBugs
(0) and CPD (29 duplicated blocks), and make the build actually enforce them. No public API or runtime behaviour
changes.

Choices made (open points in the issue, decided here so the plan is actionable; challenge them in review):

- **CPD remainder is excluded, not templated.** Java cannot abstract over `double[]/float[]/int[]/long[]`; boxing
  would hurt performance and a code generator adds build complexity. We first remove the duplication that can be
  shared safely (validation, `swapIndices`, `median` helper), then exclude the remaining per-primitive algorithm
  copies from CPD (`pmd:cpd-check`) and Sonar (`sonar.cpd.exclusions`) with a documented comment.
- **Enforcement is bound to `verify`** (`checkstyle:check`, `pmd:check`, `pmd:cpd-check`, `spotbugs:check`) so
  `CLAUDE.md`'s statement becomes true, rather than weakening `CLAUDE.md`.
- The quicksort/`select` partition-step sharing proposed in the issue is **not** done: both are inline hand-ported
  Numerical Recipes loops with local state (`i`, `j`, `l`, `ir`, `a`) that are updated by the loop, so extracting
  them needs per-type multi-value returns or fields and risks both performance and correctness for little gain.
  Those blocks are covered by the CPD exclusion instead.

## Current code state

Baseline measured with `mvn clean compile checkstyle:checkstyle -Dcheckstyle.config.location=checkstyle.xml
pmd:pmd pmd:cpd spotbugs:spotbugs` (reports in `target/`).

- `pom.xml`: `maven-checkstyle-plugin` 3.6.0 (with `<configLocation>checkstyle.xml</configLocation>`) and
  `maven-pmd-plugin` 3.27.0 are declared only under `<reporting>` (~lines 295–321); `spotbugs-maven-plugin`
  4.9.6.0 is under `<build>` (line 157) without executions. CLI `mvn checkstyle:check` therefore ignores
  `checkstyle.xml`. Sonar properties at lines 54–57.
- `src/main/java/com/irurueta/sorting/Sorter.java`:
  - abstract `sort`/`sortWithIndices` declarations with `final` parameters at lines 52, 80–81, 99, 125, 144, 169,
    188, 213, 232, 257 (32 `RedundantModifier` findings);
  - magic `0.5` / `0.5f` in the primitive `median` methods (lines 1529, 1587, 1645, 1703);
  - `create()` (1722) and `create(SortingMethod)` (1732) lack `@param <T>`;
  - repeated `fromIndex`/`toIndex` validation preamble in every `select`/`median`/`sort`;
  - `protected swap(...)` overloads at ~1766–1818 and `getInitialIndicesVector`.
- `ComparatorAndAverager.java:37` and `ComparableAndAverageable.java:32`: `final` on interface method params.
- `BuildInfo.java:130`: `try (final var stream = ...)` (Checkstyle `RedundantModifier` + PMD `UnnecessaryModifier`).
- `swapIndices(int[], int, int)` is a private duplicate in `QuicksortSorter.java:1392` and `HeapsortSorter.java:581`.
- `HeapsortSorter.java:778`: `siftDown(long[] ...)` params not `final` (inconsistent with siblings).
- CPD duplication is the per-type copies in `QuicksortSorter`, `HeapsortSorter`, `ShellSorter`, `Sorter`.
- Tests: one test class per source class in `src/test/java/com/irurueta/sorting`, randomized with
  `UniformRandomizer`; they must keep passing unchanged.
- `mvn` rewrites `src/main/resources/com/irurueta/sorting/build-info.properties` on every run; never commit that
  change (`git checkout -- <file>` before committing).

## Implementation steps

### Group 1 — Source cleanups (Parallelizable: no — Tasks 2 and 3 both edit `Sorter.java`)

- [x] Task 1. Remove redundant `final` modifiers _(java)_ -- done; 6 affected test classes pass (106 tests), no new Checkstyle/PMD/SpotBugs findings, Sorter 100% line coverage.
  - [x] Task 1.1. `ComparatorAndAverager.average(T t1, T t2)` and `ComparableAndAverageable.averageWith(T other)`:
    drop `final` from the parameters (keep the Javadoc as is).
  - [x] Task 1.2. `BuildInfo.java:130`: `try (var stream = BuildInfo.class.getResourceAsStream(...))`.
  - [x] Task 1.3. `Sorter.java`: drop `final` from the parameters of the 10 abstract `sort`/`sortWithIndices`
    declarations (implementations in subclasses keep `final`).
  - [x] Task 1.4. `HeapsortSorter.java:778`: make `siftDown(final long[] ra, final int l, final int r, final int
    fromIndex)` consistent with its siblings.
- [x] Task 2. Fix `MagicNumber` and `JavadocMethod` in `Sorter.java` _(java)_
  - [x] Task 2.1. Add documented `private static final double HALF = 0.5;` (and use `(float) HALF`/`0.5f` via a
    `private static final float HALF_F = 0.5f;`) next to the other constants; replace the four literals in the
    primitive `median` methods. Declaration order must satisfy Checkstyle `DeclarationOrder`.
  - [x] Task 2.2. Add `@param <T> Type of elements to be sorted.` to `create()` and `create(SortingMethod)`.
- [x] Task 3. Share common code to reduce CPD _(java)_
  - [x] Task 3.1. In `Sorter.java` add `protected static void checkRange(int fromIndex, int toIndex, int
    length)` throwing the same `IllegalArgumentException` (`fromIndex > toIndex`) and
    `ArrayIndexOutOfBoundsException` (`fromIndex < 0 || toIndex > length`) as today, with the same check order.
    Replace the duplicated preamble in `Sorter.select`/`median` (all types) and in the `sort`/`sortWithIndices`
    methods of `QuicksortSorter`, `HeapsortSorter`, `ShellSorter`, `StraightInsertionSorter`, `SystemSorter`.
    Keep behaviour identical (existing tests assert these exceptions).
  - [x] Task 3.2. Move `swapIndices(int[], int, int)` into `Sorter` as `protected void swapIndices(...)` next to
    `swap(...)`; delete the private copies in `QuicksortSorter` and `HeapsortSorter`.
  - [x] Task 3.3. In `Sorter.java`, extract the "maximum of the lower half" loop used by the even-length branch of
    the four primitive `median` methods into private helpers (`maxOfLowerHalf(double[]…)`, float/int/long
    overloads); only the averaging line stays per type.
  - [x] Task 3.4. Run the affected tests via `iru-gate-runner`
    (`Skill iru-java-test` with selector `SorterTest,QuicksortSorterTest,HeapsortSorterTest,ShellSorterTest,
    StraightInsertionSorterTest,SystemSorterTest`) and confirm they pass unchanged.

### Group 2 — Build configuration (Parallelizable: yes)

- [x] Task 4. Make static analysis use project config and enforce it _(java)_
  - [x] Task 4.1. `pom.xml`: declare `maven-checkstyle-plugin` (3.6.0, `<configLocation>checkstyle.xml` plus
    `<violationSeverity>warning</violationSeverity>`, `<failOnViolation>true</failOnViolation>`) and
    `maven-pmd-plugin` (3.27.0) under `<build><plugins>` (or `<pluginManagement>` shared with `<reporting>`) so CLI
    and `mvn site` behave the same.
  - [x] Task 4.2. Bind `checkstyle:check`, `pmd:check`, `pmd:cpd-check` and `spotbugs:check` to the `verify` phase.
    Keep the GPG-signing profile behaviour unchanged.
  - [x] Task 4.3. (Done via `// CPD-OFF` comments in the four source files + `sonar.cpd.exclusions`, because execution-level `<excludes>` is ignored by the forked CPD run and plugin-level `<excludes>` would also drop PMD analysis.) Configure the CPD exclusion for the per-primitive algorithm copies: `<excludes>` (or
    `excludeFromFailureFile`) for `QuicksortSorter`, `HeapsortSorter`, `ShellSorter` and the `select`/`median`
    parts of `Sorter` in `maven-pmd-plugin`, and `<sonar.cpd.exclusions>` with the same files. Add an XML comment
    explaining that the per-element-type duplication is intentional for performance (no boxing).
  - [x] Task 4.4. Verify that, after Group 1, each of `mvn checkstyle:check`, `mvn pmd:check`,
    `mvn pmd:cpd-check` and `mvn spotbugs:check` exits 0, via `iru-gate-runner` with `iru-java-code-quality`
    (also confirm that `mvn verify` passes).

### Group 3 — Documentation and final validation (Parallelizable: no — depends on Groups 1 and 2)

- [x] Task 5. Update `CLAUDE.md` and docs _(java)_
  - [x] Task 5.1. `CLAUDE.md` "Common commands": state that Checkstyle/PMD/CPD/SpotBugs `check` goals run during
    `mvn verify`, and mention the CPD exclusion and where it is configured.
  - [x] Task 5.2. Antora docs mention none of these tools; confirm no page change is needed and skip otherwise.
- [x] Task 6. Final validation _(java)_
  - [x] Task 6.1. Via `iru-gate-runner`: `mvn clean verify`; confirm 0 Checkstyle / 0 PMD / 0 SpotBugs / CPD
    passing and all tests green; coverage via `iru-java-coverage` not lower than before.
  - [x] Task 6.2. `git checkout -- src/main/resources/com/irurueta/sorting/build-info.properties` and verify
    `git status` only lists intended files.
