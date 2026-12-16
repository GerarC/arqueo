package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.plugin;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.controller.AuditUiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;
import io.github.gerarc.arqueo.domain.audit.api.GetAuditReportServicePort;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** UI plugin "ui-audit": the Documents, Reconciliation and Audit views, built on the audit report service. */
public final class UiAuditPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-audit", "1", "Audit views").requiring("audit");
    }

    @Override
    public void start(PluginContext context) {
        GetAuditReportServicePort report = context.service(GetAuditReportServicePort.class);
        context.contribute(UiExtensionPoints.MODULE, ui -> new AuditUiModule(report, ui));
    }
}
