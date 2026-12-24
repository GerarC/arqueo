package io.github.gerarc.arqueo.application.tax.service.impl;

import io.github.gerarc.arqueo.application.tax.model.TaxSections;
import io.github.gerarc.arqueo.application.tax.service.TaxSectionsService;
import io.github.gerarc.arqueo.application.tax.utils.TaxWarnings;
import io.github.gerarc.arqueo.domain.tax.api.EvaluateFilingObligationServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetEquityReportServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxIncomeReportServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxSimulationServicePort;
import io.github.gerarc.arqueo.domain.tax.exception.MissingTaxParametersException;
import io.github.gerarc.arqueo.domain.tax.model.EquityReport;
import io.github.gerarc.arqueo.domain.tax.model.FilingObligationQuery;
import io.github.gerarc.arqueo.domain.tax.model.FilingObligationReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxIncomeReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxReportQuery;
import io.github.gerarc.arqueo.domain.tax.model.TaxSimulation;
import io.github.gerarc.arqueo.domain.tax.model.TaxWarning;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class DefaultTaxSectionsService implements TaxSectionsService {

    private final EvaluateFilingObligationServicePort filing;
    private final GetEquityReportServicePort equity;
    private final GetTaxIncomeReportServicePort income;
    private final GetTaxSimulationServicePort simulation;

    public DefaultTaxSectionsService(EvaluateFilingObligationServicePort filing, GetEquityReportServicePort equity,
            GetTaxIncomeReportServicePort income, GetTaxSimulationServicePort simulation) {
        this.filing = Objects.requireNonNull(filing, "filing");
        this.equity = Objects.requireNonNull(equity, "equity");
        this.income = Objects.requireNonNull(income, "income");
        this.simulation = Objects.requireNonNull(simulation, "simulation");
    }

    @Override
    public TaxSections sections(TaxReportQuery query) {
        int year = query.year();
        List<TaxWarning> warnings = new ArrayList<>();

        Optional<FilingObligationReport> filingReport = Optional.empty();
        try {
            filingReport = Optional.of(filing.evaluateFilingObligation(
                    new FilingObligationQuery(year, query.vatResponsible())));
        } catch (MissingTaxParametersException e) {
            warnings.add(missing(e));
        }
        EquityReport equityReport = equity.getEquityReport(year);
        TaxIncomeReport incomeReport = income.getTaxIncomeReport(year);
        Optional<TaxSimulation> simulationReport = Optional.empty();
        try {
            simulationReport = Optional.of(simulation.getTaxSimulation(year));
        } catch (MissingTaxParametersException e) {
            TaxWarnings.addMissing(warnings, List.of(missing(e)));
        }
        filingReport.ifPresent(r -> TaxWarnings.addMissing(warnings, r.warnings()));
        TaxWarnings.addMissing(warnings, equityReport.warnings());
        TaxWarnings.addMissing(warnings, incomeReport.warnings());
        simulationReport.ifPresent(r -> TaxWarnings.addMissing(warnings, r.warnings()));
        return new TaxSections(filingReport, equityReport, incomeReport, simulationReport, warnings);
    }

    private static TaxWarning missing(MissingTaxParametersException e) {
        return TaxWarning.of("tax.parameters.missing", "parameter", e.params().get("parameter"), "year",
                e.params().get("year"));
    }
}
