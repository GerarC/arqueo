package io.github.gerarc.arqueo.domain.coverage.model;

import io.github.gerarc.arqueo.domain.account.model.Account;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * What one account has for one calendar year.
 *
 * @param accountId     deterministic id of the account
 * @param account       the account
 * @param alias         the user's own name for the account, if set
 * @param statements    the statements whose period touches the year, by period then hash
 * @param covered       covered runs, clipped to the year
 * @param gaps          uncovered runs between covered runs, clipped to the year
 * @param balanceBreaks balance breaks at a boundary that falls in the year
 * @param coversYearEnd whether some statement contains December 31 of the year
 */
public record AccountYear(
        UUID accountId,
        Account account,
        Optional<String> alias,
        List<CoveredDocument> statements,
        List<DateRange> covered,
        List<DateRange> gaps,
        List<BalanceBreak> balanceBreaks,
        boolean coversYearEnd) {

    public AccountYear {
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(account, "account");
        Objects.requireNonNull(alias, "alias");
        statements = List.copyOf(statements);
        covered = List.copyOf(covered);
        gaps = List.copyOf(gaps);
        balanceBreaks = List.copyOf(balanceBreaks);
    }
}
