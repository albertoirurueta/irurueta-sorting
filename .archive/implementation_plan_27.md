# Implementation plan — Code best practices (member ordering, `var`, test naming, test conventions)

## Task summary

Source: GitHub issue #27 (https://github.com/albertoirurueta/irurueta-sorting/issues/27)
Base branch: develop
Evidence: none

Apply the Java coding conventions of `.claude/skills/iru-java-code-one-task/reference/` (`class-member-ordering.md`,
`code-style.md`, `mandatory-rules.md`, `testing.md`) to the whole library and its tests, make the build enforce them,
and document them in `CLAUDE.md`. This is a pure refactor: **no public API or runtime behaviour change**.

Choices made (decided with the user or on their behalf; challenge them in review):

- **Scope = everything in the issue, including §5** (user decision): besides ordering, `var` and test naming, the
  tests also get full Javadoc, Mockito replaces the hand-written anonymous `ComparatorAndAverager` fakes, magic
  numbers in tests become named constants, and every test parameter is `final`.
- **Multi-behaviour tests are split, one behaviour per test method** (user decision), e.g. `testSortDoubles` becomes
  one "sorts range" test plus one test per documented exception.
- **`OverloadMethodsDeclarationOrder` is added to `checkstyle.xml`** and **Checkstyle is extended to test sources**
  (`includeTestSourceDirectory`), so ordering, Javadoc and magic-number rules are enforced on tests by `mvn verify`
  and stay enforced in future. Rationale: CLAUDE.md alone does not preserve conventions; the gate does.
- **`Sorter` (abstract) is tested through a Mockito `CALLS_REAL_METHODS` mock** in `SorterTest`, as the mandatory
  rules require for abstract classes; sorting correctness stays covered by each concrete sorter's own test class.
  `select`/`median` are concrete in `Sorter` and do not call abstract methods, so their real results are asserted
  on the mock; convenience overloads (`sort(double[])`, `sortWithIndices(Comparable[])`, …) are verified to
  delegate to the abstract range variant with `verify(...)`. `create(...)` tests keep using the real factory.
- **Mockito 5.x** (`mockito-core` + `mockito-junit-jupiter`, 5.20.0 is already in the local repository — use the
  newest 5.x available on Maven Central) is added as a test dependency, with the Mockito agent passed to Surefire
  through `-javaagent` (JDK 21 warns on dynamic agent self-attach), composed with JaCoCo's `argLine` via
  `@{argLine}`.
- Uninitialised algorithm locals (`int i;`, `int j, jold;`, `T a;`, `BuildInfo info;` — ~180 of them in the
  Numerical Recipes ports) **keep explicit types**: `var` is illegal without an initialiser, and restructuring the
  algorithms is out of scope. Mutable `var` locals already present (e.g. `var jstack = -1;`) stay non-final.

Open clarifications: none

## Acceptance criteria coverage

| # | Criterion | Verification method | Covered by tasks | Evidence |
|---|---|---|---|---|
| 1 | "Method, variable, inner classes ordering (from public to private depending on access modifier)" | Checkstyle `DeclarationOrder` + `OverloadMethodsDeclarationOrder` + `InnerTypeLast` in `mvn verify` (main and test sources) | Task 1, 2, 3, 4, 5, 6, 8–15, 16 | text |
| 2 | "Type inference usage" | code review against `code-style.md` (`var` for every inferable local and loop variable); `mvn verify` compiles | Task 1–5, 8–15 | text |
| 3 | "Test method naming … methodBeingTested + \"_\" + conditionOfTest + \"_\" + expectedResult" | `grep -rE 'void test[A-Z]' src/test` returns nothing; every `@Test` method matches `^[a-z][A-Za-z0-9]*_when[A-Z][A-Za-z0-9]*_[a-z][A-Za-z0-9]*$` | Task 8–15 | text |
| 4 | "Then update CLAUDE.md to make sure that these conventions are preserved in the future" | manual: CLAUDE.md has a conventions section naming the rules and the enforcing Checkstyle modules | Task 17 | none |
| 5 | derived: §5 test rules — Javadoc on every test type/member, Mockito instead of hand-written fakes, named constants, `final` parameters | Checkstyle on test sources (`JavadocType/Method/Variable`, `MagicNumber`) in `mvn verify`; `grep -n 'new ComparatorAndAverager<>() {' src/test` returns nothing | Task 7, 8, 9–15, 16 | text |
| 6 | derived: "`mvn verify` passes (Checkstyle, PMD, CPD, SpotBugs)" | `mvn verify` via `iru-gate-runner` | Task 6, 16 | text |
| 7 | derived: "Test coverage does not decrease (JaCoCo)" | `/iru-java-coverage` compared against the pre-change baseline | Task 8–15, 16 | text |
| 8 | derived: "No public API or behaviour change" | all tests pass; `git diff develop -- src/main` shows only moves, `var` and loop-variable changes (no signature changes) | Task 1–5 | text |

