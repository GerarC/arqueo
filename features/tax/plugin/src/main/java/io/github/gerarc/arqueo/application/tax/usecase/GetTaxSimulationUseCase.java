package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.application.tax.service.YearFlows;
import io.github.gerarc.arqueo.application.tax.utils.DepurationCalculator;
import io.github.gerarc.arqueo.application.tax.utils.IncomeCalculator;
import io.github.gerarc.arqueo.application.tax.utils.TaxCalculator;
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
    private final YearFlows yearFlows;
    private final TaxEntryQueryPort entries;
    private final TaxParametersPort parameters;

    public GetTaxSimulationUseCase(StatementQueryPort statements, YearFlows yearFlows, TaxEntryQueryPort entries,
            TaxParametersPort parameters) {
        this.statements = Objects.requireNonNull(statements, "statements");
        this.yearFlows = Objects.requireNonNull(yearFlows, "yearFlows");
        this.entries = Objects.requireNonNull(entries, "entries");
        this.parameters = Objects.requireNonNull(parameters, "parameters");
    }

    @Override
    public TaxSimulation getTaxSimulation(int year) {
        TaxParameters params = parameters.find(year).orElseGet(() -> TaxParameters.blank(year));
        List<TaxEntry> manual = entries.findByYear(year);
        TaxIncomeReport income = IncomeCalculator.calculate(year, manual,
                yearFlows.load(year, statements.findOverviews()), params);
        Depuration depuration = DepurationCalculator.calculate(year, income, manual, params);
        return TaxCalculator.calculate(depuration, income, params);
    }
}
