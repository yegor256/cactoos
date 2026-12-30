/*
 * SPDX-FileCopyrightText: Copyright (c) 2017-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package org.cactoos.io;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;
import org.cactoos.iterable.Joined;
import org.cactoos.list.ListOf;
import org.cactoos.scalar.LengthOf;
import org.cactoos.text.TextOf;
import org.hamcrest.MatcherAssert;
import org.hamcrest.collection.IsIterableContainingInOrder;
import org.hamcrest.core.AllOf;
import org.hamcrest.core.IsEqual;
import org.hamcrest.core.IsSame;
import org.junit.jupiter.api.Test;

/**
 * Test case for {@link TeeInputStream}.
 *
 * @since 0.1
 */
@SuppressWarnings("PMD.CloseInlineResourceRule")
final class TeeInputStreamTest {

    @Test
    @SuppressWarnings("unchecked")
    void copiesContentByteByByte() throws Exception {
        final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        final String content = "Hello, товарищ!";
        MatcherAssert.assertThat(
            "Must copy InputStream to OutputStream byte by byte",
            new TextOf(
                new ReaderOf(
                    new TeeInputStream(
                        new ByteArrayInputStream(
                            content.getBytes(StandardCharsets.UTF_8)
                        ), baos
                    )
                )
            ).asString(),
            new AllOf<>(
                new IsEqual<>(content),
                new IsEqual<>(
                    new String(baos.toByteArray(), StandardCharsets.UTF_8)
                )
            )
        );
    }

    @Test
    void leftInputClosed() throws Exception {
        try (StringWriterMock write = new TeeInputStreamTest.StringWriterMock()) {
            new LengthOf(
                new TeeInput(
                    "foo",
                    new OutputTo(write)
                )
            ).value();
            MatcherAssert.assertThat(
                "Must use output after usage from TeeInput",
                write.isClosed(),
                new IsEqual<>(true)
            );
        }
    }

    @Test
    void closesDestinationWhenSourceCloseFails() {
        final AtomicBoolean closed = new AtomicBoolean();
        try {
            new TeeInputStream(
                new ByteArrayInputStream(new byte[0]) {
                    @Override
                    public void close() throws IOException {
                        throw new IOException("source");
                    }
                },
                new ByteArrayOutputStream() {
                    @Override
                    public void close() {
                        closed.set(true);
                    }
                }
            ).close();
            throw new AssertionError("Source close failure must be reported");
        } catch (final IOException err) {
            MatcherAssert.assertThat(
                "The output must close even when the input cannot close",
                closed.get(), new IsEqual<>(true)
            );
        }
    }

    @Test
    void retainsBothCloseFailures() {
        final IOException source = new IOException("source");
        final IOException destination = new IOException("destination");
        try {
            new TeeInputStream(
                new ByteArrayInputStream(new byte[0]) {
                    @Override
                    public void close() throws IOException {
                        throw source;
                    }
                },
                new ByteArrayOutputStream() {
                    @Override
                    public void close() throws IOException {
                        throw destination;
                    }
                }
            ).close();
            throw new AssertionError("Both close failures must be recorded");
        } catch (final IOException err) {
            MatcherAssert.assertThat(
                "The source must be primary, with only the destination suppressed",
                new Joined<Throwable>(
                    err, new ListOf<>(err.getSuppressed())
                ),
                new IsIterableContainingInOrder<Throwable>(
                    new ListOf<>(
                        new IsSame<>(source),
                        new IsSame<>(destination)
                    )
                )
            );
        }
    }

    @Test
    void retainsSharedCloseFailure() {
        final IOException failure = new IOException("shared");
        final AtomicBoolean closed = new AtomicBoolean();
        try {
            new TeeInputStream(
                new ByteArrayInputStream(new byte[0]) {
                    @Override
                    public void close() throws IOException {
                        throw failure;
                    }
                },
                new ByteArrayOutputStream() {
                    @Override
                    public void close() throws IOException {
                        closed.set(true);
                        throw failure;
                    }
                }
            ).close();
            throw new AssertionError("Shared close failure must be reported");
        } catch (final IOException err) {
            MatcherAssert.assertThat(
                "The output must close and the shared failure must not suppress itself",
                new ListOf<Object>(closed.get(), err, err.getSuppressed().length),
                new IsIterableContainingInOrder<Object>(
                    new ListOf<>(
                        new IsEqual<>(true),
                        new IsSame<>(failure),
                        new IsEqual<>(0)
                    )
                )
            );
        }
    }

    /**
     * Mock object around StringWriter for checking closing state.
     *
     * @since 0.1
     */
    private static final class StringWriterMock extends StringWriter {

        /**
         * Closing state.
         */
        private final AtomicBoolean closed = new AtomicBoolean(false);

        @Override
        public void close() {
            this.closed.set(true);
        }

        boolean isClosed() {
            return this.closed.get();
        }
    }
}
