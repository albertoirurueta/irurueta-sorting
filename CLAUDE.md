# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project overview

`irurueta-sorting` is a small, dependency-free Java 21 library (Maven, `com.irurueta:irurueta-sorting`) that sorts and
selects elements in `double[]`, `float[]`, `int[]`, `long[]`, and object arrays (via `Comparable`/`Comparator`). All
public source lives under `src/main/java/com/irurueta/sorting`, and every class has a mirroring test class under
`src/test/java/com/irurueta/sorting`.

## Common commands

```bash
mvn test          # run unit tests (Surefire; Mockito is a test dependency, its agent is wired in the argLine via `mockito.agent.jar`)
mvn package        # build the JAR, run tests, generate JaCoCo coverage
mvn site           # generate Checkstyle/PMD/SpotBugs/Javadoc/coverage reports
```

Run a single test class or method with Surefire's `-Dtest` filter:

```bash
mvn test -Dtest=QuicksortSorterTest
mvn test -Dtest=QuicksortSorterTest#sort_whenDoubleArrayRange_sortsRangeAscending
```

Static analysis (Checkstyle with the project's `checkstyle.xml`, PMD, PMD's CPD copy/paste detector and SpotBugs)
is enforced by the `check` goals bound to the `verify` phase of `pom.xml`, so `mvn verify` fails on any finding.
Checkstyle covers both main and test sources (`includeTestSourceDirectory`). They can also be run explicitly:

```bash
mvn checkstyle:check
mvn pmd:check
mvn pmd:cpd-check
mvn spotbugs:check
```

CPD exclusion: the per-element-type (`double`/`float`/`int`/`long`) copies of the algorithms in `QuicksortSorter`,
`HeapsortSorter`, `ShellSorter` and `Sorter` are intentionally duplicated (no boxing, for performance). They are
excluded from CPD by `// CPD-OFF` comments (PMD itself still analyzes them): right after the `package` statement in
the three sorter classes, and only around the range-based `select`/`median` blocks (closed with `// CPD-ON`) in
`Sorter`. The three sorter classes are also excluded from Sonar through `sonar.cpd.exclusions` in `pom.xml`; `Sorter`
is not, because Sonar cannot exclude part of a file. Keep both in sync when adding a new
per-type algorithm class.

Antora documentation (source in `docs/modules/ROOT`) is built separately:

```bash
cd docs
npx antora antora-playbook.yml
```

## Architecture

Every algorithm implements the same contract by extending the abstract class `Sorter<T>`
(`src/main/java/com/irurueta/sorting/Sorter.java`), which is the entry point to the whole library:

- Overloaded `sort(...)` / `sortWithIndices(...)` methods exist per primitive array type (`double[]`, `float[]`,
  `int[]`, `long[]`) plus a generic `T[]` + `Comparator<T>` variant. Subclasses only implement the abstract
  `fromIndex`/`toIndex` variants; `Sorter` provides the convenience overloads (whole-array, `Comparable[]`) on top of
  them.
- `sortWithIndices` returns an `int[]` of original positions so callers can reorder companion
  arrays/collections consistently with the sorted values.
