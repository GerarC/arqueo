package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model;

import java.util.List;

/**
 * The card digits every page carries and the sections of the document, in document order.
 */
public record Layout(String last4, List<Section> sections) {
}
