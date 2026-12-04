package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.animation.PauseTransition;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.TextField;
import javafx.util.Duration;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.SearchFieldConstants.DEFAULT_DELAY;

/**
 * A text field whose {@link #debouncedTextProperty()} changes only after the user stopped typing for the
 * given delay, so a listener can run a search without reacting to every key.
 */
public final class SearchField extends TextField {

    private final ReadOnlyStringWrapper debouncedText = new ReadOnlyStringWrapper(this, "debouncedText", "");
    private final PauseTransition pause;

    public SearchField(String promptText, Duration delay) {
        setPromptText(promptText);
        pause = new PauseTransition(delay == null ? DEFAULT_DELAY : delay);
        pause.setOnFinished(event -> debouncedText.set(getText() == null ? "" : getText()));
        textProperty().addListener((observable, previous, current) -> pause.playFromStart());
    }

    public SearchField(String promptText) {
        this(promptText, DEFAULT_DELAY);
    }

    public ReadOnlyStringProperty debouncedTextProperty() {
        return debouncedText.getReadOnlyProperty();
    }

    /** Clears the field and publishes the empty text at once. */
    public void clearNow() {
        pause.stop();
        setText("");
        debouncedText.set("");
    }
}
