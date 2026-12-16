package io.github.gerarc.arqueo.domain.importing.model;

import io.github.gerarc.arqueo.domain.shared.model.DomainEvent;

import java.time.LocalDate;

/** One file was imported: which institution, the period it covers and how many movements were new. */
public record StatementImportedEvent(String institution, LocalDate from, LocalDate to, int newMovements)
        implements DomainEvent {
}
