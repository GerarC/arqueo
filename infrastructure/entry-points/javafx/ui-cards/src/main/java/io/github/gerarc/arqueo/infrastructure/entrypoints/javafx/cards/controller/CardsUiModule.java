package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.controller;

import io.github.gerarc.arqueo.domain.analytics.api.GetCardReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.mapper.CardsMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.presenter.GetCardReportPresenter;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;

import java.util.List;
import java.util.Optional;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.CARDS_ORDER;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.CARDS_VIEW;

public final class CardsUiModule implements UiModule {

    private final UiContext ui;
    private final CardsController cards;
    private final GetCardReportPresenter cardPresenter;

    public CardsUiModule(GetCardReportServicePort cardReport, UiContext ui) {
        this.ui = ui;
        CardsMapper mapper = new CardsMapper(ui.messages(), ui.formats(),
                account -> ui.accountLabel().apply(account.id()).orElseGet(() -> ui.labels().account(account)));
        this.cards = new CardsController(ui.messages(), ui.host()::showAll);
        this.cardPresenter = new GetCardReportPresenter(cardReport, mapper, ui.background(), ui.ui());
    }

    @Override
    public List<UiViewSlot> views() {
        return List.of(new UiViewSlot(CARDS_VIEW, ui.messages().get("view.mode.cards"), Icon.CARDS, CARDS_ORDER,
                        cards::root));
    }

    @Override
    public void start() {
        cardPresenter.attach(cards);
    }

    @Override
    public boolean eager() {
        return true;
    }

    @Override
    public void load(UiScope scope) {
        Optional<SummaryQuery> query = scope.currency() == null || scope.range() == null ? Optional.empty()
                : Optional.of(new SummaryQuery(scope.currency(), scope.range(), scope.accounts()));
        cardPresenter.load(query);
    }

    @Override
    public void refresh() {
        cardPresenter.refresh();
    }
}
