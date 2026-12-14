package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model.ViewMode;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.Region;

import java.util.function.Consumer;

/** Ctrl+1 to Ctrl+9 and Ctrl+0 choose the views of the menu in the order the menu lists them. */
public final class ViewShortcuts {

    private ViewShortcuts() {
    }

    /** Registers the shortcuts on the scene of the node as soon as it has one. */
    public static void install(Region root, Consumer<ViewMode> select) {
        ViewMode[] views = ViewMode.values();
        root.sceneProperty().addListener((observable, previous, scene) -> {
            if (scene == null) {
                return;
            }
            for (int index = 0; index < views.length && index < 10; index++) {
                ViewMode view = views[index];
                KeyCode digit = KeyCode.valueOf("DIGIT" + (index + 1) % 10);
                scene.getAccelerators().put(new KeyCodeCombination(digit, KeyCombination.CONTROL_DOWN),
                        () -> select.accept(view));
            }
        });
    }
}
