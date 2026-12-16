package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.plugin;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.controller.RecurringUiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;
import io.github.gerarc.arqueo.domain.analytics.api.GetRecurringReportServicePort;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** UI plugin "ui-recurring": the recurring payments, built on the analytics recurring report. */
public final class UiRecurringPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-recurring", "1", "Recurring views").requiring("analytics");
    }

    @Override
    public void start(PluginContext context) {
        GetRecurringReportServicePort report = context.service(GetRecurringReportServicePort.class);
        context.contribute(UiExtensionPoints.MODULE, ui -> new RecurringUiModule(report, ui));
    }
}
