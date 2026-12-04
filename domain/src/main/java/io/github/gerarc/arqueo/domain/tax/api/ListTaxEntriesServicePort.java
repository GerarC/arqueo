package io.github.gerarc.arqueo.domain.tax.api;

import io.github.gerarc.arqueo.domain.tax.model.TaxEntry;

import java.util.List;

/** Lists the manual entries of a taxable year. */
public interface ListTaxEntriesServicePort {

    List<TaxEntry> listTaxEntries(int year);
}
