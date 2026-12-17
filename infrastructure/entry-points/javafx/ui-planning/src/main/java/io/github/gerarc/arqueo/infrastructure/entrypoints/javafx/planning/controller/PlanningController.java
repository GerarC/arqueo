package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.controller;

import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.model.PlanningTab;
import javafx.scene.Node;
import javafx.scene.control.Tab;
import io.github.gerarc.arqueo.uikit.component.molecule.TabbedPane;

import java.util.Currency;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * The Planning view: a tab pane over the global filter. Only the tab on screen is loaded; choosing another tab loads
 * it with the last currency, range and accounts the filter gave.
 */
public final class PlanningController {

    private final List<PlanningTab> tabs;
    private final TabbedPane root = new TabbedPane();
    private Currency currency;
    private DateRange range;
    private Set<UUID> accounts = Set.of();

    public PlanningController(List<PlanningTab> tabs) {
        this.tabs = List.copyOf(tabs);
        for (PlanningTab tab : this.tabs) {
            root.tab(tab.title(), tab.root()).setUserData(tab);
        }
        root.getSelectionModel().selectedItemProperty().addListener((observable, previous, current) -> loadSelected());
    }

    public Node root() {
        return root;
    }

    public void start() {
        tabs.forEach(PlanningTab::start);
    }

    /** Remembers the filter and loads the tab on screen. */
    public void load(Currency newCurrency, DateRange newRange, Set<UUID> newAccounts) {
        this.currency = newCurrency;
        this.range = newRange;
        this.accounts = Set.copyOf(newAccounts);
        loadSelected();
    }

    private void loadSelected() {
        Tab selected = root.getSelectionModel().getSelectedItem();
        if (selected != null && selected.getUserData() instanceof PlanningTab tab) {
            tab.load(currency, range, accounts);
        }
    }
}