## Current code state

- **Project**: plain Java 21 Maven library (`java-library`), no wrapper, single module. Static analysis bound to
  `verify` (`pom.xml`): `maven-checkstyle-plugin` 3.6.0 (`checkstyle.xml`, `failOnViolation`, ~line 178),
  `maven-pmd-plugin` 3.27.0 (`check` + `cpd-check`), `spotbugs-maven-plugin`. JaCoCo 0.8.13 `prepare-agent` sets
  `argLine` (~line 143). Surefire 3.5.4 (~line 132) has no configuration. Test deps: JUnit Jupiter 5.13.4,
  `irurueta-statistics` 1.4.2. No Mockito.
- **`checkstyle.xml`**: has `DeclarationOrder`, `InnerTypeLast`, `MagicNumber`, `MultipleStringLiterals`,
  `TrailingComment`, `JavadocType/Method/Variable/Style`, `JavadocPackage`; **lacks `OverloadMethodsDeclarationOrder`**.
  Checkstyle does not analyse `src/test` (no `includeTestSourceDirectory`).
- **CPD markers** (must stay valid): `// CPD-OFF` after `package` in `QuicksortSorter`, `HeapsortSorter`,
  `ShellSorter` (whole file); in `Sorter` around range-based `select` (`// CPD-OFF` line 753 … `// CPD-ON` 1238) and
  range-based `median` (1405 … 1652). `select` and `median` groups are already contiguous, so those regions do not
  move relative to their content.
- **Ordering violations (non-contiguous overload groups)**:
  - `Sorter.java`: abstract `sort`/`sortWithIndices` alternate (lines 62–267); concrete `sort` overloads 287–397;
    concrete `sortWithIndices` 426–552. Then `select` 578–1173, `median` 1252–1625, `getMethod` 1659, `create`
    1667/1678 (public), then protected `getInitialIndicesVector`, `swap`×5, `swapIndices`, `checkRange`, then private
    `maxOfLowerHalf`×4 — those bands are already correct.
  - `QuicksortSorter.java`: `sort(T[])` 65, `sortWithIndices(T[])` 191, `getMethod` 313, then `sort`/`sortWithIndices`
    alternate per type (334–1222). Private constants `M`, `NSTACK` at top (fine).
  - `HeapsortSorter.java`: same public pattern (55–438); private `siftDown`/`siftDownWithIndices` alternate per type
    (471–748).
  - `ShellSorter.java`, `StraightInsertionSorter.java`: same public pattern as `QuicksortSorter`.
  - `SystemSorter`, `BuildInfo`, `SortingException`, `SortingMethod`, `ComparatorAndAverager`,
    `ComparableAndAverageable`: compliant.
- **`var` gaps (main)**: `final int[] indices = getInitialIndicesVector(...)` in the four sorters (~14);
  `final int n = toIndex - fromIndex;` (`QuicksortSorter` ×4); `final int length = toIndex - fromIndex;`
  (`Sorter:1629`); `for (int i = …)` loops in `ShellSorter` (10), `StraightInsertionSorter` (10), `Sorter` (2).
