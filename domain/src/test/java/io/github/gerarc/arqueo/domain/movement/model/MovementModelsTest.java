package io.github.gerarc.arqueo.domain.movement.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MovementModelsTest {

    private static final UUID ACCOUNT = FactIds.account("example-bank", "SAVINGS", "a".repeat(64));

    @Test
    void theNoneFilterHasNoTextAndAllDirections() {
        MovementFilter none = MovementFilter.none();

        assertThat(none.text()).isEmpty();
        assertThat(none.direction()).isEqualTo(MovementDirection.ALL);
    }

    @Test
    void aFilterRequiresItsTextAndDirectionNotNull() {
        assertThatThrownBy(() -> new MovementFilter(null, MovementDirection.ALL))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new MovementFilter(Optional.empty(), null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void aMovementViewNeedsAtLeastOneSource() {
        assertThatThrownBy(() -> view(List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("a movement has at least one source");
    }

    @Test
    void aMovementViewKeepsACopyOfItsSourcesAndTheyAreReadOnly() {
        List<SourceRef> sources = new ArrayList<>(List.of(new SourceRef("1".repeat(64), 1, 3)));
        MovementView movement = view(sources);

        sources.clear();

        assertThat(movement.sources()).hasSize(1);
        assertThatThrownBy(() -> movement.sources().add(new SourceRef("2".repeat(64), 1, 1)))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void aMovementListKeepsACopyOfItsRows() {
        List<MovementView> rows = new ArrayList<>(List.of(view(List.of(new SourceRef("1".repeat(64), 1, 1)))));
        MovementList list = new MovementList(rows, true);

        rows.clear();

        assertThat(list.rows()).hasSize(1);
        assertThat(list.truncated()).isTrue();
    }

    private static MovementView view(List<SourceRef> sources) {
        return new MovementView(FactIds.movement(ACCOUNT, "row"), ACCOUNT, LocalDate.of(2025, 2, 2),
                Money.of("-4.00", "COP"), "Row", Optional.empty(), sources);
    }
}
