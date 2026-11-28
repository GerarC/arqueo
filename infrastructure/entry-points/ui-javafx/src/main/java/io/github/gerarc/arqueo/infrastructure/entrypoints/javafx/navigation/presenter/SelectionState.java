package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavNode;

/** What the user has selected, kept outside the window so a rebuild (language change) can restore it. */
public final class SelectionState {

    private NavNode selected;
    private int yearTab;
    private int accountTab;

    public NavNode selected() {
        return selected;
    }

    public void select(NavNode node) {
        this.selected = node;
    }

    public int yearTab() {
        return yearTab;
    }

    public void yearTab(int index) {
        this.yearTab = index;
    }

    public int accountTab() {
        return accountTab;
    }

    public void accountTab(int index) {
        this.accountTab = index;
    }
}
