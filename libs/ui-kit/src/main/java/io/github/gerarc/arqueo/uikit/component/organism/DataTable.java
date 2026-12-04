package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.component.atom.AmountLabel;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnSample;
import io.github.gerarc.arqueo.uikit.component.organism.utils.ColumnSizer;
import io.github.gerarc.arqueo.uikit.component.organism.utils.TextCell;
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
import javafx.application.Platform;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.ColumnSizerConstants.MAX_FIT_ATTEMPTS;

/**
 * A table with declaratively built columns: each column is a title plus a function from the row to its value.
 * Texts (titles, empty message) come already translated from the caller.
 */
public final class DataTable<T> extends StackPane {

    private final TableView<T> table = new TableView<>();
    private final Map<TableColumn<T, ?>, ColumnSample<T>> samples = new HashMap<>();
    private boolean fitPending;
    private final ObjectProperty<ObservableList<T>> items =
            new SimpleObjectProperty<>(this, "items", FXCollections.observableArrayList());

    public DataTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.itemsProperty().bind(items);
        getChildren().add(table);
        items.addListener((observable, previous, current) -> scheduleFit());
        // The fonts are only known once the table is styled, so it is measured again when it first appears.
        table.skinProperty().addListener((observable, previous, current) -> scheduleFit());
        table.widthProperty().addListener((observable, previous, width) -> {
            if (previous.doubleValue() == 0 && width.doubleValue() > 0) {
                scheduleFit();
            }
        });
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
        samples.put(column, new ColumnSample<>(row -> format.apply(value.apply(row)), chosen.contains(ColumnOption.MONO)));
        table.getColumns().add(column);
        return this;
    }

    /** Adds a right-aligned amount column whose cells are {@link AmountLabel}s (positive, negative, zero). */
    public DataTable<T> amountColumn(String title, Function<T, BigDecimal> value,
            Function<BigDecimal, String> format) {
        TableColumn<T, BigDecimal> column = newColumn(title, EnumSet.of(ColumnOption.RIGHT));
        samples.put(column, new ColumnSample<>(row -> format.apply(value.apply(row)), true));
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
        return nodeColumn(title, node, sort, null, options);
    }

    /**
     * Like {@link #nodeColumn(String, Function, Comparator, ColumnOption...)} with the text the node shows, so the
     * column can be given a width that fits it (add {@link ColumnOption#MONO} when the node uses the amount font).
     */
    public DataTable<T> nodeColumn(String title, Function<T, Node> node, Comparator<T> sort,
            Function<T, String> sampleText, ColumnOption... options) {
        Set<ColumnOption> chosen = optionSet(options);
        TableColumn<T, T> column = newColumn(title, chosen);
        column.setSortable(sort != null && !chosen.contains(ColumnOption.UNSORTABLE));
        if (sort != null) {
            column.setComparator(sort);
        }
        column.setCellValueFactory(cell -> valueOf(cell.getValue()));
        if (sampleText != null) {
            samples.put(column, new ColumnSample<>(sampleText, chosen.contains(ColumnOption.MONO)));
        }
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

    /** Measures the columns once per pulse, however many times the rows changed in it. */
    private void scheduleFit() {
        scheduleFit(0);
    }

    /** Tries again (a few times) while the table is not styled yet, because only then are its fonts known. */
    private void scheduleFit(int attempt) {
        if (fitPending) {
            return;
        }
        fitPending = true;
        Platform.runLater(() -> {
            fitPending = false;
            boolean styled = ColumnSizer.fit(table, samples);
            if (!styled && attempt < MAX_FIT_ATTEMPTS) {
                scheduleFit(attempt + 1);
            }
        });
    }

    private static <T, V> TableColumn<T, V> newColumn(String title, Set<ColumnOption> options) {
        TableColumn<T, V> column = new TableColumn<>(title);
        column.setSortable(!options.contains(ColumnOption.UNSORTABLE));
        if (options.contains(ColumnOption.RIGHT)) {
            column.getStyleClass().add("uk-column-right");
        }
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
}
