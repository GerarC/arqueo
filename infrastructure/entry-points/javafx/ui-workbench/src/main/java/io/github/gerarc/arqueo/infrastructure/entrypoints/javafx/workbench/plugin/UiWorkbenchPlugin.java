package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.workbench.plugin;

import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.workbench.controller.WorkbenchUiModule;

/** UI plugin "ui-workbench": the accounts view with the navigation, the filters, the movements and the inspector. */
public final class UiWorkbenchPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-workbench", "1", "Accounts workbench");
    }

    @Override
    public void configure(Registry registry) {
        registry.contribute(UiExtensionPoints.MODULE).creating(WorkbenchUiModule.class);
    }
}
