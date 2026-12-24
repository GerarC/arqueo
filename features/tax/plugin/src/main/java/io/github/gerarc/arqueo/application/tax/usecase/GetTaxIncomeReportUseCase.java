package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.domain.taxentry.api.ListTaxEntriesServicePort;
import io.github.gerarc.arqueo.domain.statement.api.FindStatementOverviewsServicePort;
import io.github.gerarc.arqueo.application.tax.service.YearFlows;
import io.github.gerarc.arqueo.application.tax.utils.IncomeCalculator;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxIncomeReportServicePort;
import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntry;
import io.github.gerarc.arqueo.domain.tax.model.TaxIncomeReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.spi.TaxParametersPort;

import java.util.List;
import java.util.Objects;

/** Builds the income and withholdings of a year from the statements and the manual entries. */
public final class GetTaxIncomeReportUseCase implements GetTaxIncomeReportServicePort {

    private final FindStatementOverviewsServicePort statements;
    private final YearFlows yearFlows;
    private final ListTaxEntriesServicePort entries;
    private final TaxParametersPort parameters;

    public GetTaxIncomeReportUseCase(FindStatementOverviewsServicePort statements, YearFlows yearFlows, ListTaxEntriesServicePort entries,
            TaxParametersPort parameters) {
        this.statements = Objects.requireNonNull(statements, "statements");
        this.yearFlows = Objects.requireNonNull(yearFlows, "yearFlows");
        this.entries = Objects.requireNonNull(entries, "entries");
        this.parameters = Objects.requireNonNull(parameters, "parameters");
    }

    @Override
    public TaxIncomeReport getTaxIncomeReport(int year) {
        TaxParameters params = parameters.find(year).orElseGet(() -> TaxParameters.blank(year));
        List<TaxEntry> manual = entries.listTaxEntries(year);
        return IncomeCalculator.calculate(year, manual,
                yearFlows.load(year, statements.findStatementOverviews()), params);
    }
}
