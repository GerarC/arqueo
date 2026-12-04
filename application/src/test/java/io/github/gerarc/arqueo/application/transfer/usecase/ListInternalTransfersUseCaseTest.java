package io.github.gerarc.arqueo.application.transfer.usecase;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.transfer.model.InternalTransferView;
import io.github.gerarc.arqueo.domain.transfer.model.TransferCandidate;
import io.github.gerarc.arqueo.domain.transfer.model.TransferMatchStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.OptionalInt;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Invented data: made-up accounts, descriptions and amounts. */
class ListInternalTransfersUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-06-01T10:00:00Z");
    private static final UUID SAVINGS = FactIds.account("example-bank", "SAVINGS", "a".repeat(64));
    private static final UUID OTHER_SAVINGS = FactIds.account("example-bank", "SAVINGS", "b".repeat(64));
    private static final UUID THIRD_SAVINGS = FactIds.account("example-bank", "SAVINGS", "c".repeat(64));
    private static final LocalDate DAY_2026 = LocalDate.of(2026, 2, 10);
    private static final LocalDate DAY_2025 = LocalDate.of(2025, 12, 30);

    private static TransferCandidate outflow(UUID account, String label, LocalDate date, String amount) {
        return new TransferCandidate(FactIds.movement(account, label), account, date,
                Money.of("-" + amount, "COP"), "transferencia ejemplo");
    }

    private static TransferCandidate inflow(UUID account, String label, LocalDate date, String amount) {
        return new TransferCandidate(FactIds.movement(account, label), account, date,
                Money.of(amount, "COP"), "transferencia ejemplo");
    }

    private static FakeTransferStore detectedPairsIn2025And2026() {
        FakeTransferStore store = new FakeTransferStore().withMovements(
                outflow(SAVINGS, "out-2026", DAY_2026, "150000.00"),
                inflow(OTHER_SAVINGS, "in-2026", DAY_2026, "150000.00"),
                outflow(SAVINGS, "out-2025", DAY_2025, "20000.00"),
                inflow(THIRD_SAVINGS, "in-2025", DAY_2025, "20000.00"));
        new DetectInternalTransfersUseCase(store, store, () -> NOW).detectInternalTransfers();
        return store;
    }

    @Test
    void withoutAYearTheActiveTransfersOfEveryYearAreListed() {
        FakeTransferStore store = detectedPairsIn2025And2026();

        assertThat(new ListInternalTransfersUseCase(store).listInternalTransfers(OptionalInt.empty()))
                .hasSize(2);
    }

    @Test
    void aYearKeepsOnlyTheTransfersBookedInThatYear() {
        FakeTransferStore store = detectedPairsIn2025And2026();

        List<InternalTransferView> views =
                new ListInternalTransfersUseCase(store).listInternalTransfers(OptionalInt.of(2026));

        assertThat(views).singleElement().satisfies(view -> {
            assertThat(view.outflow().date()).isEqualTo(DAY_2026);
            assertThat(view.inflow().date()).isEqualTo(DAY_2026);
            assertThat(view.outflow().amount()).isEqualTo(Money.of("-150000.00", "COP"));
        });
    }

    @Test
    void aRemovedTransferIsNoLongerListed() {
        FakeTransferStore store = detectedPairsIn2025And2026();
        UUID removedId = store.allMatches().stream()
                .filter(match -> match.outflowMovementId().equals(FactIds.movement(SAVINGS, "out-2026")))
                .findFirst().orElseThrow().id();
        store.markRemoved(removedId, NOW);

        assertThat(store.match(removedId).status()).isEqualTo(TransferMatchStatus.REMOVED);
        assertThat(new ListInternalTransfersUseCase(store).listInternalTransfers(OptionalInt.empty()))
                .extracting(InternalTransferView::matchId)
                .doesNotContain(removedId)
                .hasSize(1);
    }

    @Test
    void noStoredTransfersListsNothing() {
        assertThat(new ListInternalTransfersUseCase(new FakeTransferStore())
                .listInternalTransfers(OptionalInt.empty())).isEmpty();
    }
}
