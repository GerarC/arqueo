package io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.movement.controller;

import io.github.gerarc.arqueo.domain.movement.api.QueryMovementsServicePort;
import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.pluginapi.domain.movement.model.MovementPage;
import io.github.gerarc.arqueo.pluginapi.domain.movement.model.MovementRequest;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ReadMovementsControllerTest {

    @Test
    void aPluginGetsTheMovementsInTheContractModelAndTheTextFilterIsPassedOn() {
        MovementView row = new MovementView(UUID.randomUUID(), UUID.randomUUID(), LocalDate.of(2031, 2, 3),
                Money.of("-12.50", "USD"), "Shop", Optional.empty(), List.of(new SourceRef("a".repeat(64), 1, 1)));
        QueryMovementsServicePort port = query -> {
            assertThat(query.filter().text()).contains("shop");
            assertThat(query.range().from()).isEqualTo(LocalDate.of(2031, 2, 1));
            return new MovementList(List.of(row), true);
        };

        MovementPage page = new ReadMovementsController(port).movements(new MovementRequest(LocalDate.of(2031, 2, 1),
                LocalDate.of(2031, 2, 28), Optional.of("shop")));

        assertThat(page.truncated()).isTrue();
        assertThat(page.rows()).singleElement().satisfies(info -> {
            assertThat(info.amount()).isEqualByComparingTo("-12.50");
            assertThat(info.currency()).isEqualTo("USD");
            assertThat(info.description()).isEqualTo("Shop");
        });
    }
}
