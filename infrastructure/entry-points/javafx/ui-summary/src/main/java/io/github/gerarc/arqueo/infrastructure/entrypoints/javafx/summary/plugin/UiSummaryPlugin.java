package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.plugin;

import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.controller.SummaryUiModule;

/** UI plugin "ui-summary": the summary of a currency and range, built on the analytics report. */
public final class UiSummaryPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-summary", "1", "Summary views");
    }

    @Override
    public void configure(Registry registry) {
        registry.contribute(UiExtensionPoints.MODULE).creating(SummaryUiModule.class);
    }
}
