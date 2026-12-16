package io.github.gerarc.arqueo.domain.taxentry.api;

import io.github.gerarc.arqueo.domain.taxentry.model.AddTaxEntryCommand;
import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntry;

/** Adds a manual entry to a taxable year. */
public interface AddTaxEntryServicePort {

    TaxEntry addTaxEntry(AddTaxEntryCommand command);
}
