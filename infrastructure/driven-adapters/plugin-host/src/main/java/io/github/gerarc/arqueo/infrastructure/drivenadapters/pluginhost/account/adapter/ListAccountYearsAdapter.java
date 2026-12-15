package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.account.adapter;

import io.github.gerarc.arqueo.domain.coverage.api.ListYearsServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.YearEntry;
import io.github.gerarc.arqueo.pluginapi.domain.account.api.ListAccountYearsServicePort;

import java.util.List;

/** What a plugin sees of the years with data. */
public final class ListAccountYearsAdapter implements ListAccountYearsServicePort {

    private final ListYearsServicePort listYears;

    public ListAccountYearsAdapter(ListYearsServicePort listYears) {
        this.listYears = listYears;
    }

    @Override
    public List<Integer> years() {
        return listYears.listYears().stream().map(YearEntry::year).toList();
    }
}
