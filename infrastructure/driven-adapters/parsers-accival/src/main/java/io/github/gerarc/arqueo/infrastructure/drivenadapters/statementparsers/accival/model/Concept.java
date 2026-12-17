package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;

import java.math.BigDecimal;

/** A row of the concept table: pesos (signed) and units, with the line they were read from. */
public record Concept(Money pesos, BigDecimal units, SourceRef source) {
}
