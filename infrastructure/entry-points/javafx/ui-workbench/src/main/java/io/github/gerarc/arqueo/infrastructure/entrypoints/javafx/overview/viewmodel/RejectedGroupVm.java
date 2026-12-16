package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel;

/** Rejected documents that share a status and a reason, with how many they are. */
public record RejectedGroupVm(BadgeVm status, String reason, String countText) {
}
