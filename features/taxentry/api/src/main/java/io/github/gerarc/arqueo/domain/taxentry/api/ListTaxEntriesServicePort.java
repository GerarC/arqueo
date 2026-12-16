package io.github.gerarc.arqueo.domain.taxentry.api;

import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntry;

import java.util.List;

/** Lists the manual entries of a taxable year. */
public interface ListTaxEntriesServicePort {

    List<TaxEntry> listTaxEntries(int year);
}
