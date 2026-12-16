package io.github.gerarc.arqueo.application.taxentry.utils;

import io.github.gerarc.arqueo.application.data.utils.EntitySource;
import io.github.gerarc.arqueo.domain.coverage.api.ListYearsServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.YearEntry;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldType;
import io.github.gerarc.arqueo.domain.taxentry.api.ListTaxEntriesServicePort;
import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntry;

import java.time.Year;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;

import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.ENTITY_TAX_ENTRY;

/**
 * The entries the user typed for the income tax report (assets, debts, withholdings...). Tax data is personal: the
 * concept and the reference are free text and sensitive, and the amount needs its own scope to be read at all.
 */
public final class TaxEntryEntitySource implements EntitySource {

    private static final EntityDescriptor DESCRIPTOR = new EntityDescriptor(ENTITY_TAX_ENTRY, List.of(
            FieldDescriptor.of("id", FieldType.ID),
            FieldDescriptor.of("year", FieldType.INTEGER),
            FieldDescriptor.of("block", FieldType.ENUM),
            FieldDescriptor.sensitive("concept", FieldType.TEXT),
            FieldDescriptor.sensitive("reference", FieldType.TEXT),
            FieldDescriptor.amount("amount", "currency"),
            FieldDescriptor.of("currency", FieldType.TEXT)));

    private final ListYearsServicePort years;
    private final ListTaxEntriesServicePort entries;

    public TaxEntryEntitySource(ListYearsServicePort years, ListTaxEntriesServicePort entries) {
        this.years = Objects.requireNonNull(years, "years");
        this.entries = Objects.requireNonNull(entries, "entries");
    }

    @Override
    public EntityDescriptor descriptor() {
        return DESCRIPTOR;
    }

    @Override
    public List<Map<String, Object>> rows() {
        TreeSet<Integer> candidates = new TreeSet<>(years.listYears().stream().map(YearEntry::year).toList());
        candidates.add(Year.now().getValue());
        return candidates.stream().flatMap(year -> entries.listTaxEntries(year).stream())
                .map(TaxEntryEntitySource::row).toList();
    }

    private static Map<String, Object> row(TaxEntry entry) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", entry.id().toString());
        row.put("year", (long) entry.year());
        row.put("block", entry.block().name());
        row.put("concept", entry.concept());
        row.put("reference", entry.reference());
        row.put("amount", entry.amount().amount());
        row.put("currency", entry.amount().currency().getCurrencyCode());
        return row;
    }
}
