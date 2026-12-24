package io.github.gerarc.arqueo.application.shared.service.impl;

import io.github.gerarc.arqueo.application.shared.handler.EventBus;
import io.github.gerarc.arqueo.domain.shared.api.Events;

import java.util.function.Consumer;

/** The event bus for one plugin, so that its subscriptions leave with it. */
public final class PluginEvents implements Events {

    private final String pluginId;
    private final EventBus bus;
    private final Consumer<Object> publisher;

    public PluginEvents(String pluginId, EventBus bus, Consumer<Object> publisher) {
        this.pluginId = pluginId;
        this.bus = bus;
        this.publisher = publisher;
    }

    @Override
    public void publish(Object event) {
        publisher.accept(event);
    }

    @Override
    public <E> void subscribe(Class<E> eventType, Consumer<E> listener) {
        bus.subscribe(pluginId, eventType, listener);
    }
}
