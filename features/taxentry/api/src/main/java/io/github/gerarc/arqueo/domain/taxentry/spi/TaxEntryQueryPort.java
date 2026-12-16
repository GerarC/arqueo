package io.github.gerarc.arqueo.domain.taxentry.spi;

import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntry;

import java.util.List;

/** Reads of the manual tax entries. */
public interface TaxEntryQueryPort {

    /** The live entries of the year, in the order they were added. */
    List<TaxEntry> findByYear(int year);
}
