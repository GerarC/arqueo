package io.github.gerarc.arqueo.domain.extraction.model;

import java.util.Objects;

/**
 * A line of a page together with its position: the page and the 1-based line number are exactly what a
 * {@code SourceRef} stores, so they must come from {@code DocumentLines} (which fixes the grouping tolerance).
 *
 * @param page   1-based page number
 * @param number 1-based line number within the page
 * @param text   the words of the line, ordered left to right
 */
public record NumberedLine(int page, int number, TextLine text) {

    public NumberedLine {
        if (page < 1 || number < 1) {
            throw new IllegalArgumentException("page and number are 1-based");
        }
        Objects.requireNonNull(text, "text");
    }
}
