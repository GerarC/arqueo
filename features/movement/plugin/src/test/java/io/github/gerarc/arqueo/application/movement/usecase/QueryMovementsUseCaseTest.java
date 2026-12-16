package io.github.gerarc.arqueo.application.movement.usecase;

import io.github.gerarc.arqueo.domain.movement.model.MovementDirection;
import io.github.gerarc.arqueo.domain.movement.model.MovementFilter;
import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementQuery;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.*;
import io.github.gerarc.arqueo.domain.movement.spi.MovementQueryPort;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class QueryMovementsUseCaseTest {

    private static final UUID SAVINGS = FactIds.account("example-bank", "SAVINGS", "e".repeat(64));
    private static final UUID CARD = FactIds.account("example-card", "CREDIT_CARD", "f".repeat(64));
    private static final DateRange JANUARY = new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));

    private static StatementLine line(UUID account, String sha, int row, LocalDate date, String amount,
            String description) {
        UUID documentId = FactIds.document(sha);
        return new StatementLine(FactIds.statement(documentId, 1), documentId, sha, LocalDate.of(2025, 1, 1), row,
                FactIds.movement(account, sha + row), account, date, Money.of(amount, "COP"), description,
                Optional.empty(), new SourceRef(sha, 1, row));
    }

    @Test
    void theQueryReturnsOnlyTheMovementsOfTheRequestedRange() {
        List<StatementLine> stored = List.of(
                line(SAVINGS, "1".repeat(64), 1, LocalDate.of(2025, 1, 4), "-3.00", "Inside"),
                line(SAVINGS, "1".repeat(64), 2, LocalDate.of(2025, 2, 4), "-3.00", "After range"));
        QueryMovementsUseCase useCase = new QueryMovementsUseCase(new FakeMovements(stored));

        MovementList list = useCase.queryMovements(new MovementQuery(Optional.of(SAVINGS), JANUARY,
                MovementFilter.none()));

        assertThat(list.rows()).extracting(row -> row.description()).containsExactly("Inside");
    }

    @Test
    void theAccountAndTheRangeAreHandedToTheMovementPort() {
        FakeMovements port = new FakeMovements(List.of());

        new QueryMovementsUseCase(port).queryMovements(new MovementQuery(Optional.of(CARD), JANUARY,
                MovementFilter.none()));

        assertThat(port.requestedAccount).contains(CARD);
        assertThat(port.requestedRange).isEqualTo(JANUARY);
    }

    @Test
    void anAllAccountsQueryPassesNoAccountToThePort() {
        FakeMovements port = new FakeMovements(List.of());

        new QueryMovementsUseCase(port).queryMovements(new MovementQuery(Optional.empty(), JANUARY,
                MovementFilter.none()));

        assertThat(port.requestedAccount).isEmpty();
    }

    @Test
    void theFilterIsAppliedToTheStoredMovements() {
        List<StatementLine> stored = List.of(
                line(SAVINGS, "2".repeat(64), 1, LocalDate.of(2025, 1, 4), "-3.00", "Cafetería"),
                line(CARD, "3".repeat(64), 1, LocalDate.of(2025, 1, 5), "8.00", "Cafe refund"));
        QueryMovementsUseCase useCase = new QueryMovementsUseCase(new FakeMovements(stored));

        MovementList list = useCase.queryMovements(new MovementQuery(Optional.empty(), JANUARY,
                new MovementFilter(Optional.of("CAFETERIA"), MovementDirection.OUTFLOWS)));

        assertThat(list.rows()).extracting(row -> row.description()).containsExactly("Cafetería");
    }

    /** In-memory movement store that records what it was asked for. */
    private static final class FakeMovements implements MovementQueryPort {
        private final List<StatementLine> stored;
        private Optional<UUID> requestedAccount = Optional.empty();
        private DateRange requestedRange;

        FakeMovements(List<StatementLine> stored) {
            this.stored = List.copyOf(stored);
        }

        @Override
        public List<StatementLine> findLines(Optional<UUID> accountId, DateRange overlapping) {
            this.requestedAccount = accountId;
            this.requestedRange = overlapping;
            return stored;
        }
    }
}
