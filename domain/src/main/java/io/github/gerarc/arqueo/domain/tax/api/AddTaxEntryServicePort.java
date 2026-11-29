package io.github.gerarc.arqueo.domain.tax.api;

import io.github.gerarc.arqueo.domain.tax.model.AddTaxEntryCommand;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntry;

/** Adds a manual entry to a taxable year. */
public interface AddTaxEntryServicePort {

    TaxEntry addTaxEntry(AddTaxEntryCommand command);
}
