package io.github.gerarc.arqueo.domain.importing.model;

import java.util.Objects;

/** The file was imported before (or appeared twice in this run). */
public record AlreadyImported(String sha256) implements FileImportResult {

    public AlreadyImported {
        Objects.requireNonNull(sha256, "sha256");
    }
}
