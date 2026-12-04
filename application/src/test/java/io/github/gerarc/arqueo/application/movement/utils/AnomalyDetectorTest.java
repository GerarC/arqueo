package io.github.gerarc.arqueo.application.movement.utils;

import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AnomalyDetectorTest {

    private static final UUID ACCOUNT = FactIds.account("example-bank", "SAVINGS", "e".repeat(64));

    private final List<MovementView> views = new ArrayList<>();

    private UUID add(String description, String amount, TransactionType type) {
        UUID id = FactIds.movement(ACCOUNT, description + "|" + amount + "|" + views.size());
        views.add(new MovementView(id, ACCOUNT, LocalDate.of(2025, 3, 10), Money.of(amount, "COP"), description,
                Optional.empty(), List.of(new SourceRef("1".repeat(64), 1, views.size() + 1)), type, false, false));
        return id;
    }

    @Test
    void flagsOnlyTheAmountFarAboveItsDescriptionGroup() {
        add("Compra Uno", "-100.00", TransactionType.UNCLASSIFIED);
        add("Compra Uno", "-110.00", TransactionType.UNCLASSIFIED);
        add("Compra Uno", "-90.00", TransactionType.UNCLASSIFIED);
        add("Compra Uno", "-105.00", TransactionType.UNCLASSIFIED);
        add("Compra Uno", "-95.00", TransactionType.UNCLASSIFIED);
        UUID big = add("Compra Uno", "-1000.00", TransactionType.UNCLASSIFIED);
        add("Compra Uno", "-100.00", TransactionType.UNCLASSIFIED);

        assertThat(AnomalyDetector.anomalies(views)).containsExactly(big);
    }

    @Test
    void aHugeAmountAmongEqualOnesStillStandsOut() {
        for (int i = 0; i < 4; i++) {
            add("Cuota Fija", "-100.00", TransactionType.UNCLASSIFIED);
        }
        UUID huge = add("Cuota Fija", "-5000.00", TransactionType.UNCLASSIFIED);

        assertThat(AnomalyDetector.anomalies(views)).containsExactly(huge);
    }

    @Test
    void flagsNothingWhenAllAmountsOfTheGroupAreEqual() {
        for (int i = 0; i < 4; i++) {
            add("Cuota Fija", "-50.00", TransactionType.UNCLASSIFIED);
        }

        assertThat(AnomalyDetector.anomalies(views)).isEmpty();
    }

    @Test
    void doesNotFlagAGroupWithFewerThanThreeSamples() {
        add("Compra Dos", "-100.00", TransactionType.UNCLASSIFIED);
        add("Compra Dos", "-1000.00", TransactionType.UNCLASSIFIED);

        assertThat(AnomalyDetector.anomalies(views)).isEmpty();
    }

    @Test
    void fallsBackToTheTypeGroupWhenTheDescriptionGroupIsTooSmall() {
        add("Compra Tres", "-100.00", TransactionType.PURCHASE);
        add("Compra Cuatro", "-110.00", TransactionType.PURCHASE);
        add("Compra Cinco", "-90.00", TransactionType.PURCHASE);
        add("Compra Seis", "-105.00", TransactionType.PURCHASE);
        add("Compra Siete", "-95.00", TransactionType.PURCHASE);
        add("Compra Ocho", "-100.00", TransactionType.PURCHASE);
        UUID big = add("Compra Nueve", "-5000.00", TransactionType.PURCHASE);

        assertThat(AnomalyDetector.anomalies(views)).containsExactly(big);
    }

    @Test
    void keepsIncomeAndExpenseWithTheSameDescriptionInSeparateGroups() {
        add("Abono Dos", "100.00", TransactionType.UNCLASSIFIED);
        add("Abono Dos", "110.00", TransactionType.UNCLASSIFIED);
        add("Abono Dos", "90.00", TransactionType.UNCLASSIFIED);
        add("Abono Dos", "105.00", TransactionType.UNCLASSIFIED);
        add("Abono Dos", "95.00", TransactionType.UNCLASSIFIED);
        add("Abono Dos", "100.00", TransactionType.UNCLASSIFIED);
        add("Abono Dos", "-5000.00", TransactionType.UNCLASSIFIED);

        // Together, the expense would be the outlier of the seven; apart, it has no group to compare with.
        assertThat(AnomalyDetector.anomalies(views)).isEmpty();
    }
}
