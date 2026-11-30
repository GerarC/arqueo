package io.github.gerarc.arqueo.uikit.component.organism;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.CommandPaletteConstants.LIST_HEIGHT;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.CommandPaletteConstants.TOP_MARGIN;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.CommandPaletteConstants.WIDTH;

import io.github.gerarc.arqueo.uikit.component.organism.model.Command;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * A searchable list of commands that opens over the window: type to narrow the list, move with the arrow keys, Enter
 * runs the chosen command, Escape (or a click outside) closes it. Place it as the last child of the root stack pane;
 * while closed it takes no space and no mouse. Every text is supplied by the caller.
 */
public final class CommandPalette extends StackPane {

    private final TextField search = new TextField();
    private final ObservableList<Command> all = FXCollections.observableArrayList();
    private final FilteredList<Command> shown = new FilteredList<>(all);
    private final ListView<Command> list = new ListView<>(shown);

    /**
     * @param prompt    the prompt of the search field
     * @param emptyText what the list says when nothing matches
     */
    public CommandPalette(String prompt, String emptyText) {
        getStyleClass().add("uk-palette");
        Region scrim = new Region();
        scrim.getStyleClass().add("uk-palette-scrim");
        scrim.setOnMouseClicked(event -> close());

        search.setPromptText(prompt);
        list.setPlaceholder(new Label(emptyText));
        list.setPrefHeight(LIST_HEIGHT);
        list.setCellFactory(view -> new ListCell<>() {
            @Override
            protected void updateItem(Command item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                Label group = new Label(item.group());
                group.getStyleClass().add("uk-muted");
                group.setMinWidth(90);
                Label title = new Label(item.title());
                HBox row = new HBox(12, group, title);
                row.setAlignment(Pos.CENTER_LEFT);
                setGraphic(row);
            }
        });
        list.setOnMouseClicked(event -> {
            if (event.getClickCount() >= 1 && list.getSelectionModel().getSelectedItem() != null) {
                runSelected();
            }
        });
        search.textProperty().addListener((observable, previous, text) -> {
            String wanted = fold(text);
            shown.setPredicate(command -> wanted.isEmpty() || fold(command.group() + " " + command.title())
                    .contains(wanted));
            list.getSelectionModel().selectFirst();
        });
        search.addEventFilter(KeyEvent.KEY_PRESSED, this::keyPressed);

        VBox card = new VBox(8, search, list);
        card.getStyleClass().add("uk-card");
        card.setMaxWidth(WIDTH);
        card.setMaxHeight(VBox.USE_PREF_SIZE);
        VBox.setVgrow(list, Priority.NEVER);
        StackPane.setAlignment(card, Pos.TOP_CENTER);
        StackPane.setMargin(card, new javafx.geometry.Insets(TOP_MARGIN, 0, 0, 0));
        getChildren().addAll(scrim, card);
        setVisible(false);
        setManaged(false);
    }

    /** Opens the palette with these commands, empty search and the first command chosen. */
    public void open(List<Command> commands) {
        all.setAll(commands);
        search.clear();
        shown.setPredicate(command -> true);
        list.getSelectionModel().selectFirst();
        setManaged(true);
        setVisible(true);
        search.requestFocus();
    }

    public void close() {
        setVisible(false);
        setManaged(false);
    }

    public boolean isOpen() {
        return isVisible();
    }

    private void keyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            close();
            event.consume();
        } else if (event.getCode() == KeyCode.ENTER) {
            runSelected();
            event.consume();
        } else if (event.getCode() == KeyCode.DOWN) {
            move(1);
            event.consume();
        } else if (event.getCode() == KeyCode.UP) {
            move(-1);
            event.consume();
        }
    }

    private void move(int delta) {
        int size = shown.size();
        if (size == 0) {
            return;
        }
        int next = Math.floorMod(list.getSelectionModel().getSelectedIndex() + delta, size);
        list.getSelectionModel().select(next);
        list.scrollTo(next);
    }

    private void runSelected() {
        Command chosen = list.getSelectionModel().getSelectedItem();
        if (chosen == null) {
            return;
        }
        close();
        chosen.action().run();
    }

    /** Lower case without accents, so "configuracion" finds "Configuración". */
    private static String fold(String text) {
        return Normalizer.normalize(text == null ? "" : text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).strip();
    }
}
