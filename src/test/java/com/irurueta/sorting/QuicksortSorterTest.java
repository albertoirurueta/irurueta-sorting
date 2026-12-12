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
 * Unit tests for {@link QuicksortSorter}.
 */
class QuicksortSorterTest {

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
     * Number of randomized iterations performed by correctness tests.
     */
    private static final int TIMES = 50;

    /**
     * Start index (inclusive) of the sorted range used by exception tests.
     */
    private static final int FROM_INDEX = 2;

    /**
     * End index (exclusive) of the sorted range used by exception tests.
     */
    private static final int TO_INDEX = 7;

    /**
     * Delta used when comparing floating point values that must be exactly equal.
     */
    private static final double EXACT_DELTA = 0.0;

    /**
     * Checks that sorting a range of a Date array with a comparator leaves that range in ascending order.
     *
     * @throws SortingException if sorting fails.
     */
    @Test
    void sort_whenComparatorArrayRange_sortsRangeAscending() throws SortingException {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomDateArray(randomizer, length);

            final var sorter = new QuicksortSorter<Date>();
            sorter.sort(array, fromIndex, toIndex, Date::compareTo);

            assertRangeAscending(array, fromIndex, toIndex);
        }
    }

    /**
     * Checks that sorting a Date array with a comparator whose from index is greater than its to index fails.
     */
    @Test
    void sort_whenComparatorFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomDateArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Date>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, TO_INDEX, FROM_INDEX, Date::compareTo));
    }

    /**
     * Checks that sorting a Date array with a comparator with a negative from index fails.
     */
    @Test
    void sort_whenComparatorFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomDateArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, TO_INDEX, Date::compareTo));
    }

    /**
     * Checks that sorting a Date array with a comparator with a to index greater than its length fails.
     */
    @Test
    void sort_whenComparatorToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomDateArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sort(array, FROM_INDEX, array.length + 1, Date::compareTo));
    }

    /**
     * Checks that sorting a range of a double array leaves that range in ascending order.
     *
     * @throws SortingException if sorting fails.
     */
    @Test
    void sort_whenDoubleArrayRange_sortsRangeAscending() throws SortingException {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomDoubleArray(randomizer, length);

            final var sorter = new QuicksortSorter<Double>();
            sorter.sort(array, fromIndex, toIndex);

            assertRangeAscending(array, fromIndex, toIndex);
        }
    }

    /**
     * Checks that sorting a double array whose from index is greater than its to index fails.
     */
    @Test
    void sort_whenDoubleFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomDoubleArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Double>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, TO_INDEX, FROM_INDEX));
    }

    /**
     * Checks that sorting a double array with a negative from index fails.
     */
    @Test
    void sort_whenDoubleFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomDoubleArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, TO_INDEX));
    }

    /**
     * Checks that sorting a double array with a to index greater than its length fails.
     */
    @Test
    void sort_whenDoubleToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomDoubleArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sort(array, FROM_INDEX, array.length + 1));
    }

    /**
     * Checks that sorting a range of a float array leaves that range in ascending order.
     *
     * @throws SortingException if sorting fails.
     */
    @Test
    void sort_whenFloatArrayRange_sortsRangeAscending() throws SortingException {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomFloatArray(randomizer, length);

            final var sorter = new QuicksortSorter<Float>();
            sorter.sort(array, fromIndex, toIndex);

            assertRangeAscending(array, fromIndex, toIndex);
        }
    }

    /**
     * Checks that sorting a float array whose from index is greater than its to index fails.
     */
    @Test
    void sort_whenFloatFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomFloatArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Float>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, TO_INDEX, FROM_INDEX));
    }

    /**
     * Checks that sorting a float array with a negative from index fails.
     */
    @Test
    void sort_whenFloatFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomFloatArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, TO_INDEX));
    }

    /**
     * Checks that sorting a float array with a to index greater than its length fails.
     */
    @Test
    void sort_whenFloatToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomFloatArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sort(array, FROM_INDEX, array.length + 1));
    }

    /**
     * Checks that sorting a range of a int array leaves that range in ascending order.
     *
     * @throws SortingException if sorting fails.
     */
    @Test
    void sort_whenIntArrayRange_sortsRangeAscending() throws SortingException {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomIntArray(randomizer, length);

            final var sorter = new QuicksortSorter<Integer>();
            sorter.sort(array, fromIndex, toIndex);

            assertRangeAscending(array, fromIndex, toIndex);
        }
    }

    /**
     * Checks that sorting a int array whose from index is greater than its to index fails.
     */
    @Test
    void sort_whenIntFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomIntArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Integer>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, TO_INDEX, FROM_INDEX));
    }

    /**
     * Checks that sorting a int array with a negative from index fails.
     */
    @Test
    void sort_whenIntFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomIntArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, TO_INDEX));
    }

    /**
     * Checks that sorting a int array with a to index greater than its length fails.
     */
    @Test
    void sort_whenIntToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomIntArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sort(array, FROM_INDEX, array.length + 1));
    }

    /**
     * Checks that sorting a range of a long array leaves that range in ascending order.
     *
     * @throws SortingException if sorting fails.
     */
    @Test
    void sort_whenLongArrayRange_sortsRangeAscending() throws SortingException {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomLongArray(randomizer, length);

            final var sorter = new QuicksortSorter<Long>();
            sorter.sort(array, fromIndex, toIndex);

            assertRangeAscending(array, fromIndex, toIndex);
        }
    }

    /**
     * Checks that sorting a long array whose from index is greater than its to index fails.
     */
    @Test
    void sort_whenLongFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomLongArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Long>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, TO_INDEX, FROM_INDEX));
    }

    /**
     * Checks that sorting a long array with a negative from index fails.
     */
    @Test
    void sort_whenLongFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomLongArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, TO_INDEX));
    }

    /**
     * Checks that sorting a long array with a to index greater than its length fails.
     */
    @Test
    void sort_whenLongToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomLongArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sort(array, FROM_INDEX, array.length + 1));
    }

    /**
     * Checks that sorting a range of a Date array with a comparator with indices sorts the range ascending and
     * returns the original positions of the sorted elements.
     *
     * @throws SortingException if sorting fails.
     */
    @Test
    void sortWithIndices_whenComparatorArrayRange_sortsRangeAndReturnsOriginalPositions() throws SortingException {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomDateArray(randomizer, length);
            final var original = Arrays.copyOf(array, length);

            final var sorter = new QuicksortSorter<Date>();
            final var indices = sorter.sortWithIndices(array, fromIndex, toIndex, Comparator.naturalOrder());

            assertRangeAscending(array, fromIndex, toIndex);
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertEquals(original[indices[i]], array[i]);
            }
        }
    }

    /**
     * Checks that sorting a Date array with a comparator with indices and a from index greater than its to index fails.
     */
    @Test
    void sortWithIndices_whenComparatorFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomDateArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Date>();

        assertThrows(IllegalArgumentException.class,
                () -> sorter.sortWithIndices(array, TO_INDEX, FROM_INDEX, Comparator.naturalOrder()));
    }

    /**
     * Checks that sorting a Date array with a comparator with indices and a negative from index fails.
     */
    @Test
    void sortWithIndices_whenComparatorFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomDateArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, -1, TO_INDEX, Comparator.naturalOrder()));
    }

    /**
     * Checks that sorting a Date array with a comparator with indices and a to index greater than its length fails.
     */
    @Test
    void sortWithIndices_whenComparatorToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomDateArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, FROM_INDEX, array.length + 1, Comparator.naturalOrder()));
    }

    /**
     * Checks that sorting a range of a double array with indices sorts the range ascending and returns the
     * original positions of the sorted elements.
     *
     * @throws SortingException if sorting fails.
     */
    @Test
    void sortWithIndices_whenDoubleArrayRange_sortsRangeAndReturnsOriginalPositions() throws SortingException {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomDoubleArray(randomizer, length);
            final var original = Arrays.copyOf(array, length);

            final var sorter = new QuicksortSorter<Double>();
            final var indices = sorter.sortWithIndices(array, fromIndex, toIndex);

            assertRangeAscending(array, fromIndex, toIndex);
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertEquals(original[indices[i]], array[i], EXACT_DELTA);
            }
        }
    }

    /**
     * Checks that sorting a double array with indices and a from index greater than its to index fails.
     */
    @Test
    void sortWithIndices_whenDoubleFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomDoubleArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Double>();

        assertThrows(IllegalArgumentException.class,
                () -> sorter.sortWithIndices(array, TO_INDEX, FROM_INDEX));
    }

    /**
     * Checks that sorting a double array with indices and a negative from index fails.
     */
    @Test
    void sortWithIndices_whenDoubleFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomDoubleArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, -1, TO_INDEX));
    }

    /**
     * Checks that sorting a double array with indices and a to index greater than its length fails.
     */
    @Test
    void sortWithIndices_whenDoubleToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomDoubleArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, FROM_INDEX, array.length + 1));
    }

    /**
     * Checks that sorting a range of a float array with indices sorts the range ascending and returns the
     * original positions of the sorted elements.
     *
     * @throws SortingException if sorting fails.
     */
    @Test
    void sortWithIndices_whenFloatArrayRange_sortsRangeAndReturnsOriginalPositions() throws SortingException {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomFloatArray(randomizer, length);
            final var original = Arrays.copyOf(array, length);

            final var sorter = new QuicksortSorter<Float>();
            final var indices = sorter.sortWithIndices(array, fromIndex, toIndex);

            assertRangeAscending(array, fromIndex, toIndex);
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertEquals(original[indices[i]], array[i], EXACT_DELTA);
            }
        }
    }

    /**
     * Checks that sorting a float array with indices and a from index greater than its to index fails.
     */
    @Test
    void sortWithIndices_whenFloatFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomFloatArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Float>();

        assertThrows(IllegalArgumentException.class,
                () -> sorter.sortWithIndices(array, TO_INDEX, FROM_INDEX));
    }

    /**
     * Checks that sorting a float array with indices and a negative from index fails.
     */
    @Test
    void sortWithIndices_whenFloatFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomFloatArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, -1, TO_INDEX));
    }

    /**
     * Checks that sorting a float array with indices and a to index greater than its length fails.
     */
    @Test
    void sortWithIndices_whenFloatToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomFloatArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, FROM_INDEX, array.length + 1));
    }

    /**
     * Checks that sorting a range of a int array with indices sorts the range ascending and returns the
     * original positions of the sorted elements.
     *
     * @throws SortingException if sorting fails.
     */
    @Test
    void sortWithIndices_whenIntArrayRange_sortsRangeAndReturnsOriginalPositions() throws SortingException {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomIntArray(randomizer, length);
            final var original = Arrays.copyOf(array, length);

            final var sorter = new QuicksortSorter<Integer>();
            final var indices = sorter.sortWithIndices(array, fromIndex, toIndex);

            assertRangeAscending(array, fromIndex, toIndex);
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertEquals(original[indices[i]], array[i]);
            }
        }
    }

    /**
     * Checks that sorting a int array with indices and a from index greater than its to index fails.
     */
    @Test
    void sortWithIndices_whenIntFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomIntArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Integer>();

        assertThrows(IllegalArgumentException.class,
                () -> sorter.sortWithIndices(array, TO_INDEX, FROM_INDEX));
    }

    /**
     * Checks that sorting a int array with indices and a negative from index fails.
     */
    @Test
    void sortWithIndices_whenIntFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomIntArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, -1, TO_INDEX));
    }

    /**
     * Checks that sorting a int array with indices and a to index greater than its length fails.
     */
    @Test
    void sortWithIndices_whenIntToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomIntArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, FROM_INDEX, array.length + 1));
    }

    /**
     * Checks that sorting a range of a long array with indices sorts the range ascending and returns the
     * original positions of the sorted elements.
     *
     * @throws SortingException if sorting fails.
     */
    @Test
    void sortWithIndices_whenLongArrayRange_sortsRangeAndReturnsOriginalPositions() throws SortingException {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var array = randomLongArray(randomizer, length);
            final var original = Arrays.copyOf(array, length);

            final var sorter = new QuicksortSorter<Long>();
            final var indices = sorter.sortWithIndices(array, fromIndex, toIndex);

            assertRangeAscending(array, fromIndex, toIndex);
            for (var i = fromIndex + 1; i < toIndex; i++) {
                assertEquals(original[indices[i]], array[i]);
            }
        }
    }

    /**
     * Checks that sorting a long array with indices and a from index greater than its to index fails.
     */
    @Test
    void sortWithIndices_whenLongFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var array = randomLongArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Long>();

        assertThrows(IllegalArgumentException.class,
                () -> sorter.sortWithIndices(array, TO_INDEX, FROM_INDEX));
    }

    /**
     * Checks that sorting a long array with indices and a negative from index fails.
     */
    @Test
    void sortWithIndices_whenLongFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var array = randomLongArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, -1, TO_INDEX));
    }

    /**
     * Checks that sorting a long array with indices and a to index greater than its length fails.
     */
    @Test
    void sortWithIndices_whenLongToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var array = randomLongArray(new UniformRandomizer(), MAX_LENGTH);
        final var sorter = new QuicksortSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, FROM_INDEX, array.length + 1));
    }

    /**
     * Checks that the sorting method of a quicksort sorter is the quicksort sorting method.
     */
    @Test
    void getMethod_whenCalled_returnsQuicksortSortingMethod() {
        final var sorter = new QuicksortSorter<>();

        assertEquals(SortingMethod.QUICKSORT_SORTING_METHOD, sorter.getMethod());
    }

    /**
     * Creates an array of random dates.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array to create.
     * @return array of random dates.
     */
    private static Date[] randomDateArray(final UniformRandomizer randomizer, final int length) {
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
     * @param length     length of the array to create.
     * @return array of random doubles.
     */
    private static double[] randomDoubleArray(final UniformRandomizer randomizer, final int length) {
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
     * @param length     length of the array to create.
     * @return array of random floats.
     */
    private static float[] randomFloatArray(final UniformRandomizer randomizer, final int length) {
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
     * @param length     length of the array to create.
     * @return array of random ints.
     */
    private static int[] randomIntArray(final UniformRandomizer randomizer, final int length) {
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
     * @param length     length of the array to create.
     * @return array of random longs.
     */
    private static long[] randomLongArray(final UniformRandomizer randomizer, final int length) {
        final var array = new long[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextLong(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }

    /**
     * Asserts that the given range of a Date array is sorted in ascending order.
     *
     * @param array     array to check.
     * @param fromIndex start index of the range (inclusive).
     * @param toIndex   end index of the range (exclusive).
     */
    private static void assertRangeAscending(final Date[] array, final int fromIndex, final int toIndex) {
        var prevValue = array[fromIndex];
        for (var i = fromIndex + 1; i < toIndex; i++) {
            assertTrue(prevValue.compareTo(array[i]) <= 0);
            prevValue = array[i];
        }
    }

    /**
     * Asserts that the given range of a double array is sorted in ascending order.
     *
     * @param array     array to check.
     * @param fromIndex start index of the range (inclusive).
     * @param toIndex   end index of the range (exclusive).
     */
    private static void assertRangeAscending(final double[] array, final int fromIndex, final int toIndex) {
        var prevValue = array[fromIndex];
        for (var i = fromIndex + 1; i < toIndex; i++) {
            assertTrue(prevValue <= array[i]);
            prevValue = array[i];
        }
    }

    /**
     * Asserts that the given range of a float array is sorted in ascending order.
     *
     * @param array     array to check.
     * @param fromIndex start index of the range (inclusive).
     * @param toIndex   end index of the range (exclusive).
     */
    private static void assertRangeAscending(final float[] array, final int fromIndex, final int toIndex) {
        var prevValue = array[fromIndex];
        for (var i = fromIndex + 1; i < toIndex; i++) {
            assertTrue(prevValue <= array[i]);
            prevValue = array[i];
        }
    }

    /**
     * Asserts that the given range of a int array is sorted in ascending order.
     *
     * @param array     array to check.
     * @param fromIndex start index of the range (inclusive).
     * @param toIndex   end index of the range (exclusive).
     */
    private static void assertRangeAscending(final int[] array, final int fromIndex, final int toIndex) {
        var prevValue = array[fromIndex];
        for (var i = fromIndex + 1; i < toIndex; i++) {
            assertTrue(prevValue <= array[i]);
            prevValue = array[i];
        }
    }

    /**
     * Asserts that the given range of a long array is sorted in ascending order.
     *
     * @param array     array to check.
     * @param fromIndex start index of the range (inclusive).
     * @param toIndex   end index of the range (exclusive).
     */
    private static void assertRangeAscending(final long[] array, final int fromIndex, final int toIndex) {
        var prevValue = array[fromIndex];
        for (var i = fromIndex + 1; i < toIndex; i++) {
            assertTrue(prevValue <= array[i]);
            prevValue = array[i];
        }
    }
}
