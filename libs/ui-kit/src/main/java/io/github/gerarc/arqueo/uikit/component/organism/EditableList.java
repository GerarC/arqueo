package io.github.gerarc.arqueo.uikit.component.organism;

import javafx.scene.layout.HBox;
import io.github.gerarc.arqueo.uikit.component.organism.model.EditableListTexts;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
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
 * action is a callback, and a button appears only when its callback is set. Edit and delete act on the selected row
 * and are disabled while nothing is selected.
 *
 * @param <T> the row type
 */
public final class EditableList<T> extends VBox {

    private final ListView<T> list = new ListView<>();
    private final EditableListTexts texts;
    private final HBox bar = new HBox(S);

    /**
     * @param cellText how a row is written
     * @param texts    the button labels and the empty text
     */
    public EditableList(Function<T, String> cellText, EditableListTexts texts) {
        super(S);
        this.texts = texts;
        list.setCellFactory(_ -> new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : cellText.apply(item));
            }
        });
        list.setPlaceholder(new Label(texts.empty()));
        list.setMinHeight(MIN_HEIGHT);
        VBox.setVgrow(list, Priority.ALWAYS);
        getChildren().addAll(list, bar);
    }

    /** Shows an Add button that runs the callback. */
    public EditableList<T> onAdd(Runnable action) {
        Button button = new Button(texts.add());
        button.setOnAction(_ -> action.run());
        bar.getChildren().add(button);
        return this;
    }

    /** Shows an Edit button that passes the selected row to the callback. */
    public EditableList<T> onEdit(Consumer<T> action) {
        return selectionButton(texts.edit(), action);
    }

    /** Shows a Delete button that passes the selected row to the callback. */
    public EditableList<T> onDelete(Consumer<T> action) {
        return selectionButton(texts.delete(), action);
    }

    /** Shows move up / move down buttons; the callback gets the selected row and -1 (up) or +1 (down). */
    public EditableList<T> onMove(BiConsumer<T, Integer> action) {
        selectionButton(texts.moveUp(), row -> action.accept(row, MOVE_UP));
        return selectionButton(texts.moveDown(), row -> action.accept(row, MOVE_DOWN));
    }

    public void setItems(List<T> items) {
        list.setItems(FXCollections.observableArrayList(items));
    }

    public ReadOnlyObjectProperty<T> selected() {
        return list.getSelectionModel().selectedItemProperty();
    }

    private EditableList<T> selectionButton(String text, Consumer<T> action) {
        Button button = new Button(text);
        button.disableProperty().bind(selected().isNull());
        button.setOnAction(_ -> action.accept(selected().get()));
        bar.getChildren().add(button);
        return this;
    }
}
