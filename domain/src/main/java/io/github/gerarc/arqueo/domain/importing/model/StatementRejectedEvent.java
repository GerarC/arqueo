package io.github.gerarc.arqueo.domain.importing.model;

import io.github.gerarc.arqueo.domain.shared.model.DomainEvent;

/** One file was rejected; the code says why (never text of the file). */
public record StatementRejectedEvent(String code) implements DomainEvent {
}
