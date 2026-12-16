package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model;

import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;

import java.util.List;

/** The rows and the minimum payment printed at the end of the table. */
public record Table(List<NuCardRowsRow> rows, SourcedMoney minimumPayment) {
}
