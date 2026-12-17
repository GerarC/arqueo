package io.github.gerarc.arqueo.uikit.component.organism.utils;

import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DialogFrameConstants.ICON_SIZE;

/** The small icon that tells the kind of a dialog (information, warning, error) in its title bar. */
public final class DialogIcons {

    private DialogIcons() {
    }

    /** An icon coloured by the tone; the meaning does not rest on colour alone, the shape tells it too. */
    public static Node of(Tone tone) {
        Icon icon = switch (tone) {
            case SUCCESS -> Icon.CHECK;
            case WARNING -> Icon.WARNING;
            case DANGER -> Icon.ERROR;
            case INFO, NEUTRAL -> Icon.INFO;
        };
        StackPane holder = new StackPane(icon.node(ICON_SIZE));
        holder.getStyleClass().add("uk-dialog-icon");
        Tone.applyTo(holder, tone);
        holder.setFocusTraversable(false);
        return holder;
    }
}
