package io.github.gerarc.arqueo.application.transfer.usecase;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.transfer.model.TransferCandidate;
import io.github.gerarc.arqueo.domain.transfer.model.TransferDetectionResult;
import io.github.gerarc.arqueo.domain.transfer.model.TransferMatchStatus;
import io.github.gerarc.arqueo.domain.transfer.utils.constants.TransferMatchConstants;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Invented data: made-up accounts, descriptions and amounts. */
class DetectInternalTransfersUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-06-01T09:00:00Z");
    private static final UUID SAVINGS = FactIds.account("example-bank", "SAVINGS", "a".repeat(64));
    private static final UUID OTHER_SAVINGS = FactIds.account("example-bank", "SAVINGS", "b".repeat(64));
    private static final UUID THIRD_SAVINGS = FactIds.account("example-bank", "SAVINGS", "c".repeat(64));
    private static final LocalDate DAY = LocalDate.of(2026, 2, 10);
    private static final LocalDate OTHER_DAY = LocalDate.of(2026, 2, 11);

    private static TransferCandidate movement(UUID account, String label, LocalDate date, String amount) {
        return new TransferCandidate(FactIds.movement(account, label), account, date, Money.of(amount, "COP"),
                "transferencia ejemplo");
    }

    private static TransferCandidate outflow(UUID account, String label, LocalDate date, String amount) {
        return movement(account, label, date, "-" + amount);
    }

    private static TransferCandidate inflow(UUID account, String label, LocalDate date, String amount) {
        return movement(account, label, date, amount);
    }

    private static DetectInternalTransfersUseCase useCase(FakeTransferStore store) {
        return new DetectInternalTransfersUseCase(store, store, () -> NOW);
    }

    @Test
    void aNewPairIsRegisteredAsOneActiveMatchWithItsRuleAndTheClockInstant() {
        TransferCandidate out = outflow(SAVINGS, "out", DAY, "150000.00");
        TransferCandidate in = inflow(OTHER_SAVINGS, "in", DAY, "150000.00");
        FakeTransferStore store = new FakeTransferStore().withMovements(out, in);

        TransferDetectionResult result = useCase(store).detectInternalTransfers();

        assertThat(result).isEqualTo(new TransferDetectionResult(1, 1));
        assertThat(store.allMatches()).singleElement().satisfies(match -> {
            assertThat(match.outflowMovementId()).isEqualTo(out.movementId());
            assertThat(match.inflowMovementId()).isEqualTo(in.movementId());
            assertThat(match.ruleCode()).isEqualTo(TransferMatchConstants.RULE_SAME_DAY_SAME_AMOUNT);
            assertThat(match.status()).isEqualTo(TransferMatchStatus.ACTIVE);
        });
        assertThat(store.savedAt).containsExactly(NOW);
    }

    @Test
    void theCountsOfCreatedAndActiveMatchesAreReportedSeparately() {
        FakeTransferStore store = new FakeTransferStore().withMovements(
                outflow(SAVINGS, "out-1", DAY, "150000.00"),
                inflow(OTHER_SAVINGS, "in-1", DAY, "150000.00"),
                outflow(SAVINGS, "out-2", OTHER_DAY, "20000.00"),
                inflow(THIRD_SAVINGS, "in-2", OTHER_DAY, "20000.00"));

        assertThat(useCase(store).detectInternalTransfers()).isEqualTo(new TransferDetectionResult(2, 2));
    }

    @Test
    void aSecondRunFindsNothingNewAndWritesNothing() {
        FakeTransferStore store = new FakeTransferStore().withMovements(
                outflow(SAVINGS, "out", DAY, "150000.00"),
                inflow(OTHER_SAVINGS, "in", DAY, "150000.00"));
        DetectInternalTransfersUseCase useCase = useCase(store);
        useCase.detectInternalTransfers();

        TransferDetectionResult second = useCase.detectInternalTransfers();

        assertThat(second).isEqualTo(new TransferDetectionResult(0, 1));
        assertThat(store.savedBatchSizes).containsExactly(1);
        assertThat(store.allMatches()).hasSize(1);
    }

    @Test
    void aNewPairFoundLaterAddsToTheActiveCount() {
        FakeTransferStore store = new FakeTransferStore().withMovements(
                outflow(SAVINGS, "out-1", DAY, "150000.00"),
                inflow(OTHER_SAVINGS, "in-1", DAY, "150000.00"));
        DetectInternalTransfersUseCase useCase = useCase(store);
        useCase.detectInternalTransfers();
        store.withMovements(
                outflow(SAVINGS, "out-2", OTHER_DAY, "20000.00"),
                inflow(THIRD_SAVINGS, "in-2", OTHER_DAY, "20000.00"));

        assertThat(useCase.detectInternalTransfers()).isEqualTo(new TransferDetectionResult(1, 2));
    }

    @Test
    void aRemovedPairIsNeverCreatedAgain() {
        TransferCandidate out = outflow(SAVINGS, "out", DAY, "150000.00");
        TransferCandidate in = inflow(OTHER_SAVINGS, "in", DAY, "150000.00");
        FakeTransferStore store = new FakeTransferStore().withMovements(out, in);
        DetectInternalTransfersUseCase useCase = useCase(store);
        useCase.detectInternalTransfers();
        UUID matchId = store.allMatches().get(0).id();
        store.markRemoved(matchId, NOW);

        TransferDetectionResult again = useCase.detectInternalTransfers();

        assertThat(again).isEqualTo(new TransferDetectionResult(0, 0));
        assertThat(store.allMatches()).singleElement()
                .satisfies(match -> assertThat(match.status()).isEqualTo(TransferMatchStatus.REMOVED));
        assertThat(store.savedBatchSizes).containsExactly(1);
    }

    @Test
    void aRunWithoutMovementsCreatesNothing() {
        FakeTransferStore store = new FakeTransferStore();

        assertThat(useCase(store).detectInternalTransfers()).isEqualTo(new TransferDetectionResult(0, 0));
        assertThat(store.savedBatchSizes).isEmpty();
    }

    @Test
    void movementsThatDoNotAgreeOnTheAmountAreNotRegistered() {
        FakeTransferStore store = new FakeTransferStore().withMovements(
                outflow(SAVINGS, "out", DAY, "150000.00"),
                inflow(OTHER_SAVINGS, "in", DAY, "150000.01"));

        assertThat(useCase(store).detectInternalTransfers()).isEqualTo(new TransferDetectionResult(0, 0));
        assertThat(store.allMatches()).isEmpty();
    }
}
