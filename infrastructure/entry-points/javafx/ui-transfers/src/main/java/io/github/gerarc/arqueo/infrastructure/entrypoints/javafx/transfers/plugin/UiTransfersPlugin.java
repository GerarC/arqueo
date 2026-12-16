package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.plugin;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.controller.TransfersUiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;
import io.github.gerarc.arqueo.domain.transfer.api.ListInternalTransfersServicePort;
import io.github.gerarc.arqueo.domain.transfer.api.DetectInternalTransfersServicePort;
import io.github.gerarc.arqueo.domain.transfer.api.RemoveInternalTransferServicePort;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** UI plugin "ui-transfers": The internal transfers window: an action other parts of the window can run. */
public final class UiTransfersPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-transfers", "1", "Transfers views").requiring("transfer");
    }

    @Override
    public void start(PluginContext context) {
        ListInternalTransfersServicePort list = context.service(ListInternalTransfersServicePort.class);
        DetectInternalTransfersServicePort detect = context.service(DetectInternalTransfersServicePort.class);
        RemoveInternalTransferServicePort remove = context.service(RemoveInternalTransferServicePort.class);
        context.contribute(UiExtensionPoints.MODULE, ui -> new TransfersUiModule(list, detect, remove, ui));
    }
}
