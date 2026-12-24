package io.github.gerarc.arqueo.application.tax.plugin;

import io.github.gerarc.arqueo.application.tax.service.impl.DefaultYearFlows;
import io.github.gerarc.arqueo.application.tax.service.YearFlows;
import io.github.gerarc.arqueo.application.tax.service.PayrollWarningService;
import io.github.gerarc.arqueo.application.tax.service.TaxSectionsService;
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
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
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

/** System plugin "tax": builds the use cases of the feature and offers them as services. */
public final class TaxPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("tax", "1", "Tax");
    }

    @Override
    public void configure(Registry registry) {
        registry.bind(YearFlows.class)
                .with(DefaultYearFlows.class);
        registry.provide(GetTaxParametersServicePort.class)
                .with(GetTaxParametersUseCase.class);
        registry.provide(SetTaxParameterServicePort.class)
                .with(SetTaxParameterUseCase.class);
        registry.provide(SetTaxBracketsServicePort.class)
                .with(SetTaxBracketsUseCase.class);
        registry.provide(SetTrmServicePort.class)
                .with(SetTrmUseCase.class);
        registry.provide(LoadSuggestedTaxBracketsServicePort.class)
                .with(LoadSuggestedTaxBracketsUseCase.class);
        registry.provide(EvaluateFilingObligationServicePort.class)
                .with(EvaluateFilingObligationUseCase.class);
        registry.provide(GetEquityReportServicePort.class)
                .with(GetEquityReportUseCase.class);
        registry.provide(GetTaxIncomeReportServicePort.class)
                .with(GetTaxIncomeReportUseCase.class);
        registry.provide(GetTaxSimulationServicePort.class)
                .with(GetTaxSimulationUseCase.class);
        registry.bind(TaxSectionsService.class)
                .with(DefaultTaxSectionsService.class);
        registry.bind(PayrollWarningService.class)
                .with(DefaultPayrollWarningService.class);
        registry.provide(GetTaxReportServicePort.class)
                .with(GetTaxReportUseCase.class);
    }
}
