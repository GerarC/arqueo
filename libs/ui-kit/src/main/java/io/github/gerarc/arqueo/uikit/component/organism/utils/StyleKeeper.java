package io.github.gerarc.arqueo.uikit.component.organism.utils;

import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.scene.Node;

import java.util.List;

/**
 * Keeps style classes on a chart node. JavaFX charts replace the whole list of style classes of the nodes they create
 * (bars, lines) when they lay them out, which would erase the classes that colour a series. The classes are put back
 * on the next pulse whenever they are found missing.
 */
public final class StyleKeeper {

    private StyleKeeper() {
    }

    public static void keep(Node node, String... classes) {
        List<String> wanted = List.of(classes);
        Runnable restore = () -> wanted.stream()
                .filter(name -> !node.getStyleClass().contains(name))
                .forEach(node.getStyleClass()::add);
        node.getStyleClass().addListener((ListChangeListener<String>) change -> {
            if (!node.getStyleClass().containsAll(wanted)) {
                Platform.runLater(restore);
            }
        });
        restore.run();
    }
}
