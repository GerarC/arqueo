package io.github.gerarc.arqueo.pluginapi.domain.account.model;

import io.github.gerarc.arqueo.pluginapi.domain.account.model.PeriodInfo;
import java.util.List;

/**
 * What the statements of one account cover in a year.
 *
 * @param institution the bank code
 * @param last4       the last four digits of the account number
 * @param currency    ISO 4217 code
 * @param covered     the periods the statements cover
 * @param gaps        the periods inside the year that no statement covers
 */
public record AccountCoverageInfo(String institution, String last4, String currency, List<PeriodInfo> covered,
        List<PeriodInfo> gaps) {

    public AccountCoverageInfo {
        covered = List.copyOf(covered);
        gaps = List.copyOf(gaps);
    }
}
