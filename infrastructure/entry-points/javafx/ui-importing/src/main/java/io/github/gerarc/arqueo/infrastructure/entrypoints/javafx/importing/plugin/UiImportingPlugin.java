package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.plugin;

import io.github.gerarc.arqueo.domain.importing.api.ImportStatementsServicePort;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.controller.ImportingUiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;

/** UI plugin "ui-importing": the import menu, the results area and the drop of files on the window. */
public final class UiImportingPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-importing", "1", "Import area").requiring("importing");
    }

    @Override
    public void start(PluginContext context) {
        ImportStatementsServicePort service = context.service(ImportStatementsServicePort.class);
        context.contribute(UiExtensionPoints.MODULE, ui -> new ImportingUiModule(service, ui));
    }
}
