package io.github.gerarc.arqueo.application.transfer.utils;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.transfer.model.TransferCandidate;
import io.github.gerarc.arqueo.domain.transfer.model.TransferPair;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Invented data: made-up accounts, descriptions and amounts. */
class TransferMatcherTest {

    private static final UUID SAVINGS = FactIds.account("example-bank", "SAVINGS", "a".repeat(64));
    private static final UUID OTHER_SAVINGS = FactIds.account("example-bank", "SAVINGS", "b".repeat(64));
    private static final UUID THIRD_SAVINGS = FactIds.account("example-bank", "SAVINGS", "c".repeat(64));
    private static final UUID CARD = FactIds.account("example-card", "CREDIT_CARD", "d".repeat(64));
    private static final LocalDate DAY = LocalDate.of(2026, 2, 10);
    private static final LocalDate OTHER_DAY = LocalDate.of(2026, 2, 11);

    private static TransferCandidate movement(UUID account, String label, LocalDate date, String amount,
            String currency) {
        return new TransferCandidate(FactIds.movement(account, label), account, date,
                Money.of(amount, currency), "transferencia ejemplo");
    }

    private static TransferCandidate out(UUID account, String label, String amount) {
        return movement(account, label, DAY, "-" + amount, "COP");
    }

    private static TransferCandidate in(UUID account, String label, String amount) {
        return movement(account, label, DAY, amount, "COP");
    }

    private static List<TransferPair> match(TransferCandidate... candidates) {
        return TransferMatcher.match(List.of(candidates), Set.of());
    }

    @Test
    void anOutflowAndAnInflowOfTheSameAmountAndDayInTwoAccountsArePaired() {
        TransferCandidate outflow = out(SAVINGS, "out", "150000.00");
        TransferCandidate inflow = in(OTHER_SAVINGS, "in", "150000.00");

        List<TransferPair> pairs = match(outflow, inflow);

        assertThat(pairs).containsExactly(new TransferPair(outflow.movementId(), inflow.movementId()));
    }

    @Test
    void theOutflowIsAlwaysTheNegativeSideEvenWhenItIsListedSecond() {
        TransferCandidate inflow = in(OTHER_SAVINGS, "in", "150000.00");
        TransferCandidate outflow = out(SAVINGS, "out", "150000.00");

        List<TransferPair> pairs = match(inflow, outflow);

        assertThat(pairs).containsExactly(new TransferPair(outflow.movementId(), inflow.movementId()));
    }

    @Test
    void aDifferentDayOrAmountNeverPairs() {
        assertThat(TransferMatcher.match(List.of(
                out(SAVINGS, "out", "150000.00"),
                movement(OTHER_SAVINGS, "in", OTHER_DAY, "150000.00", "COP")), Set.of())).isEmpty();
        assertThat(match(out(SAVINGS, "out", "150000.00"), in(OTHER_SAVINGS, "in", "150000.01"))).isEmpty();
    }

    @Test
    void twoMovementsOfTheSameSignNeverPair() {
        assertThat(match(out(SAVINGS, "out", "150000.00"), out(OTHER_SAVINGS, "out2", "150000.00"))).isEmpty();
        assertThat(match(in(SAVINGS, "in", "150000.00"), in(OTHER_SAVINGS, "in2", "150000.00"))).isEmpty();
    }

    @Test
    void aMovementOfTheSameAccountNeverPairsWithItself() {
        assertThat(match(out(SAVINGS, "out", "150000.00"), in(SAVINGS, "in", "150000.00"))).isEmpty();
    }

    @Test
    void aDifferentCurrencyNeverPairs() {
        assertThat(TransferMatcher.match(List.of(
                out(SAVINGS, "out", "150.00"),
                movement(OTHER_SAVINGS, "in", DAY, "150.00", "USD")), Set.of())).isEmpty();
    }

    @Test
    void zeroAmountsAreIgnoredOnBothSides() {
        assertThat(match(movement(SAVINGS, "zero-out", DAY, "0.00", "COP"),
                movement(OTHER_SAVINGS, "zero-in", DAY, "0.00", "COP"))).isEmpty();
    }

    @Test
    void anInflowIsUsedOnceEvenWhenTwoOutflowsMatchIt() {
        TransferCandidate first = out(SAVINGS, "out-1", "150000.00");
        TransferCandidate second = out(THIRD_SAVINGS, "out-2", "150000.00");
        TransferCandidate inflow = in(OTHER_SAVINGS, "in", "150000.00");

        List<TransferPair> pairs = match(first, second, inflow);

        assertThat(pairs).hasSize(1);
        assertThat(pairs.get(0).inflowMovementId()).isEqualTo(inflow.movementId());
    }

    @Test
    void anOutflowIsUsedOnceEvenWhenTwoInflowsMatchIt() {
        TransferCandidate outflow = out(SAVINGS, "out", "150000.00");
        TransferCandidate first = in(OTHER_SAVINGS, "in-1", "150000.00");
        TransferCandidate second = in(THIRD_SAVINGS, "in-2", "150000.00");

        List<TransferPair> pairs = match(outflow, first, second);

        assertThat(pairs).hasSize(1);
        assertThat(pairs.get(0).outflowMovementId()).isEqualTo(outflow.movementId());
    }

    @Test
    void severalPairsOfTheSameAmountAndDayAreEachUsedOnceAndTheOutcomeDoesNotDependOnTheInputOrder() {
        List<TransferCandidate> candidates = new ArrayList<>(List.of(
                out(SAVINGS, "out-1", "50000.00"),
                out(THIRD_SAVINGS, "out-2", "50000.00"),
                in(OTHER_SAVINGS, "in-1", "50000.00"),
                in(CARD, "in-2", "50000.00")));
        List<TransferPair> forward = TransferMatcher.match(candidates, Set.of());
        Collections.reverse(candidates);
        List<TransferPair> backward = TransferMatcher.match(candidates, Set.of());

        assertThat(forward).hasSize(2);
        assertThat(forward.stream().map(TransferPair::outflowMovementId).distinct()).hasSize(2);
        assertThat(forward.stream().map(TransferPair::inflowMovementId).distinct()).hasSize(2);
        assertThat(backward).isEqualTo(forward);
    }

    @Test
    void anExcludedPairIsNeverProducedButAnotherInflowCanTakeItsPlace() {
        TransferCandidate outflow = out(SAVINGS, "out", "150000.00");
        TransferCandidate rejected = in(OTHER_SAVINGS, "in-rejected", "150000.00");
        TransferCandidate other = in(CARD, "in-other", "150000.00");
        TransferPair excluded = new TransferPair(outflow.movementId(), rejected.movementId());

        List<TransferPair> pairs = TransferMatcher.match(List.of(outflow, rejected, other), Set.of(excluded));

        assertThat(pairs).containsExactly(new TransferPair(outflow.movementId(), other.movementId()));
    }

    @Test
    void anExcludedPairAloneProducesNothing() {
        TransferCandidate outflow = out(SAVINGS, "out", "150000.00");
        TransferCandidate inflow = in(OTHER_SAVINGS, "in", "150000.00");
        TransferPair excluded = new TransferPair(outflow.movementId(), inflow.movementId());

        assertThat(TransferMatcher.match(List.of(outflow, inflow), Set.of(excluded))).isEmpty();
    }

    @Test
    void noCandidatesProduceNoPairs() {
        assertThat(TransferMatcher.match(List.of(), Set.of())).isEmpty();
    }
}
