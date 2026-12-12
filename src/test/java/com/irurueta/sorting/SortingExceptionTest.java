/*
 * Copyright (C) 2012 Alberto Irurueta Carro (alberto@irurueta.com)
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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Tests {@link SortingException}.
 */
class SortingExceptionTest {

    /**
     * Message used to build exceptions.
     */
    private static final String MESSAGE = "message";

    /**
     * Message of the cause exception.
     */
    private static final String CAUSE_MESSAGE = "cause message";

    /**
     * Verifies that an exception built without arguments has neither message nor cause.
     */
    @Test
    void constructor_whenNoArguments_createsExceptionWithoutMessage() {
        final var ex = new SortingException();

        assertNull(ex.getMessage());
        assertNull(ex.getCause());
    }

    /**
     * Verifies that an exception built with a message keeps it and has no cause.
     */
    @Test
    void constructor_whenMessage_keepsMessage() {
        final var ex = new SortingException(MESSAGE);

        assertEquals(MESSAGE, ex.getMessage());
        assertNull(ex.getCause());
    }

    /**
     * Verifies that an exception built with a message and a cause keeps both.
     */
    @Test
    void constructor_whenMessageAndCause_keepsBoth() {
        final var cause = new Exception(CAUSE_MESSAGE);
        final var ex = new SortingException(MESSAGE, cause);

        assertEquals(MESSAGE, ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    /**
     * Verifies that an exception built with a cause keeps it and derives its message from it.
     */
    @Test
    void constructor_whenCause_keepsCause() {
        final var cause = new Exception(CAUSE_MESSAGE);
        final var ex = new SortingException(cause);

        assertSame(cause, ex.getCause());
        assertEquals(cause.toString(), ex.getMessage());
    }
}
