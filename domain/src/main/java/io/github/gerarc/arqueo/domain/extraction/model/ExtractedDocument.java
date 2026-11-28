package io.github.gerarc.arqueo.domain.extraction.model;

import java.util.List;
import java.util.Objects;

/**
 * Text and coordinates extracted from a PDF file.
 *
 * @param sha256 lowercase hexadecimal SHA-256 of the file content (identity of the source document)
 * @param pages  the pages in document order
 */
public record ExtractedDocument(String sha256, List<PageContent> pages) {

    public ExtractedDocument {
        Objects.requireNonNull(sha256, "sha256");
        pages = List.copyOf(pages);
    }
}
