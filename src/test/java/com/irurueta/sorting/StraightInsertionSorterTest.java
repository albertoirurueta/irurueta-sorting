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
 * Unit tests for {@link StraightInsertionSorter}.
 */
class StraightInsertionSorterTest {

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
     * Number of randomized iterations executed by correctness tests.
     */
    private static final int TIMES = 50;

    /**
     * Checks that sorting a Date array range with a comparator leaves the range in ascending order.
     */
    @Test
    void sort_whenComparatorRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomDateArray(randomizer, length);

            final var sorter = new StraightInsertionSorter<Date>();
            sorter.sort(array, fromIndex, toIndex, Date::compareTo);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue.compareTo(array[i]) <= 0);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that sorting a Date array with a from index greater than the to index throws an exception.
     */
    @Test
    void sort_whenComparableFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomDateArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Date>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, 1, 0));
    }

    /**
     * Checks that sorting a Date array with a negative from index throws an exception.
     */
    @Test
    void sort_whenComparableFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomDateArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, 1));
    }

    /**
     * Checks that sorting a Date array with a to index greater than its length throws an exception.
     */
    @Test
    void sort_whenComparableToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomDateArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, 0, array.length + 1));
    }

    /**
     * Checks that sorting a Date array range with indices sorts the range ascending and returns the original positions.
     */
    @Test
    void sortWithIndices_whenComparatorRange_sortsRangeAndReturnsOriginalPositions() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomDateArray(randomizer, length);
            final var original = Arrays.copyOf(array, length);

            final var sorter = new StraightInsertionSorter<Date>();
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
     * Checks that sorting a Date array with indices and a from index greater than the to index throws an exception.
     */
    @Test
    void sortWithIndices_whenComparableFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomDateArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Date>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sortWithIndices(array, 1, 0));
    }

    /**
     * Checks that sorting a Date array with indices and a negative from index throws an exception.
     */
    @Test
    void sortWithIndices_whenComparableFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomDateArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, 1));
    }

    /**
     * Checks that sorting a Date array with indices and a to index greater than its length throws an exception.
     */
    @Test
    void sortWithIndices_whenComparableToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomDateArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, 0, array.length + 1));
    }

    /**
     * Checks that sorting a double array range with the default order leaves the range in ascending order.
     */
    @Test
    void sort_whenDoubleRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomDoubleArray(randomizer, length);

            final var sorter = new StraightInsertionSorter<Double>();
            sorter.sort(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that sorting a double array with a from index greater than the to index throws an exception.
     */
    @Test
    void sort_whenDoubleFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomDoubleArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Double>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, 1, 0));
    }

    /**
     * Checks that sorting a double array with a negative from index throws an exception.
     */
    @Test
    void sort_whenDoubleFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomDoubleArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, 1));
    }

    /**
     * Checks that sorting a double array with a to index greater than its length throws an exception.
     */
    @Test
    void sort_whenDoubleToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomDoubleArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, 0, array.length + 1));
    }

    /**
     * Checks that sorting a double array range with indices sorts the range ascending and returns the original positions.
     */
    @Test
    void sortWithIndices_whenDoubleRange_sortsRangeAndReturnsOriginalPositions() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomDoubleArray(randomizer, length);
            final var original = Arrays.copyOf(array, length);

            final var sorter = new StraightInsertionSorter<Double>();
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
     * Checks that sorting a double array with indices and a from index greater than the to index throws an exception.
     */
    @Test
    void sortWithIndices_whenDoubleFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomDoubleArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Double>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sortWithIndices(array, 1, 0));
    }

    /**
     * Checks that sorting a double array with indices and a negative from index throws an exception.
     */
    @Test
    void sortWithIndices_whenDoubleFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomDoubleArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, 1));
    }

    /**
     * Checks that sorting a double array with indices and a to index greater than its length throws an exception.
     */
    @Test
    void sortWithIndices_whenDoubleToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomDoubleArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, 0, array.length + 1));
    }

    /**
     * Checks that sorting a float array range with the default order leaves the range in ascending order.
     */
    @Test
    void sort_whenFloatRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomFloatArray(randomizer, length);

            final var sorter = new StraightInsertionSorter<Float>();
            sorter.sort(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that sorting a float array with a from index greater than the to index throws an exception.
     */
    @Test
    void sort_whenFloatFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomFloatArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Float>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, 1, 0));
    }

    /**
     * Checks that sorting a float array with a negative from index throws an exception.
     */
    @Test
    void sort_whenFloatFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomFloatArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, 1));
    }

    /**
     * Checks that sorting a float array with a to index greater than its length throws an exception.
     */
    @Test
    void sort_whenFloatToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomFloatArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, 0, array.length + 1));
    }

    /**
     * Checks that sorting a float array range with indices sorts the range ascending and returns the original positions.
     */
    @Test
    void sortWithIndices_whenFloatRange_sortsRangeAndReturnsOriginalPositions() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomFloatArray(randomizer, length);
            final var original = Arrays.copyOf(array, length);

            final var sorter = new StraightInsertionSorter<Float>();
            final var indices = sorter.sortWithIndices(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                assertEquals(original[indices[i]], array[i], 0.0f);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that sorting a float array with indices and a from index greater than the to index throws an exception.
     */
    @Test
    void sortWithIndices_whenFloatFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomFloatArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Float>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sortWithIndices(array, 1, 0));
    }

    /**
     * Checks that sorting a float array with indices and a negative from index throws an exception.
     */
    @Test
    void sortWithIndices_whenFloatFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomFloatArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, 1));
    }

    /**
     * Checks that sorting a float array with indices and a to index greater than its length throws an exception.
     */
    @Test
    void sortWithIndices_whenFloatToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomFloatArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, 0, array.length + 1));
    }

    /**
     * Checks that sorting a int array range with the default order leaves the range in ascending order.
     */
    @Test
    void sort_whenIntRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomIntegerArray(randomizer, length);

            final var sorter = new StraightInsertionSorter<Integer>();
            sorter.sort(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that sorting a int array with a from index greater than the to index throws an exception.
     */
    @Test
    void sort_whenIntFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomIntegerArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Integer>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, 1, 0));
    }

    /**
     * Checks that sorting a int array with a negative from index throws an exception.
     */
    @Test
    void sort_whenIntFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomIntegerArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, 1));
    }

    /**
     * Checks that sorting a int array with a to index greater than its length throws an exception.
     */
    @Test
    void sort_whenIntToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomIntegerArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, 0, array.length + 1));
    }

    /**
     * Checks that sorting a int array range with indices sorts the range ascending and returns the original positions.
     */
    @Test
    void sortWithIndices_whenIntRange_sortsRangeAndReturnsOriginalPositions() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomIntegerArray(randomizer, length);
            final var original = Arrays.copyOf(array, length);

            final var sorter = new StraightInsertionSorter<Integer>();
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
     * Checks that sorting a int array with indices and a from index greater than the to index throws an exception.
     */
    @Test
    void sortWithIndices_whenIntFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomIntegerArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Integer>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sortWithIndices(array, 1, 0));
    }

    /**
     * Checks that sorting a int array with indices and a negative from index throws an exception.
     */
    @Test
    void sortWithIndices_whenIntFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomIntegerArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, 1));
    }

    /**
     * Checks that sorting a int array with indices and a to index greater than its length throws an exception.
     */
    @Test
    void sortWithIndices_whenIntToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomIntegerArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, 0, array.length + 1));
    }

    /**
     * Checks that sorting a long array range with the default order leaves the range in ascending order.
     */
    @Test
    void sort_whenLongRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomLongArray(randomizer, length);

            final var sorter = new StraightInsertionSorter<Long>();
            sorter.sort(array, fromIndex, toIndex);

            var prevValue = array[fromIndex];
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertTrue(prevValue <= array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that sorting a long array with a from index greater than the to index throws an exception.
     */
    @Test
    void sort_whenLongFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomLongArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Long>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, 1, 0));
    }

    /**
     * Checks that sorting a long array with a negative from index throws an exception.
     */
    @Test
    void sort_whenLongFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomLongArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, 1));
    }

    /**
     * Checks that sorting a long array with a to index greater than its length throws an exception.
     */
    @Test
    void sort_whenLongToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomLongArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, 0, array.length + 1));
    }

    /**
     * Checks that sorting a long array range with indices sorts the range ascending and returns the original positions.
     */
    @Test
    void sortWithIndices_whenLongRange_sortsRangeAndReturnsOriginalPositions() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomLongArray(randomizer, length);
            final var original = Arrays.copyOf(array, length);

            final var sorter = new StraightInsertionSorter<Long>();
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
     * Checks that sorting a long array with indices and a from index greater than the to index throws an exception.
     */
    @Test
    void sortWithIndices_whenLongFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomLongArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Long>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sortWithIndices(array, 1, 0));
    }

    /**
     * Checks that sorting a long array with indices and a negative from index throws an exception.
     */
    @Test
    void sortWithIndices_whenLongFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomLongArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, 1));
    }

    /**
     * Checks that sorting a long array with indices and a to index greater than its length throws an exception.
     */
    @Test
    void sortWithIndices_whenLongToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomLongArray(new UniformRandomizer(), MIN_LENGTH);
        final var sorter = new StraightInsertionSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, 0, array.length + 1));
    }

    /**
     * Checks that the sorter reports the straight insertion sorting method.
     */
    @Test
    void getMethod_whenCalled_returnsStraightInsertionSortingMethod() {
        final var sorter = new StraightInsertionSorter<>();

        assertEquals(SortingMethod.STRAIGHT_INSERTION_SORTING_METHOD, sorter.getMethod());
    }

    /**
     * Creates an array of random Date values.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return array of random values.
     */
    private static Date[] randomDateArray(final UniformRandomizer randomizer, final int length) {
        final var array = new Date[length];
        for (var i = 0; i < length; i++) {
            array[i] = new Date(randomizer.nextLong(MIN_VALUE, MAX_VALUE));
        }
        return array;
    }

    /**
     * Creates an array of random double values.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return array of random values.
     */
    private static double[] randomDoubleArray(final UniformRandomizer randomizer, final int length) {
        final var array = new double[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextDouble(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }

    /**
     * Creates an array of random float values.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return array of random values.
     */
    private static float[] randomFloatArray(final UniformRandomizer randomizer, final int length) {
        final var array = new float[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextFloat((float) MIN_VALUE, (float) MAX_VALUE);
        }
        return array;
    }

    /**
     * Creates an array of random int values.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return array of random values.
     */
    private static int[] randomIntegerArray(final UniformRandomizer randomizer, final int length) {
        final var array = new int[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextInt(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }

    /**
     * Creates an array of random long values.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return array of random values.
     */
    private static long[] randomLongArray(final UniformRandomizer randomizer, final int length) {
        final var array = new long[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextLong(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }
}
