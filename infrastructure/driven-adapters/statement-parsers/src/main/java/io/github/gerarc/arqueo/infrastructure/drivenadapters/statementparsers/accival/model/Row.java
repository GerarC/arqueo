package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One movement row: unsigned pesos and units, the running balance after it. */
public record Row(LocalDate date, Kind kind, String description, Money pesos, BigDecimal units, Money balance,
        SourceRef source) {
}
