package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.adapter;

import io.github.gerarc.arqueo.domain.plugin.spi.PluginApprovalCommandPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.ApprovalFile;

import java.nio.file.Path;
import java.util.Optional;

/** Keeps the approvals in a small file next to the plugins folder. Without a folder it remembers nothing. */
public final class PluginApprovalCommandAdapter implements PluginApprovalCommandPort {

    private final Optional<ApprovalFile> file;

    public PluginApprovalCommandAdapter(Optional<Path> directory) {
        this.file = directory.map(ApprovalFile::new);
    }

    @Override
    public void approve(String sha256, String fileName) {
        file.ifPresent(approvals -> approvals.approve(sha256, fileName));
    }

    @Override
    public void revoke(String sha256) {
        file.ifPresent(approvals -> approvals.revoke(sha256));
    }
}
