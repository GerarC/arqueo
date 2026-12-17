package io.github.gerarc.arqueo.uikit.component.organism;

import javafx.beans.value.ObservableValue;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.StageStyle;
import javafx.stage.Window;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DialogFrameConstants.BAR_HEIGHT;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DialogFrameConstants.CONTENT_BOTTOM;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DialogFrameConstants.CONTENT_SIDE;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DialogFrameConstants.CONTENT_TOP;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DialogFrameConstants.FRAMED_CLASS;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DialogFrameConstants.PROBLEM_CLASS;

/**
 * Takes the native title bar off a dialog and puts a bar of its own in its header: the title, and dragging by it.
 * Call it after the title is set and before the dialog is shown. A dialog is closed with its own buttons.
 */
public final class DialogFrame {

    private DialogFrame() {
    }

    public static void undecorate(Dialog<?> dialog) {
        undecorate(dialog, null);
    }

    /** Like {@link #undecorate(Dialog)} with a node (an icon that tells the kind of dialog) before the title. */
    public static void undecorate(Dialog<?> dialog, Node leading) {
        DialogPane pane = dialog.getDialogPane();
        if (pane.getStyleClass().contains(FRAMED_CLASS)) {
            return;
        }
        dialog.initStyle(StageStyle.UNDECORATED);
        Label title = new Label(dialog.getTitle() == null ? "" : dialog.getTitle());
        title.getStyleClass().add("uk-app-title");
        HBox bar = new HBox(8);
        if (leading != null) {
            bar.getChildren().add(leading);
        }
        bar.getChildren().add(title);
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
        pane.setHeader(bar);
        pane.getStyleClass().add(FRAMED_CLASS);
        // The content must not touch the frame: give it side margins now and whenever it is replaced.
        inset(pane.getContent());
        pane.contentProperty().addListener((_, _, content) -> inset(content));
    }

    /**
     * Keeps a button of the dialog disabled while the form has a problem, and says why. A disabled button gets no
     * mouse events, so the reason is written in the dialog itself (under its content, when that is a vertical box) and
     * not only in a tooltip. The problem text is empty or null when the form is valid; it is re-read whenever the
     * observed value changes. Enter confirms and Esc cancels through the default and cancel buttons of the dialog.
     */
    public static void requireValid(Dialog<?> dialog, ButtonType button, ObservableValue<String> problem) {
        DialogPane pane = dialog.getDialogPane();
        Node node = pane.lookupButton(button);
        if (node == null) {
            return;
        }
        Label reason = new Label();
        reason.getStyleClass().addAll(PROBLEM_CLASS, "uk-muted");
        reason.setWrapText(true);
        reason.managedProperty().bind(reason.visibleProperty());
        boolean inside = pane.getContent() instanceof VBox;
        if (inside) {
            ((VBox) pane.getContent()).getChildren().add(reason);
        }
        Tooltip tip = new Tooltip();
        Runnable refresh = () -> {
            String text = problem.getValue();
            boolean invalid = text != null && !text.isBlank();
            node.setDisable(invalid);
            node.setAccessibleHelp(invalid ? text : null);
            reason.setText(invalid ? text : "");
            reason.setVisible(inside && invalid);
            // Without room in the content the reason goes in a tooltip of the button bar (it still gets the mouse).
            Node bar = node.getParent();
            if (!inside && bar != null) {
                tip.setText(invalid ? text : "");
                if (invalid) {
                    Tooltip.install(bar, tip);
                } else {
                    Tooltip.uninstall(bar, tip);
                }
            }
        };
        problem.addListener((_, _, _) -> refresh.run());
        refresh.run();
    }

    private static void inset(Node content) {
        if (content instanceof Region region) {
            Insets own = region.getPadding();
            region.setPadding(new Insets(Math.max(own.getTop(), CONTENT_TOP), Math.max(own.getRight(), CONTENT_SIDE),
                    Math.max(own.getBottom(), CONTENT_BOTTOM), Math.max(own.getLeft(), CONTENT_SIDE)));
        }
    }
}
