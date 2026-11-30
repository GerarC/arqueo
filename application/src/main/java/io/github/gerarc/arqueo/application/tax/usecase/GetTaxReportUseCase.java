package io.github.gerarc.arqueo.application.tax.usecase;

import static io.github.gerarc.arqueo.application.tax.utils.constants.GetTaxReportUseCaseConstants.CHECKLIST;
import static io.github.gerarc.arqueo.application.tax.utils.constants.GetTaxReportUseCaseConstants.NO_PAYROLL;
import static io.github.gerarc.arqueo.application.tax.utils.constants.GetTaxReportUseCaseConstants.PAYROLL_DIFFERENCE;
import static io.github.gerarc.arqueo.application.tax.utils.constants.GetTaxReportUseCaseConstants.PAYROLL_TOLERANCE_PERCENT;

import io.github.gerarc.arqueo.domain.certificate.api.GetPayrollCrossChecksServicePort;
import io.github.gerarc.arqueo.domain.certificate.model.PayrollCrossCheck;
import io.github.gerarc.arqueo.domain.tax.api.EvaluateFilingObligationServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetEquityReportServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxIncomeReportServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxParametersServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxReportServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxSimulationServicePort;
import io.github.gerarc.arqueo.domain.tax.api.ListTaxEntriesServicePort;
import io.github.gerarc.arqueo.domain.tax.exception.MissingTaxParametersException;
import io.github.gerarc.arqueo.domain.tax.model.EquityReport;
import io.github.gerarc.arqueo.domain.tax.model.FilingObligationQuery;
import io.github.gerarc.arqueo.domain.tax.model.FilingObligationReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxIncomeReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.model.TaxReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxReportQuery;
import io.github.gerarc.arqueo.domain.tax.model.TaxSimulation;
import io.github.gerarc.arqueo.domain.tax.model.TaxWarning;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Builds the whole tax report. A section that needs an empty parameter is left out and a warning names the parameter
 * (the user fills it by hand); the other sections are still built. Reading the parameters first also writes the
 * template file of a year that has none.
 */
public final class GetTaxReportUseCase implements GetTaxReportServicePort {

    private final GetTaxParametersServicePort parameters;
    private final EvaluateFilingObligationServicePort filing;
    private final GetEquityReportServicePort equity;
    private final GetTaxIncomeReportServicePort income;
    private final GetTaxSimulationServicePort simulation;
    private final ListTaxEntriesServicePort entries;
    private final GetPayrollCrossChecksServicePort payrollChecks;

    public GetTaxReportUseCase(GetTaxParametersServicePort parameters, EvaluateFilingObligationServicePort filing,
            GetEquityReportServicePort equity, GetTaxIncomeReportServicePort income,
            GetTaxSimulationServicePort simulation, ListTaxEntriesServicePort entries,
            GetPayrollCrossChecksServicePort payrollChecks) {
        this.parameters = Objects.requireNonNull(parameters, "parameters");
        this.filing = Objects.requireNonNull(filing, "filing");
        this.equity = Objects.requireNonNull(equity, "equity");
        this.income = Objects.requireNonNull(income, "income");
        this.simulation = Objects.requireNonNull(simulation, "simulation");
        this.entries = Objects.requireNonNull(entries, "entries");
        this.payrollChecks = Objects.requireNonNull(payrollChecks, "payrollChecks");
    }

    @Override
    public TaxReport getTaxReport(TaxReportQuery query) {
        int year = query.year();
        TaxParameters params = parameters.getTaxParameters(year);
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
            TaxWarning warning = missing(e);
            if (!warnings.contains(warning)) {
                warnings.add(warning);
            }
        }
        filingReport.ifPresent(r -> addAll(warnings, r.warnings()));
        addAll(warnings, equityReport.warnings());
        addAll(warnings, incomeReport.warnings());
        simulationReport.ifPresent(r -> addAll(warnings, r.warnings()));
        addAll(warnings, payrollWarnings(payrollChecks.getPayrollCrossChecks(year)));
        return new TaxReport(year, params, filingReport, equityReport, incomeReport, simulationReport,
                entries.listTaxEntries(year), CHECKLIST, warnings);
    }

    /** A certificate whose payroll deposits are missing, or differ by more than the tolerance, is flagged. */
    private static List<TaxWarning> payrollWarnings(List<PayrollCrossCheck> checks) {
        List<TaxWarning> warnings = new ArrayList<>();
        for (PayrollCrossCheck check : checks) {
            String certified = check.certified().toPlainString();
            if (!check.hasDeposits()) {
                warnings.add(TaxWarning.of(NO_PAYROLL, "certified", certified));
            } else if (check.differencePercent().compareTo(PAYROLL_TOLERANCE_PERCENT) > 0) {
                warnings.add(TaxWarning.of(PAYROLL_DIFFERENCE, "certified", certified, "deposits",
                        check.deposits().toPlainString(), "percent", check.differencePercent().toPlainString()));
            }
        }
        return warnings;
    }

    private static TaxWarning missing(MissingTaxParametersException e) {
        return TaxWarning.of("tax.parameters.missing", "parameter", e.params().get("parameter"), "year",
                e.params().get("year"));
    }

    private static void addAll(List<TaxWarning> target, List<TaxWarning> source) {
        for (TaxWarning warning : source) {
            if (!target.contains(warning)) {
                target.add(warning);
            }
        }
    }
}
