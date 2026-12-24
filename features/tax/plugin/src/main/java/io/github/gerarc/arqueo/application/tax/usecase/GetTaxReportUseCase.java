package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.application.tax.model.TaxSections;
import io.github.gerarc.arqueo.application.tax.service.PayrollWarningService;
import io.github.gerarc.arqueo.application.tax.service.TaxSectionsService;
import io.github.gerarc.arqueo.application.tax.utils.TaxWarnings;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxParametersServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxReportServicePort;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.model.TaxReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxReportQuery;
import io.github.gerarc.arqueo.domain.tax.model.TaxWarning;
import io.github.gerarc.arqueo.domain.taxentry.api.ListTaxEntriesServicePort;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static io.github.gerarc.arqueo.application.tax.utils.constants.GetTaxReportUseCaseConstants.CHECKLIST;

/**
 * Builds the whole tax report. A section that needs an empty parameter is left out and a warning names the parameter
 * (the user fills it by hand); the other sections are still built. Reading the parameters first also writes the
 * template file of a year that has none.
 */
public final class GetTaxReportUseCase implements GetTaxReportServicePort {

    private final GetTaxParametersServicePort parameters;
    private final TaxSectionsService sections;
    private final PayrollWarningService payrollWarnings;
    private final ListTaxEntriesServicePort entries;

    public GetTaxReportUseCase(GetTaxParametersServicePort parameters, TaxSectionsService sections,
            PayrollWarningService payrollWarnings, ListTaxEntriesServicePort entries) {
        this.parameters = Objects.requireNonNull(parameters, "parameters");
        this.sections = Objects.requireNonNull(sections, "sections");
        this.payrollWarnings = Objects.requireNonNull(payrollWarnings, "payrollWarnings");
        this.entries = Objects.requireNonNull(entries, "entries");
    }

    @Override
    public TaxReport getTaxReport(TaxReportQuery query) {
        int year = query.year();
        TaxParameters params = parameters.getTaxParameters(year);
        TaxSections built = sections.sections(query);
        List<TaxWarning> warnings = new ArrayList<>(built.warnings());
        TaxWarnings.addMissing(warnings, payrollWarnings.warnings(year));
        return new TaxReport(year, params, built.filing(), built.equity(), built.income(), built.simulation(),
                entries.listTaxEntries(year), CHECKLIST, warnings);
    }
}
