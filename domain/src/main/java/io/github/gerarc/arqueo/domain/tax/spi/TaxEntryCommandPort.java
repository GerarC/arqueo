package io.github.gerarc.arqueo.domain.tax.spi;

import io.github.gerarc.arqueo.domain.tax.model.TaxEntry;
import java.time.Instant;
import java.util.UUID;

/** Writes of the manual tax entries. */
public interface TaxEntryCommandPort {

    void save(TaxEntry entry, Instant at);

    void remove(UUID entryId, Instant at);
}
