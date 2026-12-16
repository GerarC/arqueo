package io.github.gerarc.arqueo.domain.taxentry.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.util.Objects;
import java.util.UUID;

/**
 * A figure the user types because no statement holds it (property, a vehicle, a loan). The reference says which
 * document supports it (free text, never a file path).
 */
public record TaxEntry(UUID id, int year, TaxEntryBlock block, String concept, Money amount, String reference) {

    public TaxEntry {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(block, "block");
        Objects.requireNonNull(concept, "concept");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(reference, "reference");
    }
}
