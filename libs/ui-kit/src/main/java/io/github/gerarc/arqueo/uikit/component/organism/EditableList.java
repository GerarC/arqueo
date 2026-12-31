package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.component.organism.model.EditableListTexts;
import javafx.scene.layout.FlowPane;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.EditableListConstants.MIN_HEIGHT;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.EditableListConstants.MOVE_DOWN;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.EditableListConstants.MOVE_UP;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * A list with add, edit, delete and (optionally) move up / move down. It owns no data and decides nothing: every
 * action is a callback, and a button appears only when its callback is set. The buttons always come in the same
 * order (add, edit, delete, up, down) however the callbacks were set. Edit and delete act on the selected row and are
 * disabled while nothing is selected; move up is off on the first row and move down on the last. From the keyboard,
 * Enter or a double click edits the selected row and Delete deletes it. When the rows are set again the selected row
 * stays selected if it is still there, so it keeps the selection after it moved.
 *
 * @param <T> the row type
 */
public final class EditableList<T> extends VBox {

    private final ListView<T> list = new ListView<>();
    private final EditableListTexts texts;
    private final FlowPane bar = new FlowPane(S, S);
    private Button addButton;
    private Button editButton;
    private Button deleteButton;
    private Button upButton;
    private Button downButton;
    private Consumer<T> editAction;
    private Consumer<T> deleteAction;

    /**
     * @param cellText how a row is written
     * @param texts    the button labels and the empty text
     */
    public EditableList(Function<T, String> cellText, EditableListTexts texts) {
        super(S);
        this.texts = texts;
        list.setCellFactory(_ -> new ListCell<>() {
            {
                setOnMouseClicked(event -> {
                    if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2 && !isEmpty()) {
                        edit();
                    }
                });
            }

            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : cellText.apply(item));
            }
        });
        list.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER) {
                edit();
                event.consume();
            } else if (event.getCode() == KeyCode.DELETE) {
                delete();
                event.consume();
            }
        });
        list.setPlaceholder(new Label(texts.empty()));
        list.setMinHeight(MIN_HEIGHT);
        VBox.setVgrow(list, Priority.ALWAYS);
        getChildren().addAll(list, bar);
    }

    /** Shows an Add button that runs the callback. */
    public EditableList<T> onAdd(Runnable action) {
        addButton = new Button(texts.add());
        addButton.setOnAction(_ -> action.run());
        rebuildBar();
        return this;
    }

    /** Shows an Edit button that passes the selected row to the callback (Enter and a double click do it too). */
    public EditableList<T> onEdit(Consumer<T> action) {
        editAction = action;
        editButton = selectionButton(texts.edit(), action);
        rebuildBar();
        return this;
    }

    /** Shows a Delete button that passes the selected row to the callback (the Delete key does it too). */
    public EditableList<T> onDelete(Consumer<T> action) {
        deleteAction = action;
        deleteButton = selectionButton(texts.delete(), action);
        rebuildBar();
        return this;
    }

    /** Shows move up / move down buttons; the callback gets the selected row and -1 (up) or +1 (down). */
    public EditableList<T> onMove(BiConsumer<T, Integer> action) {
        upButton = selectionButton(texts.moveUp(), row -> action.accept(row, MOVE_UP));
        downButton = selectionButton(texts.moveDown(), row -> action.accept(row, MOVE_DOWN));
        upButton.disableProperty().bind(Bindings.createBooleanBinding(
                () -> list.getSelectionModel().getSelectedIndex() <= 0,
                list.getSelectionModel().selectedIndexProperty(), list.itemsProperty()));
        downButton.disableProperty().bind(Bindings.createBooleanBinding(
                () -> list.getSelectionModel().getSelectedIndex() < 0
                        || list.getSelectionModel().getSelectedIndex() >= list.getItems().size() - 1,
                list.getSelectionModel().selectedIndexProperty(), list.itemsProperty()));
        rebuildBar();
        return this;
    }

    /** Replaces the rows; the row that was selected stays selected when an equal one is still in the list. */
    public void setItems(List<T> items) {
        T keep = list.getSelectionModel().getSelectedItem();
        list.setItems(FXCollections.observableArrayList(items));
        if (keep != null) {
            int index = items.indexOf(keep);
            if (index >= 0) {
                list.getSelectionModel().select(index);
                list.scrollTo(Math.max(0, index - 2));
            }
        }
    }

    public ReadOnlyObjectProperty<T> selected() {
        return list.getSelectionModel().selectedItemProperty();
    }

    private void edit() {
        T row = selected().get();
        if (editAction != null && row != null) {
            editAction.accept(row);
        }
    }

    private void delete() {
        T row = selected().get();
        if (deleteAction != null && row != null) {
            deleteAction.accept(row);
        }
    }

    private Button selectionButton(String text, Consumer<T> action) {
        Button button = new Button(text);
        button.disableProperty().bind(selected().isNull());
        button.setOnAction(_ -> action.accept(selected().get()));
        return button;
    }

    /** The buttons always in the same order, whichever callbacks were set first. */
    private void rebuildBar() {
        bar.getChildren().clear();
        for (Button button : new Button[] {addButton, editButton, deleteButton, upButton, downButton}) {
            if (button != null) {
                bar.getChildren().add(button);
            }
        }
    }
}
