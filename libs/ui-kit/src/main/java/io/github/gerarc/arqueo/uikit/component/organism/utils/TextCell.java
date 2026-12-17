package io.github.gerarc.arqueo.uikit.component.organism.utils;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.ColumnSizerConstants.WRAP_KEY;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.scene.control.TableCell;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Text;

import java.util.Set;
import java.util.function.Function;

/** A cell that shows a formatted text with the alignment and wrapping chosen for its column. */
public final class TextCell<T, V> extends TableCell<T, V> {

    public final Function<? super V, String> format;

    public TextCell(Function<? super V, String> format, Set<ColumnOption> options) {
        this.format = format;
        if (options.contains(ColumnOption.RIGHT)) {
            getStyleClass().add("uk-table-right");
        } else if (options.contains(ColumnOption.CENTER)) {
            getStyleClass().add("uk-table-center");
        }
        if (options.contains(ColumnOption.MONO)) {
            getStyleClass().add("uk-table-mono");
        }
        // The tooltip goes with the pointer: leaving the cell, pressing it or scrolling new text under it hides it.
        addEventHandler(MouseEvent.MOUSE_EXITED, event -> cut.hide());
        addEventHandler(MouseEvent.MOUSE_PRESSED, event -> cut.hide());
        forcedWrap = options.contains(ColumnOption.WRAP);
        setWrapText(forcedWrap);
    }

    /**
     * The whole text in a tooltip, but the tooltip is only installed while the cell really cuts its text (and never
     * when privacy mode hides values). Hiding an unwanted tooltip from its own "showing" event leaves it stuck on
     * screen, so it is decided here, after every layout, and a cell that fits has no tooltip at all.
     */
    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        Tooltip wanted = isCut() && QuickTooltip.isEnabled() ? cut : null;
        if (getTooltip() != wanted) {
            setTooltip(wanted);
        }
    }

    private final Tooltip cut = QuickTooltip.create("");
    private final boolean forcedWrap;

    /** Whether the text wraps: the column asked for it or the sizer found rows longer than the column. */
    private boolean wraps() {
        return forcedWrap || getTableColumn() != null
                && Boolean.TRUE.equals(getTableColumn().getProperties().get(WRAP_KEY));
    }

    private boolean isCut() {
        String text = getText();
        if (wraps() || text == null || text.isEmpty()) {
            return false;
        }
        Text measure = new Text(text);
        measure.setFont(getFont());
        double room = getWidth() - snappedLeftInset() - snappedRightInset();
        return measure.getLayoutBounds().getWidth() > room;
    }

    @Override
    protected void updateItem(V item, boolean empty) {
        super.updateItem(item, empty);
        setWrapText(wraps());
        String text = empty || item == null ? null : format.apply(item);
        setText(text);
        cut.hide();
        cut.setText(text == null ? "" : text);
        if (text == null) {
            setTooltip(null);
        }
    }
}
