package io.github.gerarc.arqueo.application.data.plugin;

import io.github.gerarc.arqueo.application.data.usecase.DeletePluginRecordUseCase;
import io.github.gerarc.arqueo.application.data.usecase.ListChangesUseCase;
import io.github.gerarc.arqueo.application.data.usecase.ListPluginRecordsUseCase;
import io.github.gerarc.arqueo.application.data.usecase.PutPluginRecordUseCase;
import io.github.gerarc.arqueo.domain.data.api.DeletePluginRecordServicePort;
import io.github.gerarc.arqueo.domain.data.api.ListChangesServicePort;
import io.github.gerarc.arqueo.domain.data.api.ListPluginRecordsServicePort;
import io.github.gerarc.arqueo.domain.data.api.PutPluginRecordServicePort;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogQueryPort;
import io.github.gerarc.arqueo.domain.data.spi.PluginRecordCommandPort;
import io.github.gerarc.arqueo.domain.data.spi.PluginRecordQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;

/** System plugin "data": builds the use cases of the feature and offers them as services. */
public final class DataPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("data", "1", "Data").requiring("persistence");
    }

    @Override
    public void start(PluginContext context) {
        PluginRecordCommandPort pluginRecordCommandPort = context.service(PluginRecordCommandPort.class);
        PluginRecordQueryPort pluginRecordQueryPort = context.service(PluginRecordQueryPort.class);
        ClockPort clockPort = context.service(ClockPort.class);
        PutPluginRecordServicePort putPluginRecordServicePort = new PutPluginRecordUseCase(pluginRecordCommandPort, pluginRecordQueryPort, clockPort);
        context.provide(PutPluginRecordServicePort.class, putPluginRecordServicePort);
        ListPluginRecordsServicePort listPluginRecordsServicePort = new ListPluginRecordsUseCase(pluginRecordQueryPort);
        context.provide(ListPluginRecordsServicePort.class, listPluginRecordsServicePort);
        DeletePluginRecordServicePort deletePluginRecordServicePort = new DeletePluginRecordUseCase(pluginRecordCommandPort, clockPort);
        context.provide(DeletePluginRecordServicePort.class, deletePluginRecordServicePort);
        ChangeLogQueryPort changeLogQueryPort = context.service(ChangeLogQueryPort.class);
        ListChangesServicePort listChangesServicePort = new ListChangesUseCase(changeLogQueryPort);
        context.provide(ListChangesServicePort.class, listChangesServicePort);
    }
}
