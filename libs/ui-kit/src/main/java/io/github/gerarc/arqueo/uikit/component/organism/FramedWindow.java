package io.github.gerarc.arqueo.uikit.component.organism;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.FramedWindowConstants.BAR_HEIGHT;

import io.github.gerarc.arqueo.uikit.component.molecule.WindowControls;
import io.github.gerarc.arqueo.uikit.component.organism.model.FramedWindowTexts;
import io.github.gerarc.arqueo.uikit.util.window.WindowChrome;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Gives a secondary window the same frame as the main one: no native title bar, a bar of its own with the title and
 * the minimize, maximize and close buttons, dragging by that bar, resizing from the edges and a thin border. It
 * must be called before the stage is shown. The texts of the buttons come from the caller (the kit has no bundles).
 */
public final class FramedWindow {

    private FramedWindow() {
    }

    /** Makes the stage undecorated and returns the root to put in its scene: the title bar above the content. */
    public static Region frame(Stage stage, String title, Node content, FramedWindowTexts texts) {
        stage.initStyle(StageStyle.UNDECORATED);
        Label label = new Label(title == null ? "" : title);
        label.getStyleClass().add("uk-app-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox bar = new HBox(12, label, spacer,
                new WindowControls(stage, texts.minimize(), texts.maximize(), texts.restore(), texts.close()));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("uk-toolbar");
        bar.setMinHeight(BAR_HEIGHT);
        bar.setPrefHeight(BAR_HEIGHT);
        bar.setMaxHeight(BAR_HEIGHT);
        BorderPane root = new BorderPane(content);
        root.setTop(bar);
        root.setStyle("-fx-border-color: -uk-color-border; -fx-border-width: 1;");
        WindowChrome.install(stage, root, bar);
        return root;
    }
}
