package io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.source.utils;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Walks a folder and gathers its regular files. Symbolic links are not followed (the default of
 * {@link Files#walkFileTree}); entries that cannot be read are skipped.
 */
public final class RegularFileCollector extends SimpleFileVisitor<Path> {

    private final List<Path> files = new ArrayList<>();

    private RegularFileCollector() {
    }

    /** The regular files under the folder, sorted by path; an unreadable folder yields what was listed so far. */
    public static List<Path> collect(Path folder) {
        RegularFileCollector collector = new RegularFileCollector();
        try {
            Files.walkFileTree(folder, collector);
        } catch (IOException _) {
            // an unreadable folder yields what could be listed so far
        }
        collector.files.sort(Comparator.comparing(Path::toString));
        return collector.files;
    }

    @Override
    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
        if (attrs.isRegularFile()) {
            files.add(file);
        }
        return FileVisitResult.CONTINUE;
    }

    @Override
    public FileVisitResult visitFileFailed(Path file, IOException exc) {
        return FileVisitResult.CONTINUE;
    }
}
