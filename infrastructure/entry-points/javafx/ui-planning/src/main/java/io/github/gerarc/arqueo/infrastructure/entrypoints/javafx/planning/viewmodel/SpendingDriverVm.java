package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel;

public record SpendingDriverVm(String description, double current, int currentCount, double previous,
        int previousCount, double difference) {
}
