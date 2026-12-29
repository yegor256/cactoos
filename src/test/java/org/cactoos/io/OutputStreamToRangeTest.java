/*
 * SPDX-FileCopyrightText: Copyright (c) 2017-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package org.cactoos.io;

import java.io.IOException;
import java.io.OutputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Test case for invalid write ranges in {@link OutputStreamTo}.
 *
 * @since 1.0
 */
final class OutputStreamToRangeTest {

    @Test
    void rejectsOversizedRangeBeforeWriting() throws IOException {
        Assertions.assertEquals(
            "",
            OutputStreamToRangeTest.rejected(0, 3),
            "Invalid range must not write a partial prefix"
        );
    }

    @Test
    void rejectsNegativeLength() throws IOException {
        Assertions.assertEquals(
            "",
            OutputStreamToRangeTest.rejected(0, -1),
            "Negative length must not be accepted"
        );
    }

    @Test
    void rejectsNegativeOffsetWithZeroLength() throws IOException {
        Assertions.assertEquals(
            "",
            OutputStreamToRangeTest.rejected(-1, 0),
            "Negative offset must be rejected even with zero length"
        );
    }

    @Test
    void rejectsOffsetBeyondEndWithZeroLength() throws IOException {
        Assertions.assertEquals(
            "",
            OutputStreamToRangeTest.rejected(3, 0),
            "Offset beyond the array must not be accepted"
        );
    }

    @Test
    void writesValidSubrangeAcrossBuffers() throws IOException {
        final StringWriter writer = new StringWriter();
        try (OutputStream stream = new OutputStreamTo(writer, StandardCharsets.UTF_8, 2)) {
            stream.write(new byte[] {65, 66, 67, 68, 69}, 1, 3);
            stream.write(new byte[] {65, 66}, 2, 0);
        }
        Assertions.assertEquals("BCD", writer.toString(), "The valid subrange must be written");
    }

    /**
     * Try to write an invalid range.
     * @param offset Starting offset
     * @param length Requested byte count
     * @return Contents of the writer
     * @throws IOException If I/O fails
     */
    private static String rejected(final int offset, final int length) throws IOException {
        final StringWriter writer = new StringWriter();
        try (OutputStream stream = new OutputStreamTo(writer, StandardCharsets.UTF_8, 2)) {
            Assertions.assertThrows(
                IndexOutOfBoundsException.class,
                () -> stream.write(new byte[] {65, 66}, offset, length),
                "The complete invalid range must be rejected"
            );
        }
        return writer.toString();
    }
}
