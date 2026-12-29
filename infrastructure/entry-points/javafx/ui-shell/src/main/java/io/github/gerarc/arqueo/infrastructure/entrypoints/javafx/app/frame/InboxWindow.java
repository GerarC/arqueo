package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiPendingItem;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.molecule.EmptyState;
import io.github.gerarc.arqueo.uikit.component.organism.ToolWindow;
import io.github.gerarc.arqueo.uikit.component.organism.model.FramedWindowTexts;
import io.github.gerarc.arqueo.uikit.component.organism.model.ToolWindowTexts;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.List;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.utils.constants.InboxWindowConstants.HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.utils.constants.InboxWindowConstants.WIDTH;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/** The "To resolve" window: everything the modules say is waiting, each with the way to deal with it. */
public final class InboxWindow {

    private final Messages messages;
    private final Supplier<List<UiPendingItem>> items;
    private final VBox list = new VBox(S);
    private final ToolWindow window;

    public InboxWindow(Messages messages, Supplier<List<UiPendingItem>> items, Supplier<Window> owner) {
        this.messages = messages;
        this.items = items;
        this.window = new ToolWindow(new ToolWindowTexts(messages.get("inbox.title"),
                new FramedWindowTexts(messages.get("window.minimize"), messages.get("window.maximize"),
                        messages.get("window.restore"), messages.get("window.close"))), owner, WIDTH, HEIGHT);
        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("uk-page-scroll");
        window.tab(messages.get("inbox.title"), scroll);
    }

    /** Opens the window with what is waiting now. */
    public void open() {
        List<UiPendingItem> waiting = items.get();
        if (waiting.isEmpty()) {
            list.getChildren().setAll(new EmptyState(messages.get("inbox.empty")));
        } else {
            list.getChildren().setAll(waiting.stream().map(this::row).toList());
        }
        window.open();
    }

    private HBox row(UiPendingItem item) {
        Label text = new Label(item.text());
        text.setWrapText(true);
        text.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(text, Priority.ALWAYS);
        Button action = new Button(item.actionLabel());
        action.setMinWidth(Button.USE_PREF_SIZE);
        action.setOnAction(event -> {
            window.close();
            item.action().run();
        });
        HBox row = new HBox(S, new Badge("!", item.tone()), text, action);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }
}
