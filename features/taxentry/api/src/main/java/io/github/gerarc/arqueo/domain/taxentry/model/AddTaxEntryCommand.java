package io.github.gerarc.arqueo.domain.taxentry.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.util.Objects;

/** Request to add a manual entry to a taxable year. */
public record AddTaxEntryCommand(int year, TaxEntryBlock block, String concept, Money amount, String reference) {

    public AddTaxEntryCommand {
        Objects.requireNonNull(block, "block");
        Objects.requireNonNull(concept, "concept");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(reference, "reference");
    }
}
