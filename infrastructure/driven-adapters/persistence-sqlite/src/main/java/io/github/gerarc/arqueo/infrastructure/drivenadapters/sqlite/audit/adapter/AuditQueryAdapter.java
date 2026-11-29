package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.adapter;

import io.github.gerarc.arqueo.domain.audit.model.AuditDocument;
import io.github.gerarc.arqueo.domain.audit.model.AuditIssue;
import io.github.gerarc.arqueo.domain.audit.model.FlaggedMovement;
import io.github.gerarc.arqueo.domain.audit.spi.AuditQueryPort;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.importing.model.DocumentIssue.Severity;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.repository.AuditReader;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.row.FlaggedRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** SQLite implementation of {@link AuditQueryPort}. One connection per call. */
public final class AuditQueryAdapter implements AuditQueryPort {

    private final SqliteDatabase database;

    public AuditQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<AuditDocument> findDocuments() {
        try (Connection connection = database.connect()) {
            return new AuditReader(connection).findDocuments().stream()
                    .map(row -> new AuditDocument(row.sha256(), DocumentStatus.valueOf(row.status()), row.parserId(),
                            row.attempts()))
                    .toList();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public List<AuditIssue> findIssues() {
        try (Connection connection = database.connect()) {
            AuditReader reader = new AuditReader(connection);
            Map<String, Map<String, String>> params = reader.findIssueParams();
            return reader.findIssues().stream()
                    .map(row -> new AuditIssue(row.sha256(), Severity.valueOf(row.severity()), row.code(),
                            params.getOrDefault(row.id(), Map.of())))
                    .toList();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public List<FlaggedMovement> findUnclassified(DateRange range) {
        try (Connection connection = database.connect()) {
            return new AuditReader(connection).findUnclassified(range.from().toString(), range.to().toString())
                    .stream().map(AuditQueryAdapter::toDomain).toList();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public List<FlaggedMovement> findWithoutLiveSource() {
        try (Connection connection = database.connect()) {
            return new AuditReader(connection).findWithoutLiveSource().stream()
                    .map(AuditQueryAdapter::toDomain).toList();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    private static FlaggedMovement toDomain(FlaggedRow row) {
        return new FlaggedMovement(UUID.fromString(row.accountId()), LocalDate.parse(row.bookingDate()),
                new Money(new BigDecimal(row.amount()), Currency.getInstance(row.currency())),
                TransactionType.valueOf(row.type()), row.description());
    }
}
