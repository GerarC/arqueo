package io.github.gerarc.arqueo.domain.importing.model;

import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

/**
 * A file found by the file source.
 *
 * @param path   where it is (never stored or reported)
 * @param sha256 SHA-256 of its bytes, when it could be read
 * @param kind   what the content is, decided by the content and never by the name
 */
public record SourceFile(Path path, Optional<String> sha256, SourceFileKind kind) {

    public SourceFile {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(kind, "kind");
    }
}
