package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.component.organism.model.Command;
import io.github.gerarc.arqueo.uikit.component.organism.utils.CommandRanking;
import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.CommandPaletteConstants.*;

/**
 * A searchable list of commands that opens over the window: type to narrow the list (every word must match; a
 * match at the start of a word comes first), move with the arrow keys, Enter runs the chosen command, a click on a
 * command runs it, Escape (or a click outside) closes it and puts the focus back where it was. Tab stays inside
 * the palette. Place it as the last child of the root stack pane; while closed it takes no space and no mouse.
 * Every text is supplied by the caller.
 */
public final class CommandPalette extends StackPane {

    private final TextField search = new TextField();
    private final List<Command> all = new ArrayList<>();
    private final ObservableList<Command> shown = FXCollections.observableArrayList();
    private final ListView<Command> list = new ListView<>(shown);
    private final Label count = new Label();
    private Node previousFocus;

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
        search.setAccessibleText(prompt);
        list.setAccessibleText(prompt);
        list.setFocusTraversable(false);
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
        list.setOnMouseClicked(this::clicked);
        search.textProperty().addListener((observable, previous, text) -> refresh());
        search.addEventFilter(KeyEvent.KEY_PRESSED, this::keyPressed);
        count.getStyleClass().addAll("uk-muted", "uk-palette-count");

        VBox panel = new VBox(8, search, list, count);
        panel.getStyleClass().add("uk-palette-panel");
        panel.setPadding(new Insets(12));
        panel.setMaxWidth(WIDTH);
        panel.setMaxHeight(VBox.USE_PREF_SIZE);
        VBox.setVgrow(list, Priority.NEVER);
        StackPane.setAlignment(panel, Pos.TOP_CENTER);
        StackPane.setMargin(panel, new Insets(TOP_MARGIN, 0, 0, 0));
        getChildren().addAll(scrim, panel);
        setVisible(false);
        setManaged(false);
    }

    /** Opens the palette with these commands, empty search and the first command chosen. */
    public void open(List<Command> commands) {
        previousFocus = getScene() == null ? null : getScene().getFocusOwner();
        all.clear();
        all.addAll(commands);
        search.clear();
        refresh();
        setManaged(true);
        setVisible(true);
        search.requestFocus();
    }

    public void close() {
        boolean wasOpen = isVisible();
        setVisible(false);
        setManaged(false);
        if (wasOpen && previousFocus != null && previousFocus.getScene() != null && previousFocus.isVisible()) {
            previousFocus.requestFocus();
        }
        previousFocus = null;
    }

    public boolean isOpen() {
        return isVisible();
    }

    /** Shows the commands that match what is typed, best first, with the first one chosen and in view. */
    private void refresh() {
        shown.setAll(CommandRanking.rank(all, search.getText()));
        count.setText(KitTexts.get(KitText.RESULTS) + ": " + shown.size());
        if (shown.isEmpty()) {
            list.getSelectionModel().clearSelection();
        } else {
            list.getSelectionModel().selectFirst();
        }
        list.scrollTo(0);
    }

    private void keyPressed(KeyEvent event) {
        switch (event.getCode()) {
            case ESCAPE -> close();
            case ENTER -> runSelected();
            case DOWN -> move(1);
            case UP -> move(-1);
            case PAGE_DOWN -> move(PAGE_STEP);
            case PAGE_UP -> move(-PAGE_STEP);
            // Tab would leave the palette for the window behind the scrim.
            case TAB -> { }
            default -> {
                return;
            }
        }
        event.consume();
    }

    private void move(int delta) {
        int size = shown.size();
        if (size == 0) {
            return;
        }
        int current = list.getSelectionModel().getSelectedIndex();
        // Long steps stop at the ends; single steps wrap around.
        int next = Math.abs(delta) == 1 ? Math.floorMod(current + delta, size)
                : Math.max(0, Math.min(size - 1, current + delta));
        list.getSelectionModel().select(next);
        list.scrollTo(Math.max(0, next - 2));
    }

    /** Runs a command only when the click lands on a command, not on the scroll bar or the empty space. */
    private void clicked(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY || event.getClickCount() != 1) {
            return;
        }
        for (Node node = event.getPickResult().getIntersectedNode(); node != null && node != list;
                node = node.getParent()) {
            if (node instanceof ListCell<?> cell) {
                if (!cell.isEmpty()) {
                    runSelected();
                }
                return;
            }
        }
    }

    private void runSelected() {
        Command chosen = list.getSelectionModel().getSelectedItem();
        if (chosen == null) {
            return;
        }
        close();
        chosen.action().run();
    }
}
