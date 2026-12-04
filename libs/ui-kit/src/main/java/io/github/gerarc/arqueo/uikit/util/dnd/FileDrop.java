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

/**
 * Drag and drop of files onto a scene or node. Only the COPY mode is accepted, a drag without real files
 * (a virtual file, for instance from a mail client) is ignored, and the file contents are never read:
 * the caller gets the paths only.
 */
public final class FileDrop {

    private final Node overlay;
    private final Consumer<List<Path>> onFilesDropped;

    private FileDrop(Node overlay, Consumer<List<Path>> onFilesDropped) {
        this.overlay = overlay;
        this.onFilesDropped = onFilesDropped;
    }

    /** Installs the handlers on the scene; the overlay (may be null) is shown while files are over it. */
    public static void install(Scene scene, Node overlay, Consumer<List<Path>> onFilesDropped) {
        FileDrop drop = new FileDrop(overlay, onFilesDropped);
        scene.addEventHandler(DragEvent.DRAG_OVER, drop::over);
        scene.addEventHandler(DragEvent.DRAG_EXITED, drop::exited);
        scene.addEventHandler(DragEvent.DRAG_DROPPED, drop::dropped);
    }

    /** Installs the handlers on a node; the overlay (may be null) is shown while files are over it. */
    public static void install(Node node, Node overlay, Consumer<List<Path>> onFilesDropped) {
        FileDrop drop = new FileDrop(overlay, onFilesDropped);
        node.addEventHandler(DragEvent.DRAG_OVER, drop::over);
        node.addEventHandler(DragEvent.DRAG_EXITED, drop::exited);
        node.addEventHandler(DragEvent.DRAG_DROPPED, drop::dropped);
    }

    private void over(DragEvent event) {
        Dragboard board = event.getDragboard();
        if (board.hasFiles() && board.getTransferModes().contains(TransferMode.COPY)) {
            event.acceptTransferModes(TransferMode.COPY);
            show(true);
        }
        event.consume();
    }

    private void exited(DragEvent event) {
        show(false);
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
