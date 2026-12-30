/*
 * SPDX-FileCopyrightText: Copyright (c) 2017-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package org.cactoos.bytes;

import java.io.StringReader;
import org.cactoos.text.TextOf;
import org.hamcrest.MatcherAssert;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.llorllale.cactoos.matchers.IsText;
import org.llorllale.cactoos.matchers.IsTrue;
import org.llorllale.cactoos.matchers.Throws;

/**
 * Test case for {@link ReaderAsBytes}.
 *
 * @since 0.12
 */
@SuppressWarnings("PMD.CloseInlineResourceRule")
final class ReaderAsBytesTest {

    @Test
    void readsString() {
        final String source = "hello, друг!";
        MatcherAssert.assertThat(
            "Must read string through a reader",
            new TextOf(
                new ReaderAsBytes(
                    new StringReader(source)
                )
            ),
            new IsText(source)
        );
    }

    @Test
    void readsAndClosesReader() throws Exception {
        final EmptyClosableReader reader = new EmptyClosableReader();
        new ReaderAsBytes(reader).asBytes();
        MatcherAssert.assertThat(
            "Must close the reader after reading it",
            reader.isClosed(),
            new IsTrue()
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -7})
    void rejectsNonpositiveBufferSize(final int size) {
        MatcherAssert.assertThat(
            "Cannot reject a nonpositive buffer size before reading",
            () -> new ReaderAsBytes(
                new StringReader("data") {
                    @Override
                    public int read(final char[] buffer, final int offset, final int length) {
                        throw new IllegalStateException("Unexpected reader access");
                    }
                },
                size
            ).asBytes(),
            new Throws<>(IllegalArgumentException.class)
        );
    }
}