- `select(k, array, ...)` and `median(array, ...)` find the k-th smallest element / median via partial partitioning
  (Numerical Recipes' `select` algorithm) without fully sorting — same per-type overload pattern as `sort`.
  `median` on object arrays requires a `ComparatorAndAverager<T>` (see below) to compute the average of the two
  middle elements for even-length arrays.
- `Sorter.create()` / `Sorter.create(SortingMethod)` is the factory entry point; each `SortingMethod` enum value
  maps to one concrete subclass.

Concrete implementations (all under the same package, each `extends Sorter<T>` unless noted):

- `StraightInsertionSorter`, `ShellSorter`, `QuicksortSorter`, `HeapsortSorter` — independent algorithm
  implementations based on *Numerical Recipes, 3rd Edition*.
- `SystemSorter` — **extends `QuicksortSorter`**, not `Sorter` directly. It overrides only the primitive-array/`T[]`
  `sort` methods to delegate to `java.util.Arrays.sort`, but inherits `select`/`median` and `sortWithIndices` from
  `QuicksortSorter`.

Supporting types:

- `SortingMethod` — enum selecting the algorithm; used by `Sorter.create(...)`.
- `ComparatorAndAverager<T>` (extends `Comparator<T>`) and `ComparableAndAverageable<T>` (extends `Comparable<T>`) —
  used only by `median()` on object arrays, since computing a median for an even-length array requires averaging two
  middle elements, not just comparing them.
- `SortingException` — checked exception thrown by `sort`/`sortWithIndices` implementations.
- `BuildInfo` — reads `build-info.properties` (generated at build time by the `groovy-maven-plugin` execution in
  `pom.xml`, which stamps group/artifact/version and CI build/commit/branch info into
  `src/main/resources/com/irurueta/sorting/build-info.properties`).

When adding a new sorting algorithm, follow the existing pattern: extend `Sorter<T>`, implement the `fromIndex`/
`toIndex` overloads for each primitive type plus the `T[]`/`Comparator<T>` variant, implement `getMethod()`, add a
`SortingMethod` enum value, and wire it into `Sorter.create(SortingMethod)`.

## irurueta dependencies

This library belongs to the `com.irurueta` family, so the source code of its irurueta dependencies must be taken into
account: reuse what already exists there instead of reimplementing it.

- Before implementing an algorithm, data structure or utility, search the sources of the declared irurueta
  dependencies for an existing implementation.
- When one covers the need, reuse it (call it, extend it) instead of reimplementing it here.
- Respect each dependency's scope: test-scope code may only be reused from `src/test`; main sources must not gain a
  dependency just to reuse code. Adding a new irurueta dependency is a decision to raise with the user (consistent
  with "no new runtime dependency" in `.claude/skills/iru-java-code-one-task/reference/code-style.md`).

The sources are published on Maven Central as `<artifactId>-<version>-sources.jar`, next to each binary, under group
`com.irurueta`. Download them for the exact versions declared in `pom.xml`; they land in
`~/.m2/repository/com/irurueta/<artifactId>/<version>/` and can be read without extracting them:

```bash
mvn dependency:resolve-sources -DincludeGroupIds=com.irurueta
unzip -l ~/.m2/repository/com/irurueta/<artifactId>/<version>/<artifactId>-<version>-sources.jar
unzip -p ~/.m2/repository/com/irurueta/<artifactId>/<version>/<artifactId>-<version>-sources.jar <path>
```

Current irurueta dependencies (keep in sync with `pom.xml` when one is added, removed or rescoped):

- `com.irurueta:irurueta-statistics` (version as declared in `pom.xml`) — test scope (e.g. `UniformRandomizer` for
  randomized tests).

## Code style

- Checkstyle (`checkstyle.xml`) enforces: 120-char line length, no tabs, full Javadoc on every type/method/field
  (including private fields — `JavadocVariable`), `ImportOrder`, and package-level Javadoc via `JavadocPackage`
  (every package needs a `package-info.java`).
- Existing source files carry an Apache 2.0 license header (`Copyright (C) <year> Alberto Irurueta Carro`) — match
  this when adding new files.
- Tests use JUnit 5 (`org.junit.jupiter`) and commonly drive randomized property-based checks across many iterations
  using `com.irurueta.statistics.UniformRandomizer` (test-scope dependency) rather than fixed fixtures — see
  `QuicksortSorterTest` for the pattern (random array length/bounds, assert sortedness, assert exceptions on invalid
  `fromIndex`/`toIndex`).

## Coding conventions

The source of truth is `.claude/skills/iru-java-code-one-task/reference/` (`class-member-ordering.md`, `code-style.md`,
`mandatory-rules.md`, `testing.md`). Summary of what must be preserved, on main and test sources alike:

- **Member ordering**: constants, static fields, instance fields, constructors, methods, nested types; each band from
  `public` to `private`; all overloads of one name are contiguous (abstract and concrete together). Enforced by
  Checkstyle `DeclarationOrder`, `OverloadMethodsDeclarationOrder` and `InnerTypeLast`.
- **Type inference**: `final var` for every inferable local and `for (var i = ...)` loop variable; explicit types
  only for uninitialised locals (the Numerical Recipes algorithm locals) or where `var` would change the type.
- **Test names**: `method_whenCondition_expectedResult` (e.g. `sort_whenDoubleArrayRange_sortsRangeAscending`), with
  the `constructor` prefix for constructors; one behaviour per test method.
- **Test documentation and style**: Javadoc on every test class, method, field, constant and helper; `final`
  parameters; meaningful literals as named `private static final` constants; shared fixtures in private helpers
  placed after the tests.
- **Test tooling**: JUnit `Assertions` only; Mockito mocks/spies instead of hand-written fakes (the abstract `Sorter`
  is tested through `mock(Sorter.class, CALLS_REAL_METHODS)`).
