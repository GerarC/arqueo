package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.controller;

import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.domain.classification.api.ListCategoriesServicePort;
import io.github.gerarc.arqueo.domain.profile.api.GetFinancialProfileServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.mapper.ProfileMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.presenter.GetFinancialProfilePresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;

import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.utils.constants.ProfileUiModuleConstants.VIEW;

/** The profile view of one window. */
public final class ProfileUiModule implements UiModule {

    private final UiContext ui;
    private final ProfileController view;

    public ProfileUiModule(GetFinancialProfileServicePort profile, ListCategoriesServicePort categories, UiContext ui) {
        this.ui = ui;
        this.view = new ProfileController(ui.messages(), ui.formats(), new ProfileMapper(ui.messages()),
                new GetFinancialProfilePresenter(profile, categories, ui.background(), ui.ui()),
                (category, range) -> ui.host().drillDownCategory(category, range),
                kind -> ui.host().drillDown(kind));
    }

    @Override
    public List<UiViewSlot> views() {
        return List.of(new UiViewSlot(VIEW, ui.messages().get("view.mode.profile"), Icon.PROFILE, 40, view::root));
    }

    @Override
    public void start() {
        view.start();
    }

    /** Reads on every change of the scope, so the answer is ready when the user opens the view. */
    @Override
    public boolean eager() {
        return true;
    }

    @Override
    public void load(UiScope scope) {
        view.load(scope.currency(), scope.range(), scope.accounts());
    }
}
