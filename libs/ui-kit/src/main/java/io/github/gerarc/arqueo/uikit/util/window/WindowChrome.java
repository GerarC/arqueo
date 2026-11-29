package io.github.gerarc.arqueo.uikit.util.window;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.event.Event;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

/**
 * The behaviour of an undecorated window: dragging by a bar, double click to maximize, resizing from the edges and
 * a hand-made maximize that keeps the operating system's taskbar visible ({@code Stage.setMaximized} would cover it).
 */
public final class WindowChrome {

    private static final String INSTALLED = "uk.window.chrome.installed";
    private static final String MAXIMIZED = "uk.window.chrome.maximized";
    private static final String NORMAL_BOUNDS = "uk.window.chrome.normalBounds";
    private static final double BORDER = 6;

    private final Stage stage;
    private final Region root;
    private final Node dragArea;
    private ResizeEdges edges = ResizeEdges.NONE;
    private double pressScreenX;
    private double pressScreenY;
    private Rectangle2D pressBounds;
    private double dragOffsetX;
    private double dragOffsetY;
    private boolean dragging;

    private WindowChrome(Stage stage, Region root, Node dragArea) {
        this.stage = stage;
        this.root = root;
        this.dragArea = dragArea;
    }

    /** Installs the drag, double click and resize behaviour on the root. Installing twice on the same root does nothing. */
    public static void install(Stage stage, Region root, Node dragArea) {
        if (root.getProperties().putIfAbsent(INSTALLED, Boolean.TRUE) != null) {
            return;
        }
        WindowChrome chrome = new WindowChrome(stage, root, dragArea);
        root.addEventFilter(MouseEvent.MOUSE_MOVED, chrome::moved);
        root.addEventFilter(MouseEvent.MOUSE_EXITED, chrome::exited);
        root.addEventFilter(MouseEvent.MOUSE_PRESSED, chrome::pressed);
        root.addEventFilter(MouseEvent.MOUSE_DRAGGED, chrome::dragged);
        root.addEventFilter(MouseEvent.MOUSE_RELEASED, chrome::released);
        root.addEventFilter(MouseEvent.MOUSE_CLICKED, chrome::clicked);
    }

    /** True while the window is maximized by this class; observable, kept per stage. */
    public static BooleanProperty maximizedProperty(Stage stage) {
        return (BooleanProperty) stage.getProperties().computeIfAbsent(MAXIMIZED, key -> new SimpleBooleanProperty(false));
    }

    /** Maximizes to the visual bounds of the screen that holds the window (taskbar stays visible), or restores. */
    public static void toggleMaximized(Stage stage) {
        BooleanProperty maximized = maximizedProperty(stage);
        if (maximized.get()) {
            Rectangle2D normal = (Rectangle2D) stage.getProperties().get(NORMAL_BOUNDS);
            if (normal != null) {
                apply(stage, normal);
            }
            maximized.set(false);
            return;
        }
        Rectangle2D current = new Rectangle2D(stage.getX(), stage.getY(), stage.getWidth(), stage.getHeight());
        stage.getProperties().put(NORMAL_BOUNDS, current);
        var screens = Screen.getScreensForRectangle(current);
        Screen screen = screens.isEmpty() ? Screen.getPrimary() : screens.get(0);
        apply(stage, screen.getVisualBounds());
        maximized.set(true);
    }

