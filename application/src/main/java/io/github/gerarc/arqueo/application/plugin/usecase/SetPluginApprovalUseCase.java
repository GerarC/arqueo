package io.github.gerarc.arqueo.application.plugin.usecase;

import io.github.gerarc.arqueo.domain.plugin.api.SetPluginApprovalServicePort;
import io.github.gerarc.arqueo.domain.plugin.exception.PluginNotApprovableException;
import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;
import io.github.gerarc.arqueo.domain.plugin.model.PluginStatus;
import io.github.gerarc.arqueo.domain.plugin.spi.PluginApprovalCommandPort;
import io.github.gerarc.arqueo.domain.plugin.spi.PluginCatalogPort;

import java.util.Objects;

/** Approves a plugin file that exists and is compatible with this version, or revokes any approval. */
public final class SetPluginApprovalUseCase implements SetPluginApprovalServicePort {

    private final PluginCatalogPort catalog;
    private final PluginApprovalCommandPort approvals;

    public SetPluginApprovalUseCase(PluginCatalogPort catalog, PluginApprovalCommandPort approvals) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.approvals = Objects.requireNonNull(approvals, "approvals");
    }

    @Override
    public void setPluginApproval(String sha256, boolean approved) {
        Objects.requireNonNull(sha256, "sha256");
        if (!approved) {
            approvals.revoke(sha256);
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
    }
}