- **Tests** (`src/test/java/com/irurueta/sorting/`): 129 `testXxx` methods, no Javadoc at all, ~405
  `for (int …)` loops, randomized with `UniformRandomizer` and constants `MIN_LENGTH`, `MAX_LENGTH`, `MIN_VALUE`,
  `MAX_VALUE`, `TIMES`; most tests assert result + 2–3 `assertThrows` in one method.
  - `SorterTest` (≈3400 lines, 71 tests): `testCreate`; sort/sortWithIndices tests via `Sorter.create()`; `select`
    and `median` tests for Comparable, Comparator, double/float/int/long, boxed Byte/Character/Short/Integer/Long/
    Float/Double (the `...2` methods are boxed `Long[]`/`Float[]`/`Double[]`); anonymous `new ComparatorAndAverager<>()
    { … }` at ~1658, 1722, 1789; magic `0.5`; nested `private static class AverageableDate implements
    ComparableAndAverageable<AverageableDate>` (non-final params in `averageWith`, `compareTo`, `equals`; explicit
    `AverageableDate that = (AverageableDate) o;`).
  - `QuicksortSorterTest`, `HeapsortSorterTest`, `ShellSorterTest`, `StraightInsertionSorterTest`,
    `SystemSorterTest`: 11 tests each with the same shape (`testSortWithComparator`,
    `testSortWithIndicesAndComparator`, `testSort{Doubles,Floats,Ints,Longs}`, `testSortWithIndices{…}`,
    `testGetMethod`).
  - `BuildInfoTest` (`testGetInstance`, `testGetters`), `SortingExceptionTest` (`testConstructor`, all 4 ctors).
- **`CLAUDE.md`**: "Code style" section; line 24 references `QuicksortSorterTest#testSortWithComparator`.
- Precedent: `.archive/implementation_plan_24.md` (static-analysis fixes, same files, no behaviour change).

### Conventions every task applies

- Member order: constants → static fields → instance fields → constructors → methods → nested types, each band
  `public` → `protected` → package-private → `private`; all overloads of one name contiguous (abstract and concrete
  together), placed at their most visible member's band. Inside an overload group keep a stable type order:
  `T[]`/`Comparable` first, then `double`, `float`, `int`, `long`, whole-array variants before range variants as
  today.
- `final var` for every initialised local and `for (var i = …)` loop variables; explicit types only for
  uninitialised locals or where `var` would change the type (e.g. a generic mock needing `Sorter<Date>`).
- Test names: `method_whenCondition_expectedResult`, lowerCamelCase parts, `constructor` for constructors.
  Condition names the element type when overloads differ, e.g.:
  - `sort_whenDoubleArrayRange_sortsRangeAscending`
  - `sort_whenDoubleFromIndexGreaterThanToIndex_throwsIllegalArgumentException`
  - `sort_whenDoubleFromIndexNegative_throwsArrayIndexOutOfBoundsException`
  - `sort_whenDoubleToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException`
  - `sortWithIndices_whenComparatorRange_sortsRangeAndReturnsOriginalPositions`
  - `getMethod_whenCalled_returnsQuicksortSortingMethod`
  - `median_whenBoxedLongArrayHasOddLength_returnsMiddleElement`
- Split tests keep the randomized `for (var t = 0; t < TIMES; t++)` loop for correctness tests; exception tests may
  use a single random fixture. Shared fixture creation goes in **private helper methods placed after all test
  methods** (e.g. `randomDoubleArray(randomizer, length)`), not duplicated per test.
- Every test class, test method, constant, field and helper has Javadoc (a test method's Javadoc states the scenario
  and the expected outcome in one sentence). Every parameter is `final`. Literals with meaning (e.g. `0.5`) become
  `private static final` constants; `-1`, `0`, `1`, `2` (Checkstyle `MagicNumber` defaults) may stay inline.
- JUnit `Assertions` only; Mockito `mock`/`spy` only, never hand-written fakes.

## Implementation steps

### Group 1 — Production refactor and build setup

Parallelizable: yes — each task edits a different file (`Sorter.java`, `QuicksortSorter.java`, `HeapsortSorter.java`,
`ShellSorter.java`, `StraightInsertionSorter.java`, `checkstyle.xml`, `pom.xml`); the new Checkstyle rule is
validated once for the whole group, after every sorter has been reordered.

