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
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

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
        Assertions.assertEquals("A?", writer.toString(), "Close must replace the incomplete byte");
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
        Assertions.assertEquals(
            "A", writer.toString(), "Ignore policy must preserve only complete input"
        );
    }

    @Test
    void reportsIncompleteTrailingSequenceOnClose() throws IOException {
        try (
            OutputStream stream = new OutputStreamTo(new StringWriter(), StandardCharsets.UTF_8, 16)
        ) {
            stream.write(new byte[] {65, (byte) 0xC3});
            Assertions.assertThrows(
                MalformedInputException.class, stream::close, "Close must report malformed input"
            );
        }
    }

    @Test
    void decodesCompleteSequenceAcrossWrites() throws IOException {
        final StringWriter writer = new StringWriter();
        try (OutputStream stream = new OutputStreamTo(writer, StandardCharsets.UTF_8, 2)) {
            stream.write(new byte[] {65, (byte) 0xC3});
            stream.write(0xA9);
        }
        Assertions.assertEquals(
            "Aé", writer.toString(), "A split but complete character must decode"
        );
    }

    @Test
    void doesNotReplayPrefixAfterMalformedWrite() throws IOException {
        final StringWriter writer = new StringWriter();
        try (OutputStream stream = new OutputStreamTo(writer, StandardCharsets.UTF_8, 16)) {
            stream.write(66);
            Assertions.assertThrows(
                MalformedInputException.class,
                () -> stream.write(new byte[] {65, (byte) 0xFF}),
                "Writing malformed input must fail"
            );
        }
        Assertions.assertEquals("B", writer.toString(), "Closing must not replay failed input");
    }

    @Test
    void rejectsWritesAfterClose() throws IOException {
        final StringWriter writer = new StringWriter();
        final OutputStream stream = new OutputStreamTo(writer, StandardCharsets.UTF_8, 16);
        stream.close();
        Assertions.assertThrows(
            IOException.class, () -> stream.write(65), "Writing after close must fail"
        );
    }
}
