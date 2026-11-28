package io.github.gerarc.arqueo.application.movement.usecase;

import static org.assertj.core.api.Assertions.assertThat;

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
import io.github.gerarc.arqueo.domain.statement.model.SourceDocument;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class GetBalanceHistoryUseCaseTest {

    private static final Account SAVINGS =
            Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "900011112222");

    @Test
    void theHistoryOfTheAccountIsBuiltFromItsStatementsAndMovements() {
        UUID accountId = FactIds.account(SAVINGS);
        String sha = "a".repeat(64);
        UUID documentId = FactIds.document(sha);
        UUID statementId = FactIds.statement(documentId, 1);
        StatementOverview statement = new StatementOverview(statementId, documentId, sha, "example-parser", SAVINGS,
                new StatementPeriod(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31)),
                new SourcedMoney(Money.of("100.00", "COP"), new SourceRef(sha, 1, 1)),
                new SourcedMoney(Money.of("70.00", "COP"), new SourceRef(sha, 1, 2)),
                ReconciliationStatus.RECONCILED);
        StatementLine movement = new StatementLine(statementId, documentId, sha, LocalDate.of(2025, 1, 1), 1,
                FactIds.movement(accountId, "rent"), accountId, LocalDate.of(2025, 1, 5),
                Money.of("-30.00", "COP"), "Rent", Optional.empty(), new SourceRef(sha, 1, 1));

        BalanceHistory history = new GetBalanceHistoryUseCase(
                new FakeMovements(List.of(movement)), new FakeStatements(List.of(statement)))
                .getBalanceHistory(accountId, new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31)));

        assertThat(history.accountId()).isEqualTo(accountId);
        assertThat(history.points()).extracting(point -> point.date())
                .containsExactly(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 5), LocalDate.of(2025, 1, 31));
        assertThat(history.points().get(1).balance().amount().toPlainString()).isEqualTo("70.00");
    }

    @Test
    void anAccountWithoutStatementsHasAnEmptyHistory() {
        BalanceHistory history = new GetBalanceHistoryUseCase(
                new FakeMovements(List.of()), new FakeStatements(List.of()))
                .getBalanceHistory(FactIds.account(SAVINGS),
                        new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31)));

        assertThat(history.points()).isEmpty();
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
        public Optional<SourceDocument> findBySha256(String sha256) {
            return Optional.empty();
        }
    }
}
