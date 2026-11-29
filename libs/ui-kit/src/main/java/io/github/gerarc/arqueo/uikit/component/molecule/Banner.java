package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.beans.property.StringProperty;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/** A full-width message strip coloured by its {@link Tone}, with an optional action button. */
public final class Banner extends HBox {

    private final Label message = new Label();

    /** Creates a banner; the action button appears only when both the action text and the handler are given. */
    public Banner(Tone tone, String text, String actionText, Runnable action) {
        getStyleClass().add("uk-banner");
        Tone.applyTo(this, tone == null ? Tone.INFO : tone);
        message.setText(text);
        message.setWrapText(true);
        message.getStyleClass().add("uk-banner-message");
        message.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(message, Priority.ALWAYS);
        getChildren().add(message);
        if (actionText != null && action != null) {
            Button button = new Button(actionText);
            button.setOnAction(event -> action.run());
            getChildren().add(button);
        }
    }

    public Banner(Tone tone, String text) {
        this(tone, text, null, null);
    }

    public StringProperty messageProperty() {
        return message.textProperty();
    }
}
