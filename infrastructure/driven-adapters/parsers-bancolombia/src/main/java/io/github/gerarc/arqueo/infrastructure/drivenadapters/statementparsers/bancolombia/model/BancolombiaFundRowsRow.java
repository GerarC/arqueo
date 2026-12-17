package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One movement row.
 *
 * @param date        the day of the movement
 * @param kind        what the movement does
 * @param description the code as printed (possibly cut short by the bank)
 * @param pesos       the unsigned amount in pesos
 * @param units       the unsigned units bought or redeemed
 * @param balance     the balance in pesos after the movement
 * @param source      where the row was read from
 */
public record BancolombiaFundRowsRow(LocalDate date, BancolombiaFundRowsKind kind, String description, Money pesos, BigDecimal units, Money balance,
        SourceRef source) {
}
