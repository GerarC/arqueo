package io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.source.adapter;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.source.utils.constants.PdfFileSourceAdapterConstants.PDF_MAGIC;

import io.github.gerarc.arqueo.domain.importing.model.SourceFile;
import io.github.gerarc.arqueo.domain.importing.model.SourceFileKind;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentFileSource;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.utils.Sha256;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.source.utils.RegularFileCollector;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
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

    private final System.Logger log = System.getLogger(PdfFileSourceAdapter.class.getName());

    @Override
    public List<SourceFile> list(List<Path> roots) {
        Map<Path, SourceFile> found = new LinkedHashMap<>();
        for (Path root : roots) {
            if (Files.isDirectory(root)) {
                for (Path file : RegularFileCollector.collect(root)) {
                    Path key = file.toAbsolutePath().normalize();
                    if (!found.containsKey(key)) {
                        describe(file, false).ifPresent(source -> found.put(key, source));
                    }
                }
            } else {
                Path key = root.toAbsolutePath().normalize();
                found.computeIfAbsent(key, _ -> describe(root, true).orElseThrow());
            }
        }
        log.log(System.Logger.Level.INFO, "Listed {0} files from {1} roots", found.size(), roots.size());
        return List.copyOf(found.values());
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
        boolean isPdf = pdf.get();
        if (!isPdf && !explicit) {
            return Optional.empty();
        }
        try {
            SourceFileKind kind = isPdf ? SourceFileKind.PDF : SourceFileKind.NOT_PDF;
            return Optional.of(new SourceFile(file, Optional.of(Sha256.of(file)), kind));
        } catch (IOException _) {
            return explicit ? Optional.of(unreadable) : Optional.empty();
        }
    }

    /**
     * Whether the file starts with the PDF marker; empty when it cannot be read.
     */
    private static Optional<Boolean> isPdf(Path file) {
        try (InputStream in = Files.newInputStream(file)) {
            return Optional.of(Arrays.equals(in.readNBytes(PDF_MAGIC.length), PDF_MAGIC));
        } catch (IOException _) {
            return Optional.empty();
        }
    }
}
