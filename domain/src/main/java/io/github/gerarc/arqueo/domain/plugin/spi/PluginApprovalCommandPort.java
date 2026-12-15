package io.github.gerarc.arqueo.domain.plugin.spi;

/** Remembers which plugin files the user approved (by hash, on this machine only). */
public interface PluginApprovalCommandPort {

    void approve(String sha256, String fileName);

    void revoke(String sha256);
}
