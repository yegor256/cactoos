/*
 * SPDX-FileCopyrightText: Copyright (c) 2017-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package org.cactoos.io;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.cactoos.text.TextOf;
import org.hamcrest.MatcherAssert;
import org.hamcrest.core.AllOf;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Throws;

/**
 * Test case for {@link TeeOutputStream}.
 *
 * @since 0.16
 */
@SuppressWarnings("PMD.CloseInlineResourceRule")
final class TeeOutputStreamTest {

    @Test
    @SuppressWarnings("unchecked")
    void copiesContentByteByByte() throws Exception {
        final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        final ByteArrayOutputStream copy = new ByteArrayOutputStream();
        final String content = "Hello, товарищ!";
        MatcherAssert.assertThat(
            "Must copy OutputStream to OutputStream byte by byte",
            new TextOf(
                new ReaderOf(
                    new TeeInputStream(
                        new ByteArrayInputStream(
                            content.getBytes(StandardCharsets.UTF_8)
                        ),
                        new TeeOutputStream(baos, copy)
                    )
                )
            ).asString(),
            new AllOf<>(
                new IsEqual<>(content),
                new IsEqual<>(
                    new String(baos.toByteArray(), StandardCharsets.UTF_8)
                ),
                new IsEqual<>(
                    new String(copy.toByteArray(), StandardCharsets.UTF_8)
                )
            )
        );
    }

    @Test
    void propagatesTargetFailureWhenBothClosesFail() {
        MatcherAssert.assertThat(
            "Must propagate the close failure of the target, not of the copy",
            () -> {
                new TeeOutputStream(
                    TeeOutputStreamTest.failingOnClose("target close failed"),
                    TeeOutputStreamTest.failingOnClose("copy close failed")
                ).close();
                return true;
            },
            new Throws<>("target close failed", IOException.class)
        );
    }

    @Test
    void suppressesCopyFailureWhenBothClosesFail() {
        MatcherAssert.assertThat(
            "Must attach the close failure of the copy as suppressed",
            TeeOutputStreamTest.suppressedOnClose(
                new TeeOutputStream(
                    TeeOutputStreamTest.failingOnClose("target failed"),
                    TeeOutputStreamTest.failingOnClose("copy failed")
                )
            ),
            new IsEqual<>(Collections.singletonList("copy failed"))
        );
    }

    private static List<String> suppressedOnClose(final OutputStream stream) {
        final List<String> messages = new ArrayList<>(1);
        try {
            stream.close();
        } catch (final IOException ex) {
            for (final Throwable suppressed : ex.getSuppressed()) {
                messages.add(suppressed.getMessage());
            }
        }
        return messages;
    }

    private static OutputStream failingOnClose(final String message) {
        return new ByteArrayOutputStream() {
            @Override
            public void close() throws IOException {
                throw new IOException(message);
            }
        };
    }
}
