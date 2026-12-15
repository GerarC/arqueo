package io.github.gerarc.arqueo.pluginapi.domain.parser.model;

import io.github.gerarc.arqueo.pluginapi.domain.parser.model.PageText;
import java.util.List;
import java.util.Objects;

/**
 * The text of a PDF with coordinates, as Arqueo extracted it.
 *
 * @param sha256 identity of the source file
 * @param pages  the pages in document order
 */
public record DocumentText(String sha256, List<PageText> pages) {

    public DocumentText {
        Objects.requireNonNull(sha256, "sha256");
        pages = List.copyOf(pages);
    }
}
