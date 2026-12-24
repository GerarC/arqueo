package io.github.gerarc.arqueo.application.transfer.plugin;

import io.github.gerarc.arqueo.application.transfer.usecase.DetectInternalTransfersUseCase;
import io.github.gerarc.arqueo.application.transfer.usecase.ListInternalTransfersUseCase;
import io.github.gerarc.arqueo.application.transfer.usecase.RemoveInternalTransferUseCase;
import io.github.gerarc.arqueo.application.transfer.extension.TransferEntitySource;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.domain.transfer.api.DetectInternalTransfersServicePort;
import io.github.gerarc.arqueo.domain.transfer.api.ListInternalTransfersServicePort;
import io.github.gerarc.arqueo.domain.transfer.api.RemoveInternalTransferServicePort;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_SOURCE;

/** System plugin "transfer": builds the use cases of the feature and offers them as services. */
public final class TransferPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("transfer", "1", "Transfer");
    }

    @Override
    public void configure(Registry registry) {
        registry.provide(DetectInternalTransfersServicePort.class)
                .with(DetectInternalTransfersUseCase.class);
        registry.provide(ListInternalTransfersServicePort.class)
                .with(ListInternalTransfersUseCase.class);
        registry.provide(RemoveInternalTransferServicePort.class)
                .with(RemoveInternalTransferUseCase.class);
        registry.contribute(ENTITY_SOURCE)
                .with(TransferEntitySource.class);
    }
}