- [x] Task 1. Reorder and apply `var` in `Sorter` _(java)_ — done; existing tests unchanged and green, Sorter: 100% line / 100% branch, no new Checkstyle/PMD/CPD/SpotBugs issues.
  - [x] Task 1.1. In `src/main/java/com/irurueta/sorting/Sorter.java`, move all `sort` overloads (abstract
        `sort(T[], int, int, Comparator)`, `sort(double[]/float[]/int[]/long[], int, int)`, then concrete
        `sort(Comparable[], int, int)`, `sort(Comparable[])`, `sort(T[], Comparator)`, `sort(double[])` … `sort(long[])`)
        into one contiguous group, followed by one contiguous group of all `sortWithIndices` overloads (abstract then
        concrete, same type order). Javadoc moves with each method. Leave `select`, `median`, `getMethod`, `create`,
        protected and private bands where they are; keep both `// CPD-OFF`/`// CPD-ON` regions intact.
  - [x] Task 1.2. Change `final int length = toIndex - fromIndex;` (~1629) to `final var length` and the two
        `for (int …)` loops to `for (var …)`. Leave uninitialised `int i; int ir; …; T a;` declarations.
- [x] Task 2. Reorder and apply `var` in `QuicksortSorter` _(java)_ — done; existing tests unchanged and green, QuicksortSorter: 96.5% line / 92.9% branch, no new Checkstyle/PMD/CPD/SpotBugs issues.
  - [x] Task 2.1. In `QuicksortSorter.java`, group all five `sort` overrides (`T[]`, `double`, `float`, `int`, `long`),
        then all five `sortWithIndices` overrides, then `getMethod()`. Keep the file-level `// CPD-OFF`.
  - [x] Task 2.2. `final int[] indices` → `final var indices`; `final int n` → `final var n`.
- [x] Task 3. Reorder and apply `var` in `HeapsortSorter` _(java)_ — done; existing tests unchanged and green, HeapsortSorter: 96.1% / 92.9%, no new Checkstyle/PMD/CPD/SpotBugs issues.
  - [x] Task 3.1. Group public `sort` ×5, then `sortWithIndices` ×5, then `getMethod()`.
  - [x] Task 3.2. In the private band, group all `siftDown` overloads (`T[]`, `double`, `float`, `int`, `long`), then
        all `siftDownWithIndices` overloads.
  - [x] Task 3.3. `final int[] indices` → `final var indices`.
- [x] Task 4. Reorder and apply `var` in `ShellSorter` _(java)_ — done; existing tests unchanged and green, ShellSorter: 95.5% / 91.7%, no new Checkstyle/PMD/CPD/SpotBugs issues.
  - [x] Task 4.1. Group `sort` ×5, then `sortWithIndices` ×5, then `getMethod()`.
  - [x] Task 4.2. `final int[] indices` → `final var indices`; `for (int …)` → `for (var …)` (10 loops).
- [x] Task 5. Reorder and apply `var` in `StraightInsertionSorter` _(java)_ — done; existing tests unchanged and green, StraightInsertionSorter: 92.4% / 87.5%, no new Checkstyle/PMD/CPD/SpotBugs issues.
  - [x] Task 5.1. Group `sort` ×5, then `sortWithIndices` ×5, then `getMethod()`.
  - [x] Task 5.2. `final int[] indices` → `final var indices`; `for (int …)` → `for (var …)` (10 loops).
- [x] Task 6. Enforce overload ordering in Checkstyle _(java)_ — done; checkstyle.xml, `mvn verify` clean.
  - [x] Task 6.1. Add `<module name="OverloadMethodsDeclarationOrder"/>` to the TreeWalker "coding" block of
        `checkstyle.xml`, next to `DeclarationOrder`.
- [x] Task 7. Add Mockito as a test dependency _(java)_ — done; pom.xml, Mockito 5.25.0, JaCoCo still writes `target/jacoco.exec`.
  - [x] Task 7.1. In `pom.xml` add `org.mockito:mockito-core` and `org.mockito:mockito-junit-jupiter` (newest 5.x,
        `test` scope) after the JUnit dependency.
  - [x] Task 7.2. Add a `maven-dependency-plugin` execution with goal `properties` and configure
        `maven-surefire-plugin` with
        `<argLine>@{argLine} -javaagent:${org.mockito:mockito-core:jar}</argLine>`; add an empty `<argLine/>`
        property in `<properties>` so `@{argLine}` resolves when JaCoCo is skipped. Verify JaCoCo still writes
        `target/jacoco.exec`.
