package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.analytics.adapter;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.analytics.repository.AnalyticsReader;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.analytics.row.FlowRowRecord;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** SQLite implementation of {@link AnalyticsQueryPort}. One connection per call. */
public final class AnalyticsQueryAdapter implements AnalyticsQueryPort {

    private final SqliteDatabase database;

    public AnalyticsQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<FlowRow> findFlowRows(Currency currency, DateRange range) {
        try (Connection connection = database.connect()) {
            return new AnalyticsReader(connection)
                    .findFlowRows(currency.getCurrencyCode(), range.from().toString(), range.to().toString())
                    .stream().map(AnalyticsQueryAdapter::toDomain).toList();
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    private static FlowRow toDomain(FlowRowRecord row) {
        return new FlowRow(UUID.fromString(row.movementId()), UUID.fromString(row.accountId()),
                LocalDate.parse(row.bookingDate()),
                new Money(new BigDecimal(row.amount()), Currency.getInstance(row.currency())),
                TransactionType.valueOf(row.type()), row.inTransfer(), row.description(),
                Optional.ofNullable(row.categoryId()).map(UUID::fromString));
    }
}
