package io.github.gerarc.arqueo.application.movement.utils;

import io.github.gerarc.arqueo.domain.movement.model.MovementDirection;
import io.github.gerarc.arqueo.domain.movement.model.MovementFilter;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class MovementFiltersExtensionTest {

    private static final UUID ACCOUNT = FactIds.account("example-bank", "SAVINGS", "f".repeat(64));

    private static MovementView view(String description, String amount, TransactionType type, boolean internal,
            boolean anomaly) {
        return new MovementView(FactIds.movement(ACCOUNT, description + amount), ACCOUNT,
                LocalDate.of(2025, 3, 10), Money.of(amount, "COP"), description, Optional.empty(),
                List.of(new SourceRef("1".repeat(64), 1, 1)), type, internal, anomaly);
    }

    private static MovementFilter filter(Set<TransactionType> types, Optional<BigDecimal> min,
            Optional<BigDecimal> max, boolean excludeInternal, boolean anomaliesOnly) {
        return new MovementFilter(Optional.empty(), MovementDirection.ALL, types, min, max, excludeInternal,
                anomaliesOnly);
    }

    @Test
    void theTypesFilterKeepsOnlyTheChosenTypes() {
        MovementFilter purchases = filter(Set.of(TransactionType.PURCHASE), Optional.empty(), Optional.empty(),
                false, false);

        assertThat(MovementFilters.matches(view("Compra", "-10.00", TransactionType.PURCHASE, false, false),
                purchases)).isTrue();
        assertThat(MovementFilters.matches(view("Cargo", "-10.00", TransactionType.MANAGEMENT_FEE, false, false),
                purchases)).isFalse();
    }

    @Test
    void minAndMaxAmountCompareTheAbsoluteAmount() {
        MovementView payment = view("Pago", "-150.00", TransactionType.UNCLASSIFIED, false, false);
        MovementView deposit = view("Abono", "150.00", TransactionType.UNCLASSIFIED, false, false);
        MovementFilter atLeast100 = filter(Set.of(), Optional.of(new BigDecimal("100")), Optional.empty(), false,
                false);
        MovementFilter atMost100 = filter(Set.of(), Optional.empty(), Optional.of(new BigDecimal("100")), false,
                false);

        assertThat(MovementFilters.matches(payment, atLeast100)).isTrue();
        assertThat(MovementFilters.matches(deposit, atLeast100)).isTrue();
        assertThat(MovementFilters.matches(payment, atMost100)).isFalse();
        assertThat(MovementFilters.matches(deposit, atMost100)).isFalse();
    }

    @Test
    void excludeInternalDropsTheInternalTransferMovements() {
        MovementFilter excluding = filter(Set.of(), Optional.empty(), Optional.empty(), true, false);

        assertThat(MovementFilters.matches(view("Traslado", "-80.00", TransactionType.INTERNAL_TRANSFER, true, false),
                excluding)).isFalse();
        assertThat(MovementFilters.matches(view("Compra", "-80.00", TransactionType.PURCHASE, false, false),
                excluding)).isTrue();
    }

    @Test
    void anomaliesOnlyKeepsOnlyTheFlaggedViews() {
        MovementFilter anomalies = filter(Set.of(), Optional.empty(), Optional.empty(), false, true);

        assertThat(MovementFilters.matches(view("Compra", "-900.00", TransactionType.PURCHASE, false, true),
                anomalies)).isTrue();
        assertThat(MovementFilters.matches(view("Compra", "-90.00", TransactionType.PURCHASE, false, false),
                anomalies)).isFalse();
    }
}
