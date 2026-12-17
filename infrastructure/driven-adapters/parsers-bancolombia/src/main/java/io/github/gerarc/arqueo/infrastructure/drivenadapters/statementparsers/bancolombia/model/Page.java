package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model;

import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;

import java.util.List;

/**
 * The lines of one page, in order.
 */
public record Page(int number, List<NumberedLine> lines) {
}
