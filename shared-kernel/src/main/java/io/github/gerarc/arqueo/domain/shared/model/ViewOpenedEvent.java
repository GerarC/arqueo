package io.github.gerarc.arqueo.domain.shared.model;

/**
 * The user opened a view.
 *
 * @param viewId the built-in view name or the id of a plugin view
 */
public record ViewOpenedEvent(String viewId) implements DomainEvent {
}
