package io.github.gerarc.arqueo.domain.shared.model;

/**
 * The application started or is about to close.
 *
 * @param closing {@code false} when it just started, {@code true} when it is closing
 */
public record AppLifecycleEvent(boolean closing) implements DomainEvent {
}
