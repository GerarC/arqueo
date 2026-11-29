package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.component.atom.AmountLabel;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.StackPane;

/**
 * A table with declaratively built columns: each column is a title plus a function from the row to its value.
 * Texts (titles, empty message) come already translated from the caller.
 */
public final class DataTable<T> extends StackPane {

    private final TableView<T> table = new TableView<>();
    private final ObjectProperty<ObservableList<T>> items =
            new SimpleObjectProperty<>(this, "items", FXCollections.observableArrayList());

    public DataTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.itemsProperty().bind(items);
        getChildren().add(table);
    }

    /** Adds a text column. */
    public DataTable<T> column(String title, Function<T, String> text, ColumnOption... options) {
        return formattedColumn(title, text, Function.identity(), options);
    }

    /** Adds a column whose cell shows the formatted value; sorting uses the value itself when it is comparable. */
    public <V> DataTable<T> formattedColumn(String title, Function<T, V> value, Function<? super V, String> format,
            ColumnOption... options) {
        Set<ColumnOption> chosen = optionSet(options);
        TableColumn<T, V> column = newColumn(title, chosen);
        column.setCellValueFactory(cell -> valueOf(value.apply(cell.getValue())));
        column.setCellFactory(ignored -> new TextCell<>(format, chosen));
        table.getColumns().add(column);
        return this;
    }

    /** Adds a right-aligned amount column whose cells are {@link AmountLabel}s (positive, negative, zero). */
    public DataTable<T> amountColumn(String title, Function<T, BigDecimal> value,
            Function<BigDecimal, String> format) {
        TableColumn<T, BigDecimal> column = newColumn(title, EnumSet.of(ColumnOption.RIGHT));
        column.setCellValueFactory(cell -> valueOf(value.apply(cell.getValue())));
        column.setCellFactory(ignored -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || item == null ? null : new AmountLabel(item, format));
            }
        });
        table.getColumns().add(column);
        return this;
    }

    /**
     * Adds a column whose cell shows a node built from the row (a badge, a copyable text...). The comparator, when
     * given, sorts by the rows themselves; without it the column cannot be sorted.
     */
    public DataTable<T> nodeColumn(String title, Function<T, Node> node, Comparator<T> sort,
            ColumnOption... options) {
        Set<ColumnOption> chosen = optionSet(options);
        TableColumn<T, T> column = newColumn(title, chosen);
        column.setSortable(sort != null && !chosen.contains(ColumnOption.UNSORTABLE));
        if (sort != null) {
            column.setComparator(sort);
        }
        column.setCellValueFactory(cell -> valueOf(cell.getValue()));
        column.setCellFactory(ignored -> new TableCell<>() {
            {
                if (chosen.contains(ColumnOption.RIGHT)) {
                    setAlignment(Pos.CENTER_RIGHT);
                } else if (chosen.contains(ColumnOption.CENTER)) {
                    setAlignment(Pos.CENTER);
                }
            }

            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || item == null ? null : node.apply(item));
            }
        });
        table.getColumns().add(column);
        return this;
    }

    /** Message (and optional hint) shown when there are no rows. */
    public DataTable<T> placeholder(String message, String hint) {
        table.setPlaceholder(new EmptyState(message, hint));
        return this;
    }

    public ObjectProperty<ObservableList<T>> itemsProperty() {
        return items;
    }

    public void setItems(List<T> rows) {
        items.set(FXCollections.observableArrayList(rows));
    }

    public ReadOnlyObjectProperty<T> selectedProperty() {
        return table.getSelectionModel().selectedItemProperty();
    }

    /** The wrapped table, for settings the wrapper does not cover. */
    public TableView<T> tableView() {
        return table;
    }

    private static <T, V> TableColumn<T, V> newColumn(String title, Set<ColumnOption> options) {
        TableColumn<T, V> column = new TableColumn<>(title);
        column.setSortable(!options.contains(ColumnOption.UNSORTABLE));
        return column;
    }

    private static Set<ColumnOption> optionSet(ColumnOption... options) {
        Set<ColumnOption> set = EnumSet.noneOf(ColumnOption.class);
        set.addAll(Arrays.asList(options));
        return set;
    }

    private static <V> ObservableValue<V> valueOf(V value) {
        return Bindings.createObjectBinding(() -> value);
    }

    /** A cell that shows a formatted text with the alignment and wrapping chosen for its column. */
    private static final class TextCell<T, V> extends TableCell<T, V> {

        private final Function<? super V, String> format;

        TextCell(Function<? super V, String> format, Set<ColumnOption> options) {
            this.format = format;
            if (options.contains(ColumnOption.RIGHT)) {
                getStyleClass().add("uk-table-right");
            } else if (options.contains(ColumnOption.CENTER)) {
                getStyleClass().add("uk-table-center");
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
}
