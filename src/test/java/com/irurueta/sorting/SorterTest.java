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
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link Sorter}.
 */
class SorterTest {

    /**
     * Minimum length of randomly generated arrays.
     */
    private static final int MIN_LENGTH = 10;

    /**
     * Maximum length of randomly generated arrays.
     */
    private static final int MAX_LENGTH = 100;

    /**
     * Minimum value of randomly generated elements.
     */
    private static final int MIN_VALUE = 0;

    /**
     * Maximum value of randomly generated elements.
     */
    private static final int MAX_VALUE = 100;

    /**
     * Maximum number of elements added before and after a randomly generated range.
     */
    private static final int MARGIN = 5;

    /**
     * Number of iterations of randomized tests.
     */
    private static final int TIMES = 50;

    /**
     * Length of fixed arrays used by delegation and exception tests.
     */
    private static final int ARRAY_LENGTH = 20;

    /**
     * Index where fixed ranges start (inclusive).
     */
    private static final int FROM_INDEX = 5;

    /**
     * Index where fixed ranges end (exclusive).
     */
    private static final int TO_INDEX = 15;

    /**
     * Length of fixed ranges.
     */
    private static final int RANGE_LENGTH = TO_INDEX - FROM_INDEX;

    /**
     * Valid position of the element to be selected within fixed ranges.
     */
    private static final int K = 3;

    /**
     * Factor used to average double values and timestamps.
     */
    private static final double HALF = 0.5;

    /**
     * Factor used to average float values.
     */
    private static final float HALF_F = 0.5f;

    /**
     * Checks that creating a sorter without a method returns a sorter using the default sorting method.
     */
    @Test
    void create_whenNoMethod_returnsDefaultSorter() {
        final var sorter = Sorter.<Date>create();

        assertNotNull(sorter);
        assertEquals(Sorter.DEFAULT_SORTING_METHOD, sorter.getMethod());
    }

    /**
     * Checks that creating a sorter with a given method returns an instance of the matching sorter class.
     *
     * @param method sorting method used to create the sorter.
     */
    @ParameterizedTest
    @EnumSource(SortingMethod.class)
    void create_whenMethodProvided_returnsSorterWithThatMethod(final SortingMethod method) {
        final var sorter = Sorter.<Date>create(method);

        assertNotNull(sorter);
        assertEquals(method, sorter.getMethod());
        assertEquals(expectedSorterClass(method), sorter.getClass());
    }

    /**
     * Checks that sorting a whole double array delegates to the range sort covering the whole array.
     */
    @Test
    void sort_whenWholeDoubleArray_delegatesToRangeSort() throws SortingException {
        final Sorter<Date> sorter = mockSorter();
        final var array = new double[ARRAY_LENGTH];

        sorter.sort(array);

        verify(sorter).sort(array, 0, array.length);
    }

    /**
     * Checks that sorting a whole float array delegates to the range sort covering the whole array.
     */
    @Test
    void sort_whenWholeFloatArray_delegatesToRangeSort() throws SortingException {
        final Sorter<Date> sorter = mockSorter();
        final var array = new float[ARRAY_LENGTH];

        sorter.sort(array);

        verify(sorter).sort(array, 0, array.length);
    }

    /**
     * Checks that sorting a whole int array delegates to the range sort covering the whole array.
     */
    @Test
    void sort_whenWholeIntArray_delegatesToRangeSort() throws SortingException {
        final Sorter<Date> sorter = mockSorter();
        final var array = new int[ARRAY_LENGTH];

        sorter.sort(array);

        verify(sorter).sort(array, 0, array.length);
    }

    /**
     * Checks that sorting a whole long array delegates to the range sort covering the whole array.
     */
    @Test
    void sort_whenWholeLongArray_delegatesToRangeSort() throws SortingException {
        final Sorter<Date> sorter = mockSorter();
        final var array = new long[ARRAY_LENGTH];

        sorter.sort(array);

        verify(sorter).sort(array, 0, array.length);
    }

    /**
     * Checks that sorting a whole array of comparables delegates to the range sort covering the whole array.
     */
    @Test
    void sort_whenWholeComparableArray_delegatesToRangeSort() throws SortingException {
        final Sorter<Date> sorter = mockSorter();
        final var array = new Date[ARRAY_LENGTH];

        sorter.sort(array);

        verify(sorter).sort(array, 0, array.length);
    }

    /**
     * Checks that sorting a whole array with a comparator delegates to the range sort using the same comparator.
     */
    @Test
    void sort_whenWholeArrayWithComparator_delegatesToRangeSortWithComparator() throws SortingException {
        final Sorter<Date> sorter = mockSorter();
        final var array = new Date[ARRAY_LENGTH];
        final var comparator = Comparator.<Date>naturalOrder();

        sorter.sort(array, comparator);

        verify(sorter).sort(array, 0, array.length, comparator);
    }

    /**
     * Checks that sorting a range of comparables delegates to the range sort with a comparator.
     *
     * @throws SortingException never thrown because the abstract range sort is mocked.
     */
    @Test
    @SuppressWarnings("unchecked")
    void sort_whenComparableRange_delegatesToComparatorRangeSort() throws SortingException {
        final Sorter<Date> sorter = mockSorter();
        final var array = new Date[ARRAY_LENGTH];

        sorter.sort(array, FROM_INDEX, TO_INDEX);

        verify(sorter).sort(same(array), eq(FROM_INDEX), eq(TO_INDEX), any(Comparator.class));
    }

    /**
     * Checks that sorting a range of comparables delegates with a comparator that uses the natural order.
     *
     * @throws SortingException never thrown because the abstract range sort is mocked.
     */
    @Test
    @SuppressWarnings("unchecked")
    void sort_whenComparableRange_delegatesWithNaturalOrderComparator() throws SortingException {
        final Sorter<Date> sorter = mockSorter();
        final var array = new Date[ARRAY_LENGTH];
        final ArgumentCaptor<Comparator<Date>> captor = ArgumentCaptor.forClass(Comparator.class);

        sorter.sort(array, FROM_INDEX, TO_INDEX);

        verify(sorter).sort(same(array), eq(FROM_INDEX), eq(TO_INDEX), captor.capture());
        final var comparator = captor.getValue();
        assertTrue(comparator.compare(new Date(1), new Date(2)) < 0);
        assertEquals(0, comparator.compare(new Date(1), new Date(1)));
        assertTrue(comparator.compare(new Date(2), new Date(1)) > 0);
    }

    /**
     * Checks that sorting a whole double array with indices delegates to the range sort and returns its indices.
     */
    @Test
    void sortWithIndices_whenWholeDoubleArray_delegatesToRangeSortWithIndices() throws SortingException {
        final Sorter<Date> sorter = mockSorter();
        final var array = new double[ARRAY_LENGTH];
        final var indices = new int[ARRAY_LENGTH];
        doReturn(indices).when(sorter).sortWithIndices(array, 0, array.length);

        final var result = sorter.sortWithIndices(array);

        assertSame(indices, result);
        verify(sorter).sortWithIndices(array, 0, array.length);
    }

    /**
     * Checks that sorting a whole float array with indices delegates to the range sort and returns its indices.
     */
    @Test
    void sortWithIndices_whenWholeFloatArray_delegatesToRangeSortWithIndices() throws SortingException {
        final Sorter<Date> sorter = mockSorter();
        final var array = new float[ARRAY_LENGTH];
        final var indices = new int[ARRAY_LENGTH];
        doReturn(indices).when(sorter).sortWithIndices(array, 0, array.length);

        final var result = sorter.sortWithIndices(array);

        assertSame(indices, result);
        verify(sorter).sortWithIndices(array, 0, array.length);
    }

