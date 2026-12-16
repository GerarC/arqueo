package io.github.gerarc.arqueo.domain.importing.model;

import java.util.Objects;
import java.util.Optional;

/** The file is not something the application can read. */
public record Unsupported(Optional<String> sha256, UnsupportedReason reason) implements FileImportResult {

    public Unsupported {
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(reason, "reason");
    }
}
