package io.github.gerarc.arqueo.domain.extraction.model;

import java.util.Objects;

/**
 * A word of text extracted from a PDF page, with its position.
 *
 * <p>Coordinates are in PDF points, with the origin at the top-left corner of the page ({@code y}
 * grows downwards) and already adjusted for page rotation.
 *
 * @param text   the word as it appears in the document (no surrounding whitespace)
 * @param x      horizontal position of the left edge
 * @param y      vertical position of the baseline, measured from the top of the page
 * @param width  horizontal extent of the word
 * @param height height of the tallest glyph of the word
 */
public record TextWord(String text, double x, double y, double width, double height) {

    public TextWord {
        Objects.requireNonNull(text, "text");
    }

    /** Horizontal position of the right edge. */
    public double right() {
        return x + width;
    }
}
