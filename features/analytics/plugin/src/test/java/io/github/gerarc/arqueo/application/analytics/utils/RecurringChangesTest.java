package io.github.gerarc.arqueo.application.analytics.utils;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringChange;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringChangeKind;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/** Invented monthly subscriptions. */
class RecurringChangesTest {

    private static FlowRow charge(String name, int month, String amount) {
        return new FlowRow(UUID.randomUUID(), UUID.randomUUID(), LocalDate.of(2031, month, 5),
                Money.of(amount, "USD"), TransactionType.PURCHASE, false, name);
    }

    @Test
    void aSubscriptionThatCostsMoreAndOneThatStoppedAreReported() {
        List<FlowRow> rows = new ArrayList<>();
        for (int month = 1; month <= 11; month++) {
            rows.add(charge("Music", month, month < 11 ? "-10.00" : "-12.00"));
            if (month <= 4) {
                rows.add(charge("Gym", month, "-30.00"));
            }
        }
        SummaryQuery query = new SummaryQuery(Currency.getInstance("USD"),
                new DateRange(LocalDate.of(2031, 1, 1), LocalDate.of(2031, 12, 31)));

        List<RecurringChange> changes = RecurringCalculator.calculate(query, rows, Money.of("0.00", "USD")).changes();

        assertThat(changes).extracting(RecurringChange::kind, RecurringChange::description)
                .containsExactly(tuple(RecurringChangeKind.PRICE_UP, "Music"),
                        tuple(RecurringChangeKind.STOPPED, "Gym"));
    }
}
