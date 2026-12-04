package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model;

import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class DashboardFilterTest {

    private static DashboardFilter filter() {
        return new DashboardFilter(Clock.fixed(Instant.parse("2025-03-14T10:00:00Z"), ZoneOffset.UTC));
    }

    private static MovementExtras someExtras() {
        return new MovementExtras(Set.of(TransactionType.PURCHASE), Optional.of(new BigDecimal("10")),
                Optional.empty(), true, false);
    }

    @Test
    void settingTheMovementExtrasNotifiesTheListenerOnce() {
        DashboardFilter filter = filter();
        int[] notified = {0};
        filter.addChangeListener(() -> notified[0]++);

        filter.setMovementExtras(someExtras());

        assertThat(notified[0]).isEqualTo(1);
    }

    @Test
    void movementExtrasReadBackTheValueThatWasSet() {
        DashboardFilter filter = filter();

        filter.setMovementExtras(someExtras());

        assertThat(filter.movementExtras()).isEqualTo(someExtras());
    }

    @Test
    void clearingWithNoneResetsTheExtrasAndNotifiesOnce() {
        DashboardFilter filter = filter();
        filter.setMovementExtras(someExtras());
        int[] notified = {0};
        filter.addChangeListener(() -> notified[0]++);

        filter.setMovementExtras(MovementExtras.none());

        assertThat(filter.movementExtras()).isEqualTo(MovementExtras.none());
        assertThat(notified[0]).isEqualTo(1);
    }
}
