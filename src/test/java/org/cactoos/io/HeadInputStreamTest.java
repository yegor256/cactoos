/*
 * SPDX-FileCopyrightText: Copyright (c) 2017-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package org.cactoos.io;

import java.io.ByteArrayInputStream;
import org.cactoos.text.TextOf;
import org.hamcrest.MatcherAssert;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.HasContent;
import org.llorllale.cactoos.matchers.IsText;
import org.llorllale.cactoos.matchers.Throws;

/**
 * Test cases for {@link HeadInputStream}.
 *
 * @since 0.31
 */
@SuppressWarnings("PMD.UnnecessaryLocalRule")
final class HeadInputStreamTest {

    @Test
    void skipsLessThanTotal() throws Exception {
        try (
            HeadInputStream stream = new HeadInputStream(
                new InputOf("testSkippingLessThanTotal").stream(),
                5
            )
        ) {
            MatcherAssert.assertThat(
                "Incorrect number of bytes skipped",
                stream.skip(3L),
                new IsEqual<>(3L)
            );
        }
    }

    @Test
    void readsHeadAfterSkip() throws Exception {
        try (
            HeadInputStream stream = new HeadInputStream(
                new InputOf("testSkippingLessThanTotal").stream(),
                5
            )
        ) {
            final long skipped = stream.skip(3L);
            MatcherAssert.assertThat(
                String.format(
                    "Incorrect head after skipping %d bytes",
                    skipped
                ),
                new InputOf(stream),
                new HasContent("tS")
            );
        }
    }

    @Test
    void skipsMoreThanTotal() throws Exception {
        try (
            HeadInputStream stream = new HeadInputStream(
                new InputOf("testSkippingMoreThanTotal").stream(),
                5
            )
        ) {
            MatcherAssert.assertThat(
                "Incorrect number of bytes skipped",
                stream.skip(7L),
                new IsEqual<>(5L)
            );
        }
    }

    @Test
    void readsEmptyAfterSkipMoreThanTotal() throws Exception {
        try (
            HeadInputStream stream = new HeadInputStream(
                new InputOf("testSkippingMoreThanTotal").stream(),
                5
            )
        ) {
            final long skipped = stream.skip(7L);
            MatcherAssert.assertThat(
                String.format(
                    "The result text wasn't empty after skipping %d bytes",
                    skipped
                ),
                new TextOf(new TextOf(stream).asString()),
                new IsText("")
            );
        }
    }

    @Test
    void skipsBeforeReset() throws Exception {
        try (
            HeadInputStream stream = new HeadInputStream(
                new InputOf("testResetting").stream(),
                5
            )
        ) {
            MatcherAssert.assertThat(
                "Incorrect number of bytes skipped",
                stream.skip(7L),
                new IsEqual<>(5L)
            );
        }
    }

    @Test
    void resetRestoresStream() throws Exception {
        try (
            HeadInputStream stream = new HeadInputStream(
                new InputOf("testResetting").stream(),
                5
            )
        ) {
            final long skipped = stream.skip(7L);
            stream.reset();
            MatcherAssert.assertThat(
                String.format(
                    "Reset didn't change the state after skipping %d bytes",
                    skipped
                ),
                new InputOf(stream),
                new HasContent("testR")
            );
        }
    }

    @Test
    void countsAvailableBytesLessThanTotal() throws Exception {
        try (
            HeadInputStream stream = new HeadInputStream(
                new InputOf("testAvailableLessThanTotal").stream(),
                5
            )
        ) {
            MatcherAssert.assertThat(
                "must count available bytes",
                stream.available(),
                new IsEqual<>(5)
            );
        }
    }

    @Test
    void readsOnlyHeadAfterResetToNonZeroMark() throws Exception {
        try (
            HeadInputStream stream = new HeadInputStream(
                new ByteArrayInputStream(new byte[] {'a', 'b', 'c', 'd', 'e'}),
                3
            )
        ) {
            stream.read();
            stream.mark(10);
            stream.read();
            stream.reset();
            MatcherAssert.assertThat(
                "reads after reset must replay the marked head and stop at its end",
                new InputOf(stream),
                new HasContent("bc")
            );
        }
    }

    @Test
    void skipsOnlyRestOfHeadWhenSkipCountOverflows() throws Exception {
        try (
            HeadInputStream stream = new HeadInputStream(
                new ByteArrayInputStream(new byte[] {11, 23, 37, 41, 59}),
                3
            )
        ) {
            stream.read();
            MatcherAssert.assertThat(
                "Must skip only the rest of the head, even for Long.MAX_VALUE",
                stream.skip(Long.MAX_VALUE),
                new IsEqual<>(2L)
            );
        }
    }

    @Test
    void leavesBytesAfterHeadWhenSkipCountOverflows() throws Exception {
        final ByteArrayInputStream origin = new ByteArrayInputStream(
            new byte[] {11, 23, 37, 41, 59}
        );
        try (HeadInputStream stream = new HeadInputStream(origin, 3)) {
            stream.read();
            final long skipped = stream.skip(Long.MAX_VALUE);
            MatcherAssert.assertThat(
                String.format(
                    "Must not consume bytes beyond the head after skipping %d bytes",
                    skipped
                ),
                origin.read(),
                new IsEqual<>(41)
            );
        }
    }

    @Test
    void readsEmptyBufferAtLimit() throws Exception {
        try (
            HeadInputStream stream = new HeadInputStream(
                new ByteArrayInputStream(new byte[] {11, 23}), 1
            )
        ) {
            stream.read();
            MatcherAssert.assertThat(
                "Empty read must return zero after the head is exhausted",
                stream.read(new byte[] {}),
                new IsEqual<>(0)
            );
        }
    }

    @Test
    void readsEmptyRangeInEmptyHead() throws Exception {
        try (
            HeadInputStream stream = new HeadInputStream(
                new ByteArrayInputStream(new byte[] {37}), 0
            )
        ) {
            MatcherAssert.assertThat(
                "Empty range at the end of the buffer must return zero",
                stream.read(new byte[2], 2, 0),
                new IsEqual<>(0)
            );
        }
    }

    @Test
    void rejectsInvalidRangeAtLimit() throws Exception {
        try (
            HeadInputStream stream = new HeadInputStream(
                new ByteArrayInputStream(new byte[] {41}), 0
            )
        ) {
            MatcherAssert.assertThat(
                "Invalid range must not return EOF",
                () -> stream.read(new byte[1], 2, 0),
                new Throws<>(IndexOutOfBoundsException.class)
            );
        }
    }

    @Test
    void rejectsRangeBeforeClippingToHead() throws Exception {
        try (
            HeadInputStream stream = new HeadInputStream(
                new ByteArrayInputStream(new byte[] {59, 61}), 1
            )
        ) {
            MatcherAssert.assertThat(
                "The head limit must not hide an invalid range",
                () -> stream.read(new byte[1], 0, 2),
                new Throws<>(IndexOutOfBoundsException.class)
            );
        }
    }

    @Test
    void rejectsNullBufferAtLimit() throws Exception {
        try (
            HeadInputStream stream = new HeadInputStream(
                new ByteArrayInputStream(new byte[] {67}), 0
            )
        ) {
            MatcherAssert.assertThat(
                "Null buffer must not return EOF",
                () -> stream.read(null, 0, 0),
                new Throws<>(NullPointerException.class)
            );
        }
    }
}
