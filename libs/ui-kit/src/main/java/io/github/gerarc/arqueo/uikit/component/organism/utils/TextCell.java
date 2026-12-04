package io.github.gerarc.arqueo.uikit.component.organism.utils;

import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import javafx.scene.control.TableCell;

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
        if (options.contains(ColumnOption.WRAP)) {
            setWrapText(true);
        }
    }

    @Override
    protected void updateItem(V item, boolean empty) {
        super.updateItem(item, empty);
        setText(empty || item == null ? null : format.apply(item));
    }
}
