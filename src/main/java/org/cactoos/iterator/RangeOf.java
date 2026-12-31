/*
 * SPDX-FileCopyrightText: Copyright (c) 2017-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package org.cactoos.iterator;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.cactoos.Func;
import org.cactoos.func.UncheckedFunc;

/**
 * Iterator implementation to model range functionality.
 *
 * @param <T> Range value type
 * @since 0.50
 */
public final class
    RangeOf<T extends Comparable<T>> implements Iterator<T> {

    /**
     * Incrementor.
     */
    private final UncheckedFunc<? super T, ? extends T> inc;

    /**
     * Current value.
     */
    private final AtomicReference<T> value;

    /**
     * Maximum value.
     */
    private final T max;

    /**
     * Whether the maximum value has been returned.
     */
    private final AtomicBoolean done;

    /**
     * Ctor.
     *
     * @param min Start of the range
     * @param max End of the range
     * @param incrementor The {@link Func} to process for the next value
     */
    public RangeOf(final T min, final T max,
        final Func<? super T, ? extends T> incrementor) {
        this.inc = new UncheckedFunc<>(incrementor);
        this.value = new AtomicReference<>(min);
        this.max = max;
        this.done = new AtomicBoolean(false);
    }

    @Override
    public boolean hasNext() {
        return !this.done.get() && this.value.get().compareTo(this.max) <= 0;
    }

    @Override
    public T next() {
        if (!this.hasNext()) {
            throw new NoSuchElementException();
        }
        final T result = this.value.get();
        if (result.compareTo(this.max) == 0) {
            this.done.set(true);
        } else {
            this.value.set(this.inc.apply(result));
        }
        return result;
    }
}
