package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.domain.taxentry.api.ListTaxEntriesServicePort;
import io.github.gerarc.arqueo.domain.statement.api.FindStatementOverviewsServicePort;
import io.github.gerarc.arqueo.application.tax.utils.EquityCalculator;
import io.github.gerarc.arqueo.domain.tax.api.GetEquityReportServicePort;
import io.github.gerarc.arqueo.domain.tax.model.EquityReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.spi.TaxParametersPort;

import java.util.Objects;

/** Builds the gross equity and the debts at 31 December from the stored statements and the manual entries. */
public final class GetEquityReportUseCase implements GetEquityReportServicePort {

    private final FindStatementOverviewsServicePort statements;
    private final ListTaxEntriesServicePort entries;
    private final TaxParametersPort parameters;

    public GetEquityReportUseCase(FindStatementOverviewsServicePort statements, ListTaxEntriesServicePort entries,
            TaxParametersPort parameters) {
        this.statements = Objects.requireNonNull(statements, "statements");
        this.entries = Objects.requireNonNull(entries, "entries");
        this.parameters = Objects.requireNonNull(parameters, "parameters");
    }

    @Override
    public EquityReport getEquityReport(int year) {
        TaxParameters params = parameters.find(year).orElseGet(() -> TaxParameters.blank(year));
        return EquityCalculator.calculate(year, statements.findStatementOverviews(), entries.listTaxEntries(year), params);
    }
}
