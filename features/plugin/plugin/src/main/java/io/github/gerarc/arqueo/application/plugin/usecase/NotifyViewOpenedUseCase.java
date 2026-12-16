package io.github.gerarc.arqueo.application.plugin.usecase;

import io.github.gerarc.arqueo.domain.plugin.api.NotifyViewOpenedServicePort;
import io.github.gerarc.arqueo.domain.shared.model.ViewOpenedEvent;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;

import java.util.Objects;

/** Publishes that a view was opened, for the plugins that listen. */
public final class NotifyViewOpenedUseCase implements NotifyViewOpenedServicePort {

    private final EventPublisherPort events;

    public NotifyViewOpenedUseCase(EventPublisherPort events) {
        this.events = Objects.requireNonNull(events, "events");
    }

    @Override
    public void notifyViewOpened(String viewId) {
        events.publish(new ViewOpenedEvent(viewId));
    }
}
