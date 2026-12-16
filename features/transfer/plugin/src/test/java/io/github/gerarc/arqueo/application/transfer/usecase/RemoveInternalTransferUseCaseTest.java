package io.github.gerarc.arqueo.application.transfer.usecase;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.transfer.exception.TransferMatchNotFoundException;
import io.github.gerarc.arqueo.domain.transfer.model.TransferCandidate;
import io.github.gerarc.arqueo.domain.transfer.model.TransferMatchStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Invented data: made-up accounts, descriptions and amounts. */
class RemoveInternalTransferUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-06-01T09:30:00Z");
    private static final UUID SAVINGS = FactIds.account("example-bank", "SAVINGS", "a".repeat(64));
    private static final UUID OTHER_SAVINGS = FactIds.account("example-bank", "SAVINGS", "b".repeat(64));
    private static final LocalDate DAY = LocalDate.of(2026, 2, 10);

    private static RemoveInternalTransferUseCase useCase(FakeTransferStore store) {
        return new RemoveInternalTransferUseCase(store, store, () -> NOW);
    }

    private static FakeTransferStore storeWithOneDetectedPair() {
        TransferCandidate out = new TransferCandidate(FactIds.movement(SAVINGS, "out"), SAVINGS, DAY,
                Money.of("-150000.00", "COP"), "transferencia ejemplo");
        TransferCandidate in = new TransferCandidate(FactIds.movement(OTHER_SAVINGS, "in"), OTHER_SAVINGS, DAY,
                Money.of("150000.00", "COP"), "transferencia ejemplo");
        FakeTransferStore store = new FakeTransferStore().withMovements(out, in);
        new DetectInternalTransfersUseCase(store, store, () -> NOW).detectInternalTransfers();
        return store;
    }

    @Test
    void anActiveMatchIsMarkedRemovedAndItsRowIsKept() {
        FakeTransferStore store = storeWithOneDetectedPair();
        UUID matchId = store.allMatches().get(0).id();

        useCase(store).removeInternalTransfer(matchId);

        assertThat(store.allMatches()).singleElement().satisfies(match -> {
            assertThat(match.id()).isEqualTo(matchId);
            assertThat(match.status()).isEqualTo(TransferMatchStatus.REMOVED);
        });
        assertThat(store.removedAt).containsExactly(NOW);
    }

    @Test
    void removingAnUnknownMatchIsReportedAsNotFoundAndNothingIsChanged() {
        FakeTransferStore store = storeWithOneDetectedPair();
        UUID unknown = FactIds.movement(SAVINGS, "never-detected");

        assertThatThrownBy(() -> useCase(store).removeInternalTransfer(unknown))
                .isInstanceOfSatisfying(TransferMatchNotFoundException.class, e -> {
                    assertThat(e.code()).isEqualTo("transfer.notFound");
                    assertThat(e.params()).containsEntry("matchId", unknown.toString());
                });
        assertThat(store.removedAt).isEmpty();
        assertThat(store.allMatches()).singleElement()
                .satisfies(match -> assertThat(match.status()).isEqualTo(TransferMatchStatus.ACTIVE));
    }

    @Test
    void removingAnAlreadyRemovedMatchIsReportedAsNotFound() {
        FakeTransferStore store = storeWithOneDetectedPair();
        UUID matchId = store.allMatches().get(0).id();
        useCase(store).removeInternalTransfer(matchId);

        assertThatThrownBy(() -> useCase(store).removeInternalTransfer(matchId))
                .isInstanceOfSatisfying(TransferMatchNotFoundException.class,
                        e -> assertThat(e.code()).isEqualTo("transfer.notFound"));
        assertThat(store.removedAt).hasSize(1);
    }
}
