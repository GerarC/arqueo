package io.github.gerarc.arqueo.uikit.component.molecule;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.WindowControlsConstants.CLOSE_ICON;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.WindowControlsConstants.MAXIMIZE_ICON;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.WindowControlsConstants.MINIMIZE_ICON;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.WindowControlsConstants.RESTORE_ICON;

import io.github.gerarc.arqueo.uikit.util.window.WindowChrome;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

/**
 * The minimize, maximize/restore and close buttons of an undecorated window. The icons are vector paths; the
 * maximize button follows the state kept by {@link WindowChrome}. The tooltips come from the caller (the kit has no bundles).
 */
public final class WindowControls extends HBox {

    private final Button maximize = new Button();
    private final ChangeListener<Boolean> stateListener = (observable, previous, maximized) -> refreshMaximize(maximized);
    private final String maximizeTooltip;
    private final String restoreTooltip;

    public WindowControls(Stage stage, String minimizeTooltip, String maximizeTooltip, String restoreTooltip,
            String closeTooltip) {
        this.maximizeTooltip = maximizeTooltip;
        this.restoreTooltip = restoreTooltip;
        getStyleClass().add("uk-window-controls");
        setAlignment(Pos.CENTER);

        Button minimize = button(MINIMIZE_ICON, false, minimizeTooltip);
        minimize.setOnAction(event -> stage.setIconified(true));
        maximize.getStyleClass().add("uk-window-button");
        maximize.setFocusTraversable(false);
        maximize.setOnAction(event -> WindowChrome.toggleMaximized(stage));
        Button close = button(CLOSE_ICON, true, closeTooltip);
        close.getStyleClass().add("uk-window-close");
        close.setOnAction(event -> WindowChrome.close(stage));
        getChildren().addAll(minimize, maximize, close);

        // The property lives as long as the stage; the listener is only attached while this node is in a scene.
        var state = WindowChrome.maximizedProperty(stage);
        refreshMaximize(state.get());
        sceneProperty().addListener((observable, previous, scene) -> {
            state.removeListener(stateListener);
            if (scene != null) {
                state.addListener(stateListener);
                refreshMaximize(state.get());
            }
        });
    }

    private void refreshMaximize(boolean maximized) {
        maximize.setGraphic(icon(maximized ? RESTORE_ICON : MAXIMIZE_ICON, false));
        maximize.setTooltip(new Tooltip(maximized ? restoreTooltip : maximizeTooltip));
    }

    private static Button button(String path, boolean stroked, String tooltip) {
        Button button = new Button();
        button.getStyleClass().add("uk-window-button");
        button.setGraphic(icon(path, stroked));
        button.setTooltip(new Tooltip(tooltip));
        button.setFocusTraversable(false);
        return button;
    }

    private static Node icon(String path, boolean stroked) {
        SVGPath icon = new SVGPath();
        icon.setContent(path);
        icon.getStyleClass().add(stroked ? "uk-window-icon-stroke" : "uk-window-icon");
        return icon;
    }
}
