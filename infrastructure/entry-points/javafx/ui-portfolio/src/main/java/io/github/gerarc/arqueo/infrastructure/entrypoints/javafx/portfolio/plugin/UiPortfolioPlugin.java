package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.plugin;

import io.github.gerarc.arqueo.domain.portfolio.api.GetPortfolioServicePort;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.controller.PortfolioUiModule;

/** UI plugin "ui-portfolio": what is held at the brokers. */
public final class UiPortfolioPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-portfolio", "1", "Portfolio views").requiring("portfolio");
    }

    @Override
    public void start(PluginContext context) {
        GetPortfolioServicePort portfolio = context.service(GetPortfolioServicePort.class);
        context.contribute(UiExtensionPoints.MODULE, ui -> new PortfolioUiModule(portfolio, ui));
    }
}
