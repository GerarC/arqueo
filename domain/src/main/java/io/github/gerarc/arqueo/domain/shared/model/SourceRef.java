package io.github.gerarc.arqueo.domain.shared.model;

import java.util.Objects;

/**
 * Where a figure came from, so the user can always get back to the origin.
 *
 * @param fileSha256 SHA-256 of the source file
 * @param page       1-based page number
 * @param line       1-based line number within the page, as grouped by
 *                   {@code LineGrouper} with its default tolerance
 */
public record SourceRef(String fileSha256, int page, int line) {

    public SourceRef {
        Objects.requireNonNull(fileSha256, "fileSha256");
        if (page < 1 || line < 1) {
            throw new IllegalArgumentException("page and line are 1-based");
        }
    }
}
