package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.model;

/** Spending of one category, with its label already resolved. */
public record CategoryVm(String label, double amount, double share) {
}
