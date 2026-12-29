package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import io.github.gerarc.arqueo.uikit.util.window.WindowChrome;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.WindowControlsConstants.BUTTON_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.WindowControlsConstants.CLOSE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.WindowControlsConstants.CLOSE_ICON;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.WindowControlsConstants.ICON_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.WindowControlsConstants.ICON_STROKE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.WindowControlsConstants.MAXIMIZE_ICON;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.WindowControlsConstants.MINIMIZE_ICON;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.WindowControlsConstants.RESTORE_ICON;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.WindowControlsConstants.STYLE_CLASS;

/**
 * The minimize, maximize/restore and close buttons of an undecorated window. The icons are vector paths; the
 * maximize button follows the state kept by {@link WindowChrome}. The buttons take keyboard focus and are named by
 * their tooltips, which come from the caller (the kit has no bundles of its own for them).
 */
public final class WindowControls extends HBox {

    private final Button maximize = new Button();
    private final Tooltip maximizeTip = QuickTooltip.create("");
    private final ChangeListener<Boolean> stateListener = (observable, previous, maximized) -> refreshMaximize(maximized);
    private final String maximizeText;
    private final String restoreText;

    private final Button[] sizing;

    /** Leaves only the close button, for a window the size of a phone. */
    public void setCloseOnly(boolean only) {
        for (Button button : sizing) {
            button.setVisible(!only);
            button.setManaged(!only);
        }
    }

    public WindowControls(Stage stage, String minimizeTooltip, String maximizeTooltip, String restoreTooltip,
            String closeTooltip) {
        this.maximizeText = maximizeTooltip;
        this.restoreText = restoreTooltip;
        getStyleClass().add(STYLE_CLASS);
        setAlignment(Pos.CENTER);
        Button minimize = button(MINIMIZE_ICON, false, minimizeTooltip);
        minimize.setOnAction(event -> stage.setIconified(true));
        maximize.getStyleClass().add(BUTTON_CLASS);
        maximize.setTooltip(maximizeTip);
        maximize.setOnAction(event -> WindowChrome.toggleMaximized(stage));
        Button close = button(CLOSE_ICON, true, closeTooltip);
        close.getStyleClass().add(CLOSE_CLASS);
        close.setOnAction(event -> WindowChrome.close(stage));
        getChildren().addAll(minimize, maximize, close);
        this.sizing = new Button[] {minimize, maximize};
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
        String text = maximized ? restoreText : maximizeText;
        maximize.setGraphic(icon(maximized ? RESTORE_ICON : MAXIMIZE_ICON, false));
        maximizeTip.setText(text);
        maximize.setAccessibleText(text);
    }

    private static Button button(String path, boolean stroked, String tooltip) {
        Button button = new Button();
        button.getStyleClass().add(BUTTON_CLASS);
        button.setGraphic(icon(path, stroked));
        button.setTooltip(QuickTooltip.create(tooltip));
        button.setAccessibleText(tooltip);
        return button;
    }

    private static Node icon(String path, boolean stroked) {
        SVGPath icon = new SVGPath();
        icon.setContent(path);
        icon.getStyleClass().add(stroked ? ICON_STROKE_CLASS : ICON_CLASS);
        return icon;
    }
}
