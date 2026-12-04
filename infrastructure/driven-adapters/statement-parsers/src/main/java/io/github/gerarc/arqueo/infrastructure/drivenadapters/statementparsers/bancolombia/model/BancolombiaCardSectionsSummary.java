package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model;

import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.statement.model.CardFigure;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;

import java.util.Map;

/**
 * What the summary page prints, as figures with their source line.
 *
 * @param period  the billed period
 * @param figures the printed figures; the credit limit and availability (always in pesos, shared by the card)
 *                are only present on the pesos page
 */
public record BancolombiaCardSectionsSummary(StatementPeriod period, Map<CardFigure, SourcedMoney> figures) {
}
