package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.plugin;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.controller.SummaryUiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;
import io.github.gerarc.arqueo.domain.analytics.api.GetSummaryReportServicePort;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** UI plugin "ui-summary": the summary of a currency and range, built on the analytics report. */
public final class UiSummaryPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-summary", "1", "Summary views").requiring("analytics");
    }

    @Override
    public void start(PluginContext context) {
        GetSummaryReportServicePort report = context.service(GetSummaryReportServicePort.class);
        context.contribute(UiExtensionPoints.MODULE, ui -> new SummaryUiModule(report, ui));
    }
}
