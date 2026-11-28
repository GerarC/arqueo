package io.github.gerarc.arqueo.uikit.util.clipboard;

import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

/** Access to the system clipboard. */
public final class Clipboards {

    private Clipboards() {
    }

    /** Puts the text on the system clipboard; must be called on the FX thread. */
    public static void copy(String text) {
        ClipboardContent content = new ClipboardContent();
        content.putString(text == null ? "" : text);
        Clipboard.getSystemClipboard().setContent(content);
    }
}
