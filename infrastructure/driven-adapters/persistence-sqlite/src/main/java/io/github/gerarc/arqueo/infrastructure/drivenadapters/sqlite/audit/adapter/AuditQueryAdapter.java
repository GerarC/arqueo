package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.adapter;

import io.github.gerarc.arqueo.domain.audit.model.AuditDocument;
import io.github.gerarc.arqueo.domain.audit.model.AuditIssue;
import io.github.gerarc.arqueo.domain.audit.model.FlaggedMovement;
import io.github.gerarc.arqueo.domain.audit.spi.AuditQueryPort;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.Severity;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.repository.AuditReader;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.row.FlaggedRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/** SQLite implementation of {@link AuditQueryPort}. One handle per call. */
public final class AuditQueryAdapter implements AuditQueryPort {

    private final SqliteDatabase database;

    public AuditQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<AuditDocument> findDocuments() {
        return database.jdbi().withHandle(handle -> new AuditReader(handle).findDocuments().stream()
                    .map(row -> new AuditDocument(row.sha256(), DocumentStatus.valueOf(row.status()), row.parserId(),
                            row.attempts()))
                    .toList());
    }

    @Override
    public List<AuditIssue> findIssues() {
        return database.jdbi().withHandle(handle -> {
            AuditReader reader = new AuditReader(handle);
            Map<String, Map<String, String>> params = reader.findIssueParams();
            return reader.findIssues().stream()
                    .map(row -> new AuditIssue(row.sha256(), Severity.valueOf(row.severity()), row.code(),
                            params.getOrDefault(row.id(), Map.of())))
                    .toList();
        });
    }

    @Override
    public List<FlaggedMovement> findUnclassified(DateRange range) {
        return database.jdbi().withHandle(handle -> new AuditReader(handle).findUnclassified(range.from().toString(), range.to().toString())
                    .stream().map(AuditQueryAdapter::toDomain).toList());
    }

    @Override
    public List<FlaggedMovement> findWithoutLiveSource() {
        return database.jdbi().withHandle(handle -> new AuditReader(handle).findWithoutLiveSource().stream()
                    .map(AuditQueryAdapter::toDomain).toList());
    }

    private static FlaggedMovement toDomain(FlaggedRow row) {
        return new FlaggedMovement(UUID.fromString(row.accountId()), LocalDate.parse(row.bookingDate()),
                new Money(new BigDecimal(row.amount()), Currency.getInstance(row.currency())),
                TransactionType.valueOf(row.type()), row.description());
    }
}
