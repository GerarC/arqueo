package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel;

import java.util.List;

/** What the centre shows for a year: a card per account and the documents that were not imported. */
public record YearOverviewVm(int year, String title, List<AccountCardVm> cards, List<RejectedGroupVm> rejected) {

    public YearOverviewVm {
        cards = List.copyOf(cards);
        rejected = List.copyOf(rejected);
    }

    public boolean isEmpty() {
        return cards.isEmpty() && rejected.isEmpty();
    }
}
