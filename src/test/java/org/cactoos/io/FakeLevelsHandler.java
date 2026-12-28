/*
 * SPDX-FileCopyrightText: Copyright (c) 2017-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package org.cactoos.io;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;

/**
 * Fake handler that keeps the level and the message of each log record.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 1.0
 */
final class FakeLevelsHandler extends Handler {

    /**
     * Captured levels and messages.
     */
    private final List<String> entries;

    /**
     * Ctor.
     */
    FakeLevelsHandler() {
        super();
        this.entries = new ArrayList<>(0);
    }

    @Override
    public void publish(final LogRecord record) {
        this.entries.add(
            String.format(
                "%s: %s",
                record.getLevel(),
                record.getMessage().replaceAll(" in [0-9]+ms\\.", ".")
            )
        );
    }

    @Override
    public void close() {
        // Intended empty.
    }

    @Override
    public void flush() {
        // Intended empty.
    }

    List<String> records() {
        return this.entries;
    }
}
