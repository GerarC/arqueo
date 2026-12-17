package io.github.gerarc.arqueo.uikit.component.molecule;

import atlantafx.base.controls.CustomTextField;
import io.github.gerarc.arqueo.uikit.component.atom.IconButton;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import javafx.animation.PauseTransition;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.input.KeyCode;
import javafx.util.Duration;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.SearchFieldConstants.CLEAR_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.SearchFieldConstants.CLEAR_ICON_SIZE;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.SearchFieldConstants.DEFAULT_DELAY;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.SearchFieldConstants.ICON_SIZE;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.SearchFieldConstants.MIN_COLUMNS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.SearchFieldConstants.PROMPT_PADDING;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.SearchFieldConstants.STYLE_CLASS;

/**
 * A search box: a magnifier at the start and, while there is text, a button that clears it. Escape clears it too,
 * and Enter searches at once. Its {@link #debouncedTextProperty()} changes only after the user stopped typing for the
 * given delay, so a listener can run a search without reacting to every key.
 */
public final class SearchField extends CustomTextField {

    private final ReadOnlyStringWrapper debouncedText = new ReadOnlyStringWrapper(this, "debouncedText", "");
    private final PauseTransition pause;

    public SearchField(String promptText, Duration delay) {
        getStyleClass().add(STYLE_CLASS);
        setPromptText(promptText);
        // Wide enough for the whole prompt next to the magnifier and the clear button.
        setPrefColumnCount(Math.max(MIN_COLUMNS, promptText == null ? 0 : promptText.length() + PROMPT_PADDING));
        pause = new PauseTransition(delay == null ? DEFAULT_DELAY : delay);
        pause.setOnFinished(event -> publish());
        textProperty().addListener((observable, previous, current) -> pause.playFromStart());
        setLeft(Icon.SEARCH.node(ICON_SIZE));
        IconButton clear = new IconButton(Icon.CLOSE, KitTexts.get(KitText.CLEAR_SEARCH), CLEAR_ICON_SIZE);
        clear.getStyleClass().add(CLEAR_CLASS);
        clear.setOnAction(event -> {
            clearNow();
            requestFocus();
        });
        clear.visibleProperty().bind(Bindings.isNotEmpty(textProperty()));
        clear.managedProperty().bind(clear.visibleProperty());
        setRight(clear);
        setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE && !getText().isEmpty()) {
                clearNow();
                event.consume();
            } else if (event.getCode() == KeyCode.ENTER) {
                pause.stop();
                publish();
            }
        });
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

    private void publish() {
        debouncedText.set(getText() == null ? "" : getText());
    }
}
