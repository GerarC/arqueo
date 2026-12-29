package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.controller.component;

import javafx.scene.layout.HBox;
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
import javafx.geometry.HPos;
import javafx.geometry.VPos;
import javafx.stage.Window;
import java.util.function.Supplier;
import javafx.scene.control.ScrollPane;
import io.github.gerarc.arqueo.uikit.component.atom.TextButton;
import io.github.gerarc.arqueo.uikit.component.organism.ToolWindow;
import io.github.gerarc.arqueo.uikit.component.organism.model.FramedWindowTexts;
import io.github.gerarc.arqueo.uikit.component.organism.model.ToolWindowTexts;
import javafx.geometry.Pos;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.Priority;
import javafx.scene.Node;
import java.util.List;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.HISTORY_GAP;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.HISTORY_TABLE_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.HISTORY_ROWS;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.HISTORY_WINDOW_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.HISTORY_WINDOW_HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.HISTORY_ROW_GAP;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.HIGH_USAGE;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.utils.constants.CardsConstants.PANEL_SPACING;

/** One card: what to pay and until when, how much of the limit is taken and what is still owed by instalments. */
public final class CardPanel {

    private final Messages messages;

    private final Supplier<Window> owner;

    public CardPanel(Messages messages, Supplier<Window> owner) {
        this.messages = messages;
        this.owner = owner;
    }

    public Card build(CardVm card) {
        Figure total = new Figure(messages.get("cards.total"), card.total());
        VBox body = new VBox(PANEL_SPACING, total);
        card.dueDate().ifPresent(text -> body.getChildren().add(new Badge(text, Tone.WARNING)));
        card.usage().ifPresent(usage -> body.getChildren().add(new VBox(PANEL_SPACING / 3,
                bar(usage), wrapped(usage.text()))));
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
        panel.action(whole(new MutedLabel(card.cut())));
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

    /** The latest cuts; a card with years of history opens the rest in a window, so its panel keeps its size. */
    private Node history(CardVm card) {
        List<CycleVm> cycles = card.cycles();
        VBox box = new VBox(PANEL_SPACING / 3, new MutedLabel(messages.get("cards.history", card.currency())),
                responsive(cycles.subList(0, Math.min(HISTORY_ROWS, cycles.size()))));
        if (cycles.size() > HISTORY_ROWS) {
            box.getChildren().add(new TextButton(
                    messages.get("cards.history.all", String.valueOf(cycles.size())), () -> openHistory(card)));
        }
        return box;
    }

    private void openHistory(CardVm card) {
        ToolWindow window = new ToolWindow(new ToolWindowTexts(card.name(),
                new FramedWindowTexts(messages.get("window.minimize"), messages.get("window.maximize"),
                        messages.get("window.restore"), messages.get("window.close"))),
                owner, HISTORY_WINDOW_WIDTH, HISTORY_WINDOW_HEIGHT);
        ScrollPane scroll = new ScrollPane(responsive(card.cycles()));
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("uk-page-scroll");
        window.tab(messages.get("cards.history", card.currency()), scroll);
        window.open();
    }

    /** The history as columns, or as one block per cut where the columns do not fit. */
    private Node responsive(List<CycleVm> cycles) {
        VBox host = new VBox(table(cycles));
        host.setMinWidth(0);
        host.widthProperty().addListener((observable, previous, width) -> {
            boolean narrow = width.doubleValue() < HISTORY_TABLE_WIDTH;
            if (narrow != host.getChildren().getFirst() instanceof VBox) {
                host.getChildren().setAll(narrow ? stacked(cycles) : table(cycles));
            }
        });
        return host;
    }

    private VBox stacked(List<CycleVm> cycles) {
        VBox list = new VBox(HISTORY_GAP);
        for (CycleVm cycle : cycles) {
            Region gap = new Region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            VBox block = new VBox(new HBox(PANEL_SPACING / 3, whole(new Label(cycle.cut())), gap,
                    new Badge(cycle.verdict(), cycle.tone())));
            cycle.due().ifPresent(text -> block.getChildren().add(new MutedLabel(text)));
            block.getChildren().add(wrappedValue(messages.get("cards.history.asked") + " " + cycle.asked()
                    + " · " + messages.get("cards.history.paid") + " " + cycle.paid()));
            cycle.minimum().ifPresent(text -> block.getChildren().add(new MutedLabel(text)));
            cycle.interest().ifPresent(text -> block.getChildren().add(wrapped(text)));
            list.getChildren().add(block);
        }
        return list;
    }

    /**
     * The cut with its due date, what was asked, what was paid and how it went. The currency is said once, in the
     * title, so the four columns fit a card.
     */
    private GridPane table(List<CycleVm> cycles) {
        GridPane table = new GridPane(HISTORY_GAP, HISTORY_ROW_GAP);
        ColumnConstraints first = new ColumnConstraints();
        first.setHgrow(Priority.ALWAYS);
        table.getColumnConstraints().addAll(first, rightAligned(), rightAligned(), rightAligned());
        List<String> headers = List.of("cards.history.cut", "cards.history.asked", "cards.history.paid",
                "cards.history.result");
        for (int column = 0; column < headers.size(); column++) {
            table.add(whole(new MutedLabel(messages.get(headers.get(column)))), column, 0);
        }
        int row = 1;
        for (CycleVm cycle : cycles) {
            VBox cut = new VBox(whole(new Label(cycle.cut())));
            cycle.due().ifPresent(text -> cut.getChildren().add(whole(new MutedLabel(text))));
            VBox asked = new VBox(whole(new Label(cycle.asked())));
            asked.setAlignment(Pos.TOP_RIGHT);
            cycle.minimum().ifPresent(text -> asked.getChildren().add(whole(new MutedLabel(text))));
            Label paid = whole(new Label(cycle.paid()));
            Badge verdict = new Badge(cycle.verdict(), cycle.tone());
            table.addRow(row++, cut, asked, paid, verdict);
            List.of(cut, asked, paid, verdict).forEach(node -> GridPane.setValignment(node, VPos.TOP));
            if (cycle.interest().isPresent()) {
                table.add(wrapped(cycle.interest().get()), 0, row++, headers.size(), 1);
            }
        }
        return table;
    }

    private static ColumnConstraints rightAligned() {
        ColumnConstraints column = new ColumnConstraints();
        column.setHalignment(HPos.RIGHT);
        return column;
    }

    private static <T extends Label> T whole(T label) {
        label.setMinWidth(Region.USE_PREF_SIZE);
        return label;
    }

    private static Label wrappedValue(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        return label;
    }

    private static MutedLabel wrapped(String text) {
        MutedLabel label = new MutedLabel(text);
        label.setWrapText(true);
        return label;
    }
}
