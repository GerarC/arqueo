package io.github.gerarc.arqueo.example.action;

import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;
import io.github.gerarc.arqueo.pluginapi.contribution.ActionContribution;
import javafx.scene.control.Alert;

import java.util.Optional;

import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.ACTION_ID;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.ACTION_SHORTCUT;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.ACTION_TITLE;

/** An action with a default shortcut. The handler runs on the JavaFX thread, so it can show a dialog directly. */
public final class ExampleActions {

    private ExampleActions() {
    }

    public static ActionContribution about() {
        return new ActionContribution(ACTION_ID, ACTION_TITLE, Optional.of(Shortcut.parse(ACTION_SHORTCUT)), () -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Hello from the Arqueo example plugin.");
            alert.setHeaderText(null);
            alert.show();
        });
    }
}
