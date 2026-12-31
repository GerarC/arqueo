package io.github.gerarc.arqueo.application.data.plugin;

import io.github.gerarc.arqueo.application.data.usecase.GetLastBackupUseCase;
import io.github.gerarc.arqueo.application.data.usecase.RestoreBackupUseCase;
import io.github.gerarc.arqueo.application.data.usecase.ExportBackupUseCase;
import io.github.gerarc.arqueo.domain.data.api.GetLastBackupServicePort;
import io.github.gerarc.arqueo.domain.data.api.RestoreBackupServicePort;
import io.github.gerarc.arqueo.domain.data.api.ExportBackupServicePort;
import io.github.gerarc.arqueo.application.data.usecase.DeletePluginRecordUseCase;
import io.github.gerarc.arqueo.application.data.usecase.ListChangesUseCase;
import io.github.gerarc.arqueo.application.data.usecase.ListPluginRecordsUseCase;
import io.github.gerarc.arqueo.application.data.usecase.PutPluginRecordUseCase;
import io.github.gerarc.arqueo.domain.data.api.DeletePluginRecordServicePort;
import io.github.gerarc.arqueo.domain.data.api.ListChangesServicePort;
import io.github.gerarc.arqueo.domain.data.api.ListPluginRecordsServicePort;
import io.github.gerarc.arqueo.domain.data.api.PutPluginRecordServicePort;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** System plugin "data": builds the use cases of the feature and offers them as services. */
public final class DataPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("data", "1", "Data");
    }

    @Override
    public void configure(Registry registry) {
        registry.provide(PutPluginRecordServicePort.class)
                .with(PutPluginRecordUseCase.class);
        registry.provide(ListPluginRecordsServicePort.class)
                .with(ListPluginRecordsUseCase.class);
        registry.provide(DeletePluginRecordServicePort.class)
                .with(DeletePluginRecordUseCase.class);
        registry.provide(ExportBackupServicePort.class)
                .with(ExportBackupUseCase.class);
        registry.provide(RestoreBackupServicePort.class)
                .with(RestoreBackupUseCase.class);
        registry.provide(GetLastBackupServicePort.class)
                .with(GetLastBackupUseCase.class);
        registry.provide(ListChangesServicePort.class)
                .with(ListChangesUseCase.class);
    }
}
