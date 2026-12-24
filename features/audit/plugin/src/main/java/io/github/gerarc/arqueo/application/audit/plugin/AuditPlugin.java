package io.github.gerarc.arqueo.application.audit.plugin;

import io.github.gerarc.arqueo.application.audit.usecase.GetAuditReportUseCase;
import io.github.gerarc.arqueo.domain.audit.api.GetAuditReportServicePort;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** System plugin "audit": builds the use cases of the feature and offers them as services. */
public final class AuditPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("audit", "1", "Audit");
    }

    @Override
    public void configure(Registry registry) {
        registry.provide(GetAuditReportServicePort.class)
                .with(GetAuditReportUseCase.class);
    }
}
