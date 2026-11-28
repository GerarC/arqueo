package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** One account of the year: its statements by reconciliation status, covered ranges, gaps and balance breaks. */
public record AccountCardVm(
        UUID accountId,
        String title,
        String tooltip,
        String statementCount,
        List<BadgeVm> statementBadges,
        List<String> covered,
        List<String> gaps,
        List<String> balanceBreaks,
        Optional<String> yearEndWarning) {

    public AccountCardVm {
        statementBadges = List.copyOf(statementBadges);
        covered = List.copyOf(covered);
        gaps = List.copyOf(gaps);
        balanceBreaks = List.copyOf(balanceBreaks);
    }
}
