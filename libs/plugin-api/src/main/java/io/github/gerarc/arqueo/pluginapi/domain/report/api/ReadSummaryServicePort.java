package io.github.gerarc.arqueo.pluginapi.domain.report.api;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission;
import io.github.gerarc.arqueo.pluginapi.domain.report.model.SummaryInfo;
import java.time.LocalDate;

/** Read-only access to computed reports. Needs {@code READ_REPORTS}. */
@RequiresPermission(PluginPermission.READ_REPORTS)
public interface ReadSummaryServicePort {

    /**
     * Income, expense and net of a period, in one currency, with internal transfers left out.
     *
     * @param currency ISO 4217 code
     * @param from     first day, inclusive
     * @param to       last day, inclusive
     */
    SummaryInfo summary(String currency, LocalDate from, LocalDate to);
}
