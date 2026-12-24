package io.github.gerarc.arqueo.application.portfolio.plugin;

import io.github.gerarc.arqueo.application.portfolio.usecase.GetPortfolioUseCase;
import io.github.gerarc.arqueo.domain.portfolio.api.GetPortfolioServicePort;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** System plugin "portfolio": builds the use cases of the feature and offers them as services. */
public final class PortfolioPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("portfolio", "1", "Portfolio");
    }

    @Override
    public void configure(Registry registry) {
        registry.provide(GetPortfolioServicePort.class)
                .with(GetPortfolioUseCase.class);
    }
}
