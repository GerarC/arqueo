package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavigationVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

/** What the screen must be able to show. */
public interface View {

    void showNavigation(NavigationVm navigation);

    void showError(ErrorVm error);
}
