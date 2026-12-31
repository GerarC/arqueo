package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model;

import io.github.gerarc.arqueo.domain.analytics.model.SummaryReport;
import io.github.gerarc.arqueo.domain.profile.model.NetWorthPoint;

import java.time.LocalDate;
import java.util.Optional;

/** The summary report with the position at the end of its range, when the statements give one. */
public record SummaryAnswer(SummaryReport report, Optional<NetWorthPoint> position, Optional<LocalDate> completeUntil) {
}
