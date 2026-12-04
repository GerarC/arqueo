package io.github.gerarc.arqueo.domain.coverage.model;

import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;

import java.util.List;

/**
 * Coverage of every account plus the documents that could not be imported.
 *
 * @param accounts          coverage per account, ordered by institution, kind, last digits and hash
 * @param rejectedDocuments failed and unsupported documents
 */
public record CoverageReport(List<AccountCoverage> accounts, List<DocumentOverview> rejectedDocuments) {

    public CoverageReport {
        accounts = List.copyOf(accounts);
        rejectedDocuments = List.copyOf(rejectedDocuments);
    }
}
