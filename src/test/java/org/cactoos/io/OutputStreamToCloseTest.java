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
            MatcherAssert.assertThat(
                "Writing malformed input must fail",
                () -> {
                    stream.write(new byte[] {65, (byte) 0xFF});
                    return true;
                },
                new Throws<>(MalformedInputException.class)
            );
        }
        MatcherAssert.assertThat(
            "Closing must not replay failed input", writer.toString(), new IsEqual<>("B")
        );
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
