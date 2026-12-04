package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.mapper;

import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.row.StatementLineRow;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.Optional;
import java.util.UUID;

/** Maps movement rows to the domain. */
public final class MovementMapper {

    public StatementLine toLine(StatementLineRow row) {
        Optional<Money> balance = row.balanceAfter() == null
                ? Optional.empty()
                : Optional.of(money(row.balanceAfter(), row.balanceCurrency()));
        return new StatementLine(
                UUID.fromString(row.statementId()),
                UUID.fromString(row.documentId()),
                row.sha256(),
                LocalDate.parse(row.periodFrom()),
                row.rowOrdinal(),
                UUID.fromString(row.movementId()),
                UUID.fromString(row.accountId()),
                LocalDate.parse(row.bookingDate()),
                money(row.amount(), row.currency()),
                row.description(),
                balance,
                new SourceRef(row.sha256(), row.page(), row.line()),
                TransactionType.valueOf(row.type()),
                row.internalTransfer(),
                Optional.ofNullable(row.categoryId()).map(UUID::fromString));
    }

    private static Money money(String amount, String currency) {
        return new Money(new BigDecimal(amount), Currency.getInstance(currency));
    }
}
