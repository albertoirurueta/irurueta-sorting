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
 * Unit tests for {@link HeapsortSorter}.
 */
class HeapsortSorterTest {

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
     * Number of random repetitions of each correctness test.
     */
    private static final int TIMES = 50;

    /**
     * Tolerance used when comparing floating point values that must be exactly equal.
     */
    private static final double ABSOLUTE_ERROR = 0.0;

    /**
     * Checks that sorting a range of a double array leaves that range sorted in ascending order.
     */
    @Test
    void sort_whenDoubleArrayRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var range = randomRange(randomizer);
            final var array = createDoubleArray(randomizer, range.length());

            final var sorter = new HeapsortSorter<Double>();
            sorter.sort(array, range.fromIndex(), range.toIndex());

            var prevValue = array[range.fromIndex()];
            for (var i = range.fromIndex() + 1; i < range.toIndex(); i++) {
                assertTrue(prevValue <= array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that sorting with indices a range of a double array sorts that range in ascending order and returns the
     * original positions of the sorted elements.
     */
    @Test
    void sortWithIndices_whenDoubleArrayRange_sortsRangeAndReturnsOriginalPositions() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var range = randomRange(randomizer);
            final var array = createDoubleArray(randomizer, range.length());
            final var array2 = Arrays.copyOf(array, range.length());

            final var sorter = new HeapsortSorter<Double>();
            final var indices = sorter.sortWithIndices(array, range.fromIndex(), range.toIndex());

            var prevValue = array[range.fromIndex()];
            for (var i = range.fromIndex() + 1; i < range.toIndex(); i++) {
                assertTrue(prevValue <= array[i]);
                assertEquals(array2[indices[i]], array[i], ABSOLUTE_ERROR);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that sort on a double array throws {@link IllegalArgumentException}
     * when the from index is greater than the to index.
     */
    @Test
    void sort_whenDoubleFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createDoubleArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Double>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, range.toIndex(), range.fromIndex()));
    }

