package io.github.gerarc.arqueo.domain.audit.api;

import io.github.gerarc.arqueo.domain.audit.model.AuditReport;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;

import java.util.Set;
import java.util.UUID;

/** Checks the stored data and reports what the user should look at. */
public interface GetAuditReportServicePort {

    /**
     * The audit of the statements that overlap the range and of the movements booked in it.
     *
     * @param range    the days to look at
     * @param accounts the accounts to look at; empty means every account (and the documents no statement of which
     *                 was read, like the rejected ones)
     */
    AuditReport getAuditReport(DateRange range, Set<UUID> accounts);
}
