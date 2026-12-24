package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.plugin;

import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.controller.AuditUiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;

/** UI plugin "ui-audit": the Documents, Reconciliation and Audit views, built on the audit report service. */
public final class UiAuditPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-audit", "1", "Audit views");
    }

    @Override
    public void configure(Registry registry) {
        registry.contribute(UiExtensionPoints.MODULE).creating(AuditUiModule.class);
    }
}
