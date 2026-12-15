package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model;

import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class MovementExtrasTest {

    @Test
    void activeCountCountsEachFilterThatIsSet() {
        assertThat(MovementExtras.none().activeCount()).isZero();

        MovementExtras all = new MovementExtras(Set.of(TransactionType.PURCHASE), Optional.of(new BigDecimal("1")),
                Optional.of(new BigDecimal("900")), true, true);
        MovementExtras two = new MovementExtras(Set.of(), Optional.of(new BigDecimal("1")), Optional.empty(),
                true, false);

        assertThat(all.activeCount()).isEqualTo(5);
        assertThat(two.activeCount()).isEqualTo(2);
    }
}
