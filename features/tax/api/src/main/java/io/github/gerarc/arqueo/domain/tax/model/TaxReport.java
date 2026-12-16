package io.github.gerarc.arqueo.domain.tax.model;

import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntry;
import java.util.List;
import java.util.Optional;

/**
 * Everything the tax window shows and exports for one year. A section that needs a parameter the year's file leaves
 * empty is absent (filing, simulation) and a warning names the parameter; the rest of the report is still built. The
 * checklist holds codes of documents to gather; the UI translates them.
 */
public record TaxReport(int year, TaxParameters parameters, Optional<FilingObligationReport> filing,
        EquityReport equity, TaxIncomeReport income, Optional<TaxSimulation> simulation, List<TaxEntry> entries,
        List<String> checklist, List<TaxWarning> warnings) {

    public TaxReport {
        entries = List.copyOf(entries);
        checklist = List.copyOf(checklist);
        warnings = List.copyOf(warnings);
    }
}
