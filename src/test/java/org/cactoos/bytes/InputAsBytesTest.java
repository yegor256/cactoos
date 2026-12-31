/*
 * SPDX-FileCopyrightText: Copyright (c) 2017-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package org.cactoos.bytes;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.cactoos.io.InputOf;
import org.cactoos.io.SlowInputStream;
import org.cactoos.iterable.Endless;
import org.cactoos.iterable.HeadOf;
import org.cactoos.text.TextOf;
import org.hamcrest.MatcherAssert;
import org.hamcrest.core.AllOf;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.llorllale.cactoos.matchers.EndsWith;
import org.llorllale.cactoos.matchers.StartsWith;
import org.llorllale.cactoos.matchers.Throws;

/**
 * Test case for {@link InputAsBytes}.
 *
 * @since 0.1
 */
@SuppressWarnings("unchecked")
final class InputAsBytesTest {

    @Test
    void readsLargeInMemoryContent() throws Exception {
        final int multiplier = 5_000;
        final String body = "1234567890";
        MatcherAssert.assertThat(
            "must read large content from in-memory Input",
            new InputAsBytes(
                new InputOf(
                    String.join(
                        "",
                        new HeadOf<>(
                            multiplier, new Endless<>(body)
                        )
                    )
                )
            ).asBytes().length,
            new IsEqual<>(body.length() * multiplier)
        );
    }

    @Test
    void readsLargeContent() throws Exception {
        final int size = 100_000;
        try (InputStream slow = new SlowInputStream(size)) {
            MatcherAssert.assertThat(
                "must read large content from Input",
                new InputAsBytes(
                    new InputOf(slow)
                ).asBytes().length,
                new IsEqual<>(size)
            );
        }
    }

    @Test
    void readsInputIntoBytes() {
        MatcherAssert.assertThat(
            "must read bytes from Input",
            new TextOf(
                new InputAsBytes(
                    new InputOf(
                        new BytesOf(
                            new TextOf("Hello, друг!")
                        )
                    )
                ),
                StandardCharsets.UTF_8
            ),
            new AllOf<>(
                new StartsWith("Hello, "),
                new EndsWith("друг!")
            )
        );
    }

    @Test
    void readsInputIntoBytesWithSmallBuffer() {
        MatcherAssert.assertThat(
            "must read bytes from Input with a small reading buffer",
            new TextOf(
                new InputAsBytes(
                    new InputOf(
                        new BytesOf(
                            new TextOf("Hello, товарищ!")
                        )
                    ),
                    2
                ),
                StandardCharsets.UTF_8
            ),
            new AllOf<>(
                new StartsWith("Hello,"),
                new EndsWith("товарищ!")
            )
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -3})
    void rejectsNonpositiveBufferSize(final int size) {
        MatcherAssert.assertThat(
            "Cannot reject a nonpositive buffer size before opening the input",
            () -> new InputAsBytes(
                () -> {
                    throw new IllegalStateException("Unexpected input opening");
                },
                size
            ).asBytes(),
            new Throws<>(IllegalArgumentException.class)
        );
    }
}
