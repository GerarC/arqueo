package io.github.gerarc.arqueo.application.movement.utils;

import io.github.gerarc.arqueo.domain.movement.model.CategorySelection;
import io.github.gerarc.arqueo.domain.movement.model.MovementDirection;
import io.github.gerarc.arqueo.domain.movement.model.MovementFilter;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class MovementFiltersTest {

    private static final UUID ACCOUNT = FactIds.account("example-bank", "SAVINGS", "a".repeat(64));

    private static MovementView view(String description, String amount) {
        return new MovementView(FactIds.movement(ACCOUNT, description + amount), ACCOUNT,
                LocalDate.of(2025, 3, 10), Money.of(amount, "COP"), description, Optional.empty(),
                List.of(new SourceRef("1".repeat(64), 1, 1)));
    }

    private static MovementFilter direction(MovementDirection direction) {
        return new MovementFilter(Optional.empty(), direction);
    }

    private static MovementFilter text(String text) {
        return new MovementFilter(Optional.of(text), MovementDirection.ALL);
    }

    @Test
    void theAllDirectionKeepsZeroAndBothSignedAmounts() {
        assertThat(MovementFilters.matches(view("Zero", "0.00"), direction(MovementDirection.ALL))).isTrue();
        assertThat(MovementFilters.matches(view("In", "10.00"), direction(MovementDirection.ALL))).isTrue();
        assertThat(MovementFilters.matches(view("Out", "-10.00"), direction(MovementDirection.ALL))).isTrue();
    }

    @Test
    void theInflowsDirectionKeepsOnlyPositiveAmounts() {
        MovementFilter inflows = direction(MovementDirection.INFLOWS);

        assertThat(MovementFilters.matches(view("In", "10.00"), inflows)).isTrue();
        assertThat(MovementFilters.matches(view("Out", "-10.00"), inflows)).isFalse();
        assertThat(MovementFilters.matches(view("Zero", "0.00"), inflows)).isFalse();
    }

    @Test
    void theOutflowsDirectionKeepsOnlyNegativeAmounts() {
        MovementFilter outflows = direction(MovementDirection.OUTFLOWS);

        assertThat(MovementFilters.matches(view("Out", "-10.00"), outflows)).isTrue();
        assertThat(MovementFilters.matches(view("In", "10.00"), outflows)).isFalse();
        assertThat(MovementFilters.matches(view("Zero", "0.00"), outflows)).isFalse();
    }

    @Test
    void aBlankTextMatchesEveryDescription() {
        assertThat(MovementFilters.matches(view("Pago Tarjeta", "-5.00"), text(""))).isTrue();
        assertThat(MovementFilters.matches(view("Pago Tarjeta", "-5.00"), text("   "))).isTrue();
    }

    @Test
    void theTextFilterIgnoresCaseAndAccents() {
        MovementView cafe = view("Cafetería Zeta", "-12.00");

        assertThat(MovementFilters.matches(cafe, text("cafeteria"))).isTrue();
        assertThat(MovementFilters.matches(cafe, text("CAFETERÍA"))).isTrue();
        assertThat(MovementFilters.matches(cafe, text("zeta"))).isTrue();
    }

    @Test
    void theTextFilterMatchesAPartOfTheDescription() {
        MovementView payment = view("Pago Tarjeta", "-30.00");

        assertThat(MovementFilters.matches(payment, text("tarjeta"))).isTrue();
        assertThat(MovementFilters.matches(payment, text("pago"))).isTrue();
        assertThat(MovementFilters.matches(payment, text("transferencia"))).isFalse();
    }

    @Test
    void theTextAndDirectionMustBothMatch() {
        MovementFilter inflowsWithText = new MovementFilter(Optional.of("tarjeta"), MovementDirection.INFLOWS);

        assertThat(MovementFilters.matches(view("Pago Tarjeta", "-30.00"), inflowsWithText)).isFalse();
        assertThat(MovementFilters.matches(view("Pago Tarjeta", "30.00"), inflowsWithText)).isTrue();
    }

    @Test
    void theCategoryFilterKeepsOneCategoryOrOnlyTheUncategorised() {
        UUID groceries = UUID.randomUUID();
        MovementView uncategorised = view("Plain", "-10.00");
        MovementView categorised = new MovementView(uncategorised.movementId(), ACCOUNT, uncategorised.date(),
                uncategorised.amount(), uncategorised.description(), Optional.empty(), uncategorised.sources(),
                uncategorised.type(), false, false, Optional.of(groceries));

        assertThat(MovementFilters.matches(categorised, category(Optional.of(groceries)))).isTrue();
        assertThat(MovementFilters.matches(uncategorised, category(Optional.of(groceries)))).isFalse();
        assertThat(MovementFilters.matches(uncategorised, category(Optional.empty()))).isTrue();
        assertThat(MovementFilters.matches(categorised, category(Optional.empty()))).isFalse();
    }

    private static MovementFilter category(Optional<UUID> category) {
        return new MovementFilter(Optional.empty(), MovementDirection.ALL, Set.of(), Optional.empty(),
                Optional.empty(), false, false, Optional.of(new CategorySelection(category)));
    }
}