Group validation (run by the group skill, not a task): delegate `mvn verify` to `iru-gate-runner` (`iru-java-test` full suite, then
      `iru-java-code-quality`): all existing tests pass unchanged, Checkstyle (with the new module), PMD, CPD and
      SpotBugs are clean. Record the `/iru-java-coverage` baseline for Group 2.

### Group 2 — Test refactor (one task per test class)

Parallelizable: yes — each task rewrites a different test file; all depend on Group 1 (Mockito on the classpath,
production code final). Validation (full suite + coverage vs. the Group 1 baseline) runs once after all tasks.

- [x] Task 8. Rewrite `SorterTest` _(java)_ — implemented; full suite 340 tests pass, coverage at or above baseline, no new quality issues
  - [x] Task 8.1. Rename/split every test per the conventions. `testCreate` →
        `create_whenNoMethod_returnsDefaultSorter` plus one `create_whenMethodIs<Method>_returns<Class>` per
        `SortingMethod` (or one `@ParameterizedTest` `create_whenMethodProvided_returnsSorterWithThatMethod` over
        `@EnumSource(SortingMethod.class)`, asserting `getMethod()` and the instance class).
  - [x] Task 8.2. Replace `Sorter.create()` for sort/sortWithIndices convenience tests with
        `final Sorter<Date> sorter = mock(Sorter.class, CALLS_REAL_METHODS);` (explicit type: generic mock) and
        `verify(sorter).sort(array, 0, array.length)` / `verify(sorter).sortWithIndices(...)` style delegation tests
        (`sort_whenWholeDoubleArray_delegatesToRangeSort`, `sort_whenComparableRange_delegatesWithNaturalOrderComparator`
        using `any(Comparator.class)`, …). Remove range-sort correctness tests that only duplicate the concrete sorter
        tests (they stay covered in Tasks 9–13).
  - [x] Task 8.3. `select`/`median` tests run on the `CALLS_REAL_METHODS` mock (they call only concrete methods);
        compute expected values from a copy sorted with `Arrays.sort`. Split result vs. each `assertThrows`. Rename
        the boxed variants explicitly (`median_whenBoxedDoubleArrayHasEvenLength_returnsAverageOfMiddleElements`, …);
        no `...2` suffixes.
  - [x] Task 8.4. Replace the three anonymous `new ComparatorAndAverager<>() { … }` with a Mockito mock created in a
        private helper, e.g.
        ```java
        final ComparatorAndAverager<Date> comparator = mock(ComparatorAndAverager.class);
        when(comparator.compare(any(), any())).thenAnswer(i -> i.<Date>getArgument(0).compareTo(i.getArgument(1)));
        when(comparator.average(any(), any())).thenAnswer(i -> new Date((long) (HALF *
                (i.<Date>getArgument(0).getTime() + i.<Date>getArgument(1).getTime()))));
        ```
  - [x] Task 8.5. `AverageableDate`: `final` on all parameters, `final var that = (AverageableDate) o;`, Javadoc on
        the class, field, constructor and methods; keep it last in the class (nested type band), make it
        `private static final class`.
  - [x] Task 8.6. `0.5` → `private static final double HALF = 0.5;` (and any other meaningful literal); `for (var …)`
        everywhere; explicit `Date otherMedian`/`int otherMedian` initialised locals → `final var`; Javadoc on class,
        constants, every test and helper; order: constants → tests → private helpers → nested types.
- [x] Task 9. Rewrite `QuicksortSorterTest` _(java)_ — implemented; full suite 340 tests pass, coverage at or above baseline, no new quality issues
  - [x] Task 9.1. Split/rename the 11 tests (result test + one test per `assertThrows` condition per overload;
        `getMethod_whenCalled_returnsQuicksortSortingMethod`); extract random-array fixtures into private helpers.
  - [x] Task 9.2. `for (var …)`, `final var` locals, Javadoc everywhere, named constants, member ordering.
