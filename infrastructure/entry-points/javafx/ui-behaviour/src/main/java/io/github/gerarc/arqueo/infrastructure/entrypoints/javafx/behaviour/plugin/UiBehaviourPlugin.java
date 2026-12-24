package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.plugin;

import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.controller.BehaviourUiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;

/** UI plugin "ui-behaviour": how the user spends over time, built on the analytics behaviour report. */
public final class UiBehaviourPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-behaviour", "1", "Behaviour views");
    }

    @Override
    public void configure(Registry registry) {
        registry.contribute(UiExtensionPoints.MODULE).creating(BehaviourUiModule.class);
    }
}
