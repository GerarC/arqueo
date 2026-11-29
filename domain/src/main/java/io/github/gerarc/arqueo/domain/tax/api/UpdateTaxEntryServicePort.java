package io.github.gerarc.arqueo.domain.tax.api;

import io.github.gerarc.arqueo.domain.tax.model.TaxEntry;
import io.github.gerarc.arqueo.domain.tax.model.UpdateTaxEntryCommand;

/** Changes a manual entry. */
public interface UpdateTaxEntryServicePort {

    TaxEntry updateTaxEntry(UpdateTaxEntryCommand command);
}
