package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.plugin;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.controller.BehaviourUiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;
import io.github.gerarc.arqueo.domain.analytics.api.GetBehaviourReportServicePort;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** UI plugin "ui-behaviour": how the user spends over time, built on the analytics behaviour report. */
public final class UiBehaviourPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-behaviour", "1", "Behaviour views").requiring("analytics");
    }

    @Override
    public void start(PluginContext context) {
        GetBehaviourReportServicePort report = context.service(GetBehaviourReportServicePort.class);
        context.contribute(UiExtensionPoints.MODULE, ui -> new BehaviourUiModule(report, ui));
    }
}
