package io.github.gerarc.arqueo.pluginapi.domain.parser.model;

import io.github.gerarc.arqueo.pluginapi.domain.parser.model.LineText;

/**
 * Where a figure was read, so the user can trace it back to the document.
 *
 * @param page 1-based page
 * @param line 1-based line on that page (the {@link LineText#number()})
 */
public record Position(int page, int line) {

    public Position {
        if (page < 1 || line < 1) {
            throw new IllegalArgumentException("page and line are 1-based");
        }
    }
}
