package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model;

import io.github.gerarc.arqueo.domain.shared.model.SourcedDecimal;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;

/** The two bands of the summary box. */
public record BancolombiaFundParserSummary(SourcedMoney previousBalance, SourcedDecimal previousUnits, SourcedMoney additions,
        SourcedMoney withdrawals, SourcedMoney netYield, SourcedMoney withholding, SourcedMoney newBalance,
        SourcedDecimal newUnits) {
}
