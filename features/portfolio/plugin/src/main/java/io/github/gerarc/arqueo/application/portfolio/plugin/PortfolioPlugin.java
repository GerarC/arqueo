package io.github.gerarc.arqueo.application.portfolio.plugin;

import io.github.gerarc.arqueo.application.portfolio.usecase.GetPortfolioUseCase;
import io.github.gerarc.arqueo.domain.account.spi.AccountQueryPort;
import io.github.gerarc.arqueo.domain.portfolio.api.GetPortfolioServicePort;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;

/** System plugin "portfolio": builds the use cases of the feature and offers them as services. */
public final class PortfolioPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("portfolio", "1", "Portfolio").requiring("persistence");
    }

    @Override
    public void start(PluginContext context) {
        StatementQueryPort statementQueryPort = context.service(StatementQueryPort.class);
        AccountQueryPort accountQueryPort = context.service(AccountQueryPort.class);
        GetPortfolioServicePort getPortfolioServicePort = new GetPortfolioUseCase(statementQueryPort, accountQueryPort);
        context.provide(GetPortfolioServicePort.class, getPortfolioServicePort);
    }
}
