package io.github.gerarc.arqueo.uikit.util.node;

import javafx.scene.Node;

/** Small helpers for nodes. */
public final class Nodes {

    private Nodes() {
    }

    /** Shows or hides a node and, when hidden, takes it out of the layout so it leaves no gap. */
    public static void show(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }
}
