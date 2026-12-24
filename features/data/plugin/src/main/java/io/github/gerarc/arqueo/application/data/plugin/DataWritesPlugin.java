package io.github.gerarc.arqueo.application.data.plugin;

import io.github.gerarc.arqueo.application.data.service.impl.DefaultBatchApplier;
import io.github.gerarc.arqueo.application.data.service.impl.DefaultBatchGate;
import io.github.gerarc.arqueo.application.data.service.impl.DefaultBatchRecorder;
import io.github.gerarc.arqueo.application.data.utils.WriteGuard;
import io.github.gerarc.arqueo.application.data.usecase.ConfirmPendingWriteUseCase;
import io.github.gerarc.arqueo.application.data.usecase.DeleteEntityUseCase;
import io.github.gerarc.arqueo.application.data.usecase.DescribeEntitiesUseCase;
import io.github.gerarc.arqueo.application.data.usecase.ListPendingWritesUseCase;
import io.github.gerarc.arqueo.application.data.usecase.QueryEntitiesUseCase;
import io.github.gerarc.arqueo.application.data.usecase.SaveEntitiesUseCase;
import io.github.gerarc.arqueo.application.data.usecase.SaveEntityUseCase;
import io.github.gerarc.arqueo.application.data.usecase.UndoActorChangesUseCase;
import io.github.gerarc.arqueo.application.data.utils.PendingWrites;
import io.github.gerarc.arqueo.domain.data.api.ConfirmPendingWriteServicePort;
import io.github.gerarc.arqueo.domain.data.api.DeleteEntityServicePort;
import io.github.gerarc.arqueo.domain.data.api.DescribeEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.api.ListPendingWritesServicePort;
import io.github.gerarc.arqueo.domain.data.api.QueryEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.api.SaveEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.api.SaveEntityServicePort;
import io.github.gerarc.arqueo.domain.data.api.UndoActorChangesServicePort;
import io.github.gerarc.arqueo.domain.data.spi.BulkWriteThresholdPort;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogCommandPort;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogQueryPort;
import io.github.gerarc.arqueo.domain.data.spi.DatabaseBackupPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;
import io.github.gerarc.arqueo.domain.shared.model.LiveContributions;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_SOURCE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_WRITER;

/** System plugin "data-writes": builds the use cases of the feature and offers them as services. */
public final class DataWritesPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("data-writes", "1", "Data-writes").requiring("events", "persistence");
    }

    @Override
    public void start(PluginContext context) {
        DescribeEntitiesServicePort describeEntitiesServicePort = new DescribeEntitiesUseCase(new LiveContributions<>(context, ENTITY_SOURCE));
        context.provide(DescribeEntitiesServicePort.class, describeEntitiesServicePort);
        QueryEntitiesServicePort queryEntitiesServicePort = new QueryEntitiesUseCase(new LiveContributions<>(context, ENTITY_SOURCE));
        context.provide(QueryEntitiesServicePort.class, queryEntitiesServicePort);
        ChangeLogCommandPort changeLogCommandPort = context.service(ChangeLogCommandPort.class);
        ClockPort clockPort = context.service(ClockPort.class);
        EventPublisherPort eventPublisherPort = context.service(EventPublisherPort.class);
        ChangeLogQueryPort changeLogQueryPort = context.service(ChangeLogQueryPort.class);
        DatabaseBackupPort databaseBackupPort = context.service(DatabaseBackupPort.class);
        SaveEntityServicePort saveEntityServicePort = new SaveEntityUseCase(new LiveContributions<>(context, ENTITY_WRITER), changeLogCommandPort, clockPort, eventPublisherPort, changeLogQueryPort, databaseBackupPort);
        context.provide(SaveEntityServicePort.class, saveEntityServicePort);
        DeleteEntityServicePort deleteEntityServicePort = new DeleteEntityUseCase(new LiveContributions<>(context, ENTITY_WRITER), changeLogCommandPort, clockPort, eventPublisherPort, changeLogQueryPort, databaseBackupPort);
        context.provide(DeleteEntityServicePort.class, deleteEntityServicePort);
        BulkWriteThresholdPort bulkWriteThresholdPort = context.service(BulkWriteThresholdPort.class);
        PendingWrites pendingWrites = context.service(PendingWrites.class);
        SaveEntitiesUseCase saveEntitiesServicePort = new SaveEntitiesUseCase(
                new DefaultBatchGate(bulkWriteThresholdPort::threshold, pendingWrites, clockPort),
                new WriteGuard(changeLogQueryPort, databaseBackupPort, clockPort),
                new DefaultBatchApplier(new LiveContributions<>(context, ENTITY_WRITER), clockPort),
                new DefaultBatchRecorder(changeLogCommandPort, clockPort, eventPublisherPort));
        context.provide(SaveEntitiesServicePort.class, saveEntitiesServicePort);
        ListPendingWritesServicePort listPendingWritesServicePort = new ListPendingWritesUseCase(pendingWrites);
        context.provide(ListPendingWritesServicePort.class, listPendingWritesServicePort);
        ConfirmPendingWriteServicePort confirmPendingWriteServicePort = new ConfirmPendingWriteUseCase(pendingWrites, saveEntitiesServicePort);
        context.provide(ConfirmPendingWriteServicePort.class, confirmPendingWriteServicePort);
        UndoActorChangesServicePort undoActorChangesServicePort = new UndoActorChangesUseCase(new LiveContributions<>(context, ENTITY_WRITER), changeLogQueryPort, changeLogCommandPort, clockPort);
        context.provide(UndoActorChangesServicePort.class, undoActorChangesServicePort);
    }
}
