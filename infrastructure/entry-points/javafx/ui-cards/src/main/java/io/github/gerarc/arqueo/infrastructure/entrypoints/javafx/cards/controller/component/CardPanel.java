package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.viewmodel.CycleVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.viewmodel.CardVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.viewmodel.PurchaseVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.viewmodel.UsageVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.uikit.component.atom.UsageBar;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.Figure;
import io.github.gerarc.arqueo.uikit.component.molecule.KeyValueRows;
import javafx.scene.Node;
import java.util.List;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.HISTORY_GAP;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.HIGH_USAGE;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.PANEL_SPACING;

/** One card: what to pay and until when, how much of the limit is taken and what is still owed by instalments. */
public final class CardPanel {

    private final Messages messages;

    public CardPanel(Messages messages) {
        this.messages = messages;
    }

    public Card build(CardVm card) {
        Figure total = new Figure(messages.get("cards.total"), card.total());
        VBox body = new VBox(PANEL_SPACING, total);
        card.dueDate().ifPresent(text -> body.getChildren().add(new Badge(text, Tone.WARNING)));
        card.usage().ifPresent(usage -> body.getChildren().add(new VBox(PANEL_SPACING / 3,
                bar(usage), new MutedLabel(usage.text()))));
        KeyValueRows figures = new KeyValueRows();
        card.figures().forEach(figure -> figures.add(figure.label(), figure.value()));
        body.getChildren().add(figures);
        if (!card.purchases().isEmpty()) {
            body.getChildren().add(purchases(card));
        }
        if (!card.cycles().isEmpty()) {
            body.getChildren().add(history(card));
        }
        if (!card.detailsRead()) {
            body.getChildren().add(wrapped(messages.get("cards.unread")));
        }
        Card panel = new Card(card.name(), body);
        panel.action(new MutedLabel(card.cut()));
        panel.raised();
        return panel;
    }

    private static UsageBar bar(UsageVm usage) {
        UsageBar bar = new UsageBar(usage.fraction(), usage.fraction() < HIGH_USAGE ? Tone.SUCCESS : Tone.WARNING,
                usage.text());
        bar.setMaxWidth(Double.MAX_VALUE);
        return bar;
    }

    private Node purchases(CardVm card) {
        KeyValueRows rows = new KeyValueRows();
        for (PurchaseVm purchase : card.purchases()) {
            VBox name = new VBox(new Label(purchase.description()), new MutedLabel(purchase.facts()));
            rows.getChildren().add(new BorderPane(null, null, new Label(purchase.pending()), null, name));
        }
        return new VBox(PANEL_SPACING / 3, new MutedLabel(messages.get("cards.purchases")), rows);
    }

    /** The payment history as a table; it scrolls sideways in a narrow window instead of cutting a figure. */
    private Node history(CardVm card) {
        GridPane table = new GridPane(HISTORY_GAP, PANEL_SPACING / 3);
        List<String> headers = List.of("cards.history.cut", "cards.history.due", "cards.history.asked",
                "cards.history.minimum", "cards.history.paid", "cards.history.result");
        for (int column = 0; column < headers.size(); column++) {
            table.add(whole(new MutedLabel(messages.get(headers.get(column)))), column, 0);
        }
        int row = 1;
        for (CycleVm cycle : card.cycles()) {
            table.addRow(row++, whole(new Label(cycle.cut())), whole(new Label(cycle.due())),
                    whole(new Label(cycle.asked())), whole(new Label(cycle.minimum())), whole(new Label(cycle.paid())),
                    new Badge(cycle.verdict(), cycle.tone()));
            if (cycle.interest().isPresent()) {
                table.add(whole(new MutedLabel(cycle.interest().get())), 0, row++, headers.size(), 1);
            }
        }
        ScrollPane scroll = new ScrollPane(table);
        scroll.setFitToHeight(true);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("edge-to-edge");
        return new VBox(PANEL_SPACING / 3, new MutedLabel(messages.get("cards.history")), scroll);
    }

    private static <T extends Label> T whole(T label) {
        label.setMinWidth(Region.USE_PREF_SIZE);
        return label;
    }

    private static MutedLabel wrapped(String text) {
        MutedLabel label = new MutedLabel(text);
        label.setWrapText(true);
        return label;
    }
}