    /**
     * Checks that sorting a whole int array with indices delegates to the range sort and returns its indices.
     */
    @Test
    void sortWithIndices_whenWholeIntArray_delegatesToRangeSortWithIndices() throws SortingException {
        final Sorter<Date> sorter = mockSorter();
        final var array = new int[ARRAY_LENGTH];
        final var indices = new int[ARRAY_LENGTH];
        doReturn(indices).when(sorter).sortWithIndices(array, 0, array.length);

        final var result = sorter.sortWithIndices(array);

        assertSame(indices, result);
        verify(sorter).sortWithIndices(array, 0, array.length);
    }

    /**
     * Checks that sorting a whole long array with indices delegates to the range sort and returns its indices.
     */
    @Test
    void sortWithIndices_whenWholeLongArray_delegatesToRangeSortWithIndices() throws SortingException {
        final Sorter<Date> sorter = mockSorter();
        final var array = new long[ARRAY_LENGTH];
        final var indices = new int[ARRAY_LENGTH];
        doReturn(indices).when(sorter).sortWithIndices(array, 0, array.length);

        final var result = sorter.sortWithIndices(array);

        assertSame(indices, result);
        verify(sorter).sortWithIndices(array, 0, array.length);
    }

    /**
     * Checks that sorting a whole array of comparables with indices delegates to the range sort and returns its
     * indices.
     */
    @Test
    void sortWithIndices_whenWholeComparableArray_delegatesToRangeSortWithIndices() throws SortingException {
        final Sorter<Date> sorter = mockSorter();
        final var array = new Date[ARRAY_LENGTH];
        final var indices = new int[ARRAY_LENGTH];
        doReturn(indices).when(sorter).sortWithIndices(array, 0, array.length);

        final var result = sorter.sortWithIndices(array);

        assertSame(indices, result);
        verify(sorter).sortWithIndices(array, 0, array.length);
    }

    /**
     * Checks that sorting a whole array with indices and a comparator delegates to the range sort using the same
     * comparator.
     */
    @Test
    void sortWithIndices_whenWholeArrayWithComparator_delegatesToRangeSortWithIndicesAndComparator()
            throws SortingException {
        final Sorter<Date> sorter = mockSorter();
        final var array = new Date[ARRAY_LENGTH];
        final var comparator = Comparator.<Date>naturalOrder();
        final var indices = new int[ARRAY_LENGTH];
        doReturn(indices).when(sorter).sortWithIndices(array, 0, array.length, comparator);

        final var result = sorter.sortWithIndices(array, comparator);

        assertSame(indices, result);
        verify(sorter).sortWithIndices(array, 0, array.length, comparator);
    }

    /**
     * Checks that sorting a range of comparables with indices delegates to the range sort with a comparator and
     * returns its indices.
     *
     * @throws SortingException never thrown because the abstract range sort is mocked.
     */
    @Test
    @SuppressWarnings("unchecked")
    void sortWithIndices_whenComparableRange_delegatesToComparatorRangeSortWithIndices() throws SortingException {
        final Sorter<Date> sorter = mockSorter();
        final var array = new Date[ARRAY_LENGTH];
        final var indices = new int[ARRAY_LENGTH];
        doReturn(indices).when(sorter).sortWithIndices(same(array), eq(FROM_INDEX), eq(TO_INDEX),
                any(Comparator.class));

        final var result = sorter.sortWithIndices(array, FROM_INDEX, TO_INDEX);

        assertSame(indices, result);
        verify(sorter).sortWithIndices(same(array), eq(FROM_INDEX), eq(TO_INDEX), any(Comparator.class));
    }

    /**
     * Checks that sorting a range of comparables with indices delegates with a comparator that uses the natural
     * order.
     *
     * @throws SortingException never thrown because the abstract range sort is mocked.
     */
    @Test
    @SuppressWarnings("unchecked")
    void sortWithIndices_whenComparableRange_delegatesWithNaturalOrderComparator() throws SortingException {
        final Sorter<Date> sorter = mockSorter();
        final var array = new Date[ARRAY_LENGTH];
        final ArgumentCaptor<Comparator<Date>> captor = ArgumentCaptor.forClass(Comparator.class);

        sorter.sortWithIndices(array, FROM_INDEX, TO_INDEX);

        verify(sorter).sortWithIndices(same(array), eq(FROM_INDEX), eq(TO_INDEX), captor.capture());
        final var comparator = captor.getValue();
        assertTrue(comparator.compare(new Date(1), new Date(2)) < 0);
        assertEquals(0, comparator.compare(new Date(1), new Date(1)));
        assertTrue(comparator.compare(new Date(2), new Date(1)) > 0);
    }

