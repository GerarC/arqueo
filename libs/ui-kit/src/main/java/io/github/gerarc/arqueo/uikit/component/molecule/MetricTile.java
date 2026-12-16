package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.component.atom.Figure;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.scene.Node;

/** Builds the tiles of a row of key figures: a card with one figure, an optional marker beside it and a tooltip. */
public final class MetricTile {

    private MetricTile() {
    }

    /**
     * A tile with an amount whose fraction is shown smaller.
     *
     * @param trailing a node shown beside the figure (a delta chip), or null
     * @param tooltip  explains the tile, or null
     */
    public static Card amount(String label, String whole, String fraction, Node trailing, String tooltip) {
        Figure figure = new Figure(label, whole, fraction).compact();
        if (trailing != null) {
            figure.setTrailing(trailing);
        }
        return tile(figure, tooltip);
    }

    /** A tile with a plain value (a count, a percentage or a short text). */
    public static Card text(String label, String value, String tooltip) {
        return tile(new Figure(label, value).compact(), tooltip);
    }

    /** A tile with a plain value whose card carries an accent colour (green when all is well, red when not). */
    public static Card text(String label, String value, String tooltip, Tone accent) {
        return tile(new Figure(label, value).compact(), tooltip, accent);
    }

    /** Lays tiles out in a row that wraps: each column is at least {@code minWidth} wide. */
    public static ResponsiveGrid row(double minWidth, double gap, Node... tiles) {
        ResponsiveGrid grid = new ResponsiveGrid(minWidth, gap);
        grid.getChildren().addAll(tiles);
        return grid;
    }

    private static Card tile(Figure figure, String tooltip) {
        return tile(figure, tooltip, null);
    }

    private static Card tile(Figure figure, String tooltip, Tone accent) {
        Card card = accent == null ? new Card(null, figure) : new Card(null, figure, accent);
        if (tooltip != null) {
            QuickTooltip.install(card, tooltip);
        }
        return card;
    }
}
