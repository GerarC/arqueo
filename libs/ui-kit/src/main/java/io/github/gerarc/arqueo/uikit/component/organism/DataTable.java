package io.github.gerarc.arqueo.uikit.component.organism;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DataTableConstants.PHONE_HIDDEN_MIN_TABLE_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.DataTableConstants.SECONDARY_MIN_TABLE_WIDTH;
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
import javafx.scene.Node;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableRow;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import javafx.util.Duration;

import java.math.BigDecimal;
import javafx.collections.ListChangeListener;

import java.util.*;
import java.util.function.Function;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.ColumnSizerConstants.MAX_FIT_ATTEMPTS;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.ColumnSizerConstants.REFIT_DELAY_MS;

/**
 * A table with declaratively built columns: each column is a title plus a function from the row to its value.
 * Texts (titles, empty message) come already translated from the caller. The table can be given an accessible name
 * and a row count; Ctrl+C (or "Copy row" in the context menu) copies the selected rows as tab-separated text, and a
 * cell whose text is cut shows the whole text in a tooltip. The columns are measured again when the width changes.
 */
public final class DataTable<T> extends VBox {

    private final TableView<T> table = new TableView<>();
    private final Label rowCount = new Label();
    private final List<Function<T, String>> copiers = new ArrayList<>();
    private final PauseTransition refit = new PauseTransition(Duration.millis(REFIT_DELAY_MS));
    private final List<TableColumn<T, ?>> secondary = new ArrayList<>();
    private final List<TableColumn<T, ?>> phoneHidden = new ArrayList<>();
    private final Map<TableColumn<T, ?>, ColumnSample<T>> samples = new HashMap<>();
    private boolean fitPending;
    private final ObjectProperty<ObservableList<T>> items =
            new SimpleObjectProperty<>(this, "items", FXCollections.observableArrayList());

