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
import java.util.Date;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link SystemSorter}.
 */
class SystemSorterTest {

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
     * Number of randomized iterations of correctness tests.
     */
    private static final int TIMES = 50;

    /**
     * Checks that {@code sort} with a comparator and dates sorts the range ascending.
     */
    @Test
    void sort_whenComparatorRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();

            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);

            final var array = createDates(randomizer, length);

            final var sorter = new SystemSorter<Date>();
            sorter.sort(array, fromIndex, toIndex, Date::compareTo);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue.compareTo(array[i]) <= 0);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that {@code sortWithIndices} with a comparator and dates sorts the range ascending and
     * returns matching indices.
     *
     * @throws SortingException if sorting fails.
     */
    @Test
    void sortWithIndices_whenComparatorRange_sortsRangeAscendingAndReturnsIndices() throws SortingException {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();

            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);

            final var array = createDates(randomizer, length);
            final var original = Arrays.copyOf(array, length);

            final var sorter = new SystemSorter<Date>();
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
     * Checks that {@code sort} with comparable dates
     * throws {@link IllegalArgumentException} when the from index is greater than the to index.
     */
    @Test
    void sort_whenComparableFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = createDates(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Date>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@code sort} with comparable dates
     * throws {@link ArrayIndexOutOfBoundsException} when the from index is negative.
     */
    @Test
    void sort_whenComparableNegativeFromIndex_throwsArrayIndexOutOfBoundsException() {
        final var array = createDates(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, toIndex));
    }

    /**
     * Checks that {@code sort} with comparable dates
     * throws {@link ArrayIndexOutOfBoundsException} when the to index exceeds the array length.
     */
    @Test
    void sort_whenComparableToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = createDates(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, fromIndex, array.length + 1));
    }

    /**
     * Checks that {@code sortWithIndices} with comparable dates
     * throws {@link IllegalArgumentException} when the from index is greater than the to index.
     */
    @Test
    void sortWithIndices_whenComparableFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = createDates(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Date>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sortWithIndices(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@code sortWithIndices} with comparable dates
     * throws {@link ArrayIndexOutOfBoundsException} when the from index is negative.
     */
    @Test
    void sortWithIndices_whenComparableNegativeFromIndex_throwsArrayIndexOutOfBoundsException() {
        final var array = createDates(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, toIndex));
    }

    /**
     * Checks that {@code sortWithIndices} with comparable dates
     * throws {@link ArrayIndexOutOfBoundsException} when the to index exceeds the array length.
     */
    @Test
    void sortWithIndices_whenComparableToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = createDates(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, fromIndex, array.length + 1));
    }

    /**
     * Checks that {@code sort} with doubles sorts the range ascending.
     */
    @Test
    void sort_whenDoubleArrayRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();

            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);

            final var array = createDoubles(randomizer, length);

            final var sorter = new SystemSorter<Double>();
            sorter.sort(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that {@code sortWithIndices} with doubles sorts the range ascending and
     * returns matching indices.
     *
     * @throws SortingException if sorting fails.
     */
    @Test
    void sortWithIndices_whenDoubleArrayRange_sortsRangeAscendingAndReturnsIndices() throws SortingException {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();

            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);

            final var array = createDoubles(randomizer, length);
            final var original = Arrays.copyOf(array, length);

            final var sorter = new SystemSorter<Double>();
            final var indices = sorter.sortWithIndices(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                assertEquals(original[indices[i]], array[i], 0.0);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that {@code sort} with doubles
     * throws {@link IllegalArgumentException} when the from index is greater than the to index.
     */
    @Test
    void sort_whenDoubleFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = createDoubles(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Double>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@code sort} with doubles
     * throws {@link ArrayIndexOutOfBoundsException} when the from index is negative.
     */
    @Test
    void sort_whenDoubleNegativeFromIndex_throwsArrayIndexOutOfBoundsException() {
        final var array = createDoubles(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, toIndex));
    }

    /**
     * Checks that {@code sort} with doubles
     * throws {@link ArrayIndexOutOfBoundsException} when the to index exceeds the array length.
     */
    @Test
    void sort_whenDoubleToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = createDoubles(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, fromIndex, array.length + 1));
    }

    /**
     * Checks that {@code sortWithIndices} with doubles
     * throws {@link IllegalArgumentException} when the from index is greater than the to index.
     */
    @Test
    void sortWithIndices_whenDoubleFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = createDoubles(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Double>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sortWithIndices(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@code sortWithIndices} with doubles
     * throws {@link ArrayIndexOutOfBoundsException} when the from index is negative.
     */
    @Test
    void sortWithIndices_whenDoubleNegativeFromIndex_throwsArrayIndexOutOfBoundsException() {
        final var array = createDoubles(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, toIndex));
    }

    /**
     * Checks that {@code sortWithIndices} with doubles
     * throws {@link ArrayIndexOutOfBoundsException} when the to index exceeds the array length.
     */
    @Test
    void sortWithIndices_whenDoubleToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = createDoubles(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, fromIndex, array.length + 1));
    }

    /**
     * Checks that {@code sort} with floats sorts the range ascending.
     */
    @Test
    void sort_whenFloatArrayRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();

            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);

            final var array = createFloats(randomizer, length);

            final var sorter = new SystemSorter<Float>();
            sorter.sort(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that {@code sortWithIndices} with floats sorts the range ascending and
     * returns matching indices.
     *
     * @throws SortingException if sorting fails.
     */
    @Test
    void sortWithIndices_whenFloatArrayRange_sortsRangeAscendingAndReturnsIndices() throws SortingException {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();

            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);

            final var array = createFloats(randomizer, length);
            final var original = Arrays.copyOf(array, length);

            final var sorter = new SystemSorter<Float>();
            final var indices = sorter.sortWithIndices(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                assertEquals(original[indices[i]], array[i], 0.0);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that {@code sort} with floats
     * throws {@link IllegalArgumentException} when the from index is greater than the to index.
     */
    @Test
    void sort_whenFloatFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = createFloats(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Float>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@code sort} with floats
     * throws {@link ArrayIndexOutOfBoundsException} when the from index is negative.
     */
    @Test
    void sort_whenFloatNegativeFromIndex_throwsArrayIndexOutOfBoundsException() {
        final var array = createFloats(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, toIndex));
    }

    /**
     * Checks that {@code sort} with floats
     * throws {@link ArrayIndexOutOfBoundsException} when the to index exceeds the array length.
     */
    @Test
    void sort_whenFloatToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = createFloats(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, fromIndex, array.length + 1));
    }

    /**
     * Checks that {@code sortWithIndices} with floats
     * throws {@link IllegalArgumentException} when the from index is greater than the to index.
     */
    @Test
    void sortWithIndices_whenFloatFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = createFloats(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Float>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sortWithIndices(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@code sortWithIndices} with floats
     * throws {@link ArrayIndexOutOfBoundsException} when the from index is negative.
     */
    @Test
    void sortWithIndices_whenFloatNegativeFromIndex_throwsArrayIndexOutOfBoundsException() {
        final var array = createFloats(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, toIndex));
    }

    /**
     * Checks that {@code sortWithIndices} with floats
     * throws {@link ArrayIndexOutOfBoundsException} when the to index exceeds the array length.
     */
    @Test
    void sortWithIndices_whenFloatToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = createFloats(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, fromIndex, array.length + 1));
    }

    /**
     * Checks that {@code sort} with ints sorts the range ascending.
     */
    @Test
    void sort_whenIntArrayRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();

            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);

            final var array = createInts(randomizer, length);

            final var sorter = new SystemSorter<Integer>();
            sorter.sort(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that {@code sortWithIndices} with ints sorts the range ascending and
     * returns matching indices.
     *
     * @throws SortingException if sorting fails.
     */
    @Test
    void sortWithIndices_whenIntArrayRange_sortsRangeAscendingAndReturnsIndices() throws SortingException {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();

            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);

            final var array = createInts(randomizer, length);
            final var original = Arrays.copyOf(array, length);

            final var sorter = new SystemSorter<Integer>();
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
     * Checks that {@code sort} with ints
     * throws {@link IllegalArgumentException} when the from index is greater than the to index.
     */
    @Test
    void sort_whenIntFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = createInts(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Integer>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@code sort} with ints throws {@link ArrayIndexOutOfBoundsException} when the from index is negative.
     */
    @Test
    void sort_whenIntNegativeFromIndex_throwsArrayIndexOutOfBoundsException() {
        final var array = createInts(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, toIndex));
    }

    /**
     * Checks that {@code sort} with ints
     * throws {@link ArrayIndexOutOfBoundsException} when the to index exceeds the array length.
     */
    @Test
    void sort_whenIntToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = createInts(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, fromIndex, array.length + 1));
    }

    /**
     * Checks that {@code sortWithIndices} with ints
     * throws {@link IllegalArgumentException} when the from index is greater than the to index.
     */
    @Test
    void sortWithIndices_whenIntFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = createInts(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Integer>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sortWithIndices(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@code sortWithIndices} with ints
     * throws {@link ArrayIndexOutOfBoundsException} when the from index is negative.
     */
    @Test
    void sortWithIndices_whenIntNegativeFromIndex_throwsArrayIndexOutOfBoundsException() {
        final var array = createInts(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, toIndex));
    }

    /**
     * Checks that {@code sortWithIndices} with ints
     * throws {@link ArrayIndexOutOfBoundsException} when the to index exceeds the array length.
     */
    @Test
    void sortWithIndices_whenIntToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = createInts(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, fromIndex, array.length + 1));
    }

    /**
     * Checks that {@code sort} with longs sorts the range ascending.
     */
    @Test
    void sort_whenLongArrayRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();

            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);

            final var array = createLongs(randomizer, length);

            final var sorter = new SystemSorter<Long>();
            sorter.sort(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that {@code sortWithIndices} with longs sorts the range ascending and
     * returns matching indices.
     *
     * @throws SortingException if sorting fails.
     */
    @Test
    void sortWithIndices_whenLongArrayRange_sortsRangeAscendingAndReturnsIndices() throws SortingException {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();

            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);

            final var array = createLongs(randomizer, length);
            final var original = Arrays.copyOf(array, length);

            final var sorter = new SystemSorter<Long>();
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
     * Checks that {@code sort} with longs
     * throws {@link IllegalArgumentException} when the from index is greater than the to index.
     */
    @Test
    void sort_whenLongFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = createLongs(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Long>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@code sort} with longs
     * throws {@link ArrayIndexOutOfBoundsException} when the from index is negative.
     */
    @Test
    void sort_whenLongNegativeFromIndex_throwsArrayIndexOutOfBoundsException() {
        final var array = createLongs(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, toIndex));
    }

    /**
     * Checks that {@code sort} with longs
     * throws {@link ArrayIndexOutOfBoundsException} when the to index exceeds the array length.
     */
    @Test
    void sort_whenLongToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = createLongs(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, fromIndex, array.length + 1));
    }

    /**
     * Checks that {@code sortWithIndices} with longs
     * throws {@link IllegalArgumentException} when the from index is greater than the to index.
     */
    @Test
    void sortWithIndices_whenLongFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = createLongs(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Long>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sortWithIndices(array, toIndex, fromIndex));
    }

    /**
     * Checks that {@code sortWithIndices} with longs
     * throws {@link ArrayIndexOutOfBoundsException} when the from index is negative.
     */
    @Test
    void sortWithIndices_whenLongNegativeFromIndex_throwsArrayIndexOutOfBoundsException() {
        final var array = createLongs(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, toIndex));
    }

    /**
     * Checks that {@code sortWithIndices} with longs
     * throws {@link ArrayIndexOutOfBoundsException} when the to index exceeds the array length.
     */
    @Test
    void sortWithIndices_whenLongToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = createLongs(new UniformRandomizer(), MIN_LENGTH);
        final var fromIndex = 1;
        final var toIndex = array.length - 1;
        final var sorter = new SystemSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, fromIndex, array.length + 1));
    }

    /**
     * Checks that the sorting method of the sorter is {@link SortingMethod#SYSTEM_SORTING_METHOD}.
     */
    @Test
    void getMethod_whenCalled_returnsSystemSortingMethod() {
        final var sorter = new SystemSorter<>();

        assertEquals(SortingMethod.SYSTEM_SORTING_METHOD, sorter.getMethod());
    }

    /**
     * Creates an array of random dates.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return array containing random values.
     */
    private static Date[] createDates(final UniformRandomizer randomizer, final int length) {
        final var array = new Date[length];
        for (var i = 0; i < length; i++) {
            array[i] = new Date(randomizer.nextLong(MIN_VALUE, MAX_VALUE));
        }
        return array;
    }

    /**
     * Creates an array of random doubles.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return array containing random values.
     */
    private static double[] createDoubles(final UniformRandomizer randomizer, final int length) {
        final var array = new double[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextDouble(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }

    /**
     * Creates an array of random floats.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return array containing random values.
     */
    private static float[] createFloats(final UniformRandomizer randomizer, final int length) {
        final var array = new float[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextFloat((float) MIN_VALUE, (float) MAX_VALUE);
        }
        return array;
    }

    /**
     * Creates an array of random ints.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return array containing random values.
     */
    private static int[] createInts(final UniformRandomizer randomizer, final int length) {
        final var array = new int[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextInt(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }

    /**
     * Creates an array of random longs.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return array containing random values.
     */
    private static long[] createLongs(final UniformRandomizer randomizer, final int length) {
        final var array = new long[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextLong(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }
}
