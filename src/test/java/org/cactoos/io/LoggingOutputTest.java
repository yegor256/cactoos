/*
 * SPDX-FileCopyrightText: Copyright (c) 2017-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package org.cactoos.io;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.cactoos.bytes.BytesOf;
import org.cactoos.scalar.LengthOf;
import org.hamcrest.MatcherAssert;
import org.hamcrest.core.AllOf;
import org.hamcrest.core.IsNot;
import org.hamcrest.core.StringContains;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test case for {@link LoggingOutput}.
 *
 * @since 0.29
 */
@SuppressWarnings("PMD.UnnecessaryLocalRule")
final class LoggingOutputTest {

    @Test
    void logWriteZero() throws Exception {
        final Logger logger = new FakeLogger();
        new LengthOf(
            new TeeInput(
                new InputOf(""),
                new LoggingOutput(
                    ByteArrayOutputStream::new,
                    "memory",
                    logger
                )
            )
        ).value();
        MatcherAssert.assertThat(
            "Must log write zero byte written to memory",
            logger.toString(),
            new StringContains("Written 0 byte(s) to memory in ")
        );
    }

    @Test
    void logWriteOneByte() throws Exception {
        final Logger logger = new FakeLogger();
        try (
            OutputStream out = new LoggingOutput(
                ByteArrayOutputStream::new,
                "memory",
                logger
            ).stream()
        ) {
            out.write(new BytesOf("a").asBytes());
        }
        MatcherAssert.assertThat(
            "Must log one byte written to memory",
            logger.toString(),
            new StringContains("Written 1 byte(s) to memory in")
        );
    }

    @Test
    void logWriteText() throws Exception {
        final Logger logger = new FakeLogger();
        try (
            OutputStream out = new LoggingOutput(
                ByteArrayOutputStream::new,
                "memory",
                logger
            ).stream()
        ) {
            out.write(new BytesOf("Hello, товарищ!").asBytes());
        }
        MatcherAssert.assertThat(
            "Must log 22 bytes written to memory",
            logger.toString(),
            new StringContains("Written 22 byte(s) to memory in")
        );
    }

    @Test
    @SuppressWarnings("unchecked")
    void logWriteToLargeTextFile(@TempDir final Path wdir) throws Exception {
        final Logger logger = new FakeLogger();
        final Path temp = wdir.resolve("ccts-1");
        final Path path = temp.resolve("x/y/z/file.txt");
        try (
            OutputStream output = new LoggingOutput(
                new OutputTo(path),
                "text file",
                logger
            ).stream()
        ) {
            new LengthOf(
                new TeeInput(
                    new ResourceOf("org/cactoos/large-text.txt"),
                    new OutputTo(output)
                )
            ).value();
        }
        MatcherAssert.assertThat(
            "Must log write and close operations to text file",
            logger.toString(),
            new AllOf<>(
                new IsNot<>(
                    new StringContains(
                        "Written 16384 byte(s) to text file"
                    )
                ),
                new StringContains("Written 74536 byte(s) to text file"),
                new StringContains("Closed output stream from text file")
            )
        );
    }

    @Test
    @SuppressWarnings("unchecked")
    void logAllWriteToLargeTextFile(@TempDir final Path wdir) throws Exception {
        final Logger logger = new FakeLogger(Level.WARNING);
        final Path temp = wdir.resolve("ccts-2");
        final Path path = temp.resolve("a/b/c/file.txt");
        try (
            OutputStream output = new LoggingOutput(
                new OutputTo(path),
                "text file",
                logger
            ).stream()
        ) {
            new LengthOf(
                new TeeInput(
                    new ResourceOf("org/cactoos/large-text.txt"),
                    new OutputTo(output)
                )
            ).value();
        }
        MatcherAssert.assertThat(
            "Must log all write and close operations to text file",
            logger.toString(),
            new AllOf<>(
                new StringContains("Written 16384 byte(s) to text file"),
                new StringContains("Written 32768 byte(s) to text file"),
                new StringContains("Written 49152 byte(s) to text file"),
                new StringContains("Written 65536 byte(s) to text file"),
                new StringContains("Written 74536 byte(s) to text file"),
                new StringContains("Closed output stream from text file")
            )
        );
    }

    @Test
    void logIntoCreatedLogger() throws Exception {
        final FakeHandler handler = new FakeHandler();
        final String dst = "my destination";
        final Logger logger = Logger.getLogger(dst);
        logger.addHandler(handler);
        try {
            try (
                OutputStream out = new LoggingOutput(
                    ByteArrayOutputStream::new,
                    dst
                ).stream()
            ) {
                out.write(new BytesOf("Hi there").asBytes());
                out.flush();
            }
            MatcherAssert.assertThat(
                "Must log with the level inherited from the parent logger",
                handler.toString(),
                new AllOf<>(
                    new StringContains("Written 8 byte(s) to my destination"),
                    new StringContains("Flushed output stream from my destination"),
                    new StringContains("Closed output stream from my destination")
                )
            );
        } finally {
            logger.removeHandler(handler);
        }
    }
}
