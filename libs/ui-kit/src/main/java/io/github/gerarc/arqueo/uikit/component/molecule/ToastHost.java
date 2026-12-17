package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.motion.Motion;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ToastHostConstants.DISMISSING_KEY;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ToastHostConstants.ERROR_LIFETIME;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ToastHostConstants.FADE;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ToastHostConstants.LIFETIME;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ToastHostConstants.MARGIN;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ToastHostConstants.MAX_VISIBLE;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ToastHostConstants.MAX_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ToastHostConstants.STYLE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ToastHostConstants.WARNING_LIFETIME;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * A stack of short messages at the bottom right of the window. Place it as a child of the root stack pane of the
 * window: only the toasts themselves take the mouse (empty areas let it through).
 *
 * <p>A toast fades in and out (unless motion is reduced) and goes away by itself: after a few seconds for a plain
 * message, longer for a warning and longer still for an error. Pointing at it, or moving the keyboard focus into it,
 * holds it on screen; its close button is reachable with Tab and Escape closes it. When more toasts arrive than
 * fit, the oldest one that is not an error goes first, so errors are not lost to a burst of confirmations.
 */
public final class ToastHost extends VBox {

    public ToastHost() {
        super(S);
        setAlignment(Pos.BOTTOM_RIGHT);
        setPickOnBounds(false);
        setPadding(new Insets(MARGIN));
        setMaxWidth(MAX_WIDTH + 2 * MARGIN);
        setMaxHeight(USE_PREF_SIZE);
        getStyleClass().add(STYLE_CLASS);
    }

    /** Shows a message with the colour of the tone. */
    public void show(String text, Tone tone) {
        Banner toast = new Banner(tone, text);
        toast.setMaxWidth(MAX_WIDTH);
        PauseTransition life = new PauseTransition(lifetime(tone));
        Runnable dismiss = () -> remove(toast, life);
        toast.dismissible(dismiss);
        toast.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                dismiss.run();
                event.consume();
            }
        });
        getChildren().add(toast);
        evictOldest();
        life.setOnFinished(event -> dismiss.run());
        Runnable hold = () -> {
            if (toast.isHover() || toast.isFocusWithin()) {
                life.pause();
            } else {
                life.playFromStart();
            }
        };
        toast.hoverProperty().addListener(observable -> hold.run());
        toast.focusWithinProperty().addListener(observable -> hold.run());
        if (!Motion.isReduced()) {
            toast.setOpacity(0);
            fade(toast, 1, null);
        }
        life.play();
    }

    private static Duration lifetime(Tone tone) {
        return switch (tone == null ? Tone.INFO : tone) {
            case DANGER -> ERROR_LIFETIME;
            case WARNING -> WARNING_LIFETIME;
            case SUCCESS, INFO, NEUTRAL -> LIFETIME;
        };
    }

    private void evictOldest() {
        while (getChildren().size() > MAX_VISIBLE) {
            Node oldest = getChildren().stream()
                    .filter(node -> !node.getStyleClass().contains(Tone.DANGER.styleClass()))
                    .findFirst()
                    .orElse(getChildren().getFirst());
            getChildren().remove(oldest);
        }
    }

    private void remove(Banner toast, PauseTransition life) {
        life.stop();
        if (toast.getProperties().put(DISMISSING_KEY, Boolean.TRUE) != null) {
            return;
        }
        if (Motion.isReduced()) {
            getChildren().remove(toast);
        } else {
            fade(toast, 0, () -> getChildren().remove(toast));
        }
    }

    private static void fade(Node node, double to, Runnable then) {
        FadeTransition fade = new FadeTransition(FADE, node);
        fade.setToValue(to);
        if (then != null) {
            fade.setOnFinished(event -> then.run());
        }
        fade.play();
    }
}
