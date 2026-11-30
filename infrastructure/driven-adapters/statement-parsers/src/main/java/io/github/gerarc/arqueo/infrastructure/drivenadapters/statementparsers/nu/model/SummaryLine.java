package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model;

import io.github.gerarc.arqueo.domain.statement.model.CardFigure;

/** A summary label of the right block with the figure it feeds and the sign it must print. */
public record SummaryLine(CardFigure figure, Sign sign) {
}
