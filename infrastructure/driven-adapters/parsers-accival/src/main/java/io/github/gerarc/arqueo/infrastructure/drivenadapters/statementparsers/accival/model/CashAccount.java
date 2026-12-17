package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;

public record CashAccount(String code, Money available, Money clearing, Money blocked, Money total,
        SourceRef source) {
}
