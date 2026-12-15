package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.model;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import javafx.scene.Node;

import java.util.Currency;
import java.util.Set;
import java.util.UUID;

/** One tab of the Planning view: it shows itself and loads its data for the currency, range and accounts. */
public interface PlanningTab {

    String title();

    Node root();

    /** Connects the tab to its presenter. */
    void start();

    /** Loads the tab for the currency (null: none chosen), range and accounts (empty: all). */
    void load(Currency currency, DateRange range, Set<UUID> accounts);
}
