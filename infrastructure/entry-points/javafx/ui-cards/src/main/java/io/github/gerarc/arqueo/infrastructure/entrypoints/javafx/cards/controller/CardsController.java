package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.controller;

import io.github.gerarc.arqueo.uikit.component.atom.ConclusionLabel;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.controller.component.CardPanel;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.model.CardsView;
import io.github.gerarc.arqueo.uikit.component.molecule.ResponsiveGrid;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.viewmodel.CardVm;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.template.ReportPage;
import javafx.scene.control.ScrollPane;
import io.github.gerarc.arqueo.uikit.component.atom.TextButton;
import java.util.function.Supplier;
import javafx.stage.Window;

import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.CARD_COLUMNS;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.CARD_MIN_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.GAP;

public final class CardsController implements CardsView {

    private final Messages messages;
    private final Runnable showAll;
    private final CodeMessages codes;
    private final ReportPage page = new ReportPage();
    private final CardPanel panels;

    public CardsController(Messages messages, Runnable showAll, Supplier<Window> owner) {
        this.showAll = showAll;
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.panels = new CardPanel(messages, owner);
        page.showPlaceholder(new EmptyState(messages.get("summary.noCurrency")));
    }

    public ScrollPane root() {
        return page.root();
    }

    @Override
    public void showLoading() {
        page.showLoading(messages.get("app.loading"));
    }

    @Override
    public void showNoCurrency() {
        page.showPlaceholder(new EmptyState(messages.get("summary.noCurrency")));
    }

    @Override
    public void showError(ErrorVm error) {
        page.showError(messages.get("cards.loadError", codes.describe(error.code(), error.params())));
    }

    @Override
    public void showCards(List<CardVm> cards) {
        page.ready();
        if (cards.isEmpty()) {
            page.content().getChildren().setAll(new EmptyState(messages.get("cards.empty")),
                    new TextButton(messages.get("empty.showAll"), showAll));
            return;
        }
        ResponsiveGrid grid = new ResponsiveGrid(CARD_MIN_WIDTH, GAP);
        grid.maxColumnsProperty().set(CARD_COLUMNS);
        grid.getChildren().addAll(cards.stream().map(panels::build).toList());
        long asking = cards.stream().filter(card -> card.dueDate().isPresent()).count();
        ConclusionLabel conclusion = new ConclusionLabel(asking == 0 ? messages.get("cards.conclusion.none")
                : messages.get("cards.conclusion.some", String.valueOf(asking), String.valueOf(cards.size())));
        page.content().getChildren().setAll(conclusion, grid);
    }
}
