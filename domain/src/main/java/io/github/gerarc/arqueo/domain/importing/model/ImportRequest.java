package io.github.gerarc.arqueo.domain.importing.model;

import java.nio.file.Path;
import java.util.List;

/**
 * What the user asks to import.
 *
 * @param sources files and folders to read; folders are searched recursively
 */
public record ImportRequest(List<Path> sources) {

    public ImportRequest {
        sources = List.copyOf(sources);
    }
}
