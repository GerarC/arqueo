package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.component.organism.model.Node;
import io.github.gerarc.arqueo.uikit.component.organism.model.RowContent;
import io.github.gerarc.arqueo.uikit.component.organism.utils.CommandRanking;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.shape.Circle;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;

import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.GenericTreeConstants.AVATAR_SIZE;
import static io.github.gerarc.arqueo.uikit.component.organism.utils.constants.GenericTreeConstants.TYPE_AHEAD_RESET_MS;

/**
 * A tree of values of any type: the caller says how to label a value and, optionally, which {@link Tone} a small
 * dot next to it has, or (with {@link #rowContent}) gives every row an avatar, two lines of text and a trailing
 * pill. The root is hidden; {@link #setRoots} gives the first level. From the keyboard, typing the start of a label
 * jumps to the next row that begins with it, {@code *} expands everything and {@code /} collapses everything (the
 * context menu of the tree offers the same).
 */
public final class GenericTree<T> extends StackPane {

    private final TreeView<T> tree = new TreeView<>(new TreeItem<>());
    private BiConsumer<TreeCell<T>, T> decorator;
    private Function<T, RowContent> rowContent;
    private Function<T, javafx.scene.Node> rowAction;
    private final ReadOnlyObjectWrapper<T> selected = new ReadOnlyObjectWrapper<>(this, "selected");
    private final Function<T, String> label;
    private final StringBuilder typedText = new StringBuilder();
    private long lastTyped;

