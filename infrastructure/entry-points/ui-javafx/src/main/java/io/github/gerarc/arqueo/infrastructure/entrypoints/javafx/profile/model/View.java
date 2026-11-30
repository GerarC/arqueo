package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.viewmodel.ProfileVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

/** What the screen must be able to show. */
public interface View {

    void showLoading();

    void showNoCurrency();

    void showProfile(ProfileVm profile);

    void showError(ErrorVm error);
}
