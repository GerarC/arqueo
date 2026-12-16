package io.github.gerarc.arqueo.domain.coverage.model;

import io.github.gerarc.arqueo.domain.account.model.Account;

import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Which days of one ledger of an account (one currency) are covered by stored statements. An account with
 * statements in several currencies has one coverage per currency.
 *
 * @param accountId     deterministic id of the account
 * @param account       the account
 * @param currency      the currency of the ledger
 * @param firstDate     first covered day
 * @param coveredUntil  last covered day (nothing after it is reported as a gap)
 * @param covered       merged runs of covered days, in order
 * @param gaps          runs of uncovered days between the first and the last covered day
 * @param documents     the statements, by period then hash
 * @param balanceBreaks adjacent statements whose balances do not chain
 */
public record AccountCoverage(
        UUID accountId,
        Account account,
        Currency currency,
        LocalDate firstDate,
        LocalDate coveredUntil,
        List<DateRange> covered,
        List<DateRange> gaps,
        List<CoveredDocument> documents,
        List<BalanceBreak> balanceBreaks) {

    public AccountCoverage {
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(account, "account");
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(firstDate, "firstDate");
        Objects.requireNonNull(coveredUntil, "coveredUntil");
        covered = List.copyOf(covered);
        gaps = List.copyOf(gaps);
        documents = List.copyOf(documents);
        balanceBreaks = List.copyOf(balanceBreaks);
    }

    /** Whether some statement covers the day (for example, December 31 for the income-tax report). */
    public boolean covers(LocalDate date) {
        return covered.stream().anyMatch(range -> range.contains(date));
    }

    /** The statements whose period contains the day. */
    public List<CoveredDocument> statementsCovering(LocalDate date) {
        return documents.stream().filter(document -> document.period().contains(date)).toList();
    }
}
