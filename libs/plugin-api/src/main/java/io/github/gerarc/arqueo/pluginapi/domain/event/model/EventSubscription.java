package io.github.gerarc.arqueo.pluginapi.domain.event.model;

import io.github.gerarc.arqueo.pluginapi.domain.event.spi.EventListener;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;

import java.util.Objects;

import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_EVENT;

/**
 * Subscribes to one type of event of the contract. The plugin must declare the permission the event type names; a
 * plugin that subscribes without it, or to a type that is not an event of the contract, fails to load.
 *
 * @param id       unique among the subscriptions, prefix it with your plugin's name
 * @param type     the event type, for example {@code ImportFinished.class}
 * @param listener what is told
 * @param <E>      the type of event
 */
public record EventSubscription<E extends ArqueoEvent>(String id, Class<E> type, EventListener<E> listener)
        implements Contribution {

    public EventSubscription {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(listener, "listener");
    }

    @Override
    public String kind() {
        return KIND_EVENT;
    }

    /** Tells the listener when the event is of the subscribed type; nothing otherwise. */
    public void deliver(ArqueoEvent event) {
        if (type.isInstance(event)) {
            listener.on(type.cast(event));
        }
    }
}
