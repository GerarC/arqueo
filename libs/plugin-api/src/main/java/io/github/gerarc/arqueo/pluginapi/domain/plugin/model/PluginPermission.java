package io.github.gerarc.arqueo.pluginapi.domain.plugin.model;

/**
 * What a plugin says it needs. The user reads the list before approving, and the application hands over only the
 * read ports that match what was declared.
 */
public enum PluginPermission {
    /** Read transactions ({@link io.github.gerarc.arqueo.pluginapi.domain.movement.api.ReadMovementsServicePort}). */
    READ_MOVEMENTS,
    /**
     * Read accounts and their coverage
     * ({@link io.github.gerarc.arqueo.pluginapi.domain.account.api.ListAccountYearsServicePort},
     * {@link io.github.gerarc.arqueo.pluginapi.domain.account.api.ReadAccountCoverageServicePort}).
     */
    READ_ACCOUNTS,
    /** Read computed reports ({@link io.github.gerarc.arqueo.pluginapi.domain.report.api.ReadSummaryServicePort}). */
    READ_REPORTS,
    /**
     * Be told when an import of statements ends, with its counts
     * ({@link io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImportFinished}).
     */
    READ_IMPORTS,
    /**
     * Be told when a row of an editable entity changes
     * ({@link io.github.gerarc.arqueo.pluginapi.domain.data.model.EntityChanged}).
     */
    READ_CHANGES,
    /** Is told when the application starts and when it is about to close. */
    READ_LIFECYCLE
}
