package io.github.gerarc.arqueo.domain.tax.api;

import java.util.UUID;

/** Removes a manual entry. */
public interface RemoveTaxEntryServicePort {

    void removeTaxEntry(UUID entryId);
}
