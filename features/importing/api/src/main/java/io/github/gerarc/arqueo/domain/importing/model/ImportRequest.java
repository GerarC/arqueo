package io.github.gerarc.arqueo.domain.importing.model;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * What the user asks to import.
 *
 * @param sources  files and folders to read; folders are searched recursively
 * @param listener told about the progress of the run
 */
public record ImportRequest(List<Path> sources, ImportProgressListener listener, boolean readAgain) {

    public ImportRequest {
        sources = List.copyOf(sources);
        Objects.requireNonNull(listener, "listener");
    }

    public ImportRequest(List<Path> sources, ImportProgressListener listener) {
        this(sources, listener, false);
    }

    public ImportRequest(List<Path> sources) {
        this(sources, ImportProgressListener.NONE);
    }
}
