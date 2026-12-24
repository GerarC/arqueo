package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.application.tax.service.impl.DefaultPayrollWarningService;
import io.github.gerarc.arqueo.application.tax.service.impl.DefaultTaxSectionsService;
import io.github.gerarc.arqueo.domain.certificate.api.GetPayrollCrossChecksServicePort;
import io.github.gerarc.arqueo.domain.tax.api.EvaluateFilingObligationServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetEquityReportServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxIncomeReportServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxParametersServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxSimulationServicePort;
import io.github.gerarc.arqueo.domain.taxentry.api.ListTaxEntriesServicePort;

/** Builds the report use case with the real services, as the plugin does. */
final class TaxUseCases {

    private TaxUseCases() {
    }

    static GetTaxReportUseCase report(GetTaxParametersServicePort parameters,
            EvaluateFilingObligationServicePort filing, GetEquityReportServicePort equity,
            GetTaxIncomeReportServicePort income, GetTaxSimulationServicePort simulation,
            ListTaxEntriesServicePort entries, GetPayrollCrossChecksServicePort payrollChecks) {
        return new GetTaxReportUseCase(parameters,
                new DefaultTaxSectionsService(filing, equity, income, simulation),
                new DefaultPayrollWarningService(payrollChecks), entries);
    }
}
