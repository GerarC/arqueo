package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.plugin;

import io.github.gerarc.arqueo.domain.analytics.api.GetCardReportServicePort;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.controller.CardsUiModule;

/** Contributes the Cards screen. */
public final class UiCardsPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-cards", "1", "Cards view").requiring("analytics");
    }

    @Override
    public void start(PluginContext context) {
        GetCardReportServicePort cards = context.service(GetCardReportServicePort.class);
        context.contribute(UiExtensionPoints.MODULE, ui -> new CardsUiModule(cards, ui));
    }
}
