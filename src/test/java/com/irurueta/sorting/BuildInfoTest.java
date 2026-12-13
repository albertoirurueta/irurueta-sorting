/*
 * Copyright (C) 2015 Alberto Irurueta Carro (alberto@irurueta.com)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.irurueta.sorting;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Tests {@link BuildInfo}.
 */
class BuildInfoTest {

    /**
     * Expected group id of this library.
     */
    private static final String EXPECTED_GROUP_ID = "com.irurueta";

    /**
     * Expected artifact id of this library.
     */
    private static final String EXPECTED_ARTIFACT_ID = "irurueta-sorting";

    /**
     * Verifies that consecutive calls return the same cached singleton instance.
     */
    @Test
    void getInstance_whenCalledTwice_returnsSameInstance() {
        final var info1 = BuildInfo.getInstance();
        final var info2 = BuildInfo.getInstance();

        assertNotNull(info1);
        assertSame(info1, info2);
    }

    /**
     * Verifies that the build timestamp is loaded from the properties file.
     */
    @Test
    void getBuildTimestamp_whenBuildInfoLoaded_returnsNonNullValue() {
        final var info = BuildInfo.getInstance();

        assertNotNull(info.getBuildTimestamp());
    }

    /**
     * Verifies that the build timestamp getter returns defensive copies.
     */
    @Test
    void getBuildTimestamp_whenCalledTwice_returnsEqualDefensiveCopies() {
        final var info = BuildInfo.getInstance();

        final var timestamp1 = info.getBuildTimestamp();
        final var timestamp2 = info.getBuildTimestamp();

        assertNotSame(timestamp1, timestamp2);
        assertEquals(timestamp1, timestamp2);
    }

    /**
     * Verifies that the group id is loaded from the properties file.
     */
    @Test
    void getGroupId_whenBuildInfoLoaded_returnsGroupId() {
        final var info = BuildInfo.getInstance();

        assertEquals(EXPECTED_GROUP_ID, info.getGroupId());
    }

    /**
     * Verifies that the artifact id is loaded from the properties file.
     */
    @Test
    void getArtifactId_whenBuildInfoLoaded_returnsArtifactId() {
        final var info = BuildInfo.getInstance();

        assertEquals(EXPECTED_ARTIFACT_ID, info.getArtifactId());
    }

    /**
     * Verifies that the version is loaded from the properties file and is not blank.
     */
    @Test
    void getVersion_whenBuildInfoLoaded_returnsNonBlankValue() {
        final var info = BuildInfo.getInstance();

        final var version = info.getVersion();

        assertNotNull(version);
        assertFalse(version.isBlank());
    }

    /**
     * Verifies that the build number getter can be read without failing, since it is only
     * populated by CI builds.
     */
    @Test
    void getBuildNumber_whenBuildInfoLoaded_doesNotFail() {
        final var info = BuildInfo.getInstance();

        final var buildNumber = info.getBuildNumber();

        assertEquals(buildNumber, info.getBuildNumber());
    }

    /**
     * Verifies that the commit getter can be read without failing, since it is only populated
     * by CI builds.
     */
    @Test
    void getCommit_whenBuildInfoLoaded_doesNotFail() {
        final var info = BuildInfo.getInstance();

        final var commit = info.getCommit();

        assertEquals(commit, info.getCommit());
    }

    /**
     * Verifies that the branch getter can be read without failing, since it is only populated
     * by CI builds.
     */
    @Test
    void getBranch_whenBuildInfoLoaded_doesNotFail() {
        final var info = BuildInfo.getInstance();

        final var branch = info.getBranch();

        assertEquals(branch, info.getBranch());
    }
}
