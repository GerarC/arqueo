package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model;

import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;

import java.util.Optional;

/** The figures printed in the summary box of a Nu savings statement. */
public record NuAccountSummary(SourcedMoney opening, SourcedMoney credits, SourcedMoney debits, SourcedMoney tax,
        SourcedMoney interest, SourcedMoney closing, Optional<SourcedMoney> costs) {
}
