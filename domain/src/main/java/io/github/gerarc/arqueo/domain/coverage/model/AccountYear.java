package io.github.gerarc.arqueo.domain.coverage.model;

import io.github.gerarc.arqueo.domain.account.model.Account;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * What one ledger of an account (one currency) has for one calendar year. An account with statements in several
 * currencies has one entry per currency.
 *
 * @param accountId     deterministic id of the account
 * @param account       the account
 * @param currency      the currency of the ledger
 * @param alias         the user's own name for the account, if set
 * @param previousAccountId the account this one continues, if the user linked one
 * @param statements    the statements whose period touches the year, by period then hash
 * @param covered       covered runs, clipped to the year
 * @param gaps          uncovered runs between covered runs, clipped to the year
 * @param balanceBreaks balance breaks at a boundary that falls in the year
 * @param coversYearEnd whether some statement contains December 31 of the year
 */
public record AccountYear(
        UUID accountId,
        Account account,
        Currency currency,
        Optional<String> alias,
        Optional<UUID> previousAccountId,
        List<CoveredDocument> statements,
        List<DateRange> covered,
        List<DateRange> gaps,
        List<BalanceBreak> balanceBreaks,
        boolean coversYearEnd) {

    /** An account year whose account has no previous account. */
    public AccountYear(UUID accountId, Account account, Currency currency, Optional<String> alias,
            List<CoveredDocument> statements, List<DateRange> covered, List<DateRange> gaps,
            List<BalanceBreak> balanceBreaks, boolean coversYearEnd) {
        this(accountId, account, currency, alias, Optional.empty(), statements, covered, gaps, balanceBreaks,
                coversYearEnd);
    }

    public AccountYear {
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(account, "account");
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(alias, "alias");
        Objects.requireNonNull(previousAccountId, "previousAccountId");
        statements = List.copyOf(statements);
        covered = List.copyOf(covered);
        gaps = List.copyOf(gaps);
        balanceBreaks = List.copyOf(balanceBreaks);
    }
}
