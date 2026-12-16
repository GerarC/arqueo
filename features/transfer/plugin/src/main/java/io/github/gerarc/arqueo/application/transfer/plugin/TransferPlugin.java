package io.github.gerarc.arqueo.application.transfer.plugin;

import io.github.gerarc.arqueo.application.transfer.usecase.DetectInternalTransfersUseCase;
import io.github.gerarc.arqueo.application.transfer.usecase.ListInternalTransfersUseCase;
import io.github.gerarc.arqueo.application.transfer.usecase.RemoveInternalTransferUseCase;
import io.github.gerarc.arqueo.application.transfer.utils.TransferEntitySource;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.transfer.api.DetectInternalTransfersServicePort;
import io.github.gerarc.arqueo.domain.transfer.api.ListInternalTransfersServicePort;
import io.github.gerarc.arqueo.domain.transfer.api.RemoveInternalTransferServicePort;
import io.github.gerarc.arqueo.domain.transfer.spi.TransferMatchCommandPort;
import io.github.gerarc.arqueo.domain.transfer.spi.TransferMatchQueryPort;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_SOURCE;

/** System plugin "transfer": builds the use cases of the feature and offers them as services. */
public final class TransferPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("transfer", "1", "Transfer").requiring("persistence");
    }

    @Override
    public void start(PluginContext context) {
        TransferMatchCommandPort transferMatchCommandPort = context.service(TransferMatchCommandPort.class);
        TransferMatchQueryPort transferMatchQueryPort = context.service(TransferMatchQueryPort.class);
        ClockPort clockPort = context.service(ClockPort.class);
        DetectInternalTransfersServicePort detectInternalTransfersServicePort = new DetectInternalTransfersUseCase(transferMatchCommandPort, transferMatchQueryPort, clockPort);
        context.provide(DetectInternalTransfersServicePort.class, detectInternalTransfersServicePort);
        ListInternalTransfersServicePort listInternalTransfersServicePort = new ListInternalTransfersUseCase(transferMatchQueryPort);
        context.provide(ListInternalTransfersServicePort.class, listInternalTransfersServicePort);
        RemoveInternalTransferServicePort removeInternalTransferServicePort = new RemoveInternalTransferUseCase(transferMatchCommandPort, transferMatchQueryPort, clockPort);
        context.provide(RemoveInternalTransferServicePort.class, removeInternalTransferServicePort);
        context.contribute(ENTITY_SOURCE, new TransferEntitySource(listInternalTransfersServicePort));
    }
}