- [x] Task 10. Rewrite `HeapsortSorterTest` _(java)_ — same as Task 9 (`final var randomizer` at former line 75). — implemented; full suite 340 tests pass, coverage at or above baseline, no new quality issues.
- [x] Task 11. Rewrite `ShellSorterTest` _(java)_ — same as Task 9 (`var prevValue` at former line 361). — implemented; full suite 340 tests pass, coverage at or above baseline, no new quality issues.
- [x] Task 12. Rewrite `StraightInsertionSorterTest` _(java)_ — same as Task 9. — implemented; full suite 340 tests pass, coverage at or above baseline, no new quality issues.
- [x] Task 13. Rewrite `SystemSorterTest` _(java)_ — same as Task 9, keeping the current expectations for
      `sortWithIndices` (inherited from `QuicksortSorter`) unchanged — implemented; full suite 340 tests pass, coverage at or above baseline, no new quality issues
- [x] Task 14. Rewrite `BuildInfoTest` _(java)_ — implemented; full suite 340 tests pass, coverage at or above baseline, no new quality issues
  - [x] Task 14.1. `getInstance_whenCalledTwice_returnsSameInstance` and one test per getter or
        `getters_whenBuildInfoLoaded_returnNonNullValues` split per asserted property; Javadoc.
- [x] Task 15. Rewrite `SortingExceptionTest` _(java)_ — implemented; full suite 340 tests pass, coverage at or above baseline, no new quality issues
  - [x] Task 15.1. One test per constructor: `constructor_whenNoArguments_createsExceptionWithoutMessage`,
        `constructor_whenMessage_keepsMessage`, `constructor_whenMessageAndCause_keepsBoth`,
        `constructor_whenCause_keepsCause`; constants for message text; Javadoc.
Group validation (run by the group skill, not a task): delegate the full test suite and `/iru-java-coverage` to `iru-gate-runner`: all
      pass, line/branch coverage of every main class ≥ the Group 1 baseline. `grep -rE 'void test[A-Z]' src/test`
      returns nothing.

### Group 3 — Enforcement on tests and documentation

Parallelizable: yes — Task 16 edits `pom.xml` and test sources, Task 17 edits only `CLAUDE.md`.

- [x] Task 16. Run Checkstyle on test sources _(java)_ — pom.xml, src/test package-info.java, 7 test files (import order, 1 @param, 1 HiddenField); `mvn verify` exit 0 (340 tests, Checkstyle/PMD/CPD/SpotBugs clean, no suppressions); coverage unchanged.
  - [x] Task 16.1. Set `<includeTestSourceDirectory>true</includeTestSourceDirectory>` in the `maven-checkstyle-plugin`
        `<configuration>` of `<build>` (and the matching `<reporting>` entry).
  - [x] Task 16.2. Add `src/test/java/com/irurueta/sorting/package-info.java` (license header + package Javadoc) for
        `JavadocPackage`.
  - [x] Task 16.3. Fix every remaining Checkstyle finding in `src/test` (e.g. `MultipleStringLiterals`, `MagicNumber`,
        `TrailingComment`, `HiddenField`). Only if a finding is inherent to tests and cannot be fixed sensibly, add a
        narrowly scoped `checks="…" files="src/test/.*"` suppression and justify it in the commit/PR.
  - [x] Task 16.4. Delegate `mvn verify` to `iru-gate-runner`: Checkstyle, PMD, CPD, SpotBugs clean; tests pass.
- [x] Task 17. Document the conventions in `CLAUDE.md` — CLAUDE.md only.
  - [x] Task 17.1. Add a "Coding conventions" section pointing to `.claude/skills/iru-java-code-one-task/reference/`
        as the source of truth, stating: member ordering public → private with contiguous overloads (enforced by
        `DeclarationOrder`, `OverloadMethodsDeclarationOrder`, `InnerTypeLast`, on main and test sources);
        `final var` for inferable locals and loop variables, explicit types only for uninitialised algorithm locals;
        test method names `method_whenCondition_expectedResult`, one behaviour per test, `constructor` prefix;
        Javadoc on all test members; Mockito mocks/spies (abstract `Sorter` via `CALLS_REAL_METHODS`), never
        hand-written fakes; named constants in tests; JUnit assertions only.
  - [x] Task 17.2. Update the "Common commands" example `QuicksortSorterTest#testSortWithComparator` to an existing
        new method name, and mention that Checkstyle now covers test sources and that Mockito is a test dependency.
