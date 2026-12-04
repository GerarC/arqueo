package io.github.gerarc.arqueo.uikit.util.file;

import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/** Native file and folder pickers; titles and filter names are supplied (translated) by the caller. */
public final class FilePickers {

    private FilePickers() {
    }

    /**
     * Lets the user choose several files; returns an empty list when cancelled. The extensions are given
     * without the dot (for instance {@code "pdf"}).
     */
    public static List<Path> openFiles(Window owner, String title, String filterName, String... extensions) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        if (extensions.length > 0) {
            String[] patterns = java.util.Arrays.stream(extensions).map(extension -> "*." + extension)
                    .toArray(String[]::new);
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(filterName, patterns));
        }
        List<File> chosen = chooser.showOpenMultipleDialog(owner);
        return chosen == null ? List.of() : chosen.stream().map(File::toPath).toList();
    }

    /** Lets the user choose a folder; empty when cancelled. */
    public static Optional<Path> chooseDirectory(Window owner, String title) {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle(title);
        return Optional.ofNullable(chooser.showDialog(owner)).map(File::toPath);
    }
}