    /**
     * Checks that sort on a double array throws {@link ArrayIndexOutOfBoundsException} when the from index is negative.
     */
    @Test
    void sort_whenDoubleFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createDoubleArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, range.toIndex()));
    }

    /**
     * Checks that sort on a double array throws {@link ArrayIndexOutOfBoundsException}
     * when the to index is greater than the array length.
     */
    @Test
    void sort_whenDoubleToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createDoubleArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sort(array, range.fromIndex(), range.length() + 1));
    }

    /**
     * Checks that sortWithIndices on a double array throws {@link IllegalArgumentException}
     * when the from index is greater than the to index.
     */
    @Test
    void sortWithIndices_whenDoubleFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createDoubleArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Double>();

        assertThrows(IllegalArgumentException.class,
                () -> sorter.sortWithIndices(array, range.toIndex(), range.fromIndex()));
    }

    /**
     * Checks that sortWithIndices on a double array throws {@link ArrayIndexOutOfBoundsException}
     * when the from index is negative.
     */
    @Test
    void sortWithIndices_whenDoubleFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createDoubleArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, range.toIndex()));
    }

    /**
     * Checks that sortWithIndices on a double array throws {@link ArrayIndexOutOfBoundsException}
     * when the to index is greater than the array length.
     */
    @Test
    void sortWithIndices_whenDoubleToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createDoubleArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Double>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, range.fromIndex(), range.length() + 1));
    }

    /**
     * Checks that sorting a range of a float array leaves that range sorted in ascending order.
     */
    @Test
    void sort_whenFloatArrayRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var range = randomRange(randomizer);
            final var array = createFloatArray(randomizer, range.length());

            final var sorter = new HeapsortSorter<Float>();
            sorter.sort(array, range.fromIndex(), range.toIndex());

            var prevValue = array[range.fromIndex()];
            for (var i = range.fromIndex() + 1; i < range.toIndex(); i++) {
                assertTrue(prevValue <= array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that sorting with indices a range of a float array sorts that range in ascending order and returns the
     * original positions of the sorted elements.
     */
    @Test
    void sortWithIndices_whenFloatArrayRange_sortsRangeAndReturnsOriginalPositions() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var range = randomRange(randomizer);
            final var array = createFloatArray(randomizer, range.length());
            final var array2 = Arrays.copyOf(array, range.length());

            final var sorter = new HeapsortSorter<Float>();
            final var indices = sorter.sortWithIndices(array, range.fromIndex(), range.toIndex());

            var prevValue = array[range.fromIndex()];
            for (var i = range.fromIndex() + 1; i < range.toIndex(); i++) {
                assertTrue(prevValue <= array[i]);
                assertEquals(array2[indices[i]], array[i], ABSOLUTE_ERROR);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that sort on a float array throws {@link IllegalArgumentException}
     * when the from index is greater than the to index.
     */
    @Test
    void sort_whenFloatFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createFloatArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Float>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, range.toIndex(), range.fromIndex()));
    }

    /**
     * Checks that sort on a float array throws {@link ArrayIndexOutOfBoundsException} when the from index is negative.
     */
    @Test
    void sort_whenFloatFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createFloatArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, range.toIndex()));
    }

    /**
     * Checks that sort on a float array throws {@link ArrayIndexOutOfBoundsException}
     * when the to index is greater than the array length.
     */
    @Test
    void sort_whenFloatToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createFloatArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sort(array, range.fromIndex(), range.length() + 1));
    }

    /**
     * Checks that sortWithIndices on a float array throws {@link IllegalArgumentException}
     * when the from index is greater than the to index.
     */
    @Test
    void sortWithIndices_whenFloatFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createFloatArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Float>();

        assertThrows(IllegalArgumentException.class,
                () -> sorter.sortWithIndices(array, range.toIndex(), range.fromIndex()));
    }

    /**
     * Checks that sortWithIndices on a float array throws {@link ArrayIndexOutOfBoundsException}
     * when the from index is negative.
     */
    @Test
    void sortWithIndices_whenFloatFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createFloatArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, range.toIndex()));
    }

    /**
     * Checks that sortWithIndices on a float array throws {@link ArrayIndexOutOfBoundsException}
     * when the to index is greater than the array length.
     */
    @Test
    void sortWithIndices_whenFloatToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createFloatArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Float>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, range.fromIndex(), range.length() + 1));
    }

    /**
     * Checks that sorting a range of a int array leaves that range sorted in ascending order.
     */
    @Test
    void sort_whenIntArrayRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var range = randomRange(randomizer);
            final var array = createIntArray(randomizer, range.length());

            final var sorter = new HeapsortSorter<Integer>();
            sorter.sort(array, range.fromIndex(), range.toIndex());

            var prevValue = array[range.fromIndex()];
            for (var i = range.fromIndex() + 1; i < range.toIndex(); i++) {
                assertTrue(prevValue <= array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that sorting with indices a range of a int array sorts that range in ascending order and returns the
     * original positions of the sorted elements.
     */
    @Test
    void sortWithIndices_whenIntArrayRange_sortsRangeAndReturnsOriginalPositions() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var range = randomRange(randomizer);
            final var array = createIntArray(randomizer, range.length());
            final var array2 = Arrays.copyOf(array, range.length());

            final var sorter = new HeapsortSorter<Integer>();
            final var indices = sorter.sortWithIndices(array, range.fromIndex(), range.toIndex());

            var prevValue = array[range.fromIndex()];
            for (var i = range.fromIndex() + 1; i < range.toIndex(); i++) {
                assertTrue(prevValue <= array[i]);
                assertEquals(array2[indices[i]], array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that sort on an int array throws {@link IllegalArgumentException}
     * when the from index is greater than the to index.
     */
    @Test
    void sort_whenIntFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createIntArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Integer>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, range.toIndex(), range.fromIndex()));
    }

    /**
     * Checks that sort on an int array throws {@link ArrayIndexOutOfBoundsException} when the from index is negative.
     */
    @Test
    void sort_whenIntFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createIntArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, range.toIndex()));
    }

    /**
     * Checks that sort on an int array throws {@link ArrayIndexOutOfBoundsException}
     * when the to index is greater than the array length.
     */
    @Test
    void sort_whenIntToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createIntArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sort(array, range.fromIndex(), range.length() + 1));
    }

    /**
     * Checks that sortWithIndices on an int array throws {@link IllegalArgumentException}
     * when the from index is greater than the to index.
     */
    @Test
    void sortWithIndices_whenIntFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createIntArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Integer>();

        assertThrows(IllegalArgumentException.class,
                () -> sorter.sortWithIndices(array, range.toIndex(), range.fromIndex()));
    }

    /**
     * Checks that sortWithIndices on an int array throws {@link ArrayIndexOutOfBoundsException}
     * when the from index is negative.
     */
    @Test
    void sortWithIndices_whenIntFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createIntArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, range.toIndex()));
    }

    /**
     * Checks that sortWithIndices on an int array throws {@link ArrayIndexOutOfBoundsException}
     * when the to index is greater than the array length.
     */
    @Test
    void sortWithIndices_whenIntToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createIntArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Integer>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, range.fromIndex(), range.length() + 1));
    }

    /**
     * Checks that sorting a range of a long array leaves that range sorted in ascending order.
     */
    @Test
    void sort_whenLongArrayRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var range = randomRange(randomizer);
            final var array = createLongArray(randomizer, range.length());

            final var sorter = new HeapsortSorter<Long>();
            sorter.sort(array, range.fromIndex(), range.toIndex());

            var prevValue = array[range.fromIndex()];
            for (var i = range.fromIndex() + 1; i < range.toIndex(); i++) {
                assertTrue(prevValue <= array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that sorting with indices a range of a long array sorts that range in ascending order and returns the
     * original positions of the sorted elements.
     */
    @Test
    void sortWithIndices_whenLongArrayRange_sortsRangeAndReturnsOriginalPositions() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var range = randomRange(randomizer);
            final var array = createLongArray(randomizer, range.length());
            final var array2 = Arrays.copyOf(array, range.length());

            final var sorter = new HeapsortSorter<Long>();
            final var indices = sorter.sortWithIndices(array, range.fromIndex(), range.toIndex());

            var prevValue = array[range.fromIndex()];
            for (var i = range.fromIndex() + 1; i < range.toIndex(); i++) {
                assertTrue(prevValue <= array[i]);
                assertEquals(array2[indices[i]], array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that sort on a long array throws {@link IllegalArgumentException}
     * when the from index is greater than the to index.
     */
    @Test
    void sort_whenLongFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createLongArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Long>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, range.toIndex(), range.fromIndex()));
    }

    /**
     * Checks that sort on a long array throws {@link ArrayIndexOutOfBoundsException} when the from index is negative.
     */
    @Test
    void sort_whenLongFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createLongArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, range.toIndex()));
    }

    /**
     * Checks that sort on a long array throws {@link ArrayIndexOutOfBoundsException}
     * when the to index is greater than the array length.
     */
    @Test
    void sort_whenLongToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createLongArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sort(array, range.fromIndex(), range.length() + 1));
    }

    /**
     * Checks that sortWithIndices on a long array throws {@link IllegalArgumentException}
     * when the from index is greater than the to index.
     */
    @Test
    void sortWithIndices_whenLongFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createLongArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Long>();

        assertThrows(IllegalArgumentException.class,
                () -> sorter.sortWithIndices(array, range.toIndex(), range.fromIndex()));
    }

    /**
     * Checks that sortWithIndices on a long array throws {@link ArrayIndexOutOfBoundsException}
     * when the from index is negative.
     */
    @Test
    void sortWithIndices_whenLongFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createLongArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, range.toIndex()));
    }

    /**
     * Checks that sortWithIndices on a long array throws {@link ArrayIndexOutOfBoundsException}
     * when the to index is greater than the array length.
     */
    @Test
    void sortWithIndices_whenLongToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createLongArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Long>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, range.fromIndex(), range.length() + 1));
    }

    /**
     * Checks that sorting a range of a Date array with a comparator leaves that range sorted in ascending order.
     */
    @Test
    void sort_whenComparatorRange_sortsRangeAscending() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var range = randomRange(randomizer);
            final var array = createDateArray(randomizer, range.length());

            final var sorter = new HeapsortSorter<Date>();
            sorter.sort(array, range.fromIndex(), range.toIndex(), Comparator.naturalOrder());

            var prevValue = array[range.fromIndex()];
            for (var i = range.fromIndex() + 1; i < range.toIndex(); i++) {
                assertTrue(prevValue.compareTo(array[i]) <= 0);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that sorting with indices a range of a Date array with a comparator sorts that range in ascending order
     * and returns the original positions of the sorted elements.
     */
    @Test
    void sortWithIndices_whenComparatorRange_sortsRangeAndReturnsOriginalPositions() {
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var range = randomRange(randomizer);
            final var array = createDateArray(randomizer, range.length());
            final var array2 = Arrays.copyOf(array, range.length());

            final var sorter = new HeapsortSorter<Date>();
            final var indices = sorter.sortWithIndices(array, range.fromIndex(), range.toIndex(), Date::compareTo);

            var prevValue = array[range.fromIndex()];
            for (var i = range.fromIndex() + 1; i < range.toIndex(); i++) {
                assertTrue(prevValue.compareTo(array[i]) <= 0);
                assertEquals(array2[indices[i]], array[i]);
                prevValue = array[i];
            }
        }
    }

    /**
     * Checks that sort on a Comparable array throws {@link IllegalArgumentException}
     * when the from index is greater than the to index.
     */
    @Test
    void sort_whenComparableFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createDateArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Date>();

        assertThrows(IllegalArgumentException.class, () -> sorter.sort(array, range.toIndex(), range.fromIndex()));
    }

    /**
     * Checks that sort on a Comparable array throws {@link ArrayIndexOutOfBoundsException}
     * when the from index is negative.
     */
    @Test
    void sort_whenComparableFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createDateArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sort(array, -1, range.toIndex()));
    }

    /**
     * Checks that sort on a Comparable array throws {@link ArrayIndexOutOfBoundsException}
     * when the to index is greater than the array length.
     */
    @Test
    void sort_whenComparableToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createDateArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sort(array, range.fromIndex(), range.length() + 1));
    }

    /**
     * Checks that sortWithIndices on a Comparable array throws {@link IllegalArgumentException}
     * when the from index is greater than the to index.
     */
    @Test
    void sortWithIndices_whenComparableFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createDateArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Date>();

        assertThrows(IllegalArgumentException.class,
                () -> sorter.sortWithIndices(array, range.toIndex(), range.fromIndex()));
    }

    /**
     * Checks that sortWithIndices on a Comparable array throws {@link ArrayIndexOutOfBoundsException}
     * when the from index is negative.
     */
    @Test
    void sortWithIndices_whenComparableFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createDateArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class, () -> sorter.sortWithIndices(array, -1, range.toIndex()));
    }

    /**
     * Checks that sortWithIndices on a Comparable array throws {@link ArrayIndexOutOfBoundsException}
     * when the to index is greater than the array length.
     */
    @Test
    void sortWithIndices_whenComparableToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createDateArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, range.fromIndex(), range.length() + 1));
    }

    /**
     * Checks that sort on an array with a comparator throws {@link IllegalArgumentException}
     * when the from index is greater than the to index.
     */
    @Test
    void sort_whenComparatorFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createDateArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Date>();

        assertThrows(IllegalArgumentException.class,
                () -> sorter.sort(array, range.toIndex(), range.fromIndex(), Comparator.naturalOrder()));
    }

    /**
     * Checks that sort on an array with a comparator throws {@link ArrayIndexOutOfBoundsException}
     * when the from index is negative.
     */
    @Test
    void sort_whenComparatorFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createDateArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sort(array, -1, range.toIndex(), Comparator.naturalOrder()));
    }

    /**
     * Checks that sort on an array with a comparator throws {@link ArrayIndexOutOfBoundsException}
     * when the to index is greater than the array length.
     */
    @Test
    void sort_whenComparatorToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createDateArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sort(array, range.fromIndex(), range.length() + 1, Comparator.naturalOrder()));
    }

    /**
     * Checks that sortWithIndices on an array with a comparator throws {@link IllegalArgumentException}
     * when the from index is greater than the to index.
     */
    @Test
    void sortWithIndices_whenComparatorFromIndexGreaterThanToIndex_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createDateArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Date>();

        assertThrows(IllegalArgumentException.class,
                () -> sorter.sortWithIndices(array, range.toIndex(), range.fromIndex(), Date::compareTo));
    }

    /**
     * Checks that sortWithIndices on an array with a comparator throws {@link ArrayIndexOutOfBoundsException}
     * when the from index is negative.
     */
    @Test
    void sortWithIndices_whenComparatorFromIndexNegative_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createDateArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, -1, range.toIndex(), Date::compareTo));
    }

    /**
     * Checks that sortWithIndices on an array with a comparator throws {@link ArrayIndexOutOfBoundsException}
     * when the to index is greater than the array length.
     */
    @Test
    void sortWithIndices_whenComparatorToIndexGreaterThanLength_throwsArrayIndexOutOfBoundsException() {
        final var randomizer = new UniformRandomizer();
        final var range = randomRange(randomizer);
        final var array = createDateArray(randomizer, range.length());
        final var sorter = new HeapsortSorter<Date>();

        assertThrows(ArrayIndexOutOfBoundsException.class,
                () -> sorter.sortWithIndices(array, range.fromIndex(), range.length() + 1, Date::compareTo));
    }

    /**
     * Checks that the sorting method of a heapsort sorter is the heapsort sorting method.
     */
    @Test
    void getMethod_whenCalled_returnsHeapsortSortingMethod() {
        final var sorter = new HeapsortSorter<>();

        assertEquals(SortingMethod.HEAPSORT_SORTING_METHOD, sorter.getMethod());
    }

    /**
     * Generates a random array length together with a random valid range inside such length.
     *
     * @param randomizer randomizer used to generate random values.
     * @return random array length and range.
     */
    private static Range randomRange(final UniformRandomizer randomizer) {
        final var length = randomizer.nextInt(MIN_LENGTH, MAX_LENGTH);
        final var fromIndex = randomizer.nextInt(0, length - 2);
        final var toIndex = randomizer.nextInt(fromIndex + 1, length);
        return new Range(length, fromIndex, toIndex);
    }

    /**
     * Creates an array of random double values.
     *
     * @param randomizer randomizer used to generate random values.
     * @param length     length of the array.
     * @return array of random values.
     */
    private static double[] createDoubleArray(final UniformRandomizer randomizer, final int length) {
        final var array = new double[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextDouble(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }

    /**
     * Creates an array of random float values.
     *
     * @param randomizer randomizer used to generate random values.
     * @param length     length of the array.
     * @return array of random values.
     */
    private static float[] createFloatArray(final UniformRandomizer randomizer, final int length) {
        final var array = new float[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextFloat((float) MIN_VALUE, (float) MAX_VALUE);
        }
        return array;
    }

    /**
     * Creates an array of random int values.
     *
     * @param randomizer randomizer used to generate random values.
     * @param length     length of the array.
     * @return array of random values.
     */
    private static int[] createIntArray(final UniformRandomizer randomizer, final int length) {
        final var array = new int[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextInt(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }

    /**
     * Creates an array of random long values.
     *
     * @param randomizer randomizer used to generate random values.
     * @param length     length of the array.
     * @return array of random values.
     */
    private static long[] createLongArray(final UniformRandomizer randomizer, final int length) {
        final var array = new long[length];
        for (var i = 0; i < length; i++) {
            array[i] = randomizer.nextLong(MIN_VALUE, MAX_VALUE);
        }
        return array;
    }

    /**
     * Creates an array of random dates.
     *
     * @param randomizer randomizer used to generate random values.
     * @param length     length of the array.
     * @return array of random dates.
     */
    private static Date[] createDateArray(final UniformRandomizer randomizer, final int length) {
        final var array = new Date[length];
        for (var i = 0; i < length; i++) {
            array[i] = new Date(randomizer.nextLong(MIN_VALUE, MAX_VALUE));
        }
        return array;
    }

    /**
     * Random array length and a valid range inside it.
     *
     * @param length    array length.
     * @param fromIndex inclusive start of the range.
     * @param toIndex   exclusive end of the range.
     */
    private record Range(int length, int fromIndex, int toIndex) {
    }
}
