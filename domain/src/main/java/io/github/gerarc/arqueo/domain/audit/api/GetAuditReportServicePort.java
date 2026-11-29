package io.github.gerarc.arqueo.domain.audit.api;

import io.github.gerarc.arqueo.domain.audit.model.AuditReport;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;

/** Checks the stored data and reports what the user should look at. */
public interface GetAuditReportServicePort {

    /** The audit of the statements that overlap the range and of the movements booked in it. */
    AuditReport getAuditReport(DateRange range);
}
