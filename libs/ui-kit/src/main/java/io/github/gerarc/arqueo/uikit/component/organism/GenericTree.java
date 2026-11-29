package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.theme.Tone;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Pos;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

/**
 * A tree of values of any type: the caller says how to label a value and, optionally, which {@link Tone} a small
 * dot next to it has, or (with {@link #rowContent}) gives every row an avatar, two lines of text and a trailing
 * pill. The root is hidden; {@link #setRoots} gives the first level.
 */
public final class GenericTree<T> extends StackPane {

    /** A value with its children. */
    public record Node<T>(T value, List<Node<T>> children) {

        public Node {
            children = List.copyOf(children);
        }

        public static <T> Node<T> leaf(T value) {
            return new Node<>(value, List.of());
        }
    }

    /**
     * What a row shows when the tree uses {@link #rowContent}: an optional round avatar with a short text, a primary
     * line, an optional muted secondary line and an optional muted pill at the right.
     *
     * @param primary      the main text (bold)
     * @param secondary    a smaller muted second line, or null
     * @param avatarText   the initial or short text inside the avatar, or null for no avatar
     * @param avatarTone   the colour of the avatar (null means neutral)
     * @param trailingText the text of the pill at the right (a count, for instance), or null
     */
    public record RowContent(String primary, String secondary, String avatarText, Tone avatarTone,
            String trailingText) {

        public RowContent {
            Objects.requireNonNull(primary, "primary");
        }
    }

    private static final double AVATAR_SIZE = 26;

    private final TreeView<T> tree = new TreeView<>(new TreeItem<>());
    private BiConsumer<TreeCell<T>, T> decorator;
    private Function<T, RowContent> rowContent;
    private Function<T, javafx.scene.Node> rowAction;
    private final ReadOnlyObjectWrapper<T> selected = new ReadOnlyObjectWrapper<>(this, "selected");

    /** The tone function may be null (no dot). */
    public GenericTree(Function<T, String> label, Function<T, Tone> tone) {
        tree.setShowRoot(false);
        tree.getStyleClass().add("uk-tree");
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
                        && row.getStyleClass().contains("uk-tree-row")) {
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
        tree.getSelectionModel().selectedItemProperty().addListener((observable, previous, current) ->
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
            action.visibleProperty().bind(cell.hoverProperty().or(cell.selectedProperty()));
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
