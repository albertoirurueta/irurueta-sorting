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

import com.irurueta.statistics.UniformRandomizer;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link ShellSorter}.
 */
class ShellSorterTest {

    /**
     * Minimum length of randomly generated arrays.
     */
    private static final int MIN_LENGTH = 10;

    /**
     * Maximum length of randomly generated arrays.
     */
    private static final int MAX_LENGTH = 100;

    /**
     * Minimum value of randomly generated array elements.
     */
    private static final int MIN_VALUE = 0;

    /**
     * Maximum value of randomly generated array elements.
     */
    private static final int MAX_VALUE = 100;

    /**
     * Number of randomized repetitions of each correctness test.
     */
    private static final int TIMES = 50;

    /**
     * Absolute tolerance used when comparing floating point values (exact equality expected).
     */
    private static final double ABSOLUTE_ERROR = 0.0;

    /**
     * Checks that {@link ShellSorter#sort} on a random Date array range sorts that range in ascending order.
     */
    @Test
    void sort_whenComparatorRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer);
            final var fromIndex = randomFromIndex(randomizer, length);
            final var toIndex = randomToIndex(randomizer, fromIndex, length);
            final var array = randomComparatorArray(randomizer, length);
            final var sorter = new ShellSorter<Date>();
            sorter.sort(array, fromIndex, toIndex, Comparator.naturalOrder());

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue.compareTo(array[i]) <= 0);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that {@link ShellSorter#sort} on a Date array throws {@link IllegalArgumentException} when the from index
     *     is greater than the to index.
     */
    @Test
    void sort_whenDateFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomComparatorArray(randomizer, length);
        final var sorter = new ShellSorter<Date>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@link ShellSorter#sort} on a Date array throws {@link ArrayIndexOutOfBoundsException} when the from
     *     index is negative.
     */
    @Test
    void sort_whenDateFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomComparatorArray(randomizer, length);
        final var sorter = new ShellSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, toIndex));
    }

    /**
     * Checks that {@link ShellSorter#sort} on a Date array throws {@link ArrayIndexOutOfBoundsException} when the to
     *     index is greater than the array length.
     */
    @Test
    void sort_whenDateToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomComparatorArray(randomizer, length);
        final var sorter = new ShellSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, fromIndex, length + 1));
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a random Date array range sorts that range in ascending order
     *     and returns the original positions of the sorted elements.
     */
    @Test
    void sortWithIndices_whenComparatorRange_sortsRangeAndReturnsOriginalPositions() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer);
            final var fromIndex = randomFromIndex(randomizer, length);
            final var toIndex = randomToIndex(randomizer, fromIndex, length);
            final var array = randomComparatorArray(randomizer, length);
            final var original = Arrays.copyOf(array, length);
            final var sorter = new ShellSorter<Date>();
            final var indices = sorter.sortWithIndices(array, fromIndex, toIndex, Date::compareTo);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue.compareTo(array[i]) <= 0);
                assertEquals(original[indices[i]], array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a Date array throws {@link IllegalArgumentException} when the
     *     from index is greater than the to index.
     */
    @Test
    void sortWithIndices_whenDateFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomComparatorArray(randomizer, length);
        final var sorter = new ShellSorter<Date>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sortWithIndices(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a Date array throws {@link ArrayIndexOutOfBoundsException}
     *     when the from index is negative.
     */
    @Test
    void sortWithIndices_whenDateFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomComparatorArray(randomizer, length);
        final var sorter = new ShellSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, toIndex));
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a Date array throws {@link ArrayIndexOutOfBoundsException}
     *     when the to index is greater than the array length.
     */
    @Test
    void sortWithIndices_whenDateToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomComparatorArray(randomizer, length);
        final var sorter = new ShellSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, fromIndex, length + 1));
    }

    /**
     * Checks that {@link ShellSorter#sort} on a random double array range sorts that range in ascending order.
     */
    @Test
    void sort_whenDoubleRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer);
            final var fromIndex = randomFromIndex(randomizer, length);
            final var toIndex = randomToIndex(randomizer, fromIndex, length);
            final var array = randomDoubleArray(randomizer, length);
            final var sorter = new ShellSorter<Double>();
            sorter.sort(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that {@link ShellSorter#sort} on a double array throws {@link IllegalArgumentException} when the from
     *     index is greater than the to index.
     */
    @Test
    void sort_whenDoubleFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomDoubleArray(randomizer, length);
        final var sorter = new ShellSorter<Double>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@link ShellSorter#sort} on a double array throws {@link ArrayIndexOutOfBoundsException} when the
     *     from index is negative.
     */
    @Test
    void sort_whenDoubleFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomDoubleArray(randomizer, length);
        final var sorter = new ShellSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, toIndex));
    }

    /**
     * Checks that {@link ShellSorter#sort} on a double array throws {@link ArrayIndexOutOfBoundsException} when the to
     *     index is greater than the array length.
     */
    @Test
    void sort_whenDoubleToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomDoubleArray(randomizer, length);
        final var sorter = new ShellSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, fromIndex, length + 1));
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a random double array range sorts that range in ascending
     *     order and returns the original positions of the sorted elements.
     */
    @Test
    void sortWithIndices_whenDoubleRange_sortsRangeAndReturnsOriginalPositions() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer);
            final var fromIndex = randomFromIndex(randomizer, length);
            final var toIndex = randomToIndex(randomizer, fromIndex, length);
            final var array = randomDoubleArray(randomizer, length);
            final var original = Arrays.copyOf(array, length);
            final var sorter = new ShellSorter<Double>();
            final var indices = sorter.sortWithIndices(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                assertEquals(original[indices[i]], array[i], ABSOLUTE_ERROR);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a double array throws {@link IllegalArgumentException} when
     *     the from index is greater than the to index.
     */
    @Test
    void sortWithIndices_whenDoubleFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomDoubleArray(randomizer, length);
        final var sorter = new ShellSorter<Double>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sortWithIndices(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a double array throws {@link ArrayIndexOutOfBoundsException}
     *     when the from index is negative.
     */
    @Test
    void sortWithIndices_whenDoubleFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomDoubleArray(randomizer, length);
        final var sorter = new ShellSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, toIndex));
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a double array throws {@link ArrayIndexOutOfBoundsException}
     *     when the to index is greater than the array length.
     */
    @Test
    void sortWithIndices_whenDoubleToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomDoubleArray(randomizer, length);
        final var sorter = new ShellSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, fromIndex, length + 1));
    }

    /**
     * Checks that {@link ShellSorter#sort} on a random float array range sorts that range in ascending order.
     */
    @Test
    void sort_whenFloatRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer);
            final var fromIndex = randomFromIndex(randomizer, length);
            final var toIndex = randomToIndex(randomizer, fromIndex, length);
            final var array = randomFloatArray(randomizer, length);
            final var sorter = new ShellSorter<Float>();
            sorter.sort(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that {@link ShellSorter#sort} on a float array throws {@link IllegalArgumentException} when the from
     *     index is greater than the to index.
     */
    @Test
    void sort_whenFloatFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomFloatArray(randomizer, length);
        final var sorter = new ShellSorter<Float>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@link ShellSorter#sort} on a float array throws {@link ArrayIndexOutOfBoundsException} when the
     *     from index is negative.
     */
    @Test
    void sort_whenFloatFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomFloatArray(randomizer, length);
        final var sorter = new ShellSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, toIndex));
    }

    /**
     * Checks that {@link ShellSorter#sort} on a float array throws {@link ArrayIndexOutOfBoundsException} when the to
     *     index is greater than the array length.
     */
    @Test
    void sort_whenFloatToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomFloatArray(randomizer, length);
        final var sorter = new ShellSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, fromIndex, length + 1));
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a random float array range sorts that range in ascending
     *     order and returns the original positions of the sorted elements.
     */
    @Test
    void sortWithIndices_whenFloatRange_sortsRangeAndReturnsOriginalPositions() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer);
            final var fromIndex = randomFromIndex(randomizer, length);
            final var toIndex = randomToIndex(randomizer, fromIndex, length);
            final var array = randomFloatArray(randomizer, length);
            final var original = Arrays.copyOf(array, length);
            final var sorter = new ShellSorter<Float>();
            final var indices = sorter.sortWithIndices(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                assertEquals(original[indices[i]], array[i], ABSOLUTE_ERROR);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a float array throws {@link IllegalArgumentException} when
     *     the from index is greater than the to index.
     */
    @Test
    void sortWithIndices_whenFloatFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomFloatArray(randomizer, length);
        final var sorter = new ShellSorter<Float>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sortWithIndices(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a float array throws {@link ArrayIndexOutOfBoundsException}
     *     when the from index is negative.
     */
    @Test
    void sortWithIndices_whenFloatFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomFloatArray(randomizer, length);
        final var sorter = new ShellSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, toIndex));
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a float array throws {@link ArrayIndexOutOfBoundsException}
     *     when the to index is greater than the array length.
     */
    @Test
    void sortWithIndices_whenFloatToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomFloatArray(randomizer, length);
        final var sorter = new ShellSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, fromIndex, length + 1));
    }

    /**
     * Checks that {@link ShellSorter#sort} on a random int array range sorts that range in ascending order.
     */
    @Test
    void sort_whenIntRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer);
            final var fromIndex = randomFromIndex(randomizer, length);
            final var toIndex = randomToIndex(randomizer, fromIndex, length);
            final var array = randomIntArray(randomizer, length);
            final var sorter = new ShellSorter<Integer>();
            sorter.sort(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that {@link ShellSorter#sort} on a int array throws {@link IllegalArgumentException} when the from index
     *     is greater than the to index.
     */
    @Test
    void sort_whenIntFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomIntArray(randomizer, length);
        final var sorter = new ShellSorter<Integer>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@link ShellSorter#sort} on a int array throws {@link ArrayIndexOutOfBoundsException} when the from
     *     index is negative.
     */
    @Test
    void sort_whenIntFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomIntArray(randomizer, length);
        final var sorter = new ShellSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, toIndex));
    }

    /**
     * Checks that {@link ShellSorter#sort} on a int array throws {@link ArrayIndexOutOfBoundsException} when the to
     *     index is greater than the array length.
     */
    @Test
    void sort_whenIntToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomIntArray(randomizer, length);
        final var sorter = new ShellSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, fromIndex, length + 1));
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a random int array range sorts that range in ascending order
     *     and returns the original positions of the sorted elements.
     */
    @Test
    void sortWithIndices_whenIntRange_sortsRangeAndReturnsOriginalPositions() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer);
            final var fromIndex = randomFromIndex(randomizer, length);
            final var toIndex = randomToIndex(randomizer, fromIndex, length);
            final var array = randomIntArray(randomizer, length);
            final var original = Arrays.copyOf(array, length);
            final var sorter = new ShellSorter<Integer>();
            final var indices = sorter.sortWithIndices(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                assertEquals(original[indices[i]], array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a int array throws {@link IllegalArgumentException} when the
     *     from index is greater than the to index.
     */
    @Test
    void sortWithIndices_whenIntFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomIntArray(randomizer, length);
        final var sorter = new ShellSorter<Integer>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sortWithIndices(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a int array throws {@link ArrayIndexOutOfBoundsException}
     *     when the from index is negative.
     */
    @Test
    void sortWithIndices_whenIntFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomIntArray(randomizer, length);
        final var sorter = new ShellSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, toIndex));
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a int array throws {@link ArrayIndexOutOfBoundsException}
     *     when the to index is greater than the array length.
     */
    @Test
    void sortWithIndices_whenIntToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomIntArray(randomizer, length);
        final var sorter = new ShellSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, fromIndex, length + 1));
    }

    /**
     * Checks that {@link ShellSorter#sort} on a random long array range sorts that range in ascending order.
     */
    @Test
    void sort_whenLongRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer);
            final var fromIndex = randomFromIndex(randomizer, length);
            final var toIndex = randomToIndex(randomizer, fromIndex, length);
            final var array = randomLongArray(randomizer, length);
            final var sorter = new ShellSorter<Long>();
            sorter.sort(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that {@link ShellSorter#sort} on a long array throws {@link IllegalArgumentException} when the from index
     *     is greater than the to index.
     */
    @Test
    void sort_whenLongFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomLongArray(randomizer, length);
        final var sorter = new ShellSorter<Long>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@link ShellSorter#sort} on a long array throws {@link ArrayIndexOutOfBoundsException} when the from
     *     index is negative.
     */
    @Test
    void sort_whenLongFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomLongArray(randomizer, length);
        final var sorter = new ShellSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, toIndex));
    }

    /**
     * Checks that {@link ShellSorter#sort} on a long array throws {@link ArrayIndexOutOfBoundsException} when the to
     *     index is greater than the array length.
     */
    @Test
    void sort_whenLongToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomLongArray(randomizer, length);
        final var sorter = new ShellSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, fromIndex, length + 1));
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a random long array range sorts that range in ascending order
     *     and returns the original positions of the sorted elements.
     */
    @Test
    void sortWithIndices_whenLongRange_sortsRangeAndReturnsOriginalPositions() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer);
            final var fromIndex = randomFromIndex(randomizer, length);
            final var toIndex = randomToIndex(randomizer, fromIndex, length);
            final var array = randomLongArray(randomizer, length);
            final var original = Arrays.copyOf(array, length);
            final var sorter = new ShellSorter<Long>();
            final var indices = sorter.sortWithIndices(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                assertEquals(original[indices[i]], array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a long array throws {@link IllegalArgumentException} when the
     *     from index is greater than the to index.
     */
    @Test
    void sortWithIndices_whenLongFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomLongArray(randomizer, length);
        final var sorter = new ShellSorter<Long>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sortWithIndices(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a long array throws {@link ArrayIndexOutOfBoundsException}
     *     when the from index is negative.
     */
    @Test
    void sortWithIndices_whenLongFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomLongArray(randomizer, length);
        final var sorter = new ShellSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, toIndex));
    }

    /**
     * Checks that {@link ShellSorter#sortWithIndices} on a long array throws {@link ArrayIndexOutOfBoundsException}
     *     when the to index is greater than the array length.
     */
    @Test
    void sortWithIndices_whenLongToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var length = randomLength(randomizer);
        final var fromIndex = randomFromIndex(randomizer, length);
        final var toIndex = randomToIndex(randomizer, fromIndex, length);
        final var array = randomLongArray(randomizer, length);
        final var sorter = new ShellSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, fromIndex, length + 1));
    }

    /**
     * Checks that {@link ShellSorter#getMethod()} returns the Shell sorting method.
     */
    @Test
    void getMethod_whenCalled_returnsShellSortingMethod() {
        final var sorter = new ShellSorter<>();

        assertEquals(SortingMethod.SHELL_SORTING_METHOD, sorter.getMethod());
    }

    /**
     * Generates a random array length.
     *
     * @param randomizer randomizer used to generate the value.
     * @return random length between {@link #MIN_LENGTH} and {@link #MAX_LENGTH}.
     */
    private static int randomLength(final UniformRandomizer randomizer) {
        return randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
    }

    /**
     * Generates a random valid start index of a range.
     *
     * @param randomizer randomizer used to generate the value.
     * @param length     array length.
     * @return random from index leaving room for at least one more element.
     */
    private static int randomFromIndex(final UniformRandomizer randomizer, final int length) {
        return randomizer.nextInt(0, length - 2);
    }

    /**
     * Generates a random valid end index of a range.
     *
     * @param randomizer randomizer used to generate the value.
     * @param fromIndex  start index of the range.
     * @param length     array length.
     * @return random to index greater than the from index and lower than the array length.
     */
    private static int randomToIndex(final UniformRandomizer randomizer, final int fromIndex, final int length) {
        return randomizer.nextInt(fromIndex + 1, length);
    }

    /**
     * Generates an array of random dates.
     *
     * @param randomizer randomizer used to generate the values.
     * @param length     array length.
     * @return array of random dates.
     */
    private static Date[] randomComparatorArray(final UniformRandomizer randomizer, final int length) {
        final var array = new Date[length];
        for (var i = 0; i < length; i++) {
            array[i] = new Date(randomizer.nextLong(MIN_VALUE, MAX_VALUE));
        }
        return array;
    }

    /**
     * Generates an array of random double values.
     *
     * @param randomizer randomizer used to generate the values.
     * @param length     array length.
     * @return array of random double values.
     */
    private static double[] randomDoubleArray(final UniformRandomizer randomizer, final int length) {
        final var array = new double[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextDouble(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }

    /**
     * Generates an array of random float values.
     *
     * @param randomizer randomizer used to generate the values.
     * @param length     array length.
     * @return array of random float values.
     */
    private static float[] randomFloatArray(final UniformRandomizer randomizer, final int length) {
        final var array = new float[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextFloat((float) MIN_VALUE, (float) MAX_VALUE);
        }
        return array;
    }

    /**
     * Generates an array of random int values.
     *
     * @param randomizer randomizer used to generate the values.
     * @param length     array length.
     * @return array of random int values.
     */
    private static int[] randomIntArray(final UniformRandomizer randomizer, final int length) {
        final var array = new int[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextInt(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }

    /**
     * Generates an array of random long values.
     *
     * @param randomizer randomizer used to generate the values.
     * @param length     array length.
     * @return array of random long values.
     */
    private static long[] randomLongArray(final UniformRandomizer randomizer, final int length) {
        final var array = new long[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextLong(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }
}
