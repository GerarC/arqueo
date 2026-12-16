package io.github.gerarc.arqueo.application.plugin.usecase;

import io.github.gerarc.arqueo.domain.plugin.api.SetPluginApprovalServicePort;
import io.github.gerarc.arqueo.domain.plugin.exception.PluginNotApprovableException;
import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;
import io.github.gerarc.arqueo.domain.plugin.model.PluginStatus;
import io.github.gerarc.arqueo.domain.plugin.spi.PluginApprovalCommandPort;
import io.github.gerarc.arqueo.domain.plugin.spi.PluginCatalogPort;
import io.github.gerarc.arqueo.domain.plugin.spi.PluginRuntimePort;

import java.util.Objects;

/**
 * Approves a plugin file that exists and is compatible with this version and starts it, or revokes any approval and
 * stops the plugin. The approval is written first, so a plugin that fails to start stays approved and is listed as
 * failed.
 */
public final class SetPluginApprovalUseCase implements SetPluginApprovalServicePort {

    private final PluginCatalogPort catalog;
    private final PluginApprovalCommandPort approvals;
    private final PluginRuntimePort runtime;

    public SetPluginApprovalUseCase(PluginCatalogPort catalog, PluginApprovalCommandPort approvals,
            PluginRuntimePort runtime) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.approvals = Objects.requireNonNull(approvals, "approvals");
        this.runtime = Objects.requireNonNull(runtime, "runtime");
    }

    @Override
    public void setPluginApproval(String sha256, boolean approved) {
        Objects.requireNonNull(sha256, "sha256");
        if (!approved) {
            approvals.revoke(sha256);
            runtime.deactivate(sha256);
            return;
        }
        PluginInfo plugin = catalog.plugins().stream()
                .filter(candidate -> candidate.sha256().equals(sha256))
                .findFirst()
                .orElseThrow(() -> new PluginNotApprovableException(sha256));
        if (plugin.status() == PluginStatus.INCOMPATIBLE_API) {
            throw new PluginNotApprovableException(sha256);
        }
        approvals.approve(sha256, plugin.fileName());
        runtime.activate(sha256);
    }
}
