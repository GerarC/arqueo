package io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.plugin.utils;

import io.github.gerarc.arqueo.domain.analytics.api.GetSummaryReportServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.GetYearOverviewServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.ListYearsServicePort;
import io.github.gerarc.arqueo.domain.movement.api.QueryMovementsServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.account.controller.ListAccountYearsController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.account.controller.ReadAccountCoverageController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.movement.controller.ReadMovementsController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.report.controller.ReadSummaryController;

import java.util.List;

/**
 * Every port plugins can ask for, built from the application's ports. Each one is a port of the contract marked with
 * the permission it needs, so whoever hands them to plugins needs nothing else. A new port is added here only.
 */
public final class PluginGateway {

    private final List<Object> ports;

    public PluginGateway(QueryMovementsServicePort movements, ListYearsServicePort years,
            GetYearOverviewServicePort yearOverview, GetSummaryReportServicePort summary) {
        this.ports = List.of(
                new ReadMovementsController(movements),
                new ListAccountYearsController(years),
                new ReadAccountCoverageController(yearOverview),
                new ReadSummaryController(summary));
    }

    /** The ports, one per port of the contract. */
    public List<Object> ports() {
        return ports;
    }
}
