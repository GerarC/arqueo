package io.github.gerarc.arqueo.uikit.component.organism.utils;

import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnSample;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.Labeled;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.Map;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.ColumnSizerConstants.*;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.FontsConstants.MONOSPACE_FAMILY;

/**
 * Gives table columns a width that fits what they show. The widest of the header and of the first few rows decides
 * it; figure columns never shrink below that, text columns may (down to a cap, so long descriptions still yield) and the table's resize
 * policy lets the last column take the leftover space. Only a bounded number of rows is measured, so a big table
 * costs no more than a small one.
 */
public final class ColumnSizer {

    private ColumnSizer() {
    }

    /**
     * Sizes the columns and tells whether the table was already styled (its real fonts were used). When it was
     * not, the caller should try again later: the widths of this attempt come from the default font.
     */
    public static <T> boolean fit(TableView<T> table, Map<TableColumn<T, ?>, ColumnSample<T>> samples) {
        Node bodyCell = table.lookup(".table-cell");
        Node headerLabel = table.lookup(".column-header .label");
        Font bodyFont = fontOf(bodyCell);
        Font headerFont = fontOf(headerLabel);
        Font monospaced = Font.font(MONOSPACE_FAMILY, bodyFont.getSize());
        ObservableList<T> rows = table.getItems();
        int measured = Math.min(rows.size(), SAMPLE_ROWS);
        for (TableColumn<T, ?> column : table.getColumns()) {
            double width = textWidth(column.getText(), headerFont) + HEADER_EXTRA;
            ColumnSample<T> sample = samples.get(column);
            boolean figures = sample != null && sample.monospaced();
            if (sample != null) {
                Font font = sample.monospaced() ? monospaced : bodyFont;
                for (int i = 0; i < measured; i++) {
                    width = Math.max(width, textWidth(sample.text().apply(rows.get(i)), font) + CELL_PADDING);
                }
            }
            // Figures (amounts, codes) never shrink: a cut number is a wrong number. Text yields when space is short.
            column.setMinWidth(Math.min(width, figures ? MAX_PREF_WIDTH : MAX_MIN_WIDTH));
            column.setPrefWidth(Math.min(width, MAX_PREF_WIDTH));
        }
        shrinkToFit(table, samples);
        return bodyCell != null && headerLabel != null || table.getItems().isEmpty() && headerLabel != null;
    }

    /**
     * When the columns together are wider than the table, the text columns give up the excess (never below their
     * minimum) so that the figure columns on the right stay visible without scrolling sideways.
     */
    private static <T> void shrinkToFit(TableView<T> table, Map<TableColumn<T, ?>, ColumnSample<T>> samples) {
        double available = table.getWidth() - SCROLLBAR_ROOM;
        double total = table.getColumns().stream().mapToDouble(TableColumn::getPrefWidth).sum();
        double elastic = table.getColumns().stream().mapToDouble(c -> c.getPrefWidth() - c.getMinWidth()).sum();
        if (available <= 0) {
            return;
        }
        if (total < available) {
            growFirstText(table, samples, available - total);
            return;
        }
        if (elastic <= 0) {
            return;
        }
        // The widest columns give up width first: all of them are cut down to one common level, never below their
        // minimum, so a short column keeps its natural width while a long text column yields.
        double low = 0;
        double high = table.getColumns().stream().mapToDouble(TableColumn::getPrefWidth).max().orElse(0);
        for (int step = 0; step < LEVEL_SEARCH_STEPS; step++) {
            double level = (low + high) / 2;
            double sum = table.getColumns().stream()
                    .mapToDouble(c -> Math.max(c.getMinWidth(), Math.min(c.getPrefWidth(), level))).sum();
            if (sum > available) {
                high = level;
            } else {
                low = level;
            }
        }
        double level = low;
        for (TableColumn<T, ?> column : table.getColumns()) {
            column.setPrefWidth(Math.max(column.getMinWidth(), Math.min(column.getPrefWidth(), level)));
        }
    }

    /** The leftover width goes to the first text column, so the figure columns sit against the right edge. */
    private static <T> void growFirstText(TableView<T> table, Map<TableColumn<T, ?>, ColumnSample<T>> samples,
            double surplus) {
        for (TableColumn<T, ?> column : table.getColumns()) {
            ColumnSample<T> sample = samples.get(column);
            if (sample == null || !sample.monospaced()) {
                column.setPrefWidth(column.getPrefWidth() + surplus);
                return;
            }
        }
    }

    private static double textWidth(String text, Font font) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        Text measure = new Text(text);
        measure.setFont(font);
        return measure.getLayoutBounds().getWidth();
    }

    /** The font a node of the table really uses once styled; before the table is shown, the default font. */
    private static Font fontOf(Node node) {
        return node instanceof Labeled labeled ? labeled.getFont() : Font.getDefault();
    }
}
