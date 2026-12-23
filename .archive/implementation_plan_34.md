# Implementation plan — Update `irurueta-statistics` to 1.5.0-SNAPSHOT

## Task summary

Source: GitHub issue #34 (https://github.com/albertoirurueta/irurueta-sorting/issues/34)
Base branch: develop
Evidence: none

Move the test-scope `com.irurueta:irurueta-statistics` dependency from 1.4.2 to 1.5.0-SNAPSHOT, as the issue asks.

Choices made on the user's behalf (challenge them in review):

- **Declare the Maven Central snapshots repository in `pom.xml`**: snapshots are not served by Maven Central's release
  repository, so without this the version bump only builds on machines that already have the snapshot installed
  locally and breaks CI. The block mirrors the one in `irurueta-geometry` (`central-portal-snapshots`), with releases
  disabled so release artifacts keep coming from Maven Central only.
- **Changelog entry under `[Unreleased]`**: earlier dependency updates are recorded there. `whats-new.adoc` has only
  released versions, so it is left for the release.
- **No source or test changes**: the only source difference between both versions is in `Gamma.java`, and this project
  uses only `UniformRandomizer`.

Follow-up at release time: replace the snapshot with the final `irurueta-statistics` version before releasing
`irurueta-sorting` 1.5.0.

Open clarifications: none

## Acceptance criteria coverage

| # | Criterion | Verification method | Covered by tasks | Evidence |
|---|---|---|---|---|
| 1 | "Update irurueta-statistics dependency to 1.5.0-SNAPSHOT" | CLI: `mvn dependency:tree` shows 1.5.0-SNAPSHOT, test scope | Task 1.1, Task 2.1 | cli |
| 2 | derived: the snapshot resolves on a machine with an empty local Maven repository, as in CI | CLI: `mvn dependency:get` with an empty `maven.repo.local` | Task 1.2, Task 2.1 | cli |
| 3 | derived: all existing tests and the enforced static analysis pass with the new version | unit tests and `mvn verify` | Task 2.2 | text |

## Current code state

- `pom.xml:47-52` declares `irurueta-statistics` 1.4.2 with `<scope>test</scope>`; it is the only irurueta dependency.
  `pom.xml` has no `<repositories>` section, and neither does `mvnsettings.xml` (used only by the CI deploy step).
- 1.5.0-SNAPSHOT is published at `https://central.sonatype.com/repository/maven-snapshots/`. Checked with an empty
  local repository: it does not resolve with the default repositories, and resolves once that one is added.
- Six test classes in `src/test/java/com/irurueta/sorting` import `com.irurueta.statistics.UniformRandomizer`. Main
  sources have no dependencies.
- `CHANGELOG.md:8` has an empty `## [Unreleased]` section.
- `CLAUDE.md` refers to the version "as declared in `pom.xml`", so it needs no change.
- Maven may rewrite `src/main/resources/com/irurueta/sorting/build-info.properties`; never commit that change.

## Implementation steps

### Group 1 — `Parallelizable: yes` (single task)

- [x] Task 1. Update the dependency — changed `pom.xml` and `CHANGELOG.md`, no tests needed; `mvn clean
  test` passed (340 tests). Coverage, Javadoc and quality diff not applicable (no Java changes); license headers not
  applicable to these files.
  - [x] Task 1.1. In `pom.xml`, change the `irurueta-statistics` `<version>` from `1.4.2` to `1.5.0-SNAPSHOT`, keeping
    the `test` scope.
  - [x] Task 1.2. In `pom.xml`, add between `</dependencies>` and `<properties>`:
    ```xml
    <repositories>
        <!-- Maven Central snapshots, needed while irurueta-statistics is consumed as a SNAPSHOT (#34) -->
        <repository>
            <id>central-portal-snapshots</id>
            <name>Central Portal Snapshots</name>
            <url>https://central.sonatype.com/repository/maven-snapshots/</url>
            <releases>
                <enabled>false</enabled>
            </releases>
            <snapshots>
                <enabled>true</enabled>
            </snapshots>
        </repository>
    </repositories>
    ```
  - [x] Task 1.3. In `CHANGELOG.md`, under `## [Unreleased]`, add a `### Changed` section with: "Updated the test-scope
    `irurueta-statistics` dependency to 1.5.0-SNAPSHOT, resolved from the Maven Central snapshots repository."

### Group 2 — `Parallelizable: yes` (single task)

- [x] Task 2. Verify the update — verification only, no tests added. `dependency:tree` shows 1.5.0-SNAPSHOT (test);
  clean-repository `dependency:get` fetched build 20261223.103630-27 from `central-portal-snapshots`; `mvn clean verify`
  passed (340 tests, 0 Checkstyle/PMD/CPD/SpotBugs findings, 96.7% project line coverage).
  - [x] Task 2.1. Check that `mvn dependency:tree -Dincludes=com.irurueta` reports 1.5.0-SNAPSHOT with test scope, and
    that `mvn dependency:get -Dartifact=com.irurueta:irurueta-statistics:1.5.0-SNAPSHOT -Dmaven.repo.local=<empty
    temporary directory>` succeeds. The two commands are independent and can run at the same time.
  - [x] Task 2.2. Run `mvn verify` once (all unit tests plus Checkstyle, PMD, CPD and SpotBugs) through the
    `iru-gate-runner` agent and check it passes with no new findings. Never run two builds at once in this checkout:
    they share `target/`.
