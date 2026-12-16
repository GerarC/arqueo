package io.github.gerarc.arqueo.domain.taxentry.api;

import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntry;
import io.github.gerarc.arqueo.domain.taxentry.model.UpdateTaxEntryCommand;

/** Changes a manual entry. */
public interface UpdateTaxEntryServicePort {

    TaxEntry updateTaxEntry(UpdateTaxEntryCommand command);
}
