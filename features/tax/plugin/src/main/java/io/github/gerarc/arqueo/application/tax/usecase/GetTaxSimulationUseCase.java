package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.application.tax.utils.DepurationCalculator;
import io.github.gerarc.arqueo.application.tax.utils.IncomeCalculator;
import io.github.gerarc.arqueo.application.tax.utils.TaxCalculator;
import io.github.gerarc.arqueo.application.tax.utils.YearFlows;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxSimulationServicePort;
import io.github.gerarc.arqueo.domain.tax.model.*;
import io.github.gerarc.arqueo.domain.tax.model.Depuration;
import io.github.gerarc.arqueo.domain.tax.model.TaxIncomeReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.model.TaxSimulation;
import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntry;
import io.github.gerarc.arqueo.domain.taxentry.spi.TaxEntryQueryPort;
import io.github.gerarc.arqueo.domain.tax.spi.TaxParametersPort;

import java.util.List;
import java.util.Objects;

/** Simulates form 210 for an employee: depuration, tax, discounts, withholdings, balance. */
public final class GetTaxSimulationUseCase implements GetTaxSimulationServicePort {

    private final StatementQueryPort statements;
    private final AnalyticsQueryPort analytics;
    private final TaxEntryQueryPort entries;
    private final TaxParametersPort parameters;

    public GetTaxSimulationUseCase(StatementQueryPort statements, AnalyticsQueryPort analytics, TaxEntryQueryPort entries,
            TaxParametersPort parameters) {
        this.statements = Objects.requireNonNull(statements, "statements");
        this.analytics = Objects.requireNonNull(analytics, "analytics");
        this.entries = Objects.requireNonNull(entries, "entries");
        this.parameters = Objects.requireNonNull(parameters, "parameters");
    }

    @Override
    public TaxSimulation getTaxSimulation(int year) {
        TaxParameters params = parameters.find(year).orElseGet(() -> TaxParameters.blank(year));
        List<TaxEntry> manual = entries.findByYear(year);
        TaxIncomeReport income = IncomeCalculator.calculate(year, manual,
                YearFlows.load(year, statements.findOverviews(), analytics), params);
        Depuration depuration = DepurationCalculator.calculate(year, income, manual, params);
        return TaxCalculator.calculate(depuration, income, params);
    }
}
