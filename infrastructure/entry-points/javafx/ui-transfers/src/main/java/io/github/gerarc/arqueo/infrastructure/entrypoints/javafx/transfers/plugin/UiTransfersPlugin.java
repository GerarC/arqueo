package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.plugin;

import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.controller.TransfersUiModule;

/** UI plugin "ui-transfers": The internal transfers window: an action other parts of the window can run. */
public final class UiTransfersPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-transfers", "1", "Transfers views");
    }

    @Override
    public void configure(Registry registry) {
        registry.contribute(UiExtensionPoints.MODULE).creating(TransfersUiModule.class);
    }
}
