package io.github.gerarc.arqueo.domain.coverage.api;

import io.github.gerarc.arqueo.domain.coverage.model.CoverageReport;

/** Tells which periods of each account are covered by stored statements. */
public interface GetCoverageReportServicePort {

    CoverageReport getCoverageReport();
}
