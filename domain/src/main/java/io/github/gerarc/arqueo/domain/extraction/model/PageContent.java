package io.github.gerarc.arqueo.domain.extraction.model;

import java.util.List;

/**
 * Extracted content of one PDF page.
 *
 * @param pageNumber 1-based page number
 * @param width      page width in PDF points
 * @param height     page height in PDF points
 * @param words      every word of the page with its coordinates, in extraction order
 */
public record PageContent(int pageNumber, double width, double height, List<TextWord> words) {

    public PageContent {
        words = List.copyOf(words);
    }
}
