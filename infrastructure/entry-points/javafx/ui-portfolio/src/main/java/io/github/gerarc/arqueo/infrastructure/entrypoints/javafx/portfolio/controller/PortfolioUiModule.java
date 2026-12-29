package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.controller;

import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.portfolio.api.GetPortfolioServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.mapper.PortfolioMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.presenter.GetPortfolioPresenter;

import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioUiModuleConstants.VIEW;

/** The portfolio view of one window. It does not depend on the scope: it shows what the brokers last reported. */
public final class PortfolioUiModule implements UiModule {

    private final UiContext ui;
    private final PortfolioController view;

    public PortfolioUiModule(GetPortfolioServicePort portfolio, UiContext ui) {
        this.ui = ui;
        this.view = new PortfolioController(ui.messages(), ui.formats(), new PortfolioMapper(ui.messages(), ui.formats()),
                new GetPortfolioPresenter(portfolio, ui.background(), ui.ui()),
                () -> ui.host().drillDown(FlowKind.INVESTMENT));
    }

    @Override
    public List<UiViewSlot> views() {
        return List.of(new UiViewSlot(VIEW, ui.messages().get("view.mode.portfolio"), Icon.PORTFOLIO, 35,
                view::root));
    }

    @Override
    public void start() {
        view.start();
    }

    @Override
    public boolean eager() {
        return true;
    }

    @Override
    public void load(UiScope scope) {
        view.loadOnce();
    }

    /** An import may have brought a newer statement. */
    @Override
    public void refresh() {
        view.reload();
    }
}
