package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.viewmodel;

import io.github.gerarc.arqueo.domain.plugin.model.PluginStatus;

/**
 * One plugin file as the Settings card shows it.
 *
 * @param sha256        hash the approval is bound to
 * @param fileName      name of the JAR
 * @param title         name and version of the plugin
 * @param shortHash     first characters of the hash, for the eyes
 * @param contributions what it contributes, joined, or empty
 * @param permissions   what it declares it needs, translated and joined, or empty
 * @param status        what happened at start
 * @param reasonText    translated reason, or empty
 * @param approved      whether the user approves this file now
 * @param canApprove    whether approving is possible and not done yet
 * @param restartNeeded whether the approval differs from what was loaded at start
 */
public record PluginVm(String sha256, String fileName, String title, String shortHash, String contributions,
        String permissions, PluginStatus status, String reasonText, boolean approved, boolean canApprove,
        boolean restartNeeded) {
}