    /** Fires the close request (so the existing handlers run) and closes the stage unless a handler consumed it. */
    public static void close(Stage stage) {
        WindowEvent request = new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST);
        Event.fireEvent(stage, request);
        if (!request.isConsumed()) {
            stage.close();
        }
    }

    private static void apply(Stage stage, Rectangle2D bounds) {
        stage.setX(bounds.getMinX());
        stage.setY(bounds.getMinY());
        stage.setWidth(bounds.getWidth());
        stage.setHeight(bounds.getHeight());
    }

    // ------------------------------------------------------------------------------ events

    private boolean maximized() {
        return maximizedProperty(stage).get();
    }

    private void moved(MouseEvent event) {
        if (!edges.none() || dragging) {
            return;
        }
        root.setCursor(maximized() ? null : edgesAt(event).cursor());
    }

    private void exited(MouseEvent event) {
        if (edges.none()) {
            root.setCursor(null);
        }
    }

    private void pressed(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY || maximized()) {
            return;
        }
        pressScreenX = event.getScreenX();
        pressScreenY = event.getScreenY();
        pressBounds = new Rectangle2D(stage.getX(), stage.getY(), stage.getWidth(), stage.getHeight());
        edges = edgesAt(event);
        if (!edges.none()) {
            event.consume();
        } else if (onDragArea(event)) {
            dragging = true;
            dragOffsetX = pressScreenX - stage.getX();
            dragOffsetY = pressScreenY - stage.getY();
        }
    }

    private void dragged(MouseEvent event) {
        if (!edges.none()) {
            resize(event);
            event.consume();
        } else if (dragging) {
            stage.setX(event.getScreenX() - dragOffsetX);
            stage.setY(event.getScreenY() - dragOffsetY);
        }
    }

    private void released(MouseEvent event) {
        boolean wasResizing = !edges.none();
        edges = ResizeEdges.NONE;
        dragging = false;
        if (wasResizing) {
            event.consume();
        }
    }

    private void clicked(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2 && onDragArea(event)) {
            toggleMaximized(stage);
            event.consume();
        }
    }

    private void resize(MouseEvent event) {
        double dx = event.getScreenX() - pressScreenX;
        double dy = event.getScreenY() - pressScreenY;
        double minWidth = Math.max(stage.getMinWidth(), 0);
        double minHeight = Math.max(stage.getMinHeight(), 0);
        double x = pressBounds.getMinX();
        double y = pressBounds.getMinY();
        double width = pressBounds.getWidth();
        double height = pressBounds.getHeight();
        if (edges.east()) {
            width = Math.max(minWidth, pressBounds.getWidth() + dx);
        }
        if (edges.south()) {
            height = Math.max(minHeight, pressBounds.getHeight() + dy);
        }
        if (edges.west()) {
            width = Math.max(minWidth, pressBounds.getWidth() - dx);
            x = pressBounds.getMaxX() - width;
        }
        if (edges.north()) {
            height = Math.max(minHeight, pressBounds.getHeight() - dy);
            y = pressBounds.getMaxY() - height;
        }
        stage.setX(x);
        stage.setY(y);
        stage.setWidth(width);
        stage.setHeight(height);
    }

    // ------------------------------------------------------------------------------- hit tests

    private ResizeEdges edgesAt(MouseEvent event) {
        double x = event.getSceneX();
        double y = event.getSceneY();
        double width = root.getScene() == null ? root.getWidth() : root.getScene().getWidth();
        double height = root.getScene() == null ? root.getHeight() : root.getScene().getHeight();
        return new ResizeEdges(y < BORDER, y > height - BORDER, x < BORDER, x > width - BORDER);
    }

    /** True when the press landed on the drag area itself or on non-interactive content inside it. */
    private boolean onDragArea(MouseEvent event) {
        if (!(event.getTarget() instanceof Node target)) {
            return false;
        }
        for (Node node = target; node != null; node = node.getParent()) {
            if (node == dragArea) {
                return true;
            }
            if (node instanceof Control && !(node instanceof Label)) {
                return false;
            }
        }
        return false;
    }

    private record ResizeEdges(boolean north, boolean south, boolean west, boolean east) {

        static final ResizeEdges NONE = new ResizeEdges(false, false, false, false);

        /** True when no edge is hit. Compared by content: edgesAt() builds a new record on every event. */
        boolean none() {
            return !(north || south || west || east);
        }

        Cursor cursor() {
            if (north && west) {
                return Cursor.NW_RESIZE;
            }
            if (north && east) {
                return Cursor.NE_RESIZE;
            }
            if (south && west) {
                return Cursor.SW_RESIZE;
            }
            if (south && east) {
                return Cursor.SE_RESIZE;
            }
            if (north) {
                return Cursor.N_RESIZE;
            }
            if (south) {
                return Cursor.S_RESIZE;
            }
            if (west) {
                return Cursor.W_RESIZE;
            }
            return east ? Cursor.E_RESIZE : null;
        }
    }
}
