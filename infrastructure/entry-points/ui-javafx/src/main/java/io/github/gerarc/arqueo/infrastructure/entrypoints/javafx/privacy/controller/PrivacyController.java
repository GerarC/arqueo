package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.privacy.controller;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.util.Duration;

/**
 * Privacy mode: while it is on, the amounts, the tables, the charts and the account tree are blurred and the value
 * tooltips are switched off, so the window can be shown without exposing figures. It is a view state only (nothing is
 * stored). The views rebuild their content all the time, so a light sweep keeps the blur on whatever is on screen.
 */
public final class PrivacyController {

    /** Style classes of the nodes that show figures or names. */
    private static final String[] SENSITIVE = {
            ".table-view", ".chart", ".arqueo-kpi-value", ".uk-amount", ".uk-heat-map", ".tree-view",
            ".arqueo-inspector-description"};
    private static final double BLUR_RADIUS = 14;
    private static final Duration SWEEP = Duration.millis(300);

    private final BooleanProperty enabled = new SimpleBooleanProperty(this, "enabled", false);
    private final Timeline sweep = new Timeline();
    private final ToggleButton button;
    private Parent root;

    /** Builds the toggle button; call {@link #attach(Parent)} once the node to protect exists. */
    public PrivacyController(Messages messages) {
        // A window rebuilt for a language change starts with privacy off, so the tooltips must be on again.
        QuickTooltip.setEnabled(true);
        sweep.getKeyFrames().add(new KeyFrame(SWEEP, event -> apply()));
        sweep.setCycleCount(Timeline.INDEFINITE);
        button = new ToggleButton(messages.get("privacy.button"));
        button.setTooltip(new Tooltip(messages.get("privacy.tooltip")));
        button.selectedProperty().bindBidirectional(enabled);
        enabled.addListener((observable, previous, on) -> changed(on));
    }

    /** Chooses the node whose descendants are blurred and installs the shortcut (Ctrl+Shift+P) on its scene. */
    public void attach(Parent protectedRoot) {
        this.root = protectedRoot;
        protectedRoot.sceneProperty().addListener((observable, previous, scene) -> {
            if (scene != null) {
                scene.getAccelerators().put(
                        new KeyCodeCombination(KeyCode.P, KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN),
                        () -> enabled.set(!enabled.get()));
            }
        });
    }

    /** The toggle button for the top bar. */
    public ToggleButton button() {
        return button;
    }

    public BooleanProperty enabledProperty() {
        return enabled;
    }

    private void changed(boolean on) {
        QuickTooltip.setEnabled(!on);
        if (on) {
            apply();
            sweep.play();
        } else {
            sweep.stop();
            apply();
        }
    }

    /** Puts the blur on the sensitive nodes (or takes it off every node this class blurred). */
    private void apply() {
        if (root == null) {
            return;
        }
        boolean on = enabled.get();
        for (String selector : SENSITIVE) {
            for (Node node : root.lookupAll(selector)) {
                if (on) {
                    if (!(node.getEffect() instanceof GaussianBlur)) {
                        node.setEffect(new GaussianBlur(BLUR_RADIUS));
                    }
                } else if (node.getEffect() instanceof GaussianBlur) {
                    node.setEffect(null);
                }
            }
        }
    }
}
