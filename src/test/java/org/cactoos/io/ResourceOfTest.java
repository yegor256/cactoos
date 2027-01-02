/*
 * SPDX-FileCopyrightText: Copyright (c) 2017-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package org.cactoos.io;

import java.io.IOException;
import java.util.Arrays;
import org.cactoos.Func;
import org.cactoos.Text;
import org.cactoos.bytes.BytesOf;
import org.cactoos.text.FormattedText;
import org.cactoos.text.TextOf;
import org.hamcrest.MatcherAssert;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.EndsWith;
import org.llorllale.cactoos.matchers.StartsWith;
import org.llorllale.cactoos.matchers.Throws;

/**
 * Test case for {@link ResourceOf}.
 *
 * @since 0.1
 */
final class ResourceOfTest {

    @Test
    void acceptsFallbackForBothResourceNames() throws Exception {
        final String name = "missing-resource.txt";
        final Text text = new TextOf(name);
        final String content = "Fallback content";
        final Func<Object, InputOf> fallback = input -> new InputOf(content);
        MatcherAssert.assertThat(
            "Must read fallback content for both string and text names",
            Arrays.asList(
                new TextOf(new ResourceOf(name, fallback)).asString(),
                new TextOf(new ResourceOf(text, fallback)).asString()
            ),
            new IsEqual<>(Arrays.asList(content, content))
        );
    }

    @Test
    void readsBinaryResource() throws Exception {
        MatcherAssert.assertThat(
            "Can't read bytes from a classpath resource",
            Arrays.copyOfRange(
                new BytesOf(
                    new ResourceOf(
                        "org/cactoos/io/ResourceOfTest.class"
                    )
                ).asBytes(),
                0,
                4
            ),
            new IsEqual<>(
                new byte[]{
                    (byte) 0xCA, (byte) 0xFE, (byte) 0xBA, (byte) 0xBE,
                }
            )
        );
    }

    @Test
    void readsTextResource() {
        MatcherAssert.assertThat(
            "Must read a text resource from classpath",
            ResourceOfTest.large(),
            new EndsWith(String.format("est laborum.%c", (char) 10))
        );
    }

    @Test
    void readsTextResourceThroughClassloader() {
        MatcherAssert.assertThat(
            "Must read a text resource from classloader",
            ResourceOfTest.large(),
            new EndsWith(String.format(" laborum.%c", (char) 10))
        );
    }

    @Test
    void readAbsentResourceTest() {
        MatcherAssert.assertThat(
            "Can't replace an absent resource with a text",
            new TextOf(
                new BytesOf(
                    new ResourceOf(
                        "foo/this-resource-is-definitely-absent.txt",
                        "the replacement"
                    )
                )
            ),
            new EndsWith("replacement")
        );
    }

    @Test
    void throwsWhenResourceIsAbsent() {
        MatcherAssert.assertThat(
            "Doesn't fail for absent resource",
            () -> new TextOf(
                new ResourceOf(
                    "bar/this-resource-is-definitely-absent.txt"
                )
            ).asString(),
            new Throws<>(IOException.class)
        );
    }

    @Test
    void acceptsTextAsResourceName() {
        MatcherAssert.assertThat(
            "Can't accept Text as resource name",
            new TextOf(
                new ResourceOf(
                    new TextOf("org/cactoos/small-text.txt")
                )
            ),
            new EndsWith(String.format("ex ea commodo%c", (char) 10))
        );
    }

    @Test
    void acceptsTextsAsResourceNameAndFallback() {
        MatcherAssert.assertThat(
            "Can't use Texts as parameters",
            new TextOf(
                new ResourceOf(
                    new FormattedText("%s/absent.txt", "baz"),
                    new TextOf("another replacement")
                )
            ),
            new StartsWith("another")
        );
    }

    private static Text large() {
        return new TextOf(
            new ResourceOf(
                "org/cactoos/large-text.txt",
                ResourceOfTest.class
            )
        );
    }
}
