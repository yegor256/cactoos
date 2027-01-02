/*
 * SPDX-FileCopyrightText: Copyright (c) 2017-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package org.cactoos.iterator;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.cactoos.list.ListOf;
import org.hamcrest.MatcherAssert;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.HasValues;

/**
 * Test of range implementation.
 *
 * @since 1.0
 */
@SuppressWarnings("PMD.UnnecessaryLocalRule")
final class RangeOfTest {

    @Test
    void generatesIntegerRange() {
        MatcherAssert.assertThat(
            "Must generate a range of integers",
            new ListOf<>(
                new RangeOf<>(1, 5, value -> value + 1)
            ),
            new HasValues<>(1, 2, 3, 4, 5)
        );
    }

    @Test
    void generatesIntegerFibonacciRange() {
        final AtomicReference<Integer> last = new AtomicReference<>(0);
        MatcherAssert.assertThat(
            "Must generate a range of fibonacci integers",
            new ListOf<>(
                new RangeOf<>(
                    1,
                    100,
                    input -> {
                        final int next = last.get() + input;
                        last.set(input);
                        return next;
                    }
                )
            ),
            new HasValues<>(1, 1, 2, 3, 5, 8, 13, 21, 34, 55, 89)
        );
    }

    @Test
    void generatesLongRange() {
        MatcherAssert.assertThat(
            "Must generate a range of long",
            new ListOf<>(
                new RangeOf<>(1L, 5L, value -> value + 1L)
            ),
            new HasValues<>(1L, 2L, 3L, 4L, 5L)
        );
    }

    @Test
    void generatesCharacterRange() {
        MatcherAssert.assertThat(
            "Must generate a range of characters.",
            new ListOf<>(
                new RangeOf<>('a', 'c', value -> (char) (value + 1))
            ),
            new HasValues<>('a', 'b', 'c')
        );
    }

    @Test
    void generatesLocalDateRange() {
        MatcherAssert.assertThat(
            "Must generate a range of local dates.",
            new ListOf<>(
                new RangeOf<>(
                    LocalDate.of(2017, 1, 1),
                    LocalDate.of(2017, 1, 3),
                    value -> value.plus(1L, ChronoUnit.DAYS)
                )
            ),
            new HasValues<>(
                LocalDate.of(2017, 1, 1),
                LocalDate.of(2017, 1, 2),
                LocalDate.of(2017, 1, 3)
            )
        );
    }

    @Test
    void stopsAfterTheLargestValueOfItsType() {
        final RangeOf<Integer> range = new RangeOf<>(
            Integer.MAX_VALUE, Integer.MAX_VALUE, value -> value + 1
        );
        range.next();
        MatcherAssert.assertThat(
            "Must not continue after the inclusive upper bound",
            range.hasNext(),
            new IsEqual<>(false)
        );
    }
}
