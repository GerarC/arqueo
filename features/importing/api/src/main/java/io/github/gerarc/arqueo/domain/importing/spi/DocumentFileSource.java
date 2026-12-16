package io.github.gerarc.arqueo.domain.importing.spi;

import io.github.gerarc.arqueo.domain.importing.model.SourceFile;

import java.nio.file.Path;
import java.util.List;

/** Finds the files to import. The only port that touches the file system tree; it only reads. */
public interface DocumentFileSource {

    /**
     * Lists the files under the given roots (files are returned as they are, folders are searched
     * recursively), in a stable order, each with its hash and kind.
     */
    List<SourceFile> list(List<Path> roots);
}
