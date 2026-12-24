package io.github.gerarc.arqueo.application.movement.plugin;

import io.github.gerarc.arqueo.application.movement.usecase.ListStatementLinesUseCase;
import io.github.gerarc.arqueo.domain.movement.api.ListStatementLinesServicePort;
import io.github.gerarc.arqueo.application.movement.usecase.GetBalanceHistoryUseCase;
import io.github.gerarc.arqueo.application.movement.usecase.GetMovementDetailUseCase;
import io.github.gerarc.arqueo.application.movement.usecase.ListAllMovementsUseCase;
import io.github.gerarc.arqueo.application.movement.usecase.QueryMovementsUseCase;
import io.github.gerarc.arqueo.application.movement.extension.MovementEntitySource;
import io.github.gerarc.arqueo.application.movement.extension.MovementWriter;
import io.github.gerarc.arqueo.domain.movement.api.GetBalanceHistoryServicePort;
import io.github.gerarc.arqueo.domain.movement.api.GetMovementDetailServicePort;
import io.github.gerarc.arqueo.domain.movement.api.ListAllMovementsServicePort;
import io.github.gerarc.arqueo.domain.movement.api.QueryMovementsServicePort;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_SOURCE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_WRITER;

/** System plugin "movement": builds the use cases of the feature and offers them as services. */
public final class MovementPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("movement", "1", "Movement");
    }

    @Override
    public void configure(Registry registry) {
        registry.provide(ListStatementLinesServicePort.class)
                .with(ListStatementLinesUseCase.class);
        registry.provide(QueryMovementsServicePort.class)
                .with(QueryMovementsUseCase.class);
        registry.provide(GetBalanceHistoryServicePort.class)
                .with(GetBalanceHistoryUseCase.class);
        registry.provide(GetMovementDetailServicePort.class)
                .with(GetMovementDetailUseCase.class);
        registry.provide(ListAllMovementsServicePort.class)
                .with(ListAllMovementsUseCase.class);
        registry.contribute(ENTITY_SOURCE)
                .with(MovementEntitySource.class);
        registry.contribute(ENTITY_WRITER)
                .with(MovementWriter.class);
    }
}
