package io.github.gerarc.arqueo.uikit.component.organism;

import javafx.stage.Window;
import javafx.stage.WindowEvent;
import io.github.gerarc.arqueo.uikit.component.molecule.WindowControls;
import io.github.gerarc.arqueo.uikit.component.organism.model.FramedWindowTexts;
import io.github.gerarc.arqueo.uikit.util.window.WindowChrome;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.FramedWindowConstants.BAR_HEIGHT;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.FramedWindowConstants.CLOSE_ONLY_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.FramedWindowConstants.MIN_HEIGHT;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.FramedWindowConstants.MIN_WIDTH;

/**
 * Gives a secondary window the same frame as the main one: no native title bar, a bar of its own with the title and
 * the minimize, maximize and close buttons, dragging by that bar, resizing from the edges and a thin border. It
 * must be called before the stage is shown. The window cannot be made smaller than a minimum size, and Escape closes it
 * (unless a control inside already used the key, such as an open drop-down or a cell being edited). The texts of the
 * buttons come from the caller (the kit has no bundles).
 */
public final class FramedWindow {

    private FramedWindow() {
    }

    /** Makes the stage undecorated and returns the root to put in its scene: the title bar above the content. */
    public static Region frame(Stage stage, String title, Node content, FramedWindowTexts texts) {
        stage.initStyle(StageStyle.UNDECORATED);
        stage.setMinWidth(MIN_WIDTH);
        stage.setMinHeight(MIN_HEIGHT);
        Label label = new Label(title == null ? "" : title);
        label.getStyleClass().add("uk-app-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        WindowControls controls =
                new WindowControls(stage, texts.minimize(), texts.maximize(), texts.restore(), texts.close());
        // As wide as a phone there is nothing to minimize or maximize to, and the title needs the room.
        stage.widthProperty().addListener((observable, previous, width) ->
                controls.setCloseOnly(width.doubleValue() < CLOSE_ONLY_WIDTH));
        HBox bar = new HBox(12, label, spacer, controls);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("uk-toolbar");
        bar.setMinHeight(BAR_HEIGHT);
        bar.setPrefHeight(BAR_HEIGHT);
        bar.setMaxHeight(BAR_HEIGHT);
        BorderPane root = new BorderPane(content);
        root.setTop(bar);
        root.setStyle("-fx-border-color: -uk-color-border; -fx-border-width: 1;");
        root.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE && !event.isConsumed()) {
                stage.close();
                event.consume();
            }
        });
        WindowChrome.install(stage, root, bar);
        stage.addEventHandler(WindowEvent.WINDOW_SHOWN, event -> fitOwner(stage));
        return root;
    }

    /** Opened from a window the size of a phone, a window covers it instead of spilling over its sides. */
    private static void fitOwner(Stage stage) {
        if (!(stage.getOwner() instanceof Window owner)) {
            return;
        }
        if (stage.getWidth() > owner.getWidth()) {
            stage.setMinWidth(Math.min(stage.getMinWidth(), owner.getWidth()));
            stage.setWidth(owner.getWidth());
            stage.setX(owner.getX());
        }
        if (stage.getHeight() > owner.getHeight()) {
            stage.setMinHeight(Math.min(stage.getMinHeight(), owner.getHeight()));
            stage.setHeight(owner.getHeight());
            stage.setY(owner.getY());
        }
    }
}
