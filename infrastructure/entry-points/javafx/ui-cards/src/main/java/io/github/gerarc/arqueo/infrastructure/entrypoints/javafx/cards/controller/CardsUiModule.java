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
import java.time.LocalDate;
import java.util.Comparator;
import java.util.function.Function;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.analytics.model.CardSnapshot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiPendingItem;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import java.util.Optional;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.CARDS_ORDER;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.CARDS_VIEW;

public final class CardsUiModule implements UiModule {

    private final UiContext ui;
    private final CardsController cards;
    private final GetCardReportPresenter cardPresenter;
    private final Function<Account, String> accountName;
    private List<CardSnapshot> answer = List.of();

    public CardsUiModule(GetCardReportServicePort cardReport, UiContext ui) {
        this.ui = ui;
        this.accountName = account -> ui.accountLabel().apply(account.id())
                .orElseGet(() -> ui.labels().account(account));
        CardsMapper mapper = new CardsMapper(ui.messages(), ui.formats(), accountName);
        this.cards = new CardsController(ui.messages(), ui.host()::showAll, ui.host()::owner);
        this.cardPresenter = new GetCardReportPresenter(cardReport, mapper, ui.background(), ui.ui());
    }

    @Override
    public List<UiViewSlot> views() {
        return List.of(new UiViewSlot(CARDS_VIEW, ui.messages().get("view.mode.cards"), Icon.CARDS, CARDS_ORDER,
                        cards::root));
    }

    @Override
    public void start() {
        cardPresenter.onAnswer(found -> answer = found);
        cardPresenter.attach(cards);
    }

    @Override
    public boolean eager() {
        return true;
    }

    /** The payments still ahead, soonest first. */
    @Override
    public List<UiPendingItem> pending() {
        LocalDate today = LocalDate.now();
        return answer.stream()
                .filter(card -> card.dueDate().filter(date -> !date.isBefore(today)).isPresent()
                        && card.totalPayment().filter(total -> total.amount().signum() > 0).isPresent())
                .sorted(Comparator.comparing(card -> card.dueDate().orElseThrow()))
                .map(card -> new UiPendingItem(Tone.WARNING, ui.messages().get("cards.pending",
                        accountName.apply(card.account()), ui.formats().money(card.totalPayment().orElseThrow()),
                        ui.formats().date(card.dueDate().orElseThrow())),
                        ui.messages().get("cards.pending.action"), () -> ui.host().showView(CARDS_VIEW)))
                .toList();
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
