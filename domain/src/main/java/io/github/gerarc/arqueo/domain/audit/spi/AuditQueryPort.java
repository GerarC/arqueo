package io.github.gerarc.arqueo.domain.audit.spi;

import io.github.gerarc.arqueo.domain.audit.model.AuditDocument;
import io.github.gerarc.arqueo.domain.audit.model.AuditIssue;
import io.github.gerarc.arqueo.domain.audit.model.FlaggedMovement;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;

import java.util.List;

/** Pure reads for the audit. */
public interface AuditQueryPort {

    /** Every live document, ordered by status then hash. */
    List<AuditDocument> findDocuments();

    /** Every live finding of a live document. */
    List<AuditIssue> findIssues();

    /** Live movements booked inside the range whose type is still UNCLASSIFIED. */
    List<FlaggedMovement> findUnclassified(DateRange range);

    /** Live movements that no live source backs. */
    List<FlaggedMovement> findWithoutLiveSource();
}
