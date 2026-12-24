package io.github.gerarc.arqueo.application.tax.model;

import io.github.gerarc.arqueo.domain.tax.model.EquityReport;
import io.github.gerarc.arqueo.domain.tax.model.FilingObligationReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxIncomeReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxSimulation;
import io.github.gerarc.arqueo.domain.tax.model.TaxWarning;
import java.util.List;
import java.util.Optional;

/** The calculated sections of a tax report and the warnings they raise, without repeats. */
public record TaxSections(Optional<FilingObligationReport> filing, EquityReport equity, TaxIncomeReport income,
        Optional<TaxSimulation> simulation, List<TaxWarning> warnings) {
}
