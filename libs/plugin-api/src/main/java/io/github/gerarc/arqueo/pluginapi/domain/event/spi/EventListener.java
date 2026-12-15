package io.github.gerarc.arqueo.pluginapi.domain.event.spi;

import io.github.gerarc.arqueo.pluginapi.domain.event.model.ArqueoEvent;

/**
 * Told about one type of event. It is called on the thread where the event happened, never on the JavaFX thread:
 * return quickly and move slow work to your own thread. A listener that throws is logged; it never affects what
 * Arqueo was doing or the other listeners.
 *
 * @param <E> the type of event
 */
@FunctionalInterface
public interface EventListener<E extends ArqueoEvent> {

    void on(E event);
}
