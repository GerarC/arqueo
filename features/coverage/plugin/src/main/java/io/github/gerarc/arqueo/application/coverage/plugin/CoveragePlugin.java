package io.github.gerarc.arqueo.application.coverage.plugin;

import io.github.gerarc.arqueo.application.coverage.usecase.GetCoverageReportUseCase;
import io.github.gerarc.arqueo.application.coverage.usecase.GetYearOverviewUseCase;
import io.github.gerarc.arqueo.application.coverage.usecase.ListYearsUseCase;
import io.github.gerarc.arqueo.application.coverage.extension.AccountEntitySource;
import io.github.gerarc.arqueo.application.coverage.extension.CoverageEntitySource;
import io.github.gerarc.arqueo.application.coverage.extension.DocumentEntitySource;
import io.github.gerarc.arqueo.application.coverage.extension.StatementEntitySource;
import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.GetYearOverviewServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.ListYearsServicePort;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_SOURCE;

/** System plugin "coverage": builds the use cases of the feature and offers them as services. */
public final class CoveragePlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("coverage", "1", "Coverage");
    }

    @Override
    public void configure(Registry registry) {
        registry.provide(GetCoverageReportServicePort.class)
                .with(GetCoverageReportUseCase.class);
        registry.provide(ListYearsServicePort.class)
                .with(ListYearsUseCase.class);
        registry.provide(GetYearOverviewServicePort.class)
                .with(GetYearOverviewUseCase.class);
        registry.contribute(ENTITY_SOURCE)
                .with(AccountEntitySource.class);
        registry.contribute(ENTITY_SOURCE)
                .with(StatementEntitySource.class);
        registry.contribute(ENTITY_SOURCE)
                .with(DocumentEntitySource.class);
        registry.contribute(ENTITY_SOURCE)
                .with(CoverageEntitySource.class);
    }
}
