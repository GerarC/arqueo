package io.github.gerarc.arqueo.domain.plugin.model;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * One plugin JAR found in the plugins folder.
 *
 * @param fileName      name of the JAR file
 * @param sha256        hash of its bytes (what the approval is bound to), lower-case hex
 * @param name          name the plugin declares (the file name when it declares none)
 * @param version       version the plugin declares, or empty
 * @param status        what happened to it when the application started
 * @param approved      whether the user approves this exact file now (a change applies at the next start)
 * @param permissions   what it declares it needs: the names of the permissions of the plugin contract
 * @param contributions what it contributes, as {@code kind:id} (empty when it was not loaded)
 * @param reason        code of the reason for INCOMPATIBLE_API, CONFLICT or FAILED, if any
 */
public record PluginInfo(String fileName, String sha256, String name, String version, PluginStatus status,
        boolean approved, List<String> permissions, List<String> contributions, Optional<String> reason) {

    public PluginInfo {
        Objects.requireNonNull(fileName, "fileName");
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(status, "status");
        permissions = List.copyOf(permissions);
        contributions = List.copyOf(contributions);
        Objects.requireNonNull(reason, "reason");
    }

    public PluginInfo withApproved(boolean now) {
        return new PluginInfo(fileName, sha256, name, version, status, now, permissions, contributions, reason);
    }
}
