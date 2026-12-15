package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.event.adapter;

import io.github.gerarc.arqueo.domain.importing.model.AlreadyImported;
import io.github.gerarc.arqueo.domain.importing.model.ImportEnded;
import io.github.gerarc.arqueo.domain.importing.model.ImportReport;
import io.github.gerarc.arqueo.pluginapi.domain.event.model.EventSubscription;
import io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImportFinished;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EventBusAdapterTest {

    @Test
    void everySubscriptionOfTheTypeIsToldEvenWhenAnEarlierOneFails() {
        EventBusAdapter bus = new EventBusAdapter();
        List<ImportFinished> told = new ArrayList<>();
        bus.subscribe(List.of(
                new EventSubscription<>("synthetic.failing", ImportFinished.class, event -> {
                    throw new IllegalStateException("a listener that fails");
                }),
                new EventSubscription<>("synthetic.counting", ImportFinished.class, told::add)));

        bus.publish(new ImportEnded(new ImportReport(List.of(new AlreadyImported("a".repeat(64))))));

        assertThat(told).containsExactly(new ImportFinished(0, 1, 0, 0));
    }

    @Test
    void anErrorInAListenerDoesNotEscapeTheBus() {
        EventBusAdapter bus = new EventBusAdapter();
        List<ImportFinished> told = new ArrayList<>();
        bus.subscribe(List.of(
                new EventSubscription<>("synthetic.overflowing", ImportFinished.class, event -> {
                    throw new StackOverflowError();
                }),
                new EventSubscription<>("synthetic.counting", ImportFinished.class, told::add)));

        bus.publish(new ImportEnded(new ImportReport(List.of(new AlreadyImported("a".repeat(64))))));

        assertThat(told).hasSize(1);
    }
}
