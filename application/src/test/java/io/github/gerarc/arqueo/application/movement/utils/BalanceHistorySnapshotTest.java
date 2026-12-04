package io.github.gerarc.arqueo.application.movement.utils;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.BalanceHistory;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** A portfolio snapshot has no opening balance, so it starts no balance line. Invented data: made-up amounts. */
class BalanceHistorySnapshotTest {

    private static final Account BROKERAGE =
            Account.identify(new Institution("example-broker"), AccountKind.BROKERAGE, "900077778888");
    private static final UUID BROKERAGE_ID = FactIds.account(BROKERAGE);
    private static final Currency COP = Currency.getInstance("COP");

    private static LocalDate d(int month, int day) {
        return LocalDate.of(2026, month, day);
    }

    private static StatementOverview overview(LocalDate from, LocalDate to, String sha, String opening,
            String closing) {
        UUID documentId = FactIds.document(sha);
        Optional<SourcedMoney> openingBalance = opening == null
                ? Optional.empty()
                : Optional.of(new SourcedMoney(Money.of(opening, "COP"), new SourceRef(sha, 1, 1)));
        return new StatementOverview(FactIds.statement(documentId, 1), documentId, sha, "example-parser",
                BROKERAGE, new StatementPeriod(from, to), openingBalance,
                new SourcedMoney(Money.of(closing, "COP"), new SourceRef(sha, 1, 2)),
                ReconciliationStatus.RECONCILED);
    }

    private static List<String> summary(BalanceHistory history) {
        return history.points().stream()
                .map(point -> point.date() + " " + point.balance().amount().toPlainString())
                .toList();
    }

    @Test
    void aSnapshotAddsNoPointAtThePeriodStartButKeepsItsClosingPointAtThePeriodEnd() {
        StatementOverview snapshot = overview(d(1, 1), d(1, 31), "1".repeat(64), null, "999.00");

        BalanceHistory history = BalanceHistoryCalculator.calculate(BROKERAGE_ID, COP,
                new DateRange(d(1, 1), d(1, 31)), List.of(snapshot), List.of());

        assertThat(summary(history)).containsExactly("2026-01-31 999.00");
    }

    @Test
    void aRangeThatStartsInsideTheSnapshotPeriodGetsNoInventedPoint() {
        StatementOverview snapshot = overview(d(1, 1), d(1, 31), "2".repeat(64), null, "999.00");

        BalanceHistory history = BalanceHistoryCalculator.calculate(BROKERAGE_ID, COP,
                new DateRange(d(1, 10), d(1, 31)), List.of(snapshot), List.of());

        assertThat(summary(history)).containsExactly("2026-01-31 999.00");
    }

    @Test
    void aStatementAfterASnapshotStartsItsOwnLineFromItsOpeningBalance() {
        StatementOverview snapshot = overview(d(1, 1), d(1, 31), "3".repeat(64), null, "999.00");
        StatementOverview statement = overview(d(2, 1), d(2, 28), "4".repeat(64), "500.00", "600.00");

        BalanceHistory history = BalanceHistoryCalculator.calculate(BROKERAGE_ID, COP,
                new DateRange(d(1, 1), d(2, 28)), List.of(snapshot, statement), List.of());

        assertThat(summary(history)).containsExactly("2026-01-31 999.00", "2026-02-01 500.00",
                "2026-02-28 600.00");
    }
}
