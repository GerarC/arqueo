package io.github.gerarc.arqueo.application.movement.usecase;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.BalanceHistory;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.movement.spi.MovementQueryPort;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GetBalanceHistoryUseCaseTest {

    private static final Account SAVINGS =
            Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "900011112222");
    private static final UUID ACCOUNT_ID = FactIds.account(SAVINGS);
    private static final DateRange JANUARY =
            new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));

    /** One statement of the account in a currency, covering January 2025, with invented figures. */
    private static StatementOverview january(String sha, String currency, String opening, String closing) {
        UUID documentId = FactIds.document(sha);
        return new StatementOverview(FactIds.statement(documentId, 1), documentId, sha, "example-parser", SAVINGS,
                new StatementPeriod(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31)),
                Optional.of(new SourcedMoney(Money.of(opening, currency), new SourceRef(sha, 1, 1))),
                new SourcedMoney(Money.of(closing, currency), new SourceRef(sha, 1, 2)),
                ReconciliationStatus.RECONCILED);
    }

    /** One movement of a statement, on January 5th, in the statement's currency. */
    private static StatementLine movement(StatementOverview statement, String amount, String currency) {
        return new StatementLine(statement.statementId(), statement.documentId(), statement.sha256(),
                LocalDate.of(2025, 1, 1), 1, FactIds.movement(ACCOUNT_ID, "movement-" + currency), ACCOUNT_ID,
                LocalDate.of(2025, 1, 5), Money.of(amount, currency), "Invented movement", Optional.empty(),
                new SourceRef(statement.sha256(), 1, 3));
    }

    @Test
    void theAccountHasOneHistoryPerCurrencyOfItsStatementsSortedByCode() {
        StatementOverview pesos = january("a".repeat(64), "COP", "100.00", "70.00");
        StatementOverview dollars = january("b".repeat(64), "USD", "50.00", "45.00");
        List<StatementLine> lines = List.of(
                movement(pesos, "-30.00", "COP"),
                movement(dollars, "-5.00", "USD"));

        List<BalanceHistory> histories = new GetBalanceHistoryUseCase(
                new FakeMovements(lines), new FakeStatements(List.of(dollars, pesos)))
                .getBalanceHistory(ACCOUNT_ID, JANUARY);

        assertThat(histories).extracting(history -> history.currency().getCurrencyCode())
                .containsExactly("COP", "USD");
        BalanceHistory pesosHistory = histories.get(0);
        assertThat(pesosHistory.accountId()).isEqualTo(ACCOUNT_ID);
        assertThat(pesosHistory.points()).extracting(point -> point.date())
                .containsExactly(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 5), LocalDate.of(2025, 1, 31));
        assertThat(pesosHistory.points().get(1).balance().amount().toPlainString()).isEqualTo("70.00");
        BalanceHistory dollarsHistory = histories.get(1);
        assertThat(dollarsHistory.points().get(0).balance().amount().toPlainString()).isEqualTo("50.00");
        assertThat(dollarsHistory.points().get(1).balance().amount().toPlainString()).isEqualTo("45.00");
        assertThat(dollarsHistory.points().get(2).balance().currency().getCurrencyCode()).isEqualTo("USD");
    }

    @Test
    void aUsdOnlyAccountHasASingleUsdHistory() {
        StatementOverview dollars = january("c".repeat(64), "USD", "20.00", "18.00");

        List<BalanceHistory> histories = new GetBalanceHistoryUseCase(
                new FakeMovements(List.of(movement(dollars, "-2.00", "USD"))),
                new FakeStatements(List.of(dollars)))
                .getBalanceHistory(ACCOUNT_ID, JANUARY);

        assertThat(histories).singleElement()
                .satisfies(history -> assertThat(history.currency().getCurrencyCode()).isEqualTo("USD"));
    }

    @Test
    void anAccountWithoutStatementsHasNoHistory() {
        List<BalanceHistory> histories = new GetBalanceHistoryUseCase(
                new FakeMovements(List.of()), new FakeStatements(List.of()))
                .getBalanceHistory(ACCOUNT_ID, JANUARY);

        assertThat(histories).isEmpty();
    }

    @Test
    void statementsOutsideTheRangeGiveNoHistory() {
        StatementOverview pesos = january("d".repeat(64), "COP", "100.00", "70.00");

        List<BalanceHistory> histories = new GetBalanceHistoryUseCase(
                new FakeMovements(List.of()), new FakeStatements(List.of(pesos)))
                .getBalanceHistory(ACCOUNT_ID, new DateRange(LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 30)));

        assertThat(histories).isEmpty();
    }

    /** In-memory movement store: returns the lines it was given. */
    private record FakeMovements(List<StatementLine> lines) implements MovementQueryPort {
        @Override
        public List<StatementLine> findLines(Optional<UUID> accountId, DateRange overlapping) {
            return lines;
        }
    }

    /** In-memory statement store with the overviews only. */
    private record FakeStatements(List<StatementOverview> overviews) implements StatementQueryPort {
        @Override
        public List<StatementOverview> findOverviews() {
            return overviews;
        }

        @Override
        public List<Statement> findBySha256(String sha256) {
            return List.of();
        }
    }
}
