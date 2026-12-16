package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model;

import java.util.Objects;

/**
 * An institution (the entity that issues the accounts) inside a year. Two nodes are the same node when year and
 * institution code match: the label may change (a language change) without the selection being lost.
 */
public record InstitutionNode(int year, String institutionCode, String label) implements NavNode {

    public InstitutionNode {
        Objects.requireNonNull(institutionCode, "institutionCode");
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof InstitutionNode node && node.year == year
                && node.institutionCode.equals(institutionCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(year, institutionCode);
    }
}
