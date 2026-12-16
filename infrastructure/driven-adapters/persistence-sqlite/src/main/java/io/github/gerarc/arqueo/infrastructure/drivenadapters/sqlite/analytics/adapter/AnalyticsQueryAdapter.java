package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.analytics.adapter;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.analytics.repository.AnalyticsReader;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.analytics.row.FlowRowRecord;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/** SQLite implementation of {@link AnalyticsQueryPort}. One handle per call. */
public final class AnalyticsQueryAdapter implements AnalyticsQueryPort {

    private final SqliteDatabase database;

    public AnalyticsQueryAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public List<FlowRow> findFlowRows(Currency currency, DateRange range) {
        return database.jdbi().withHandle(handle -> new AnalyticsReader(handle)
                    .findFlowRows(currency.getCurrencyCode(), range.from().toString(), range.to().toString())
                    .stream().map(AnalyticsQueryAdapter::toDomain).toList());
    }

    private static FlowRow toDomain(FlowRowRecord row) {
        return new FlowRow(UUID.fromString(row.movementId()), UUID.fromString(row.accountId()),
                LocalDate.parse(row.bookingDate()),
                new Money(new BigDecimal(row.amount()), Currency.getInstance(row.currency())),
                TransactionType.valueOf(row.type()), row.inTransfer(), row.description(),
                Optional.ofNullable(row.categoryId()).map(UUID::fromString));
    }
}
