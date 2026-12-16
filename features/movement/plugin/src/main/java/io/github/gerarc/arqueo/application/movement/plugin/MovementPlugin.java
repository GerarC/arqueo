package io.github.gerarc.arqueo.application.movement.plugin;

import io.github.gerarc.arqueo.application.movement.usecase.GetBalanceHistoryUseCase;
import io.github.gerarc.arqueo.application.movement.usecase.GetMovementDetailUseCase;
import io.github.gerarc.arqueo.application.movement.usecase.ListAllMovementsUseCase;
import io.github.gerarc.arqueo.application.movement.usecase.QueryMovementsUseCase;
import io.github.gerarc.arqueo.application.movement.utils.MovementEntitySource;
import io.github.gerarc.arqueo.application.movement.utils.MovementWriter;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.classification.api.ClassifyMovementServicePort;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationQueryPort;
import io.github.gerarc.arqueo.domain.movement.api.GetBalanceHistoryServicePort;
import io.github.gerarc.arqueo.domain.movement.api.GetMovementDetailServicePort;
import io.github.gerarc.arqueo.domain.movement.api.ListAllMovementsServicePort;
import io.github.gerarc.arqueo.domain.movement.api.QueryMovementsServicePort;
import io.github.gerarc.arqueo.domain.movement.spi.MovementQueryPort;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_SOURCE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_WRITER;

/** System plugin "movement": builds the use cases of the feature and offers them as services. */
public final class MovementPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("movement", "1", "Movement").requiring("classification", "persistence");
    }

    @Override
    public void start(PluginContext context) {
        MovementQueryPort movementQueryPort = context.service(MovementQueryPort.class);
        QueryMovementsServicePort queryMovementsServicePort = new QueryMovementsUseCase(movementQueryPort);
        context.provide(QueryMovementsServicePort.class, queryMovementsServicePort);
        StatementQueryPort statementQueryPort = context.service(StatementQueryPort.class);
        GetBalanceHistoryServicePort getBalanceHistoryServicePort = new GetBalanceHistoryUseCase(movementQueryPort, statementQueryPort);
        context.provide(GetBalanceHistoryServicePort.class, getBalanceHistoryServicePort);
        AnalyticsQueryPort analyticsQueryPort = context.service(AnalyticsQueryPort.class);
        GetMovementDetailServicePort getMovementDetailServicePort = new GetMovementDetailUseCase(movementQueryPort, analyticsQueryPort);
        context.provide(GetMovementDetailServicePort.class, getMovementDetailServicePort);
        ListAllMovementsServicePort listAllMovementsServicePort = new ListAllMovementsUseCase(movementQueryPort);
        context.provide(ListAllMovementsServicePort.class, listAllMovementsServicePort);
        ClassifyMovementServicePort classifyMovementServicePort = context.service(ClassifyMovementServicePort.class);
        MovementClassificationQueryPort movementClassificationQueryPort = context.service(MovementClassificationQueryPort.class);
        context.contribute(ENTITY_SOURCE, new MovementEntitySource(listAllMovementsServicePort));
        context.contribute(ENTITY_WRITER, new MovementWriter(classifyMovementServicePort, movementClassificationQueryPort));
    }
}