    public DataTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.itemsProperty().bind(items);
        VBox.setVgrow(table, Priority.ALWAYS);
        rowCount.getStyleClass().addAll("uk-muted", "uk-table-count");
        rowCount.setVisible(false);
        rowCount.setManaged(false);
        getChildren().addAll(table, rowCount);
        items.addListener((observable, previous, current) -> {
            scheduleFit();
            updateCount();
        });
        table.getItems().addListener((ListChangeListener<T>) change -> updateCount());
        items.addListener((observable, previous, current) -> current.addListener((ListChangeListener<T>) change -> updateCount()));
        table.setRowFactory(ignored -> copyableRow());
        table.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.C && event.isShortcutDown()) {
                copySelected();
                event.consume();
            }
        });
        refit.setOnFinished(event -> scheduleFit());
        // The fonts are only known once the table is styled, so it is measured again when it first appears.
        table.skinProperty().addListener((observable, previous, current) -> scheduleFit());
        table.widthProperty().addListener((observable, previous, width) -> {
            secondary.forEach(column -> column.setVisible(width.doubleValue() >= SECONDARY_MIN_TABLE_WIDTH));
            phoneHidden.forEach(column -> column.setVisible(width.doubleValue() >= PHONE_HIDDEN_MIN_TABLE_WIDTH));
            if (previous.doubleValue() == 0 && width.doubleValue() > 0) {
                scheduleFit();
            } else {
                // While the window is being dragged the width changes on every pulse: measure once it settles.
                refit.playFromStart();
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
        samples.put(column, new ColumnSample<>(row -> format.apply(value.apply(row)), chosen.contains(ColumnOption.MONO),
                chosen.contains(ColumnOption.SINGLE_LINE), chosen.contains(ColumnOption.PRIMARY)));
        copiers.add(row -> format.apply(value.apply(row)));
        table.getColumns().add(column);
        dropWhenNarrow(column, chosen);
        return this;
    }

    private void dropWhenNarrow(TableColumn<T, ?> column, Set<ColumnOption> chosen) {
        if (chosen.contains(ColumnOption.SECONDARY)) {
            secondary.add(column);
        }
        if (chosen.contains(ColumnOption.PHONE_HIDDEN)) {
            phoneHidden.add(column);
        }
    }

    /** Adds a right-aligned amount column whose cells are {@link AmountLabel}s (positive, negative, zero). */
    public DataTable<T> amountColumn(String title, Function<T, BigDecimal> value,
            Function<BigDecimal, String> format) {
        TableColumn<T, BigDecimal> column = newColumn(title, EnumSet.of(ColumnOption.RIGHT));
        samples.put(column, new ColumnSample<>(row -> format.apply(value.apply(row)), true, true, false));
        column.setCellValueFactory(cell -> valueOf(value.apply(cell.getValue())));
        column.setCellFactory(ignored -> new TableCell<>() {
            {
                getStyleClass().add("uk-table-right");
            }

            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || item == null ? null : new AmountLabel(item, format));
                setAccessibleText(empty || item == null ? null : format.apply(item));
            }
        });
        copiers.add(row -> format.apply(value.apply(row)));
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
            samples.put(column, new ColumnSample<>(sampleText, chosen.contains(ColumnOption.MONO),
                    chosen.contains(ColumnOption.SINGLE_LINE), chosen.contains(ColumnOption.PRIMARY)));
        }
        column.setCellFactory(ignored -> new TableCell<>() {
            {
                // The same style classes as the text cells, so one rule aligns every kind of cell.
                if (chosen.contains(ColumnOption.RIGHT)) {
                    getStyleClass().add("uk-table-right");
                } else if (chosen.contains(ColumnOption.CENTER)) {
                    getStyleClass().add("uk-table-center");
                }
            }

            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty || item == null ? null : node.apply(item));
                // A node says nothing to a screen reader: the sample text is what the cell reads out.
                setAccessibleText(empty || item == null || sampleText == null ? null : sampleText.apply(item));
            }
        });
        copiers.add(sampleText == null ? row -> "" : sampleText);
        table.getColumns().add(column);
        dropWhenNarrow(column, chosen);
        return this;
    }

    /** Message (and optional hint) shown when there are no rows. */
    public DataTable<T> placeholder(String message, String hint) {
        table.setPlaceholder(new EmptyState(message, hint));
        return this;
    }

    /** The name a screen reader gives the table. */
    public DataTable<T> accessibleName(String name) {
        table.setAccessibleText(name);
        return this;
    }

    /** Shows "label: n" under the table, with the number of rows it has now. */
    public DataTable<T> showRowCount() {
        rowCount.setVisible(true);
        rowCount.setManaged(true);
        updateCount();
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

    /** Forgets the widths the user set by dragging the headers and sizes the columns to their content again. */
    public void resetColumnWidths() {
        ColumnSizer.reset(table);
        scheduleFit();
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

    private void updateCount() {
        int rows = table.getItems() == null ? 0 : table.getItems().size();
        rowCount.setText(KitTexts.get(KitText.ROWS) + ": " + rows);
    }

    /** A row with a context menu to copy it; empty rows have none. */
    private TableRow<T> copyableRow() {
        TableRow<T> row = new TableRow<>();
        MenuItem copy = new MenuItem(KitTexts.get(KitText.COPY_ROW));
        copy.setOnAction(event -> copyRows(row.isSelected() ? table.getSelectionModel().getSelectedItems()
                : List.of(row.getItem())));
        ContextMenu menu = new ContextMenu(copy);
        row.contextMenuProperty().bind(Bindings.when(row.emptyProperty()).then((ContextMenu) null).otherwise(menu));
        return row;
    }

    private void copySelected() {
        copyRows(table.getSelectionModel().getSelectedItems());
    }

    /** Puts the rows on the clipboard, one per line and the cells separated by tabs (it pastes into a sheet). */
    private void copyRows(List<T> rows) {
        if (rows.isEmpty()) {
            return;
        }
        StringBuilder text = new StringBuilder();
        for (T row : rows) {
            StringJoiner line = new StringJoiner("\t");
            for (Function<T, String> copier : copiers) {
                String cell = copier.apply(row);
                line.add(cell == null ? "" : cell);
            }
            text.append(line).append('\n');
        }
        ClipboardContent content = new ClipboardContent();
        content.putString(text.toString().stripTrailing());
        Clipboard.getSystemClipboard().setContent(content);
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
