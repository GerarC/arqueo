package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.component.molecule.ToastHost;
import io.github.gerarc.arqueo.uikit.component.organism.model.ToolWindowTexts;
import io.github.gerarc.arqueo.uikit.theme.Theme;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.function.Supplier;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * Shell of a secondary window (tax, classification): a framed, non-blocking stage owned by the main window, with a
 * header slot, a tab pane and a toast area. Build it once, add the header and the tabs, then call {@link #open()};
 * the stage is created on the first open and reused afterwards.
 */
public final class ToolWindow {

    private final ToolWindowTexts texts;
    private final Supplier<Window> owner;
    private final double width;
    private final double height;
    private final VBox content = new VBox(S);
    private final TabPane tabs = new TabPane();
    private final ToastHost toasts = new ToastHost();
    private Stage stage;

    public ToolWindow(ToolWindowTexts texts, Supplier<Window> owner, double width, double height) {
        this.texts = texts;
        this.owner = owner;
        this.width = width;
        this.height = height;
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        content.setPadding(new Insets(M));
        content.getChildren().add(tabs);
    }

    /** Adds a node above the tabs (a notice, a toolbar). */
    public ToolWindow header(Node node) {
        content.getChildren().add(content.getChildren().size() - 1, node);
        return this;
    }

    public ToolWindow tab(String title, Node body) {
        tabs.getTabs().add(new Tab(title, body));
        return this;
    }

    /** Brings the tab with that body to the front. */
    public void select(Node body) {
        tabs.getTabs().stream().filter(tab -> tab.getContent() == body).findFirst()
                .ifPresent(tabs.getSelectionModel()::select);
    }

    /** Shows the window, or brings it to the front when it is already open. */
    public void open() {
        if (stage == null) {
            stage = build();
        }
        stage.show();
        stage.toFront();
    }

    public void close() {
        if (stage != null) {
            stage.close();
        }
    }

    public boolean isShowing() {
        return stage != null && stage.isShowing();
    }

    /** The stage (null before the first open), for file choosers and dialogs that need an owner. */
    public Stage stage() {
        return stage;
    }

    public void toast(String text, Tone tone) {
        toasts.show(text, tone);
    }

    private Stage build() {
        StackPane root = new StackPane(content, toasts);
        StackPane.setAlignment(toasts, Pos.BOTTOM_RIGHT);
        Stage created = new Stage();
        Window parent = owner.get();
        if (parent != null) {
            created.initOwner(parent);
        }
        created.setTitle(texts.title());
        Scene scene = new Scene(FramedWindow.frame(created, texts.title(), root, texts.buttons()), width, height);
        Theme.apply(scene);
        created.setScene(scene);
        return created;
    }
}
