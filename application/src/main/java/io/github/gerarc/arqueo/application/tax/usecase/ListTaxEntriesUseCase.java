package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.domain.tax.api.ListTaxEntriesServicePort;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntry;
import io.github.gerarc.arqueo.domain.tax.spi.TaxEntryQueryPort;

import java.util.List;
import java.util.Objects;

/** Lists the manual entries of a taxable year. */
public final class ListTaxEntriesUseCase implements ListTaxEntriesServicePort {

    private final TaxEntryQueryPort entries;

    public ListTaxEntriesUseCase(TaxEntryQueryPort entries) {
        this.entries = Objects.requireNonNull(entries, "entries");
    }

    @Override
    public List<TaxEntry> listTaxEntries(int year) {
        return entries.findByYear(year);
    }
}
