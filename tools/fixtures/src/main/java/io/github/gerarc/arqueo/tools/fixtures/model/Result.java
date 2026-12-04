package io.github.gerarc.arqueo.tools.fixtures.model;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;

import java.util.List;

/** The anonymized document and what was replaced. */
public record Result(ExtractedDocument document, List<Replacement> replacements) {
}
