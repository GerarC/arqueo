package io.github.gerarc.arqueo.domain.taxentry.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.util.Objects;
import java.util.UUID;

/** Request to change a manual entry: every field is replaced. */
public record UpdateTaxEntryCommand(UUID id, int year, TaxEntryBlock block, String concept, Money amount,
        String reference) {

    public UpdateTaxEntryCommand {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(block, "block");
        Objects.requireNonNull(concept, "concept");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(reference, "reference");
    }
}
