/*
 * SPDX-FileCopyrightText: Copyright (c) 2017-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package org.cactoos.io;

import java.io.IOException;
import java.io.OutputStream;
import java.io.StringWriter;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.hamcrest.MatcherAssert;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Throws;

/**
 * Test case for closing {@link OutputStreamTo} with pending decoder input.
 *
 * @since 1.0
 */
final class OutputStreamToCloseTest {

    @Test
    void replacesIncompleteTrailingSequenceOnClose() throws IOException {
        final StringWriter writer = new StringWriter();
        try (
            OutputStream stream = new OutputStreamTo(
                writer,
                StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPLACE).replaceWith("?"),
                16
            )
        ) {
            stream.write(new byte[] {65, (byte) 0xC3});
        }
        MatcherAssert.assertThat(
            "Close must replace the incomplete byte", writer.toString(), new IsEqual<>("A?")
        );
    }

    @Test
    void replacesIncompleteSequenceAfterGrowingTinyBuffer() throws IOException {
        final StringWriter writer = new StringWriter();
        try (
            OutputStream stream = new OutputStreamTo(
                writer, StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPLACE).replaceWith("?"),
                1
            )
        ) {
            stream.write(65);
            stream.write(0xF0);
            stream.write(0x9D);
        }
        MatcherAssert.assertThat(
            "Close must handle incomplete input after buffer growth",
            writer.toString(),
            new IsEqual<>("A?")
        );
    }

    @Test
    void ignoresIncompleteTrailingSequenceWhenRequested() throws IOException {
        final StringWriter writer = new StringWriter();
        try (
            OutputStream stream = new OutputStreamTo(
                writer,
                StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.IGNORE),
                16
            )
        ) {
            stream.write(new byte[] {65, (byte) 0xC3});
        }
        MatcherAssert.assertThat(
            "Ignore policy must preserve only complete input", writer.toString(), new IsEqual<>("A")
        );
    }

    @Test
    void reportsIncompleteTrailingSequenceOnClose() throws IOException {
        MatcherAssert.assertThat(
            "Close must report malformed input",
            () -> {
                try (
                    OutputStream stream = new OutputStreamTo(
                        new StringWriter(), StandardCharsets.UTF_8, 16
                    )
                ) {
                    stream.write(new byte[] {65, (byte) 0xC3});
                }
                return true;
            }, new Throws<>(MalformedInputException.class)
        );
    }

    @Test
    void decodesCompleteSequenceAcrossWrites() throws IOException {
        final StringWriter writer = new StringWriter();
        try (OutputStream stream = new OutputStreamTo(writer, StandardCharsets.UTF_8, 2)) {
            stream.write(new byte[] {65, (byte) 0xC3});
            stream.write(0xA9);
        }
        MatcherAssert.assertThat(
            "A split but complete character must decode", writer.toString(), new IsEqual<>("Aé")
        );
    }

    @Test
    void doesNotReplayPrefixAfterMalformedWrite() throws IOException {
        final StringWriter writer = new StringWriter();
        try (OutputStream stream = new OutputStreamTo(writer, StandardCharsets.UTF_8, 16)) {
            stream.write(66);
            stream.write(new byte[] {65, (byte) 0xFF});
            throw new AssertionError("Writing malformed input must fail");
        } catch (final MalformedInputException err) {
            MatcherAssert.assertThat(
                "Closing must not replay failed input or fail again",
                List.of(writer.toString(), err.getSuppressed().length),
                new IsEqual<>(List.of("B", 0))
            );
        }
    }

    @Test
    void rejectsWritesAfterClose() throws IOException {
        final OutputStream stream = new OutputStreamTo(
            new StringWriter(), StandardCharsets.UTF_8, 16
        );
        stream.close();
        MatcherAssert.assertThat(
            "Writing after close must fail",
            () -> {
                stream.write(65);
                return true;
            }, new Throws<>(IOException.class)
        );
    }
}
