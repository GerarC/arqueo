package io.github.gerarc.arqueo.uikit.component.molecule;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ToastHostConstants.LIFETIME;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ToastHostConstants.MARGIN;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ToastHostConstants.MAX_VISIBLE;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ToastHostConstants.MAX_WIDTH;

import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.VBox;

/**
 * A stack of short messages that appear at the bottom right of the window and go away by themselves. Place it as a
 * child of the root stack pane of the window: it lets the mouse through, so it never blocks what is behind it.
 */
public final class ToastHost extends VBox {

    public ToastHost() {
        super(8);
        setAlignment(Pos.BOTTOM_RIGHT);
        setPickOnBounds(false);
        setMouseTransparent(true);
        setPadding(new Insets(MARGIN));
        setMaxWidth(MAX_WIDTH + 2 * MARGIN);
        setMaxHeight(USE_PREF_SIZE);
        getStyleClass().add("uk-toast-host");
    }

    /** Shows a message with the colour of the tone for a few seconds. */
    public void show(String text, Tone tone) {
        Banner toast = new Banner(tone, text);
        toast.setMaxWidth(MAX_WIDTH);
        getChildren().add(toast);
        while (getChildren().size() > MAX_VISIBLE) {
            getChildren().remove(0);
        }
        PauseTransition life = new PauseTransition(LIFETIME);
        life.setOnFinished(event -> getChildren().remove(toast));
        life.play();
    }
}
