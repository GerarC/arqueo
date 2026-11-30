package io.github.gerarc.arqueo.uikit.util.window.model;

import javafx.scene.Cursor;

public record ResizeEdges(boolean north, boolean south, boolean west, boolean east) {

    public static final ResizeEdges RESIZE_EDGES = new ResizeEdges(false, false, false, false);

    /** True when no edge is hit. Compared by content: edgesAt() builds a new record on every event. */
    public boolean none() {
        return !(north || south || west || east);
    }

    public Cursor cursor() {
        if (north && west) {
            return Cursor.NW_RESIZE;
        }
        if (north && east) {
            return Cursor.NE_RESIZE;
        }
        if (south && west) {
            return Cursor.SW_RESIZE;
        }
        if (south && east) {
            return Cursor.SE_RESIZE;
        }
        if (north) {
            return Cursor.N_RESIZE;
        }
        if (south) {
            return Cursor.S_RESIZE;
        }
        if (west) {
            return Cursor.W_RESIZE;
        }
        return east ? Cursor.E_RESIZE : null;
    }
}
