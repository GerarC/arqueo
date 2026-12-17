package io.github.gerarc.arqueo.uikit.util.dnd;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Drag and drop of files onto a scene or node. Only the COPY mode is accepted, a drag without real files
 * (a virtual file, for instance from a mail client) is ignored, and the file contents are never read:
 * the caller gets the paths only.
 */
public final class FileDrop {

    private final Node overlay;
    private final Predicate<Path> accepts;
    private final Consumer<Boolean> onRejecting;
    private final Consumer<List<Path>> onFilesDropped;

    private FileDrop(Node overlay, Predicate<Path> accepts, Consumer<Boolean> onRejecting,
            Consumer<List<Path>> onFilesDropped) {
        this.overlay = overlay;
        this.accepts = accepts;
        this.onRejecting = onRejecting;
        this.onFilesDropped = onFilesDropped;
    }

    /** Installs the handlers on the scene; the overlay (may be null) is shown while files are over it. */
    public static void install(Scene scene, Node overlay, Consumer<List<Path>> onFilesDropped) {
        FileDrop drop = new FileDrop(overlay, null, rejecting -> { }, onFilesDropped);
        scene.addEventHandler(DragEvent.DRAG_OVER, drop::over);
        scene.addEventHandler(DragEvent.DRAG_EXITED, drop::exited);
        scene.addEventHandler(DragEvent.DRAG_DROPPED, drop::dropped);
    }

    /** Installs the handlers on a node; the overlay (may be null) is shown while files are over it. */
    public static void install(Node node, Node overlay, Consumer<List<Path>> onFilesDropped) {
        FileDrop drop = new FileDrop(overlay, null, rejecting -> { }, onFilesDropped);
        node.addEventHandler(DragEvent.DRAG_OVER, drop::over);
        node.addEventHandler(DragEvent.DRAG_EXITED, drop::exited);
        node.addEventHandler(DragEvent.DRAG_DROPPED, drop::dropped);
    }

    /**
     * Installs the handlers on a node; files that {@code accepts} refuses are not accepted, and {@code onRejecting}
     * is told {@code true} while such files are over the node and {@code false} when they leave (a drop overlay uses it
     * to show its "not accepted" look).
     */
    public static void install(Node node, Node overlay, Predicate<Path> accepts, Consumer<Boolean> onRejecting,
            Consumer<List<Path>> onFilesDropped) {
        FileDrop drop = new FileDrop(overlay, accepts, onRejecting, onFilesDropped);
        node.addEventHandler(DragEvent.DRAG_OVER, drop::over);
        node.addEventHandler(DragEvent.DRAG_EXITED, drop::exited);
        node.addEventHandler(DragEvent.DRAG_DROPPED, drop::dropped);
    }

    private void over(DragEvent event) {
        Dragboard board = event.getDragboard();
        if (board.hasFiles() && board.getTransferModes().contains(TransferMode.COPY)) {
            boolean allowed = allowed(board.getFiles());
            if (allowed) {
                event.acceptTransferModes(TransferMode.COPY);
            }
            onRejecting.accept(!allowed);
            show(true);
        }
        event.consume();
    }

    private boolean allowed(List<File> files) {
        return accepts == null || files == null || files.stream().map(File::toPath).allMatch(accepts);
    }

    private void exited(DragEvent event) {
        show(false);
        onRejecting.accept(false);
    }

    private void dropped(DragEvent event) {
        show(false);
        List<File> files = event.getDragboard().hasFiles() ? event.getDragboard().getFiles() : List.of();
        List<Path> paths = files == null ? List.of() : files.stream().map(File::toPath).toList();
        boolean accepted = !paths.isEmpty();
        if (accepted) {
            onFilesDropped.accept(paths);
        }
        event.setDropCompleted(accepted);
        event.consume();
    }

    private void show(boolean visible) {
        if (overlay != null) {
            overlay.setVisible(visible);
        }
    }
}
