package io.github.gerarc.arqueo.uikit.component.template;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import static io.github.gerarc.arqueo.uikit.component.template.utils.constants.AppShellConstants.DRAWER_MARGIN;
import static io.github.gerarc.arqueo.uikit.component.template.utils.constants.AppShellConstants.DRAWER_WIDTH;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.Node;
import javafx.scene.control.SplitPane;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;

import java.util.ArrayList;
import java.util.List;

import static io.github.gerarc.arqueo.uikit.component.template.utils.constants.AppShellConstants.DEFAULT_LEFT_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.template.utils.constants.AppShellConstants.DEFAULT_RIGHT_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.template.utils.constants.AppShellConstants.MIN_CENTER_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.template.utils.constants.AppShellConstants.MIN_LEFT_WIDTH;
import static io.github.gerarc.arqueo.uikit.component.template.utils.constants.AppShellConstants.MIN_RIGHT_WIDTH;

/**
 * The frame of a window: a top bar, a left panel, the main content in the centre, a right panel and a bottom panel.
 * Each side panel is shown expanded (between draggable dividers) or collapsed to a narrow rail of icons that stays at
 * the edge; {@link #leftExpandedProperty()} and {@link #rightExpandedProperty()} switch them. Any part may be null; a
 * side panel without a rail simply disappears when collapsed.
 */
public final class AppShell extends BorderPane {

    private final BooleanProperty leftExpanded = new SimpleBooleanProperty(this, "leftExpanded", true);
    private final BooleanProperty rightExpanded = new SimpleBooleanProperty(this, "rightExpanded", true);
    private final Node left;
    private final Node leftRail;
    private final Node center;
    private final Node right;
    private final Node rightRail;
    private final SplitPane split = new SplitPane();
    private final BooleanProperty drawers = new SimpleBooleanProperty(this, "drawers", false);
    private final StackPane middle = new StackPane(split);
    private final DoubleProperty leftWidth = new SimpleDoubleProperty(this, "leftWidth");
    private final DoubleProperty rightWidth = new SimpleDoubleProperty(this, "rightWidth");
    /** True while the dividers are being placed by code, so that the move is not taken for a drag. */
    private boolean placing;

    /** A frame with only a left panel and no rails (the first version of the shell). */
    public AppShell(Node top, Node navigation, Node center, Node bottom) {
        this(top, navigation, null, center, null, null, bottom);
    }

    /**
     * @param top       the top bar
     * @param left      the left panel, expanded
     * @param leftRail  what stays at the left edge while the left panel is collapsed
     * @param center    the main content
     * @param right     the right panel, expanded
     * @param rightRail what stays at the right edge while the right panel is collapsed
     * @param bottom    the bottom panel
     */
    public AppShell(Node top, Node left, Node leftRail, Node center, Node right, Node rightRail, Node bottom) {
        this.left = scrolling(left);
        this.leftRail = scrolling(leftRail);
        this.center = center;
        this.right = scrolling(right);
        this.rightRail = scrolling(rightRail);
        setTop(top);
        setBottom(bottom);
        // The centre may shrink to nothing: a tall bottom panel must never push the top bar out of the window.
        split.setMinHeight(0);
        setMinHeight(0);
        middle.setMinSize(0, 0);
        setCenter(middle);
        leftWidth.set(widthOf(this.left, DEFAULT_LEFT_WIDTH));
        rightWidth.set(widthOf(this.right, DEFAULT_RIGHT_WIDTH));
        // Minimum widths: a divider can never crush a panel.
        if (this.left instanceof Region region) {
            region.setMinWidth(MIN_LEFT_WIDTH);
        }
        if (this.right instanceof Region region) {
            region.setMinWidth(MIN_RIGHT_WIDTH);
        }
        if (center instanceof Region region) {
            region.setMinWidth(MIN_CENTER_WIDTH);
        }
        if (this.left != null) {
            SplitPane.setResizableWithParent(this.left, false);
        }
        if (this.right != null) {
            SplitPane.setResizableWithParent(this.right, false);
        }
        drawers.addListener((_, _, _) -> rebuild());
        leftExpanded.addListener((_, _, _) -> rebuild());
        rightExpanded.addListener((_, _, _) -> rebuild());
        split.widthProperty().addListener((_, previous, width) -> {
            if (previous.doubleValue() <= 0 && width.doubleValue() > 0) {
                placeDividers();
            }
        });
        rebuild();
    }

    /** While on, an expanded side panel slides over the content instead of sharing the width, and there are no rails. */
    public BooleanProperty drawersProperty() {
        return drawers;
    }

    public BooleanProperty leftExpandedProperty() {
        return leftExpanded;
    }

    public BooleanProperty rightExpandedProperty() {
        return rightExpanded;
    }

