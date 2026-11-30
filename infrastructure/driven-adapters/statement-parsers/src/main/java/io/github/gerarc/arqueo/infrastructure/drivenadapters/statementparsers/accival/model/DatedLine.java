package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model;

import java.time.LocalDate;

// ---------------------------------------------------------------- summary page

/** The date of the summary and the line it was found on. */
public record DatedLine(LocalDate date, int line) {
}
