package io.github.gerarc.arqueo.domain.shared.api;

import java.util.function.Consumer;

/** The kernel's event bus, as one plugin sees it; the kernel provides it. Delivery is synchronous. */
public interface Events {

    /** Gives an event to every subscriber; a failing subscriber never affects the publisher. */
    void publish(Object event);

    /** Listens to events of a type; the subscription lasts as long as the plugin runs. */
    <E> void subscribe(Class<E> eventType, Consumer<E> listener);
}
