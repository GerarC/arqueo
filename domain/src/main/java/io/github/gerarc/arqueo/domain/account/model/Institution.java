package io.github.gerarc.arqueo.domain.account.model;

/** A financial institution, identified by a stable lowercase code such as {@code bancolombia}. */
public record Institution(String code) {

    public Institution {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("code must not be blank");
        }
    }
}
