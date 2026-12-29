package io.github.gerarc.arqueo.uikit.util.icon;

import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/**
 * The small line icons of the kit, drawn as SVG paths on a 24 x 24 grid (hand drawn for this project, nothing
 * imported). They are outlines: the colour comes from the {@code uk-icon-shape} style class.
 */
public enum Icon {
    /** A bank: columns under a roof. */
    ACCOUNTS("M3 10 L12 4 L21 10 Z M5 12 V18 M10 12 V18 M14 12 V18 M19 12 V18 M3 20 H21"),
    /** Three bars over a base line. */
    SUMMARY("M5 20 V11 M12 20 V4 M19 20 V14 M2 21 H22"),
    /** A calendar. */
    BEHAVIOUR("M4 6 H20 V20 H4 Z M4 10 H20 M8 3 V7 M16 3 V7"),
    /** Two arrows that chase each other. */
    RECURRING("M4 12 A8 8 0 0 1 18 6 M18 6 V2 M18 6 H14 M20 12 A8 8 0 0 1 6 18 M6 18 V22 M6 18 H10"),
    /** A card with its stripe. */
    CARDS("M3 6 H21 V18 H3 Z M3 10 H21 M6 15 H10"),
    /** A rising line over a base line (net worth). */
    PROFILE("M3 20 H21 M4 16 L9 11 L13 14 L20 5 M15 5 H20 V10"),
    /** A pie with one slice pulled out (what is held). */
    PORTFOLIO("M12 3 A9 9 0 1 0 21 12 H12 Z M15 3 A9 9 0 0 1 21 9 H15 Z"),
    /** A calendar page with a tick (budgets and plans). */
    PLANNING("M4 6 H20 V20 H4 Z M4 10 H20 M8 3 V7 M16 3 V7 M8 15 L11 18 L16 13"),
    /** A sheet of paper with lines. */
    DOCUMENTS("M6 3 H14 L19 8 V21 H6 Z M14 3 V8 H19 M9 13 H16 M9 17 H16"),
    /** A check mark in a circle. */
    RECONCILIATION("M12 3 A9 9 0 1 0 12 21 A9 9 0 1 0 12 3 M8 12 L11 15 L16 9"),
    /** A shield. */
    AUDIT("M12 3 L20 6 V12 C20 17 16 20 12 21 C8 20 4 17 4 12 V6 Z"),
    /** Three sliders. */
    SETTINGS("M4 7 H20 M4 12 H20 M4 17 H20 M9 4 V10 M15 9 V15 M7 14 V20"),
    /** A magnifying glass. */
    SEARCH("M11 4 A7 7 0 1 0 11 18 A7 7 0 1 0 11 4 M16 16 L21 21"),
    /** A funnel. */
    FILTERS("M3 4 H21 L14 12 V20 L10 18 V12 Z"),
    /** A window with its left panel marked. */
    PANEL_LEFT("M4 5 H20 V19 H4 Z M9 5 V19"),
    /** A window with its right panel marked. */
    PANEL_RIGHT("M4 5 H20 V19 H4 Z M15 5 V19"),
    /** Two overlapping sheets (copy). */
    COPY("M9 9 H20 V20 H9 Z M5 15 V4 H16"),
    /** A tick (done). */
    CHECK("M5 12 L10 17 L19 7"),
    /** A cross (close, remove). */
    CLOSE("M6 6 L18 18 M18 6 L6 18"),
    MORE("M12 5 V7 M12 11 V13 M12 17 V19"),
    /** A circle with an "i". */
    INFO("M12 3 A9 9 0 1 0 12 21 A9 9 0 1 0 12 3 M12 11 V16 M12 7.5 V8"),
    /** A triangle with an exclamation mark. */
    WARNING("M12 4 L21 20 H3 Z M12 10 V14 M12 17 V17.5"),
    /** A circle with a cross (an error). */
    ERROR("M12 3 A9 9 0 1 0 12 21 A9 9 0 1 0 12 3 M9 9 L15 15 M15 9 L9 15"),
    /** An arrow into a tray (drop files here). */
    DOWNLOAD("M12 4 V15 M7 10 L12 15 L17 10 M5 20 H19");

    private static final double SIZE = 24;
    private static final double STROKE_WIDTH = 1.8;

    private final String path;

    Icon(String path) {
        this.path = path;
    }

    /** A new node that draws the icon at the given size (in pixels). */
    public Node node(double pixels) {
        SVGPath shape = new SVGPath();
        shape.setContent(path);
        shape.setFill(null);
        shape.setStrokeWidth(STROKE_WIDTH);
        shape.setStrokeLineCap(StrokeLineCap.ROUND);
        shape.setStrokeLineJoin(StrokeLineJoin.ROUND);
        shape.getStyleClass().add("uk-icon-shape");
        double scale = pixels / SIZE;
        shape.setScaleX(scale);
        shape.setScaleY(scale);
        // A scaled node keeps its unscaled layout size, so the shape sits in a box of the final size that centres it
        // (the scale is applied around the centre of the shape).
        StackPane holder = new StackPane(shape);
        holder.setMinSize(pixels, pixels);
        holder.setPrefSize(pixels, pixels);
        holder.setMaxSize(pixels, pixels);
        return holder;
    }
}
