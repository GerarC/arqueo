package io.github.gerarc.arqueo.domain.taxentry.spi;

import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntry;

import java.time.Instant;
import java.util.UUID;

/** Writes of the manual tax entries. */
public interface TaxEntryCommandPort {

    void save(TaxEntry entry, Instant at);

    /** Replaces every field of a live entry. */
    void update(TaxEntry entry, Instant at);

    void remove(UUID entryId, Instant at);
}
