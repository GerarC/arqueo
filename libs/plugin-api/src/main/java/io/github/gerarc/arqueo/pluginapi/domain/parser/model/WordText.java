package io.github.gerarc.arqueo.pluginapi.domain.parser.model;

import java.util.Objects;

/**
 * A word with its position, in PDF points from the top-left corner of the page ({@code y} grows downwards). Assign
 * table columns by comparing {@code x} with the position of the column header.
 *
 * @param text   the word, without surrounding whitespace
 * @param x      left edge
 * @param y      baseline
 * @param width  horizontal extent
 * @param height height of the tallest glyph
 */
public record WordText(String text, double x, double y, double width, double height) {

    public WordText {
        Objects.requireNonNull(text, "text");
    }

    /** The right edge. */
    public double right() {
        return x + width;
    }
}
