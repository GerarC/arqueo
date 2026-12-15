package io.github.gerarc.arqueo.domain.shared.spi;

import io.github.gerarc.arqueo.domain.shared.model.DomainEvent;

/**
 * Tells whoever listens (the plugins) that something happened. Publishing never fails the work that published: an
 * implementation keeps the failures of its listeners to itself.
 */
public interface EventPublisherPort {

    void publish(DomainEvent event);

    /** Nobody listens. */
    static EventPublisherPort none() {
        return event -> { };
    }
}
