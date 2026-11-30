package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model;

import java.math.BigDecimal;

/**
 * One printed amount.
 *
 * @param x     left edge of the {@code $} symbol, used to tell columns apart
 * @param value the signed value
 */
public record Cell(double x, BigDecimal value) {
}
