package io.github.gerarc.arqueo.domain.importing.model;

/**
 * How many movements of a stored statement were new and how many were already known.
 *
 * @param newMovements     movements that did not exist yet
 * @param matchedMovements movements that already existed from another statement
 */
public record ImportCounts(int newMovements, int matchedMovements) {

    public ImportCounts {
        if (newMovements < 0 || matchedMovements < 0) {
            throw new IllegalArgumentException("counts must not be negative");
        }
    }
}
