package io.github.gerarc.arqueo.application.audit.plugin;

import io.github.gerarc.arqueo.application.audit.usecase.GetAuditReportUseCase;
import io.github.gerarc.arqueo.domain.audit.api.GetAuditReportServicePort;
import io.github.gerarc.arqueo.domain.audit.spi.AuditQueryPort;
import io.github.gerarc.arqueo.domain.movement.spi.MovementQueryPort;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;

/** System plugin "audit": builds the use cases of the feature and offers them as services. */
public final class AuditPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("audit", "1", "Audit").requiring("persistence");
    }

    @Override
    public void start(PluginContext context) {
        AuditQueryPort auditQueryPort = context.service(AuditQueryPort.class);
        StatementQueryPort statementQueryPort = context.service(StatementQueryPort.class);
        MovementQueryPort movementQueryPort = context.service(MovementQueryPort.class);
        GetAuditReportServicePort getAuditReportServicePort = new GetAuditReportUseCase(auditQueryPort, statementQueryPort, movementQueryPort);
        context.provide(GetAuditReportServicePort.class, getAuditReportServicePort);
    }
}