    /** The tone function may be null (no dot). */
    public GenericTree(Function<T, String> label, Function<T, Tone> tone) {
        this.label = label;
        tree.setShowRoot(false);
        tree.getStyleClass().add("uk-tree");
        tree.addEventHandler(KeyEvent.KEY_TYPED, this::typed);
        MenuItem expandAll = new MenuItem(KitTexts.get(KitText.EXPAND_ALL));
        expandAll.setOnAction(event -> expandAll());
        MenuItem collapseAll = new MenuItem(KitTexts.get(KitText.COLLAPSE_ALL));
        collapseAll.setOnAction(event -> collapseAll());
        tree.setContextMenu(new ContextMenu(expandAll, collapseAll));
        tree.setCellFactory(ignored -> new TreeCell<>() {
            {
                // Zero preferred width: a long row is cut with an ellipsis instead of adding a horizontal scrollbar.
                setPrefWidth(0);
            }

            @Override
            protected void layoutChildren() {
                super.layoutChildren();
                javafx.scene.Node graphic = getGraphic();
                if (rowContent != null && graphic instanceof Region row
                        && row.getStyleClass().contains("uk-tree-row") && row.getLayoutX() > 0) {
                    // Gives the row all the width left after the indentation and the disclosure arrow, so the
                    // trailing pill sits at the right edge.
                    double width = getWidth() - row.getLayoutX() - snappedRightInset();
                    if (width > 0 && Math.abs(row.getWidth() - width) > 0.5) {
                        row.resize(width, row.getHeight());
                    }
                }
            }

            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setTooltip(null);
                setContextMenu(null);
                releaseAction(getGraphic());
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    decorate(this, null);
                    return;
                }
                if (rowContent != null) {
                    setText(null);
                    setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                    setGraphic(buildRow(this, item));
                } else {
                    setContentDisplay(ContentDisplay.LEFT);
                    setText(label.apply(item));
                    Tone itemTone = tone == null ? null : tone.apply(item);
                    if (itemTone == null) {
                        setGraphic(null);
                    } else {
                        Circle dot = new Circle(4);
                        dot.getStyleClass().addAll("uk-tone-dot", itemTone.styleClass());
                        setGraphic(dot);
                    }
                }
                decorate(this, item);
            }
        });
        tree.getSelectionModel().selectedItemProperty().addListener((_, _, current) ->
                selected.set(current == null ? null : current.getValue()));
        getChildren().add(tree);
    }

    /**
     * Switches the tree to rich rows: avatar, primary and secondary text and a trailing pill, from the given
     * function. The label and tone given to the constructor are then ignored.
     */
    public GenericTree<T> rowContent(Function<T, RowContent> content) {
        this.rowContent = content;
        return this;
    }

    /**
     * Adds a small node (a rename button, for instance) at the right end of rich rows. It is only visible while the
     * row is hovered or selected. The function may return null for rows without an action.
     */
    public GenericTree<T> rowAction(Function<T, javafx.scene.Node> action) {
        this.rowAction = action;
        return this;
    }

    /**
     * Lets the caller add a tooltip, a context menu or a graphic to each cell. It runs every time a cell is
     * updated (cells are reused), with a null item for an empty cell, after the default label and dot (or the rich
     * row) are set.
     */
    public GenericTree<T> decorate(BiConsumer<TreeCell<T>, T> cellDecorator) {
        this.decorator = cellDecorator;
        return this;
    }

    private void decorate(TreeCell<T> cell, T item) {
        if (decorator != null) {
            decorator.accept(cell, item);
        }
    }

    /** A row about to be replaced lets go of the binding of its action, so the old button can be collected. */
    private static void releaseAction(javafx.scene.Node graphic) {
        if (graphic != null) {
            javafx.scene.Node action = graphic.lookup(".uk-tree-action");
            if (action != null) {
                action.visibleProperty().unbind();
            }
        }
    }

    /** Type-ahead: the letters typed within a short time jump to the next row whose label starts with them. */
    private void typed(KeyEvent event) {
        String character = event.getCharacter();
        if (character.isEmpty() || event.isShortcutDown() || event.isAltDown()) {
            return;
        }
        char letter = character.charAt(0);
        if (letter == '*') {
            expandAll();
        } else if (letter == '/') {
            collapseAll();
        } else if (Character.isISOControl(letter) || Character.isWhitespace(letter)) {
            return;
        } else {
            long now = System.currentTimeMillis();
            if (now - lastTyped > TYPE_AHEAD_RESET_MS) {
                typedText.setLength(0);
            }
            lastTyped = now;
            typedText.append(letter);
            jumpTo(CommandRanking.fold(typedText.toString()), typedText.length() == 1);
        }
        event.consume();
    }

    private void jumpTo(String prefix, boolean fromNext) {
        int rows = tree.getExpandedItemCount();
        int from = Math.max(0, tree.getSelectionModel().getSelectedIndex()) + (fromNext ? 1 : 0);
        for (int step = 0; step < rows; step++) {
            int index = (from + step) % rows;
            TreeItem<T> item = tree.getTreeItem(index);
            if (item != null && item.getValue() != null
                    && CommandRanking.fold(labelOf(item.getValue())).startsWith(prefix)) {
                tree.getSelectionModel().clearAndSelect(index);
                tree.scrollTo(Math.max(0, index - 2));
                return;
            }
        }
    }

    private String labelOf(T value) {
        return rowContent != null ? rowContent.apply(value).primary() : label.apply(value);
    }

    private javafx.scene.Node buildRow(TreeCell<T> cell, T item) {
        RowContent content = rowContent.apply(item);
        HBox row = new HBox(8);
        row.getStyleClass().add("uk-tree-row");
        row.setAlignment(Pos.CENTER_LEFT);

        if (content.avatarText() != null) {
            Label initial = new Label(content.avatarText());
            initial.getStyleClass().add("uk-avatar-text");
            StackPane avatar = new StackPane(initial);
            avatar.getStyleClass().add("uk-avatar");
            Tone.applyTo(avatar, content.avatarTone() == null ? Tone.NEUTRAL : content.avatarTone());
            avatar.setMinSize(AVATAR_SIZE, AVATAR_SIZE);
            avatar.setPrefSize(AVATAR_SIZE, AVATAR_SIZE);
            avatar.setMaxSize(AVATAR_SIZE, AVATAR_SIZE);
            row.getChildren().add(avatar);
        }

        Label primary = new Label(content.primary());
        primary.getStyleClass().add("uk-tree-primary");
        primary.setMinWidth(0);
        primary.setMaxWidth(Double.MAX_VALUE);
        VBox texts = new VBox(primary);
        texts.setAlignment(Pos.CENTER_LEFT);
        texts.setMinWidth(0);
        if (content.secondary() != null) {
            Label secondary = new Label(content.secondary());
            secondary.getStyleClass().addAll("uk-tree-secondary", "uk-muted");
            secondary.setMinWidth(0);
            secondary.setMaxWidth(Double.MAX_VALUE);
            texts.getChildren().add(secondary);
        }
        HBox.setHgrow(texts, Priority.ALWAYS);
        row.getChildren().add(texts);

        if (content.trailingText() != null) {
            Label pill = new Label(content.trailingText());
            pill.getStyleClass().add("uk-tree-count");
            pill.setMinWidth(Region.USE_PREF_SIZE);
            row.getChildren().add(pill);
        }
        javafx.scene.Node action = rowAction == null ? null : rowAction.apply(item);
        if (action != null) {
            action.getStyleClass().add("uk-tree-action");
            // Also while the row has keyboard focus (or the button itself does), or the action would be mouse-only.
            action.visibleProperty().bind(cell.hoverProperty().or(cell.selectedProperty())
                    .or(cell.focusedProperty()).or(cell.focusWithinProperty()));
            // It takes no room while hidden, so a narrow panel shows the whole name.
            action.managedProperty().bind(action.visibleProperty());
            row.getChildren().add(action);
        }
        return row;
    }

    public void setRoots(List<Node<T>> roots) {
        tree.getRoot().getChildren().setAll(roots.stream().map(GenericTree::toItem).toList());
        tree.getSelectionModel().clearSelection();
    }

    public ReadOnlyObjectProperty<T> selectedProperty() {
        return selected.getReadOnlyProperty();
    }

    /** Selects the first item whose value equals the given one, expanding its parents (no-op when not in the tree). */
    public void select(T value) {
        find(tree.getRoot(), value).ifPresent(item -> {
            for (TreeItem<T> parent = item.getParent(); parent != null; parent = parent.getParent()) {
                parent.setExpanded(true);
            }
            tree.getSelectionModel().select(item);
        });
    }

    public void expandAll() {
        expand(tree.getRoot());
    }

    public void collapseAll() {
        collapse(tree.getRoot());
    }

    /** Expands the items whose value matches and collapses the others. */
    public void expandWhere(Predicate<T> shouldExpand) {
        expandWhere(tree.getRoot(), shouldExpand);
    }

    /** The values of the items that are expanded now (to restore them after the tree is filled again). */
    public Set<T> expandedValues() {
        Set<T> expanded = new HashSet<>();
        collectExpanded(tree.getRoot(), expanded);
        return expanded;
    }

    public TreeView<T> treeView() {
        return tree;
    }

    private static <T> TreeItem<T> toItem(Node<T> node) {
        TreeItem<T> item = new TreeItem<>(node.value());
        node.children().forEach(child -> item.getChildren().add(toItem(child)));
        return item;
    }

    private static <T> void expand(TreeItem<T> item) {
        item.setExpanded(true);
        item.getChildren().forEach(GenericTree::expand);
    }

    private static <T> void collapse(TreeItem<T> item) {
        for (TreeItem<T> child : item.getChildren()) {
            child.setExpanded(false);
            collapse(child);
        }
    }

    private static <T> void expandWhere(TreeItem<T> item, Predicate<T> shouldExpand) {
        for (TreeItem<T> child : item.getChildren()) {
            child.setExpanded(shouldExpand.test(child.getValue()));
            expandWhere(child, shouldExpand);
        }
    }

    private static <T> void collectExpanded(TreeItem<T> item, Set<T> into) {
        for (TreeItem<T> child : item.getChildren()) {
            if (child.isExpanded() && !child.isLeaf()) {
                into.add(child.getValue());
            }
            collectExpanded(child, into);
        }
    }

    private static <T> Optional<TreeItem<T>> find(TreeItem<T> from, T value) {
        if (value != null && value.equals(from.getValue())) {
            return Optional.of(from);
        }
        for (TreeItem<T> child : from.getChildren()) {
            Optional<TreeItem<T>> found = find(child, value);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }
}
