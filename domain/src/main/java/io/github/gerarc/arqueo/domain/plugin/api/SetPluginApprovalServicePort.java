package io.github.gerarc.arqueo.domain.plugin.api;

/** Approves or revokes one plugin file. The change applies at the next start of the application. */
public interface SetPluginApprovalServicePort {

    /**
     * @param sha256   hash of the plugin file, as listed
     * @param approved true to approve, false to revoke
     * @throws io.github.gerarc.arqueo.domain.plugin.exception.PluginNotApprovableException when approving a file
     *         that is unknown or incompatible
     */
    void setPluginApproval(String sha256, boolean approved);
}
