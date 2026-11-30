package io.github.gerarc.arqueo.uikit.component.organism;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DialogFrameConstants.BAR_HEIGHT;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.stage.StageStyle;
import javafx.stage.Window;

/**
 * Takes the native title bar off a dialog and puts a bar of its own in its header: the title, and dragging by it.
 * Call it after the title is set and before the dialog is shown. A dialog is closed with its own buttons.
 */
public final class DialogFrame {

    private DialogFrame() {
    }

    public static void undecorate(Dialog<?> dialog) {
        dialog.initStyle(StageStyle.UNDECORATED);
        Label title = new Label(dialog.getTitle() == null ? "" : dialog.getTitle());
        title.getStyleClass().add("uk-app-title");
        HBox bar = new HBox(title);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(0, 12, 0, 12));
        bar.setMinHeight(BAR_HEIGHT);
        bar.getStyleClass().add("uk-toolbar");
        double[] grab = new double[2];
        bar.setOnMousePressed(event -> {
            Window window = bar.getScene().getWindow();
            grab[0] = event.getScreenX() - window.getX();
            grab[1] = event.getScreenY() - window.getY();
        });
        bar.setOnMouseDragged(event -> {
            Window window = bar.getScene().getWindow();
            window.setX(event.getScreenX() - grab[0]);
            window.setY(event.getScreenY() - grab[1]);
        });
        DialogPane pane = dialog.getDialogPane();
        pane.setHeader(bar);
        pane.setStyle("-fx-border-color: -uk-color-border; -fx-border-width: 1;");
    }
}
