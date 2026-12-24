package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.plugin;

import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.controller.ClassificationUiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;

/** UI plugin "ui-classification": The classification window (rules and categories): an action other parts of the window can run. */
public final class UiClassificationPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-classification", "1", "Classification views");
    }

    @Override
    public void configure(Registry registry) {
        registry.contribute(UiExtensionPoints.MODULE).creating(ClassificationUiModule.class);
    }
}
