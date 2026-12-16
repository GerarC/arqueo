package io.github.gerarc.arqueo.application.coverage.plugin;

import io.github.gerarc.arqueo.application.coverage.usecase.GetCoverageReportUseCase;
import io.github.gerarc.arqueo.application.coverage.usecase.GetYearOverviewUseCase;
import io.github.gerarc.arqueo.application.coverage.usecase.ListYearsUseCase;
import io.github.gerarc.arqueo.application.coverage.utils.AccountEntitySource;
import io.github.gerarc.arqueo.application.coverage.utils.CoverageEntitySource;
import io.github.gerarc.arqueo.application.coverage.utils.DocumentEntitySource;
import io.github.gerarc.arqueo.application.coverage.utils.StatementEntitySource;
import io.github.gerarc.arqueo.domain.account.spi.AccountQueryPort;
import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.GetYearOverviewServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.ListYearsServicePort;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentQueryPort;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_SOURCE;

/** System plugin "coverage": builds the use cases of the feature and offers them as services. */
public final class CoveragePlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("coverage", "1", "Coverage").requiring("persistence");
    }

    @Override
    public void start(PluginContext context) {
        StatementQueryPort statementQueryPort = context.service(StatementQueryPort.class);
        DocumentQueryPort documentQueryPort = context.service(DocumentQueryPort.class);
        GetCoverageReportServicePort getCoverageReportServicePort = new GetCoverageReportUseCase(statementQueryPort, documentQueryPort);
        context.provide(GetCoverageReportServicePort.class, getCoverageReportServicePort);
        AccountQueryPort accountQueryPort = context.service(AccountQueryPort.class);
        ListYearsServicePort listYearsServicePort = new ListYearsUseCase(statementQueryPort, accountQueryPort);
        context.provide(ListYearsServicePort.class, listYearsServicePort);
        GetYearOverviewServicePort getYearOverviewServicePort = new GetYearOverviewUseCase(statementQueryPort, documentQueryPort, accountQueryPort);
        context.provide(GetYearOverviewServicePort.class, getYearOverviewServicePort);
        context.contribute(ENTITY_SOURCE, new AccountEntitySource(getCoverageReportServicePort));
        context.contribute(ENTITY_SOURCE, new StatementEntitySource(getCoverageReportServicePort));
        context.contribute(ENTITY_SOURCE, new DocumentEntitySource(getCoverageReportServicePort));
        context.contribute(ENTITY_SOURCE, new CoverageEntitySource(getCoverageReportServicePort));
    }
}
