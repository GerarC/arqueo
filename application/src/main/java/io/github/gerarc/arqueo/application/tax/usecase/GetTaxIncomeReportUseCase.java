package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.application.tax.utils.DepurationCalculator;
import io.github.gerarc.arqueo.application.tax.utils.IncomeCalculator;
import io.github.gerarc.arqueo.application.tax.utils.TaxCalculator;
import io.github.gerarc.arqueo.application.tax.utils.YearFlows;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxIncomeReportServicePort;
import io.github.gerarc.arqueo.domain.tax.model.TaxIncomeReport;
import io.github.gerarc.arqueo.domain.tax.model.Depuration;
import io.github.gerarc.arqueo.domain.tax.model.TaxEntry;
import io.github.gerarc.arqueo.domain.tax.model.TaxIncomeReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.spi.TaxEntryQueryPort;
import io.github.gerarc.arqueo.domain.tax.spi.TaxParametersPort;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import java.util.List;
import java.util.Objects;

/** Builds the income and withholdings of a year from the statements and the manual entries. */
public final class GetTaxIncomeReportUseCase implements GetTaxIncomeReportServicePort {

    private final StatementQueryPort statements;
    private final AnalyticsQueryPort analytics;
    private final TaxEntryQueryPort entries;
    private final TaxParametersPort parameters;

    public GetTaxIncomeReportUseCase(StatementQueryPort statements, AnalyticsQueryPort analytics, TaxEntryQueryPort entries,
            TaxParametersPort parameters) {
        this.statements = Objects.requireNonNull(statements, "statements");
        this.analytics = Objects.requireNonNull(analytics, "analytics");
        this.entries = Objects.requireNonNull(entries, "entries");
        this.parameters = Objects.requireNonNull(parameters, "parameters");
    }

    @Override
    public TaxIncomeReport getTaxIncomeReport(int year) {
        TaxParameters params = parameters.find(year).orElseGet(() -> TaxParameters.blank(year));
        List<TaxEntry> manual = entries.findByYear(year);
        TaxIncomeReport income = IncomeCalculator.calculate(year, manual,
                YearFlows.load(year, statements.findOverviews(), analytics), params);
        return income;
    }
}
