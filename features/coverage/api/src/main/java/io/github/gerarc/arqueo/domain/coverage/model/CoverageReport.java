package io.github.gerarc.arqueo.domain.coverage.model;

import java.util.stream.Collectors;

import static io.github.gerarc.arqueo.domain.coverage.utils.constants.CoverageReportConstants.CLOSED_AFTER_DAYS;
import static io.github.gerarc.arqueo.domain.coverage.utils.constants.CoverageReportConstants.LATE_AFTER_DAYS;
import java.util.Set;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Currency;
import java.util.Optional;
import java.util.stream.Stream;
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

    /**
     * The last day up to which every current account has statements, so a later period is only partly known. An account
     * whose statements stopped long before the newest one is taken as closed and does not hold the date back.
     */
    public Optional<LocalDate> completeUntil() {
        return current().map(AccountCoverage::coveredUntil).min(Comparator.naturalOrder());
    }

    /** The last day any statement covers. */
    public Optional<LocalDate> newestDate() {
        return accounts.stream().map(AccountCoverage::coveredUntil).max(Comparator.naturalOrder());
    }

    /** The current accounts whose statements end before the newest one: the ones with a statement still to import. */
    public List<AccountCoverage> lagging() {
        LocalDate newest = newestDate().orElse(null);
        // A statement that ends a few days before another one of the same month is not late.
        return current().filter(account -> account.coveredUntil().isBefore(newest.minusDays(LATE_AFTER_DAYS))).toList();
    }

    private Stream<AccountCoverage> current() {
        LocalDate newest = newestDate().orElse(null);
        return accounts.stream()
                .filter(account -> !account.coveredUntil().isBefore(newest.minusDays(CLOSED_AFTER_DAYS)));
    }

    /** The currencies of the accounts that have documents. */
    public Set<Currency> currencies() {
        return accounts.stream().map(AccountCoverage::currency).collect(Collectors.toUnmodifiableSet());
    }
}
