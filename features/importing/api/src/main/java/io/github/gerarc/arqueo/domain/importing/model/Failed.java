package io.github.gerarc.arqueo.domain.importing.model;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * The file could not be imported: reading failed, the layout was unexpected or the figures did not add up.
 *
 * @param sha256 SHA-256 of the file, when it could be computed
 * @param code   stable error code
 * @param params error parameters, already free of file names and paths
 */
public record Failed(Optional<String> sha256, String code, Map<String, String> params) implements FileImportResult {

    public Failed {
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(code, "code");
        params = Map.copyOf(params);
    }
}