    /**
     * Checks that selecting the k-th element of a whole array returns the k-th element of the sorted array.
     */
    @Test
    void select_whenWholeDoubleArray_returnsKthSortedElement() {
        final Sorter<Date> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var k = randomizer.nextInt(0, length);
            final var array = randomDoubleArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var selected = sorter.select(k, array);

            assertEquals(sorted[k], selected);
        }
    }

    /**
     * Checks that selecting the k-th element of a range returns the k-th element of the sorted range.
     */
    @Test
    void select_whenDoubleRange_returnsKthSortedElementOfRange() {
        final Sorter<Date> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var k = randomizer.nextInt(0, toIndex - fromIndex);
            final var array = randomDoubleArray(randomizer, length);
            final var sorted = sortedCopy(array, fromIndex, toIndex);

            final var selected = sorter.select(k, array, fromIndex, toIndex);

            assertEquals(sorted[fromIndex + k], selected);
        }
    }

    /**
     * Checks that selecting from a range throws IllegalArgumentException when the k is not lower than range length.
     */
    @Test
    void select_whenDoubleRangeKIsNotLowerThanRangeLength_throwsIllegalArgumentException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new double[ARRAY_LENGTH];

        assertThrows(IllegalArgumentException.class, () -> sorter.select(RANGE_LENGTH, array, FROM_INDEX, TO_INDEX));
    }

    /**
     * Checks that selecting from a range throws IllegalArgumentException when the from index greater than to index.
     */
    @Test
    void select_whenDoubleRangeFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new double[ARRAY_LENGTH];

        assertThrows(IllegalArgumentException.class, () -> sorter.select(K, array, TO_INDEX, FROM_INDEX));
    }

    /**
     * Checks that selecting from a range throws ArrayIndexOutOfBoundsException when the from index negative.
     */
    @Test
    void select_whenDoubleRangeFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new double[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.select(K, array, -1, TO_INDEX));
    }

    /**
     * Checks that selecting from a range throws ArrayIndexOutOfBoundsException when the to index greater than array
     * length.
     */
    @Test
    void select_whenDoubleRangeToIndexGreaterThanArrayLength_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new double[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.select(K, array, FROM_INDEX, ARRAY_LENGTH + 1));
    }

    /**
     * Checks that selecting the k-th element of a whole array returns the k-th element of the sorted array.
     */
    @Test
    void select_whenWholeFloatArray_returnsKthSortedElement() {
        final Sorter<Date> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var k = randomizer.nextInt(0, length);
            final var array = randomFloatArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var selected = sorter.select(k, array);

            assertEquals(sorted[k], selected);
        }
    }

    /**
     * Checks that selecting the k-th element of a range returns the k-th element of the sorted range.
     */
    @Test
    void select_whenFloatRange_returnsKthSortedElementOfRange() {
        final Sorter<Date> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var k = randomizer.nextInt(0, toIndex - fromIndex);
            final var array = randomFloatArray(randomizer, length);
            final var sorted = sortedCopy(array, fromIndex, toIndex);

            final var selected = sorter.select(k, array, fromIndex, toIndex);

            assertEquals(sorted[fromIndex + k], selected);
        }
    }

    /**
     * Checks that selecting from a range throws IllegalArgumentException when the k is not lower than range length.
     */
    @Test
    void select_whenFloatRangeKIsNotLowerThanRangeLength_throwsIllegalArgumentException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new float[ARRAY_LENGTH];

        assertThrows(IllegalArgumentException.class, () -> sorter.select(RANGE_LENGTH, array, FROM_INDEX, TO_INDEX));
    }

    /**
     * Checks that selecting from a range throws IllegalArgumentException when the from index greater than to index.
     */
    @Test
    void select_whenFloatRangeFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new float[ARRAY_LENGTH];

        assertThrows(IllegalArgumentException.class, () -> sorter.select(K, array, TO_INDEX, FROM_INDEX));
    }

    /**
     * Checks that selecting from a range throws ArrayIndexOutOfBoundsException when the from index negative.
     */
    @Test
    void select_whenFloatRangeFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new float[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.select(K, array, -1, TO_INDEX));
    }

    /**
     * Checks that selecting from a range throws ArrayIndexOutOfBoundsException when the to index greater than array
     * length.
     */
    @Test
    void select_whenFloatRangeToIndexGreaterThanArrayLength_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new float[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.select(K, array, FROM_INDEX, ARRAY_LENGTH + 1));
    }

    /**
     * Checks that selecting the k-th element of a whole array returns the k-th element of the sorted array.
     */
    @Test
    void select_whenWholeIntArray_returnsKthSortedElement() {
        final Sorter<Date> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var k = randomizer.nextInt(0, length);
            final var array = randomIntArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var selected = sorter.select(k, array);

            assertEquals(sorted[k], selected);
        }
    }

    /**
     * Checks that selecting the k-th element of a range returns the k-th element of the sorted range.
     */
    @Test
    void select_whenIntRange_returnsKthSortedElementOfRange() {
        final Sorter<Date> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var k = randomizer.nextInt(0, toIndex - fromIndex);
            final var array = randomIntArray(randomizer, length);
            final var sorted = sortedCopy(array, fromIndex, toIndex);

            final var selected = sorter.select(k, array, fromIndex, toIndex);

            assertEquals(sorted[fromIndex + k], selected);
        }
    }

    /**
     * Checks that selecting from a range throws IllegalArgumentException when the k is not lower than range length.
     */
    @Test
    void select_whenIntRangeKIsNotLowerThanRangeLength_throwsIllegalArgumentException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new int[ARRAY_LENGTH];

        assertThrows(IllegalArgumentException.class, () -> sorter.select(RANGE_LENGTH, array, FROM_INDEX, TO_INDEX));
    }

    /**
     * Checks that selecting from a range throws IllegalArgumentException when the from index greater than to index.
     */
    @Test
    void select_whenIntRangeFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new int[ARRAY_LENGTH];

        assertThrows(IllegalArgumentException.class, () -> sorter.select(K, array, TO_INDEX, FROM_INDEX));
    }

    /**
     * Checks that selecting from a range throws ArrayIndexOutOfBoundsException when the from index negative.
     */
    @Test
    void select_whenIntRangeFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new int[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.select(K, array, -1, TO_INDEX));
    }

    /**
     * Checks that selecting from a range throws ArrayIndexOutOfBoundsException when the to index greater than array
     * length.
     */
    @Test
    void select_whenIntRangeToIndexGreaterThanArrayLength_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new int[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.select(K, array, FROM_INDEX, ARRAY_LENGTH + 1));
    }

    /**
     * Checks that selecting the k-th element of a whole array returns the k-th element of the sorted array.
     */
    @Test
    void select_whenWholeLongArray_returnsKthSortedElement() {
        final Sorter<Date> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var k = randomizer.nextInt(0, length);
            final var array = randomLongArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var selected = sorter.select(k, array);

            assertEquals(sorted[k], selected);
        }
    }

    /**
     * Checks that selecting the k-th element of a range returns the k-th element of the sorted range.
     */
    @Test
    void select_whenLongRange_returnsKthSortedElementOfRange() {
        final Sorter<Date> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var k = randomizer.nextInt(0, toIndex - fromIndex);
            final var array = randomLongArray(randomizer, length);
            final var sorted = sortedCopy(array, fromIndex, toIndex);

            final var selected = sorter.select(k, array, fromIndex, toIndex);

            assertEquals(sorted[fromIndex + k], selected);
        }
    }

    /**
     * Checks that selecting from a range throws IllegalArgumentException when the k is not lower than range length.
     */
    @Test
    void select_whenLongRangeKIsNotLowerThanRangeLength_throwsIllegalArgumentException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new long[ARRAY_LENGTH];

        assertThrows(IllegalArgumentException.class, () -> sorter.select(RANGE_LENGTH, array, FROM_INDEX, TO_INDEX));
    }

    /**
     * Checks that selecting from a range throws IllegalArgumentException when the from index greater than to index.
     */
    @Test
    void select_whenLongRangeFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new long[ARRAY_LENGTH];

        assertThrows(IllegalArgumentException.class, () -> sorter.select(K, array, TO_INDEX, FROM_INDEX));
    }

    /**
     * Checks that selecting from a range throws ArrayIndexOutOfBoundsException when the from index negative.
     */
    @Test
    void select_whenLongRangeFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new long[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.select(K, array, -1, TO_INDEX));
    }

    /**
     * Checks that selecting from a range throws ArrayIndexOutOfBoundsException when the to index greater than array
     * length.
     */
    @Test
    void select_whenLongRangeToIndexGreaterThanArrayLength_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new long[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.select(K, array, FROM_INDEX, ARRAY_LENGTH + 1));
    }

    /**
     * Checks that selecting the k-th element of a whole array returns the k-th element of the sorted array.
     */
    @Test
    void select_whenWholeComparableArray_returnsKthSortedElement() {
        final Sorter<Date> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var k = randomizer.nextInt(0, length);
            final var array = randomDateArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var selected = sorter.select(k, array);

            assertEquals(sorted[k], selected);
        }
    }

    /**
     * Checks that selecting the k-th element of a range returns the k-th element of the sorted range.
     */
    @Test
    void select_whenComparableRange_returnsKthSortedElementOfRange() {
        final Sorter<Date> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var k = randomizer.nextInt(0, toIndex - fromIndex);
            final var array = randomDateArray(randomizer, length);
            final var sorted = sortedCopy(array, fromIndex, toIndex);

            final var selected = sorter.select(k, array, fromIndex, toIndex);

            assertEquals(sorted[fromIndex + k], selected);
        }
    }

    /**
     * Checks that selecting from a range throws IllegalArgumentException when the k is not lower than range length.
     */
    @Test
    void select_whenComparableRangeKIsNotLowerThanRangeLength_throwsIllegalArgumentException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new Date[ARRAY_LENGTH];

        assertThrows(IllegalArgumentException.class, () -> sorter.select(RANGE_LENGTH, array, FROM_INDEX, TO_INDEX));
    }

    /**
     * Checks that selecting from a range throws IllegalArgumentException when the from index greater than to index.
     */
    @Test
    void select_whenComparableRangeFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new Date[ARRAY_LENGTH];

        assertThrows(IllegalArgumentException.class, () -> sorter.select(K, array, TO_INDEX, FROM_INDEX));
    }

    /**
     * Checks that selecting from a range throws ArrayIndexOutOfBoundsException when the from index negative.
     */
    @Test
    void select_whenComparableRangeFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new Date[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.select(K, array, -1, TO_INDEX));
    }

    /**
     * Checks that selecting from a range throws ArrayIndexOutOfBoundsException when the to index greater than array
     * length.
     */
    @Test
    void select_whenComparableRangeToIndexGreaterThanArrayLength_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new Date[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.select(K, array, FROM_INDEX, ARRAY_LENGTH + 1));
    }

    /**
     * Checks that selecting the k-th element of a whole array returns the k-th element of the sorted array.
     */
    @Test
    void select_whenWholeArrayWithComparator_returnsKthSortedElement() {
        final Sorter<Date> sorter = mockSorter();
        final var comparator = Comparator.<Date>naturalOrder();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var k = randomizer.nextInt(0, length);
            final var array = randomDateArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var selected = sorter.select(k, array, comparator);

            assertEquals(sorted[k], selected);
        }
    }

    /**
     * Checks that selecting the k-th element of a range returns the k-th element of the sorted range.
     */
    @Test
    void select_whenRangeWithComparator_returnsKthSortedElementOfRange() {
        final Sorter<Date> sorter = mockSorter();
        final var comparator = Comparator.<Date>naturalOrder();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
            final var fromIndex = randomizer.nextInt(0, length - 2);
            final var toIndex = randomizer.nextInt(fromIndex + 1, length);
            final var k = randomizer.nextInt(0, toIndex - fromIndex);
            final var array = randomDateArray(randomizer, length);
            final var sorted = sortedCopy(array, fromIndex, toIndex);

            final var selected = sorter.select(k, array, fromIndex, toIndex, comparator);

            assertEquals(sorted[fromIndex + k], selected);
        }
    }

    /**
     * Checks that selecting from a range throws IllegalArgumentException when the k is not lower than range length.
     */
    @Test
    void select_whenRangeWithComparatorKIsNotLowerThanRangeLength_throwsIllegalArgumentException() {
        final Sorter<Date> sorter = mockSorter();
        final var comparator = Comparator.<Date>naturalOrder();
        final var array = new Date[ARRAY_LENGTH];

        assertThrows(IllegalArgumentException.class,
                () -> sorter.select(RANGE_LENGTH, array, FROM_INDEX, TO_INDEX, comparator));
    }

    /**
     * Checks that selecting from a range throws IllegalArgumentException when the from index greater than to index.
     */
    @Test
    void select_whenRangeWithComparatorFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final Sorter<Date> sorter = mockSorter();
        final var comparator = Comparator.<Date>naturalOrder();
        final var array = new Date[ARRAY_LENGTH];

        assertThrows(IllegalArgumentException.class, () -> sorter.select(K, array, TO_INDEX, FROM_INDEX, comparator));
    }

    /**
     * Checks that selecting from a range throws ArrayIndexOutOfBoundsException when the from index negative.
     */
    @Test
    void select_whenRangeWithComparatorFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Date> sorter = mockSorter();
        final var comparator = Comparator.<Date>naturalOrder();
        final var array = new Date[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.select(K, array, -1, TO_INDEX, comparator));
    }

    /**
     * Checks that selecting from a range throws ArrayIndexOutOfBoundsException when the to index greater than array
     * length.
     */
    @Test
    void select_whenRangeWithComparatorToIndexGreaterThanArrayLength_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Date> sorter = mockSorter();
        final var comparator = Comparator.<Date>naturalOrder();
        final var array = new Date[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.select(K, array, FROM_INDEX, ARRAY_LENGTH + 1, comparator));
    }

    /**
     * Checks that the median of a double array with odd length is its middle sorted element.
     */
    @Test
    void median_whenDoubleArrayHasOddLength_returnsMiddleElement() {
        final Sorter<Double> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, false);
            final var array = randomDoubleArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(sorted[length / 2], median);
        }
    }

    /**
     * Checks that the median of a double array with even length is the average of its two middle sorted elements.
     */
    @Test
    void median_whenDoubleArrayHasEvenLength_returnsAverageOfMiddleElements() {
        final Sorter<Double> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, true);
            final var array = randomDoubleArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(HALF * (sorted[length / 2 - 1] + sorted[length / 2]), median);
        }
    }

    /**
     * Checks that the median of a double range with odd length is computed only from the range elements.
     */
    @Test
    void median_whenDoubleRangeHasOddLength_returnsMiddleElementOfRange() {
        final Sorter<Double> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var count = randomLength(randomizer, false);
            final var fromIndex = randomizer.nextInt(0, MARGIN);
            final var toIndex = fromIndex + count;
            final var array = randomDoubleArray(randomizer, toIndex + randomizer.nextInt(0, MARGIN));
            final var sorted = sortedCopy(array, fromIndex, toIndex);
            final var middle = fromIndex + count / 2;

            final var median = sorter.median(array, fromIndex, toIndex);

            assertEquals(sorted[middle], median);
        }
    }

    /**
     * Checks that the median of a double range with even length is computed only from the range elements.
     */
    @Test
    void median_whenDoubleRangeHasEvenLength_returnsAverageOfMiddleElementsOfRange() {
        final Sorter<Double> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var count = randomLength(randomizer, true);
            final var fromIndex = randomizer.nextInt(0, MARGIN);
            final var toIndex = fromIndex + count;
            final var array = randomDoubleArray(randomizer, toIndex + randomizer.nextInt(0, MARGIN));
            final var sorted = sortedCopy(array, fromIndex, toIndex);
            final var middle = fromIndex + count / 2;

            final var median = sorter.median(array, fromIndex, toIndex);

            assertEquals(HALF * (sorted[middle - 1] + sorted[middle]), median);
        }
    }

    /**
     * Checks that computing the median of a double range throws IllegalArgumentException when the from index greater
     * than to index.
     */
    @Test
    void median_whenDoubleRangeFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final Sorter<Double> sorter = mockSorter();
        final var array = new double[ARRAY_LENGTH];

        assertThrows(IllegalArgumentException.class, () -> sorter.median(array, TO_INDEX, FROM_INDEX));
    }

    /**
     * Checks that computing the median of a double range throws ArrayIndexOutOfBoundsException when the from index
     * negative.
     */
    @Test
    void median_whenDoubleRangeFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Double> sorter = mockSorter();
        final var array = new double[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.median(array, -1, TO_INDEX));
    }

    /**
     * Checks that computing the median of a double range throws ArrayIndexOutOfBoundsException when the to index
     * greater than array length.
     */
    @Test
    void median_whenDoubleRangeToIndexGreaterThanArrayLength_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Double> sorter = mockSorter();
        final var array = new double[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.median(array, FROM_INDEX, ARRAY_LENGTH + 1));
    }

    /**
     * Checks that the median of a float array with odd length is its middle sorted element.
     */
    @Test
    void median_whenFloatArrayHasOddLength_returnsMiddleElement() {
        final Sorter<Float> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, false);
            final var array = randomFloatArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(sorted[length / 2], median);
        }
    }

    /**
     * Checks that the median of a float array with even length is the average of its two middle sorted elements.
     */
    @Test
    void median_whenFloatArrayHasEvenLength_returnsAverageOfMiddleElements() {
        final Sorter<Float> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, true);
            final var array = randomFloatArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(HALF_F * (sorted[length / 2 - 1] + sorted[length / 2]), median);
        }
    }

    /**
     * Checks that the median of a float range with odd length is computed only from the range elements.
     */
    @Test
    void median_whenFloatRangeHasOddLength_returnsMiddleElementOfRange() {
        final Sorter<Float> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var count = randomLength(randomizer, false);
            final var fromIndex = randomizer.nextInt(0, MARGIN);
            final var toIndex = fromIndex + count;
            final var array = randomFloatArray(randomizer, toIndex + randomizer.nextInt(0, MARGIN));
            final var sorted = sortedCopy(array, fromIndex, toIndex);
            final var middle = fromIndex + count / 2;

            final var median = sorter.median(array, fromIndex, toIndex);

            assertEquals(sorted[middle], median);
        }
    }

    /**
     * Checks that the median of a float range with even length is computed only from the range elements.
     */
    @Test
    void median_whenFloatRangeHasEvenLength_returnsAverageOfMiddleElementsOfRange() {
        final Sorter<Float> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var count = randomLength(randomizer, true);
            final var fromIndex = randomizer.nextInt(0, MARGIN);
            final var toIndex = fromIndex + count;
            final var array = randomFloatArray(randomizer, toIndex + randomizer.nextInt(0, MARGIN));
            final var sorted = sortedCopy(array, fromIndex, toIndex);
            final var middle = fromIndex + count / 2;

            final var median = sorter.median(array, fromIndex, toIndex);

            assertEquals(HALF_F * (sorted[middle - 1] + sorted[middle]), median);
        }
    }

    /**
     * Checks that computing the median of a float range throws IllegalArgumentException when the from index greater
     * than to index.
     */
    @Test
    void median_whenFloatRangeFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final Sorter<Float> sorter = mockSorter();
        final var array = new float[ARRAY_LENGTH];

        assertThrows(IllegalArgumentException.class, () -> sorter.median(array, TO_INDEX, FROM_INDEX));
    }

    /**
     * Checks that computing the median of a float range throws ArrayIndexOutOfBoundsException when the from index
     * negative.
     */
    @Test
    void median_whenFloatRangeFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Float> sorter = mockSorter();
        final var array = new float[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.median(array, -1, TO_INDEX));
    }

    /**
     * Checks that computing the median of a float range throws ArrayIndexOutOfBoundsException when the to index
     * greater than array length.
     */
    @Test
    void median_whenFloatRangeToIndexGreaterThanArrayLength_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Float> sorter = mockSorter();
        final var array = new float[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.median(array, FROM_INDEX, ARRAY_LENGTH + 1));
    }

    /**
     * Checks that the median of a int array with odd length is its middle sorted element.
     */
    @Test
    void median_whenIntArrayHasOddLength_returnsMiddleElement() {
        final Sorter<Integer> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, false);
            final var array = randomIntArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(sorted[length / 2], median);
        }
    }

    /**
     * Checks that the median of a int array with even length is the average of its two middle sorted elements.
     */
    @Test
    void median_whenIntArrayHasEvenLength_returnsAverageOfMiddleElements() {
        final Sorter<Integer> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, true);
            final var array = randomIntArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals((int) (HALF * ((double) sorted[length / 2 - 1] + (double) sorted[length / 2])), median);
        }
    }

    /**
     * Checks that the median of a int range with odd length is computed only from the range elements.
     */
    @Test
    void median_whenIntRangeHasOddLength_returnsMiddleElementOfRange() {
        final Sorter<Integer> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var count = randomLength(randomizer, false);
            final var fromIndex = randomizer.nextInt(0, MARGIN);
            final var toIndex = fromIndex + count;
            final var array = randomIntArray(randomizer, toIndex + randomizer.nextInt(0, MARGIN));
            final var sorted = sortedCopy(array, fromIndex, toIndex);
            final var middle = fromIndex + count / 2;

            final var median = sorter.median(array, fromIndex, toIndex);

            assertEquals(sorted[middle], median);
        }
    }

    /**
     * Checks that the median of a int range with even length is computed only from the range elements.
     */
    @Test
    void median_whenIntRangeHasEvenLength_returnsAverageOfMiddleElementsOfRange() {
        final Sorter<Integer> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var count = randomLength(randomizer, true);
            final var fromIndex = randomizer.nextInt(0, MARGIN);
            final var toIndex = fromIndex + count;
            final var array = randomIntArray(randomizer, toIndex + randomizer.nextInt(0, MARGIN));
            final var sorted = sortedCopy(array, fromIndex, toIndex);
            final var middle = fromIndex + count / 2;

            final var median = sorter.median(array, fromIndex, toIndex);

            assertEquals((int) (HALF * ((double) sorted[middle - 1] + (double) sorted[middle])), median);
        }
    }

    /**
     * Checks that computing the median of a int range throws IllegalArgumentException when the from index greater
     * than to index.
     */
    @Test
    void median_whenIntRangeFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final Sorter<Integer> sorter = mockSorter();
        final var array = new int[ARRAY_LENGTH];

        assertThrows(IllegalArgumentException.class, () -> sorter.median(array, TO_INDEX, FROM_INDEX));
    }

    /**
     * Checks that computing the median of a int range throws ArrayIndexOutOfBoundsException when the from index
     * negative.
     */
    @Test
    void median_whenIntRangeFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Integer> sorter = mockSorter();
        final var array = new int[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.median(array, -1, TO_INDEX));
    }

    /**
     * Checks that computing the median of a int range throws ArrayIndexOutOfBoundsException when the to index greater
     * than array length.
     */
    @Test
    void median_whenIntRangeToIndexGreaterThanArrayLength_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Integer> sorter = mockSorter();
        final var array = new int[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.median(array, FROM_INDEX, ARRAY_LENGTH + 1));
    }

    /**
     * Checks that the median of a long array with odd length is its middle sorted element.
     */
    @Test
    void median_whenLongArrayHasOddLength_returnsMiddleElement() {
        final Sorter<Long> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, false);
            final var array = randomLongArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(sorted[length / 2], median);
        }
    }

    /**
     * Checks that the median of a long array with even length is the average of its two middle sorted elements.
     */
    @Test
    void median_whenLongArrayHasEvenLength_returnsAverageOfMiddleElements() {
        final Sorter<Long> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, true);
            final var array = randomLongArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals((long) (HALF * ((double) sorted[length / 2 - 1] + (double) sorted[length / 2])), median);
        }
    }

    /**
     * Checks that the median of a long range with odd length is computed only from the range elements.
     */
    @Test
    void median_whenLongRangeHasOddLength_returnsMiddleElementOfRange() {
        final Sorter<Long> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var count = randomLength(randomizer, false);
            final var fromIndex = randomizer.nextInt(0, MARGIN);
            final var toIndex = fromIndex + count;
            final var array = randomLongArray(randomizer, toIndex + randomizer.nextInt(0, MARGIN));
            final var sorted = sortedCopy(array, fromIndex, toIndex);
            final var middle = fromIndex + count / 2;

            final var median = sorter.median(array, fromIndex, toIndex);

            assertEquals(sorted[middle], median);
        }
    }

    /**
     * Checks that the median of a long range with even length is computed only from the range elements.
     */
    @Test
    void median_whenLongRangeHasEvenLength_returnsAverageOfMiddleElementsOfRange() {
        final Sorter<Long> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var count = randomLength(randomizer, true);
            final var fromIndex = randomizer.nextInt(0, MARGIN);
            final var toIndex = fromIndex + count;
            final var array = randomLongArray(randomizer, toIndex + randomizer.nextInt(0, MARGIN));
            final var sorted = sortedCopy(array, fromIndex, toIndex);
            final var middle = fromIndex + count / 2;

            final var median = sorter.median(array, fromIndex, toIndex);

            assertEquals((long) (HALF * ((double) sorted[middle - 1] + (double) sorted[middle])), median);
        }
    }

    /**
     * Checks that computing the median of a long range throws IllegalArgumentException when the from index greater
     * than to index.
     */
    @Test
    void median_whenLongRangeFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final Sorter<Long> sorter = mockSorter();
        final var array = new long[ARRAY_LENGTH];

        assertThrows(IllegalArgumentException.class, () -> sorter.median(array, TO_INDEX, FROM_INDEX));
    }

    /**
     * Checks that computing the median of a long range throws ArrayIndexOutOfBoundsException when the from index
     * negative.
     */
    @Test
    void median_whenLongRangeFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Long> sorter = mockSorter();
        final var array = new long[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.median(array, -1, TO_INDEX));
    }

    /**
     * Checks that computing the median of a long range throws ArrayIndexOutOfBoundsException when the to index
     * greater than array length.
     */
    @Test
    void median_whenLongRangeToIndexGreaterThanArrayLength_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Long> sorter = mockSorter();
        final var array = new long[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.median(array, FROM_INDEX, ARRAY_LENGTH + 1));
    }

    /**
     * Checks that the median of a boxed Byte array with odd length is its middle sorted element.
     */
    @Test
    void median_whenBoxedByteArrayHasOddLength_returnsMiddleElement() {
        final Sorter<Byte> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, false);
            final var array = randomBoxedByteArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(sorted[length / 2], median);
        }
    }

    /**
     * Checks that the median of a boxed Byte array with even length is the average of its two middle sorted elements.
     */
    @Test
    void median_whenBoxedByteArrayHasEvenLength_returnsAverageOfMiddleElements() {
        final Sorter<Byte> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, true);
            final var array = randomBoxedByteArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(Byte.valueOf((byte) ((sorted[length / 2 - 1] + sorted[length / 2]) / 2)), median);
        }
    }

    /**
     * Checks that the median of a boxed Character array with odd length is its middle sorted element.
     */
    @Test
    void median_whenBoxedCharacterArrayHasOddLength_returnsMiddleElement() {
        final Sorter<Character> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, false);
            final var array = randomBoxedCharacterArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(sorted[length / 2], median);
        }
    }

    /**
     * Checks that the median of a boxed Character array with even length is the average of its two middle sorted
     * elements.
     */
    @Test
    void median_whenBoxedCharacterArrayHasEvenLength_returnsAverageOfMiddleElements() {
        final Sorter<Character> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, true);
            final var array = randomBoxedCharacterArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(Character.valueOf((char) ((sorted[length / 2 - 1] + sorted[length / 2]) / 2)), median);
        }
    }

    /**
     * Checks that the median of a boxed Short array with odd length is its middle sorted element.
     */
    @Test
    void median_whenBoxedShortArrayHasOddLength_returnsMiddleElement() {
        final Sorter<Short> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, false);
            final var array = randomBoxedShortArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(sorted[length / 2], median);
        }
    }

    /**
     * Checks that the median of a boxed Short array with even length is the average of its two middle sorted elements.
     */
    @Test
    void median_whenBoxedShortArrayHasEvenLength_returnsAverageOfMiddleElements() {
        final Sorter<Short> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, true);
            final var array = randomBoxedShortArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(Short.valueOf((short) ((sorted[length / 2 - 1] + sorted[length / 2]) / 2)), median);
        }
    }

    /**
     * Checks that the median of a boxed Integer array with odd length is its middle sorted element.
     */
    @Test
    void median_whenBoxedIntegerArrayHasOddLength_returnsMiddleElement() {
        final Sorter<Integer> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, false);
            final var array = randomBoxedIntegerArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(sorted[length / 2], median);
        }
    }

    /**
     * Checks that the median of a boxed Integer array with even length is the average of its two middle sorted
     * elements.
     */
    @Test
    void median_whenBoxedIntegerArrayHasEvenLength_returnsAverageOfMiddleElements() {
        final Sorter<Integer> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, true);
            final var array = randomBoxedIntegerArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(Integer.valueOf((sorted[length / 2 - 1] + sorted[length / 2]) / 2), median);
        }
    }

    /**
     * Checks that the median of a boxed Long array with odd length is its middle sorted element.
     */
    @Test
    void median_whenBoxedLongArrayHasOddLength_returnsMiddleElement() {
        final Sorter<Long> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, false);
            final var array = randomBoxedLongArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(sorted[length / 2], median);
        }
    }

    /**
     * Checks that the median of a boxed Long array with even length is the average of its two middle sorted elements.
     */
    @Test
    void median_whenBoxedLongArrayHasEvenLength_returnsAverageOfMiddleElements() {
        final Sorter<Long> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, true);
            final var array = randomBoxedLongArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(Long.valueOf((sorted[length / 2 - 1] + sorted[length / 2]) / 2), median);
        }
    }

    /**
     * Checks that the median of a boxed Float array with odd length is its middle sorted element.
     */
    @Test
    void median_whenBoxedFloatArrayHasOddLength_returnsMiddleElement() {
        final Sorter<Float> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, false);
            final var array = randomBoxedFloatArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(sorted[length / 2], median);
        }
    }

    /**
     * Checks that the median of a boxed Float array with even length is the average of its two middle sorted elements.
     */
    @Test
    void median_whenBoxedFloatArrayHasEvenLength_returnsAverageOfMiddleElements() {
        final Sorter<Float> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, true);
            final var array = randomBoxedFloatArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(Float.valueOf((sorted[length / 2 - 1] + sorted[length / 2]) / 2.0f), median);
        }
    }

    /**
     * Checks that the median of a boxed Double array with odd length is its middle sorted element.
     */
    @Test
    void median_whenBoxedDoubleArrayHasOddLength_returnsMiddleElement() {
        final Sorter<Double> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, false);
            final var array = randomBoxedDoubleArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(sorted[length / 2], median);
        }
    }

    /**
     * Checks that the median of a boxed Double array with even length is the average of its two middle sorted elements.
     */
    @Test
    void median_whenBoxedDoubleArrayHasEvenLength_returnsAverageOfMiddleElements() {
        final Sorter<Double> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, true);
            final var array = randomBoxedDoubleArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(Double.valueOf((sorted[length / 2 - 1] + sorted[length / 2]) / 2.0), median);
        }
    }

    /**
     * Checks that the median of a comparable array with odd length is its middle sorted element.
     */
    @Test
    void median_whenComparableArrayHasOddLength_returnsMiddleElement() {
        final Sorter<Date> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, false);
            final var array = randomDateArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(sorted[length / 2], median);
        }
    }

    /**
     * Checks that the median of a non averageable comparable array with even length is the first averaged operand,
     * which is the upper middle sorted element.
     */
    @Test
    void median_whenComparableArrayHasEvenLengthAndIsNotAverageable_returnsUpperMiddleElement() {
        final Sorter<Date> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, true);
            final var array = randomDateArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(sorted[length / 2], median);
        }
    }

    /**
     * Checks that the median of a comparable range with odd length is computed only from the range elements.
     */
    @Test
    void median_whenComparableRangeHasOddLength_returnsMiddleElementOfRange() {
        final Sorter<Date> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var count = randomLength(randomizer, false);
            final var fromIndex = randomizer.nextInt(0, MARGIN);
            final var toIndex = fromIndex + count;
            final var array = randomDateArray(randomizer, toIndex + randomizer.nextInt(0, MARGIN));
            final var sorted = sortedCopy(array, fromIndex, toIndex);

            final var median = sorter.median(array, fromIndex, toIndex);

            assertEquals(sorted[fromIndex + count / 2], median);
        }
    }

    /**
     * Checks that the median of a comparable range with even length is computed only from the range elements.
     */
    @Test
    void median_whenComparableRangeHasEvenLength_returnsUpperMiddleElementOfRange() {
        final Sorter<Date> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var count = randomLength(randomizer, true);
            final var fromIndex = randomizer.nextInt(0, MARGIN);
            final var toIndex = fromIndex + count;
            final var array = randomDateArray(randomizer, toIndex + randomizer.nextInt(0, MARGIN));
            final var sorted = sortedCopy(array, fromIndex, toIndex);

            final var median = sorter.median(array, fromIndex, toIndex);

            assertEquals(sorted[fromIndex + count / 2], median);
        }
    }

    /**
     * Checks that computing the median of a comparable range throws IllegalArgumentException when the from index
     * greater than to index.
     */
    @Test
    void median_whenComparableRangeFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new Date[ARRAY_LENGTH];

        assertThrows(IllegalArgumentException.class, () -> sorter.median(array, TO_INDEX, FROM_INDEX));
    }

    /**
     * Checks that computing the median of a comparable range throws ArrayIndexOutOfBoundsException when the from
     * index negative.
     */
    @Test
    void median_whenComparableRangeFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new Date[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.median(array, -1, TO_INDEX));
    }

    /**
     * Checks that computing the median of a comparable range throws ArrayIndexOutOfBoundsException when the to index
     * greater than array length.
     */
    @Test
    void median_whenComparableRangeToIndexGreaterThanArrayLength_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Date> sorter = mockSorter();
        final var array = new Date[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.median(array, FROM_INDEX, ARRAY_LENGTH + 1));
    }

    /**
     * Checks that the median of an averageable array with odd length is its middle sorted element.
     */
    @Test
    void median_whenComparableAndAverageableArrayHasOddLength_returnsMiddleElement() {
        final Sorter<AverageableDate> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, false);
            final var array = randomAverageableDateArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(sorted[length / 2], median);
        }
    }

    /**
     * Checks that the median of an averageable array with even length is the average of its two middle sorted elements.
     */
    @Test
    void median_whenComparableAndAverageableArrayHasEvenLength_returnsAverageOfMiddleElements() {
        final Sorter<AverageableDate> sorter = mockSorter();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, true);
            final var array = randomAverageableDateArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array);

            assertEquals(sorted[length / 2 - 1].averageWith(sorted[length / 2]), median);
        }
    }

    /**
     * Checks that the median of an array with a comparator and odd length is its middle sorted element.
     */
    @Test
    void median_whenArrayWithComparatorHasOddLength_returnsMiddleElement() {
        final Sorter<Date> sorter = mockSorter();
        final var comparator = createDateComparatorAndAverager();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, false);
            final var array = randomDateArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array, comparator);

            assertEquals(sorted[length / 2], median);
        }
    }

    /**
     * Checks that the median of an array with a comparator and even length is the average of its two middle sorted
     * elements.
     */
    @Test
    void median_whenArrayWithComparatorHasEvenLength_returnsAverageOfMiddleElements() {
        final Sorter<Date> sorter = mockSorter();
        final var comparator = createDateComparatorAndAverager();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var length = randomLength(randomizer, true);
            final var array = randomDateArray(randomizer, length);
            final var sorted = sortedCopy(array);

            final var median = sorter.median(array, comparator);

            assertEquals(new Date((long) (HALF * (sorted[length / 2 - 1].getTime() + sorted[length / 2].getTime()))),
                    median);
        }
    }

    /**
     * Checks that the median of a range with a comparator and odd length is computed only from the range elements.
     */
    @Test
    void median_whenRangeWithComparatorHasOddLength_returnsMiddleElementOfRange() {
        final Sorter<Date> sorter = mockSorter();
        final var comparator = createDateComparatorAndAverager();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var count = randomLength(randomizer, false);
            final var fromIndex = randomizer.nextInt(0, MARGIN);
            final var toIndex = fromIndex + count;
            final var array = randomDateArray(randomizer, toIndex + randomizer.nextInt(0, MARGIN));
            final var sorted = sortedCopy(array, fromIndex, toIndex);
            final var middle = fromIndex + count / 2;

            final var median = sorter.median(array, fromIndex, toIndex, comparator);

            assertEquals(sorted[middle], median);
        }
    }

    /**
     * Checks that the median of a range with a comparator and even length is computed only from the range elements.
     */
    @Test
    void median_whenRangeWithComparatorHasEvenLength_returnsAverageOfMiddleElementsOfRange() {
        final Sorter<Date> sorter = mockSorter();
        final var comparator = createDateComparatorAndAverager();
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var count = randomLength(randomizer, true);
            final var fromIndex = randomizer.nextInt(0, MARGIN);
            final var toIndex = fromIndex + count;
            final var array = randomDateArray(randomizer, toIndex + randomizer.nextInt(0, MARGIN));
            final var sorted = sortedCopy(array, fromIndex, toIndex);
            final var middle = fromIndex + count / 2;

            final var median = sorter.median(array, fromIndex, toIndex, comparator);

            assertEquals(new Date((long) (HALF * (sorted[middle - 1].getTime() + sorted[middle].getTime()))), median);
        }
    }

    /**
     * Checks that computing the median of a range with a comparator throws IllegalArgumentException when the from
     * index greater than to index.
     */
    @Test
    void median_whenRangeWithComparatorFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final Sorter<Date> sorter = mockSorter();
        final var comparator = createDateComparatorAndAverager();
        final var array = new Date[ARRAY_LENGTH];

        assertThrows(IllegalArgumentException.class, () -> sorter.median(array, TO_INDEX, FROM_INDEX, comparator));
    }

    /**
     * Checks that computing the median of a range with a comparator throws ArrayIndexOutOfBoundsException when the
     * from index negative.
     */
    @Test
    void median_whenRangeWithComparatorFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Date> sorter = mockSorter();
        final var comparator = createDateComparatorAndAverager();
        final var array = new Date[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.median(array, -1, TO_INDEX, comparator));
    }

    /**
     * Checks that computing the median of a range with a comparator throws ArrayIndexOutOfBoundsException when the to
     * index greater than array length.
     */
    @Test
    void median_whenRangeWithComparatorToIndexGreaterThanArrayLength_throwsArrayIndexOutOfBoundsException() {
        final Sorter<Date> sorter = mockSorter();
        final var comparator = createDateComparatorAndAverager();
        final var array = new Date[ARRAY_LENGTH];

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.median(array, FROM_INDEX, ARRAY_LENGTH + 1, comparator));
    }

    /**
     * Creates a mocked sorter that executes the real implementation of every concrete method, so that only the
     * abstract methods are mocked.
     *
     * @param <T> type of the elements handled by the sorter.
     * @return a mocked sorter.
     */
    @SuppressWarnings("unchecked")
    private static <T> Sorter<T> mockSorter() {
        return (Sorter<T>) mock(Sorter.class, CALLS_REAL_METHODS);
    }

    /**
     * Creates a mocked comparator and averager of dates, which compares dates using their natural order and
     * averages them as the mean of their timestamps.
     *
     * @return a mocked comparator and averager of dates.
     */
    @SuppressWarnings("unchecked")
    private static ComparatorAndAverager<Date> createDateComparatorAndAverager() {
        final ComparatorAndAverager<Date> comparator = mock(ComparatorAndAverager.class);
        when(comparator.compare(any(), any())).thenAnswer(i -> i.<Date>getArgument(0).compareTo(i.getArgument(1)));
        when(comparator.average(any(), any())).thenAnswer(i -> new Date((long) (HALF *
                (i.<Date>getArgument(0).getTime() + i.<Date>getArgument(1).getTime()))));
        return comparator;
    }

    /**
     * Returns the expected sorter class for a given sorting method.
     *
     * @param method sorting method.
     * @return the class of the sorter created for the sorting method.
     */
    private static Class<?> expectedSorterClass(final SortingMethod method) {
        return switch (method) {
            case STRAIGHT_INSERTION_SORTING_METHOD -> StraightInsertionSorter.class;
            case SHELL_SORTING_METHOD -> ShellSorter.class;
            case HEAPSORT_SORTING_METHOD -> HeapsortSorter.class;
            case QUICKSORT_SORTING_METHOD -> QuicksortSorter.class;
            case SYSTEM_SORTING_METHOD -> SystemSorter.class;
        };
    }

    /**
     * Generates a random length within the allowed bounds having the requested parity.
     *
     * @param randomizer randomizer used to generate the length.
     * @param even       true to obtain an even length, false to obtain an odd one.
     * @return a random length.
     */
    private static int randomLength(final UniformRandomizer randomizer, final boolean even) {
        final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
        return (length % 2 == 0) == even ? length : length + 1;
    }

    /**
     * Generates an array of random doubles.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return an array of random doubles.
     */
    private static double[] randomDoubleArray(final UniformRandomizer randomizer, final int length) {
        final var array = new double[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextDouble(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }

    /**
     * Generates an array of random floats.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return an array of random floats.
     */
    private static float[] randomFloatArray(final UniformRandomizer randomizer, final int length) {
        final var array = new float[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextFloat(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }

    /**
     * Generates an array of random ints.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return an array of random ints.
     */
    private static int[] randomIntArray(final UniformRandomizer randomizer, final int length) {
        final var array = new int[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextInt(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }

    /**
     * Generates an array of random longs.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return an array of random longs.
     */
    private static long[] randomLongArray(final UniformRandomizer randomizer, final int length) {
        final var array = new long[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextLong(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }

    /**
     * Generates an array of random dates.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return an array of random dates.
     */
    private static Date[] randomDateArray(final UniformRandomizer randomizer, final int length) {
        final var array = new Date[length];
        for (var i = 0; i < length; i++) {
            array[i] = new Date(randomizer.nextLong(MIN_VALUE, MAX_VALUE));
        }
        return array;
    }

    /**
     * Generates an array of random averageable dates.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return an array of random averageable dates.
     */
    private static AverageableDate[] randomAverageableDateArray(final UniformRandomizer randomizer, final int length) {
        final var array = new AverageableDate[length];
        for (var i = 0; i < length; i++) {
            array[i] = new AverageableDate(new Date(randomizer.nextLong(MIN_VALUE, MAX_VALUE)));
        }
        return array;
    }

    /**
     * Generates an array of random boxed bytes.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return an array of random boxed bytes.
     */
    private static Byte[] randomBoxedByteArray(final UniformRandomizer randomizer, final int length) {
        final var array = new Byte[length];
        for (var i = 0; i < length; i++) {
            array[i] = (byte) randomizer.nextInt(Byte.MIN_VALUE, Byte.MAX_VALUE);
        }
        return array;
    }

    /**
     * Generates an array of random boxed characters.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return an array of random boxed characters.
     */
    private static Character[] randomBoxedCharacterArray(final UniformRandomizer randomizer, final int length) {
        final var array = new Character[length];
        for (var i = 0; i < length; i++) {
            array[i] = (char) randomizer.nextInt(Character.MIN_VALUE, Character.MAX_VALUE);
        }
        return array;
    }

    /**
     * Generates an array of random boxed shorts.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return an array of random boxed shorts.
     */
    private static Short[] randomBoxedShortArray(final UniformRandomizer randomizer, final int length) {
        final var array = new Short[length];
        for (var i = 0; i < length; i++) {
            array[i] = (short) randomizer.nextInt(Short.MIN_VALUE, Short.MAX_VALUE);
        }
        return array;
    }

    /**
     * Generates an array of random boxed integers.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return an array of random boxed integers.
     */
    private static Integer[] randomBoxedIntegerArray(final UniformRandomizer randomizer, final int length) {
        final var array = new Integer[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextInt(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }

    /**
     * Generates an array of random boxed longs.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return an array of random boxed longs.
     */
    private static Long[] randomBoxedLongArray(final UniformRandomizer randomizer, final int length) {
        final var array = new Long[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextLong(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }

    /**
     * Generates an array of random boxed floats.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return an array of random boxed floats.
     */
    private static Float[] randomBoxedFloatArray(final UniformRandomizer randomizer, final int length) {
        final var array = new Float[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextFloat(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }

    /**
     * Generates an array of random boxed doubles.
     *
     * @param randomizer randomizer used to generate values.
     * @param length     length of the array.
     * @return an array of random boxed doubles.
     */
    private static Double[] randomBoxedDoubleArray(final UniformRandomizer randomizer, final int length) {
        final var array = new Double[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextDouble(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }

    /**
     * Returns a sorted copy of provided array.
     *
     * @param array array to be copied and sorted.
     * @return sorted copy.
     */
    private static double[] sortedCopy(final double[] array) {
        final var sorted = Arrays.copyOf(array, array.length);
        Arrays.sort(sorted);
        return sorted;
    }

    /**
     * Returns a copy of provided array where only the elements within a range are sorted.
     *
     * @param array     array to be copied.
     * @param fromIndex index where sorting starts (inclusive).
     * @param toIndex   index where sorting stops (exclusive).
     * @return copy with a sorted range.
     */
    private static double[] sortedCopy(final double[] array, final int fromIndex, final int toIndex) {
        final var sorted = Arrays.copyOf(array, array.length);
        Arrays.sort(sorted, fromIndex, toIndex);
        return sorted;
    }

    /**
     * Returns a sorted copy of provided array.
     *
     * @param array array to be copied and sorted.
     * @return sorted copy.
     */
    private static float[] sortedCopy(final float[] array) {
        final var sorted = Arrays.copyOf(array, array.length);
        Arrays.sort(sorted);
        return sorted;
    }

    /**
     * Returns a copy of provided array where only the elements within a range are sorted.
     *
     * @param array     array to be copied.
     * @param fromIndex index where sorting starts (inclusive).
     * @param toIndex   index where sorting stops (exclusive).
     * @return copy with a sorted range.
     */
    private static float[] sortedCopy(final float[] array, final int fromIndex, final int toIndex) {
        final var sorted = Arrays.copyOf(array, array.length);
        Arrays.sort(sorted, fromIndex, toIndex);
        return sorted;
    }

    /**
     * Returns a sorted copy of provided array.
     *
     * @param array array to be copied and sorted.
     * @return sorted copy.
     */
    private static int[] sortedCopy(final int[] array) {
        final var sorted = Arrays.copyOf(array, array.length);
        Arrays.sort(sorted);
        return sorted;
    }

    /**
     * Returns a copy of provided array where only the elements within a range are sorted.
     *
     * @param array     array to be copied.
     * @param fromIndex index where sorting starts (inclusive).
     * @param toIndex   index where sorting stops (exclusive).
     * @return copy with a sorted range.
     */
    private static int[] sortedCopy(final int[] array, final int fromIndex, final int toIndex) {
        final var sorted = Arrays.copyOf(array, array.length);
        Arrays.sort(sorted, fromIndex, toIndex);
        return sorted;
    }

    /**
     * Returns a sorted copy of provided array.
     *
     * @param array array to be copied and sorted.
     * @return sorted copy.
     */
    private static long[] sortedCopy(final long[] array) {
        final var sorted = Arrays.copyOf(array, array.length);
        Arrays.sort(sorted);
        return sorted;
    }

    /**
     * Returns a copy of provided array where only the elements within a range are sorted.
     *
     * @param array     array to be copied.
     * @param fromIndex index where sorting starts (inclusive).
     * @param toIndex   index where sorting stops (exclusive).
     * @return copy with a sorted range.
     */
    private static long[] sortedCopy(final long[] array, final int fromIndex, final int toIndex) {
        final var sorted = Arrays.copyOf(array, array.length);
        Arrays.sort(sorted, fromIndex, toIndex);
        return sorted;
    }

    /**
     * Returns a sorted copy of provided array.
     *
     * @param array array to be copied and sorted.
     * @param <T>   type of the elements.
     * @return sorted copy.
     */
    private static <T extends Comparable<T>> T[] sortedCopy(final T[] array) {
        final var sorted = Arrays.copyOf(array, array.length);
        Arrays.sort(sorted);
        return sorted;
    }

    /**
     * Returns a copy of provided array where only the elements within a range are sorted.
     *
     * @param array     array to be copied.
     * @param fromIndex index where sorting starts (inclusive).
     * @param toIndex   index where sorting stops (exclusive).
     * @param <T>       type of the elements.
     * @return copy with a sorted range.
     */
    private static <T extends Comparable<T>> T[] sortedCopy(final T[] array, final int fromIndex, final int toIndex) {
        final var sorted = Arrays.copyOf(array, array.length);
        Arrays.sort(sorted, fromIndex, toIndex);
        return sorted;
    }

    /**
     * Date that can be compared and averaged with other dates.
     */
    private static final class AverageableDate implements ComparableAndAverageable<AverageableDate> {

        /**
         * Wrapped date.
         */
        private final Date date;

        /**
         * Constructor.
         *
         * @param value date to be wrapped.
         */
        AverageableDate(final Date value) {
            this.date = value;
        }

        /**
         * Averages this instance with another one.
         *
         * @param other other instance to be averaged with.
         * @return an instance whose date is the mean of both dates.
         */
        @Override
        public AverageableDate averageWith(final AverageableDate other) {
            return new AverageableDate(new Date((date.getTime() + other.date.getTime()) / 2));
        }

        /**
         * Compares this instance with another one.
         *
         * @param o other instance to be compared with.
         * @return a negative value, zero or a positive value if this date is respectively before, equal to or
         * after the other one.
         */
        @Override
        public int compareTo(final AverageableDate o) {
            return date.compareTo(o.date);
        }

        /**
         * Indicates whether another object represents the same date.
         *
         * @param o other object.
         * @return true if both instances wrap equal dates, false otherwise.
         */
        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }

            final var that = (AverageableDate) o;
            return date.equals(that.date);
        }

        /**
         * Gets the hash code of this instance.
         *
         * @return hash code.
         */
        @Override
        public int hashCode() {
            return Objects.hash(date);
        }
    }
}
