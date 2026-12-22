/*
 * SPDX-FileCopyrightText: Copyright (c) 2017-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package org.cactoos.text;

import org.cactoos.Text;
import org.cactoos.scalar.LengthOf;
import org.cactoos.scalar.ScalarOf;
import org.cactoos.scalar.Ternary;

/**
 * Abbreviates a Text using ellipses from the left side.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.58.0
 */
public final class AbbreviatedLeft extends TextEnvelope {

    /**
     * The default max line width.
     */
    // @checkstyle SingleUseConstantCheck (1 line)
    private static final int MAX_WIDTH = 80;

    /**
     * The ellipses.
     */
    private static final String ELLIPSES = "...";

    /**
     * Ctor.
     *
     * <p>By default, the max line width is 80 characters.</p>
     *
     * @param text The CharSequence
     */
    public AbbreviatedLeft(final CharSequence text) {
        this(new TextOf(text));
    }

    /**
     * Ctor.
     *
     * <p>By default, the max line width is 80 characters.</p>
     *
     * @param text The Text
     */
    public AbbreviatedLeft(final Text text) {
        this(text, AbbreviatedLeft.MAX_WIDTH);
    }

    /**
     * Ctor.
     *
     * @param text A CharSequence
     * @param max Max width of the result string
     */
    public AbbreviatedLeft(final CharSequence text, final int max) {
        this(new TextOf(text), max);
    }

    /**
     * Ctor.
     *
     * @param text The Text
     * @param max Max width of the result string
     */
    public AbbreviatedLeft(final Text text, final int max) {
        super(
            new Flattened(
                new Ternary<>(
                    new ScalarOf<>(() -> new Sticky(text)),
                    (Text t) -> new LengthOf(t).value() <= max,
                    t -> t,
                    t -> {
                        if (max < AbbreviatedLeft.ELLIPSES.length()) {
                            throw new IllegalArgumentException(
                                new FormattedText(
                                    "Can't abbreviate to %d chars, the ellipses take %d",
                                    max, AbbreviatedLeft.ELLIPSES.length()
                                ).asString()
                            );
                        }
                        return new FormattedText(
                            "%s%s",
                            AbbreviatedLeft.ELLIPSES,
                            new Sub(
                                t.asString(),
                                (int) (new LengthOf(t).value()
                                    - max + AbbreviatedLeft.ELLIPSES.length()),
                                new LengthOf(t).value().intValue()
                            )
                        );
                    }
                )
            )
        );
    }
}
