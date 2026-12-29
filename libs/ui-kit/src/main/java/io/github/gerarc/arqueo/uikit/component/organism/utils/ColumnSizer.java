package io.github.gerarc.arqueo.uikit.component.organism.utils;

import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnFit;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnSample;
import javafx.scene.Node;
import javafx.scene.control.Labeled;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.ColumnSizerConstants.PRIMARY_MIN_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DataTableConstants.PHONE_HIDDEN_MIN_TABLE_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.ColumnSizerConstants.*;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.FontsConstants.MONOSPACE_FAMILY;

/**
 * Gives table columns a width that fits what they show, the way CSS auto table layout does. Each column has a narrowest
 * width (its longest word), a target (the width that fits most of its rows: a high percentile, so a few very long rows
 * do not inflate it, and the longer ones wrap) and a widest (its longest row). Figure columns are never cut: their
 * target is their widest row. When the targets fit the table the room left goes to the text columns in proportion to
 * how much more they could use; when they do not fit, the columns shrink towards their narrowest in proportion to how
 * much they can give. The rows measured are spread over the whole list. A column the user resized by hand is left alone
 * until {@link #reset(TableView)}. Only a bounded number of rows is measured, so a big table costs no more than a small one.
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
        List<TableColumn<T, ?>> auto = new ArrayList<>();
        List<ColumnFit> fits = new ArrayList<>();
        double fixed = 0;
        boolean wrapChanged = false;
        for (TableColumn<T, ?> column : table.getColumns()) {
            watch(column);
            if (!column.isVisible()) {
                continue;
            }
            if (Boolean.TRUE.equals(column.getProperties().get(MANUAL_KEY))) {
                fixed += column.getPrefWidth();
                continue;
            }
            ColumnFit fit = measure(table, column, samples.get(column), headerFont, bodyFont, monospaced);
            wrapChanged |= fit.wraps() != Boolean.TRUE.equals(column.getProperties().get(WRAP_KEY));
            column.getProperties().put(WRAP_KEY, fit.wraps());
            auto.add(column);
            fits.add(fit);
        }
        double[] widths = distribute(fits, table.getWidth() - SCROLLBAR_ROOM - fixed, widestText(auto, fits));
        for (int i = 0; i < auto.size(); i++) {
            TableColumn<T, ?> column = auto.get(i);
            column.getProperties().put(SIZING_KEY, Boolean.TRUE);
            try {
                column.setMinWidth(Math.min(fits.get(i).min(), widths[i]));
                column.setPrefWidth(widths[i]);
            } finally {
                column.getProperties().remove(SIZING_KEY);
            }
        }
        if (wrapChanged) {
            table.refresh();
        }
        return bodyCell != null && headerLabel != null || table.getItems().isEmpty() && headerLabel != null;
    }

    /** Forgets the columns the user resized, so the next fit sizes them again. */
    public static <T> void reset(TableView<T> table) {
        table.getColumns().forEach(column -> column.getProperties().remove(MANUAL_KEY));
    }

    private static <T> ColumnFit measure(TableView<T> table, TableColumn<T, ?> column, ColumnSample<T> sample,
            Font headerFont, Font bodyFont, Font monospaced) {
        double header = textWidth(column.getText(), headerFont) + HEADER_EXTRA;
        boolean figures = sample != null && sample.monospaced();
        int rows = table.getItems().size();
        int measured = Math.min(rows, SAMPLE_ROWS);
        if (sample == null || measured == 0) {
            double width = Math.min(header, MAX_PREF_WIDTH);
            return new ColumnFit(Math.min(header, MAX_MIN_WIDTH), width, width, figures, false);
        }
        Font font = figures ? monospaced : bodyFont;
        double[] widths = new double[measured];
        double longestWord = 0;
        for (int i = 0; i < measured; i++) {
            // Spread over the whole list, first and last rows included.
            int index = measured == 1 ? 0 : (int) ((long) i * (rows - 1) / (measured - 1));
            String text = sample.text().apply(table.getItems().get(index));
            widths[i] = textWidth(text, font) + CELL_PADDING;
            if (!figures && text != null) {
                for (String word : text.split("\\s+")) {
                    longestWord = Math.max(longestWord, textWidth(word, font) + CELL_PADDING);
                }
            }
        }
        Arrays.sort(widths);
        double widest = Math.max(header, widths[measured - 1]);
        if (figures) {
            double width = Math.min(widest, MAX_PREF_WIDTH);
            return new ColumnFit(width, width, width, true, false);
        }
        if (widest <= SHORT_TEXT_WIDTH) {
            // Short text (a date, a type, a name) is never cut: it is as unforgiving as a figure.
            double width = Math.min(widest, MAX_PREF_WIDTH);
            return new ColumnFit(width, width, width, false, false);
        }
        double percentile = widths[Math.max(0, (int) Math.ceil(TARGET_PERCENTILE * measured) - 1)];
        double target = Math.min(Math.max(header, percentile), MAX_PREF_WIDTH);
        double max = Math.min(widest, MAX_PREF_WIDTH);
        double min = Math.min(Math.max(Math.min(header, MAX_MIN_WIDTH), Math.min(longestWord, MAX_WORD_WIDTH)), target);
        if (sample.primary()) {
            // On a narrow table the readable width cannot take so much that the figures leave the view.
            min = Math.max(min, Math.min(target, Math.min(PRIMARY_MIN_WIDTH, table.getWidth() * PRIMARY_MAX_SHARE)));
        }
        // At phone width there is no room to scroll comfortably: the text wraps between words instead.
        boolean whole = sample.singleLine() && table.getWidth() >= PHONE_HIDDEN_MIN_TABLE_WIDTH;
        if (whole) {
            // A date or an account number cut in half says nothing: the table scrolls sideways before it cuts one.
            min = target;
        }
        boolean wraps = !whole && widths[measured - 1] > (sample.singleLine() ? min : target) + 1;
        return new ColumnFit(min, target, Math.max(max, target), false, wraps);
    }

    /**
     * The width of each column for the room there is. Targets that fit grow towards the widest in proportion to what
     * each can still use, and what is left goes to the widest text column so the figures sit at the right edge;
     * targets that do not fit shrink towards the narrowest in proportion to what each can give.
     */
    private static double[] distribute(List<ColumnFit> fits, double available, int widestText) {
        double[] widths = fits.stream().mapToDouble(ColumnFit::target).toArray();
        if (available <= 0 || fits.isEmpty()) {
            return widths;
        }
        double total = Arrays.stream(widths).sum();
        if (total <= available) {
            double surplus = available - total;
            double room = countRoom(fits);
            double used = Math.min(surplus, room);
            for (int i = 0; i < widths.length && room > 0; i++) {
                ColumnFit fit = fits.get(i);
                widths[i] += fit.figures() ? 0 : used * (fit.max() - fit.target()) / room;
            }
            if (widestText >= 0) {
                widths[widestText] += surplus - used;
            }
            return widths;
        }
        double give = countGiveTarget(fits);
        double need = total - available;
        for (int i = 0; i < widths.length; i++) {
            ColumnFit fit = fits.get(i);
            widths[i] = give <= 0 ? fit.min()
                    : fit.target() - Math.min(need, give) * (fit.target() - fit.min()) / give;
        }
        return widths;
    }

    private static double countRoom(List<ColumnFit> fits) {
        double room = 0;
        for (ColumnFit fit : fits) {
            room += fit.figures() ? 0 : fit.max() - fit.target();
        }
        return room;
    }

    private static double countGiveTarget(List<ColumnFit> fits) {
        double give = 0;
        for (ColumnFit fit : fits) {
            give += fit.target() - fit.min();
        }
        return give;
    }

    /** The index of the text column with the widest target, or -1 when there is none. */
    private static <T> int widestText(List<TableColumn<T, ?>> columns, List<ColumnFit> fits) {
        int best = -1;
        for (int i = 0; i < columns.size(); i++) {
            if (!fits.get(i).figures() && (best < 0 || fits.get(i).target() > fits.get(best).target())) {
                best = i;
            }
        }
        return best;
    }

    /** Notes a width the user set by dragging the header: a change the sizer did not make itself. */
    private static void watch(TableColumn<?, ?> column) {
        if (column.getProperties().putIfAbsent(WATCHED_KEY, Boolean.TRUE) != null) {
            return;
        }
        column.prefWidthProperty().addListener((observable, previous, current) -> {
            if (!Boolean.TRUE.equals(column.getProperties().get(SIZING_KEY))) {
                column.getProperties().put(MANUAL_KEY, Boolean.TRUE);
            }
        });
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
