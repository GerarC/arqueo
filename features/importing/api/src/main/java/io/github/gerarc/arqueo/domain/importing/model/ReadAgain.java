package io.github.gerarc.arqueo.domain.importing.model;

import java.util.Objects;

/** An imported file read again by a newer parser: its figures were replaced, its movements are the same. */
public record ReadAgain(String sha256, String parserId) implements FileImportResult {

    public ReadAgain {
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(parserId, "parserId");
    }
}
