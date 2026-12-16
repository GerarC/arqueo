package io.github.gerarc.arqueo.pluginapi.domain.importing.model;

import io.github.gerarc.arqueo.pluginapi.domain.event.model.ArqueoEvent;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission;

import java.time.LocalDate;

/**
 * One file was imported.
 *
 * @param institution  the institution code of the account
 * @param from         first day of the period
 * @param to           last day of the period
 * @param newMovements movements that were not stored before
 */
@RequiresPermission(PluginPermission.READ_IMPORTS)
public record StatementImported(String institution, LocalDate from, LocalDate to, int newMovements)
        implements ArqueoEvent {
}