    /** Width of the left panel; changes when the user drags its divider, and may be set to restore a saved width. */
    public DoubleProperty leftWidthProperty() {
        return leftWidth;
    }

    /** Width of the right panel; changes when the user drags its divider, and may be set to restore a saved width. */
    public DoubleProperty rightWidthProperty() {
        return rightWidth;
    }

    /**
     * Puts a side panel in a scroll pane (unless it is one) so that a panel taller than the window scrolls instead of
     * spilling over the bars around it. The pane keeps the panel's width and fills the height when the panel is shorter.
     */
    private static Node scrolling(Node panel) {
        if (panel == null || panel instanceof ScrollPane) {
            return panel;
        }
        ScrollPane scroll = new ScrollPane(panel);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setMinHeight(0);
        scroll.getStyleClass().add("uk-page-scroll");
        if (panel instanceof Region region) {
            scroll.setPrefWidth(region.getPrefWidth());
            scroll.setMinWidth(region.getMinWidth());
        }
        return scroll;
    }

    private static double widthOf(Node panel, double fallback) {
        return panel instanceof Region region && region.getPrefWidth() > 0 ? region.getPrefWidth() : fallback;
    }

    /** Shows the panels and rails the two flags ask for and puts the dividers back where the user left them. */
    private void rebuild() {
        middle.getChildren().setAll(split);
        if (center instanceof Region region) {
            // Beside panels the content keeps a readable width; alone on a phone it takes what there is.
            region.setMinWidth(drawers.get() ? 0 : MIN_CENTER_WIDTH);
        }
        if (drawers.get()) {
            split.getItems().setAll(center);
            setLeft(null);
            setRight(null);
            if (left != null && leftExpanded.get()) {
                drawer(left, Pos.CENTER_LEFT, leftExpanded);
            }
            if (right != null && rightExpanded.get()) {
                drawer(right, Pos.CENTER_RIGHT, rightExpanded);
            }
            return;
        }
        boolean showLeft = left != null && leftExpanded.get();
        boolean showRight = right != null && rightExpanded.get();
        List<Node> items = new ArrayList<>();
        if (showLeft) {
            items.add(left);
        }
        items.add(center);
        if (showRight) {
            items.add(right);
        }
        split.getItems().setAll(items);
        setLeft(left != null && !showLeft ? leftRail : null);
        setRight(right != null && !showRight ? rightRail : null);
        for (int i = 0; i < split.getDividers().size(); i++) {
            int index = i;
            split.getDividers().get(i).positionProperty().addListener((_, _, position) -> {
                if (!placing) {
                    dragged(index, position.doubleValue());
                }
            });
        }
        Platform.runLater(this::placeDividers);
    }

    /** Lays a panel over one side of the content, above a shade that closes it when touched. */
    private void drawer(Node panel, Pos side, BooleanProperty open) {
        Region shade = new Region();
        shade.getStyleClass().add("uk-drawer-shade");
        shade.setOnMouseClicked(_ -> open.set(false));
        StackPane sheet = new StackPane(panel);
        sheet.getStyleClass().add("uk-drawer");
        sheet.setMaxWidth(DRAWER_WIDTH);
        StackPane.setAlignment(sheet, side);
        // A margin of shade is always left, so the drawer can be closed in the narrowest window.
        StackPane.setMargin(sheet, side == Pos.CENTER_LEFT ? new Insets(0, DRAWER_MARGIN, 0, 0)
                : new Insets(0, 0, 0, DRAWER_MARGIN));
        middle.getChildren().addAll(shade, sheet);
    }

    /** Remembers the width a divider drag gave to the panel next to it. */
    private void dragged(int dividerIndex, double position) {
        double total = split.getWidth();
        if (total <= 0) {
            return;
        }
        boolean showLeft = left != null && leftExpanded.get();
        boolean showRight = right != null && rightExpanded.get();
        if (showLeft && dividerIndex == 0) {
            leftWidth.set(Math.max(MIN_LEFT_WIDTH, position * total));
        } else if (showRight && dividerIndex == split.getDividers().size() - 1) {
            rightWidth.set(Math.max(MIN_RIGHT_WIDTH, (1 - position) * total));
        }
    }

    private void placeDividers() {
        double total = split.getWidth();
        if (total <= 0 || drawers.get()) {
            return;
        }
        boolean showLeft = left != null && leftExpanded.get();
        boolean showRight = right != null && rightExpanded.get();
        placing = true;
        try {
            int index = 0;
            if (showLeft) {
                split.setDividerPosition(index++, leftWidth.get() / total);
            }
            if (showRight) {
                split.setDividerPosition(index, 1 - rightWidth.get() / total);
            }
        } finally {
            placing = false;
        }
    }
}
