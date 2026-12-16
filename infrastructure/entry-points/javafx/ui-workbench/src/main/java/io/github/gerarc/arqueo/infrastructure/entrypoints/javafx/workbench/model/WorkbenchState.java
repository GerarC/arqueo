package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.workbench.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.DashboardFilter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter.SelectionState;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.workbench.presenter.WorkbenchPresenters;

/** What the workbench keeps while the window is built again (a language change): selection, filter and presenters. */
public record WorkbenchState(SelectionState selection, DashboardFilter filter, WorkbenchPresenters presenters) {
}
