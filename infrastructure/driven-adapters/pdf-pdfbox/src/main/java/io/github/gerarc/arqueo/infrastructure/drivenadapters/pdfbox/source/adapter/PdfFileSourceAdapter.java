package io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.source.adapter;

import io.github.gerarc.arqueo.domain.importing.model.SourceFile;
import io.github.gerarc.arqueo.domain.importing.model.SourceFileKind;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentFileSource;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.utils.Sha256;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Lists the files to import from the local file system. It only reads: it never modifies, moves, renames
 * or deletes anything, and it does not follow symbolic links while walking a folder.
 *
 * <p>A file is a PDF when its first bytes are {@code %PDF-}; the name or extension is never used. A file
 * named explicitly is always returned (as {@code PDF}, {@code NOT_PDF} or {@code UNREADABLE}); files found
 * inside a folder are returned only when they are readable PDFs. A root that does not exist is returned as an
 * {@code UNREADABLE} file without hash. The result is sorted by path within each folder, roots keep the given
 * order and a file reached twice is returned once.
 */
public final class PdfFileSourceAdapter implements DocumentFileSource {

    private static final byte[] PDF_MAGIC = "%PDF-".getBytes(StandardCharsets.US_ASCII);

    @Override
    public List<SourceFile> list(List<Path> roots) {
        Map<Path, SourceFile> found = new LinkedHashMap<>();
        for (Path root : roots) {
            if (Files.isDirectory(root)) {
                for (Path file : walk(root)) {
                    Path key = file.toAbsolutePath().normalize();
                    if (!found.containsKey(key)) {
                        describe(file, false).ifPresent(source -> found.put(key, source));
                    }
                }
            } else {
                Path key = root.toAbsolutePath().normalize();
                if (!found.containsKey(key)) {
                    found.put(key, describe(root, true).orElseThrow());
                }
            }
        }
        return List.copyOf(found.values());
    }

    private static List<Path> walk(Path folder) {
        List<Path> files = new ArrayList<>();
        try {
            // No FOLLOW_LINKS option: symbolic links are not followed.
            Files.walkFileTree(folder, new SimpleFileVisitor<>() {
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
            });
        } catch (IOException e) {
            // an unreadable folder yields what could be listed so far
        }
        files.sort(Comparator.comparing(Path::toString));
        return files;
    }

    /**
     * Classifies one file. A file found inside a folder that is not a readable PDF yields an empty result;
     * an explicit one is always described.
     */
    private static Optional<SourceFile> describe(Path file, boolean explicit) {
        SourceFile unreadable = new SourceFile(file, Optional.empty(), SourceFileKind.UNREADABLE);
        Optional<Boolean> pdf = isPdf(file);
        if (pdf.isEmpty()) {
            return explicit ? Optional.of(unreadable) : Optional.empty();
        }
        if (!pdf.get() && !explicit) {
            return Optional.empty();
        }
        try {
            SourceFileKind kind = pdf.get() ? SourceFileKind.PDF : SourceFileKind.NOT_PDF;
            return Optional.of(new SourceFile(file, Optional.of(Sha256.of(file)), kind));
        } catch (IOException e) {
            return explicit ? Optional.of(unreadable) : Optional.empty();
        }
    }

    /** Whether the file starts with the PDF marker; empty when it cannot be read. */
    private static Optional<Boolean> isPdf(Path file) {
        try (InputStream in = Files.newInputStream(file)) {
            return Optional.of(Arrays.equals(in.readNBytes(PDF_MAGIC.length), PDF_MAGIC));
        } catch (IOException e) {
            return Optional.empty();
        }
    }
}
