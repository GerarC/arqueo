package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.component.atom.IconButton;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.BannerConstants.ACTION_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.BannerConstants.CLOSE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.BannerConstants.CLOSE_ICON_SIZE;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.BannerConstants.ICON_SIZE;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.BannerConstants.MESSAGE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.BannerConstants.STYLE_CLASS;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;

/**
 * A full-width message strip coloured by its {@link Tone} and marked with an icon of that tone (so the meaning does
 * not rest on colour alone), with an optional action button and an optional close button. The tone can change later.
 */
public final class Banner extends HBox {

    private final Label message = new Label();
    private final StackPane iconSlot = new StackPane();
    private final ObjectProperty<Tone> tone = new SimpleObjectProperty<>(this, "tone");

    /** Creates a banner; the action button appears only when both the action text and the handler are given. */
    public Banner(Tone initialTone, String text, String actionText, Runnable action) {
        super(M);
        getStyleClass().add(STYLE_CLASS);
        message.setText(text);
        message.setWrapText(true);
        message.getStyleClass().add(MESSAGE_CLASS);
        message.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(message, Priority.ALWAYS);
        iconSlot.setMinWidth(Region.USE_PREF_SIZE);
        getChildren().addAll(iconSlot, message);
        tone.addListener((observable, previous, current) -> {
            Tone.applyTo(this, current);
            iconSlot.getChildren().setAll(iconFor(current).node(ICON_SIZE));
        });
        tone.set(initialTone == null ? Tone.INFO : initialTone);
        setAccessibleText(text);
        message.textProperty().addListener((observable, previous, current) -> setAccessibleText(current));
        if (actionText != null && action != null) {
            Button button = new Button(actionText);
            button.getStyleClass().add(ACTION_CLASS);
            // The action keeps its full text: it is the first thing to shrink in a narrow strip otherwise.
            button.setMinWidth(Region.USE_PREF_SIZE);
            button.setOnAction(event -> action.run());
            getChildren().add(button);
        }
    }

    public Banner(Tone tone, String text) {
        this(tone, text, null, null);
    }

    /** Adds a close button (keyboard reachable) at the end of the strip; the handler runs when the user presses it. */
    public Banner dismissible(Runnable onClose) {
        IconButton close = new IconButton(Icon.CLOSE, KitTexts.get(KitText.CLOSE), CLOSE_ICON_SIZE);
        close.getStyleClass().add(CLOSE_CLASS);
        close.setOnAction(event -> onClose.run());
        getChildren().add(close);
        return this;
    }

    public StringProperty messageProperty() {
        return message.textProperty();
    }

    /** The colour and icon of the banner; changing it re-uses the same banner for a new state. */
    public ObjectProperty<Tone> toneProperty() {
        return tone;
    }

    private static Icon iconFor(Tone tone) {
        return switch (tone) {
            case SUCCESS -> Icon.CHECK;
            case WARNING -> Icon.WARNING;
            case DANGER -> Icon.ERROR;
            case INFO, NEUTRAL -> Icon.INFO;
        };
    }
}
