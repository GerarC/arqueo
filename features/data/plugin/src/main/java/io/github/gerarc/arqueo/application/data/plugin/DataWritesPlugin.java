package io.github.gerarc.arqueo.application.data.plugin;

import io.github.gerarc.arqueo.application.data.service.impl.DefaultWriteGuard;
import io.github.gerarc.arqueo.application.data.service.impl.DefaultEntityChangeApplier;
import io.github.gerarc.arqueo.application.data.service.WriteGuard;
import io.github.gerarc.arqueo.application.data.service.EntityChangeApplier;
import io.github.gerarc.arqueo.application.data.service.BatchApplier;
import io.github.gerarc.arqueo.application.data.service.BatchGate;
import io.github.gerarc.arqueo.application.data.service.BatchRecorder;
import io.github.gerarc.arqueo.application.data.service.impl.DefaultBatchApplier;
import io.github.gerarc.arqueo.application.data.service.impl.DefaultBatchGate;
import io.github.gerarc.arqueo.application.data.service.impl.DefaultBatchRecorder;
import io.github.gerarc.arqueo.application.data.usecase.ConfirmPendingWriteUseCase;
import io.github.gerarc.arqueo.application.data.usecase.DeleteEntityUseCase;
import io.github.gerarc.arqueo.application.data.usecase.DescribeEntitiesUseCase;
import io.github.gerarc.arqueo.application.data.usecase.ListPendingWritesUseCase;
import io.github.gerarc.arqueo.application.data.usecase.QueryEntitiesUseCase;
import io.github.gerarc.arqueo.application.data.usecase.SaveEntitiesUseCase;
import io.github.gerarc.arqueo.application.data.usecase.SaveEntityUseCase;
import io.github.gerarc.arqueo.application.data.usecase.UndoActorChangesUseCase;
import io.github.gerarc.arqueo.domain.data.api.ConfirmPendingWriteServicePort;
import io.github.gerarc.arqueo.domain.data.api.DeleteEntityServicePort;
import io.github.gerarc.arqueo.domain.data.api.DescribeEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.api.ListPendingWritesServicePort;
import io.github.gerarc.arqueo.domain.data.api.QueryEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.api.SaveEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.api.SaveEntityServicePort;
import io.github.gerarc.arqueo.domain.data.api.UndoActorChangesServicePort;
import io.github.gerarc.arqueo.domain.data.spi.BulkWriteThresholdPort;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import java.util.function.IntSupplier;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_SOURCE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_WRITER;

/** System plugin "data-writes": builds the use cases of the feature and offers them as services. */
public final class DataWritesPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("data-writes", "1", "Data-writes");
    }

    @Override
    public void configure(Registry registry) {
        registry.collect(ENTITY_SOURCE);
        registry.collect(ENTITY_WRITER);
        registry.provide(DescribeEntitiesServicePort.class)
                .with(DescribeEntitiesUseCase.class);
        registry.provide(QueryEntitiesServicePort.class)
                .with(QueryEntitiesUseCase.class);
        registry.bind(EntityChangeApplier.class)
                .with(DefaultEntityChangeApplier.class);
        registry.bind(WriteGuard.class)
                .with(DefaultWriteGuard.class);
        registry.provide(SaveEntityServicePort.class)
                .with(SaveEntityUseCase.class);
        registry.provide(DeleteEntityServicePort.class)
                .with(DeleteEntityUseCase.class);
        registry.bind(IntSupplier.class)
                .from(BulkWriteThresholdPort.class, port -> port::threshold);
        registry.bind(BatchGate.class)
                .with(DefaultBatchGate.class);
        registry.bind(BatchApplier.class)
                .with(DefaultBatchApplier.class);
        registry.bind(BatchRecorder.class)
                .with(DefaultBatchRecorder.class);
        registry.bind(SaveEntitiesUseCase.class)
                .with(SaveEntitiesUseCase.class);
        registry.provide(SaveEntitiesServicePort.class)
                .from(SaveEntitiesUseCase.class, useCase -> useCase);
        registry.provide(ListPendingWritesServicePort.class)
                .with(ListPendingWritesUseCase.class);
        registry.provide(ConfirmPendingWriteServicePort.class)
                .with(ConfirmPendingWriteUseCase.class);
        registry.provide(UndoActorChangesServicePort.class)
                .with(UndoActorChangesUseCase.class);
    }
}
