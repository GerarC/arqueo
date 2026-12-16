package io.github.gerarc.arqueo.domain.importing.model;

import io.github.gerarc.arqueo.domain.shared.model.DomainEvent;

import java.util.Objects;

/** An import ended and its data is stored. */
public record ImportEnded(ImportReport report) implements DomainEvent {

    public ImportEnded {
        Objects.requireNonNull(report, "report");
    }
}
