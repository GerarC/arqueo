package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;

public record FundRow(String name, String trust, Money balance, SourceRef source) {
}
