package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.plugin;

import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.controller.RecurringUiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;

/** UI plugin "ui-recurring": the recurring payments, built on the analytics recurring report. */
public final class UiRecurringPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-recurring", "1", "Recurring views");
    }

    @Override
    public void configure(Registry registry) {
        registry.contribute(UiExtensionPoints.MODULE).creating(RecurringUiModule.class);
    }
}
