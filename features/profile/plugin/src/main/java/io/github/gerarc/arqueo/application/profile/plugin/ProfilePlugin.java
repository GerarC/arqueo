package io.github.gerarc.arqueo.application.profile.plugin;

import io.github.gerarc.arqueo.application.profile.usecase.GetFinancialProfileUseCase;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.profile.api.GetFinancialProfileServicePort;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;

/** System plugin "profile": builds the use cases of the feature and offers them as services. */
public final class ProfilePlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("profile", "1", "Profile").requiring("persistence");
    }

    @Override
    public void start(PluginContext context) {
        AnalyticsQueryPort analyticsQueryPort = context.service(AnalyticsQueryPort.class);
        StatementQueryPort statementQueryPort = context.service(StatementQueryPort.class);
        GetFinancialProfileServicePort getFinancialProfileServicePort = new GetFinancialProfileUseCase(analyticsQueryPort, statementQueryPort);
        context.provide(GetFinancialProfileServicePort.class, getFinancialProfileServicePort);
    }
}
