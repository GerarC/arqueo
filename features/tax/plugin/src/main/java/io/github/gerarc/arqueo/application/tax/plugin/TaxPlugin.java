package io.github.gerarc.arqueo.application.tax.plugin;

import io.github.gerarc.arqueo.application.tax.service.impl.DefaultPayrollWarningService;
import io.github.gerarc.arqueo.application.tax.service.impl.DefaultTaxSectionsService;
import io.github.gerarc.arqueo.application.tax.usecase.EvaluateFilingObligationUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.GetEquityReportUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.GetTaxIncomeReportUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.GetTaxParametersUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.GetTaxReportUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.GetTaxSimulationUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.LoadSuggestedTaxBracketsUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.SetTaxBracketsUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.SetTaxParameterUseCase;
import io.github.gerarc.arqueo.application.tax.usecase.SetTrmUseCase;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.certificate.api.GetPayrollCrossChecksServicePort;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import io.github.gerarc.arqueo.domain.tax.api.EvaluateFilingObligationServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetEquityReportServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxIncomeReportServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxParametersServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxReportServicePort;
import io.github.gerarc.arqueo.domain.tax.api.GetTaxSimulationServicePort;
import io.github.gerarc.arqueo.domain.tax.api.LoadSuggestedTaxBracketsServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTaxBracketsServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTaxParameterServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTrmServicePort;
import io.github.gerarc.arqueo.domain.tax.spi.TaxParametersPort;
import io.github.gerarc.arqueo.domain.taxentry.api.ListTaxEntriesServicePort;
import io.github.gerarc.arqueo.domain.taxentry.spi.TaxEntryQueryPort;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** System plugin "tax": builds the use cases of the feature and offers them as services. */
public final class TaxPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("tax", "1", "Tax").requiring("certificate", "persistence", "tax-parameters", "taxentry");
    }

    @Override
    public void start(PluginContext context) {
        TaxParametersPort taxParametersPort = context.service(TaxParametersPort.class);
        GetTaxParametersServicePort getTaxParametersServicePort = new GetTaxParametersUseCase(taxParametersPort);
        context.provide(GetTaxParametersServicePort.class, getTaxParametersServicePort);
        SetTaxParameterServicePort setTaxParameterServicePort = new SetTaxParameterUseCase(taxParametersPort);
        context.provide(SetTaxParameterServicePort.class, setTaxParameterServicePort);
        SetTaxBracketsServicePort setTaxBracketsServicePort = new SetTaxBracketsUseCase(taxParametersPort);
        context.provide(SetTaxBracketsServicePort.class, setTaxBracketsServicePort);
        SetTrmServicePort setTrmServicePort = new SetTrmUseCase(taxParametersPort);
        context.provide(SetTrmServicePort.class, setTrmServicePort);
        LoadSuggestedTaxBracketsServicePort loadSuggestedTaxBracketsServicePort = new LoadSuggestedTaxBracketsUseCase(taxParametersPort, setTaxBracketsServicePort);
        context.provide(LoadSuggestedTaxBracketsServicePort.class, loadSuggestedTaxBracketsServicePort);
        StatementQueryPort statementQueryPort = context.service(StatementQueryPort.class);
        AnalyticsQueryPort analyticsQueryPort = context.service(AnalyticsQueryPort.class);
        TaxEntryQueryPort taxEntryQueryPort = context.service(TaxEntryQueryPort.class);
        EvaluateFilingObligationServicePort evaluateFilingObligationServicePort = new EvaluateFilingObligationUseCase(statementQueryPort, analyticsQueryPort, taxEntryQueryPort, taxParametersPort);
        context.provide(EvaluateFilingObligationServicePort.class, evaluateFilingObligationServicePort);
        GetEquityReportServicePort getEquityReportServicePort = new GetEquityReportUseCase(statementQueryPort, taxEntryQueryPort, taxParametersPort);
        context.provide(GetEquityReportServicePort.class, getEquityReportServicePort);
        GetTaxIncomeReportServicePort getTaxIncomeReportServicePort = new GetTaxIncomeReportUseCase(statementQueryPort, analyticsQueryPort, taxEntryQueryPort, taxParametersPort);
        context.provide(GetTaxIncomeReportServicePort.class, getTaxIncomeReportServicePort);
        GetTaxSimulationServicePort getTaxSimulationServicePort = new GetTaxSimulationUseCase(statementQueryPort, analyticsQueryPort, taxEntryQueryPort, taxParametersPort);
        context.provide(GetTaxSimulationServicePort.class, getTaxSimulationServicePort);
        ListTaxEntriesServicePort listTaxEntriesServicePort = context.service(ListTaxEntriesServicePort.class);
        GetPayrollCrossChecksServicePort getPayrollCrossChecksServicePort = context.service(GetPayrollCrossChecksServicePort.class);
        GetTaxReportServicePort getTaxReportServicePort = new GetTaxReportUseCase(getTaxParametersServicePort,
                new DefaultTaxSectionsService(evaluateFilingObligationServicePort, getEquityReportServicePort,
                        getTaxIncomeReportServicePort, getTaxSimulationServicePort),
                new DefaultPayrollWarningService(getPayrollCrossChecksServicePort), listTaxEntriesServicePort);
        context.provide(GetTaxReportServicePort.class, getTaxReportServicePort);
    }
}
