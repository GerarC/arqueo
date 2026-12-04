package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.VBox;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ToastHostConstants.*;

/**
 * A stack of short messages that appear at the bottom right of the window and go away by themselves. Place it as a
 * child of the root stack pane of the window: only the toasts themselves take the mouse (empty areas let it through).
 * A toast goes away after a few seconds, or at once with its close button; pointing at it holds it on screen.
 */
public final class ToastHost extends VBox {

    public ToastHost() {
        super(8);
        setAlignment(Pos.BOTTOM_RIGHT);
        setPickOnBounds(false);
        setPadding(new Insets(MARGIN));
        setMaxWidth(MAX_WIDTH + 2 * MARGIN);
        setMaxHeight(USE_PREF_SIZE);
        getStyleClass().add("uk-toast-host");
    }

    /** Shows a message with the colour of the tone for a few seconds. */
    public void show(String text, Tone tone) {
        Banner toast = new Banner(tone, text);
        toast.setMaxWidth(MAX_WIDTH);
        PauseTransition life = new PauseTransition(LIFETIME);
        Runnable dismiss = () -> {
            life.stop();
            getChildren().remove(toast);
        };
        toast.dismissible(dismiss);
        getChildren().add(toast);
        while (getChildren().size() > MAX_VISIBLE) {
            getChildren().remove(0);
        }
        life.setOnFinished(event -> dismiss.run());
        toast.setOnMouseEntered(event -> life.pause());
        toast.setOnMouseExited(event -> life.playFromStart());
        life.play();
    }
}
