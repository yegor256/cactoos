/*
 * SPDX-FileCopyrightText: Copyright (c) 2017-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package org.cactoos.io;

import java.io.IOException;
import java.io.OutputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import org.hamcrest.MatcherAssert;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Throws;

/**
 * Test case for invalid write ranges in {@link OutputStreamTo}.
 *
 * @since 1.0
 */
final class OutputStreamToRangeTest {

    @Test
    void rejectsOversizedRangeBeforeWriting() throws IOException {
        MatcherAssert.assertThat(
            "Invalid range must not write a partial prefix",
            OutputStreamToRangeTest.rejected(0, 3),
            new IsEqual<>("")
        );
    }

    @Test
    void rejectsNegativeLength() throws IOException {
        MatcherAssert.assertThat(
            "Negative length must not be accepted",
            OutputStreamToRangeTest.rejected(0, -1),
            new IsEqual<>("")
        );
    }

    @Test
    void rejectsNegativeOffsetWithZeroLength() throws IOException {
        MatcherAssert.assertThat(
            "Negative offset must be rejected even with zero length",
            OutputStreamToRangeTest.rejected(-1, 0),
            new IsEqual<>("")
        );
    }

    @Test
    void rejectsOffsetBeyondEndWithZeroLength() throws IOException {
        MatcherAssert.assertThat(
            "Offset beyond the array must not be accepted",
            OutputStreamToRangeTest.rejected(3, 0),
            new IsEqual<>("")
        );
    }

    @Test
    void writesValidSubrangeAcrossBuffers() throws IOException {
        final StringWriter writer = new StringWriter();
        try (OutputStream stream = new OutputStreamTo(writer, StandardCharsets.UTF_8, 2)) {
            stream.write(new byte[] {65, 66, 67, 68, 69}, 1, 3);
            stream.write(new byte[] {65, 66}, 2, 0);
        }
        MatcherAssert.assertThat(
            "The valid subrange must be written",
            writer.toString(),
            new IsEqual<>("BCD")
        );
    }

    private static String rejected(final int offset, final int length) throws IOException {
        final StringWriter writer = new StringWriter();
        try (OutputStream stream = new OutputStreamTo(writer, StandardCharsets.UTF_8, 2)) {
            MatcherAssert.assertThat(
                "The complete invalid range must be rejected",
                () -> {
                    stream.write(new byte[] {65, 66}, offset, length);
                    return true;
                },
                new Throws<>(IndexOutOfBoundsException.class)
            );
        }
        return writer.toString();
    }
}
